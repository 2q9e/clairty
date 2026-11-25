package need.clarity.modules.visual.cosmetics.hats;

public final class ClassicHaloRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double a = 0.3;
   static final double b = 0.3;
   static final double c = 0.022;
   static final int d = 36;
   static final int e = 6;
   private final HatRenderSettings f;

   public ClassicHaloRenderer() {
      this(HatRenderSettings.a());
   }

   public ClassicHaloRenderer(HatRenderSettings var1) {
      this.f = var1;
   }

   private static double a(double var0) {
      return var0 - Math.floor(var0);
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var93;
      if (var1.d) {
         var93 = var1.c;
      } else {
         var93 = 0.0;
      }

      double var18 = var93;
      double var89;
      if (this.f.j() && var1.d) {
         var89 = Math.sin(var18 * 2.0) * 0.018;
      } else {
         var89 = 0.0;
      }

      double var91;
      if (var1.d) {
         var91 = 1.0 + 0.02 * Math.sin(var18 * 1.6);
      } else {
         var91 = 1.0;
      }

      double var95;
      if (var1.d) {
         var95 = var18 * 0.1;
      } else {
         var95 = 0.0;
      }

      double var24 = var95;
      double var85;
      if (var1.d) {
         var85 = var18 * this.f.h() * Math.PI * 2.0;
      } else {
         var85 = 0.0;
      }

      int var28 = var1.a;
      int var29 = var1.b;
      var1.b();
      var1.a(0.0, 0.3 + var89, 0.0);
      var1.b(var85);
      var1.a(var91);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var30 = (var6, var8) -> {
         double var23 = a(var6 + var24);
         int var10000x = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var28, var29, 1.0 - Math.abs(2.0 * var23 - 1.0));
         double var10001 = Math.pow(Math.max(0.0, Math.cos((var6 - var18 * 0.35) * Math.PI * 2.0)), 6.0);
         double var28x = Math.max(0.0, Math.sin(var8 * Math.PI * 2.0));
         double var30x = Math.max(0.0, -Math.sin(var8 * Math.PI * 2.0));
         double var57 = 0.3 * var28x;
         double var99 = 0.55;
         double var19 = var10001;
         double var101 = var99 * var19;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var10000x, var57 + var101), 1.0 - 0.22 * var30x);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.3, 0.022, 36, 6, var30);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var10000 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var30.at(var1x, 0.25), 0.45), 0.55 * var3 * var3
      );
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var32 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var30.at(var1x, 0.25), 0.45), 0.55 * (1.0 - var3) * (1.0 - var3)
      );
      double var103 = 0.0;
      double var131 = 0.18;
      double var147 = 0.3;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var156 = var10000;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var103, var131, var147, 36, var156);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.3, 0.42, 36, var32);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var160 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var30.at(var1x, 0.25), 0.15);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.3, 0.0572, 28, 6, var160);
      var1.c();
   }
}
