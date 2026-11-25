package need.clarity.modules.visual.cosmetics.aura;

public final class AuraSwordRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int a = 12;
   private static final double b = 0.58;
   private static final double c = 0.042;
   private static final double d = 0.011;
   private static final double e = 0.21;
   private final AuraOrbitSettings f;

   public AuraSwordRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraOrbitSettings.a());
   }

   public AuraSwordRenderer(AuraOrbitSettings var1) {
      this.f = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      int var20 = this.f.a(12);
      int var21 = this.f.b(var20);
      double var47;
      if (var1.d) {
         var47 = var1.c;
      } else {
         var47 = 0.0;
      }

      double var22 = var47;
      double var24 = this.f.f();
      double var26 = this.f.b();
      double var28 = Math.max(0.7, Math.min(1.0, (Math.PI * 2) * var24 / var20 / 0.75));

      for (int var30 = 0; var30 < var20; var30++) {
         double var31 = this.f.a(var30, var20);
         double var33 = 0.05 * Math.sin(var22 * 1.6 + var30 * 1.1);
         double var35 = 0.12 * Math.sin(var22 * 1.7 + var30 * 2.3);
         this.a(var1, var31, var33, var24, var26, var21, var30);
         var1.b();
         var1.a(var24 * Math.sin(var31), var33, var24 * Math.cos(var31));
         var1.b(var31);
         var1.d(-var26 * Math.PI / 2.0 + var35);
         var1.a(var28);
         var1.a(0.0, -0.21, 0.0);
         var1.b(0.8);
         double var37 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1);
         if (var37 > 0.02) {
            a(var1, var37, need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, 2.6, var30 * 1.4));
         }

         var1.c();
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6, double var8, int var10, int var11) {
      byte var66;
      if (var10 == 2) {
         var66 = 4;
      } else if (var10 == 1) {
         var66 = 3;
      } else {
         var66 = 3;
      }

      byte var25 = var66;
      double var10000 = Math.max(var6, 0.3);
      double var77 = var8 * 0.24;
      double var98 = var10000;
      double var79 = var77 / var98;
      double var28 = var2 - var79;
      double var30 = 0.6;
      double[][] var32 = new double[var66 + 1][];

      for (int var33 = 0; var33 <= var25; var33++) {
         double var140 = var28 - var8 * var30 * var33 / var25;
         var32[var33] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var6 * Math.sin(var140), var4, var6 * Math.cos(var140));
      }

      int var55 = var1.b;
      int var69 = var1.a;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var35 = (var2x, var4x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var55, var69, var4x), 0.34 * Math.pow(1.0 - var4x, 1.5)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var32, 0.08, 0.0, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 1.0, 0.0), var35);
      if (var10 >= 1) {
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var1, var32, 0.06, 0.0, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(Math.sin(var2), 0.0, Math.cos(var2)), var35
         );
      }
   }

   private static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3) {
      int var28 = var0.a;
      int var29 = var0.b;
      int var30 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var28, 0.35), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var29, 0.55), 0.45
      );
      double var197 = 0.15;
      int var31 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var29, -1, var197);
      double[] var53 = new double[3];
      double var10 = 0.0;
      var53[0] = var10;
      double var271 = 0.22039999999999998;
      var53[1] = var271;
      double var273 = 0.45239999999999997;
      var53[2] = var273;
      double[] var32 = var53;
      double[] var55 = new double[3];
      double var275 = 0.042;
      var55[0] = var275;
      double var277 = 0.04074;
      var55[1] = var277;
      double var279 = 0.033600000000000005;
      var55[2] = var279;
      double[] var33 = var55;
      double[] var57 = new double[3];
      double var281 = 0.011;
      var57[0] = var281;
      double var283 = 0.011;
      var57[1] = var283;
      double var285 = 0.0088;
      var57[2] = var285;
      double[] var34 = var57;
      double[][][] var35 = new double[3][4][];
      int[][] var36 = new int[3][4];

      for (int var37 = 0; var37 < 3; var37++) {
         double[][] var10000 = var35[var37];
         double[] var239 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var33[var37], var32[var37], 0.0);
         var10000[0] = var239;
         var10000 = var35[var37];
         double[] var242 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var32[var37], var34[var37]);
         var10000[1] = var242;
         var10000 = var35[var37];
         double[] var248 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var33[var37], var32[var37], 0.0);
         var10000[2] = var248;
         var10000 = var35[var37];
         double[] var251 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var32[var37], -var34[var37]);
         var10000[3] = var251;
         double var471 = var32[var37] / 0.58;
         int var476 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var30, 0.3), var30, 0.4 + 0.6 * var471);
         int var478 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var30, var29, 0.5 * var471), 0.55);
         int[] var482 = var36[var37];
         int var263 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var478, var1);
         var482[0] = var263;
         int[] var483 = var36[var37];
         int var265 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var476, var1);
         var483[1] = var265;
         int[] var484 = var36[var37];
         int var267 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var478, var1);
         var484[2] = var267;
         int[] var485 = var36[var37];
         int var270 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var476, 0.86), var1);
         var485[3] = var270;
      }

      for (byte var468 = 0; var468 < 2; var468 += 1) {
         for (int var38 = 0; var38 < 4; var38++) {
            int var39 = var38 + 1 & 3;
            var0.a(
               var35[var468][var38],
               var35[var468][var39],
               var35[var468 + 1][var39],
               var35[var468 + 1][var38],
               var36[var468][var38],
               var36[var468][var39],
               var36[var468 + 1][var39],
               var36[var468 + 1][var38]
            );
         }
      }

      double[] var469 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.58, 0.0);
      int var470 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var29, 0.85), var1);

      for (byte var473 = 0; var473 < 4; var473 += 1) {
         int var475 = var473 + 1 & 3;
         var0.a(var35[2][var473], var35[2][var475], var469, var36[2][var473], var36[2][var475], var470);
      }

      double var217 = 0.25 + 0.5 * var3;
      int var474 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var29, -1, var217), var1);
      int var40 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var28, var29, 0.5 + 0.4 * var3), var1);

      for (byte var41 = -1; var41 <= 1; var41 += 2) {
         double var42 = var41 * 0.0135;
         var0.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-0.008, 0.028999999999999998, var42),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.008, 0.028999999999999998, var42),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.005, 0.41759999999999997, var42),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-0.005, 0.41759999999999997, var42),
            var40,
            var40,
            var474,
            var474
         );
      }

      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
         var0,
         -0.095,
         -0.018,
         -0.014,
         0.095,
         0.005,
         0.014,
         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var31, 0.25), var1),
         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var31, var1)
      );
      int var477 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var28, 0.55);
      double[] var10001 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -0.018, 0.0);
      double[] var10002 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -0.11, 0.0);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var445 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
         (var1x, var3x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var477, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var477, 0.4), (int)(var3x * 6.0) % 2),
         var1
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, var10001, var10002, 0.013, 0.013, 4, var445, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var461 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
         (var1x, var3x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var31, 0.3), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var31, 0.4), var3x
         ),
         var1
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, 0.0, -0.128, 0.0, 0.022, 5, 3, var461);
   }
}
