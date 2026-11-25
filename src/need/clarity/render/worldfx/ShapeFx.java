package need.clarity.render.worldfx;

import need.clarity.util.ClarityRenderUtils;
import net.minecraft.world.phys.Vec3;

public final class ShapeFx {
   public static final String[] TARGET = new String[]{
      "Plasma Ring", "Reticle", "Vortex", "Energy Shield", "Marker", "Triangle Slice", "Reaper", "Shatter Lock"
   };
   public static final String[] AURA = new String[]{"Plasma Shield", "Flame Aura", "Galaxy Ring", "Spirit Orbs", "Rising Sparks"};
   private static final float[] R = new float[3];
   private static final float[] U = new float[3];
   private static final float[] F = new float[3];
   private static float alpha = 1.0F;

   private ShapeFx() {
   }

   public static int comboStyle(String var0) {
      int var1 = targetStyle(var0);
      return var1 >= 5 ? var1 - 5 : -1;
   }

   public static int targetStyle(String var0) {
      return indexOf(TARGET, var0);
   }

   public static int auraStyle(String var0) {
      return indexOf(AURA, var0);
   }

   public static void target(
      int var0,
      double var1,
      double var3,
      double var5,
      float var7,
      float var8,
      float[] var9,
      float[] var10,
      float var11,
      float var12,
      float var13,
      boolean var14
   ) {
      Vec3 var15 = ClarityRenderUtils.getCameraPos();
      WorldFx.axes(R, U, F);
      float var16 = (float)(var1 - var15.x);
      float var17 = (float)(var3 - var15.y);
      float var18 = (float)(var5 - var15.z);
      float var19 = Math.max(var8, var7);
      WorldFx.begin();
      switch (var0) {
         case 0:
            float var40 = (var7 * 0.7F + 0.35F) * 1.25F;
            quad(var16, var17 + 0.02F, var18, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, var40, var40, -1.25F, -1.25F, 1.25F, 1.25F, var9);
            break;
         case 1:
            float var39 = var19 * 0.62F * 1.3F * (1.0F + (1.0F - var13) * 0.8F);
            quad(var16, var17 + var8 * 0.5F, var18, R[0], R[1], R[2], U[0], U[1], U[2], var39, var39, -1.3F, -1.3F, 1.3F, 1.3F, var9);
            break;
         case 2:
            float var38 = var7 * 0.85F + 0.1F;
            float var42 = var8 * 1.2F;
            byte var43 = 24;

            for (int var45 = 0; var45 < 24; var45++) {
               double var47 = (Math.PI * 2) * var45 / 24;
               double var48 = (Math.PI * 2) * (var45 + 1) / 24;
               float var49 = var16 + (float)Math.cos(var47) * var38;
               float var50 = var18 + (float)Math.sin(var47) * var38;
               float var30 = var16 + (float)Math.cos(var48) * var38;
               float var31 = var18 + (float)Math.sin(var48) * var38;
               float var32 = (float)var45 / 24;
               float var33 = (float)(var45 + 1) / 24;
               v(var49, var17, var50, var32, 0.0F, var9);
               v(var30, var17, var31, var33, 0.0F, var9);
               v(var30, var17 + var42, var31, var33, 1.0F, var9);
               v(var49, var17, var50, var32, 0.0F, var9);
               v(var30, var17 + var42, var31, var33, 1.0F, var9);
               v(var49, var17 + var42, var50, var32, 1.0F, var9);
            }
            break;
         case 3:
            float var37 = var19 * 0.62F;
            quad(var16, var17 + var8 * 0.5F, var18, R[0], R[1], R[2], U[0], U[1], U[2], var37, var37, -1.0F, -1.0F, 1.0F, 1.0F, var9);
            break;
         case 4:
            float var36 = 0.364F;
            quad(var16, var17 + var8 + 0.55F, var18, R[0], R[1], R[2], U[0], U[1], U[2], var36, var36, -1.3F, -1.3F, 1.3F, 1.3F, var9);
            break;
         case 5:
         case 6:
            float var34 = R[0];
            float var21 = R[2];
            float var22 = (float)Math.sqrt(var34 * var34 + var21 * var21);
            if (var22 < 1.0E-4F) {
               var34 = 1.0F;
               var21 = 0.0F;
            } else {
               var34 /= var22;
               var21 /= var22;
            }

            float var23 = F[0];
            float var24 = F[2];
            float var25 = (float)Math.sqrt(var23 * var23 + var24 * var24);
            if (var25 < 1.0E-4F) {
               var23 = 0.0F;
               var24 = 1.0F;
            } else {
               var23 /= var25;
               var24 /= var25;
            }

            float var26 = 0.6F;
            float var27 = (float)Math.cos(var26);
            float var28 = (float)Math.sin(var26);
            float var29 = (var7 * 0.9F + 0.5F) * 1.3F;
            quad(var16, var17 + var8 * 0.55F, var18, var34, 0.0F, var21, var23 * var27, var28, var24 * var27, var29, var29, -1.3F, -1.3F, 1.3F, 1.3F, var9);
            break;
         case 7:
            float var20 = var19 * 0.62F * 1.3F;
            quad(var16, var17 + var8 * 0.5F, var18, R[0], R[1], R[2], U[0], U[1], U[2], var20, var20, -1.3F, -1.3F, 1.3F, 1.3F, var9);
      }

      WorldFx.flush("target", var14, var5x -> {
         var5x.setUniform1f("uTime", var11);
         var5x.setUniform1i("uStyle", var0);
         var5x.setUniform3f("uColor2", var10[0], var10[1], var10[2]);
         var5x.setUniform1f("uFlash", var12);
         var5x.setUniform1f("uIn", var13);
      });
   }

   public static void aura(
      int var0,
      double var1,
      double var3,
      double var5,
      float var7,
      float var8,
      float var9,
      int var10,
      float[] var11,
      float[] var12,
      float var13,
      float var14,
      boolean var15
   ) {
      if (var0 != 3 && var0 != 4) {
         Vec3 var16 = ClarityRenderUtils.getCameraPos();
         WorldFx.axes(R, U, F);
         float var17 = (float)(var1 - var16.x);
         float var18 = (float)(var3 - var16.y);
         float var19 = (float)(var5 - var16.z);
         float[] var20 = new float[]{var11[0], var11[1], var11[2]};
         alpha = var13;
         WorldFx.begin();
         switch (var0) {
            case 0:
               float var28 = 1.05F * var8;
               quad(var17, var18 + var7 * 0.5F, var19, R[0], R[1], R[2], U[0], U[1], U[2], var28, var28, -1.0F, -1.0F, 1.0F, 1.0F, var20);
               break;
            case 1:
               float var26 = R[0];
               float var22 = R[2];
               float var23 = (float)Math.sqrt(var26 * var26 + var22 * var22);
               if (var23 < 1.0E-4F) {
                  var26 = 1.0F;
                  var22 = 0.0F;
                  var23 = 1.0F;
               }

               var26 /= var23;
               var22 /= var23;
               float var24 = 1.0F * var8;
               float var25 = 1.4F * var8;
               quad(var17, var18 + var25 - 0.05F, var19, var26, 0.0F, var22, 0.0F, 1.0F, 0.0F, var24, var25, -1.0F, 0.0F, 1.0F, 1.0F, var20);
               break;
            case 2:
               float var21 = 1.5F * var8 * 1.2F;
               quad(var17, var18 + var7 * 0.5F, var19, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, var21, var21, -1.2F, -1.2F, 1.2F, 1.2F, var20);
         }

         alpha = 1.0F;
         WorldFx.flush("aura", var15, var3x -> {
            var3x.setUniform1f("uTime", var14);
            var3x.setUniform1i("uStyle", var0);
            var3x.setUniform3f("uColor2", var12[0], var12[1], var12[2]);
         });
      } else {
         GpuFx.auraParticles(
            var0 == 3 ? 0 : 1,
            var1,
            var3,
            var5,
            var7,
            var9 * var8,
            var0 == 3 ? Math.max(1, var10) : Math.round(140.0F * var8),
            var8,
            var11,
            var12,
            var13,
            var14,
            var15
         );
      }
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
      float[] var15
   ) {
      float var16 = (var11 + var13) * 0.5F;
      float var17 = (var12 + var14) * 0.5F;
      float var18 = var0;
      float var19 = var1;
      float var20 = var2;
      float[][] var21 = new float[4][];
      float[][] var22 = new float[][]{{var11, var12}, {var13, var12}, {var13, var14}, {var11, var14}};

      for (int var23 = 0; var23 < 4; var23++) {
         float var24 = (var22[var23][0] - var16) / ((var13 - var11) * 0.5F);
         float var25 = (var22[var23][1] - var17) / ((var14 - var12) * 0.5F);
         var21[var23] = new float[]{
            var18 + var3 * var9 * var24 + var6 * var10 * var25,
            var19 + var4 * var9 * var24 + var7 * var10 * var25,
            var20 + var5 * var9 * var24 + var8 * var10 * var25
         };
      }

      v(var21[0][0], var21[0][1], var21[0][2], var11, var12, var15);
      v(var21[1][0], var21[1][1], var21[1][2], var13, var12, var15);
      v(var21[2][0], var21[2][1], var21[2][2], var13, var14, var15);
      v(var21[0][0], var21[0][1], var21[0][2], var11, var12, var15);
      v(var21[2][0], var21[2][1], var21[2][2], var13, var14, var15);
      v(var21[3][0], var21[3][1], var21[3][2], var11, var14, var15);
   }

   private static void v(float var0, float var1, float var2, float var3, float var4, float[] var5) {
      WorldFx.vertex(var0, var1, var2, var3, var4, var5[0], var5[1], var5[2], alpha, 0.0F, 0.0F);
   }

   private static int indexOf(String[] var0, String var1) {
      if (var1 != null) {
         for (int var2 = 0; var2 < var0.length; var2++) {
            if (var0[var2].equalsIgnoreCase(var1)) {
               return var2;
            }
         }
      }

      return -1;
   }

   public static float[] rgb(int var0) {
      return new float[]{(var0 >> 16 & 0xFF) / 255.0F, (var0 >> 8 & 0xFF) / 255.0F, (var0 & 0xFF) / 255.0F};
   }
}
