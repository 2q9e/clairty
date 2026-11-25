package need.clarity.render;

import java.awt.Color;
import need.clarity.modules.visual.CrystalView;
import need.clarity.modules.visual.CrystalPositionSample;
import need.clarity.modules.visual.CrystalRenderState;
import need.clarity.render.worldfx.WorldFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.world.phys.Vec3;

public final class CrystalRenderer {
   public static final String CRYSTAL = "crystal";
   public static final String POP = "crystalpop";
   private static final float[] R = new float[3];
   private static final float[] U = new float[3];
   private static final float[] F = new float[3];
   private static final long START = System.nanoTime();

   private CrystalRenderer() {
   }

   public static void draw(CrystalView var0, long var1) {
      Vec3 var3 = ClarityRenderUtils.getCameraPos();
      WorldFx.axes(R, U, F);
      float var4 = (float)((var1 - START) / 1.0E9 % 3600.0);
      float[] var5 = new float[3];
      float[] var6 = new float[3];
      colours(var0, var4, var5, var6);
      String var8 = var0.style();

      byte var7 = switch (var8) {
         case "Plasma Orb" -> 1;
         case "Neon Cage" -> 2;
         case "Void Core" -> 3;
         default -> 0;
      };
      float var10 = var0.size();
      float var11 = Math.max(0.1F, var0.popDuration());
      if (var0.isOverlayStyle()) {
         drawOverlay(var0, var1, var3, var4, var5, var6, var11);
      } else {
         drawShapes(var0, var1, var3, var4, var5, var6, var10, var11, var7);
      }

      drawPops(var0, var1, var3, var5, var6, var10, var11);
   }

   private static void drawOverlay(CrystalView var0, long var1, Vec3 var3, float var4, float[] var5, float[] var6, float var7) {
      int var8 = CrystalModelFx.textureId();
      if (var8 != 0) {
         String var10 = var0.style();

         byte var9 = switch (var10) {
            case "Hologram" -> 1;
            case "Galaxy" -> 2;
            case "Glint" -> 3;
            default -> 0;
         };
         float var15 = Math.max(0.2F, var0.glow());
         WorldFx.begin();

         for (CrystalRenderState var12 : var0.crystalsById.values()) {
            if (!var12.popped) {
               float var13 = (float)(var1 - var12.effectStartNanos) / 1.0E9F;
               float var14 = clamp01(var13 / 0.25F) * var15;
               CrystalModelFx.emit(
                  (float)(var12.entityX - var3.x),
                  (float)(var12.entityY - var3.y),
                  (float)(var12.entityZ - var3.z),
                  var12.entityAgeTicks,
                  var14,
                  1.012F,
                  var12.hueOffset
               );
            }
         }

         for (CrystalPositionSample var18 : var0.popSamples) {
            float var19 = clamp01((float)(var1 - var18.capturedAtNanos) / 1.0E9F / var7 / 0.45F);
            if (!(var19 >= 1.0F)) {
               float var20 = 1.0F - (1.0F - var19) * (1.0F - var19);
               CrystalModelFx.emit(
                  (float)(var18.entityX - var3.x),
                  (float)(var18.entityY - var3.y),
                  (float)(var18.entityZ - var3.z),
                  var18.entityAgeTicks,
                  (1.0F - var19) * (1.0F - var19) * var15,
                  1.012F + 0.45F * var20,
                  var18.hueOffset
               );
            }
         }

         WorldFx.flushTextured("crystalskin", var0.throughWalls(), var8, var5x -> {
            var5x.setUniform1f("uTime", var4);
            var5x.setUniform1i("uStyle", var9);
            var5x.setUniform3f("uA", var5[0], var5[1], var5[2]);
            var5x.setUniform3f("uB", var6[0], var6[1], var6[2]);
            var5x.setUniform3f("uCam", (float)var3.x, (float)var3.y, (float)var3.z);
            var5x.setUniform1i("uTex", 0);
         });
      }
   }

   private static void drawShapes(CrystalView var0, long var1, Vec3 var3, float var4, float[] var5, float[] var6, float var7, float var8, int var9) {
      WorldFx.begin();

      for (CrystalRenderState var11 : var0.crystalsById.values()) {
         if (!var11.popped) {
            float var12 = (float)(var1 - var11.effectStartNanos) / 1.0E9F;
            float var13 = outBack(var12 / 0.35F);
            float var14 = clamp01(var12 / 0.18F);
            billboard(
               (float)(var11.visualX - var3.x),
               (float)(var11.visualY - var3.y),
               (float)(var11.visualZ - var3.z),
               0.95F * var7 * Math.max(var13, 1.0F),
               var11.rotationRadians,
               0.0F,
               var7 * var13,
               var14,
               var11.hueOffset
            );
         }
      }

      for (CrystalPositionSample var16 : var0.popSamples) {
         float var18 = clamp01((float)(var1 - var16.capturedAtNanos) / 1.0E9F / var8 / 0.4F);
         if (!(var18 >= 1.0F)) {
            float var19 = var7 * (1.0F + 0.22F * var18);
            billboard(
               (float)(var16.visualX - var3.x),
               (float)(var16.visualY - var3.y),
               (float)(var16.visualZ - var3.z),
               0.95F * var19,
               var16.rotationRadians + var18 * 2.0F,
               var18,
               var19,
               1.0F - var18 * var18,
               var16.hueOffset
            );
         }
      }

      float var17 = var0.glow();
      WorldFx.flush("crystal", var0.throughWalls(), var5x -> {
         var5x.setUniform1f("uTime", var4);
         var5x.setUniform1i("uStyle", var9);
         var5x.setUniform3f("uA", var5[0], var5[1], var5[2]);
         var5x.setUniform3f("uB", var6[0], var6[1], var6[2]);
         var5x.setUniform1f("uGlow", var17);
      });
   }

   private static void drawPops(CrystalView var0, long var1, Vec3 var3, float[] var4, float[] var5, float var6, float var7) {
      if (!var0.popSamples.isEmpty()) {
         WorldFx.begin();
         float var8 = var0.popSize();
         boolean var9 = var0.groundRing();

         for (CrystalPositionSample var11 : var0.popSamples) {
            float var12 = clamp01((float)(var1 - var11.capturedAtNanos) / 1.0E9F / var7);
            quad(
               (float)(var11.visualX - var3.x),
               (float)(var11.visualY - var3.y),
               (float)(var11.visualZ - var3.z),
               R,
               U,
               3.2F * var8 * var6,
               var12,
               var11.hueOffset
            );
            if (var9) {
               float var16 = (float)(var11.entityY - var3.y) + 0.03F;
               quad(
                  (float)(var11.entityX - var3.x),
                  var16,
                  (float)(var11.entityZ - var3.z),
                  new float[]{1.0F, 0.0F, 0.0F},
                  new float[]{0.0F, 0.0F, 1.0F},
                  3.5F * var8 * var6,
                  var12,
                  1.0F + var11.hueOffset
               );
            }
         }

         WorldFx.flush("crystalpop", var0.throughWalls(), var2 -> {
            var2.setUniform3f("uA", var4[0], var4[1], var4[2]);
            var2.setUniform3f("uB", var5[0], var5[1], var5[2]);
            var2.setUniform1f("uIntensity", 1.0F);
         });
      }
   }

   private static void billboard(float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      quadRaw(var0, var1, var2, R, U, var3, var4, var5, var6, var7, var3, var8);
   }

   private static void quad(float var0, float var1, float var2, float[] var3, float[] var4, float var5, float var6, float var7) {
      quadRaw(var0, var1, var2, var3, var4, var5, 1.0F, 1.0F, 1.0F, 1.0F, var6, var7);
   }

   private static void quadRaw(
      float var0, float var1, float var2, float[] var3, float[] var4, float var5, float var6, float var7, float var8, float var9, float var10, float var11
   ) {
      corner(var0, var1, var2, var3, var4, var5, -1.0F, -1.0F, var6, var7, var8, var9, var10, var11);
      corner(var0, var1, var2, var3, var4, var5, 1.0F, -1.0F, var6, var7, var8, var9, var10, var11);
      corner(var0, var1, var2, var3, var4, var5, 1.0F, 1.0F, var6, var7, var8, var9, var10, var11);
      corner(var0, var1, var2, var3, var4, var5, -1.0F, -1.0F, var6, var7, var8, var9, var10, var11);
      corner(var0, var1, var2, var3, var4, var5, 1.0F, 1.0F, var6, var7, var8, var9, var10, var11);
      corner(var0, var1, var2, var3, var4, var5, -1.0F, 1.0F, var6, var7, var8, var9, var10, var11);
   }

   private static void corner(
      float var0,
      float var1,
      float var2,
      float[] var3,
      float[] var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13
   ) {
      WorldFx.vertex(
         var0 + (var3[0] * var6 + var4[0] * var7) * var5,
         var1 + (var3[1] * var6 + var4[1] * var7) * var5,
         var2 + (var3[2] * var6 + var4[2] * var7) * var5,
         var6,
         var7,
         var8,
         var9,
         var10,
         var11,
         var12,
         var13
      );
   }

   private static void colours(CrystalView var0, float var1, float[] var2, float[] var3) {
      String var6 = var0.colorMode();
      int var4;
      int var5;
      switch (var6) {
         case "Custom":
            var4 = ThemeColors.parseHexRgb(var0.primaryColor(), 8037111);
            var5 = ThemeColors.parseHexRgb(var0.secondaryColor(), 4020641);
            break;
         case "Chroma":
            var4 = Color.HSBtoRGB(var1 * 0.08F % 1.0F, 0.6F, 1.0F);
            var5 = Color.HSBtoRGB((var1 * 0.08F + 0.33F) % 1.0F, 0.7F, 0.75F);
            break;
         default:
            var4 = ThemeColors.getAccentRgb();
            var5 = ThemeColors.getAccent2Rgb();
      }

      var2[0] = (var4 >> 16 & 0xFF) / 255.0F;
      var2[1] = (var4 >> 8 & 0xFF) / 255.0F;
      var2[2] = (var4 & 0xFF) / 255.0F;
      var3[0] = (var5 >> 16 & 0xFF) / 255.0F;
      var3[1] = (var5 >> 8 & 0xFF) / 255.0F;
      var3[2] = (var5 & 0xFF) / 255.0F;
   }

   private static float clamp01(float var0) {
      return var0 < 0.0F ? 0.0F : (var0 > 1.0F ? 1.0F : var0);
   }

   private static float outBack(float var0) {
      var0 = clamp01(var0) - 1.0F;
      float var1 = 1.7F;
      return 1.0F + (var1 + 1.0F) * var0 * var0 * var0 + var1 * var0 * var0;
   }
}
