package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class FoxEarsRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double a = Math.PI * 2;
   private static final int b = -15331057;
   private final HatRenderSettings c;

   public FoxEarsRenderer() {
      this(HatRenderSettings.a());
   }

   public FoxEarsRenderer(HatRenderSettings var1) {
      this.c = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var10;
      if (var1.d) {
         var10 = var1.c;
      } else {
         var10 = 0.0;
      }

      double var6 = var10;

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
      int var24 = var1.a;
      int var25 = var1.b;
      double var97;
      if (var1.d) {
         var97 = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(var2, 5.3 + var4 * 1.1, var4 * 0.55, 0.14);
      } else {
         var97 = 0.0;
      }

      double var50;
      if (var1.d) {
         var50 = 0.04 * Math.sin(var2 * 0.9 + var4 * 2.3);
      } else {
         var50 = 0.0;
      }

      var1.b();
      var1.a(0.135, -0.012, -0.01);
      double var101 = -0.14 + 0.34 * var97;
      double var103 = var101 + var50;
      var1.d(var103);
      var1.c(-0.1 * var97);
      double[][] var110 = new double[3][];
      double[] var173 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0);
      var110[0] = var173;
      double[] var176 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.03, 0.19, -0.02);
      var110[1] = var176;
      double[] var179 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.085, 0.38, -0.055);
      var110[2] = var179;
      double[][] var30 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(6, var110);
      int var31 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var25, 0.55);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var10000 = (var1x, var3) -> {
         double var27 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var3 - 0.58) / 0.22);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var24, -15331057, var27), 0.86 + 0.14 * Math.cos(var1x * (Math.PI * 2))
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var33 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var31, 0.85), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var31, 0.4), Math.min(1.0, var3 * 1.3)
      );
      DoubleUnaryOperator var124 = var0 -> 0.088 * Math.pow(1.0 - var0, 0.85);
      DoubleUnaryOperator var160 = var0 -> 0.024 * Math.pow(1.0 - var0, 0.7);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var204 = var10000;
      double var16 = 0.68;
      double var20 = 0.5;
      double var22 = 0.66;
      HatVertex.a(var1, var30, var124, var160, 8, var204, var33, var16, var20, var22);

      for (int var34 = 0; var34 < 3; var34++) {
         int var35 = 1 + var34;
         double var36 = var35 / 6.0;
         double[] var38 = var30[var35];

         for (byte var39 = -1; var39 <= 1; var39 += 2) {
            double var220 = 0.088 * Math.pow(1.0 - var36, 0.85) * 0.42;
            double var119 = var39;
            double var161 = var220;
            double var121 = var119 * var161;
            double var163 = 0.0;
            double var205 = 0.018000000000000002;
            double[] var42 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var38, var121, var163, var205);
            double[] var10002 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var42, -var39 * 0.006, 0.034, 0.008);
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var219 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var31, 0.9), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var31, 0.6)
            );
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var42, var10002, 0.009, 3, var219);
         }
      }

      var1.c();
   }
}
