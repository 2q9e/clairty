package need.clarity.modules.utility;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.PerPacketEvents;
import need.clarity.PerPacketSendEvents;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.api.Bus;
import need.clarity.api.IOvertick;
import need.clarity.event.EventPacketReceive;
import need.clarity.event.EventPacketSend;
import need.clarity.keybind.KeybindHandler;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.LevelRenderState;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.WalkAnimationState;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import need.clarity.util.OpaqueControlFlow;

public class Overtick extends ModuleBase {
   private static final int PACKET_TYPE_NONE = 0;
   private static final int PACKET_TYPE_SYSTEM_CHAT = 1;
   private static final int PACKET_TYPE_PLAYER_CHAT = 2;
   private static final int PACKET_TYPE_DISCONNECT = 3;
   private static final int PACKET_TYPE_WORLD_FEEDBACK = 4;
   private static final int PACKET_TYPE_KEEP_ALIVE = 5;
   private static final int PACKET_TYPE_RESPAWN = 6;
   private static final int PACKET_TYPE_PLAYER_POSITION = 7;
   private static final int PACKET_TYPE_ENTITY_ANIMATION = 8;
   private static final int QUEUE_TRANSACTIONS_MASK = 1;
   private static final int QUEUE_ENTITY_MOVEMENT_MASK = 2;
   private static final int QUEUE_ENTITY_LIFECYCLE_MASK = 4;
   private static final int QUEUE_ENTITY_STATE_MASK = 8;
   private static final int QUEUE_VELOCITY_MASK = 16;
   private static final int QUEUE_BLOCKS_MASK = 32;
   private static final int QUEUE_GAME_STATE_MASK = 64;
   private static final int QUEUE_INVENTORY_MASK = 128;
   private static final int QUEUE_ENTITY_EVENTS_MASK = 256;
   private static final int QUEUE_HEALTH_MASK = 512;
   private static final int QUEUE_EXPERIENCE_MASK = 1024;
   private static final int QUEUE_COOLDOWNS_MASK = 2048;
   private static final int QUEUE_HELD_SLOT_MASK = 4096;
   private static final int QUEUE_CAMERA_MASK = 8192;
   private static final int QUEUE_COMBAT_EVENTS_MASK = 16384;
   private static final Map<Class<?>, Integer> PACKET_CLASSIFICATIONS;
   private final List<QueuedPacket> queuedPackets;
   private final Object ghostStateLock;
   private final Map<Integer, GhostRenderSnapshot> ghostSnapshots;
   private final Map<Integer, double[]> ghostPositionsById;
   private final Map<Long, Object> observedBlockStates;
   private final Set<Integer> trackedGhostEntityIds;
   private volatile Set<EntityRenderState> ghostRenderStates;
   private volatile boolean processingQueuedPackets;
   private volatile boolean disabling;
   private volatile boolean ghostRenderingActive;
   private boolean flowReleaseActive;
   private long flowReleaseStartedAtMillis;
   private long firstQueuedPacketAtMillis;
   private int flowReleaseSpeedOverride;
   private boolean unusedReleaseFlag;
   private int lastAttackedEntityId;
   private int unusedCounter;
   private boolean tickReleaseActive;
   private int tickReleaseCounter;
   private boolean upDownReleaseActive;
   private int upDownReleaseCounter;
   private boolean jetpackReleaseKeyHeld;
   private int jetpackReleaseCounter;
   private boolean steadyReleaseActive;
   private boolean releaseKeyDown;
   private String previousReleaseMode;
   private long lastReleaseKeyActionMillis;
   private ClientPacketListener activeConnection;
   private ResourceKey<Level> activeDimension;
   private volatile int queuedPacketMask;
   private volatile int neverQueuePacketMask;
   private volatile String releaseMode;
   private volatile int localPlayerEntityId;
   private final WorldRenderEvent$Listener renderListener;
   static volatile Overtick instance;

   private static Class<?> findPacketClass(String className) {
      try {
         return Class.forName(className);
      } catch (Throwable ignored) {
         return null;
      }
   }

   private static void registerPacketClassification(Class<?> packetClass, int packetType, int queueMask) {
      if (packetClass != null) {
         PACKET_CLASSIFICATIONS.put(packetClass, packetType & 0xFF | queueMask << 8);
      }
   }

   /** Rethrows exceptions emitted by the original obfuscated handlers without
    * adding checked exceptions to this class's public API. */
   @SuppressWarnings("unchecked")
   private static <T extends Throwable> RuntimeException sneakyThrow(Throwable throwable) throws T {
      throw (T)throwable;
   }

   public Overtick() {
      super("Overtick", "utility");
      this.queuedPackets = new ArrayList<>();
      this.ghostStateLock = new Object();
      this.ghostSnapshots = new HashMap<>();
      this.ghostPositionsById = new HashMap<>();
      this.observedBlockStates = new HashMap<>();
      this.trackedGhostEntityIds = ConcurrentHashMap.newKeySet();
      this.ghostRenderStates = Collections.newSetFromMap(new IdentityHashMap<>());
      this.processingQueuedPackets = false;
      this.disabling = false;
      this.ghostRenderingActive = false;
      this.flowReleaseActive = false;
      this.flowReleaseStartedAtMillis = 0L;
      this.firstQueuedPacketAtMillis = 0L;
      this.flowReleaseSpeedOverride = 0;
      this.unusedReleaseFlag = false;
      this.lastAttackedEntityId = -1;
      this.unusedCounter = 0;
      this.tickReleaseActive = false;
      this.tickReleaseCounter = 0;
      this.upDownReleaseActive = false;
      this.upDownReleaseCounter = 0;
      this.jetpackReleaseKeyHeld = false;
      this.jetpackReleaseCounter = 0;
      this.steadyReleaseActive = false;
      this.releaseKeyDown = false;
      this.previousReleaseMode = "";
      this.lastReleaseKeyActionMillis = 0L;
      this.activeConnection = null;
      this.activeDimension = null;
      this.queuedPacketMask = 0;
      this.neverQueuePacketMask = 0;
      this.releaseMode = "Flow";
      this.localPlayerEntityId = -1;
      this.renderListener = this::renderOvertickWorldEffects;
      instance = this;
      OvertickApiAdapter apiAdapter = new OvertickApiAdapter();
      Bus.register(IOvertick.class, apiAdapter);
      PerPacketEvents.register(this::onPacketReceived);
      PerPacketSendEvents.register(this::onPacketSent);
      PerAttackEvents.register(this::onStartAttack);
   }

   private String releaseModeSetting() {
      return this.getSetting("Release Mode", "Flow");
   }

   private int flowSpeed() {
      return this.getSetting("Flow Speed", 3);
   }

   private int releaseSpeed() {
      return this.getSetting("Release Speed", 2);
   }

   private int releaseIntervalTicks() {
      return this.getSetting("Interval", 5);
   }

   private int releaseDelayTicks() {
      return this.getSetting("Delay", 10);
   }

   private boolean disableOnFlag() {
      return this.getSetting("Disable On Flag", true);
   }

   private boolean disableOnDeath() {
      return this.getSetting("Disable On Death", true);
   }

   private boolean disableOnConnect() {
      return this.getSetting("Disable On Connect", true);
   }

   private boolean disableOnDimensionChange() {
      return this.getSetting("Disable On Dimension Change", true);
   }

   private int queueTimeoutSeconds() {
      return this.getSetting("Queue Timeout", 29);
   }

   private boolean flushAllOnTimeout() {
      return this.getSetting("Flush All On Timeout", false);
   }

   private boolean safeReleaseOnTimeout() {
      return this.getSetting("Safe Release On Timeout", true);
   }

   private boolean ghostEntitiesEnabled() {
      return this.getSetting("Ghost Entities", true);
   }

   private boolean ghostEspEnabled() {
      return this.getSetting("Ghost ESP", true);
   }

   private int ghostAlpha() {
      return this.getSetting("Ghost Alpha", 60);
   }

   private float ghostOpacity() {
      return this.getSetting("Ghost Opacity", 0.6F);
   }

   private String ghostColor() {
      return this.getSetting("Ghost Color", "#64b4ff");
   }

   private boolean advancedPacketControlEnabled() {
      return this.getSetting("Advanced Packet Control", false);
   }

   private int releaseKeyCode() {
      String keyName = this.getSetting("Release Key", "NONE");
      return keyName != null && !keyName.isEmpty() && !keyName.equals("NONE") ? KeybindHandler.glfwKeyCode(keyName) : -1;
   }

   private void updatePacketQueuePolicy() {
      int queueMask = 0;
      if (this.advancedPacketControlEnabled()) {
         if (this.getSetting("Queue Transactions", true)) {
            queueMask |= QUEUE_TRANSACTIONS_MASK;
         }

         if (this.getSetting("Queue Entity Movement", true)) {
            queueMask |= QUEUE_ENTITY_MOVEMENT_MASK;
         }

         if (this.getSetting("Queue Entity Lifecycle", true)) {
            queueMask |= QUEUE_ENTITY_LIFECYCLE_MASK;
         }

         if (this.getSetting("Queue Entity State", true)) {
            queueMask |= QUEUE_ENTITY_STATE_MASK;
         }

         if (this.getSetting("Queue Velocity", true)) {
            queueMask |= QUEUE_VELOCITY_MASK;
         }

         if (this.getSetting("Queue Blocks", true)) {
            queueMask |= QUEUE_BLOCKS_MASK;
         }

         if (this.getSetting("Queue Game State", true)) {
            queueMask |= QUEUE_GAME_STATE_MASK;
         }

         if (this.getSetting("Queue Inventory", true)) {
            queueMask |= QUEUE_INVENTORY_MASK;
         }

         if (this.getSetting("Queue Entity Events", true)) {
            queueMask |= QUEUE_ENTITY_EVENTS_MASK;
         }

         if (this.getSetting("Queue Health", true)) {
            queueMask |= QUEUE_HEALTH_MASK;
         }

         if (this.getSetting("Queue Experience", true)) {
            queueMask |= QUEUE_EXPERIENCE_MASK;
         }

         if (this.getSetting("Queue Cooldowns", true)) {
            queueMask |= QUEUE_COOLDOWNS_MASK;
         }

         if (this.getSetting("Queue Held Slot", true)) {
            queueMask |= QUEUE_HELD_SLOT_MASK;
         }

         if (this.getSetting("Queue Camera", false)) {
            queueMask |= QUEUE_CAMERA_MASK;
         }

         if (this.getSetting("Queue Combat Events", false)) {
            queueMask |= QUEUE_COMBAT_EVENTS_MASK;
         }
      } else {
         queueMask = 255;
      }

      this.queuedPacketMask = queueMask;
      int neverQueueMask = 0;
      if (this.advancedPacketControlEnabled()) {
         if (this.getSetting("Never Queue Inventory", false)) {
            neverQueueMask |= QUEUE_INVENTORY_MASK;
         }

         if (this.getSetting("Never Queue Velocity", false)) {
            neverQueueMask |= QUEUE_VELOCITY_MASK;
         }

         if (this.getSetting("Never Queue Blocks", false)) {
            neverQueueMask |= QUEUE_BLOCKS_MASK;
         }
      }

      this.neverQueuePacketMask = neverQueueMask;
      this.releaseMode = this.releaseModeSetting();
      try {
         Minecraft minecraft = Minecraft.getInstance();
         this.localPlayerEntityId = minecraft.player == null ? -1 : minecraft.player.getId();
      } catch (Exception ignored) {
         this.localPlayerEntityId = -1;
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   @Override
   public void onEnable() {
      synchronized (this.queuedPackets) {
         this.queuedPackets.clear();
      }

      this.clearGhostState();
      this.disabling = false;
      this.processingQueuedPackets = false;
      this.flowReleaseActive = false;
      this.flowReleaseStartedAtMillis = 0L;
      this.firstQueuedPacketAtMillis = 0L;
      this.flowReleaseSpeedOverride = 0;
      this.unusedReleaseFlag = false;
      this.lastAttackedEntityId = -1;
      this.steadyReleaseActive = false;
      this.upDownReleaseActive = false;
      this.tickReleaseActive = false;
      this.jetpackReleaseCounter = 0;
      this.upDownReleaseCounter = 0;
      this.tickReleaseCounter = 0;
      this.jetpackReleaseKeyHeld = false;
      this.releaseKeyDown = false;
      this.previousReleaseMode = "";
      this.lastReleaseKeyActionMillis = 0L;
      Minecraft minecraft = Minecraft.getInstance();

      try {
         this.activeConnection = minecraft == null ? null : minecraft.getConnection();
      } catch (Exception ignored) {
         this.activeConnection = null;
      }

      try {
         this.activeDimension = minecraft == null || minecraft.level == null ? null : minecraft.level.dimension();
      } catch (Exception ignored) {
         this.activeDimension = null;
      }

      this.updatePacketQueuePolicy();
      WorldRenderEvent.register(this.renderListener);
   }

   @Override
   public void onDisable() {
      if (this.disabling) {
         return;
      }

      this.disabling = true;
      WorldRenderEvent.unregister(this.renderListener);
      try {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null) {
            minecraft.player.noPhysics = false;
         }
      } catch (Exception ignored) {
      }

      this.dispatchQueuedPackets();
      this.clearGhostState();
      this.processingQueuedPackets = false;
      this.flowReleaseActive = false;
      this.steadyReleaseActive = false;
      this.flowReleaseSpeedOverride = 0;
      this.unusedReleaseFlag = false;
      this.disabling = false;
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null && minecraft.player.connection != null) {
         try {
            this.updatePacketQueuePolicy();
            if (this.disableOnDeath()) {
               try {
                  if (minecraft.player.isDeadOrDying()) {
                     this.setEnabled(false);
                     return;
                  }
               } catch (Exception ignored) {
               }
            }

            try {
               ClientPacketListener currentConnection = minecraft.getConnection();
               if (currentConnection != this.activeConnection) {
                  if (this.disableOnConnect() && this.activeConnection != null) {
                     this.setEnabled(false);
                     return;
                  }

                  this.activeConnection = currentConnection;
               }
            } catch (Exception ignored) {
            }

            try {
               ResourceKey<Level> currentDimension = minecraft.level.dimension();
               if (!Objects.equals(currentDimension, this.activeDimension)) {
                  if (this.disableOnDimensionChange() && this.activeDimension != null && currentDimension != null) {
                     this.setEnabled(false);
                     return;
                  }

                  this.activeDimension = currentDimension;
               }
            } catch (Exception ignored) {
            }

            this.updateReleaseKeyState(minecraft);
            synchronized (this.queuedPackets) {
               // Establish packet callback ordering before checking the queue below.
            }

            boolean hasQueuedPackets;
            synchronized (this.queuedPackets) {
               hasQueuedPackets = !this.queuedPackets.isEmpty();
            }

            this.ghostRenderingActive = hasQueuedPackets && this.ghostEntitiesEnabled();
            if (this.ghostRenderingActive) {
               this.updateGhostSnapshots();
            }

            this.jetpackReleaseKeyHeld = "Jetpack".equals(this.releaseMode) && this.releaseKeyCode() != -1 && this.releaseKeyDown;

            if (this.steadyReleaseActive && "Steady".equals(this.releaseMode)) {
               int packetsToRelease = Math.max(1, this.releaseSpeed());
               ArrayList<QueuedPacket> packetsToDispatch = new ArrayList<>();
               synchronized (this.queuedPackets) {
                  for (int index = 0; index < packetsToRelease && !this.queuedPackets.isEmpty(); index++) {
                     packetsToDispatch.add(this.queuedPackets.remove(0));
                  }
               }

               if (!packetsToDispatch.isEmpty()) {
                  this.processingQueuedPackets = true;

                  for (QueuedPacket queuedPacket : packetsToDispatch) {
                     this.dispatchPacketImmediately(queuedPacket.packet);
                  }

                  this.processingQueuedPackets = false;
                  synchronized (this.queuedPackets) {
                     if (this.queuedPackets.isEmpty()) {
                        this.steadyReleaseActive = false;
                        this.clearTrackedGhostEntityIds();
                     }
                  }
               }
            }

            if (this.flowReleaseActive) {
               boolean queueIsEmpty;
               synchronized (this.queuedPackets) {
                  queueIsEmpty = this.queuedPackets.isEmpty();
               }

               if (queueIsEmpty) {
                  this.flowReleaseActive = false;
                  this.flowReleaseSpeedOverride = 0;
                  this.clearTrackedGhostEntityIds();
               } else {
                  int releaseSpeed;
                  if (this.flowReleaseSpeedOverride > 0) {
                     releaseSpeed = this.flowReleaseSpeedOverride;
                  } else {
                     releaseSpeed = Math.max(1, this.flowSpeed());
                  }

                  long elapsedProgressMillis = (System.currentTimeMillis() - this.flowReleaseStartedAtMillis) * releaseSpeed;
                  ArrayList<QueuedPacket> packetsToDispatch = new ArrayList<>();
                  synchronized (this.queuedPackets) {
                     while (!this.queuedPackets.isEmpty()
                        && this.queuedPackets.get(0).queuedAtMillis - this.firstQueuedPacketAtMillis <= elapsedProgressMillis) {
                        packetsToDispatch.add(this.queuedPackets.remove(0));
                     }
                  }

                  if (!packetsToDispatch.isEmpty()) {
                     this.processingQueuedPackets = true;

                     for (QueuedPacket queuedPacket : packetsToDispatch) {
                        this.dispatchPacketImmediately(queuedPacket.packet);
                     }

                     this.processingQueuedPackets = false;
                     synchronized (this.queuedPackets) {
                        if (this.queuedPackets.isEmpty()) {
                           this.flowReleaseActive = false;
                           this.flowReleaseSpeedOverride = 0;
                           this.clearTrackedGhostEntityIds();
                        }
                     }
                  }
               }
            }

            int timeoutSeconds = this.queueTimeoutSeconds();
            if (timeoutSeconds > 0 && hasQueuedPackets) {
               long currentTimeMillis = System.currentTimeMillis();
               long timeoutMillis = timeoutSeconds * 1000L;
               QueuedPacket oldestQueuedPacket;
               synchronized (this.queuedPackets) {
                  oldestQueuedPacket = this.queuedPackets.isEmpty() ? null : this.queuedPackets.get(0);
               }

               if (oldestQueuedPacket != null && currentTimeMillis - oldestQueuedPacket.queuedAtMillis >= timeoutMillis) {
                  if (this.safeReleaseOnTimeout()) {
                     if (!this.flowReleaseActive) {
                        this.beginFlowRelease(1);
                     }
                  } else if (this.flushAllOnTimeout()) {
                     this.releaseAllQueuedPackets();
                  } else {
                     ArrayList<QueuedPacket> expiredPackets = new ArrayList<>();
                     synchronized (this.queuedPackets) {
                        while (!this.queuedPackets.isEmpty()
                           && currentTimeMillis - this.queuedPackets.get(0).queuedAtMillis >= timeoutMillis) {
                           expiredPackets.add(this.queuedPackets.remove(0));
                        }
                     }

                     if (!expiredPackets.isEmpty()) {
                        this.processingQueuedPackets = true;
                        for (QueuedPacket queuedPacket : expiredPackets) {
                           this.dispatchPacketImmediately(queuedPacket.packet);
                        }

                        this.processingQueuedPackets = false;
                        synchronized (this.queuedPackets) {
                           if (this.queuedPackets.isEmpty()) {
                              this.clearTrackedGhostEntityIds();
                           }
                        }
                     }
                  }
               }
            }
         } catch (Exception ignored) {
            this.flowReleaseActive = false;
            this.flowReleaseSpeedOverride = 0;
         }
      } else {
         if (this.isEnabled()) {
            this.setEnabled(false);
         }
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private void updateReleaseKeyState(Minecraft minecraft) {
      int keyCode = this.releaseKeyCode();
      if (keyCode > 0 && keyCode != -1) {
         boolean keyIsDown;
         try {
            keyIsDown = GLFW.glfwGetKey(minecraft.getWindow().handle(), keyCode) == 1;
         } catch (Exception ignored) {
            keyIsDown = false;
         }

         boolean keyWasPressed = keyIsDown && !this.releaseKeyDown;
         boolean keyWasReleased = !keyIsDown && this.releaseKeyDown;
         this.releaseKeyDown = keyIsDown;
         String mode = this.releaseMode;
         if (!mode.equals(this.previousReleaseMode)) {
            this.resetReleaseModeState();
            this.previousReleaseMode = mode;
         }

         if (keyWasPressed) {
            switch (mode) {
               case "Up/Down" -> {
                  if (this.releaseKeyCooldownElapsed() && !this.upDownReleaseActive) {
                     this.handleUpDownReleaseRequest();
                     if (this.hasQueuedExplosion()) {
                        this.upDownReleaseActive = true;
                        this.upDownReleaseCounter = 0;
                     } else {
                        this.releaseAllQueuedPackets();
                     }
                  }
               }
               case "Flow" -> this.startFlowRelease();
               case "Tick" -> {
                  this.tickReleaseActive = !this.tickReleaseActive;
                  this.tickReleaseCounter = 0;
               }
               case "Jetpack" -> this.releaseAllQueuedPackets();
               case "One by One" -> {
                  if (this.releaseKeyCooldownElapsed()) {
                     if (!this.hasQueuedExplosion()) {
                        this.releaseAllQueuedPackets();
                     } else {
                        this.releaseThroughKeepAlive();
                        if (!this.hasQueuedExplosion()) {
                           this.releaseAllQueuedPackets();
                        }
                     }
                  }
               }
               case "Steady" -> this.steadyReleaseActive = true;
               default -> {
                  if (this.releaseKeyCooldownElapsed()) {
                     this.releaseAllQueuedPackets();
                  }
               }
            }
         }

         if (keyWasReleased) {
            if ("Flow".equals(mode)) {
               this.flowReleaseActive = false;
               this.flowReleaseSpeedOverride = 0;
               this.unusedReleaseFlag = false;
            }

            if ("Steady".equals(mode)) {
               this.steadyReleaseActive = false;
            }
         }
      } else {
         this.releaseKeyDown = false;
      }
   }

   private boolean releaseKeyCooldownElapsed() {
      long currentTimeMillis = System.currentTimeMillis();
      if (currentTimeMillis - this.lastReleaseKeyActionMillis < 250L) {
         return false;
      } else {
         this.lastReleaseKeyActionMillis = currentTimeMillis;
         return true;
      }
   }

   private void startFlowRelease() {
      this.beginFlowRelease(0);
   }

   private void beginFlowRelease(int speedOverride) {
      QueuedPacket firstQueuedPacket;
      synchronized (this.queuedPackets) {
         firstQueuedPacket = this.queuedPackets.isEmpty() ? null : this.queuedPackets.get(0);
      }

      if (firstQueuedPacket == null) {
         this.flowReleaseActive = false;
         this.flowReleaseSpeedOverride = 0;
      } else {
         this.flowReleaseActive = true;
         this.flowReleaseSpeedOverride = Math.max(0, speedOverride);
         this.flowReleaseStartedAtMillis = System.currentTimeMillis();
         this.firstQueuedPacketAtMillis = firstQueuedPacket.queuedAtMillis;
      }
   }

   private void resetReleaseModeState() {
      this.tickReleaseActive = false;
      this.tickReleaseCounter = 0;
      this.upDownReleaseCounter = 0;
      this.jetpackReleaseCounter = 0;
      this.upDownReleaseActive = false;
   }

   private Vec3 ghostPosition(int entityId) {
      synchronized (this.ghostStateLock) {
         GhostRenderSnapshot snapshot = this.ghostSnapshots.get(entityId);
         if (snapshot != null) {
            return new Vec3(snapshot.posX, snapshot.posY, snapshot.posZ);
         } else {
            double[] position = this.ghostPositionsById.get(entityId);
            if (position != null) {
               return new Vec3(position[0], position[1], position[2]);
            } else {
               return null;
            }
         }
      }
   }

   private void onPacketReceived(EventPacketReceive event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.level == null || !this.isEnabled() || this.processingQueuedPackets || this.disabling) {
         return;
      }

      Packet<?> packet = event.getPacket();
      if (packet instanceof net.minecraft.network.protocol.game.ClientboundBundlePacket bundle) {
         boolean hasPositionPacket = false;
         boolean hasQueueCandidate = false;

         for (Packet<?> child : bundle.subPackets()) {
            Integer childCode = PACKET_CLASSIFICATIONS.get(child.getClass());
            if (childCode == null) {
               continue;
            }

            int childType = childCode & 0xFF;
            int childMask = childCode >>> 8;
            if (childType == 7) {
               hasPositionPacket = true;
               break;
            }

            if (childType == 0 && childMask != 0 && (childMask & this.neverQueuePacketMask) == 0 && (childMask & this.queuedPacketMask) != 0) {
               hasQueueCandidate = true;
            }
         }

         if (hasPositionPacket) {
            this.handlePositionCorrection();
            return;
         }
         if (!hasQueueCandidate) {
            return;
         }

         event.cancel();
         for (Packet<?> child : bundle.subPackets()) {
            Integer childCode = PACKET_CLASSIFICATIONS.get(child.getClass());
            int childType = childCode == null ? -1 : childCode & 0xFF;
            int childMask = childCode == null ? 0 : childCode >>> 8;
            boolean queueChild = childType == 0 && childMask != 0
                  && (childMask & this.neverQueuePacketMask) == 0
                  && (childMask & this.queuedPacketMask) != 0;

            if (!queueChild) {
               this.dispatchPacketImmediately(child);
               continue;
            }

            if (child instanceof ClientboundAddEntityPacket addEntity) {
               this.trackEntitySpawn(addEntity);
            } else if (child instanceof ClientboundRemoveEntitiesPacket removeEntities) {
               this.trackEntityRemoval(removeEntities);
            }

            this.enqueuePacket(child);
            if (this.ghostEntitiesEnabled() || this.blockDiffEnabled()) {
               this.captureQueuedPacketState(child);
            }
            if (child instanceof ClientboundPingPacket) {
               this.advanceReleaseModeTick();
            }
         }
         return;
      }

      Integer code = PACKET_CLASSIFICATIONS.get(packet.getClass());
      if (code == null) {
         return;
      }

      int type = code & 0xFF;
      if (type != 0) {
         if (type == 6) {
            this.releaseAllQueuedPackets();
         } else if (type == 7) {
            this.handlePositionCorrection();
         } else if (type == 8 && (this.ghostEntitiesEnabled() || this.blockDiffEnabled())) {
            this.captureQueuedPacketState(packet);
         }
         return;
      }

      int mask = code >>> 8;
      if (mask == 0 || (mask & this.neverQueuePacketMask) != 0 || (mask & this.queuedPacketMask) == 0) {
         return;
      }

      if (packet instanceof ClientboundSetEntityDataPacket metadata && metadata.id() == this.localPlayerEntityId) {
         boolean hasQueuedMetadata = false;
         for (DataValue<?> value : metadata.packedItems()) {
            int id = value.id();
            if (id == 0 || id == 6 || id == 8) {
               hasQueuedMetadata = true;
            } else if (id == 15 && value.value() instanceof Number amount && minecraft.player != null) {
               minecraft.player.setAbsorptionAmount(amount.floatValue());
            }
         }

         if (!hasQueuedMetadata) {
            this.dispatchPacketImmediately(packet);
            return;
         }
      }

      if (packet instanceof net.minecraft.network.protocol.game.ClientboundEntityEventPacket entityEvent) {
         Entity target = entityEvent.getEntity(minecraft.level);
         if (target == minecraft.player && entityEvent.getEventId() != 9) {
            return;
         }
      }

      if (packet instanceof ClientboundAddEntityPacket addEntity) {
         this.trackEntitySpawn(addEntity);
      } else if (packet instanceof ClientboundRemoveEntitiesPacket removeEntities) {
         this.trackEntityRemoval(removeEntities);
      }

      event.cancel();
      this.enqueuePacket(packet);
      if (this.ghostEntitiesEnabled() || this.blockDiffEnabled()) {
         this.captureQueuedPacketState(packet);
      }
      if (packet instanceof ClientboundPingPacket) {
         this.advanceReleaseModeTick();
      }
   }

   // The ordinary packet flow was reconstructed from the original bytecode;
   // opaque obfuscation-only exception dispatch is intentionally not reproduced.

   private void trackEntitySpawn(ClientboundAddEntityPacket packet) {
      int entityId = packet.getId();
      this.trackedGhostEntityIds.add(entityId);
      if (this.ghostEntitiesEnabled()) {
         synchronized (this.ghostStateLock) {
            GhostRenderSnapshot snapshot = new GhostRenderSnapshot(
               packet.getX(), packet.getY(), packet.getZ(), packet.getYRot(), packet.getXRot(), packet.getYHeadRot()
            );
            this.ghostSnapshots.put(entityId, snapshot);
            this.ghostPositionsById.put(entityId, new double[]{packet.getX(), packet.getY(), packet.getZ()});
         }
      }
   }

   private void trackEntityRemoval(ClientboundRemoveEntitiesPacket packet) {
      IntListIterator entityIds = packet.getEntityIds().iterator();

      while (entityIds.hasNext()) {
         int entityId = entityIds.nextInt();
         this.trackedGhostEntityIds.add(entityId);
         synchronized (this.ghostStateLock) {
            this.ghostSnapshots.remove(entityId);
         }
      }
   }

   private void handlePositionCorrection() {
      Minecraft minecraft = Minecraft.getInstance();

      try {
         this.releaseAllQueuedPackets();
      } catch (Throwable ignored) {
      }

      if (this.disableOnFlag()) {
         try {
            if (minecraft != null && !minecraft.isSameThread()) {
               minecraft.execute(() -> this.setEnabled(false));
            } else {
               this.setEnabled(false);
            }
         } catch (Throwable ignored) {
         }
      }
   }

   private void enqueuePacket(Packet<?> packet) {
      synchronized (this.queuedPackets) {
         this.queuedPackets.add(new QueuedPacket(packet));
      }
   }

   private void advanceReleaseModeTick() {
      String mode = this.releaseMode;
      if (!mode.equals(this.previousReleaseMode)) {
         this.resetReleaseModeState();
         this.previousReleaseMode = mode;
      }

      if ("Tick".equals(mode) && this.tickReleaseActive) {
         this.tickReleaseCounter++;
         int intervalTicks = Math.max(1, this.releaseIntervalTicks());
         if (this.tickReleaseCounter >= intervalTicks) {
            this.tickReleaseCounter = 0;
            if (!this.releaseThroughKeepAlive()) {
               this.tickReleaseActive = false;
               this.releaseAllQueuedPackets();
            }
         }
      } else if ("Jetpack".equals(mode)) {
         if (this.jetpackReleaseKeyHeld) {
            this.jetpackReleaseCounter++;
            int intervalTicks = Math.max(1, this.releaseIntervalTicks());
            if (this.jetpackReleaseCounter >= intervalTicks) {
               this.jetpackReleaseCounter = 0;
               if (!this.releaseThroughKeepAlive()) {
                  this.releaseAllQueuedPackets();
               }
            }
         } else {
            this.jetpackReleaseCounter = 0;
         }
      } else if ("Up/Down".equals(mode) && this.upDownReleaseActive) {
         this.upDownReleaseCounter++;
         int delayTicks = Math.max(1, this.releaseDelayTicks());
         if (this.upDownReleaseCounter >= delayTicks) {
            this.upDownReleaseActive = false;
            this.upDownReleaseCounter = 0;
            this.releaseAllQueuedPackets();
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft != null) {
               if (minecraft.isSameThread()) {
                  this.setEnabled(false);
               } else {
                  minecraft.execute(() -> this.setEnabled(false));
               }
            }
         }
      }
   }

   private void onPacketSent(EventPacketSend event) {
      if (this.isEnabled()) {
         try {
            Packet<?> packet = event.getPacket();
            if (packet instanceof ServerboundInteractPacket interactPacket && clarity$entityId(interactPacket) < 0) {
               event.cancel();
               return;
            }
         } catch (Throwable ignored) {
         }
      }
   }

   private static int clarity$entityId(ServerboundInteractPacket packet) {
      for (Field field : ServerboundInteractPacket.class.getDeclaredFields()) {
         if (field.getType() == int.class && !Modifier.isStatic(field.getModifiers())) {
            try {
               if (field.trySetAccessible()) {
                  return field.getInt(packet);
               }
            } catch (IllegalAccessException ignored) {
            }
         }
      }

      return Integer.MIN_VALUE;
   }

   private void onStartAttack(EventStartAttack event) {
      if (event != null) {
         try {
            Entity target = event.getTarget();
            if (target != null) {
               this.lastAttackedEntityId = target.getId();
            }
         } catch (Exception ignored) {
         }
      }
   }

   private boolean hasQueuedExplosion() {
      synchronized (this.queuedPackets) {
         for (QueuedPacket queuedPacket : this.queuedPackets) {
            if (queuedPacket.packet instanceof ClientboundExplodePacket) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean isKeepAlivePacket(Packet<?> packet) {
      return packet instanceof ClientboundPingPacket;
   }

   private void dispatchPacketImmediately(Packet<?> packet) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.player.connection != null) {
         try {
            dispatchPacketToClient(packet, minecraft);
         } catch (Exception ignored) {
         }
      }
   }

   private static void dispatchPacketToClient(Packet<?> packet, Minecraft minecraft) {
      dispatchPacket(packet, minecraft.player.connection);
   }

   /**
    * Queued packets are handled by the active client connection. The wildcard
    * on Packet erases that listener relationship, so keep the unchecked cast
    * at this dispatch boundary and pass the listener through a typed helper.
    */
   @SuppressWarnings("unchecked")
   private static <T extends PacketListener> void dispatchPacket(Packet<?> packet, T listener) {
      ((Packet<T>)packet).handle(listener);
   }

   private void releaseAllQueuedPackets() {
      ArrayList<QueuedPacket> packetsToDispatch;
      synchronized (this.queuedPackets) {
         if (this.queuedPackets.isEmpty()) {
            this.clearTrackedGhostEntityIds();
            return;
         }

         packetsToDispatch = new ArrayList<>(this.queuedPackets);
         this.queuedPackets.clear();
      }

      this.clearTrackedGhostEntityIds();
      this.upDownReleaseActive = false;
      this.flowReleaseActive = false;
      this.flowReleaseSpeedOverride = 0;
      this.unusedReleaseFlag = false;
      this.steadyReleaseActive = false;
      this.processingQueuedPackets = true;
      for (QueuedPacket queuedPacket : packetsToDispatch) {
         this.dispatchPacketImmediately(queuedPacket.packet);
      }

      this.processingQueuedPackets = false;
   }

   public void flushQueuedPackets() {
      this.releaseAllQueuedPackets();
   }

   public void prepareForDisable() {
   }

   public boolean hasQueuedPackets() {
      synchronized (this.queuedPackets) {
         return !this.queuedPackets.isEmpty();
      }
   }

   private void dispatchQueuedPackets() {
      ArrayList<QueuedPacket> packetsToDispatch;
      synchronized (this.queuedPackets) {
         packetsToDispatch = new ArrayList<>(this.queuedPackets);
         this.queuedPackets.clear();
      }

      this.processingQueuedPackets = true;

      for (QueuedPacket queuedPacket : packetsToDispatch) {
         this.dispatchPacketImmediately(queuedPacket.packet);
      }

      this.processingQueuedPackets = false;
   }

   private boolean releaseThroughKeepAlive() {
      ArrayList<QueuedPacket> packetsToDispatch = new ArrayList<>();
      synchronized (this.queuedPackets) {
         int explosionIndex = -1;

         for (int index = 0; index < this.queuedPackets.size(); index++) {
            if (this.queuedPackets.get(index).packet instanceof ClientboundExplodePacket) {
               explosionIndex = index;
               break;
            }
         }

         if (explosionIndex < 0) {
            return false;
         }

         int keepAliveIndex = -1;

         for (int index = explosionIndex + 1; index < this.queuedPackets.size(); index++) {
            if (this.isKeepAlivePacket(this.queuedPackets.get(index).packet)) {
               keepAliveIndex = index;
               break;
            }
         }

         if (keepAliveIndex < 0) {
            return false;
         }

         int packetsThroughKeepAlive = keepAliveIndex + 1;
         packetsToDispatch.addAll(this.queuedPackets.subList(0, packetsThroughKeepAlive));
         this.queuedPackets.subList(0, packetsThroughKeepAlive).clear();
      }

      this.processingQueuedPackets = true;

      for (QueuedPacket queuedPacket : packetsToDispatch) {
         this.dispatchPacketImmediately(queuedPacket.packet);
      }

      this.processingQueuedPackets = false;
      synchronized (this.queuedPackets) {
         if (this.queuedPackets.isEmpty()) {
            this.clearTrackedGhostEntityIds();
         }

         return true;
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void handleUpDownReleaseRequest() {
      int controlState = 121970914;
      controlState = 214431748;
      int drainedPacketCount = 0;
      controlState = 635512699;

      while (true) {
         ArrayList<QueuedPacket> packetsToDispatch = new ArrayList<>();
         ArrayList<QueuedPacket> dispatchBatch = packetsToDispatch;
         List<QueuedPacket> packetMonitor = this.queuedPackets;
         List<QueuedPacket> queuedPacketAlias = packetMonitor;
         synchronized (packetMonitor){} // $VF: monitorenter
         controlState = 278764736;

         label626: {
            label540: {
               label553: {
                  Throwable pendingThrowable;
                  label538: {
                     label554: {
                        int explosionPacketIndex;
                        label536: {
                           label535: {
                              label534: {
                                 label533: {
                                    label532: {
                                       label531: {
                                          label555: {
                                             int packetScanIndex;
                                             try {
                                                explosionPacketIndex = -1;
                                                packetScanIndex = 0;
                                                controlState = 1750801111;
                                             } catch (Throwable initialScanFailure) {
                                                pendingThrowable = initialScanFailure;
                                                switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                                   case -2064849408:
                                                      break label532;
                                                   case -2009068134:
                                                      break label535;
                                                   case -1269728984:
                                                      break label555;
                                                   case 4473315:
                                                      break label554;
                                                   case 1100223160:
                                                      break label531;
                                                   case 1121507003:
                                                      break label533;
                                                   case 1166652282:
                                                      break label534;
                                                   default:
                                                      throw sneakyThrow(new IOException("Error in hash"));
                                                }
                                             }

                                             while (true) {
                                                label526: {
                                                   label525: {
                                                      try {
                                                         if (packetScanIndex >= this.queuedPackets.size()) {
                                                            break label525;
                                                         }

                                                         controlState = 137527895;
                                                         if (!(this.queuedPackets.get(packetScanIndex).packet instanceof ClientboundExplodePacket)) {
                                                            break label526;
                                                         }

                                                         controlState = 1359479219;
                                                         explosionPacketIndex = packetScanIndex;
                                                      } catch (Throwable packetInspectionFailure) {
                                                         pendingThrowable = packetInspectionFailure;
                                                         switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                                            case -2064849408:
                                                               break label532;
                                                            case -2009068134:
                                                               break label535;
                                                            case -1269728984:
                                                               break label555;
                                                            case 4473315:
                                                               break label554;
                                                            case 1100223160:
                                                               break label531;
                                                            case 1121507003:
                                                               break label533;
                                                            case 1166652282:
                                                               break label534;
                                                            default:
                                                               throw sneakyThrow(new IOException("Error in hash"));
                                                         }
                                                      }

                                                      controlState = 144056760;
                                                      controlState = 722985702;
                                                      controlState = 1611171900;
                                                      break;
                                                   }

                                                   controlState = 1611171900;
                                                   break;
                                                }

                                                controlState = 1219573359;

                                                try {
                                                   packetScanIndex++;
                                                } catch (Throwable scanIncrementFailure) {
                                                   pendingThrowable = scanIncrementFailure;
                                                   switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                                      case -2064849408:
                                                         break label532;
                                                      case -2009068134:
                                                         break label535;
                                                      case -1269728984:
                                                         break label555;
                                                      case 4473315:
                                                         break label554;
                                                      case 1100223160:
                                                         break label531;
                                                      case 1121507003:
                                                         break label533;
                                                      case 1166652282:
                                                         break label534;
                                                      default:
                                                         throw sneakyThrow(new IOException("Error in hash"));
                                                   }
                                                }

                                                controlState = 67443303;
                                                controlState = 1356220406;
                                                controlState = 1750801111;
                                             }

                                             try {
                                                if (explosionPacketIndex < 0) {
                                                   controlState = 378154789;
                                                   // $VF: monitorexit
                                                   controlState = 1363218733;
                                                   break label553;
                                                }
                                                break label536;
                                             } catch (Throwable explosionIndexFailure) {
                                                pendingThrowable = explosionIndexFailure;
                                                switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                                   case -2064849408:
                                                      break label532;
                                                   case -2009068134:
                                                      break label535;
                                                   case -1269728984:
                                                      break;
                                                   case 4473315:
                                                      break label554;
                                                   case 1100223160:
                                                      break label531;
                                                   case 1121507003:
                                                      break label533;
                                                   case 1166652282:
                                                      break label534;
                                                   default:
                                                      throw sneakyThrow(new IOException("Error in hash"));
                                                }
                                             }
                                          }

                                          controlState = xorControlState(controlState, 1240479252);
                                          break label538;
                                       }

                                       controlState = xorControlState(controlState, 1464376166);
                                       break label538;
                                    }

                                    controlState = 1340573169 ^ controlState;
                                    break label538;
                                 }

                                 controlState = 924910566 ^ controlState;
                                 break label538;
                              }

                              controlState = 399191902 ^ controlState;
                              break label538;
                           }

                           controlState = 242358402 ^ controlState;
                           break label538;
                        }

                        controlState = 762099153;

                        label460: {
                           label459: {
                              label558: {
                                 label457: {
                                    label456: {
                                       try {
                                          Optional playerKnockback = ((ClientboundExplodePacket)this.queuedPackets.get(explosionPacketIndex).packet).playerKnockback();
                                          if (!playerKnockback.isEmpty()) {
                                             controlState = 438346343;
                                             if (!(((Vec3)playerKnockback.get()).y <= 0.0)) {
                                                break label457;
                                             }

                                             controlState = 2039708352;
                                             break label456;
                                          }
                                       } catch (Exception knockbackAccessFailure) {
                                          controlState = switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                             case -788196552 -> 1053772553 ^ controlState;
                                             case 1801825929 -> xorControlState(controlState, 159603903);
                                             default -> throw sneakyThrow(new IOException("Error in hash"));
                                          };

                                          label587: {
                                             try {
                                                // $VF: monitorexit
                                                if (OpaqueControlFlow.transformStateKey(controlState) != 662653809) {
                                                   break label587;
                                                }

                                                controlState ^= 999740648;
                                             } catch (Throwable monitorExitFailure) {
                                                pendingThrowable = monitorExitFailure;
                                                switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                                   case -1095262285:
                                                      controlState = 682420935 ^ controlState;
                                                      break label538;
                                                   case 662653809:
                                                      controlState = xorControlState(controlState, 2073423967);
                                                      break label538;
                                                   default:
                                                      throw new RuntimeException("Error in hash");
                                                }
                                             }

                                             if (OpaqueControlFlow.transformStateKey(controlState) == -70652880) {
                                                controlState = xorControlState(controlState, 110104763);

                                                label317: {
                                                   label316: {
                                                      label315: {
                                                         try {
                                                            if (OpaqueControlFlow.transformSwitchKey(controlState) != 36953679) {
                                                               throw null;
                                                            }
                                                         } catch (RuntimeException switchStateFailure) {
                                                            switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                                               case -1606859608:
                                                                  break label316;
                                                               case -817272344:
                                                                  break label315;
                                                               default:
                                                                  throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                                            }
                                                         }

                                                         try {
                                                            throw new RuntimeException();
                                                         } catch (RuntimeException syntheticRuntimeFailure) {
                                                            switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                                               case -1606859608:
                                                                  break label316;
                                                               case -817272344:
                                                                  break;
                                                               default:
                                                                  throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                                            }
                                                         }
                                                      }

                                                      controlState = 62969653 ^ controlState;
                                                      break label317;
                                                   }

                                                   controlState = 237949597 ^ controlState;
                                                }

                                                if (OpaqueControlFlow.transformStateKey(controlState) != -783298496) {
                                                   do {
                                                      while (OpaqueControlFlow.transformStateKey(controlState) != -783298496) {
                                                      }
                                                   } while (OpaqueControlFlow.transformStateKey(controlState) != (1368334852 ^ controlState));

                                                   throw new RuntimeException("double");
                                                }

                                                controlState = xorControlState(controlState, 798820431);
                                                break;
                                             }

                                             do {
                                                while (OpaqueControlFlow.transformStateKey(controlState) != (1549740546 ^ controlState)) {
                                                }
                                             } while (
                                                OpaqueControlFlow.transformStateKey(controlState) != (70197730 ^ controlState)
                                                   || OpaqueControlFlow.transformStateKey(controlState) != 602577024
                                                   || OpaqueControlFlow.transformStateKey(controlState) != (786856027 ^ controlState)
                                                   || OpaqueControlFlow.transformStateKey(controlState) != (1530131260 ^ controlState)
                                                   || OpaqueControlFlow.transformStateKey(controlState) != 377756833
                                                   || OpaqueControlFlow.transformStateKey(controlState) != (975833797 ^ controlState)
                                                   || OpaqueControlFlow.transformStateKey(controlState) != (1348992958 ^ controlState)
                                                   || OpaqueControlFlow.transformStateKey(controlState) != (1192981940 ^ controlState)
                                                   || OpaqueControlFlow.transformStateKey(controlState) != (672917414 ^ controlState)
                                                   || OpaqueControlFlow.transformStateKey(controlState) != -788196552
                                                   || OpaqueControlFlow.transformStateKey(controlState) != (1206091583 ^ controlState)
                                                   || OpaqueControlFlow.transformStateKey(controlState) != (168858268 ^ controlState)
                                                   || OpaqueControlFlow.transformStateKey(controlState) != (469852721 ^ controlState)
                                                   || OpaqueControlFlow.transformStateKey(controlState) != 1801825929
                                                   || OpaqueControlFlow.transformStateKey(controlState) != (816952289 ^ controlState)
                                                   || OpaqueControlFlow.transformStateKey(controlState) != (1354172833 ^ controlState)
                                                   || OpaqueControlFlow.transformStateKey(controlState) != -54565070
                                                   || OpaqueControlFlow.transformStateKey(controlState) != (921091723 ^ controlState)
                                             );

                                             throw new RuntimeException();
                                          }

                                          do {
                                             while (OpaqueControlFlow.transformStateKey(controlState) != (930247249 ^ controlState)) {
                                             }
                                          } while (
                                             OpaqueControlFlow.transformStateKey(controlState) != 662653809
                                                || OpaqueControlFlow.transformStateKey(controlState) != (897749071 ^ controlState)
                                                || OpaqueControlFlow.transformStateKey(controlState) != -1269728984
                                                || OpaqueControlFlow.transformStateKey(controlState) != (1552778143 ^ controlState)
                                                || OpaqueControlFlow.transformStateKey(controlState) != 141536867
                                                || OpaqueControlFlow.transformStateKey(controlState) != (6944053 ^ controlState)
                                                || OpaqueControlFlow.transformStateKey(controlState) != 1011239160
                                                || OpaqueControlFlow.transformStateKey(controlState) != (1462596011 ^ controlState)
                                                || OpaqueControlFlow.transformStateKey(controlState) != (1058880685 ^ controlState)
                                                || OpaqueControlFlow.transformStateKey(controlState) != 1488918321
                                                || OpaqueControlFlow.transformStateKey(controlState) != (1338681497 ^ controlState)
                                                || OpaqueControlFlow.transformStateKey(controlState) != (514349971 ^ controlState)
                                                || OpaqueControlFlow.transformStateKey(controlState) != 1121507003
                                                || OpaqueControlFlow.transformStateKey(controlState) != (328787638 ^ controlState)
                                          );

                                          throw sneakyThrow(new IOException("double"));
                                       } catch (Throwable knockbackHandlingFailure) {
                                          pendingThrowable = knockbackHandlingFailure;
                                          switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                             case -862202365:
                                                break label460;
                                             case -788196552:
                                                break label459;
                                             case 1801825929:
                                                break label558;
                                             default:
                                                throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                          }
                                       }

                                       controlState = 2039708352;
                                    }

                                    try {
                                       // $VF: monitorexit
                                       controlState = 880285017;
                                       break label626;
                                    } catch (Throwable monitorReleaseFailure) {
                                       pendingThrowable = monitorReleaseFailure;
                                       switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                          case -862202365:
                                             break label460;
                                          case -788196552:
                                             break label459;
                                          case 1801825929:
                                             break label558;
                                          default:
                                             throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                       }
                                    }
                                 }

                                 controlState = 2010575862;
                                 controlState = 1129159590;
                                 controlState = 584090516;
                                 controlState = 559789186;

                                 label588: {
                                    int keepAlivePacketIndex;
                                    label428: {
                                       label427: {
                                          label426: {
                                             label425: {
                                                label424: {
                                                   label423: {
                                                      label565: {
                                                         int keepAliveScanIndex;
                                                         try {
                                                            keepAlivePacketIndex = -1;
                                                            keepAliveScanIndex = explosionPacketIndex + 1;
                                                            controlState = 75322128;
                                                         } catch (Throwable keepAliveScanFailure) {
                                                            pendingThrowable = keepAliveScanFailure;
                                                            switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                                               case -1255666645:
                                                                  break label426;
                                                               case -285681927:
                                                                  break label423;
                                                               case -67834687:
                                                                  break label565;
                                                               case 183346193:
                                                                  break label427;
                                                               case 602577024:
                                                                  break label425;
                                                               case 731279577:
                                                                  break label588;
                                                               case 772319928:
                                                                  break label424;
                                                               default:
                                                                  throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                                            }
                                                         }

                                                         while (true) {
                                                            label418: {
                                                               label417: {
                                                                  try {
                                                                     if (keepAliveScanIndex >= this.queuedPackets.size()) {
                                                                        break label417;
                                                                     }

                                                                     controlState = 1065262488;
                                                                     if (!this.isKeepAlivePacket(this.queuedPackets.get(keepAliveScanIndex).packet)) {
                                                                        break label418;
                                                                     }

                                                                     controlState = 628280859;
                                                                     keepAlivePacketIndex = keepAliveScanIndex;
                                                                  } catch (Throwable keepAliveInspectionFailure) {
                                                                     pendingThrowable = keepAliveInspectionFailure;
                                                                     switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                                                        case -1255666645:
                                                                           break label426;
                                                                        case -285681927:
                                                                           break label423;
                                                                        case -67834687:
                                                                           break label565;
                                                                        case 183346193:
                                                                           break label427;
                                                                        case 602577024:
                                                                           break label425;
                                                                        case 731279577:
                                                                           break label588;
                                                                        case 772319928:
                                                                           break label424;
                                                                        default:
                                                                           throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                                                     }
                                                                  }

                                                                  controlState = 1575591425;
                                                                  controlState = 1198130266;
                                                                  controlState = 1990525317;
                                                                  break;
                                                               }

                                                               controlState = 1990525317;
                                                               break;
                                                            }

                                                            controlState = 96539991;

                                                            try {
                                                               keepAliveScanIndex++;
                                                            } catch (Throwable keepAliveIncrementFailure) {
                                                               pendingThrowable = keepAliveIncrementFailure;
                                                               switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                                                  case -1255666645:
                                                                     break label426;
                                                                  case -285681927:
                                                                     break label423;
                                                                  case -67834687:
                                                                     break label565;
                                                                  case 183346193:
                                                                     break label427;
                                                                  case 602577024:
                                                                     break label425;
                                                                  case 731279577:
                                                                     break label588;
                                                                  case 772319928:
                                                                     break label424;
                                                                  default:
                                                                     throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                                               }
                                                            }

                                                            controlState = 1673494201;
                                                            controlState = 1479207584;
                                                            controlState = 75322128;
                                                         }

                                                         try {
                                                            if (keepAlivePacketIndex < 0) {
                                                               controlState = 1038031583;
                                                               // $VF: monitorexit
                                                               controlState = 988451634;
                                                               break label540;
                                                            }
                                                            break label428;
                                                         } catch (Throwable keepAliveIndexFailure) {
                                                            pendingThrowable = keepAliveIndexFailure;
                                                            switch (OpaqueControlFlow.transformStateKey(controlState)) {
                                                               case -1255666645:
                                                                  break label426;
                                                               case -285681927:
                                                                  break label423;
                                                               case -67834687:
                                                                  break;
                                                               case 183346193:
                                                                  break label427;
                                                               case 602577024:
                                                                  break label425;
                                                               case 731279577:
                                                                  break label588;
                                                               case 772319928:
                                                                  break label424;
                                                               default:
                                                                  throw sneakyThrow(new IllegalAccessException("Error in hash"));
                                                            }
                                                         }
                                                      }

                                                      controlState = 1610908841 ^ controlState;
                                                      break label538;
                                                   }

                                                   controlState = xorControlState(controlState, 1654981614);
                                                   break label538;
                                                }

                                                controlState = xorControlState(controlState, 1522207846);
                                                break label538;
                                             }

                                             controlState = 1527204385 ^ controlState;
                                             break label538;
                                          }

                                          controlState = 702486708 ^ controlState;
                                          break label538;
                                       }

                                       controlState = xorControlState(controlState, 2116529587);
                                       break label538;
                                    }

                                    controlState = 2064203932;

                                    try {
                                       int dispatchEndExclusive = keepAlivePacketIndex + 1;
                                       dispatchBatch.addAll(this.queuedPackets.subList(0, dispatchEndExclusive));
                                       int removalEndExclusive = keepAlivePacketIndex + 1;
                                       this.queuedPackets.subList(0, removalEndExclusive).clear();
                                       // $VF: monitorexit
                                       controlState = 1057305887;
                                    } catch (Throwable batchRemovalFailure) {
                                       pendingThrowable = batchRemovalFailure;
                                       controlState = 1601837361;
                                       break label538;
                                    }

                                    controlState = 1128403973;
                                    controlState = 848150863;
                                    controlState = 1628304844;
                                    this.processingQueuedPackets = true;
                                    Iterator<QueuedPacket> dispatchIterator = packetsToDispatch.iterator();
                                    controlState = 990174986;

                                    while (dispatchIterator.hasNext()) {
                                       controlState = 1618431950;
                                       QueuedPacket queuedPacket = dispatchIterator.next();
                                       this.dispatchPacketImmediately(queuedPacket.packet);
                                       controlState = 458552908;
                                       controlState = 126404895;
                                       controlState = 990174986;
                                    }

                                    controlState = 313495029;
                                    this.processingQueuedPackets = false;
                                    drainedPacketCount += packetsToDispatch.size();
                                    controlState = 464617791;
                                    controlState = 1015828932;
                                    controlState = 635512699;
                                    continue;
                                 }

                                 controlState = 2047399722 ^ controlState;
                                 break label538;
                              }

                              controlState = 1914088672 ^ controlState;
                              break label538;
                           }

                           controlState = 1163574102 ^ controlState;
                           break label538;
                        }

                        controlState = 652829681 ^ controlState;
                        break label538;
                     }

                     controlState = 1064472845 ^ controlState;
                  }

                  while (true) {
                     try {
                        Throwable throwableToRethrow = pendingThrowable;
                        // $VF: monitorexit
                        if (OpaqueControlFlow.transformStateKey(controlState) == -70202998) {
                           controlState ^= 2055586987;
                           throw throwableToRethrow;
                        }
                     } catch (Throwable outerMonitorExitFailure) {
                        pendingThrowable = outerMonitorExitFailure;
                        switch (OpaqueControlFlow.transformStateKey(controlState)) {
                           case -70202998:
                              controlState ^= 0;
                              continue;
                           default:
                              throw sneakyThrow(new IOException("Error in hash"));
                        }
                     }

                     do {
                        while (OpaqueControlFlow.transformStateKey(controlState) != -70202998) {
                        }
                     } while (
                        OpaqueControlFlow.transformStateKey(controlState) != (473350627 ^ controlState)
                           || OpaqueControlFlow.transformStateKey(controlState) != (1049847409 ^ controlState)
                           || OpaqueControlFlow.transformStateKey(controlState) != 190310499
                           || OpaqueControlFlow.transformStateKey(controlState) != (779021575 ^ controlState)
                           || OpaqueControlFlow.transformStateKey(controlState) != 795760138
                           || OpaqueControlFlow.transformStateKey(controlState) != (620226842 ^ controlState)
                     );

                     throw sneakyThrow(new IllegalAccessException("double"));
                  }
               }

               controlState = 311880017;
               controlState = 2092212214;
               controlState = 901050951;
               break;
            }

            controlState = 2121353873;
            controlState = 1359541989;
            controlState = 901050951;
            break;
         }

         controlState = 1372653706;
         controlState = 1780243805;
         controlState = 901050951;
         break;
      }

      if (drainedPacketCount > (901050951 ^ controlState)) {
         if (OpaqueControlFlow.transformStateKey(controlState) != -1381526983) {
            do {
               while (OpaqueControlFlow.transformStateKey(controlState) != -1381526983) {
               }
            } while (
               OpaqueControlFlow.transformStateKey(controlState) != (599843302 ^ controlState)
                  || OpaqueControlFlow.transformStateKey(controlState) != (547903655 ^ controlState)
                  || OpaqueControlFlow.transformStateKey(controlState) != -1903672238
                  || OpaqueControlFlow.transformStateKey(controlState) != (258494342 ^ controlState)
            );

            throw sneakyThrow(new IOException("double"));
         } else {
            controlState = 1271174998 ^ controlState;
            this.clearTrackedGhostEntityIds();
            if (OpaqueControlFlow.transformStateKey(controlState) != -209508213) {
               do {
                  while (OpaqueControlFlow.transformStateKey(controlState) != -209508213) {
                  }
               } while (OpaqueControlFlow.transformStateKey(controlState) != (2082303098 ^ controlState));

               throw new RuntimeException("double");
            } else {
               controlState = 477535409 ^ controlState;
            }
         }
      } else {
         while (true) {
            switch (OpaqueControlFlow.transformSwitchKey(controlState)) {
               case 135176413:
                  controlState = 1471286247 ^ controlState;
                  return;
               case 318400762:
                  break;
               case 320632900:
               default:
                  do {
                     while (OpaqueControlFlow.transformStateKey(controlState) != (310742779 ^ controlState)) {
                     }
                  } while (OpaqueControlFlow.transformStateKey(controlState) != -442171469 || OpaqueControlFlow.transformStateKey(controlState) != (1891439371 ^ controlState));

                  throw sneakyThrow(new IOException("double"));
               case 966305521:
                  return;
            }
         }
      }
   }

   private void captureQueuedPacketState(Packet<?> packet) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null) {
         try {
            if (packet instanceof ClientboundBlockUpdatePacket blockUpdate) {
               synchronized (this.ghostStateLock) {
                  this.observedBlockStates.put(blockUpdate.getPos().asLong(), blockUpdate.getBlockState());
                  if (this.observedBlockStates.size() > 20000) {
                     this.observedBlockStates.clear();
                  }

                  return;
               }
            }

            if (packet instanceof ClientboundSectionBlocksUpdatePacket sectionUpdate) {
               synchronized (this.ghostStateLock) {
                  sectionUpdate.runUpdates((blockPos, blockState) -> this.observedBlockStates.put(blockPos.asLong(), blockState));
                  if (this.observedBlockStates.size() > 20000) {
                     this.observedBlockStates.clear();
                  }

                  return;
               }
            }

            if (packet instanceof ClientboundRemoveEntitiesPacket removeEntities) {
               synchronized (this.ghostStateLock) {
                  IntListIterator entityIds = removeEntities.getEntityIds().iterator();

                  while (entityIds.hasNext()) {
                     this.ghostSnapshots.remove(entityIds.nextInt());
                  }

                  return;
               }
            }

            if (packet instanceof ClientboundMoveEntityPacket movement) {
               Entity entity = movement.getEntity(minecraft.level);
               if (entity != null && entity != minecraft.player) {
                  int entityId = entity.getId();
                  synchronized (this.ghostStateLock) {
                     GhostRenderSnapshot snapshot = this.getOrCreateGhostSnapshot(entityId, entity);
                     if (snapshot == null) {
                        return;
                     }

                     if (movement.hasPosition()) {
                        snapshot.serverX += movement.getXa() / 4096.0;
                        snapshot.serverY += movement.getYa() / 4096.0;
                        snapshot.serverZ += movement.getZa() / 4096.0;
                     }

                     if (movement.hasRotation()) {
                        snapshot.serverYaw = movement.getYRot();
                        snapshot.serverPitch = movement.getXRot();
                        snapshot.serverHeadYaw = movement.getYRot();
                     }

                     return;
                  }
               }

               return;
            }

            if (packet instanceof ClientboundEntityPositionSyncPacket positionSync) {
               int entityId = positionSync.id();
               if (entityId == this.localPlayerEntityId) {
                  return;
               }

               synchronized (this.ghostStateLock) {
                  GhostRenderSnapshot snapshot = this.getOrCreateGhostSnapshot(entityId, minecraft.level.getEntity(entityId));
                  if (snapshot == null) {
                     return;
                  }

                  PositionMoveRotation movement = positionSync.values();
                  Vec3 position = movement.position();
                  snapshot.serverX = position.x;
                  snapshot.serverY = position.y;
                  snapshot.serverZ = position.z;
                  snapshot.serverYaw = movement.yRot();
                  snapshot.serverPitch = movement.xRot();
                  snapshot.serverHeadYaw = movement.yRot();
                  return;
               }
            }

            if (packet instanceof ClientboundTeleportEntityPacket teleport) {
               int entityId = teleport.id();
               if (entityId == this.localPlayerEntityId) {
                  return;
               }

               synchronized (this.ghostStateLock) {
                  GhostRenderSnapshot snapshot = this.getOrCreateGhostSnapshot(entityId, minecraft.level.getEntity(entityId));
                  if (snapshot == null) {
                     return;
                  }

                  Vec3 currentPosition = new Vec3(snapshot.serverX, snapshot.serverY, snapshot.serverZ);
                  PositionMoveRotation currentMovement = new PositionMoveRotation(
                     currentPosition, Vec3.ZERO, snapshot.serverYaw, snapshot.serverPitch
                  );
                  PositionMoveRotation absoluteMovement = PositionMoveRotation.calculateAbsolute(
                     currentMovement, teleport.change(), teleport.relatives()
                  );
                  Vec3 position = absoluteMovement.position();
                  snapshot.serverX = position.x;
                  snapshot.serverY = position.y;
                  snapshot.serverZ = position.z;
                  snapshot.serverYaw = absoluteMovement.yRot();
                  snapshot.serverPitch = absoluteMovement.xRot();
                  snapshot.serverHeadYaw = absoluteMovement.yRot();
                  return;
               }
            }

            if (packet instanceof ClientboundRotateHeadPacket headRotation) {
               Entity entity = headRotation.getEntity(minecraft.level);
               if (entity != null && entity != minecraft.player) {
                  synchronized (this.ghostStateLock) {
                     GhostRenderSnapshot snapshot = this.getOrCreateGhostSnapshot(entity.getId(), entity);
                     if (snapshot != null) {
                        snapshot.serverHeadYaw = headRotation.getYHeadRot();
                     }

                     return;
                  }
               }

               return;
            }

            if (packet instanceof ClientboundAnimatePacket animation) {
               synchronized (this.ghostStateLock) {
                  GhostRenderSnapshot snapshot = this.ghostSnapshots.get(animation.getId());
                  if (snapshot == null) {
                     return;
                  }

                  int action = animation.getAction();
                  if (action == 0) {
                     this.startGhostSwing(snapshot, true);
                  } else if (action == 3) {
                     this.startGhostSwing(snapshot, false);
                  } else if (action == 1) {
                     snapshot.hurtTime = 10;
                  }

                  return;
               }
            }

            if (packet instanceof ClientboundHurtAnimationPacket hurtAnimation) {
               synchronized (this.ghostStateLock) {
                  GhostRenderSnapshot snapshot = this.ghostSnapshots.get(hurtAnimation.id());
                  if (snapshot != null) {
                     snapshot.hurtTime = 10;
                  }

                  return;
               }
            }

            if (packet instanceof ClientboundSetEntityDataPacket metadata) {
               if (metadata.id() == this.localPlayerEntityId) {
                  return;
               }

               synchronized (this.ghostStateLock) {
                  GhostRenderSnapshot snapshot = this.ghostSnapshots.get(metadata.id());
                  if (snapshot == null) {
                     return;
                  }

                  try {
                     for (DataValue<?> dataValue : metadata.packedItems()) {
                        if (dataValue.id() == 0 && dataValue.value() instanceof Byte entityFlags) {
                              snapshot.crouching = (entityFlags & 2) != 0;
                              snapshot.metadataFlag8 = (entityFlags & 8) != 0;
                              snapshot.swimming = (entityFlags & 16) != 0;
                              snapshot.fallFlying = (entityFlags & 128) != 0;
                              continue;
                           }

                        if (dataValue.id() == 6 && dataValue.value() instanceof Pose pose) {
                           snapshot.pose = pose;
                        }
                     }
                  } catch (Exception ignored) {
                  }
               }
            }
         } catch (Exception ignored) {
         }
      }
   }

   private void startGhostSwing(GhostRenderSnapshot snapshot, boolean rightArm) {
      if (!snapshot.swinging || snapshot.swingTicks >= 3 || snapshot.swingTicks < 0) {
         snapshot.swingTicks = -1;
         snapshot.swinging = true;
         snapshot.attackArm = rightArm ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
      }
   }

   private void updateGhostSnapshots() {
      synchronized (this.ghostStateLock) {
         for (Entry<Integer, GhostRenderSnapshot> entry : this.ghostSnapshots.entrySet()) {
            GhostRenderSnapshot snapshot = entry.getValue();
            snapshot.previousYRot = snapshot.yRot;
            snapshot.previousHeadYaw = snapshot.headYaw;
            snapshot.previousXRot = snapshot.xRot;
            snapshot.previousX = snapshot.posX;
            snapshot.previousY = snapshot.posY;
            snapshot.previousZ = snapshot.posZ;
            snapshot.previousBodyYaw = snapshot.bodyYaw;
            if (snapshot.serverX != snapshot.lerpTargetX || snapshot.serverY != snapshot.lerpTargetY || snapshot.serverZ != snapshot.lerpTargetZ) {
               snapshot.lerpTargetX = snapshot.serverX;
               snapshot.lerpTargetY = snapshot.serverY;
               snapshot.lerpTargetZ = snapshot.serverZ;
               snapshot.positionLerpSteps = 3;
            }

            if (snapshot.positionLerpSteps > 0) {
               snapshot.posX += (snapshot.lerpTargetX - snapshot.posX) / snapshot.positionLerpSteps;
               snapshot.posY += (snapshot.lerpTargetY - snapshot.posY) / snapshot.positionLerpSteps;
               snapshot.posZ += (snapshot.lerpTargetZ - snapshot.posZ) / snapshot.positionLerpSteps;
               snapshot.positionLerpSteps--;
            }

            if (snapshot.serverYaw != snapshot.targetYaw || snapshot.serverPitch != snapshot.targetPitch || snapshot.serverHeadYaw != snapshot.targetHeadYaw) {
               snapshot.targetYaw = snapshot.serverYaw;
               snapshot.targetPitch = snapshot.serverPitch;
               snapshot.targetHeadYaw = snapshot.serverHeadYaw;
               snapshot.rotationLerpSteps = 3;
            }

            if (snapshot.rotationLerpSteps > 0) {
               snapshot.yRot += Mth.wrapDegrees(snapshot.targetYaw - snapshot.yRot) / snapshot.rotationLerpSteps;
               snapshot.xRot += (snapshot.targetPitch - snapshot.xRot) / snapshot.rotationLerpSteps;
               snapshot.headYaw += Mth.wrapDegrees(snapshot.targetHeadYaw - snapshot.headYaw) / snapshot.rotationLerpSteps;
               snapshot.rotationLerpSteps--;
            }

            float headBodyYawDifference = Mth.wrapDegrees(snapshot.headYaw - snapshot.bodyYaw);
            snapshot.bodyYaw += headBodyYawDifference * 0.3F;
            float remainingHeadBodyDifference = Mth.wrapDegrees(snapshot.headYaw - snapshot.bodyYaw);
            float maxHeadBodyDifference = 50.0F;
            if (Math.abs(remainingHeadBodyDifference) > maxHeadBodyDifference) {
               snapshot.bodyYaw += remainingHeadBodyDifference - Math.signum(remainingHeadBodyDifference) * maxHeadBodyDifference;
            }

            snapshot.bodyYaw = Mth.wrapDegrees(snapshot.bodyYaw);
            snapshot.lastUpdatedNanos = System.nanoTime();
            this.ghostPositionsById.put(entry.getKey(), new double[]{snapshot.posX, snapshot.posY, snapshot.posZ});
            double deltaX = snapshot.posX - snapshot.previousX;
            double deltaZ = snapshot.posZ - snapshot.previousZ;
            float horizontalSpeed = (float)Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
            WalkAnimationState walkAnimation = snapshot.walkAnimation;
            walkAnimation.update(Math.min(horizontalSpeed * 4.0F, 1.0F), 0.4F, 1.0F);
            snapshot.previousAttackProgress = snapshot.attackProgress;
            if (snapshot.swinging) {
               snapshot.swingTicks++;
               if (snapshot.swingTicks >= 6) {
                  snapshot.swingTicks = 0;
                  snapshot.swinging = false;
               }
            } else {
               snapshot.swingTicks = 0;
            }

            snapshot.attackProgress = snapshot.swingTicks / 6.0F;
            if (snapshot.hurtTime > 0) {
               snapshot.hurtTime--;
            }

            float targetSwimAmount = snapshot.swimming ? 1.0F : 0.0F;
            snapshot.swimAmount += (targetSwimAmount - snapshot.swimAmount) * 0.1F;
            snapshot.tickCount++;
         }
      }
   }

   private GhostRenderSnapshot getOrCreateGhostSnapshot(int entityId, Entity entity) {
      GhostRenderSnapshot snapshot = this.ghostSnapshots.get(entityId);
      if (snapshot == null) {
         if (entity == null) {
            return null;
         }

         double[] lastKnownPosition = this.ghostPositionsById.get(entityId);
         if (lastKnownPosition != null) {
            snapshot = new GhostRenderSnapshot(
               lastKnownPosition[0], lastKnownPosition[1], lastKnownPosition[2], entity.getYRot(), entity.getXRot(), entity.getYHeadRot()
            );
         } else {
            snapshot = new GhostRenderSnapshot(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot(), entity.getYHeadRot());
         }

         this.ghostSnapshots.put(entityId, snapshot);
      }

      return snapshot;
   }

   private void clearTrackedGhostEntityIds() {
      this.trackedGhostEntityIds.clear();
   }

   private void clearGhostState() {
      synchronized (this.ghostStateLock) {
         this.ghostSnapshots.clear();
         this.ghostPositionsById.clear();
         this.observedBlockStates.clear();
      }

      this.trackedGhostEntityIds.clear();
      this.ghostRenderStates = Collections.newSetFromMap(new IdentityHashMap<>());
   }

   public boolean isGhostEntity(int entityId) {
      if (this.trackedGhostEntityIds.contains(entityId)) {
         return true;
      } else {
         synchronized (this.ghostStateLock) {
            return this.ghostSnapshots.containsKey(entityId);
         }
      }
   }

   public boolean isGhostState(Object renderState) {
      return renderState != null && this.ghostRenderStates.contains(renderState);
   }

   public int ghostOpacityAlpha() {
      float opacity = Math.max(0.0F, Math.min(1.0F, this.ghostOpacity()));
      return (int)(opacity * 255.0F + 0.5F);
   }

   private static float ghostInterpolationFraction(GhostRenderSnapshot ghost) {
      float interpolation = (float)(System.nanoTime() - ghost.lastUpdatedNanos) / 5.0E7F;
      if (interpolation < 0.0F) {
         return 0.0F;
      } else {
         return interpolation > 1.0F ? 1.0F : interpolation;
      }
   }

   public void addGhostRenderStates(LevelRenderState levelRenderState, float partialTick) {
      if (!this.isEnabled() || !this.ghostEntitiesEnabled() || !this.ghostRenderingActive || levelRenderState == null) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.level == null || minecraft.player == null) {
         return;
      }

      List<Entry<Integer, GhostRenderSnapshot>> ghosts;
      synchronized (this.ghostStateLock) {
         if (this.ghostSnapshots.isEmpty()) {
            this.ghostRenderStates = Collections.newSetFromMap(new IdentityHashMap<>());
            return;
         }

         ghosts = new ArrayList<>(this.ghostSnapshots.entrySet());
      }

      net.minecraft.client.renderer.entity.EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();
      double cameraX = 0.0;
      double cameraY = 0.0;
      double cameraZ = 0.0;
      try {
         net.minecraft.client.renderer.state.CameraRenderState cameraState = levelRenderState.cameraRenderState;
         if (cameraState != null && cameraState.pos != null) {
            cameraX = cameraState.pos.x;
            cameraY = cameraState.pos.y;
            cameraZ = cameraState.pos.z;
         }
      } catch (Exception ignored) {
      }

      Set<EntityRenderState> currentGhostStates = Collections.newSetFromMap(new IdentityHashMap<>());
      for (Entry<Integer, GhostRenderSnapshot> entry : ghosts) {
         Entity entity = minecraft.level.getEntity(entry.getKey().intValue());
         if (entity == null || entity == minecraft.player) {
            continue;
         }

         GhostRenderSnapshot ghost = entry.getValue();
         EntityRenderState renderState;
         try {
            renderState = dispatcher.extractEntity(entity, partialTick);
         } catch (Exception ignored) {
            continue;
         }

         if (renderState == null) {
            continue;
         }

         try {
            double x = Mth.lerp((double)partialTick, ghost.previousX, ghost.posX);
            double y = Mth.lerp((double)partialTick, ghost.previousY, ghost.posY);
            double ghostZ = Mth.lerp((double)partialTick, ghost.previousZ, ghost.posZ);
            renderState.x = x;
            renderState.y = y;
            renderState.z = ghostZ;
            renderState.nameTag = null;
            if (renderState instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState avatarState) {
               avatarState.scoreText = null;
            }
            renderState.shadowRadius = 0.0F;
            try {
               renderState.shadowPieces.clear();
            } catch (Exception ignored) {
            }

            double dx = cameraX - x;
            double dy = cameraY - y;
            double dz = cameraZ - ghostZ;
            renderState.distanceToCameraSq = dx * dx + dy * dy + dz * dz;

            if (renderState instanceof net.minecraft.client.renderer.entity.state.LivingEntityRenderState livingState) {
               livingState.isInvisible = false;
               livingState.isInvisibleToPlayer = false;
               livingState.bodyRot = Mth.rotLerp(partialTick, ghost.previousBodyYaw, ghost.bodyYaw);
               livingState.yRot = Mth.wrapDegrees(Mth.rotLerp(partialTick, ghost.previousHeadYaw, ghost.headYaw) - livingState.bodyRot);
               livingState.xRot = Mth.lerp(partialTick, ghost.previousXRot, ghost.xRot);
               livingState.walkAnimationPos = ghost.walkAnimation.position(partialTick);
               livingState.walkAnimationSpeed = ghost.walkAnimation.speed(partialTick);
               livingState.ageInTicks = (float)ghost.tickCount + partialTick;
               livingState.hasRedOverlay = ghost.hurtTime > 0;
            }

            if (renderState instanceof net.minecraft.client.renderer.entity.state.HumanoidRenderState humanoidState) {
               humanoidState.isCrouching = ghost.crouching;
               humanoidState.isFallFlying = ghost.fallFlying;
               humanoidState.isVisuallySwimming = ghost.swimming;
               humanoidState.swimAmount = ghost.swimAmount;
               humanoidState.pose = ghost.pose;
               humanoidState.attackArm = ghost.attackArm;
            }

            if (renderState instanceof net.minecraft.client.renderer.entity.state.ArmedEntityRenderState armedState) {
               float attackProgress = ghost.attackProgress - ghost.previousAttackProgress;
               if (attackProgress < 0.0F) {
                  attackProgress += 1.0F;
               }

               armedState.attackTime = ghost.previousAttackProgress + attackProgress * partialTick;
            }

            currentGhostStates.add(renderState);
            levelRenderState.entityRenderStates.add(renderState);
         } catch (Exception ignored) {
         }
      }

      this.ghostRenderStates = currentGhostStates;
   }

   private boolean blockDiffEnabled() {
      return this.getSetting("Block Diff", true);
   }

   private String blockDiffColor() {
      return this.getSetting("Block Diff Color", "#FF4D4D");
   }

   private void renderOvertickWorldEffects(PoseStack poseStack, float partialTick) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.level == null) {
         return;
      }

      if (this.blockDiffEnabled()) {
         List<Long> positions;
         synchronized (this.ghostStateLock) {
            positions = new ArrayList<>(this.observedBlockStates.keySet());
         }

         List<net.minecraft.world.phys.AABB> changedBlocks = new ArrayList<>();
         for (Long packedPosition : positions) {
            Object recordedState;
            synchronized (this.ghostStateLock) {
               recordedState = this.observedBlockStates.get(packedPosition);
            }

            if (recordedState instanceof net.minecraft.world.level.block.state.BlockState blockState) {
               net.minecraft.core.BlockPos blockPos = net.minecraft.core.BlockPos.of(packedPosition.longValue());
               if (minecraft.level.getBlockState(blockPos) != blockState) {
                  changedBlocks.add(new net.minecraft.world.phys.AABB(
                     blockPos.getX(), blockPos.getY(), blockPos.getZ(),
                     blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1
                  ));
               }
            }
         }

         if (!changedBlocks.isEmpty()) {
            int color = resolveRgbColor(this.blockDiffColor());
            need.clarity.util.ClarityRenderUtils.drawBoxes(poseStack, changedBlocks, 0x6E000000 | color, 0xFF000000 | color);
         }
      }

      if (!this.ghostEntitiesEnabled() || !this.ghostEspEnabled() || !this.ghostRenderingActive) {
         return;
      }

      List<Entry<Integer, GhostRenderSnapshot>> ghosts;
      synchronized (this.ghostStateLock) {
         if (this.ghostSnapshots.isEmpty()) {
            return;
         }

         ghosts = new ArrayList<>(this.ghostSnapshots.entrySet());
      }

      try {
         int color = resolveRgbColor(this.ghostColor());
         int alpha = Math.max(0, Math.min(255, this.ghostAlpha()));
         int fillColor = color | (Math.min(120, alpha) << 24);
         int outlineColor = color | (Math.min(255, alpha + 140) << 24);
         List<net.minecraft.world.phys.AABB> ghostBoxes = new ArrayList<>(ghosts.size());

         for (Entry<Integer, GhostRenderSnapshot> entry : ghosts) {
            Entity entity = minecraft.level.getEntity(entry.getKey().intValue());
            if (entity == null) {
               continue;
            }

            GhostRenderSnapshot ghost = entry.getValue();
            double x = Mth.lerp((double)partialTick, ghost.previousX, ghost.posX);
            double y = Mth.lerp((double)partialTick, ghost.previousY, ghost.posY);
            double ghostZ = Mth.lerp((double)partialTick, ghost.previousZ, ghost.posZ);
            ghostBoxes.add(entity.getBoundingBox().move(x - entity.getX(), y - entity.getY(), ghostZ - entity.getZ()));

            double halfHeight = (double)entity.getBbHeight() * 0.5;
            Vec3 entityCenter = new Vec3(entity.getX(), entity.getY() + halfHeight, entity.getZ());
            Vec3 ghostCenter = new Vec3(x, y + halfHeight, ghostZ);
            need.clarity.util.ClarityRenderUtils.drawWorldLine(poseStack, entityCenter, ghostCenter, outlineColor, 2.0F);
         }

         if (!ghostBoxes.isEmpty()) {
            need.clarity.util.ClarityRenderUtils.drawBoxes(poseStack, ghostBoxes, fillColor, outlineColor);
         }
      } catch (Exception ignored) {
         // The original renderer suppresses exceptions raised while building or drawing the ghost overlay.
      }
   }

   private static int resolveRgbColor(String colorValue) {
      return ThemeColors.resolveRgb(colorValue, 6599935, false);
   }

   static {
      PACKET_CLASSIFICATIONS = new HashMap<>();
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSystemChatPacket"), 1, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundPlayerChatPacket"), 2, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.common.ClientboundDisconnectPacket"), 3, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.common.ClientboundKeepAlivePacket"), 5, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundRespawnPacket"), 6, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket"), 7, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundAnimatePacket"), 8, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSoundPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSoundEntityPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundStopSoundPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundLevelEventPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundBossEventPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundTabListPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundClearTitlesPacket"), 4, 0);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.common.ClientboundPingPacket"), 0, 1);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundMoveEntityPacket$Pos"), 0, 2);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundMoveEntityPacket$PosRot"), 0, 2);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundMoveEntityPacket$Rot"), 0, 2);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket"), 0, 2);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket"), 0, 2);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundRotateHeadPacket"), 0, 2);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundAddEntityPacket"), 0, 4);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket"), 0, 4);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetPassengersPacket"), 0, 4);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket"), 0, 4);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket"), 0, 8);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket"), 0, 8);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket"), 0, 8);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket"), 0, 8);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket"), 0, 8);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket"), 0, 16);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundExplodePacket"), 0, 16);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket"), 0, 32);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket"), 0, 32);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket"), 0, 32);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundBlockEventPacket"), 0, 32);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket"), 0, 32);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundGameEventPacket"), 0, 64);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket"), 0, 64);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetCameraPacket"), 0, 8192);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket"), 0, 128);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket"), 0, 128);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket"), 0, 4096);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundCooldownPacket"), 0, 2048);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundEntityEventPacket"), 0, 256);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket"), 0, 256);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetHealthPacket"), 0, 512);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundSetExperiencePacket"), 0, 1024);
      registerPacketClassification(findPacketClass("net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket"), 0, 16384);
   }

   private static int xorControlState(int state, int mask) {
      return mask ^ state;
   }
}
