package need.clarity.modules.visual.cosmetics.hats;

public final class UnicornHornRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double a = 0.56;
   static final double b = 0.062;
   static final double c = 0.32;
   private static final double d = Math.PI * 2;
   private final HatRenderSettings e;

   public UnicornHornRenderer() {
      this(HatRenderSettings.a());
   }

   public UnicornHornRenderer(HatRenderSettings var1) {
      this.e = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var134;
      if (var1.d) {
         var134 = var1.c;
      } else {
         var134 = 0.0;
      }

      double var29 = var134;
      int var31 = var1.a;
      int var32 = var1.b;
      double var33 = 0.5 + 0.5 * Math.sin(var134 * 2.0);
      var1.b();
      var1.a(0.0, -0.03, 0.17);
      var1.c(0.32);
      double var16 = 2.2;
      double var19 = 0.16;
      int var0 = -1592772;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var357 = (var4, var6) -> {
         double var23 = 0.5 + 0.5 * Math.cos(3.0 * var4 * (Math.PI * 2) - 13.823007675795091 * var6);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var32, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var31, 0.35), var23),
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var31, 0.7),
                  0.15
               ),
               0.55 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var6 - 0.55) / 0.45) + 0.12 * var33 * var6
            ),
            0.72 + 0.28 * var23
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.062, 0.56, 3, var16, var19, 9, 12, var357);
      double[] var10001 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -0.02, 0.0);
      double[] var10002 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.05, 0.0);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var333 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
         var0, 0.8 + 0.25 * Math.cos(var1x * (Math.PI * 2)) + 0.1 * var3
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var10001, var10002, 0.072, 0.066, 8, var333, true);
      var10001 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.05, 0.0);
      var10002 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.062, 0.0);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var335 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var0, 0.25), 0.9
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var10001, var10002, 0.074, 0.074, 8, var335, true);
      double var10004 = 0.017 * (1.0 + 0.2 * var33);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var352 = (var3, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var31, 0.6), 0.35 + 0.25 * var33
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.56, 0.0, var10004, 8, 4, var352);
      double var36 = var134 * this.e.h() * 4.0;

      for (int var38 = 0; var38 < 3; var38++) {
         double var39 = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(var29 * 0.33 + var38 / 3.0);
         double var41 = 0.06 + var39 * 0.4600000000000001;
         double var43 = 0.1 + 0.03 * Math.sin(var39 * (Math.PI * 2) * 2.0 + var38);
         double var45 = var36 * (Math.PI * 2) + var38 * 2.1 + var39 * 3.0;
         double var47 = 0.052 * Math.sin(Math.PI * var39);
         if (!(var47 < 0.004)) {
            int var136;
            if (var38 == 1) {
               var136 = var32;
            } else {
               var136 = var31;
            }

            double var151 = 0.75;
            int var49 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var136, var151), 0.95 * Math.sin(Math.PI * var39));
            double var50 = var29 * 1.4 + var38;

            for (int var52 = 0; var52 < 2; var52++) {
               var1.b().a(var43 * Math.cos(var45), var41, var43 * Math.sin(var45)).b(var50 + var52 * Math.PI / 2.0).c(Math.PI / 2);
               double var320 = var47 * 0.22;
               double var338 = Math.PI / 4;
               need.clarity.modules.visual.cosmetics.CosmeticColorSampler var348 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var49);
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 4, var47, var320, var338, var348);
               var1.c();
            }
         }
      }

      var1.c();
   }
}
