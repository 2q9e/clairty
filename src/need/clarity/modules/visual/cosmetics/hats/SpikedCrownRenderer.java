package need.clarity.modules.visual.cosmetics.hats;

public final class SpikedCrownRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double a = 0.262;
   static final double b = 0.288;
   static final double c = 0.095;
   static final double d = 0.06;
   static final int e = 24;
   static final int f = 9;
   static final double[] g;
   private static final double h = Math.PI * 2;
   private final HatRenderSettings i;

   public SpikedCrownRenderer() {
      this(HatRenderSettings.a());
   }

   public SpikedCrownRenderer(HatRenderSettings var1) {
      this.i = var1;
   }

   private static double a(double var0) {
      return 0.262 + 0.025999999999999968 * var0 / 0.095;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var160;
      if (var1.d) {
         var160 = var1.c;
      } else {
         var160 = 0.0;
      }

      double var22 = var160;
      int var24 = var1.a;
      int var25 = var1.b;
      int var26 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var24, 0.22);
      int var27 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var24, 0.5);
      var1.b();
      double var164 = 0.0;
      double var267;
      if (this.i.i()) {
         var267 = 0.06;
      } else {
         var267 = 0.0;
      }

      double var9 = 0.0;
      var1.a(var164, var267, var9);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var486 = (var3, var5) -> HatMeshPrimitives.a(var26, var3, 0.25 + 0.6 * var5, var22, 0.1);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.095, 0.262, 0.288, 24, var486, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var28 = (var3, var5) -> HatMeshPrimitives.a(var24, var3, 0.7 + 0.3 * var5, var22, 0.1);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.018, 0.266, a(0.018) + 0.004, 24, var28, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.077, 0.095, a(0.077) + 0.004, 0.292, 24, var28, false, false);

      for (int var29 = 0; var29 < 18; var29++) {
         double var509 = var29 * (Math.PI * 2) / 18.0;
         if (!b(var509)) {
            double var514 = 0.048;
            double var517 = a(var514) + 0.002;
            double[] var40 = HatMeshPrimitives.a(var517, var509, var514);
            double[] var10000 = HatMeshPrimitives.a(var517 + 0.012, var509, var514);
            double var521 = var29 / 18.0;
            double[] var264 = var10000;
            double var322 = 0.0105;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var431 = (var5, var7) -> HatMeshPrimitives.a(var24, var521, 0.55 + 0.4 * var7, var22, 0.1);
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var40, var264, var322, 4, var431);
         }
      }

      double[] var68 = new double[3];
      double var275 = Math.PI / 2;
      var68[0] = var275;
      double var279 = (Math.PI / 2) + Math.toRadians(40.0);
      var68[1] = var279;
      double var283 = (Math.PI / 2) - Math.toRadians(40.0);
      var68[2] = var283;
      double[] var506 = var68;

      for (int var30 = 0; var30 < 3; var30++) {
         boolean var126;
         if (var30 == 0) {
            var126 = true;
         } else {
            var126 = false;
         }

         double var118;
         if (var126) {
            var118 = 0.038;
         } else {
            var118 = 0.024;
         }

         HatMeshPrimitives.a(var1, a(0.048) + 0.002, var506[var30], 0.048);
         double var10002 = var118 * 0.98;
         double var10003 = var118 * 1.34;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var470 = (var3, var5) -> HatMeshPrimitives.a(var24, var3, 0.85, var22, 0.1);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.004, var10002, var10003, 8, var470);
         double var320;
         if (var126) {
            var320 = 0.026;
         } else {
            var320 = 0.017;
         }

         double var405;
         if (var126) {
            var405 = 0.012;
         } else {
            var405 = 0.008;
         }

         double var495 = var30 * 2.3;
         HatMeshPrimitives.a(var1, var118, var320, var405, 6, var25, var27, var495);
         double var205 = 0.0;
         double var318;
         if (var126) {
            var318 = 0.026;
         } else {
            var318 = 0.017;
         }

         double var407 = 0.0;
         double[] var207 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var205, var318, var407);
         double var248;
         if (var126) {
            var248 = 0.07;
         } else {
            var248 = 0.05;
         }

         int var352 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var25, 0.6);
         double var412 = HatMeshPrimitives.a(var1, 3.1, var30 * 0.31);
         HatMeshPrimitives.a(var1, var207, var248, var352, var412);
         var1.c();
      }

      for (byte var507 = 0; var507 < 9; var507 += 1) {
         double var31 = (Math.PI / 2) + var507 * (Math.PI * 2) / 9.0;
         double var35 = g[var507];
         double var523 = 0.5 + 0.5 * Math.sin(var22 * 2.4 + var507 * 0.8);
         double var178 = 0.15;
         double var285 = 0.3;
         double var375 = var523;
         double var287 = var285 * var375;
         double var180 = var178 + var287;
         int var524 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var25, var180);
         double[] var42 = HatMeshPrimitives.a(0.27799999999999997, var31, 0.089);
         double var43 = 0.03 + 0.04 * var35;
         double[] var45 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var42, var43 * Math.cos(var31), var35, var43 * Math.sin(var31));
         double var297 = 0.026 + 0.05 * var35;
         byte var448 = var507;
         int var489 = var524;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var421 = (var5, var7) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            HatMeshPrimitives.a(var24, var448 / 9.0, 0.35 + 0.4 * (1.0 - var7), var22, 0.1), var489, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var7 - 0.55) / 0.45)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var42, var45, var297, 4, var421);
         if (var35 > 0.2) {
            HatMeshPrimitives.a(
               var1,
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var45, 0.0, 0.008, 0.0),
               0.07,
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var25, 0.7),
               HatMeshPrimitives.a(var1, 3.7, var507 * 0.19)
            );
         }
      }

      for (byte var508 = 0; var508 < 9; var508 += 1) {
         double var511 = (Math.PI / 2) + (var508 + 0.5) * (Math.PI * 2) / 9.0;
         double[] var516 = HatMeshPrimitives.a(0.27999999999999997, var511, 0.089);
         double[] var37 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var516, 0.012 * Math.cos(var511), 0.062, 0.012 * Math.sin(var511));
         double var305 = 0.022;
         byte var453 = var508;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var427 = (var4, var6) -> HatMeshPrimitives.a(var24, (var453 + 0.5) / 9.0, 0.4 + 0.5 * (1.0 - var6), var22, 0.1);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var516, var37, var305, 4, var427);
      }

      var1.c();
   }

   private static boolean b(double var0) {
      double var9 = Math.toRadians(12.0);
      double[] var21 = new double[3];
      double var5 = Math.PI / 2;
      var21[0] = var5;
      double var70 = (Math.PI / 2) + Math.toRadians(40.0);
      var21[1] = var70;
      double var74 = (Math.PI / 2) - Math.toRadians(40.0);
      var21[2] = var74;

      for (double var54 : var21) {
         if (Math.abs(((var0 - var54) % (Math.PI * 2) + (Math.PI * 2) + Math.PI) % (Math.PI * 2) - Math.PI) < var9) {
            return true;
         }
      }

      return false;
   }

   static {
      double[] var4 = new double[9];
      double var2 = 0.27;
      var4[0] = var2;
      double var13 = 0.17;
      var4[1] = var13;
      double var15 = 0.21;
      var4[2] = var15;
      double var17 = 0.15;
      var4[3] = var17;
      double var19 = 0.19;
      var4[4] = var19;
      double var21 = 0.19;
      var4[5] = var21;
      double var23 = 0.15;
      var4[6] = var23;
      double var25 = 0.21;
      var4[7] = var25;
      double var27 = 0.17;
      var4[8] = var27;
      g = var4;
   }
}
