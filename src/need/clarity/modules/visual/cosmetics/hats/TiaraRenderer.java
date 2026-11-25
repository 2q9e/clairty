package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class TiaraRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double a = 0.262;
   static final double b = Math.toRadians(112.0);
   static final double c = 0.05;
   static final int d = 34;
   private static final double e = Math.PI * 2;
   private final HatRenderSettings f;

   public TiaraRenderer() {
      this(HatRenderSettings.a());
   }

   public TiaraRenderer(HatRenderSettings var1) {
      this.f = var1;
   }

   private static double a(double var0) {
      return 0.03 + 0.056 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0 - Math.abs(var0) / 1.5);
   }

   private static double[] a(double var0, double var2, double var4) {
      double var14 = 0.262 + var4;
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var14 * Math.sin(var0), var2, var14 * Math.cos(var0));
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var192;
      if (var1.d) {
         var192 = var1.c;
      } else {
         var192 = 0.0;
      }

      double var31 = var192;
      int var33 = var1.a;
      int var34 = var1.b;
      int var35 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var33, 0.55);
      var1.b();
      double var194 = 0.0;
      double var344;
      if (this.f.i()) {
         var344 = 0.05;
      } else {
         var344 = 0.0;
      }

      double var7 = 0.0;
      var1.a(var194, var344, var7);

      for (int var36 = 0; var36 < 34; var36++) {
         double var37 = var36 / 34.0;
         double var781 = (var36 + 1) / 34.0;
         double var786 = -b + 2.0 * b * var37;
         double var793 = -b + 2.0 * b * var781;
         double var798 = a(var786);
         double var803 = a(var793);
         var1.a(
            a(var786, 0.0, 0.0),
            a(var793, 0.0, 0.0),
            a(var793, var803, 0.0),
            a(var786, var798, 0.0),
            HatMeshPrimitives.a(var33, var37, 0.25, var31, 0.1),
            HatMeshPrimitives.a(var33, var781, 0.25, var31, 0.1),
            HatMeshPrimitives.a(var33, var781, 0.85, var31, 0.1),
            HatMeshPrimitives.a(var33, var37, 0.85, var31, 0.1)
         );
         var1.a(
            a(var786, 0.0, 0.003),
            a(var793, 0.0, 0.003),
            a(var793, 0.013, 0.003),
            a(var786, 0.013, 0.003),
            HatMeshPrimitives.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var33, 0.2), var37, 0.8, var31, 0.1),
            HatMeshPrimitives.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var33, 0.2), var781, 0.8, var31, 0.1),
            HatMeshPrimitives.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var33, 0.2), var781, 1.0, var31, 0.1),
            HatMeshPrimitives.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var33, 0.2), var37, 1.0, var31, 0.1)
         );
      }

      double var779 = a(0.0);
      double[][] var74 = new double[9][];
      double[] var347 = new double[2];
      double var9 = -0.068;
      var347[0] = var9;
      double var537 = 0.0;
      var347[1] = var537;
      var74[0] = var347;
      double[] var349 = new double[2];
      double var539 = -0.06;
      var349[0] = var539;
      double var541 = 0.05;
      var349[1] = var541;
      var74[1] = var349;
      double[] var351 = new double[2];
      double var543 = -0.04;
      var351[0] = var543;
      double var545 = 0.102;
      var351[1] = var545;
      var74[2] = var351;
      double[] var353 = new double[2];
      double var547 = -0.016;
      var353[0] = var547;
      double var549 = 0.152;
      var353[1] = var549;
      var74[3] = var353;
      double[] var355 = new double[2];
      double var551 = 0.0;
      var355[0] = var551;
      double var553 = 0.186;
      var355[1] = var553;
      var74[4] = var355;
      double[] var357 = new double[2];
      double var555 = 0.016;
      var357[0] = var555;
      double var557 = 0.152;
      var357[1] = var557;
      var74[5] = var357;
      double[] var359 = new double[2];
      double var559 = 0.04;
      var359[0] = var559;
      double var561 = 0.102;
      var359[1] = var561;
      var74[6] = var359;
      double[] var361 = new double[2];
      double var563 = 0.06;
      var361[0] = var563;
      double var565 = 0.05;
      var361[1] = var565;
      var74[7] = var361;
      double[] var363 = new double[2];
      double var567 = 0.068;
      var363[0] = var567;
      double var569 = 0.0;
      var363[1] = var569;
      var74[8] = var363;
      double[][] var39 = var74;
      double[] var40 = a(0.0, var779 - 0.012, 0.004);

      for (int var41 = 0; var41 < var39.length - 1; var41++) {
         double[] var785 = a(var39[var41][0] / 0.262, var779 + var39[var41][1], 0.004);
         double[] var10000 = a(var39[var41 + 1][0] / 0.262, var779 + var39[var41 + 1][1], 0.004);
         double var791 = (double)var41 / (var39.length - 1);
         double var796 = (double)(var41 + 1) / (var39.length - 1);
         double[] var402 = var10000;
         int var460 = HatMeshPrimitives.a(var33, 0.5, 0.35, var31, 0.1);
         int var523 = HatMeshPrimitives.a(var33, var791, 0.4 + 0.5 * var39[var41][1] / 0.186, var31, 0.1);
         int var593 = HatMeshPrimitives.a(var33, var796, 0.4 + 0.5 * var39[var41 + 1][1] / 0.186, var31, 0.1);
         var1.a(var40, var785, var402, var460, var523, var593);
      }

      a(var1, 0.0, var779 + 0.066, 0.026, 0.05, 0.028, 0.01, 0.0, var34, var35, var33, var31, true);

      for (byte var783 = -1; var783 <= 1; var783 += 2) {
         double var222 = 0.55 * var783;
         double var398 = 0.038;
         double var513 = 0.019;
         double var621 = 0.019;
         double var674 = 0.013;
         double var706 = 0.006;
         double var742;
         if (var783 > 0) {
            var742 = 1.4;
         } else {
            var742 = 0.6;
         }

         a(var1, var222, var398, var513, var621, var674, var706, var742, var34, var35, var33, var31, false);
      }

      double[] var84 = new double[3];
      double var368 = 0.62;
      var84[0] = var368;
      double var370 = 1.0;
      var84[1] = var370;
      double var372 = 1.38;
      var84[2] = var372;
      double[] var784 = var84;
      double[] var86 = new double[3];
      double var374 = 0.052;
      var86[0] = var374;
      double var376 = 0.042;
      var86[1] = var376;
      double var378 = 0.032;
      var86[2] = var378;
      double[] var42 = var86;

      for (int var43 = 0; var43 < var784.length; var43++) {
         for (byte var44 = -1; var44 <= 1; var44 += 2) {
            double var45 = var784[var43] * var44;
            double[] var48 = a(var45, a(var45) - 0.004, 0.0);
            double[] var49 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var48, 0.006 * Math.sin(var45), var42[var43], 0.006 * Math.cos(var45));
            double var805 = 0.5 + 0.5 * var45 / b;
            double var387 = 0.0135;
            double var617 = var805;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var572 = (var5, var7x) -> HatMeshPrimitives.a(var33, var617, 0.4 + 0.5 * var7x, var31, 0.1);
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var48, var49, var387, 4, var572);
            HatMeshPrimitives.a(var1, var49[0], var49[1] + 0.007, var49[2], 0.0125, var34);
         }
      }

      for (byte var788 = -1; var788 <= 1; var788 += 2) {
         byte var790 = var788;
         double[][] var47 = new double[15][];

         for (byte var800 = 0; var800 <= 14; var800 += 1) {
            double var801 = (double)var800 / 14;
            double var52 = 0.026 * (1.0 - 0.8 * var801);
            double var54 = Math.PI - var801 * (Math.PI * 2) * 1.9;
            var47[var800] = a(var788 * (0.088 + var52 * Math.cos(var54)) / 0.262, 0.046 + var52 * Math.sin(var54), 0.005);
         }

         DoubleUnaryOperator var10002 = var0 -> 0.0048;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var446 = (var4, var6) -> HatMeshPrimitives.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var33, 0.1), 0.5 + 0.1 * var790, 0.6 + 0.3 * Math.cos(var4 * (Math.PI * 2)), var31, 0.1
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var47, var10002, 3, var446, false, false);
      }
   }

   private static void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0,
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      int var15,
      int var16,
      int var17,
      double var18,
      boolean var20
   ) {
      HatMeshPrimitives.a(var0, 0.267, (Math.PI / 2) - var1, var3);
      if (!var20) {
         double var10002 = var5 * 0.98;
         double var10003 = var5 * 1.36;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var88 = (var3x, var5x) -> HatMeshPrimitives.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var17, 0.25), var3x, 0.9, var18, 0.1);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, 0.004, var10002, var10003, 8, var88);
      }

      HatMeshPrimitives.a(var0, var5, var7, var9, var11, 6, var15, var16, var13);
      double[] var52 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var9, 0.0);
      double var53;
      if (var20) {
         var53 = 0.1;
      } else {
         var53 = 0.055;
      }

      int var65 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var15, 0.6);
      double var83;
      if (var20) {
         var83 = 2.6;
      } else {
         var83 = 3.4;
      }

      double var91 = var13 * 0.3;
      double var81 = HatMeshPrimitives.a(var0, var83, var91);
      HatMeshPrimitives.a(var0, var52, var53, var65, var81);
      var0.c();
   }
}
