package need.clarity.modules.visual.cosmetics.target_esp;

public final class ChevronLockOnRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final int a = 4;
   private static final int b = 3;
   private static final double c = 0.62;
   private static final double d = 0.7;
   private final TargetEffectSettings e;

   public ChevronLockOnRenderer() {
      this(TargetEffectSettings.a());
   }

   public ChevronLockOnRenderer(TargetEffectSettings var1) {
      this.e = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var96;
      if (var1.d) {
         var96 = var1.c;
      } else {
         var96 = 0.0;
      }

      double var21 = this.e.e();
      double var23 = this.e.f();
      double var25 = 1.0 - var21;
      double var27 = (Math.PI * 2) * this.e.k() * 0.25 - var25 * 1.4 * this.e.d();
      double var120;
      if (var1.d) {
         var120 = 0.03 * var23 * Math.sin(var96 * 1.6);
      } else {
         var120 = 0.0;
      }

      double var29 = var120;
      double var31 = 0.2 * var23 + 0.17 * Math.min(this.e.i(), 1.0);
      double var33 = TargetEffectMath.a(0.24 * this.e.j(), 0.14, 0.7) * var23;
      double var35 = 0.15 * var23;
      double var37 = this.e.b() + 0.16 * var23;
      double var39 = 0.017 * var23;
      double var41 = 0.03 * var23;
      double var43 = Math.sin(0.62);
      double var45 = Math.cos(0.62);
      double[] var47 = var1.d();
      double var48 = var1.a();
      double var285;
      if (var1.d) {
         var285 = TargetEffectMath.a(var96 / 0.7);
      } else {
         var285 = 0.0;
      }

      double var50 = var285;

      for (int var52 = 0; var52 < 4; var52++) {
         double var53 = var27 + (Math.PI * 2) * var52 / 4.0;
         double[] var180 = new double[3];
         double var465 = Math.cos(var53);
         var180[0] = var465;
         double var467 = 0.0;
         var180[1] = var467;
         double var471 = Math.sin(var53);
         var180[2] = var471;
         double[] var55 = var180;
         double[] var182 = new double[3];
         double var477 = -Math.sin(var53);
         var182[0] = var477;
         double var479 = 0.0;
         var182[1] = var479;
         double var483 = Math.cos(var53);
         var182[2] = var483;
         double[] var56 = var182;

         for (int var57 = 0; var57 < 3; var57++) {
            double var382 = (2 - var57) / 3.0;
            double var60 = TargetEffectMath.a(var50 - var382);
            double var287;
            if (var1.d) {
               var287 = Math.exp(-5.0 * var60);
            } else if (var57 == 0) {
               var287 = 1.0;
            } else {
               var287 = 0.3;
            }

            double var64 = var37 + var57 * var35 - 0.05 * var23 * var287 + var25 * 1.6 * var23;
            double var68 = var31 * var43;
            double var70 = var31 * var45;
            double[] var219 = new double[3];
            double var488 = var55[0] * var64;
            var219[0] = var488;
            var219[1] = var29;
            double var495 = var55[2] * var64;
            var219[2] = var495;
            double[] var72 = var219;
            double[] var221 = new double[3];
            double var502 = var55[0] * (var64 + var68) + var56[0] * var70;
            var221[0] = var502;
            var221[1] = var29;
            double var511 = var55[2] * (var64 + var68) + var56[2] * var70;
            var221[2] = var511;
            double[] var223 = new double[3];
            double var518 = var55[0] * (var64 + var68) - var56[0] * var70;
            var223[0] = var518;
            var223[1] = var29;
            double var527 = var55[2] * (var64 + var68) - var56[2] * var70;
            var223[2] = var527;
            double var75 = var21 * TargetEffectMath.a(var47, var219[0], var219[1], var219[2], var48) * (1.0 - 0.14 * var57);
            if (!(var75 < 0.01)) {
               double var10000 = var57 / 2.0;
               int var239 = var1.a;
               int var292 = var1.b;
               double var425 = 0.85;
               double var655 = var10000;
               double var427 = var425 * var655;
               int var79 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var239, var292, var427);
               int var81 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var79, 0.25 + 0.55 * var287), Math.min(1.0, 0.7 + 0.3 * var287) * var75
               );
               int var82 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var79, var1.b, 0.5), (0.62 + 0.25 * var287) * var75
               );
               int var83 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var79, (0.42 + 0.36 * var287) * var75);
               int var84 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var79, 0.16 * var75);
               double var85 = var33 * 0.5;
               double[][] var257 = new double[][]{var221, var223};

               for (double[] var90 : var257) {
                  double[] var266 = new double[3];
                  double var567 = var72[0];
                  var266[0] = var567;
                  double var572 = var72[1] - var85;
                  var266[1] = var572;
                  double var575 = var72[2];
                  var266[2] = var575;
                  double[] var268 = new double[3];
                  double var578 = var72[0];
                  var268[0] = var578;
                  double var583 = var72[1] + var85;
                  var268[1] = var583;
                  double var586 = var72[2];
                  var268[2] = var586;
                  double[] var270 = new double[3];
                  double var589 = var90[0];
                  var270[0] = var589;
                  double var594 = var90[1] - var85;
                  var270[1] = var594;
                  double var597 = var90[2];
                  var270[2] = var597;
                  double[] var272 = new double[3];
                  double var600 = var90[0];
                  var272[0] = var600;
                  double var605 = var90[1] + var85;
                  var272[1] = var605;
                  double var608 = var90[2];
                  var272[2] = var608;
                  var1.a(var266, var270, var272, var268, var83, var84, var84, var83);
                  TargetEffectMath.a(var1, var266, var270, var39, var81, var82, false);
                  TargetEffectMath.a(var1, var268, var272, var39, var81, var82, false);
               }

               TargetEffectMath.a(
                  var1,
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var72[0], var72[1] - var85, var72[2]),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var72[0], var72[1] + var85, var72[2]),
                  var41,
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var81, 0.9),
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var81, 0.25),
                  true
               );
            }
         }
      }
   }
}
