package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import need.clarity.PerPacketEvents;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.api.Hooks;
import need.clarity.event.EventPacketReceive;
import need.clarity.modules.ModuleBase;
import need.clarity.render.CrystalRenderer;
import need.clarity.util.ClaritySounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.Vec3;

public class CrystalView extends ModuleBase {
   public static CrystalView instance;
   public final Map<Integer, CrystalRenderState> crystalsById;
   public final List<CrystalPositionSample> popSamples;
   private final ConcurrentLinkedQueue<double[]> pendingExplosions;
   private final WorldRenderEvent$Listener renderListener;
   private boolean renderListenerRegistered;
   private boolean suppressSpawnAnimationOnInitialFrame;
   public static final Set<String> OVERLAY_STYLES = Set.of("Energy Edges", "Hologram", "Galaxy", "Glint");

   public CrystalView() {
      super("Crystal View", "Visual");
      this.crystalsById = new HashMap<>();
      this.popSamples = new java.util.ArrayList<>();
      this.pendingExplosions = new ConcurrentLinkedQueue<>();
      this.renderListener = this::renderCrystals;
      this.renderListenerRegistered = false;
      this.suppressSpawnAnimationOnInitialFrame = true;
      instance = this;
      PerPacketEvents.register(this::onPacketReceived);
      Hooks.bool0("CrystalView.active", CrystalView::active);
      Hooks.bool1("CrystalView.shouldMute", sound -> shouldMute((SoundInstance)sound));
      if (this.isEnabled()) {
         this.onEnable();
      }
   }

   public boolean isOverlayStyle() {
      return OVERLAY_STYLES.contains(this.style());
   }

   public static boolean active() {
      CrystalView crystalView = instance;
      return crystalView != null && crystalView.isEnabled() && !crystalView.isOverlayStyle();
   }

   public static boolean isNearbyCrystalAt(double x, double y, double z) {
      CrystalView crystalView = instance;
      Minecraft minecraft = Minecraft.getInstance();
      if (crystalView == null || minecraft.level == null) {
         return false;
      }

      for (Entity entity : minecraft.level.entitiesForRendering()) {
         if (entity instanceof EndCrystal && entity.distanceToSqr(x, y, z) < 6.25) {
            return true;
         }
      }

      long nowNanos = System.nanoTime();
      for (CrystalPositionSample sample : crystalView.popSamples) {
         double offsetX = sample.entityX - x;
         double offsetY = sample.entityY - y;
         double offsetZ = sample.entityZ - z;
         if (nowNanos - sample.capturedAtNanos < 800_000_000L
            && offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ < 6.25) {
            return true;
         }
      }
      return false;
   }

   public static boolean shouldHideVanillaParticlesAt(double x, double y, double z) {
      CrystalView crystalView = instance;
      return crystalView != null && crystalView.isEnabled() && crystalView.getSetting("Hide Vanilla Particles", true)
         ? isNearbyCrystalAt(x, y, z)
         : false;
   }

   @Override
   public void onEnable() {
      if (!this.renderListenerRegistered) {
         WorldRenderEvent.register(this.renderListener);
         this.renderListenerRegistered = true;
      }
      this.suppressSpawnAnimationOnInitialFrame = true;
   }

   @Override
   public void onDisable() {
      if (this.renderListenerRegistered) {
         WorldRenderEvent.unregister(this.renderListener);
         this.renderListenerRegistered = false;
      }
      this.crystalsById.clear();
      this.popSamples.clear();
      this.pendingExplosions.clear();
   }

   private void onPacketReceived(EventPacketReceive event) {
      if (this.isEnabled()) {
         Packet packet = event.getPacket();
         if (packet instanceof ClientboundExplodePacket explosionPacket) {
            Vec3 center = explosionPacket.center();
            this.pendingExplosions.add(new double[]{center.x, center.y, center.z});
         }
      }
   }

   private void renderCrystals(PoseStack poseStack, float partialTick) {
      Minecraft minecraft = Minecraft.getInstance();
      if (!this.isEnabled() || minecraft.level == null || minecraft.player == null) {
         this.crystalsById.clear();
         this.popSamples.clear();
         return;
      }

      long nowNanos = System.nanoTime();
      for (CrystalRenderState state : this.crystalsById.values()) {
         state.seenThisFrame = false;
      }

      boolean playSpawnAnimation = !this.suppressSpawnAnimationOnInitialFrame
         && this.getSetting("Spawn Animation", true);
      for (Entity entity : minecraft.level.entitiesForRendering()) {
         if (entity instanceof EndCrystal crystal) {
            CrystalRenderState state = this.crystalsById.computeIfAbsent(
               crystal.getId(), ignored -> new CrystalRenderState(crystal, nowNanos, playSpawnAnimation)
            );
            state.entity = crystal;
            state.seenThisFrame = true;

            double entityX = Mth.lerp(partialTick, crystal.xo, crystal.getX());
            double entityY = Mth.lerp(partialTick, crystal.yo, crystal.getY());
            double entityZ = Mth.lerp(partialTick, crystal.zo, crystal.getZ());
            float ageTicks = crystal.time + partialTick;
            state.entityAgeTicks = ageTicks;
            float bob = Mth.sin(ageTicks * 0.2F) / 2.0F + 0.5F;
            float bobOffset = this.getSetting("Bob", true) ? (bob * bob + bob) * 0.4F * 0.55F : 0.2F;

            state.entityX = entityX;
            state.entityY = entityY;
            state.entityZ = entityZ;
            state.visualX = entityX;
            state.visualY = entityY + 1.2 + bobOffset;
            state.visualZ = entityZ;
            state.rotationRadians = ageTicks * 0.0523599F * this.getSetting("Spin Speed", 1.0F)
               + state.hueOffset * 6.2832F;
         }
      }
      this.suppressSpawnAnimationOnInitialFrame = false;

      while (true) {
         double[] explosionPosition = this.pendingExplosions.poll();
         if (explosionPosition == null) {
            Iterator<CrystalRenderState> states = this.crystalsById.values().iterator();
            while (states.hasNext()) {
               CrystalRenderState state = states.next();
               if (!state.seenThisFrame || state.entity.isRemoved()) {
                  RemovalReason removalReason = state.entity.getRemovalReason();
                  boolean unloaded = removalReason == RemovalReason.UNLOADED_TO_CHUNK
                     || removalReason == RemovalReason.UNLOADED_WITH_PLAYER
                     || removalReason == RemovalReason.CHANGED_DIMENSION;
                  if (!state.popped && !unloaded && minecraft.player.distanceToSqr(state.entityX, state.entityY, state.entityZ) < 16384.0) {
                     this.handleCrystalPop(state, nowNanos);
                  }
                  states.remove();
               }
            }

            float popDuration = this.popDuration();
            this.popSamples.removeIf(sample -> (float)(nowNanos - sample.capturedAtNanos) / 1.0E9F > popDuration);
            CrystalRenderer.draw(this, nowNanos);
            return;
         }

         for (CrystalRenderState state : this.crystalsById.values()) {
            if (!state.popped) {
               double offsetX = state.entityX - explosionPosition[0];
               double offsetY = state.entityY - explosionPosition[1];
               double offsetZ = state.entityZ - explosionPosition[2];
               if (offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ < 1.0) {
                  this.handleCrystalPop(state, nowNanos);
                  break;
               }
            }
         }
      }
   }

   private void handleCrystalPop(CrystalRenderState state, long nowNanos) {
      state.popped = true;
      if (this.getSetting("Pop Effect", true)) {
         this.popSamples.add(new CrystalPositionSample(state, nowNanos));
      }
      this.playPopSound(state.entityX, state.entityY, state.entityZ);
   }

   private void playPopSound(double x, double y, double z) {
      String soundName = this.getSetting("Pop Sound", "Shatter");
      SoundEvent sound = switch (soundName) {
         case "Shatter" -> ClaritySounds.raw("kill.shatter");
         case "Crystal" -> ClaritySounds.raw("hit.crystal");
         case "Glass" -> ClaritySounds.raw("hit.glass2");
         case "Kill Pop" -> ClaritySounds.raw("kill.killpop");
         case "Chime" -> SoundEvents.AMETHYST_BLOCK_RESONATE;
         case "Amethyst" -> SoundEvents.AMETHYST_CLUSTER_BREAK;
         default -> null;
      };
      if (sound != null) {
         Minecraft minecraft = Minecraft.getInstance();
         float volume = this.getSetting("Volume", 1.0F);
         float pitch = 0.94F + (float)Math.random() * 0.12F;
         ClientLevel level = minecraft.level;
         level.playLocalSound(x, y, z, sound, SoundSource.BLOCKS, volume, pitch, false);
      }
   }

   public static boolean shouldMute(SoundInstance sound) {
      CrystalView crystalView = instance;
      if (crystalView != null && crystalView.isEnabled() && crystalView.getSetting("Mute Vanilla Boom", false)) {
         try {
            return "entity.generic.explode".equals(sound.getIdentifier().getPath())
               && isNearbyCrystalAt(sound.getX(), sound.getY(), sound.getZ());
         } catch (Throwable ignored) {
            return false;
         }
      }
      return false;
   }

   public String style() {
      return this.getSetting("Style", "Prism Gem");
   }

   public String colorMode() {
      return this.getSetting("Color Mode", "Theme");
   }

   public String primaryColor() {
      return this.getSetting("Color", "#7AA2F7");
   }

   public String secondaryColor() {
      return this.getSetting("Second Colour", "#3D59A1");
   }

   public float size() {
      return this.getSetting("Size", 1.0F);
   }

   public float glow() {
      return this.getSetting("Glow", 1.0F);
   }

   public boolean throughWalls() {
      return this.getSetting("Through Walls", false);
   }

   public boolean groundRing() {
      return this.getSetting("Ground Ring", true);
   }

   public float popDuration() {
      return this.getSetting("Pop Duration", 0.7F);
   }

   public float popSize() {
      return this.getSetting("Pop Size", 1.0F);
   }
}
