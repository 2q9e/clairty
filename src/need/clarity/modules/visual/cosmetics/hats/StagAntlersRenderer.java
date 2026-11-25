package need.clarity.modules.visual.cosmetics.hats;

public final class StagAntlersRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double a = Math.PI * 2;
   private final HatRenderSettings b;

   public StagAntlersRenderer() {
      this(HatRenderSettings.a());
   }

   public StagAntlersRenderer(HatRenderSettings var1) {
      this.b = var1;
   }

   static need.clarity.modules.visual.cosmetics.CosmeticMeshState a() {
      need.clarity.modules.visual.cosmetics.CosmeticMeshState var0 = new need.clarity.modules.visual.cosmetics.CosmeticMeshState();
      var0.a = 1;
      var0.b = 3;
      var0.c = 8;
      var0.d = 4;
      var0.e = 6;
      var0.l = 0.28;
      var0.g = 0.26;
      var0.h = 0.76;
      var0.i = 0.85;
      var0.j = 0.46;
      var0.k = 0.74;
      var0.m = 1.15;
      double[] var45 = new double[3];
      double var2 = -0.42;
      var45[0] = var2;
      double var65 = 0.0;
      var45[1] = var65;
      double var67 = 0.9;
      var45[2] = var67;
      var0.p = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var45);
      double[] var48 = new double[3];
      double var69 = 0.0;
      var48[0] = var69;
      double var71 = 0.0;
      var48[1] = var71;
      double var73 = 1.0;
      var48[2] = var73;
      var0.q = var48;
      double[] var50 = new double[3];
      double var75 = 0.0;
      var50[0] = var75;
      double var77 = 0.45;
      var50[1] = var77;
      double var79 = -0.35;
      var50[2] = var79;
      var0.r = var50;
      var0.s = true;
      var0.n = 0.45;
      var0.o = 0.3;
      var0.f = 7;
      return var0;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var31;
      if (var1.d) {
         var31 = var1.c;
      } else {
         var31 = 0.0;
      }

      double var10000 = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(var31 * 0.3) * 1.4 - 0.2;
      int var26 = var1.a;
      int var3 = var1.b;
      double var69 = var10000;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler3D var28 = (var4, var5, var7) -> {
         double var24 = (var4 + var7) / 2.0;
         int var26x = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var26, 0.5),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var26, 0.3),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var24 * 1.25)
         );
         if (var4 >= 1) {
            var26x = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var26x, var3, 0.65 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var7 - 0.55) / 0.45));
         }

         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var26x, 0.45 * need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(var24, var69, 0.12)),
            0.86 + 0.14 * Math.cos(var5 * (Math.PI * 2))
         );
      };

      for (int var29 = 0; var29 < 2; var29++) {
         boolean var64;
         if (var29 == 1) {
            var64 = true;
         } else {
            var64 = false;
         }

         var1.a(var64);
         need.clarity.modules.visual.cosmetics.CosmeticMeshState var10001 = a();
         double[] var10002 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.12, -0.02, -0.03);
         double[] var75 = new double[3];
         double var84 = 0.3;
         var75[0] = var84;
         double var86 = 1.0;
         var75[1] = var86;
         double var88 = -0.22;
         var75[2] = var88;
         double var78 = 0.5;
         double var90 = 0.036;
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var10001, var10002, var75, var78, var90, var28);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var92 = (var1x, var3x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var26, 0.45), 0.8 + 0.3 * var3x
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.12, -0.005, -0.03, 0.052, 0.036, 0.052, 8, 4, var92);
      }

      var1.a(false);
   }
}
