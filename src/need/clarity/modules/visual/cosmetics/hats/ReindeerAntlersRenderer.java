package need.clarity.modules.visual.cosmetics.hats;

import java.util.ArrayList;
import java.util.function.DoubleUnaryOperator;

public final class ReindeerAntlersRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double a = Math.PI * 2;
   private final HatRenderSettings b;

   public ReindeerAntlersRenderer() {
      this(HatRenderSettings.a());
   }

   public ReindeerAntlersRenderer(HatRenderSettings var1) {
      this.b = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var109;
      if (var1.d) {
         var109 = var1.c;
      } else {
         var109 = 0.0;
      }

      double var22 = var109;
      int var24 = var1.a;
      int var25 = var1.b;
      need.clarity.modules.visual.cosmetics.CosmeticMeshState var44 = new need.clarity.modules.visual.cosmetics.CosmeticMeshState();
      need.clarity.modules.visual.cosmetics.CosmeticMeshState var26 = var44;
      var44.a = 1;
      var44.b = 3;
      var44.c = 9;
      var44.d = 4;
      var44.e = 5;
      var44.l = 0.32;
      var44.g = 0.38;
      var44.h = 0.88;
      var44.i = 0.7;
      var44.j = 0.36;
      var44.k = 0.8;
      var44.m = 1.7;
      double[] var131 = new double[3];
      double var4 = 0.0;
      var131[0] = var4;
      double var220 = 0.1;
      var131[1] = var220;
      double var222 = 1.0;
      var131[2] = var222;
      var44.p = var131;
      double[] var133 = new double[3];
      double var224 = 0.0;
      var133[0] = var224;
      double var226 = 0.0;
      var133[1] = var226;
      double var228 = 1.0;
      var133[2] = var228;
      var44.q = var133;
      double[] var135 = new double[3];
      double var230 = 0.0;
      var135[0] = var230;
      double var232 = 0.35;
      var135[1] = var232;
      double var234 = -0.35;
      var135[2] = var234;
      var44.r = var135;
      var44.o = 0.2;
      var44.f = 3;
      ArrayList var62 = new ArrayList();
      ArrayList var27 = var62;
      var44.t = (var1x, var2) -> var62.add(var1x);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler3D var28 = (var1x, var2, var4x) -> {
         double var10000 = (var1x + var4x) / 2.0;
         int var29x = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var24, 0.55);
         int var34x = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var24, 0.15);
         double var47 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var10000 * 1.3);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var29x, var34x, var47), 0.86 + 0.14 * Math.cos(var2 * (Math.PI * 2))
         );
      };

      for (int var29 = 0; var29 < 2; var29++) {
         boolean var143;
         if (var29 == 1) {
            var143 = true;
         } else {
            var143 = false;
         }

         var1.a(var143);
         var27.clear();
         double[] var10002 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.12, -0.02, -0.03);
         double[] var196 = new double[3];
         double var292 = 0.4;
         var196[0] = var292;
         double var294 = 0.85;
         var196[1] = var294;
         double var296 = -0.5;
         var196[2] = var296;
         double var238 = 0.62;
         double var298 = 0.036;
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var26, var10002, var196, var238, var298, var28);
         double[][] var146 = new double[3][];
         double[] var242 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.115, -0.01, 0.05);
         var146[0] = var242;
         double[] var245 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.13, 0.04, 0.16);
         var146[1] = var245;
         double[] var248 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.13, 0.1, 0.24);
         var146[2] = var248;
         double[][] var30 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(6, var146);
         double[] var176 = new double[3];
         double var270 = 0.0;
         var176[0] = var270;
         double var272 = 1.0;
         var176[1] = var272;
         double var274 = 0.0;
         var176[2] = var274;
         DoubleUnaryOperator var200 = var0 -> 0.017 + 0.032 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0 * 1.5);
         DoubleUnaryOperator var252 = var0 -> 0.009;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var307 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var24, 0.45),
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var24, 0.1),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var3 * 1.2)
            ),
            0.85 + 0.15 * Math.cos(var1x * (Math.PI * 2))
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var30, var176, var200, var252, 6, var307);
         double[] var31 = var30[6];

         for (int var32 = -1; var32 <= 1; var32++) {
            double[] var342 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var31, 0.0, var32 * 0.032, -0.01);
            double var167 = 0.006 * var32;
            double var214 = 0.04;
            double var290;
            if (var32 == 0) {
               var290 = 0.016;
            } else {
               var290 = 0.0;
            }

            double var216 = var214 + var290;
            double var287 = 0.052;
            double[] var343 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var342, var167, var216, var287);
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var324 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var24, 0.45), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var24, 0.35), var3
            );
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var342, var343, 0.011, 4, var324);
         }

         for (byte var341 = 0; var341 < var27.size(); var341 += 1) {
            double[] var33 = (double[])var27.get(var341);
            double var89;
            if (var1.d) {
               var89 = 0.5 + 0.5 * Math.sin(var22 * 3.0 + var341 * 1.7 + var29 * 0.9);
            } else {
               var89 = 1.0;
            }

            double var34 = var89;
            int var108;
            if (var341 % 2 == 0) {
               var108 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var25, 0.25);
            } else {
               double var161 = 0.2;
               var108 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(-7512, var161);
            }

            double var10001 = 0.02 * (0.85 + 0.3 * var34);
            double var159 = var33[0];
            double var204 = var33[1];
            double var280 = var33[2];
            double var325 = var10001;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var339 = (var3, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var108, 0.35 * var34), 0.65 + 0.35 * var34
            );
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var159, var204, var280, var325, 5, 3, var339);
         }

         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var340 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var24, 0.45), 0.8 + 0.3 * var3
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.12, -0.005, -0.03, 0.05, 0.034, 0.05, 6, 3, var340);
      }

      var1.a(false);
   }
}
