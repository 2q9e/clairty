package need.clarity.modules.visual.cosmetics.target_esp;

final class TargetEffectMath {
   static final double a = Math.PI * 2;
   private static final double b = 0.3;
   private static final double c = 0.85;

   private TargetEffectMath() {
   }

   static double a(double[] var0, double var1, double var3, double var5, double var7) {
      if (var0 == null) {
         return 1.0;
      } else {
         double var15 = var0[0] - var1;
         double var17 = var0[1] - var3;
         double var19 = var0[2] - var5;
         return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((Math.sqrt(var15 * var15 + var17 * var17 + var19 * var19) * var7 - 0.3) / 0.55);
      }
   }

   static double a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3) {
      double var14;
      if (var0.d) {
         var14 = 0.5 + 0.5 * Math.sin(var0.c * var1 + var3);
      } else {
         var14 = 0.5;
      }

      return var14;
   }

   static double a(double var0) {
      return var0 - Math.floor(var0);
   }

   static double a(double var0, double var2, double var4) {
      double var14;
      if (var0 < var2) {
         var14 = var2;
      } else if (var0 > var4) {
         var14 = var4;
      } else {
         var14 = var0;
      }

      return var14;
   }

   static double[][] a(double[] var0) {
      double[] var22;
      if (Math.abs(var0[1]) < 0.9) {
         var22 = new double[3];
         double var5 = 0.0;
         var22[0] = var5;
         double var32 = 1.0;
         var22[1] = var32;
         double var34 = 0.0;
         var22[2] = var34;
      } else {
         var22 = new double[3];
         double var39 = 1.0;
         var22[0] = var39;
         double var41 = 0.0;
         var22[1] = var41;
         double var43 = 0.0;
         var22[2] = var43;
      }

      double[] var9 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var0, var22));
      double[][] var20 = new double[][]{var9, null};
      double[] var38 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var0, var9);
      var20[1] = var38;
      return var20;
   }

   static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double[] var1, double[] var2, double var3, int var5, int var6, boolean var7) {
      double[][] var24 = a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var2, var1)));
      double[][] var25 = new double[4][];
      double[][] var26 = new double[4][];
      double[] var45 = new double[4];
      double var11 = 1.0;
      var45[0] = var11;
      double var137 = -1.0;
      var45[1] = var137;
      double var139 = -1.0;
      var45[2] = var139;
      double var141 = 1.0;
      var45[3] = var141;
      double[] var27 = var45;
      double[] var47 = new double[4];
      double var143 = 1.0;
      var47[0] = var143;
      double var145 = 1.0;
      var47[1] = var145;
      double var147 = -1.0;
      var47[2] = var147;
      double var149 = -1.0;
      var47[3] = var149;
      double[] var28 = var47;

      for (int var29 = 0; var29 < 4; var29++) {
         double var30 = var27[var29] * var3;
         double var33 = var28[var29] * var3;
         var25[var29] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var1[0] + var24[0][0] * var30 + var24[1][0] * var33,
            var1[1] + var24[0][1] * var30 + var24[1][1] * var33,
            var1[2] + var24[0][2] * var30 + var24[1][2] * var33
         );
         var26[var29] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var2[0] + var24[0][0] * var30 + var24[1][0] * var33,
            var2[1] + var24[0][1] * var30 + var24[1][1] * var33,
            var2[2] + var24[0][2] * var30 + var24[1][2] * var33
         );
      }

      double[] var63 = new double[4];
      double var153 = 1.0;
      var63[0] = var153;
      double var155 = 0.72;
      var63[1] = var155;
      double var157 = 0.58;
      var63[2] = var157;
      double var159 = 0.86;
      var63[3] = var159;
      double[] var322 = var63;

      for (byte var323 = 0; var323 < 4; var323 += 1) {
         int var32 = var323 + 1 & 3;
         int var325 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var5, var322[var323]);
         int var35 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var6, var322[var323]);
         var0.a(var25[var323], var25[var32], var26[var32], var26[var323], var325, var325, var35, var35);
      }

      if (var7) {
         int var10000 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var6, 1.1);
         double[] var97 = var26[0];
         double[] var136 = var26[1];
         double[] var166 = var26[2];
         double[] var209 = var26[3];
         int var222 = var10000;
         var0.a(var97, var136, var166, var209, var222);
      }
   }
}
