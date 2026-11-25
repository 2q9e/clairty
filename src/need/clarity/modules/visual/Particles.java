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
import need.clarity.util.OpaqueControlFlow;

public class Particles extends ModuleBase {
   public static Particles a;
   private final WorldRenderEvent$Listener b = this::a;
   private final long c = System.nanoTime();
   private double d = 0.0;
   private long e = 0L;

   public Particles() {
      super("Particles", "Visual");
      a = this;
      if (this.isEnabled()) {
         WorldRenderEvent.register(this.b);
      }
   }

   @Override
   public void onEnable() {
      WorldRenderEvent.register(this.b);
   }

   @Override
   public void onDisable() {
      WorldRenderEvent.unregister(this.b);
   }

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         int var18 = GpuFx.skyStyle(this.getSetting("Particle", "Snowflake"));
         if (var18 >= 0) {
            long var19 = System.nanoTime();
            double var55;
            if (this.e == 0L) {
               var55 = 0.0;
            } else {
               var55 = Math.min(0.1, (var19 - this.e) / 1.0E9);
            }

            this.e = var19;
            double var60 = this.d;
            double var64 = (var60 + var55) % 3600.0;
            this.d = var64;
            float var10000 = this.getSetting("Fall Speed", 0.05F);
            int var24 = ThemeColors.resolveRgb(this.getSetting("Colour", "#8FD3FF"), 9425919, false) & 16777215;
            int var25 = ThemeColors.resolveRgb(this.getSetting("Second Colour", "#FF9AE6"), 16751334, true) & 16777215;
            int var102 = this.getSetting("Density", 2500);
            int var92 = Math.min(12000, var102);
            int var74 = Math.max(100, var92);
            float var96 = this.getSetting("Radius", 16.0F);
            float var107 = this.getSetting("Height", 8.0F);
            float var117 = var10000 / 0.05F;
            float var125 = this.getSetting("Particle Size", 1.0F);
            float[] var127 = a(var24);
            float[] var130 = a(var25);
            boolean var133 = this.getSetting("Natural Colors", true);
            float var135 = Math.max(0.05F, Math.min(1.0F, this.getSetting("Opacity", 1.0F)));
            boolean var142 = this.getSetting("Land On Blocks", true);
            float var150 = (float)this.d;
            GpuFx.sky(var18, var74, var96, var107, var117, var125, var127, var130, var133, var135, var142, var150);
         }
      }
   }

   private static float[] a(int var0) {
      float[] var5 = new float[3];
      float var11 = (var0 >> 16 & 0xFF) / 255.0F;
      var5[0] = var11;
      float var16 = (var0 >> 8 & 0xFF) / 255.0F;
      var5[1] = var16;
      float var20 = (var0 & 0xFF) / 255.0F;
      var5[2] = var20;
      return var5;
   }

   @Override
   public void onTick() {
      Minecraft var29 = Minecraft.getInstance();
      if (var29 != null && var29.player != null && var29.level != null) {
         String var30 = this.getSetting("Particle", "Snowflake");
         if (GpuFx.skyStyle(var30) >= 0) {
            if (this.getSetting("Land On Blocks", true)) {
               GpuFx.tickHeightmap();
            }
         } else {
            String var31 = ImageParticles.textureFor(var30);
            ParticleOptions var140;
            if (var31 == null) {
               var140 = this.a();
            } else {
               var140 = null;
            }

            ParticleOptions var32 = var140;
            if (var31 != null || var140 != null) {
               int var33 = this.getSetting("Rate", 4);
               float var34 = this.getSetting("Radius", 16.0F);
               float var35 = this.getSetting("Height", 8.0F);
               float var36 = this.getSetting("Fall Speed", 0.05F);
               double var37 = var29.player.getX();
               double var39 = var29.player.getY();
               double var41 = var29.player.getZ();
               float var43 = this.getSetting("Image Size", 0.18F);
               int var44 = ThemeColors.resolveRgb(this.getSetting("Image Colour", "#FFFFFF"), 16777215, false) & 16777215;
               float var45 = (float)Math.max(0.5, Math.min(10.0, (var35 + 1.0) / Math.max(0.01, var36 * 20.0)));

               for (int var46 = 0; var46 < var33; var46++) {
                  double var47 = (Math.random() - 0.5) * 2.0 * var34;
                  double var49 = (Math.random() - 0.5) * 2.0 * var34;
                  double var51 = var39 + Math.random() * var35;
                  if (var31 != null) {
                     double var53 = 0.25;
                     ImageParticles.spawn(
                        var31,
                        var37 + var47,
                        var51,
                        var41 + var49,
                        (Math.random() - 0.5) * var53,
                        var36 * 20.0,
                        (Math.random() - 0.5) * var53,
                        var45,
                        var43 * (0.7F + (float)Math.random() * 0.6F),
                        0.0F,
                        var44,
                        true
                     );
                  } else {
                     var29.level.addParticle(var32, var37 + var47, var51, var41 + var49, 0.0, var36, 0.0);
                  }
               }
            }
         }
      }
   }

   private ParticleOptions a() {
      String var4 = this.getSetting("Particle", "Snowflake");
      byte var5 = -1;
      int var61 = var4.hashCode() ^ 1669987675;
      switch (OpaqueControlFlow.transformSwitchKey(var61)) {
         case 18379376:
            if (var4.equals("Dust")) {
               var5 = 0;
            }
            break;
         case 18777937:
            if (var4.equals("Note")) {
               var5 = 7;
            }
            break;
         case 18779529:
            if (var4.equals("None")) {
               var5 = 10;
            }
            break;
         case 18970301:
            if (var4.equals("Lava")) {
               var5 = 6;
            }
            break;
         case 54797799:
            if (var4.equals("Soul Flame")) {
               var5 = 2;
            }
            break;
         case 138341342:
            if (var4.equals("Totem")) {
               var5 = 8;
            }
            break;
         case 143774702:
            if (var4.equals("Flame")) {
               var5 = 1;
            }
            break;
         case 149200013:
            if (var4.equals("Heart")) {
               var5 = 3;
            }
            break;
         case 181343500:
            if (var4.equals("Cloud")) {
               var5 = 4;
            }
            break;
         case 195980037:
            if (var4.equals("End Rod")) {
               var5 = 9;
            }
            break;
         case 212048857:
            if (var4.equals("Electric")) {
               var5 = 5;
            }
      }

      var61 = var5 ^ 1714679952;

      return switch (OpaqueControlFlow.transformSwitchKey(var61)) {
         case 100975633 -> ParticleTypes.LAVA;
         case 100975635 -> ParticleTypes.ELECTRIC_SPARK;
         case 100975637 -> ParticleTypes.TOTEM_OF_UNDYING;
         case 100975639 -> ParticleTypes.NOTE;
         case 100975641 -> null;
         case 100975643 -> ParticleTypes.END_ROD;
         case 100975652 -> ParticleTypes.CRIT;
         case 100975657 -> ParticleTypes.SOUL_FIRE_FLAME;
         case 100975659 -> ParticleTypes.FLAME;
         case 100975661 -> ParticleTypes.CLOUD;
         case 100975663 -> ParticleTypes.HEART;
         default -> ParticleTypes.SNOWFLAKE;
      };
   }
}
