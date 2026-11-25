package need.clarity.modules.combat;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedDeque;
import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.PerPacketEvents;
import need.clarity.WorldRenderEvent;
import need.clarity.event.EventPacketReceive;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Backtrack extends ModuleBase {
   private final Queue<BacktrackPacket> queuedPackets;
   private final Random packetDelayRandom;
   private Entity targetEntity;
   private Vec3 trackedPosition;
   private static volatile LivingEntity trackedLivingTarget = null;
   private VecDeltaCodec targetPositionCodec;
   private float packetDelayMs;

   public static LivingEntity getTrackedLivingTarget() {
      return trackedLivingTarget;
   }

   public Backtrack() {
      super("Backtrack", "Combat");
      this.queuedPackets = new ConcurrentLinkedDeque<>();
      this.packetDelayRandom = new Random();
      PerAttackEvents.register(this::handleAttackStart);
      PerPacketEvents.register(this::handlePacketReceive);
      WorldRenderEvent.register(this::renderTrackedPosition);
   }

   @Override
   public void onEnable() {
      this.queuedPackets.clear();
      this.resetTrackingState();
   }

   @Override
   public void onDisable() {
      this.releaseQueuedPackets(false);
      this.resetTrackingState();
   }

   private void handleAttackStart(EventStartAttack event) {
      if (this.isEnabled()) {
         this.targetEntity = event.getTarget();
         trackedLivingTarget = this.targetEntity instanceof LivingEntity livingTarget ? livingTarget : null;
         this.resetTrackingState();
      }
   }

   private void handlePacketReceive(EventPacketReceive event) {
      if (!this.isEnabled()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.level == null || minecraft.isSingleplayer()) {
         return;
      }

      Packet<?> packet = event.getPacket();
      if (packet == null) {
         return;
      }

      if (!this.isTargetInRange(minecraft)) {
         this.releaseQueuedPackets(false);
         this.resetTrackingState();
         return;
      }

      if (packet instanceof ServerboundChatPacket
         || packet instanceof ClientboundSystemChatPacket
         || packet instanceof ServerboundChatCommandPacket) {
         return;
      }

      if (packet instanceof ClientboundPlayerPositionPacket || packet instanceof ClientboundDisconnectPacket) {
         this.releaseQueuedPackets(false);
         this.resetTrackingState();
         return;
      }

      if (packet instanceof ClientboundSetHealthPacket healthPacket && healthPacket.getHealth() <= 0.0F) {
         this.releaseQueuedPackets(false);
         this.resetTrackingState();
         return;
      }

      if (this.packetDelayMs <= 0.0F) {
         float minimumDelay = this.getSetting("Delay_lo", 150.0F);
         float maximumDelay = this.getSetting("Delay_hi", 250.0F);
         this.packetDelayMs = maximumDelay > minimumDelay
            ? minimumDelay + this.packetDelayRandom.nextFloat() * (maximumDelay - minimumDelay)
            : minimumDelay;
      }

      if (this.packetDelayMs <= 0.0F) {
         this.releaseQueuedPackets(false);
         return;
      }

      this.releaseQueuedPackets(true);
      if (this.shouldQueueBecauseTargetMovesAway(packet, minecraft)) {
         this.releaseQueuedPackets(false);
         this.resetTrackingState();
         return;
      }

      this.trackIncomingTargetPosition(packet, minecraft);
      this.queuedPackets.add(new BacktrackPacket(packet, System.currentTimeMillis()));
      event.cancel();
      BacktrackPacket oldestPacket = this.queuedPackets.peek();
      if (oldestPacket != null && (float)(System.currentTimeMillis() - oldestPacket.enqueuedAtMs) > this.packetDelayMs) {
         this.releaseQueuedPackets(false);
      }
   }

   private void releaseQueuedPackets(boolean respectPacketDelay) {
      ClientPacketListener connection = Minecraft.getInstance().getConnection();
      if (connection == null) {
         this.queuedPackets.clear();
         this.resetTrackingState();
      } else {
         long now = System.currentTimeMillis();

         while (true) {
            BacktrackPacket oldestPacket = this.queuedPackets.peek();
            if (oldestPacket == null || respectPacketDelay && (float)(now - oldestPacket.enqueuedAtMs) < this.packetDelayMs) {
               if (!respectPacketDelay) {
                  this.queuedPackets.clear();
                  this.resetTrackingState();
                  return;
               } else {
                  if (this.queuedPackets.isEmpty()) {
                     this.resetTrackingState();
                  }

                  return;
               }
            }

            this.queuedPackets.poll();

            try {
               this.replayQueuedPacket(oldestPacket.packet, connection);
            } catch (Throwable ignored) {
            }
         }
      }
   }

   private void replayQueuedPacket(Packet<?> packet, ClientPacketListener connection) {
      @SuppressWarnings("unchecked")
      Packet<? super ClientPacketListener> typedPacket = (Packet<? super ClientPacketListener>)packet;
      typedPacket.handle(connection);
   }

   private void renderTrackedPosition(PoseStack poseStack, float tickDelta) {
      if (this.isEnabled()) {
         if (this.getSetting("Render", true)) {
            if (!this.isTargetInRange(Minecraft.getInstance())) {
               this.resetTrackingState();
            } else {
               AABB trackedBoundingBox = this.getTrackedBoundingBox();
               if (trackedBoundingBox != null) {
                  boolean renderFill = this.getSetting("Fill", true);
                  boolean renderOutline = this.getSetting("Outline", true);
                  if (renderFill || renderOutline) {
                     int fillColor = renderFill
                        ? withAlphaColor(this.getSetting("Fill Color", "#3a7fcc"), 80, false)
                        : 0;
                     int outlineColor = renderOutline
                        ? withAlphaColor(this.getSetting("Outline Color", "#ffffff"), 255, true)
                        : 0;
                     ClarityRenderUtils.drawBoxes(
                        poseStack,
                        List.of(trackedBoundingBox),
                        (byte)fillColor,
                        (byte)outlineColor,
                        renderFill,
                        renderOutline
                     );
                  }
               }
            }
         }
      }
   }

   private boolean shouldQueueBecauseTargetMovesAway(Packet<?> packet, Minecraft minecraft) {
      if (minecraft.player != null && minecraft.level != null && this.targetEntity != null) {
         Vec3 incomingTargetPosition = null;
         if (packet instanceof ClientboundMoveEntityPacket movePacket) {
            if (!this.isTargetMovePacket(movePacket, minecraft)) {
               return false;
            }

            if (!movePacket.hasPosition()) {
               return false;
            }

            this.initializeTrackedPosition();
            if (this.targetPositionCodec == null) {
               return false;
            }

            incomingTargetPosition = this.targetPositionCodec.decode(movePacket.getXa(), movePacket.getYa(), movePacket.getZa());
         } else if (packet instanceof ClientboundEntityPositionSyncPacket positionSyncPacket) {
            if (positionSyncPacket.id() != this.targetEntity.getId()) {
               return false;
            }

            incomingTargetPosition = positionSyncPacket.values().position();
         } else if (packet instanceof ClientboundTeleportEntityPacket teleportPacket) {
            if (teleportPacket.id() != this.targetEntity.getId()) {
               return false;
            }

            Vec3 basePosition = this.trackedPosition != null ? this.trackedPosition : this.targetEntity.position();
            Vec3 teleportPosition = teleportPacket.change().position();
            double x = teleportPacket.relatives().contains(Relative.X) ? basePosition.x + teleportPosition.x : teleportPosition.x;
            double y = teleportPacket.relatives().contains(Relative.Y) ? basePosition.y + teleportPosition.y : teleportPosition.y;
            double z = teleportPacket.relatives().contains(Relative.Z) ? basePosition.z + teleportPosition.z : teleportPosition.z;
            incomingTargetPosition = new Vec3(x, y, z);
         }

         if (incomingTargetPosition == null) {
            return false;
         } else {
            Vec3 playerPosition = minecraft.player.position();
            double currentDistance = playerPosition.distanceToSqr(this.targetEntity.position());
            double incomingDistance = playerPosition.distanceToSqr(incomingTargetPosition);
            return incomingDistance > currentDistance;
         }
      } else {
         return false;
      }
   }

   private void trackIncomingTargetPosition(Packet<?> packet, Minecraft minecraft) {
      if (this.isTargetInRange(minecraft)) {
         if (minecraft.level != null) {
            if (packet instanceof ClientboundMoveEntityPacket movePacket) {
               if (this.isTargetMovePacket(movePacket, minecraft)) {
                  this.updateFromMovePacket(movePacket);
               }
            } else if (packet instanceof ClientboundEntityPositionSyncPacket positionSyncPacket) {
               if (positionSyncPacket.id() == this.targetEntity.getId()) {
                  this.setTrackedPosition(positionSyncPacket.values().position());
               }
            } else {
               if (packet instanceof ClientboundTeleportEntityPacket teleportPacket) {
                  if (teleportPacket.id() != this.targetEntity.getId()) {
                     return;
                  }

                  this.updateFromTeleportPacket(teleportPacket);
               }
            }
         }
      }
   }

   private void updateFromMovePacket(ClientboundMoveEntityPacket packet) {
      this.initializeTrackedPosition();
      if (this.targetPositionCodec != null) {
         if (packet.hasPosition()) {
            Vec3 newPosition = this.targetPositionCodec.decode(packet.getXa(), packet.getYa(), packet.getZa());
            this.trackedPosition = newPosition;
            this.targetPositionCodec.setBase(newPosition);
         }
      }
   }

   private void updateFromTeleportPacket(ClientboundTeleportEntityPacket packet) {
      this.initializeTrackedPosition();
      if (this.trackedPosition != null) {
         Vec3 teleportPosition = packet.change().position();
         double x = packet.relatives().contains(Relative.X) ? this.trackedPosition.x + teleportPosition.x : teleportPosition.x;
         double y = packet.relatives().contains(Relative.Y) ? this.trackedPosition.y + teleportPosition.y : teleportPosition.y;
         double z = packet.relatives().contains(Relative.Z) ? this.trackedPosition.z + teleportPosition.z : teleportPosition.z;
         this.setTrackedPosition(new Vec3(x, y, z));
      }
   }

   private void initializeTrackedPosition() {
      if (this.trackedPosition == null || this.targetPositionCodec == null) {
         if (this.targetEntity != null) {
            this.setTrackedPosition(this.targetEntity.getPositionCodec().getBase());
         }
      }
   }

   private void setTrackedPosition(Vec3 position) {
      this.trackedPosition = position;
      this.targetPositionCodec = new VecDeltaCodec();
      this.targetPositionCodec.setBase(position);
   }

   private AABB getTrackedBoundingBox() {
      if (this.trackedPosition != null && this.targetEntity != null) {
         Vec3 trackedOffset = this.trackedPosition.subtract(this.targetEntity.position());
         return this.targetEntity.getBoundingBox().move(trackedOffset);
      } else {
         return null;
      }
   }

   private boolean isTargetMovePacket(ClientboundMoveEntityPacket packet, Minecraft minecraft) {
      if (minecraft.level == null || this.targetEntity == null) {
         return false;
      } else {
         Entity packetEntity = packet.getEntity(minecraft.level);
         return packetEntity != null && packetEntity.getId() == this.targetEntity.getId();
      }
   }

   private void resetTrackingState() {
      this.trackedPosition = null;
      this.targetPositionCodec = null;
      this.packetDelayMs = 0.0F;
   }

   private boolean isTargetInRange(Minecraft minecraft) {
      if (this.targetEntity != null && minecraft.player != null) {
         if (!this.targetEntity.isAlive()) {
            return false;
         } else {
            int range = this.getSetting("Range", 6);
            return minecraft.player.distanceToSqr(this.targetEntity) <= range * range;
         }
      } else {
         return false;
      }
   }

   private static int withAlphaColor(String color, int alpha, boolean allowFormatting) {
      int rgb = ThemeColors.resolveRgb(color, 3833804, allowFormatting);
      return (alpha & 0xFF) << 24 | rgb & 16777215;
   }
}
