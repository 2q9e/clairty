package need.clarity.modules.visual.player_model;

import com.mojang.blaze3d.vertex.VertexConsumer;

public final class PlayerModelTriangleRenderer {
   private static final double[] a = new double[12];
   private static final int[] b = new int[3];
   private static final double[] c = new double[3];

   private PlayerModelTriangleRenderer() {
   }

   public static void a(VertexConsumer var0, double[] var1, double[] var2, double[][] var3, float var4) {
      byte var22;
      if (a(var1, 4) >= a(var1, 5)) {
         var22 = 4;
      } else {
         var22 = 5;
      }

      a(var0, var1, var2, var3, var22, var4);
      byte var130;
      if (var22 == 4) {
         var130 = 5;
      } else {
         var130 = 4;
      }

      a(var0, var1, var2, var3, var130, var4);
      int[] var12 = b;
      double[] var13 = c;
      var12[0] = 0;
      var12[1] = 2;
      var12[2] = 3;

      for (int var14 = 0; var14 < 3; var14++) {
         var13[var14] = a(var1, var12[var14]);
      }

      for (byte var140 = 1; var140 < 3; var140 += 1) {
         int var15 = var12[var140];
         double var16 = var13[var140];

         int var18;
         for (var18 = var140 - 1; var18 >= 0 && var13[var18] < var16; var18 += -1) {
            var12[var18 + 1] = var12[var18];
            var13[var18 + 1] = var13[var18];
         }

         var12[var18 + 1] = var15;
         var13[var18 + 1] = var16;
      }

      for (byte var141 = 0; var141 < 3; var141 += 1) {
         a(var0, var1, var2, var3, var12[var141], var4);
      }

      a(var0, var1, var2, var3, 1, var4);
      if (a(var1, var3[1])) {
         need.clarity.modules.visual.player_model.AffineMatrix3x4.a(var1, var3[1], a);
         need.clarity.modules.visual.player_model.AffineMatrix3x4.a(var2, a, a);
         need.clarity.modules.visual.player_model.PlayerModelGeometry.b().a(var0, a, var4);
      }
   }

   private static void a(VertexConsumer var0, double[] var1, double[] var2, double[][] var3, int var4, float var5) {
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(var1, var3[var4], a);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(var2, a, a);
      need.clarity.modules.visual.player_model.PlayerModelGeometry.a(var4).a(var0, a, var5);
   }

   private static double a(double[] var0, int var1) {
      double[] var9 = need.clarity.modules.visual.player_model.PlayerModelGeometry.j[var1];
      double var10 = need.clarity.modules.visual.player_model.AffineMatrix3x4.c(var0, var9[0], var9[1], var9[2]);
      double var12 = need.clarity.modules.visual.player_model.AffineMatrix3x4.d(var0, var9[0], var9[1], var9[2]);
      double var14 = need.clarity.modules.visual.player_model.AffineMatrix3x4.e(var0, var9[0], var9[1], var9[2]);
      return var10 * var10 + var12 * var12 + var14 * var14;
   }

   private static boolean a(double[] var0, double[] var1) {
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(var0, var1, a);
      double var8 = a[0] * a[0] + a[4] * a[4] + a[8] * a[8];
      if (var8 < 1.0E-12) {
         return true;
      } else {
         boolean var41;
         if (-(a[2] * a[3] + a[6] * a[7] + a[10] * a[11]) / var8 >= 0.3) {
            var41 = true;
         } else {
            var41 = false;
         }

         return var41;
      }
   }
}
