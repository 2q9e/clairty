package need.clarity.modules.visual.cosmetics.hats;

public final class ChinaHatRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double a = 0.9375;
   static final double b = 0.65;
   static final double c = 0.3;
   static final double d = 0.22;
   static final double e = 0.28;
   static final int f = 40;
   static final double g = 0.012;
   private final HatRenderSettings j;
   public boolean h = true;
   public boolean i = true;

   public ChinaHatRenderer() {
      this(HatRenderSettings.a());
   }

   public ChinaHatRenderer(HatRenderSettings var1) {
      this.j = var1;
   }

   static int a(double var0, int[] var2) {
      int var9 = var2.length;
      if (var9 == 1) {
         return var2[0];
      } else {
         double var10 = (var0 % 360.0 + 360.0) % 360.0;
         double var12 = 360.0 / var9;
         int var14 = (int)(var10 / var12) % var9;
         int var10000 = (var14 + 1) % var9;
         int var42 = var2[var14];
         int var60 = var10000;
         int var50 = var2[var60];
         double var65 = var10 % var12 / var12;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var42, var50, var65);
      }
   }

   private static double a(double var0) {
      return (var0 - 0.25) * 360.0;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var70;
      if (this.j.i()) {
         var70 = 0.28;
      } else {
         var70 = 0.22;
      }

      double var68;
      if (var1.d) {
         var68 = Math.toRadians(var1.c * this.j.g() * 360.0);
      } else {
         var68 = 0.0;
      }

      int[] var20 = this.j.d();
      double var21 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(this.j.f());
      double var23 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(this.j.e());
      var1.b();
      var1.a(0.9375);
      var1.a(0.0, var70 - 0.3, 0.0);
      var1.b(var68);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var105 = (var5, var7) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         a(a(var5), var20), var21 + (var23 - var21) * var7
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.65, 0.3, 40, var105, false);
      if (this.i) {
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var107 = (var5, var7) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(a(a(var5), var20), 1.0 - 0.75 * (1.0 - var7)), var21 + (var23 - var21) * var7
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, -0.0015, 0.6474, 0.3, 40, var107, false);
      }

      if (this.h) {
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var114 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(a(a(var1x), var20), 0.5), 1.0
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.65, 0.012, 40, 4, var114);
      }

      var1.c();
   }
}
