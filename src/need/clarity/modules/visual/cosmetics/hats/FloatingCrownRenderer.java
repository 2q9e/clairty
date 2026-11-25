package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class FloatingCrownRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double a = 0.24;
   static final double b = 0.262;
   static final double c = 0.05;
   static final double d = 0.2;
   static final double e = 0.06;
   static final int f = 28;
   static final int g = 6;
   static final int h = 6;
   private static final double i = Math.PI * 2;
   private final HatRenderSettings j;

   public FloatingCrownRenderer() {
      this(HatRenderSettings.a());
   }

   public FloatingCrownRenderer(HatRenderSettings var1) {
      this.j = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var62;
      if (var1.d) {
         var62 = var1.c;
      } else {
         var62 = 0.0;
      }

      double var27 = var62;
      int var29 = var1.a;
      int var30 = var1.b;
      int var31 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var29, 0.55);
      int var32 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var30, 0.6);
      double var215;
      if (this.j.i()) {
         var215 = 0.06;
      } else {
         var215 = 0.0;
      }

      double var221;
      if (var1.d && this.j.j()) {
         var221 = 0.018 * Math.sin(var27 * 1.7);
      } else {
         var221 = 0.0;
      }

      double var35 = var221;
      double var37 = 0.8 + 0.2 * Math.sin(var27 * 2.2);
      var1.b();
      var1.a(0.0, var215, 0.0);
      double var10002 = 0.2 + var221;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var733 = (var6, var8) -> {
         double var27x = 0.55 + 0.45 * (0.5 + 0.5 * Math.cos(var6 * (Math.PI * 2) * 6.0 - var27 * 0.8));
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var32, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var30, 0.85), var8), 0.24 * var8 * var8 * var27x * var37
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.01, var10002, 0.285, 0.235, 24, var733, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var596 = (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var30, 0.85), var32, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var6)
         ),
         0.3 * Math.pow(1.0 - var6, 1.4) * var37
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.008, 0.27, 24, var596);

      for (int var39 = 0; var39 < 2; var39++) {
         double var40 = a(var27 * 0.45 + var39 * 0.5);
         double var43 = 0.28200000000000003 + 0.1 * var40;
         double var10000 = (1.0 - var40) * (1.0 - var40) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var40 * 8.0);
         double var236 = 0.2 + var35 - 0.006;
         double var546 = var43 + 0.03;
         double var723 = var10000;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var665 = (var3, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            var32, 0.55 * var723 * Math.sin(Math.PI * var5)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var236, var43, var546, 28, var665);
      }

      double var217;
      if (var1.d) {
         var217 = 1.0;
      } else {
         var217 = 0.0;
      }

      var1.b();
      var1.a(0.0, 0.2 + var35, 0.0);
      var1.c(0.045 * var217 * Math.sin(var27 * 1.3));
      var1.d(0.045 * var217 * Math.cos(var27 * 1.1));
      var1.b(var27 * this.j.h() * (Math.PI * 2));
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var735 = (var3, var5) -> HatMeshPrimitives.a(var29, var3, 0.3 + 0.45 * var5, var27, 0.12);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.05, 0.24, 0.262, 28, var735, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var42 = (var3, var5) -> HatMeshPrimitives.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var29, 0.2), var3, 0.85 + 0.15 * var5, var27, 0.12
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.011, 0.243, 0.251, 28, var42, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.03900000000000001, 0.05, 0.254, 0.266, 28, var42, false, false);

      for (byte var793 = 0; var793 < 6; var793 += 1) {
         double var45 = (Math.PI / 2) + var793 * (Math.PI * 2) / 6.0;
         double var219;
         if (var793 % 2 == 0) {
            var219 = 0.235;
         } else {
            var219 = 0.155;
         }

         double var51 = Math.cos(var45);
         double var53 = Math.sin(var45);
         double var55 = 0.05;
         double[][] var269 = new double[4][];
         double[] var487 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.252 * var51, var55 - 0.004, 0.252 * var53);
         var269[0] = var487;
         double[] var492 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.276 * var51, var55 + 0.4 * var219, 0.276 * var53);
         var269[1] = var492;
         double[] var497 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.258 * var51, var55 + 0.75 * var219, 0.258 * var53);
         var269[2] = var497;
         double[] var504 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            (0.262 - 0.07 * var219 / 0.235) * var51, var55 + var219, (0.262 - 0.07 * var219 / 0.235) * var53
         );
         var269[3] = var504;
         double[][] var57 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(6, var269);
         double[] var357 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var53, 0.0, var51);
         DoubleUnaryOperator var434 = var0 -> 0.046 * Math.pow(1.0 - var0, 0.85) * (0.62 + 1.1 * var0);
         DoubleUnaryOperator var507 = var0 -> 0.0085 * Math.pow(1.0 - var0, 0.6) + 0.001;
         byte var659 = var793;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var630 = (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(
            HatMeshPrimitives.a(var29, (var659 + var6) / 6.0, 0.35 + 0.5 * (0.5 + 0.5 * Math.cos(var4 * (Math.PI * 2))), var27, 0.12),
            0.25 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var6 - 0.6) / 0.4)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var57, var357, var434, var507, 4, var630);
         HatMeshPrimitives.a(var1, 0.264, var45, 0.026);
         double var759 = var793 * 1.9;
         HatMeshPrimitives.a(var1, 0.021, 0.015, 0.008, 4, var30, var31, var759);
         var1.c();
         if (var793 % 2 == 0) {
            double[] var278 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var57[6], 0.0, 0.006, 0.0);
            double var360 = 0.07;
            double var568 = HatMeshPrimitives.a(var1, 3.4, var793 * 0.17);
            HatMeshPrimitives.a(var1, var278, var360, var32, var568);
         }
      }

      for (byte var794 = 0; var794 < 6; var794 += 1) {
         double var797 = (Math.PI / 2) + (var794 + 0.5) * (Math.PI * 2) / 6.0;
         double var799 = 0.175 + 0.018 * Math.sin(var27 * 1.9 + var794 * 1.3);
         double[] var801 = HatMeshPrimitives.a(0.31, var797, var799);
         var1.b();
         var1.a(var801[0], var801[1], var801[2]);
         var1.b(var27 * 1.5 + var794);
         double var766 = var794 * 2.3;
         HatMeshPrimitives.a(var1, 0.024, 0.05, 0.04, 4, var30, var31, var766);
         var1.c();
         HatMeshPrimitives.a(var1, var801, 0.055, var32, HatMeshPrimitives.a(var1, 2.7, var794 * 0.21 + 0.4));
      }

      double var186 = 0.2;
      double var380 = 0.02;
      double var531;
      if (var1.d) {
         var531 = Math.sin(var27 * 1.4);
      } else {
         var531 = 0.0;
      }

      double var382 = var380 * var531;
      double var795 = var186 + var382;
      var1.b();
      var1.a(0.0, var795, 0.0);
      var1.b(-var27 * 0.9);
      double var772 = 9.0;
      HatMeshPrimitives.a(var1, 0.052, 0.072, 0.062, 6, var30, var31, var772);
      var1.c();
      HatMeshPrimitives.a(
         var1,
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.02, var795 + 0.03, 0.03),
         0.11,
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var30, 0.7),
         HatMeshPrimitives.a(var1, 2.9, 0.05)
      );
      var1.b();
      var1.a(0.0, var795, 0.0);
      var1.c(0.9);
      var1.b(var27 * 0.8);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var722 = (var3, var5) -> HatMeshPrimitives.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var29, 0.15), var3, 0.9, var27, 0.12);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.088, 0.097, 20, var722);
      var1.c();
      var1.c();
      var1.c();
   }

   private static double a(double var0) {
      return var0 - Math.floor(var0);
   }
}
