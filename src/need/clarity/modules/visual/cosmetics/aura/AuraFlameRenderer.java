package need.clarity.modules.visual.cosmetics.aura;

public final class AuraFlameRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int a = 16761395;
   public static final int b = 16726802;
   public static final int c = 412;
   private static final int d = 10;
   private static final int e = 10;
   private static final int f = 16;
   private static final double g = 0.02;
   private final AuraElementSettings h;

   public AuraFlameRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraElementSettings.a());
   }

   public AuraFlameRenderer(AuraElementSettings var1) {
      this.h = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var92;
      if (var1.d) {
         var92 = var1.c;
      } else {
         var92 = 0.0;
      }

      double var22 = var92;
      double var24 = 0.35 + 0.27 * this.h.d();
      double var26 = this.h.e();
      double[] var28 = var1.d();
      this.a(var1, var24, need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, 3.1, 0.0));

      for (int var29 = 0; var29 < 10; var29++) {
         double var30 = (Math.PI * 2) * (var29 + 0.35 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var29 * 13 + 1) - 0.5)) / 10.0;
         double var32 = var24 * (0.94 + 0.12 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var29 * 13 + 2));
         double var10000 = var26 * (0.58 + 0.47 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var29 * 13 + 3));
         double var36 = 0.28 * (0.85 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var29 * 13 + 4)) * Math.sqrt(this.h.d());
         double var144 = var32 * Math.cos(var30);
         double var186 = var32 * Math.sin(var30);
         double var236 = var10000;
         this.a(var1, var28, var144, var186, var236, var36, var29, var22, true);
      }

      for (byte var264 = 0; var264 < 10; var264 += 1) {
         double var265 = (Math.PI * 2) * (var264 + 0.5) / 10.0;
         double var267 = var24 * 1.06;
         double var269 = var26 * (0.2 + 0.2 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var264 * 17 + 5));
         double var148 = var267 * Math.cos(var265);
         double var194 = var267 * Math.sin(var265);
         double var244 = var269;
         double var250 = 0.17 * Math.sqrt(this.h.d());
         int var259 = var264 + 40;
         this.a(var1, var28, var148, var194, var244, var250, var259, var22, false);
      }

      this.a(var1, var28, var24, var26, var22);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4) {
      double var23 = 0.34 + 0.1 * var4;
      int var25 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.2);
      int var26 = var1.b;
      double var10002 = var2 - 0.28;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var55 = (var4x, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var26, var25, var6), var23 * var6 * var6
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.02, var10002, var2, 20, var55);
      double var10003 = var2 + 0.32;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var57 = (var4x, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var25, var26, var6), var23 * (1.0 - var6) * (1.0 - var6)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.02, var2, var10003, 20, var57);
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, double var7, double var9, int var11, double var12, boolean var14
   ) {
      byte var193;
      if (var14) {
         var193 = 4;
      } else {
         var193 = 3;
      }

      byte var31 = var193;
      double var32 = Math.sqrt(var3 * var3 + var5 * var5);
      double var34 = var3 / var32;
      double var36 = var5 / var32;
      double var38 = -var36;
      double var40 = var34;
      double var191;
      if (var1.d) {
         var191 = 0.86 + 0.1 * Math.sin(var12 * 8.0 + var11 * 2.1) + 0.06 * Math.sin(var12 * 13.7 + var11 * 0.9);
      } else {
         var191 = 0.93;
      }

      double var44 = var7 * var191;
      double var46 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var3, var44 * 0.5, var5, var1.a());
      if (!(var46 <= 0.03)) {
         double[][] var48 = new double[var193 + 1][];
         double[] var49 = new double[var193 + 1];

         for (int var50 = 0; var50 <= var31; var50++) {
            double var51 = (double)var50 / var31;
            double var54 = 0.2 * var44 * Math.pow(var51, 1.7);
            double var57 = -0.14 * var44 * Math.pow(var51, 1.5);
            double var61 = 0.0;
            double var63 = 0.0;
            if (var1.d) {
               var61 = 0.06 * var51 * Math.sin(var12 * 3.1 + var11 * 1.7 - var51 * 2.6);
               var63 = 0.05 * var51 * Math.sin(var12 * 2.3 + var11 * 2.3 - var51 * 2.1);
            }

            double var10000 = var38 * (var54 + var61) + var34 * (var57 + var63);
            double var67 = var40 * (var54 + var61) + var36 * (var57 + var63);
            double var380 = var10000;
            double[] var287 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var3 + var380, 0.02 + var44 * var51, var5 + var67);
            var48[var50] = var287;
            var49[var50] = var9 * a(var51);
         }

         double[] var467 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var38, 0.0, var40);
         double[] var468 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var34, 0.0, var36);
         this.a(var1, var48, var49, var467, var46, 0.85);
         this.a(var1, var48, var49, var468, var46, 0.85);
         if (var14) {
            double[][] var469 = new double[4][];
            double[] var56 = new double[4];

            for (byte var470 = 0; var470 <= 3; var470 += 1) {
               double var59 = (double)var470 / 3;
               var469[var470] = var48[(int)Math.round(var59 * 0.75 * var31)];
               var56[var470] = var9 * 0.42 * a(var59 * 0.8);
            }

            this.a(var1, var469, var56, var467, var46);
            this.a(var1, var469, var56, var468, var46);
         }
      }
   }

   private static double a(double var0) {
      return var0 < 0.28 ? 0.6 + 0.4 * Math.sin(var0 / 0.28 * Math.PI / 2.0) : Math.pow(Math.max(0.0, (1.0 - var0) / 0.72), 0.9);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[][] var2, double[] var3, double[] var4, double var5, double var7) {
      int var20 = var2.length;
      int var21 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.15);
      int var22 = var1.b;
      double[][] var23 = new double[var20][];
      double[][] var24 = new double[var20][];
      a(var2, var3, var4, var23, var24);

      for (int var25 = 0; var25 < var20 - 1; var25++) {
         double var10000 = var25 / (var20 - 1.0);
         double var28 = (var25 + 1) / (var20 - 1.0);
         double var93 = var10000;
         int var30 = a(var21, var22, var93, var7, var5);
         int var31 = a(var21, var22, var28, var7, var5);
         int var32 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var30, 0.22);
         int var33 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var31, 0.22);
         var1.a(var23[var25], var2[var25], var2[var25 + 1], var23[var25 + 1], var32, var30, var31, var33);
         var1.a(var2[var25], var24[var25], var24[var25 + 1], var2[var25 + 1], var30, var32, var33, var31);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[][] var2, double[] var3, double[] var4, double var5) {
      int var18 = var2.length;
      double[][] var19 = new double[var18][];
      double[][] var20 = new double[var18][];
      a(var2, var3, var4, var19, var20);
      int var21 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.75);
      int var22 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.25);

      for (int var23 = 0; var23 < var18 - 1; var23++) {
         double var24 = var23 / (var18 - 1.0);
         double var26 = (var23 + 1) / (var18 - 1.0);
         int var28 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var21, var22, var24), 0.95 * (1.0 - Math.pow(var24, 1.4))),
            var5
         );
         int var29 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var21, var22, var26), 0.95 * (1.0 - Math.pow(var26, 1.4))),
            var5
         );
         var1.a(var19[var23], var20[var23], var20[var23 + 1], var19[var23 + 1], var28, var28, var29, var29);
      }
   }

   private static int a(int var0, int var1, double var2, double var4, double var6) {
      double var39 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var2 - 0.06) / 0.62);
      return need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var0, var1, var39), var4 * (1.0 - Math.pow(var2, 3.2))), var6
      );
   }

   private static void a(double[][] var0, double[] var1, double[] var2, double[][] var3, double[][] var4) {
      for (int var19 = 0; var19 < var0.length; var19++) {
         double[] var20 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, var19);
         double var21 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var2, var20);
         double[] var33 = new double[3];
         double var69 = var2[0] - var20[0] * var21;
         var33[0] = var69;
         double var74 = var2[1] - var20[1] * var21;
         var33[1] = var74;
         double var79 = var2[2] - var20[2] * var21;
         var33[2] = var79;
         double[] var182 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var33);
         double var24 = var1[var19] * 0.5;
         var3[var19] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var0[var19][0] + var182[0] * var24, var0[var19][1] + var182[1] * var24, var0[var19][2] + var182[2] * var24
         );
         var4[var19] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var0[var19][0] - var182[0] * var24, var0[var19][1] - var182[1] * var24, var0[var19][2] - var182[2] * var24
         );
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, double var7) {
      for (int var23 = 0; var23 < 16; var23++) {
         double var24 = 2.2 + 2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var23 * 11 + 1);
         double var56;
         if (var1.d) {
            var56 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var7 / var24 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var23 * 11 + 2));
         } else {
            var56 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var23 * 11 + 2);
         }

         double var28 = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var23 * 11 + 3) + var56 * 1.4;
         double var30 = var3 * (0.55 + 0.55 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var23 * 11 + 4)) * (1.0 - 0.25 * var56);
         double var32 = var30 * Math.cos(var28);
         double var34 = var30 * Math.sin(var28);
         double var36 = 0.02 + var56 * (var5 + 0.35);
         double var38 = 0.95 * Math.sin(Math.PI * Math.pow(var56, 0.7)) * need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var32, var36, var34, var1.a());
         if (!(var38 < 0.04)) {
            double var40 = 0.028 * (1.0 - 0.6 * var56) * (0.8 + 0.5 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var23 * 11 + 6));
            int var42 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.5), var1.b, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var56 * 1.2)
               ),
               var38
            );
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var32 - var40, var36, var34),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var32, var36 - var40 * 1.6, var34),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var32 + var40, var36, var34),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var32, var36 + var40 * 1.6, var34),
               var42
            );
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var32, var36, var34 - var40),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var32, var36 - var40 * 1.6, var34),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var32, var36, var34 + var40),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var32, var36 + var40 * 1.6, var34),
               var42
            );
         }
      }
   }
}
