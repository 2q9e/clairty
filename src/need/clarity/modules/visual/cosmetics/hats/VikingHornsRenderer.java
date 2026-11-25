package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class VikingHornsRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double a = Math.PI * 2;
   private final HatRenderSettings b;

   public VikingHornsRenderer() {
      this(HatRenderSettings.a());
   }

   public VikingHornsRenderer(HatRenderSettings var1) {
      this.b = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var57;
      if (var1.d) {
         var57 = var1.c;
      } else {
         var57 = 0.0;
      }

      double var18 = var57;
      int var20 = var1.a;
      int var21 = var1.b;
      int var22 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var21, 0.45);
      int var23 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var21, 0.2);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var10000 = (var4, var6) -> {
         double var17 = Math.pow(Math.max(0.0, Math.cos((var4 - var18 * 0.22) * (Math.PI * 2))), 5.0) * 0.55;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var22, var23, 0.35 + 0.35 * var6), var17);
      };
      double var61 = -0.105;
      double var87 = -0.025;
      double var8 = 0.345;
      double var12 = Math.PI / 4;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var16 = var10000;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var61, var87, var8, 4, var12, var16, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var25 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var23, 0.25);
      double var165 = Math.PI / 4;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, -0.113, -0.1, 0.352, 4, var165, var25, false);
      double var167 = Math.PI / 4;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, -0.03, -0.017, 0.352, 4, var167, var25, false);
      double[][] var80 = new double[3][];
      double[] var129 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -0.03, -0.245);
      var80[0] = var129;
      double[] var132 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.13, 0.0);
      var80[1] = var132;
      double[] var135 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -0.03, 0.245);
      var80[2] = var135;
      double[][] var10001 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(10, var80);
      DoubleUnaryOperator var10002 = var0 -> 0.018;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var106 = (var2, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var22, var23, 0.5 + 0.5 * Math.cos(var2 * (Math.PI * 2))), 0.95
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var10001, var10002, 5, var106, false, false);

      for (int var26 = 0; var26 < 2; var26++) {
         boolean var78;
         if (var26 == 1) {
            var78 = true;
         } else {
            var78 = false;
         }

         var1.a(var78);
         double[] var187 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.236, -0.065, 0.0);
         double[] var188 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.3, -0.065, 0.0);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var170 = (var2, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var22, var23, 0.4 + 0.4 * Math.cos(var2 * (Math.PI * 2))), 0.95
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var187, var188, 0.068, 0.056, 8, var170, true);
         double[][] var76 = new double[4][];
         double[] var111 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.29, -0.065, 0.0);
         var76[0] = var111;
         double[] var114 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.54, -0.09, 0.0);
         var76[1] = var114;
         double[] var117 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.66, 0.05, 0.03);
         var76[2] = var117;
         double[] var120 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.55, 0.34, 0.08);
         var76[3] = var120;
         double[][] var77 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(12, var76);
         DoubleUnaryOperator var86 = var0 -> 0.05 * Math.pow(1.0 - var0, 0.75) + 0.005;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var122 = (var3, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var20, 0.35),
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var20, 0.15),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.7)
               ),
               0.45 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var5 - 0.65) / 0.35)
                  + 0.5 * need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(var5, need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(var18 * 0.3) * 1.5 - 0.25, 0.1)
            ),
            (0.9 + 0.1 * Math.cos(var5 * (Math.PI * 2) * 6.0)) * (0.88 + 0.12 * Math.cos(var3 * (Math.PI * 2)))
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var77, var86, 6, var122, false, true);
      }

      var1.a(false);
   }
}
