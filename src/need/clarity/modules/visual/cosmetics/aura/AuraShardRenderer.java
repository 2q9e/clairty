package need.clarity.modules.visual.cosmetics.aura;

public final class AuraShardRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int a = 12;
   private final AuraOrbitSettings b;

   public AuraShardRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraOrbitSettings.a());
   }

   public AuraShardRenderer(AuraOrbitSettings var1) {
      this.b = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      int var13 = this.b.a(12);
      int var14 = this.b.b(var13);
      byte var92;
      if (var14 == 2) {
         var92 = 6;
      } else if (var14 == 1) {
         var92 = 5;
      } else {
         var92 = 4;
      }

      byte var15 = var92;
      double var93;
      if (var1.d) {
         var93 = var1.c;
      } else {
         var93 = 0.0;
      }

      double var16 = var93;
      double var18 = this.b.f();

      for (int var20 = 0; var20 < var13; var20++) {
         double var21 = this.b.a(var20, var13);
         double var23 = 0.85 + 0.35 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var20 * 5 + 3);
         double var10000 = 0.11 * Math.sin(var16 * 1.3 + var20 * 1.9) + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var20 * 7 + 11) - 0.5) * 0.26;
         double var27 = var16 * (1.2 + 0.4 * (var20 % 3)) + var20;
         double var29 = 1.0 + 0.22 * Math.sin(var16 * 3.1 + var20 * 1.7);
         var1.b();
         double var102 = var18 * Math.sin(var21);
         double var151 = var10000;
         double var185 = var18 * Math.cos(var21);
         var1.a(var102, var151, var185);
         var1.b(var21);
         var1.c(0.22);
         var1.b(var27);
         double var31 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1);
         if (var31 > 0.02) {
            a(var1, var23, var29, var15, var31);
         }

         var1.c();
      }
   }

   private static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, int var5, double var6) {
      double var21 = 0.4 * var1;
      double var23 = 0.22 * var1;
      double var25 = 0.068 * var1;
      int var27 = var0.a;
      int var28 = var0.b;
      int var29 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var27, var28, 0.3), 0.12), var3
      );
      int var10000 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var28, 0.3);
      int var31 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var27, 0.45);
      double[] var32 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0);
      double[] var100 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var21, 0.0);
      int var20 = var10000;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var153 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
         (var2, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var29, var20, var4), var6
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, var32, var100, var25, var5, var153);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
         var0,
         var32,
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -var23, 0.0),
         var25,
         var5,
         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a((var2, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var29, var31, var4), var6)
      );
      int var81 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var28, 0.3);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var34 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
         (var2, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var27, 0.3), var81, 1.0 - var4), 0.14
         ),
         var6
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
         var0,
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -0.01, 0.0),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var21 * 1.18, 0.0),
         var25 * 1.6,
         var5,
         var34
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
         var0,
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -0.01, 0.0),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -var23 * 1.18, 0.0),
         var25 * 1.6,
         var5,
         var34
      );
   }
}
