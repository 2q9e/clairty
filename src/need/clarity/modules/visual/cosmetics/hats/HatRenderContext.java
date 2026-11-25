package need.clarity.modules.visual.cosmetics.hats;

public final class HatRenderContext implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double a = Math.PI * 2;
   private final HatRenderSettings b;

   public HatRenderContext() {
      this(HatRenderSettings.a());
   }

   public HatRenderContext(HatRenderSettings var1) {
      this.b = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var18;
      if (var1.d) {
         var18 = var1.c;
      } else {
         var18 = 0.0;
      }

      double var6 = var18;

      for (int var8 = 0; var8 < 2; var8++) {
         boolean var21;
         if (var8 == 1) {
            var21 = true;
         } else {
            var21 = false;
         }

         var1.a(var21);
         this.a(var1, var6, var8);
      }

      var1.a(false);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, int var4) {
      int var26 = var1.a;
      int var27 = var1.b;
      double var37;
      if (var1.d) {
         var37 = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(var2, 4.7, var4 * 0.45, 0.1);
      } else {
         var37 = 0.0;
      }

      var1.b();
      var1.a(0.18, -0.01, -0.005);
      var1.d(-0.35 + 0.22 * var37);
      var1.a(1.0 + 0.06 * var37);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var97 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
         var26, 0.72 + 0.32 * var3 + 0.06 * Math.cos(var1x * (Math.PI * 2))
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.024, 0.0, 0.125, 0.125, 0.06, 10, 5, var97);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var99 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var27, 0.25), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var27, 0.3), var3
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.02, 0.032, 0.076, 0.076, 0.046, 8, 4, var99);
      var1.c();
   }
}
