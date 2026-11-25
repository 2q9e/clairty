package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class LaurelWreathRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double a = 0.268;
   static final double b = 0.05;
   static final int c = 15;
   private static final double d = Math.PI * 2;
   private final HatRenderSettings e;

   public LaurelWreathRenderer() {
      this(HatRenderSettings.a());
   }

   public LaurelWreathRenderer(HatRenderSettings var1) {
      this.e = var1;
   }

   private static double[] a(double var0) {
      double var10 = Math.toRadians(165.0 - 143.0 * var0);
      double var10000 = 0.036 + 0.024 * Math.cos(var10) + 0.006 * Math.sin(var0 * (Math.PI * 2) * 3.0);
      double var14 = 0.268 + 0.008 * Math.sin(var0 * (Math.PI * 2) * 2.5);
      double var32 = var14 * Math.sin(var10);
      double var53 = var10000;
      double var77 = var14 * Math.cos(var10);
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var32, var53, var77);
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var30;
      if (var1.d) {
         var30 = var1.c;
      } else {
         var30 = 0.0;
      }

      double var18 = var30;
      int var20 = var1.a;
      int var21 = var1.b;
      var1.b();
      double var3 = 0.0;
      double var90;
      if (this.e.i()) {
         var90 = 0.05;
      } else {
         var90 = 0.0;
      }

      double var8 = 0.0;
      var1.a(var3, var90, var8);

      for (int var22 = 0; var22 < 2; var22++) {
         boolean var68;
         if (var22 == 1) {
            var68 = true;
         } else {
            var68 = false;
         }

         var1.a(var68);
         this.a(var1, var18, var20, var21, var22);
      }

      var1.a(false);
      double var214 = 0.028;
      double var23 = -0.272;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var213 = (var1x, var3x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var21, 0.75 + 0.35 * var3x);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, var214, var23, 0.022, 5, 3, var213);

      for (byte var25 = -1; var25 <= 1; var25 += 2) {
         double[][] var74 = new double[3][];
         double[] var101 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.006 * var25, var214 - 0.005, var23 - 0.006);
         var74[0] = var101;
         double[] var106 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.03 * var25, var214 - 0.08, var23 - 0.012);
         var74[1] = var106;
         double[] var111 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.022 * var25, var214 - 0.2, var23 - 0.006);
         var74[2] = var111;
         double[][] var26 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(6, var74);
         if (var1.d) {
            for (int var27 = 1; var27 < var26.length; var27++) {
               double[] var63 = var26[var27];
               double var84 = var63[0] + var25 * 0.01 * (var27 / 6.0) * Math.sin(var18 * 1.7 + var27 * 0.6 + var25);
               var63[0] = var84;
            }
         }

         double[] var165 = new double[3];
         double var199 = 1.0;
         var165[0] = var199;
         double var201 = 0.0;
         var165[1] = var201;
         double var203 = 0.0;
         var165[2] = var203;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var167 = (var1x, var3x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var21, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var21, 0.35), var3x),
            0.82 + 0.3 * (1.0 - Math.abs(2.0 * var1x - 1.0))
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var26, 0.046, 0.034, var165, var167);
      }

      var1.c();
   }

   private static double[] a(double[] var0, double var1) {
      double[] var12 = new double[3];
      double var19 = var0[0] * Math.cos(var1) + var0[2] * Math.sin(var1);
      var12[0] = var19;
      double var22 = var0[1];
      var12[1] = var22;
      double var31 = -var0[0] * Math.sin(var1) + var0[2] * Math.cos(var1);
      var12[2] = var31;
      return var12;
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, int var4, int var5, int var6) {
      double[][] var23 = new double[16][];

      for (int var24 = 0; var24 <= 15; var24++) {
         var23[var24] = a(var24 / 15.0);
      }

      int var691 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var4, 0.5);
      DoubleUnaryOperator var10002 = var0 -> 0.0105 * (1.0 - 0.35 * var0);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var494 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
         var691, 0.85 + 0.25 * Math.cos(var1x * (Math.PI * 2))
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var23, var10002, 3, var494, false, false);
      double[] var78 = new double[3];
      double var386 = 0.0;
      var78[0] = var386;
      double var388 = 1.0;
      var78[1] = var388;
      double var390 = 0.0;
      var78[2] = var390;
      double[] var25 = var78;

      for (int var26 = 0; var26 < 15; var26++) {
         double var27 = (var26 + 0.5) / 15.0;
         double[] var29 = a(var27);
         double var30 = 0.03333333333333333;
         double[] var32 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(a(Math.min(1.0, var27 + var30)), a(Math.max(0.0, var27 - var30)))
         );
         double var33 = Math.toRadians(165.0 - 143.0 * var27);
         double[] var107 = new double[3];
         double var398 = Math.sin(var33);
         var107[0] = var398;
         double var400 = 0.0;
         var107[1] = var400;
         double var404 = Math.cos(var33);
         var107[2] = var404;
         double[] var35 = var107;
         double var36 = 0.09 + 0.02 * Math.sin(Math.PI * var27);
         double var38 = 0.043;
         double var118;
         if (var1.d) {
            var118 = 0.07 * Math.sin(var2 * 1.5 + var26 * 0.9 + var6 * 1.3);
         } else {
            var118 = 0.0;
         }

         double var40 = var118;
         double[] var42 = a(var32, Math.toRadians(36.0) + var118);
         double[] var43 = a(var32, Math.toRadians(-36.0) + var118);
         if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var42, var107) < need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var43, var107)) {
            double[] var10000 = var42;
            var42 = var43;
            var43 = var10000;
         }

         for (byte var692 = 0; var692 < 3; var692 += 1) {
            if (var692 != 2 || var26 % 2 != 1) {
               double[] var220;
               if (var692 == 0) {
                  var220 = (double[])var42.clone();
               } else if (var692 == 1) {
                  var220 = (double[])var43.clone();
               } else {
                  var220 = a(var32, var40 * 0.6);
               }

               double var350 = var220[1];
               double var542;
               if (var692 == 2) {
                  var542 = 0.95;
               } else {
                  var542 = 0.55;
               }

               double var352 = var350 + var542;
               var220[1] = var352;
               double[] var695 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var220);
               double var216;
               if (var692 == 2) {
                  var216 = 0.78;
               } else {
                  var216 = 1.0;
               }

               double[] var48 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var695, var25));
               double[] var49 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var48, var695));
               if (var49[1] < 0.0) {
                  double[] var161 = new double[3];
                  double var426 = -var49[0];
                  var161[0] = var426;
                  double var431 = -var49[1];
                  var161[1] = var431;
                  double var436 = -var49[2];
                  var161[2] = var436;
                  var49 = var161;
               }

               double var210;
               if (var692 == 0) {
                  var210 = 0.004;
               } else if (var692 == 1) {
                  var210 = -0.004;
               } else {
                  var210 = 0.0;
               }

               double[] var52 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var29, var35[0] * var210, 0.002, var35[2] * var210);
               double var53 = var36 * var216;
               double var55 = 0.42 * var53;
               double var57 = var38 * var216 * 0.5;
               double var59 = 0.26 * var38 * var216;
               double[] var61 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var52, var695[0] * var55, var695[1] * var55, var695[2] * var55);
               double[] var696 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
                  var61, var48[0] * var57 + var49[0] * var59, var48[1] * var57 + var49[1] * var59, var48[2] * var57 + var49[2] * var59
               );
               double[] var63 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
                  var61, -var48[0] * var57 + var49[0] * var59, -var48[1] * var57 + var49[1] * var59, -var48[2] * var57 + var49[2] * var59
               );
               double[] var64 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var52, var695[0] * var53, var695[1] * var53, var695[2] * var53);
               double var65 = (var6 + var27) / 2.0 + var692 * 0.03;
               int var67 = HatMeshPrimitives.a(var4, var65, 0.05, var2, 0.1);
               int var68 = HatMeshPrimitives.a(var4, var65, 0.5, var2, 0.1);
               int var69 = HatMeshPrimitives.a(var4, var65, 0.95, var2, 0.1);
               double[] var385 = var696;
               int var639 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var68, 0.86);
               int var682 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var68, 1.12);
               var1.a(var52, var385, var64, var63, var67, var639, var69, var682);
            }
         }

         if (var26 % 4 == 3) {
            double var218;
            if (var1.d) {
               var218 = 0.9 + 0.1 * Math.sin(var2 * 2.0 + var26 + var6);
            } else {
               var218 = 1.0;
            }

            double var693 = var218;
            double var10001 = var29[0] - var35[0] * 0.016;
            double var697 = var29[1] + 0.01;
            double var10003 = var29[2] - var35[2] * 0.016;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var690 = (var3, var5x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var5, var693 * (0.75 + 0.45 * var5x));
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var10001, var697, var10003, 0.0125, 5, 3, var690);
         }
      }
   }
}
