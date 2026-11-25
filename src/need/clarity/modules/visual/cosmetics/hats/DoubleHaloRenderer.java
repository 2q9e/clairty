package need.clarity.modules.visual.cosmetics.hats;

public final class DoubleHaloRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double a = 0.2;
   static final double b = 0.33;
   static final double c = 0.024;
   static final double d = 0.37;
   static final double e = 0.24;
   static final double f = 0.016;
   static final int g = 4;
   private static final double h = Math.PI * 2;
   private final HatRenderSettings i;

   public DoubleHaloRenderer() {
      this(HatRenderSettings.a());
   }

   public DoubleHaloRenderer(HatRenderSettings var1) {
      this.i = var1;
   }

   private static double a(double var0) {
      return var0 - Math.floor(var0);
   }

   private static need.clarity.modules.visual.cosmetics.CosmeticColorSampler a(int var0, int var1, double var2, double var4, double var6) {
      return (var8, var10) -> {
         double var25 = a(var8 + var2);
         int var10000 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var0, var1, 1.0 - Math.abs(2.0 * var25 - 1.0));
         double var10001 = Math.pow(Math.max(0.0, Math.cos((var8 - var4 * var6 * 0.35) * (Math.PI * 2))), 6.0);
         double var30 = Math.max(0.0, Math.sin(var10 * (Math.PI * 2)));
         double var32 = Math.max(0.0, -Math.sin(var10 * (Math.PI * 2)));
         double var59 = 0.3 * var30;
         double var95 = 0.55;
         double var21 = var10001;
         double var97 = var95 * var21;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var10000, var59 + var97), 1.0 - 0.22 * var32);
      };
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var150;
      if (var1.d) {
         var150 = var1.c;
      } else {
         var150 = 0.0;
      }

      double var20 = var150;
      double var156;
      if (this.i.j() && var1.d) {
         var156 = Math.sin(var150 * 1.9) * 0.016;
      } else {
         var156 = 0.0;
      }

      double var154;
      if (var1.d) {
         var154 = 1.0 + 0.02 * Math.sin(var150 * 1.5);
      } else {
         var154 = 1.0;
      }

      double var152;
      if (var1.d) {
         var152 = var150 * 0.1;
      } else {
         var152 = 0.0;
      }

      double var144;
      if (var1.d) {
         var144 = var150 * this.i.h() * (Math.PI * 2);
      } else {
         var144 = 0.0;
      }

      double var28 = var144;
      int var30 = var1.a;
      int var31 = var1.b;
      var1.b();
      var1.a(0.0, var156, 0.0);
      var1.a(var154);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var32 = a(var30, var31, var152, 1.0, var150);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var33 = a(var31, var30, -var152, -1.0, var150);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.2, 0.33, 0.024, 36, 5, var32);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.37, 0.24, 0.016, 32, 4, var33);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var10000 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var32.at(var1x, 0.25), 0.45), 0.5 * (1.0 - var3) * (1.0 - var3)
      );
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var35 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var32.at(var1x, 0.25), 0.45), 0.4 * var3 * var3
      );
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var36 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var33.at(var1x, 0.25), 0.45), 0.45 * (1.0 - var3) * (1.0 - var3)
      );
      double var166 = 0.2;
      double var234 = 0.33;
      double var282 = 0.43000000000000005;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var319 = var10000;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var166, var234, var282, 36, var319);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.2, 0.25, 0.33, 36, var35);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.37, 0.24, 0.32, 32, var36);

      for (int var37 = 0; var37 < 4; var37++) {
         double var38 = var28 + var37 * (Math.PI * 2) / 4.0;
         double var40 = Math.cos(var38);
         double var42 = Math.sin(var38);
         double[] var44 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.33 * var40, 0.2, 0.33 * var42);
         double[] var45 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.24 * var40, 0.37, 0.24 * var42);
         int var331 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var30, 0.9);
         int var10001 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var31, 0.25);
         double var240 = 0.0065;
         double var288 = 0.0055;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var323 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var331, var10001);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var44, var45, var240, var288, 4, var323, false);
         double var129;
         if (var1.d) {
            var129 = 0.5 + 0.5 * Math.sin(var20 * 1.6 + var37 * 1.57);
         } else {
            var129 = 0.5;
         }

         double var209 = 0.08;
         double var259 = 0.84;
         double var261 = var259 * var129;
         double var211 = var209 + var261;
         double[] var50 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44, var45, var211);
         int var135;
         if (var37 % 2 == 0) {
            var135 = var30;
         } else {
            var135 = var31;
         }

         double var180 = 0.4;
         int var332 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var135, var180);
         double var183 = var50[0];
         double var243 = var50[1];
         double var291 = var50[2];
         double var316 = 0.021;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var330 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var332, 0.35), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var332, 0.55), var3
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var183, var243, var291, var316, 6, 4, var330);
      }

      var1.c();
   }
}
