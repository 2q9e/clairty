package need.clarity.modules.visual.cosmetics.hats;

public final class OrbitingOrbsHatRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int a = 5;
   static final double b = 0.33;
   static final double c = 0.3;
   static final double d = 0.04;
   static final int e = 8;
   static final double f = 0.85;
   static final double g = 2.5;
   private static final double h = Math.PI * 2;
   private final HatRenderSettings i;

   public OrbitingOrbsHatRenderer() {
      this(HatRenderSettings.a());
   }

   public OrbitingOrbsHatRenderer(HatRenderSettings var1) {
      this.i = var1;
   }

   private static double a(int var0, double var1) {
      return 0.045 * Math.sin(var1 * 1.7 + var0 * 1.26);
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var141;
      if (var1.d) {
         var141 = var1.c;
      } else {
         var141 = 0.0;
      }

      double var20 = var141;
      double var143;
      if (this.i.j() && var1.d) {
         var143 = Math.sin(var141 * 1.8) * 0.014;
      } else {
         var143 = 0.0;
      }

      double var24 = (Math.PI * 2) * this.i.h() * 2.5;
      double var63;
      if (this.i.h() < 0.0) {
         var63 = -1.0;
      } else {
         var63 = 1.0;
      }

      double var26 = var63;
      int var28 = var1.a;
      int var29 = var1.b;
      var1.b();
      var1.a(0.0, 0.3 + var143, 0.0);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var310 = (var2, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var28, var29, 1.0 - Math.abs(2.0 * var2 - 1.0)), 0.2 * (1.0 - Math.abs(2.0 * var4 - 1.0))
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.322, 0.338, 36, var310);

      for (int var30 = 0; var30 < 5; var30++) {
         int var80;
         if (var30 % 2 == 0) {
            var80 = var28;
         } else {
            var80 = var29;
         }

         int var31 = var80;
         int var83;
         if (var30 % 2 == 0) {
            var83 = var29;
         } else {
            var83 = var28;
         }

         int var32 = var83;
         double var89 = var30 * (Math.PI * 2) / 5.0;
         double var180;
         if (var1.d) {
            var180 = var20 * var24;
         } else {
            var180 = 0.0;
         }

         double var33 = var89 + var180;
         double[][] var35 = new double[9][];

         for (int var36 = 0; var36 <= 8; var36++) {
            double var338 = var36 / 8.0;
            double var340 = var33 - var26 * 0.85 * var338;
            var35[var36] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.33 * Math.cos(var340), a(var30, var20 - 0.5 * var338), 0.33 * Math.sin(var340));
         }

         for (byte var335 = 0; var335 < 8; var335 += 1) {
            byte var337 = var335;
            double var10000 = 0.022000000000000002 * (1.0 - var335 / 8.0) + 0.003;
            double var42 = 0.022000000000000002 * (1.0 - (var335 + 1) / 8.0) + 0.003;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var44 = (var3, var5) -> {
               double var15 = (var337 + var5) / 8.0;
               return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var31, var32, var15), 0.25),
                  0.75 * Math.pow(1.0 - var15, 1.4)
               );
            };
            double[] var163 = var35[var335];
            double[] var205 = var35[var335 + 1];
            double var235 = var10000;
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var163, var205, var235, var42, 4, var44, false);
         }

         double[] var336 = var35[0];
         double var101 = 0.04;
         double var188;
         if (var1.d) {
            var188 = 1.0 + 0.1 * Math.sin(var20 * 3.0 + var30 * 1.3);
         } else {
            var188 = 1.0;
         }

         double var37 = var101 * var188;
         int var342 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var31, 0.35);
         double var156 = var336[0];
         double var228 = var336[1];
         double var271 = var336[2];
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var332 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var342, 0.35), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var342, 0.65), var3
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var156, var228, var271, var37, 8, 4, var332);
         double var10001 = var336[0];
         double var10002 = var336[1];
         double var10003 = var336[2];
         double var10004 = var37 * 2.0;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var334 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var31, 0.3), 0.2
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var10001, var10002, var10003, var10004, 8, 4, var334);
      }

      var1.c();
   }
}
