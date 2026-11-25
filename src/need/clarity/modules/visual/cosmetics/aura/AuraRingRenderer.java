package need.clarity.modules.visual.cosmetics.aura;

public final class AuraRingRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int a = 6;
   private static final double b = 0.018;
   private static final double c = 0.015;
   private final AuraOrbitSettings d;

   public AuraRingRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraOrbitSettings.a());
   }

   public AuraRingRenderer(AuraOrbitSettings var1) {
      this.d = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      int var14 = this.d.a(6);
      int var15 = this.d.b(var14);
      byte var44;
      if (var15 == 2) {
         var44 = 36;
      } else if (var15 == 1) {
         var44 = 30;
      } else {
         var44 = 24;
      }

      byte var16 = var44;
      double var112;
      if (var1.d) {
         var112 = var1.c;
      } else {
         var112 = 0.0;
      }

      double var17 = var112;
      double var19 = this.d.g();
      double var21 = this.d.f();

      for (int var23 = 0; var23 < var14; var23++) {
         double var59;
         if (var14 == 1) {
            var59 = 0.0;
         } else {
            var59 = (double)var23 / (var14 - 1);
         }

         double var26 = var21 * (0.8 + 0.22 * var59);
         double var67;
         if (var23 % 2 == 0) {
            var67 = 1.0;
         } else {
            var67 = -1.0;
         }

         double var30 = var23 * 2.399 + (Math.PI * 2) * var19 * 0.35 * var67;
         double var78;
         if (var23 == 0 && var14 >= 3) {
            var78 = 0.0;
         } else {
            var78 = 0.5 + 0.85 * var59;
         }

         double var34 = (Math.PI * 2) * var19 * (1.0 + 0.3 * var23) * var67;
         double var105;
         if (var1.d) {
            var105 = 0.03 * Math.sin(var17 * 1.3 + var23 * 1.9);
         } else {
            var105 = 0.0;
         }

         var1.b();
         double var121 = 0.0;
         double var10 = 0.0;
         var1.a(var121, var105, var10);
         var1.b(var30);
         var1.c(var78);
         var1.b(var34);
         a(var1, var23, var26, var16, var67);
         var1.c();
      }
   }

   private static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, int var1, double var2, int var4, double var5) {
      int var21 = var0.a;
      int var22 = var0.b;
      int var38;
      if (var1 % 2 == 0) {
         var38 = var21;
      } else {
         var38 = var22;
      }

      int var23 = var38;
      int var63;
      if (var1 % 2 == 0) {
         var63 = var22;
      } else {
         var63 = var21;
      }

      double[] var25 = var0.d();
      double var26 = var0.a();
      int var9 = var63;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var28 = (var9x, var11) -> {
         double var57;
         if (var5 > 0.0) {
            var57 = var9x;
         } else {
            var57 = 1.0 - var9x;
         }

         double var40 = 1.0;
         double var30x = Math.pow(var40 - var57, 2.2);
         int var32 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var9, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var23, 0.35), var30x);
         double var33 = 0.28 + 0.72 * var30x;
         double var90 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
            var25, var2 * Math.cos(var9x * (Math.PI * 2)), 0.0, var2 * Math.sin(var9x * (Math.PI * 2)), var26
         );
         double var68 = var33 * var90 * (0.55 + 0.45 * var11);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var32, var68);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, 0.0, var2 - 0.018, var2 + 0.018, var4, var28);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var10000 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var28.at(var1x, 0.5), 0.75 + 0.25 * var3);
      double var67 = -0.015;
      double var83 = 0.015;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var18 = var10000;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, var67, var83, var2, var2, var4, var18, false, false);
      double var30 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var25, var2, 0.0, 0.0, var26);
      if (var30 > 0.02) {
         int var126 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var23, 0.55);
         double var87 = 0.0;
         double var101 = 0.0;
         double var112 = 0.028;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var122 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
            (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var126, 0.3), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var126, 0.7), var3
            ),
            var30
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, var2, var87, var101, var112, 6, 3, var122);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var125 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
            (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var23, 0.3), 0.2), var30
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, var2, 0.0, 0.0, 0.06, 6, 3, var125);
      }
   }
}
