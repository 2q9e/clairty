package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleFunction;

public final class ThornHaloRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double a = 0.27;
   static final double b = 0.3;
   static final double c = 0.02;
   static final int d = 48;
   static final int e = 5;
   static final int f = 16;
   private static final double g = Math.PI * 2;
   private final HatRenderSettings h;

   public ThornHaloRenderer() {
      this(HatRenderSettings.a());
   }

   public ThornHaloRenderer(HatRenderSettings var1) {
      this.h = var1;
   }

   private static double[] a(int var0, double var1) {
      double var12 = var0 / 48.0 * (Math.PI * 2);
      double var14 = 0.3 + 0.014 * Math.sin(5.0 * var12 + var1);
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var14 * Math.cos(var12), 0.022 * Math.sin(3.0 * var12 + var1 * 0.7), var14 * Math.sin(var12));
   }

   private static double a(int var0) {
      return 0.02 * (1.0 + 0.18 * Math.sin(7.0 * (var0 / 48.0) * (Math.PI * 2)));
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var133;
      if (var1.d) {
         var133 = var1.c;
      } else {
         var133 = 0.0;
      }

      double var20 = var133;
      double var58;
      if (this.h.j() && var1.d) {
         var58 = Math.sin(var133 * 1.8) * 0.016;
      } else {
         var58 = 0.0;
      }

      double var128;
      if (var1.d) {
         var128 = var133 * 0.9;
      } else {
         var128 = 0.0;
      }

      double var24 = var128;
      double var124;
      if (var1.d) {
         var124 = var133 * this.h.h() * (Math.PI * 2);
      } else {
         var124 = 0.0;
      }

      int var10000 = var1.a;
      int var29 = var1.b;
      var1.b();
      var1.a(0.0, 0.27 + var58, 0.0);
      var1.b(var124);
      DoubleFunction var30 = var2 -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var10000, var29, 0.5 + 0.5 * Math.sin(var2 * (Math.PI * 2) * 2.0));

      for (int var31 = 0; var31 < 48; var31++) {
         int segmentIndex = var31;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var282 = (var2, var4) -> {
            double var7 = (segmentIndex + var4) / 48.0;
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c((Integer)var30.apply(var7), 0.85 + 0.15 * Math.cos(var2 * (Math.PI * 2)));
         };
         double[] var161 = a(var31, var24);
         double[] var185 = a(var31 + 1, var24);
         double var229 = a(var31);
         double var257 = a(var31 + 1);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var280 = var282;
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var161, var185, var229, var257, 5, var280, false);
      }

      for (byte var281 = 0; var281 < 16; var281 += 1) {
         int var32 = var281 * 48 / 16;
         double var33 = var32 / 48.0 * (Math.PI * 2);
         boolean var132;
         if (var281 % 2 == 0) {
            var132 = true;
         } else {
            var132 = false;
         }

         double var130;
         if (var132) {
            var130 = 42.0;
         } else {
            var130 = 12.0;
         }

         double var36 = Math.toRadians(var130);
         double var96;
         if (var132) {
            var96 = 0.135;
         } else {
            var96 = 0.085;
         }

         double var179;
         if (var1.d) {
            var179 = 1.0 + 0.1 * Math.sin(var20 * 2.4 + var281 * 0.9);
         } else {
            var179 = 1.0;
         }

         double var38 = var96 * var179;
         double[] var40 = a(var32, var24);
         double[] var103 = new double[3];
         double var200 = Math.cos(var33) * Math.cos(var36);
         var103[0] = var200;
         double var204 = Math.sin(var36);
         var103[1] = var204;
         double var210 = Math.sin(var33) * Math.cos(var36);
         var103[2] = var210;
         double[] var42 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var40, var103[0] * var38, var103[1] * var38, var103[2] * var38);
         int var43 = (Integer)var30.apply(var32 / 48.0);
         double var162;
         if (var132) {
            var162 = 0.65;
         } else {
            var162 = 0.5;
         }

         int var44 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var29, var162);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var260 = (var2, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            var43, var44, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var4)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var40, var42, 0.021, 4, var260);
      }

      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var279 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d((Integer)var30.apply(var1x), 0.45), 0.34 * (1.0 - var3) * (1.0 - var3)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, -0.012, 0.27999999999999997, 0.44, 36, var279);
      var1.c();
   }
}
