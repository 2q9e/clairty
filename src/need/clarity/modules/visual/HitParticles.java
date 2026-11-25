package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.render.ImageParticles;
import need.clarity.render.worldfx.GpuFx;
import need.clarity.render.worldfx.ShapeFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class HitParticles extends ModuleBase {
   private final Random random = new Random();
   private final List<HitParticleOrigin> ringOrigins = new ArrayList<>();
   private final WorldRenderEvent$Listener worldRenderListener = this::renderHitParticles;
   private boolean renderListenerRegistered;

   public HitParticles() {
      super("Hit Particles", "Visual");
      PerAttackEvents.register(this::onAttack);
      if (this.isEnabled()) {
         this.registerWorldRenderListener();
      }
   }

   @Override
   public void onEnable() {
      this.registerWorldRenderListener();
   }

   @Override
   public void onDisable() {
      this.unregisterWorldRenderListener();
      this.ringOrigins.clear();
   }

   private void registerWorldRenderListener() {
      if (!this.renderListenerRegistered) {
         this.renderListenerRegistered = true;
         WorldRenderEvent.register(this.worldRenderListener);
      }
   }

   private void unregisterWorldRenderListener() {
      if (this.renderListenerRegistered) {
         this.renderListenerRegistered = false;
         WorldRenderEvent.unregister(this.worldRenderListener);
      }
   }

   private void onAttack(EventStartAttack event) {
      if (!this.isEnabled()) {
         return;
      }

      Entity target = event.getTarget();
      if (target == null) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) {
         return;
      }

      String particleName = this.getSetting("Particle", "Crit");
      int gpuStyle = GpuFx.hitStyle(particleName);
      if (gpuStyle >= 0) {
         float spread = this.getSetting("Spread", 0.3F);
         GpuFx.addBurst(gpuStyle, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 0.55F + spread);
         if (this.getSetting("Ring", false)) {
            this.addRingOrigin(target);
         }
         return;
      }

      int particleCount = this.getSetting("Count", 10);
      float spread = this.getSetting("Spread", 0.3F);
      float particleSize = Math.max(0.5F, Math.min(3.0F, this.getSetting("Size", 1.0F)));
      int particleColor = ThemeColors.resolveRgb(this.getSetting("Colour", "#FF0000"), 16711680, false);
      String secondParticleName = this.getSetting("Second Particle", "None");
      String primaryTexture = ImageParticles.textureFor(particleName);
      String secondaryTexture = ImageParticles.textureFor(secondParticleName);
      ParticleOptions primaryParticle = primaryTexture == null ? resolveParticleOption(particleName, particleColor, particleSize) : null;

      if (primaryTexture == null && primaryParticle == null) {
         return;
      }

      ParticleOptions secondaryParticle = secondaryTexture == null
         ? resolveParticleOption(secondParticleName, particleColor, particleSize)
         : null;
      boolean hasSecondaryParticle = secondaryTexture != null || secondaryParticle != null;
      int imageColor = ThemeColors.resolveRgb(this.getSetting("Image Colour", "#FFFFFF"), 16777215, false) & 0xFFFFFF;
      double centerX = target.getX();
      double centerY = target.getY() + target.getBbHeight() * 0.5;
      double centerZ = target.getZ();
      double velocityScale = (spread + 0.2) * particleSize;

      for (int index = 0; index < particleCount; index++) {
         double offsetX = (this.random.nextDouble() - 0.5) * spread * 2.0;
         double offsetY = (this.random.nextDouble() - 0.5) * spread * 2.0;
         double offsetZ = (this.random.nextDouble() - 0.5) * spread * 2.0;
         double velocityX = (this.random.nextDouble() - 0.5) * 0.3 * velocityScale;
         double velocityY = this.random.nextDouble() * 0.2 * velocityScale;
         double velocityZ = (this.random.nextDouble() - 0.5) * 0.3 * velocityScale;
         boolean useSecondaryParticle = hasSecondaryParticle && (index & 1) == 1;
         String imageTexture = useSecondaryParticle ? secondaryTexture : primaryTexture;

         if (imageTexture != null) {
            ImageParticles.spawn(
               imageTexture,
               centerX + offsetX,
               centerY + offsetY,
               centerZ + offsetZ,
               velocityX * 20.0,
               velocityY * 20.0 + 0.4,
               velocityZ * 20.0,
               0.45F + this.random.nextFloat() * 0.35F,
               0.22F * particleSize * (0.7F + this.random.nextFloat() * 0.6F),
               3.0F,
               imageColor,
               false
            );
         } else {
            ParticleOptions particle = useSecondaryParticle ? secondaryParticle : primaryParticle;
            ClientLevel level = minecraft.level;
            level.addParticle(
               particle,
               centerX + offsetX,
               centerY + offsetY,
               centerZ + offsetZ,
               velocityX,
               velocityY,
               velocityZ
            );
         }
      }

      if (this.getSetting("Ring", false)) {
         this.addRingOrigin(target);
      }
   }

   private void addRingOrigin(Entity target) {
      Vec3 position = new Vec3(target.getX(), target.getY(), target.getZ());
      this.ringOrigins.add(new HitParticleOrigin(position, System.nanoTime()));
   }

   private void renderHitParticles(PoseStack poseStack, float partialTick) {
      if (!this.isEnabled()) {
         return;
      }

      if (GpuFx.hasBursts()) {
         int gpuStyle = GpuFx.hitStyle(this.getSetting("Particle", "Crit"));
         if (gpuStyle >= 0) {
            int primaryRgb = ThemeColors.resolveRgb(this.getSetting("Colour", "#FF0000"), 16711680, false) & 0xFFFFFF;
            int secondaryRgb = ThemeColors.resolveRgb(this.getSetting("Second Colour", "#FFD36B"), 16765803, true) & 0xFFFFFF;
            int particleCount = this.getSetting("Count", 10) * 2;
            float particleSize = Math.max(0.5F, Math.min(3.0F, this.getSetting("Size", 1.0F)));
            float[] primaryColor = ShapeFx.rgb(primaryRgb);
            float[] secondaryColor = ShapeFx.rgb(secondaryRgb);
            boolean naturalColors = this.getSetting("Natural Colors", true);
            boolean throughWalls = this.getSetting("Through Walls", false);
            GpuFx.renderBursts(gpuStyle, particleCount, particleSize, primaryColor, secondaryColor, naturalColors, throughWalls);
         }
      }

      if (this.ringOrigins.isEmpty()) {
         return;
      }

      double ringLifetimeSeconds = this.getSetting("Ring TTL", 0.6F).floatValue();
      double ringSpeed = this.getSetting("Ring Speed", 7.0F).floatValue();
      double maxRingRadius = this.getSetting("Ring Radius", 2.5F).floatValue();
      int ringPointCount = this.getSetting("Ring Points", 40);
      boolean throughWalls = this.getSetting("Ring Through Walls", true);
      int ringColor = ThemeColors.resolveRgb(this.getSetting("Ring Color", ""), -50373, false);
      long currentTimeNanos = System.nanoTime();

      this.ringOrigins.removeIf(origin -> (currentTimeNanos - origin.createdAtNanos()) / 1.0E9 > ringLifetimeSeconds);
      for (HitParticleOrigin origin : this.ringOrigins) {
         double ageSeconds = (currentTimeNanos - origin.createdAtNanos()) / 1.0E9;
         double radius = ringSpeed * ageSeconds;
         if (!(radius > maxRingRadius)) {
            int alpha = Math.round((float)(1.0 - radius / maxRingRadius) * 220.0F) << 24;
            int argb = alpha | ringColor & 0xFFFFFF;
            ClarityRenderUtils.drawGroundRing(poseStack, origin.position(), radius, argb, throughWalls, ringPointCount);
         }
      }
   }

   private static ParticleOptions resolveParticleOption(String particleName, int color, float size) {
      if (particleName == null || "None".equalsIgnoreCase(particleName)) {
         return null;
      }

      return switch (particleName) {
         case "Enchanted" -> ParticleTypes.ENCHANTED_HIT;
         case "Enchant" -> ParticleTypes.ENCHANT;
         case "Flame" -> ParticleTypes.FLAME;
         case "Soul Flame" -> ParticleTypes.SOUL_FIRE_FLAME;
         case "Heart" -> ParticleTypes.HEART;
         case "Smoke" -> ParticleTypes.SMOKE;
         case "Large Smoke" -> ParticleTypes.LARGE_SMOKE;
         case "Cloud" -> ParticleTypes.CLOUD;
         case "Electric" -> ParticleTypes.ELECTRIC_SPARK;
         case "Lava" -> ParticleTypes.LAVA;
         case "Snowflake" -> ParticleTypes.SNOWFLAKE;
         case "Totem" -> ParticleTypes.TOTEM_OF_UNDYING;
         case "Note" -> ParticleTypes.NOTE;
         case "Dust" -> new DustParticleOptions(color & 0xFFFFFF, size);
         default -> ParticleTypes.CRIT;
      };
   }
}
