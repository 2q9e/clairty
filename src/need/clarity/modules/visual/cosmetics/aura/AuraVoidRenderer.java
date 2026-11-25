package need.clarity.modules.visual.cosmetics.aura;

public final class AuraVoidRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int a = 13073919;
   public static final int b = 3805050;
   public static final int c = 360;
   private static final int d = 4;
   private static final int e = 8;
   private static final int f = 6;
   private static final int g = 8;
   private static final int h = 22;
   private static final double i = 0.012;
   private static final double j = 0.02;
   private static final double k = 0.028;
   private final AuraElementSettings l;

   public AuraVoidRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraElementSettings.a());
   }

   public AuraVoidRenderer(AuraElementSettings var1) {
      this.l = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var46;
      if (var1.d) {
         var46 = var1.c;
      } else {
         var46 = 0.0;
      }

      double var17 = var46;
      double var19 = 0.35 + 0.75 * this.l.d();
      double var21 = this.l.e();
      double[] var23 = var1.d();
      this.a(var1, var23, var19, var46);

      for (int var24 = 0; var24 < 6; var24++) {
         this.a(var1, var23, var19, var21, var24, var17);
      }

      for (int var83 = 0; var83 < 8; var83++) {
         this.b(var1, var23, var19, var21, var83, var17);
      }

      this.a(var1, var19, var21, var17);
      this.a(var1, var23, var19, var21, var17);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5) {
      double var7 = 1.0;
      double var219;
      if (var1.d) {
         var219 = 0.025 * Math.sin(var5 * 1.7);
      } else {
         var219 = 0.0;
      }

      double var172 = var7 + var219;
      double var31 = var3 * var172;
      int var10000 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var1.b, 0.16);
      int var10001 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var1.b, 0.55);
      final int var10004 = var10000;
      final int var10005 = var10001;
      int var35 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.2);
      double var156 = 0.012;
      double var221 = var31 * 1.15;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var272 = (var2x, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var10004, var10005, var4 * var4),
         0.88 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var4 - 0.72) / 0.28))
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var156, var221, 24, var272);
      double var10002 = var31 * 0.8;
      double var10003 = var31 * 0.9;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var291 = (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.b, var35, var6), a(var4, var5) * var6
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.028, var10002, var10003, 20, var291);
      var10002 = var31 * 0.9;
      var10003 = var31 * 1.0;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var293 = (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var35, var1.a, var6), a(var4, var5) * (1.0 - var6)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.028, var10002, var10003, 20, var293);
      double var150;
      if (var1.d) {
         var150 = var5 * 0.7;
      } else {
         var150 = 0.0;
      }

      double var38 = var150;

      for (int var40 = 0; var40 < 4; var40++) {
         double var41 = (Math.PI * 2) * var40 / 4.0 + var38;
         double var43 = 0.0;
         double var45 = 0.0;

         for (int var47 = 0; var47 <= 8; var47++) {
            double var48 = var47 / 8.0;
            double var50 = var31 * (0.88 - 0.76 * var48);
            double var52 = var41 + 2.0 * var48;
            double var54 = var50 * Math.cos(var52);
            double var56 = var50 * Math.sin(var52);
            if (var47 > 0) {
               double var58 = (var47 - 1) / 8.0;
               var10000 = a(var1, var35, var58);
               int var61 = a(var1, var35, var48);
               double var295 = 0.11 * (1.0 - 0.55 * var58);
               double var24 = 0.02;
               int var27 = var10000;
               need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, var43, var45, var54, var56, var295, var24, var27, var61);
            }

            var43 = var54;
            var45 = var56;
         }
      }

      double var143 = 0.055;
      double var217;
      if (var1.d) {
         var217 = 0.012 * Math.sin(var5 * 4.0);
      } else {
         var217 = 0.0;
      }

      double var309 = var143 + var217;
      double var169 = 0.0;
      double var233 = 0.0;
      double var270 = var309;
      double var289 = 0.028;
      double var300 = 0.0;
      double var303 = 0.9;
      int var302 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(-1, var303);
      int var307 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var1.a, 0.0);
      need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, var169, var233, var270, var289, 8, var300, var302, var307);
   }

   private static double a(double var0, double var2) {
      double var10000 = 0.5 + 0.5 * Math.cos((Math.PI * 2) * (var0 * 2.0 - var2 * 0.35));
      double var20 = 0.3;
      double var26 = 0.6;
      double var34 = var10000;
      double var28 = var26 * var34;
      return var20 + var28;
   }

   private static int a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, int var1, double var2) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1, var0.a, var2), 0.65 * Math.pow(1.0 - var2, 0.8));
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, int var7, double var8) {
      double var54 = (Math.PI * 2) * (var7 + 0.3 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 31 + 1) - 0.5)) / 6.0;
      double var230;
      if (var1.d) {
         var230 = var8 * 0.18;
      } else {
         var230 = 0.0;
      }

      double var24 = var54 + var230;
      double var26 = var3 * (0.8 + 0.12 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 31 + 2));
      double var28 = var5 * (0.5 + 0.42 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 31 + 3));
      double var30 = Math.cos(var24);
      double var32 = Math.sin(var24);
      double var34 = -var32;
      double var84;
      if (var1.d) {
         var84 = 0.1 * Math.sin(var8 * 1.3 + var7 * 2.2);
      } else {
         var84 = 0.0;
      }

      double[] var10000 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var26 * var30, 0.02, var26 * var32);
      double[] var41 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var26 + 0.05) * var30 + var34 * 0.25, var28 * 0.35, (var26 + 0.05) * var32 + var30 * 0.25);
      double[] var42 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
         var26 * 0.65 * var30 + var34 * (0.35 + var84), var28 * 0.72, var26 * 0.65 * var32 + var30 * (0.35 + var84)
      );
      double[] var43 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var26 * 0.28 * var30 + var34 * 0.42, var28, var26 * 0.28 * var32 + var30 * 0.42);
      double[][] var140 = new double[4][];
      double[] var301 = var10000;
      var140[0] = var301;
      var140[1] = var41;
      var140[2] = var42;
      var140[3] = var43;
      double[][] var45 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(5, var140);
      int var10002 = 5 / 2;
      double var10001 = var45[2][0];
      int var10003 = 5 / 2;
      double var386 = var45[2][1];
      int var10004 = 5 / 2;
      double var46 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var10001, var386, var45[2][2], var1.a());
      if (!(var46 <= 0.03)) {
         double[] var48 = new double[6];

         for (int var49 = 0; var49 <= 5; var49++) {
            double var385 = (double)var49 / 5;
            double var224 = 0.22;
            double var314 = 1.0;
            double var383 = Math.pow(var385, 0.9);
            double var316 = var314 - var383;
            double var228 = var224 * var316 + 0.01;
            var48[var49] = var228;
         }

         this.a(var1, var45, var48, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var34, 0.0, var30), var46);
         this.a(var1, var45, var48, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var30, 0.0, var32), var46);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[][] var2, double[] var3, double[] var4, double var5) {
      int var21 = var2.length;
      double[][] var22 = new double[var21][];
      double[][] var23 = new double[var21][];

      for (int var24 = 0; var24 < var21; var24++) {
         double[] var25 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var2, var24);
         double var26 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var4, var25);
         double[] var54 = new double[3];
         double var189 = var4[0] - var25[0] * var26;
         var54[0] = var189;
         double var194 = var4[1] - var25[1] * var26;
         var54[1] = var194;
         double var199 = var4[2] - var25[2] * var26;
         var54[2] = var199;
         double[] var30 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var54);
         double var31 = var3[var24] * 0.5;
         var22[var24] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var2[var24][0] + var30[0] * var31, var2[var24][1] + var30[1] * var31, var2[var24][2] + var30[2] * var31
         );
         var23[var24] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var2[var24][0] - var30[0] * var31, var2[var24][1] - var30[1] * var31, var2[var24][2] - var30[2] * var31
         );
      }

      int var348 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var1.b, 0.22);
      int var349 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.1);

      for (byte var350 = 0; var350 < var21 - 1; var350 += 1) {
         double var10000 = var350 / (var21 - 1.0);
         double var351 = (var350 + 1) / (var21 - 1.0);
         double var82 = 1.0;
         double var175 = Math.pow(var10000, 2.6);
         double var33 = var82 - var175;
         double var35 = 1.0 - Math.pow(var351, 2.6);
         int var37 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var348, 0.86 * var33), var5);
         int var38 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var348, 0.86 * var35), var5);
         int var39 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var349, 0.5 * var33), var5);
         int var40 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var349, 0.5 * var35), var5);
         var1.a(var22[var350], var2[var350], var2[var350 + 1], var22[var350 + 1], var39, var37, var38, var40);
         var1.a(var2[var350], var23[var350], var23[var350 + 1], var2[var350 + 1], var37, var39, var40, var38);
      }
   }

   private void b(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, int var7, double var8) {
      double var116;
      if (var7 % 2 == 0) {
         var116 = 1.0;
      } else {
         var116 = -1.0;
      }

      double var25 = 0.16 * var116 * (0.7 + 0.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 37 + 1));
      double var57 = (Math.PI * 2) * (var7 + 0.3 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 37 + 2) - 0.5)) / 8.0;
      double var174;
      if (var1.d) {
         var174 = var8 * var25;
      } else {
         var174 = 0.0;
      }

      double var27 = var57 + var174;
      double var29 = var3 * (0.72 + 0.34 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 37 + 3));
      double var67 = var5 * (0.16 + 0.7 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 37 + 4));
      double var212;
      if (var1.d) {
         var212 = 0.07 * Math.sin(var8 * 1.1 + var7 * 1.9);
      } else {
         var212 = 0.0;
      }

      double var31 = var67 + var212;
      double var33 = 0.22 + 0.16 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 37 + 5);
      double var35 = var33 * 0.34;
      double var37 = var29 * Math.cos(var27);
      double var39 = var29 * Math.sin(var27);
      double var41 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var37, var31, var39, var1.a());
      if (!(var41 <= 0.03)) {
         int var43 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var1.b, 0.35), 0.92);
         int var44 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.15), 0.96);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var45 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
            (var2x, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var43, var44, Math.pow(var4, 1.6)), var41
         );
         var1.b();
         var1.a(var37, var31, var39);
         double var157;
         if (var1.d) {
            var157 = var8 * 0.9 * var116 + var7;
         } else {
            var157 = var7;
         }

         var1.b(var157);
         double var141 = (var7 % 3 - 1) * 0.35;
         double var222;
         if (var1.d) {
            var222 = 0.25 * Math.sin(var8 * 0.8 + var7);
         } else {
            var222 = 0.0;
         }

         double var143 = var141 + var222;
         var1.d(var143);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var1, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var33, 0.0), var35, 4, var45
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var1, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -var33 * 0.75, 0.0), var35, 4, var45
         );
         var1.c();
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6) {
      double var29 = var2 * 0.92;
      var1.b();
      var1.a(0.0, var4 * 0.5, 0.0);
      double var71;
      if (var1.d) {
         var71 = var6 * 0.35;
      } else {
         var71 = 0.6;
      }

      var1.b(var71);
      double var63 = 1.05;
      double var83;
      if (var1.d) {
         var83 = 0.08 * Math.sin(var6 * 0.6);
      } else {
         var83 = 0.0;
      }

      double var65 = var63 + var83;
      var1.d(var65);
      double[] var31 = var1.d();
      double var32 = var1.a();
      int var34 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.35);
      int var35 = var1.a;
      double var10003 = var29 + 0.1;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var100 = (var9, var11) -> {
         double var34x = (Math.PI * 2) * var9;
         double var36 = Math.pow(0.5 + 0.5 * Math.cos((Math.PI * 2) * (var9 - var6 * 0.22)), 3.0);
         double var10000 = (0.3 + 0.62 * var36)
            * need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var31, var29 * Math.cos(var34x), 0.0, var29 * Math.sin(var34x), var32);
         int var55 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var35, var34, var36);
         double var57 = var10000;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var55, var57);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, var29, var10003, 28, var100);
      var1.c();
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, double var7) {
      for (int var25 = 0; var25 < 22; var25++) {
         double var26 = 2.5 + 2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var25 * 41 + 1);
         double var107;
         if (var1.d) {
            var107 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var7 / var26 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var25 * 41 + 2));
         } else {
            var107 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var25 * 41 + 2);
         }

         double var30 = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var25 * 41 + 3) + var107 * 3.4;
         double var32 = var3 * 1.5 * Math.pow(1.0 - var107, 1.3) + 0.05;
         double var34 = var32 * Math.cos(var30);
         double var36 = var32 * Math.sin(var30);
         double var38 = 0.03 + var107 * var107 * var5 * 0.6;
         double var40 = 0.9 * Math.sin(Math.PI * Math.pow(var107, 0.6)) * need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var34, var38, var36, var1.a());
         if (!(var40 < 0.04)) {
            double var42 = 0.026 * (0.8 + 0.5 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var25 * 41 + 4));
            int var10000 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.2);
            double var178 = var107 * var107;
            int var44 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var10000, -1, var178), var40);
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var34 - var42, var38, var36),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var34, var38 - var42 * 1.6, var36),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var34 + var42, var38, var36),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var34, var38 + var42 * 1.6, var36),
               var44
            );
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var34, var38, var36 - var42),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var34, var38 - var42 * 1.6, var36),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var34, var38, var36 + var42),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var34, var38 + var42 * 1.6, var36),
               var44
            );
         }
      }
   }
}
