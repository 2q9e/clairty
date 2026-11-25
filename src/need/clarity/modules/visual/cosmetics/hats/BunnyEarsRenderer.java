package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class BunnyEarsRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double a = Math.PI * 2;
   private final HatRenderSettings b;

   public BunnyEarsRenderer() {
      this(HatRenderSettings.a());
   }

   public BunnyEarsRenderer(HatRenderSettings var1) {
      this.b = var1;
   }

   private static double a(double var0) {
      return (0.7 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0 / 0.5)) * Math.sqrt(Math.max(0.0, 1.0 - Math.pow(var0, 4.5)));
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var18;
      if (var1.d) {
         var18 = var1.c;
      } else {
         var18 = 0.0;
      }

      double var6 = var18;

      for (int var8 = 0; var8 < 2; var8++) {
         boolean var22;
         if (var8 == 1) {
            var22 = true;
         } else {
            var22 = false;
         }

         var1.a(var22);
         this.a(var1, var6, var8);
      }

      var1.a(false);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, int var4) {
      int var28 = var1.a;
      int var29 = var1.b;
      double var42;
      if (var1.d) {
         var42 = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(var2, 6.1, var4 * 0.5 + 0.2, 0.2);
      } else {
         var42 = 0.0;
      }

      double var46;
      if (var1.d) {
         var46 = Math.sin(var2 * 1.2 + var4 * 1.9) * 0.012;
      } else {
         var46 = 0.0;
      }

      var1.b();
      var1.a(0.075, -0.012, -0.01);
      var1.d(-0.1);
      double[][] var76 = new double[4][];
      double[] var95 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0);
      var76[0] = var95;
      double[] var100 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.012 + var46, 0.2, -0.03);
      var76[1] = var100;
      double[] var107 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.055 + var46 + 0.05 * var42, 0.42, -0.05 - 0.02 * var42);
      var76[2] = var107;
      double[] var112 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.115 + 0.03 * var42, 0.5 - 0.05 * var42, 0.0);
      var76[3] = var112;
      double[][] var10000 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(9, var76);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var35 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var28, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var28, 0.25), var3),
         0.86 + 0.14 * Math.cos(var1x * (Math.PI * 2))
      );
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var36 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var29, 0.2),
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var29, 0.35),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var3 * 1.2)
      );
      double[][] var77 = var10000;
      DoubleUnaryOperator var78 = var0 -> 0.07 * a(var0);
      DoubleUnaryOperator var94 = var0 -> 0.018 * a(var0) + 0.004 * (1.0 - var0);
      double var16 = 0.7;
      double var20 = 0.5;
      double var24 = 0.86;
      HatVertex.a(var1, var77, var78, var94, 8, var35, var36, var16, var20, var24);
      var1.c();
   }
}
