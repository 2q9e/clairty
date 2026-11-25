package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class RoyalCrownRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double a = 0.255;
   static final double b = 0.298;
   static final double c = 0.125;
   static final double d = 0.285;
   static final double e = 0.06;
   static final int f = 24;
   static final int g = 6;
   static final int h = 5;
   private static final double i = Math.PI * 2;
   private final HatRenderSettings j;

   public RoyalCrownRenderer() {
      this(HatRenderSettings.a());
   }

   public RoyalCrownRenderer(HatRenderSettings var1) {
      this.j = var1;
   }

   private static double a(double var0) {
      return 0.255 + 0.04299999999999998 * var0 / 0.125;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var138;
      if (var1.d) {
         var138 = var1.c;
      } else {
         var138 = 0.0;
      }

      double var23 = var138;
      int var25 = var1.a;
      int var26 = var1.b;
      int var27 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var26, 0.5);
      int var28 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var25, 0.55);
      var1.b();
      double var143 = 0.0;
      double var279;
      if (this.j.i()) {
         var279 = 0.06;
      } else {
         var279 = 0.0;
      }

      double var9 = 0.0;
      var1.a(var143, var279, var9);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var488 = (var3, var5) -> HatMeshPrimitives.a(var25, var3, 0.3 + 0.45 * var5, var23, 0.12);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.125, 0.255, 0.298, 24, var488, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var29 = (var3, var5) -> HatMeshPrimitives.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var25, 0.18), var3, 0.75 + 0.25 * var5, var23, 0.12
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.026, 0.259, a(0.026) + 0.004, 24, var29, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.099, 0.125, a(0.099) + 0.004, 0.302, 24, var29, false, false);

      for (int var30 = 0; var30 < 4; var30++) {
         double var535 = (Math.PI / 2) + var30 * Math.PI / 2.0;
         boolean var140;
         if (var30 == 0) {
            var140 = true;
         } else {
            var140 = false;
         }

         double var538 = 0.064;
         double var173 = a(var538) + 0.002;
         HatMeshPrimitives.a(var1, var173, var535, var538);
         double var175 = 0.004;
         double var281;
         if (var140) {
            var281 = 0.044;
         } else {
            var281 = 0.034;
         }

         double var355 = 0.98;
         double var258 = var281 * var355;
         double var380;
         if (var140) {
            var380 = 0.044;
         } else {
            var380 = 0.034;
         }

         double var427 = 1.32;
         double var358 = var380 * var427;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var456 = (var3, var5) -> HatMeshPrimitives.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var25, 0.25), var3, 0.9, var23, 0.12);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var175, var258, var358, 8, var456);
         double var189;
         if (var140) {
            var189 = 0.044;
         } else {
            var189 = 0.034;
         }

         double var261;
         if (var140) {
            var261 = 0.03;
         } else {
            var261 = 0.022;
         }

         double var378;
         if (var140) {
            var378 = 0.014;
         } else {
            var378 = 0.01;
         }

         double var501 = var30 * 1.7;
         HatMeshPrimitives.a(var1, var189, var261, var378, 6, var26, var28, var501);
         double var178 = 0.0;
         double var264;
         if (var140) {
            var264 = 0.03;
         } else {
            var264 = 0.022;
         }

         double var361 = 0.0;
         double[] var180 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var178, var264, var361);
         double var222;
         if (var140) {
            var222 = 0.075;
         } else {
            var222 = 0.055;
         }

         int var312 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var26, 0.6);
         double var366 = HatMeshPrimitives.a(var1, 2.9, var30 * 0.27);
         HatMeshPrimitives.a(var1, var180, var222, var312, var366);
         var1.c();
         double var540 = 0.29;
         double[] var44 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var540 * Math.cos(var535), 0.121, var540 * Math.sin(var535));
         double[] var45 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44, 0.02 * Math.cos(var535), 0.078, 0.02 * Math.sin(var535));
         double var10000 = var30 / 4.0;
         double var272 = 0.03;
         double var435 = var10000;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var406 = (var5, var7) -> HatMeshPrimitives.a(var25, var435 + var5 * 0.1, 0.4 + 0.55 * var7, var23, 0.12);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var44, var45, var272, 4, var406);
         HatMeshPrimitives.a(var1, var45[0], var45[1] + 0.008, var45[2], 0.015, var26);
      }

      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var468 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var27, 0.45), var27, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var3 * 1.2)
         ),
         0.9 + 0.1 * Math.cos(var1x * (Math.PI * 2) * 2.0) + 0.18 * var3 * var3
      );
      a(var1, 0.12, 0.278, 0.135, 16, 4, var468);

      for (byte var532 = 0; var532 < 4; var532 += 1) {
         double var31 = (Math.PI / 4) + var532 * Math.PI / 2.0;
         double var35 = Math.cos(var31);
         double var38 = Math.sin(var31);
         double[][] var158 = new double[4][];
         double[] var289 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.286 * var35, 0.119, 0.286 * var38);
         var158[0] = var289;
         double[] var294 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.292 * var35, 0.215, 0.292 * var38);
         var158[1] = var294;
         double[] var299 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.15 * var35, 0.285, 0.15 * var38);
         var158[2] = var299;
         double[] var302 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.285, 0.0);
         var158[3] = var302;
         double[][] var542 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(6, var158);
         byte var43 = var532;
         double[][] var159 = var542;
         DoubleUnaryOperator var197 = var0 -> 0.0135 * (1.0 + 0.28 * Math.cos(var0 * (Math.PI * 2) * 4.0));
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var304 = (var4, var6) -> HatMeshPrimitives.a(
            var25, (var43 + var6) / 4.0, 0.55 + 0.4 * Math.cos(var4 * (Math.PI * 2)), var23, 0.12
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var159, var197, 5, var304, false, false);
      }

      double var533 = 0.31499999999999995;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var509 = (var3, var5) -> HatMeshPrimitives.a(var25, var3, 0.4 + 0.6 * var5, var23, 0.12);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, var533, 0.0, 0.036, 8, 4, var509);
      HatMeshPrimitives.a(
         var1,
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.012, var533 + 0.022, 0.028),
         0.07,
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var25, 0.7),
         HatMeshPrimitives.a(var1, 3.3, 0.5)
      );
      double var33 = var533 + 0.032;
      int var37 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var25, 0.15);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, -0.008, var33, -0.008, 0.008, var33 + 0.085, 0.008, var25, var37);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, -0.034, var33 + 0.048, -0.008, 0.034, var33 + 0.064, 0.008, var25, var37);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, -0.008, var33 + 0.048, -0.034, 0.008, var33 + 0.064, 0.034, var25, var37);
      var1.c();
   }

   private static void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, double var5, int var7, int var8, need.clarity.modules.visual.cosmetics.CosmeticColorSampler var9
   ) {
      for (int var31 = 0; var31 < var8; var31++) {
         double var32 = (double)var31 / var8;
         double var34 = (double)(var31 + 1) / var8;
         double var36 = var32 * Math.PI / 2.0;
         double var38 = var34 * Math.PI / 2.0;
         double var40 = var3 * Math.cos(var36);
         double var42 = var3 * Math.cos(var38);
         double var44 = var1 + var5 * Math.sin(var36);
         double var46 = var1 + var5 * Math.sin(var38);

         for (int var48 = 0; var48 < var7; var48++) {
            double var49 = (double)var48 / var7;
            double var51 = (double)(var48 + 1) / var7;
            double var53 = Math.cos(var49 * (Math.PI * 2));
            double var55 = Math.sin(var49 * (Math.PI * 2));
            double var57 = Math.cos(var51 * (Math.PI * 2));
            double var59 = Math.sin(var51 * (Math.PI * 2));
            var0.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var40 * var53, var44, var40 * var55),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var40 * var57, var44, var40 * var59),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var42 * var57, var46, var42 * var59),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var42 * var53, var46, var42 * var55),
               var9.at(var49, var32),
               var9.at(var51, var32),
               var9.at(var51, var34),
               var9.at(var49, var34)
            );
         }
      }
   }
}
