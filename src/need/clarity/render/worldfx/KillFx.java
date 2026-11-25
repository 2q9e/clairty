package need.clarity.render.worldfx;

import java.util.ArrayList;
import java.util.List;
import need.clarity.util.ClarityRenderUtils;
import net.minecraft.world.phys.Vec3;

public final class KillFx {
   public static final String[] STYLES = new String[]{"Supernova", "Thunderbolt", "Soul Ascend", "Event Horizon", "Light Pillar", "Crystal Burst"};
   private static final float[] LIFE = new float[]{1.3F, 1.0F, 2.2F, 1.7F, 2.2F, 1.2F};
   private static final int[][] NATURAL = new int[][]{
      {16765562, 16738877}, {10475775, 5930239}, {6087167, 2780159}, {11820287, 3807884}, {16770442, 16777215}, {8382719, 13169919}
   };
   private static final List<KillFx$Kill> kills = new ArrayList<>();
   private static int counter = 0;
   private static final float[] R = new float[3];
   private static final float[] U = new float[3];
   private static final float[] F = new float[3];
   private static final float[] uBurst = new float[128];
   private static final float[] uInfo = new float[128];

   private KillFx() {
   }

   public static int style(String var0) {
      if (var0 != null) {
         for (int var1 = 0; var1 < STYLES.length; var1++) {
            if (STYLES[var1].equalsIgnoreCase(var0)) {
               return var1;
            }
         }
      }

      return -1;
   }

   public static void spawn(int var0, double var1, double var3, double var5, float var7, float var8) {
      kills.add(new KillFx$Kill(var0, var1, var3, var5, var7, var8, System.nanoTime(), counter++ * 0.6180339F % 1.0F));

      while (kills.size() > 24) {
         kills.remove(0);
      }
   }

   public static void clear() {
      kills.clear();
   }

   public static void render(float var0, float var1, boolean var2, boolean var3, float[] var4, float[] var5) {
      long var6 = System.nanoTime();
      kills.removeIf(var2x -> (var6 - var2x.t) / 1.0E9 > LIFE[var2x.style]);
      if (!kills.isEmpty()) {
         Vec3 var8 = ClarityRenderUtils.getCameraPos();
         WorldFx.axes(R, U, F);
         float var9 = R[0];
         float var10 = R[2];
         float var11 = (float)Math.sqrt(var9 * var9 + var10 * var10);
         if (var11 < 1.0E-4F) {
            var9 = 1.0F;
            var10 = 0.0F;
         } else {
            var9 /= var11;
            var10 /= var11;
         }

         float var12 = (float)(var6 / 1.0E9 % 3600.0);

         for (int var13 = 0; var13 < STYLES.length; var13++) {
            float[] var14 = var3 ? rgb(NATURAL[var13][0]) : var4;
            float[] var15 = var3 ? rgb(NATURAL[var13][1]) : var5;
            WorldFx.begin();
            int var16 = 0;

            for (KillFx$Kill var18 : kills) {
               if (var18.style == var13) {
                  float var19 = (float)Math.min(1.0, (var6 - var18.t) / 1.0E9 / LIFE[var13]);
                  float var20 = (float)(var18.x - var8.x);
                  float var21 = (float)(var18.y - var8.y);
                  float var22 = (float)(var18.z - var8.z);
                  float var23 = var21 + var18.h * 0.5F;
                  switch (var13) {
                     case 0:
                        bb(var20, var23, var22, 2.2F * var0, 1.3F, var14, var1, var19, 0, var18.seed);
                        ground(var20, var21, var22, 4.0F * var0, 1.25F, var14, var1, var19, 1, var18.seed);
                        break;
                     case 1:
                        upright(var20, var21, var22, var9, var10, 1.6F * var0, 30.0F, var14, var1, var19, 0, var18.seed);
                        ground(var20, var21, var22, 2.0F * var0, 1.25F, var14, var1, var19, 1, var18.seed);
                        break;
                     case 2:
                        upright(var20, var21, var22, var9, var10, 0.9F * var0, var18.h * 2.6F * var0, var14, var1, var19, 0, var18.seed);
                        break;
                     case 3:
                        bb(var20, var23, var22, 1.8F * var0, 1.2F, var14, var1, var19, 0, var18.seed);
                        break;
                     case 4:
                        upright(var20, var21, var22, var9, var10, 0.9F * var0, 24.0F, var14, var1, var19, 0, var18.seed);
                        ground(var20, var21, var22, 1.3F * var0, 1.25F, var14, var1, var19, 1, var18.seed);
                        break;
                     default:
                        bb(var20, var23, var22, 1.4F * var0, 1.0F, var14, var1, var19, 0, var18.seed);
                        if (var16 < 32) {
                           int var25 = var16++;
                           uBurst[var25 * 4] = var20;
                           uBurst[var25 * 4 + 1] = var23;
                           uBurst[var25 * 4 + 2] = var22;
                           uBurst[var25 * 4 + 3] = (float)((var6 - var18.t) / 1.0E9);
                           uInfo[var25 * 4] = var18.seed;
                           uInfo[var25 * 4 + 1] = (0.8F + var18.w) * var0;
                           uInfo[var25 * 4 + 2] = LIFE[var13];
                        }
                  }
               }
            }

            if (!WorldFx.isEmpty()) {
               int var28 = var13;
               WorldFx.flush("killfx", var2, var3x -> {
                  var3x.setUniform1f("uTime", var12);
                  var3x.setUniform1i("uStyle", var28);
                  var3x.setUniform3f("uColor2", var15[0], var15[1], var15[2]);
               });
               if (var16 > 0) {
                  for (int var29 = var16; var29 < 32; var29++) {
                     uBurst[var29 * 4 + 3] = 99.0F;
                  }

                  WorldFx.drawInstanced("burst", var16 * 48, var2, 0, var3x -> {
                     var3x.setUniform4fv("uBurst", uBurst);
                     var3x.setUniform4fv("uInfo", uInfo);
                     var3x.setUniform1i("uPer", 48);
                     var3x.setUniform1i("uStyle", 3);
                     var3x.setUniform1f("uSize", 1.5F * var0);
                     var3x.setUniform3f("uColor1", var14[0], var14[1], var14[2]);
                     var3x.setUniform3f("uColor2", var15[0], var15[1], var15[2]);
                     var3x.setUniform1i("uNatural", 0);
                  });
               }
            }
         }
      }
   }

   private static void bb(float var0, float var1, float var2, float var3, float var4, float[] var5, float var6, float var7, int var8, float var9) {
      quad(var0, var1, var2, R[0], R[1], R[2], U[0], U[1], U[2], var3 * var4, var3 * var4, -var4, -var4, var4, var4, var5, var6, var7, var8 + var9 * 0.99F);
   }

   private static void ground(float var0, float var1, float var2, float var3, float var4, float[] var5, float var6, float var7, int var8, float var9) {
      quad(
         var0,
         var1 + 0.02F,
         var2,
         1.0F,
         0.0F,
         0.0F,
         0.0F,
         0.0F,
         1.0F,
         var3 * var4,
         var3 * var4,
         -var4,
         -var4,
         var4,
         var4,
         var5,
         var6,
         var7,
         var8 + var9 * 0.99F
      );
   }

   private static void upright(
      float var0, float var1, float var2, float var3, float var4, float var5, float var6, float[] var7, float var8, float var9, int var10, float var11
   ) {
      quad(
         var0,
         var1 + var6 * 0.5F,
         var2,
         var3,
         0.0F,
         var4,
         0.0F,
         1.0F,
         0.0F,
         var5,
         var6 * 0.5F,
         -1.0F,
         0.0F,
         1.0F,
         1.0F,
         var7,
         var8,
         var9,
         var10 + var11 * 0.99F
      );
   }

   private static void quad(
      float var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      float var14,
      float[] var15,
      float var16,
      float var17,
      float var18
   ) {
      float[][] var19 = new float[][]{{var11, var12}, {var13, var12}, {var13, var14}, {var11, var14}};
      float[][] var20 = new float[4][];
      float var21 = (var11 + var13) * 0.5F;
      float var22 = (var12 + var14) * 0.5F;
      float var23 = (var13 - var11) * 0.5F;
      float var24 = (var14 - var12) * 0.5F;

      for (int var25 = 0; var25 < 4; var25++) {
         float var26 = (var19[var25][0] - var21) / var23;
         float var27 = (var19[var25][1] - var22) / var24;
         var20[var25] = new float[]{
            var0 + var3 * var9 * var26 + var6 * var10 * var27,
            var1 + var4 * var9 * var26 + var7 * var10 * var27,
            var2 + var5 * var9 * var26 + var8 * var10 * var27
         };
      }

      int[] var30 = new int[]{0, 1, 2, 0, 2, 3};

      for (int var29 : var30) {
         WorldFx.vertex(var20[var29][0], var20[var29][1], var20[var29][2], var19[var29][0], var19[var29][1], var15[0], var15[1], var15[2], var16, var17, var18);
      }
   }

   private static float[] rgb(int var0) {
      return new float[]{(var0 >> 16 & 0xFF) / 255.0F, (var0 >> 8 & 0xFF) / 255.0F, (var0 & 0xFF) / 255.0F};
   }
}
