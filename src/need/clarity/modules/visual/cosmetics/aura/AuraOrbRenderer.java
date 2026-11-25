package need.clarity.modules.visual.cosmetics.aura;

public final class AuraOrbRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int a = 12;
   private static final double b = 0.055;
   private static final double c = 0.2;
   private static final double d = 0.9;
   private final AuraOrbitSettings e;

   public AuraOrbRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraOrbitSettings.a());
   }

   public AuraOrbRenderer(AuraOrbitSettings var1) {
      this.e = var1;
   }

   private static double a(double var0, double var2) {
      return 0.2 * Math.sin(3.0 * var0 + var2 * 0.9);
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      int var18 = this.e.a(12);
      int var19 = this.e.b(var18);
      byte var144;
      if (var19 == 2) {
         var144 = 8;
      } else if (var19 == 1) {
         var144 = 6;
      } else {
         var144 = 5;
      }

      byte var20 = var144;
      byte var146;
      if (var19 == 2) {
         var146 = 4;
      } else {
         var146 = 3;
      }

      byte var21 = var146;
      byte var145;
      if (var19 == 2) {
         var145 = 6;
      } else if (var19 == 1) {
         var145 = 4;
      } else {
         var145 = 3;
      }

      byte var22 = var145;
      byte var143;
      if (var19 == 2) {
         var143 = 4;
      } else {
         var143 = 3;
      }

      byte var23 = var143;
      double var59;
      if (var1.d) {
         var59 = var1.c;
      } else {
         var59 = 0.0;
      }

      double var24 = var59;
      double var26 = this.e.f();
      double var28 = this.e.b();

      for (int var30 = 0; var30 < var18; var30++) {
         int var142;
         if (var30 % 2 == 0) {
            var142 = var1.a;
         } else {
            var142 = var1.b;
         }

         int var31 = var142;
         int var77;
         if (var30 % 2 == 0) {
            var77 = var1.b;
         } else {
            var77 = var1.a;
         }

         int var32 = var77;
         double var33 = this.e.a(var30, var18);
         double[] var35 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var26 * Math.sin(var33), a(var33, var24), var26 * Math.cos(var33));
         double var36 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1.d(), var35[0], var35[1], var35[2], var1.a());
         if (!(var36 <= 0.02)) {
            double[][] var38 = new double[var22 + 1][];

            for (int var39 = 0; var39 <= var22; var39++) {
               double var366 = var33 - var28 * 0.9 * var39 / var22;
               var38[var39] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var26 * Math.sin(var366), a(var366, var24), var26 * Math.cos(var366));
            }

            for (byte var363 = 0; var363 < var22; var363 += 1) {
               int capturedStart = var23;
               int capturedCount = var22;
               double var10001 = 0.030250000000000003 * (1.0 - (double)var363 / var22) + 0.003;
               double var43 = 0.030250000000000003 * (1.0 - (double)(var363 + 1) / var22) + 0.003;
               double[] var164 = var38[var363];
               double[] var200 = var38[var363 + 1];
               double var230 = var10001;
               need.clarity.modules.visual.cosmetics.CosmeticColorSampler var335 = (var6, var8) -> {
                  double var18x = (capturedStart + var8) / capturedCount;
                  return need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                        need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var31, var32, var18x), 0.25),
                        0.75 * Math.pow(1.0 - var18x, 1.4)
                     ),
                     var36
                  );
               };
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var164, var200, var230, var43, var23, var335, false);
            }

            double var117;
            if (var1.d) {
               var117 = 1.0 + 0.1 * Math.sin(var24 * 3.0 + var30 * 1.3);
            } else {
               var117 = 1.0;
            }

            double var368 = 0.055 * var117;
            int var370 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var31, 0.35);
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
               var1,
               var35[0],
               var35[1],
               var35[2],
               var368,
               var20,
               var21,
               need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
                  (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var370, 0.35), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var370, 0.65), var3
                  ),
                  var36
               )
            );
            double var10000 = 0.16 + 0.08 * need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, 2.2, var30 * 1.7);
            double var171 = var35[0];
            double var236 = var35[1];
            double var295 = var35[2];
            double var333 = var368 * 2.1;
            double var359 = var10000;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var356 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
               (var3, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var31, 0.3), var359), var36
            );
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var171, var236, var295, var333, var20, var21, var356);
         }
      }
   }
}
