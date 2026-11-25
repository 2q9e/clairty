package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class DemonHornsRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int a = 10;
   static final int b = 6;
   private static final double c = Math.PI * 2;
   private final HatRenderSettings d;

   public DemonHornsRenderer() {
      this(HatRenderSettings.a());
   }

   public DemonHornsRenderer(HatRenderSettings var1) {
      this.d = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var16;
      if (var1.d) {
         var16 = var1.c;
      } else {
         var16 = 0.0;
      }

      double var10 = var16;
      double var12 = 0.5 + 0.5 * Math.sin(var16 * 2.2);

      for (int var14 = 0; var14 < 2; var14++) {
         boolean var32;
         if (var14 == 1) {
            var32 = true;
         } else {
            var32 = false;
         }

         var1.a(var32);
         this.a(var1, var10, var12, var14);
      }

      var1.a(false);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, int var6) {
      int var26 = var1.a;
      int var27 = var1.b;
      double[][] var97 = new double[4][];
      double[] var205 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.13, -0.03, 0.03);
      var97[0] = var205;
      double[] var208 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.2, 0.13, 0.02);
      var97[1] = var208;
      double[] var211 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.37, 0.27, 0.05);
      var97[2] = var211;
      double[] var214 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.22, 0.45, 0.13);
      var97[3] = var214;
      double[][] var28 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(10, var97);
      double[] var29 = var28[10];
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var10000 = (var4x, var6x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var26, 0.55), var26, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var6x / 0.55)
            ),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var27, 0.15 + 0.25 * var4),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var6x - 0.55) / 0.45)
         ),
         (0.84 + 0.16 * Math.cos(var6x * (Math.PI * 2) * 5.0)) * (0.88 + 0.12 * Math.cos(var4x * (Math.PI * 2)))
      );
      DoubleUnaryOperator var130 = var0 -> 0.056 * Math.pow(1.0 - var0, 0.85) + 0.004;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var215 = var10000;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var28, var130, 6, var215, false, true);
      double[] var31 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var28, 0);
      double[] var328 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var28[0], -var31[0] * 0.05, -var31[1] * 0.05, -var31[2] * 0.05);
      double[] var33 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var28[0], var31[0] * 0.045, var31[1] * 0.045, var31[2] * 0.045);
      int var34 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var26, 0.6);
      double[] var118 = var328;
      double var187 = 0.076;
      double var248 = 0.062;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var307 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
         var34, 0.82 + 0.18 * Math.cos(var1x * (Math.PI * 2))
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var118, var33, var187, var248, 8, var307, true);
      double var35 = 1.0 + 0.2 * var4;
      double var10001 = var29[0];
      double var10002 = var29[1] + 0.006;
      double var10003 = var29[2];
      double var10004 = 0.026 * var35;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var321 = (var3, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var27, 0.45), 0.5 + 0.3 * var4
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var10001, var10002, var10003, var10004, 8, 4, var321);

      for (int var37 = 0; var37 < 3; var37++) {
         double var38 = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(var2 * 0.55 + var37 / 3.0 + var6 * 0.17);
         double var40 = var38 * 5.0 + var37 * 2.0;
         double var42 = (1.0 - var38) * Math.min(1.0, var38 * 6.0) * 0.9;
         var10001 = var29[0] + 0.02 * Math.sin(var40);
         var10002 = var29[1] + 0.03 + var38 * 0.2;
         var10003 = var29[2] + 0.02 * Math.cos(var40);
         var10004 = 0.011 * (1.0 - 0.5 * var38);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var327 = (var3, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var27, 0.55), var42
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var10001, var10002, var10003, var10004, 4, 2, var327);
      }
   }
}
