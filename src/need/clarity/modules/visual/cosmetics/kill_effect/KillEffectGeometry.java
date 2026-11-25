package need.clarity.modules.visual.cosmetics.kill_effect;

final class KillEffectGeometry {
   static final double a = Math.PI * 2;
   static final double b = 0.03;
   private static final double c = 0.3;
   private static final double d = 0.85;

   private KillEffectGeometry() {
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

   static double a(double var0) {
      return var0 - Math.floor(var0);
   }

   static double a(double var0, double var2, double var4) {
      double var11;
      if (var0 < var2) {
         var11 = var2;
      } else if (var0 > var4) {
         var11 = var4;
      } else {
         var11 = var0;
      }

      return var11;
   }

   static double[] a(KillEffectGroundFunction var0, double var1, double var3, double var5) {
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var3, var0.at(var3, var5) + var1, var5);
   }

   static void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, KillEffectGroundFunction var1, double var2, double var4, double var6, int var8, need.clarity.modules.visual.cosmetics.CosmeticColorSampler var9
   ) {
      if (!(var6 <= var4 + 1.0E-6)) {
         double[][] var30 = new double[var8 + 1][];
         double[][] var31 = new double[var8 + 1][];

         for (int var32 = 0; var32 <= var8; var32++) {
            double var160 = (double)(var32 % var8) / var8 * (Math.PI * 2);
            double var162 = Math.cos(var160);
            double var37 = Math.sin(var160);
            var30[var32] = a(var1, var2, var4 * var162, var4 * var37);
            var31[var32] = a(var1, var2, var6 * var162, var6 * var37);
         }

         for (byte var159 = 0; var159 < var8; var159 += 1) {
            double var33 = (double)var159 / var8;
            double var35 = (double)(var159 + 1) / var8;
            var0.a(
               var30[var159],
               var31[var159],
               var31[var159 + 1],
               var30[var159 + 1],
               var9.at(var33, 0.0),
               var9.at(var33, 1.0),
               var9.at(var35, 1.0),
               var9.at(var35, 0.0)
            );
         }
      }
   }

   static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, KillEffectGroundFunction var1, double var2, double var4, int var6, need.clarity.modules.visual.cosmetics.CosmeticColorSampler var7) {
      if (!(var4 <= 1.0E-6)) {
         double[] var27 = a(var1, var2, 0.0, 0.0);
         double[][] var28 = new double[var6 + 1][];

         for (int var29 = 0; var29 <= var6; var29++) {
            double var30 = (double)(var29 % var6) / var6 * (Math.PI * 2);
            var28[var29] = a(var1, var2, var4 * Math.cos(var30), var4 * Math.sin(var30));
         }

         for (int var120 = 0; var120 < var6; var120++) {
            double var121 = (double)var120 / var6;
            double var32 = (double)(var120 + 1) / var6;
            var0.a(var27, var28[var120], var28[var120 + 1], var7.at(var121, 0.0), var7.at(var121, 1.0), var7.at(var32, 1.0));
         }
      }
   }

   static double a(double[] var0, double var1) {
      int var11 = var0.length;
      if (var11 == 1) {
         return var0[0];
      } else {
         double var12 = a(var1, 0.0, 1.0) * (var11 - 1);
         int var14 = Math.min(var11 - 2, (int)var12);
         double var10000 = var12 - var14;
         double var36 = var0[var14];
         double var56 = var0[var14 + 1] - var0[var14];
         double var66 = var10000;
         double var58 = var56 * var66;
         return var36 + var58;
      }
   }

   static double[] a(double[] var0, double[][] var1, double var2) {
      double[] var15 = new double[var1.length];

      for (int var16 = 0; var16 < var1.length; var16++) {
         var15[var16] = a(var0, var1[var16][0], var1[var16][1], var1[var16][2], var2);
      }

      return var15;
   }

   static void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0,
      KillEffectGroundFunction var1,
      double var2,
      double[] var4,
      double[] var5,
      double[] var6,
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var7
   ) {
      int var26 = var4.length;
      if (var26 >= 2) {
         double[][] var27 = new double[var26][];
         double[][] var28 = new double[var26][];

         for (int var29 = 0; var29 < var26; var29++) {
            int var241 = Math.max(var29 - 1, 0);
            int var32 = Math.min(var29 + 1, var26 - 1);
            double var242 = var4[var32] - var4[var241];
            double var35 = var5[var32] - var5[var241];
            double var37 = Math.hypot(var242, var35);
            double var105;
            if (var37 < 1.0E-9) {
               var105 = 0.0;
            } else {
               var105 = -var35 / var37;
            }

            double var107;
            if (var37 < 1.0E-9) {
               var107 = 1.0;
            } else {
               var107 = var242 / var37;
            }

            double var43 = 0.5 * var6[var29];
            var27[var29] = a(var1, var2, var4[var29] + var105 * var43, var5[var29] + var107 * var43);
            var28[var29] = a(var1, var2, var4[var29] - var105 * var43, var5[var29] - var107 * var43);
         }

         for (byte var240 = 0; var240 < var26 - 1; var240 += 1) {
            double var30 = var240 / (var26 - 1.0);
            double var33 = (var240 + 1) / (var26 - 1.0);
            var0.a(
               var27[var240],
               var28[var240],
               var28[var240 + 1],
               var27[var240 + 1],
               var7.at(0.0, var30),
               var7.at(1.0, var30),
               var7.at(1.0, var33),
               var7.at(0.0, var33)
            );
         }
      }
   }
}
