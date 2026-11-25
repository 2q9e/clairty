package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.render.ImageParticles;
import need.clarity.render.worldfx.GpuFx;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

public class Particles extends ModuleBase {
   public static Particles instance;
   private final WorldRenderEvent$Listener renderListener = this::renderGpuParticles;
   private double skyAnimationTimeSeconds = 0.0;
   private long lastRenderNanos = 0L;

   public Particles() {
      super("Particles", "Visual");
      instance = this;
      if (this.isEnabled()) {
         WorldRenderEvent.register(this.renderListener);
      }
   }

   @Override
   public void onEnable() {
      WorldRenderEvent.register(this.renderListener);
   }

   @Override
   public void onDisable() {
      WorldRenderEvent.unregister(this.renderListener);
   }

   private void renderGpuParticles(PoseStack poseStack, float partialTick) {
      if (this.isEnabled()) {
         int skyStyleId = GpuFx.skyStyle(this.getSetting("Particle", "Snowflake"));
         if (skyStyleId >= 0) {
            long nowNanos = System.nanoTime();
            double deltaSeconds;
            if (this.lastRenderNanos == 0L) {
               deltaSeconds = 0.0;
            } else {
               deltaSeconds = Math.min(0.1, (nowNanos - this.lastRenderNanos) / 1.0E9);
            }

            this.lastRenderNanos = nowNanos;
            this.skyAnimationTimeSeconds = (this.skyAnimationTimeSeconds + deltaSeconds) % 3600.0;
            float fallSpeed = this.getSetting("Fall Speed", 0.05F);
            int primaryRgb = ThemeColors.resolveRgb(this.getSetting("Colour", "#8FD3FF"), 9425919, false) & 16777215;
            int secondaryRgb = ThemeColors.resolveRgb(this.getSetting("Second Colour", "#FF9AE6"), 16751334, true) & 16777215;
            int density = Math.max(100, Math.min(12000, this.getSetting("Density", 2500)));
            float radius = this.getSetting("Radius", 16.0F);
            float height = this.getSetting("Height", 8.0F);
            float fallSpeedMultiplier = fallSpeed / 0.05F;
            float particleSize = this.getSetting("Particle Size", 1.0F);
            float[] primaryColor = rgbComponents(primaryRgb);
            float[] secondaryColor = rgbComponents(secondaryRgb);
            boolean useNaturalColors = this.getSetting("Natural Colors", true);
            float opacity = Math.max(0.05F, Math.min(1.0F, this.getSetting("Opacity", 1.0F)));
            boolean landOnBlocks = this.getSetting("Land On Blocks", true);
            float animationTime = (float)this.skyAnimationTimeSeconds;
            GpuFx.sky(
               skyStyleId,
               density,
               radius,
               height,
               fallSpeedMultiplier,
               particleSize,
               primaryColor,
               secondaryColor,
               useNaturalColors,
               opacity,
               landOnBlocks,
               animationTime
            );
         }
      }
   }

   private static float[] rgbComponents(int rgb) {
      float red = (rgb >> 16 & 0xFF) / 255.0F;
      float green = (rgb >> 8 & 0xFF) / 255.0F;
      float blue = (rgb & 0xFF) / 255.0F;
      return new float[] {red, green, blue};
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.player != null && minecraft.level != null) {
         String particleStyle = this.getSetting("Particle", "Snowflake");
         if (GpuFx.skyStyle(particleStyle) >= 0) {
            if (this.getSetting("Land On Blocks", true)) {
               GpuFx.tickHeightmap();
            }
         } else {
            String texturePath = ImageParticles.textureFor(particleStyle);
            ParticleOptions vanillaParticle = texturePath == null ? this.getVanillaParticle(particleStyle) : null;
            if (texturePath != null || vanillaParticle != null) {
               int spawnRate = this.getSetting("Rate", 4);
               float radius = this.getSetting("Radius", 16.0F);
               float height = this.getSetting("Height", 8.0F);
               float fallSpeed = this.getSetting("Fall Speed", 0.05F);
               double playerX = minecraft.player.getX();
               double playerY = minecraft.player.getY();
               double playerZ = minecraft.player.getZ();
               float imageSize = this.getSetting("Image Size", 0.18F);
               int imageRgb = ThemeColors.resolveRgb(this.getSetting("Image Colour", "#FFFFFF"), 16777215, false) & 16777215;
               float imageLifetime = (float)Math.max(0.5, Math.min(10.0, (height + 1.0) / Math.max(0.01, fallSpeed * 20.0)));

               for (int particleIndex = 0; particleIndex < spawnRate; particleIndex++) {
                  double offsetX = (Math.random() - 0.5) * 2.0 * radius;
                  double offsetZ = (Math.random() - 0.5) * 2.0 * radius;
                  double particleY = playerY + Math.random() * height;
                  if (texturePath != null) {
                     double imageDrift = 0.25;
                     ImageParticles.spawn(
                        texturePath,
                        playerX + offsetX,
                        particleY,
                        playerZ + offsetZ,
                        (Math.random() - 0.5) * imageDrift,
                        fallSpeed * 20.0,
                        (Math.random() - 0.5) * imageDrift,
                        imageLifetime,
                        imageSize * (0.7F + (float)Math.random() * 0.6F),
                        0.0F,
                        imageRgb,
                        true
                     );
                  } else {
                     minecraft.level.addParticle(vanillaParticle, playerX + offsetX, particleY, playerZ + offsetZ, 0.0, fallSpeed, 0.0);
                  }
               }
            }
         }
      }
   }

   private ParticleOptions getVanillaParticle(String particleStyle) {
      return switch (particleStyle) {
         case "Dust" -> ParticleTypes.CRIT;
         case "Flame" -> ParticleTypes.FLAME;
         case "Soul Flame" -> ParticleTypes.SOUL_FIRE_FLAME;
         case "Heart" -> ParticleTypes.HEART;
         case "Cloud" -> ParticleTypes.CLOUD;
         case "Electric" -> ParticleTypes.ELECTRIC_SPARK;
         case "Lava" -> ParticleTypes.LAVA;
         case "Note" -> ParticleTypes.NOTE;
         case "Totem" -> ParticleTypes.TOTEM_OF_UNDYING;
         case "End Rod" -> ParticleTypes.END_ROD;
         case "None" -> null;
         default -> ParticleTypes.SNOWFLAKE;
      };
   }
}
