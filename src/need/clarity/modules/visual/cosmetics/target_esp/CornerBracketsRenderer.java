package need.clarity.modules.visual.cosmetics.target_esp;

public final class CornerBracketsRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double a = 2.4;
   private static final double b = 0.026;
   private static final double c = 0.062;
   private static final double d = 0.052;
   private final TargetEffectSettings e;

   public CornerBracketsRenderer() {
      this(TargetEffectSettings.a());
   }

   public CornerBracketsRenderer(TargetEffectSettings var1) {
      this.e = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var79;
      if (var1.d) {
         var79 = var1.c;
      } else {
         var79 = 0.0;
      }

      double var27 = this.e.e();
      double var29 = this.e.f();
      double var227;
      if (var1.d) {
         var227 = Math.exp(-7.0 * TargetEffectMath.a(var79 / 2.4));
      } else {
         var227 = 0.0;
      }

      double var31 = var227;
      double var225;
      if (var1.d) {
         var225 = 0.01 * Math.sin(var79 * 1.9);
      } else {
         var225 = 0.0;
      }

      double var35 = var225 + 0.075 * var227 + (1.0 - var27) * 0.55;
      double var37 = this.e.b() + var35;
      double var39 = this.e.c() + var35;
      double var41 = this.e.b() + var35;
      double var43 = a(0.72 * var37, 0.14, 0.7 * var29);
      double var45 = a(0.72 * var41, 0.14, 0.7 * var29);
      double var47 = a(0.6 * var39, 0.16, 0.7 * var29);
      double var49 = 0.026 * var29;
      double var51 = 0.062 * var29;
      double var53 = 0.052 * var29;
      double[] var55 = var1.d();
      double var56 = var1.a();
      int var58 = 0;

      for (byte var59 = -1; var59 <= 1; var59 += 2) {
         for (byte var60 = -1; var60 <= 1; var60 += 2) {
            for (byte var61 = -1; var61 <= 1; var61 += 2) {
               double[] var62 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var59 * var37, var60 * var39, var61 * var41);
               double var63 = 0.8 + 0.2 * TargetEffectMath.a(var1, 2.3, var58 * 0.9) + 0.3 * var31;
               double var65 = var27 * TargetEffectMath.a(var55, var62[0], var62[1], var62[2], var56);
               var58++;
               if (!(var65 < 0.01)) {
                  int var10000 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, Math.min(1.0, 0.3 + 0.45 * var31));
                  int var182 = var1.a;
                  int var235 = var10000;
                  double var340 = 0.5;
                  int var68 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var182, var235, var340), Math.min(1.0, 0.95 * var63) * var65
                  );
                  int var69 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var1.b, 0.6 * var65);
                  int var70 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var1.a, 0.3 * var63 * var65);
                  int var71 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var1.b, 0.05 * var65);
                  double[][] var195 = new double[3][];
                  double[] var388 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var62[0] - var59 * var43, var62[1], var62[2]);
                  var195[0] = var388;
                  double[] var392 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var62[0], var62[1] - var60 * var47, var62[2]);
                  var195[1] = var392;
                  double[] var396 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var62[0], var62[1], var62[2] - var61 * var45);
                  var195[2] = var396;

                  for (double[] var76 : var195) {
                     TargetEffectMath.a(var1, var62, var76, var49, var68, var69, true);
                     TargetEffectMath.a(var1, var62, var76, var51, var70, var71, true);
                  }

                  int var624 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.6 + 0.3 * var31), Math.min(1.0, 0.95 * var63) * var65
                  );
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
                     var1,
                     var62[0] - var53,
                     var62[1] - var53,
                     var62[2] - var53,
                     var62[0] + var53,
                     var62[1] + var53,
                     var62[2] + var53,
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var624, 0.85),
                     var624
                  );
                  int var625 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.3), (0.18 + 0.25 * var31) * var65);
                  double var626 = var53 * 1.9;
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
                     var1, var62[0] - var626, var62[1] - var626, var62[2] - var626, var62[0] + var626, var62[1] + var626, var62[2] + var626, var625, var625
                  );
               }
            }
         }
      }
   }

   private static double a(double var0, double var2, double var4) {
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
}
