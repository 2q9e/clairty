package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class CatEarsRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double a = Math.PI * 2;
   private final HatRenderSettings b;

   public CatEarsRenderer() {
      this(HatRenderSettings.a());
   }

   public CatEarsRenderer(HatRenderSettings var1) {
      this.b = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var11;
      if (var1.d) {
         var11 = var1.c;
      } else {
         var11 = 0.0;
      }

      double var6 = var11;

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
      int var26 = var1.a;
      int var27 = var1.b;
      double var78;
      if (var1.d) {
         var78 = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(var2, 4.3, var4 * 0.37 + 0.1, 0.09);
      } else {
         var78 = 0.0;
      }

      double var47;
      if (var1.d) {
         var47 = 0.03 * Math.sin(var2 * 1.1 + var4 * 1.7);
      } else {
         var47 = 0.0;
      }

      var1.b();
      var1.a(0.145, -0.012, 0.005);
      double var82 = -0.16 + 0.3 * var78;
      double var84 = var82 + var47;
      var1.d(var84);
      var1.c(0.06 * var78);
      double[][] var91 = new double[3][];
      double[] var138 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0);
      var91[0] = var138;
      double[] var141 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.022, 0.12, 0.005);
      var91[1] = var141;
      double[] var144 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.055, 0.26, -0.012);
      var91[2] = var144;
      double[][] var10000 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(4, var91);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var33 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            var26, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var26, 0.55), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var3 * 1.1)
         ),
         0.86 + 0.14 * Math.cos(var1x * (Math.PI * 2))
      );
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var34 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var27, 0.25), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var27, 0.3), Math.min(1.0, var3 * 1.2)
      );
      double[][] var92 = var10000;
      DoubleUnaryOperator var103 = var0 -> 0.108 * Math.pow(1.0 - var0, 0.9);
      DoubleUnaryOperator var124 = var0 -> 0.03 * Math.pow(1.0 - var0, 0.7);
      double var18 = 0.7;
      double var22 = 0.5;
      double var24 = 0.8;
      HatVertex.a(var1, var92, var103, var124, 8, var33, var34, var18, var22, var24);
      int var35 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var27, 0.7);

      for (int var36 = -1; var36 <= 1; var36++) {
         double[] var37 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.016 * var36, 0.012, 0.034);
         double[] var10002 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var37, 0.008 * var36, 0.05 - 0.008 * Math.abs(var36), 0.012);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var175 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var35, 0.8), var35
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var37, var10002, 0.008, 3, var175);
      }

      var1.c();
   }
}
