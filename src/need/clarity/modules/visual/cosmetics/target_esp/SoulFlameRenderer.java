package need.clarity.modules.visual.cosmetics.target_esp;

import java.util.function.DoubleUnaryOperator;

public final class SoulFlameRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int a = 11860223;
   public static final int b = 2788607;
   public static final int c = 420;
   private static final int d = 8;
   private static final int e = 8;
   private static final int f = 4;
   private static final int g = 8;
   private static final int h = 18;
   private static final int i = 20;
   private static final int j = 24;
   private static final double k = 0.02;
   private final TargetEffectSettings l;

   public SoulFlameRenderer() {
      this(TargetEffectSettings.a());
   }

   public SoulFlameRenderer(TargetEffectSettings var1) {
      this.l = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var198;
      if (var1.d) {
         var198 = var1.c;
      } else {
         var198 = 0.0;
      }

      double var41 = var198;
      double var43 = this.l.e();
      double var45 = this.l.f();
      double var196;
      if (var1.a() > 1.0E-6) {
         var196 = var1.a();
      } else {
         var196 = 1.0;
      }

      double var47 = var196;
      double var49 = (Math.PI * 2) * this.l.k();
      double var51 = this.l.d();
      double var53 = this.l.j();
      double var55 = -0.5 * var53 / var196;
      double var57 = Math.max(var53, 0.9);
      double var59 = this.l.b() + 0.08 * var45;
      double var10000 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43);
      double var126 = 0.15;
      double var222 = 0.85;
      double var296 = var10000;
      double var224 = var222 * var296;
      double var63 = var126 + var224;
      double var132 = 0.4 + 0.6 * var43;
      double var288;
      if (var1.d) {
         var288 = 0.92 + 0.08 * Math.sin(var198 * 2.2);
      } else {
         var288 = 1.0;
      }

      double var65 = var132 * var288;
      double[] var67 = var1.d();
      int var68 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.35);
      int var69 = var1.b;
      this.a(var1, var55, var59, var45, var65, var43, var68, var69, var198);

      for (int var70 = 0; var70 < 8; var70++) {
         double var71 = (Math.PI * 2) * (var70 + 0.3 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var70 * 13 + 1) - 0.5)) / 8.0 + var49 * 0.1;
         double var73 = var59 * (0.94 + 0.12 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var70 * 13 + 2));
         double var75 = var57 * (0.74 + 0.34 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var70 * 13 + 3)) * var63;
         var10000 = 0.26 * (0.85 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var70 * 13 + 4)) * Math.sqrt(var45);
         double var380 = var73 * Math.cos(var71);
         double var400 = var73 * Math.sin(var71);
         double var428 = var10000;
         this.a(var1, var67, var47, var55, var380, var400, var75, var428, var70, var41, var51, var65, var68, var69, true);
      }

      for (byte var466 = 0; var466 < 8; var466 += 1) {
         double var468 = (Math.PI * 2) * (var466 + 0.5) / 8.0 + var49 * 0.1;
         double var470 = var59 * 1.08;
         double var472 = var57 * (0.18 + 0.18 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var466 * 17 + 5)) * var63;
         this.a(
            var1,
            var67,
            var47,
            var55,
            var470 * Math.cos(var468),
            var470 * Math.sin(var468),
            var472,
            0.16 * Math.sqrt(var45),
            var466 + 40,
            var41,
            var51,
            var65,
            var68,
            var69,
            false
         );
      }

      for (byte var467 = 0; var467 < 4; var467 += 1) {
         this.a(var1, var67, var47, var55, var59, var57, var45, var467, var41, var49, var51, var65, var68, var69);
      }

      this.a(var1, var67, var47, var55, var59, var57, var45, var41, var49, var65, var68, var69);
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6, double var8, double var10, int var12, int var13, double var14
   ) {
      double var37 = var2 + 0.02;
      double var105;
      if (var1.d) {
         var105 = 0.85 + 0.15 * Math.sin(var14 * 2.6);
      } else {
         var105 = 1.0;
      }

      double var39 = var105;
      double var10002 = var4 * 1.1;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var205 = (var6x, var8x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var12, var13, var8x), 0.5 * Math.pow(1.0 - var8x, 1.2) * var39 * var8
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var37, var10002, 20, var205);
      double var103;
      if (var1.d) {
         var103 = TargetEffectMath.a(var14 / 1.9);
      } else {
         var103 = 0.35;
      }

      double var43 = var4 * (0.95 + 0.55 * var103);
      double var45 = 0.05 * var6 * (1.0 - 0.5 * var103);
      double var10000 = 0.55 * Math.pow(1.0 - var103, 1.5) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var103 * 8.0) * var8;
      double var109 = var37 + 0.01;
      double var161 = var43 - var45;
      double var196 = var43 + var45;
      double var33 = var10000;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var219 = (var3, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var12, 0.2), var33 * (1.0 - Math.abs(2.0 * var5 - 1.0) * 0.7)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var109, var161, var196, 24, var219);
      double var49 = 1.0 - var10;
      if (var49 > 0.01) {
         double var51 = var4 * (1.0 + 1.6 * var10);
         double var53 = 0.09 * var6;
         double var10001 = var37 + 0.02;
         var10002 = var51 - var53;
         double var10003 = var51 + var53;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var221 = (var3, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var12, 0.4), 0.7 * var49 * (1.0 - Math.abs(2.0 * var5 - 1.0) * 0.6)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var10001, var10002, var10003, 24, var221);
      }
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1,
      double[] var2,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      int var15,
      double var16,
      double var18,
      double var20,
      int var22,
      int var23,
      boolean var24
   ) {
      byte var77;
      if (var24) {
         var77 = 4;
      } else {
         var77 = 3;
      }

      byte var46 = var77;
      double var47 = Math.sqrt(var7 * var7 + var9 * var9);
      double var49 = var7 / var47;
      double var51 = var9 / var47;
      double var53 = -var51;
      double var55 = var49;
      double var193;
      if (var1.d) {
         var193 = 0.84 + 0.1 * Math.sin(var16 * 7.3 + var15 * 2.1) + 0.06 * Math.sin(var16 * 12.1 + var15 * 0.9);
      } else {
         var193 = 0.9;
      }

      double var59 = var11 * var193;
      double var61 = TargetEffectMath.a(var2, var7, var5 + var59 * 0.5, var9, var3);
      if (!(var61 <= 0.03) && !(var59 < 0.001)) {
         double[][] var63 = new double[var77 + 1][];
         double[] var64 = new double[var77 + 1];

         for (int var65 = 0; var65 <= var46; var65++) {
            double var507 = (double)var65 / var46;
            double var509 = var18 * 0.22 * var59 * Math.pow(var507, 1.8);
            double var511 = -0.22 * var59 * Math.pow(var507, 1.4);
            double var73 = 0.0;
            double var75 = 0.0;
            if (var1.d) {
               var73 = 0.06 * var507 * Math.sin(var16 * 3.0 + var15 * 1.7 - var507 * 2.4);
               var75 = 0.05 * var507 * Math.sin(var16 * 2.4 + var15 * 2.3 - var507 * 1.9 + Math.sin(var507 * Math.PI * 1.4));
            }

            var63[var65] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
               var7 + var53 * (var509 + var73) + var49 * (var511 + var75),
               var5 + 0.02 + var59 * var507,
               var9 + var55 * (var509 + var73) + var51 * (var511 + var75)
            );
            var64[var65] = var13 * a(var507);
         }

         double[] var506 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var53, 0.0, var55);
         double[] var66 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var49, 0.0, var51);
         this.a(var1, var63, var64, var506, var61, var20, var22, var23);
         if (var24) {
            this.a(var1, var63, var64, var66, var61, var20, var22, var23);
            double[][] var68 = new double[4][];
            double[] var69 = new double[4];

            for (int var70 = 0; var70 <= 3; var70++) {
               double var71 = (double)var70 / 3;
               var68[var70] = var63[(int)Math.round(var71 * 0.7 * var46)];
               var69[var70] = var13 * 0.4 * a(var71 * 0.75);
            }

            this.a(var1, var68, var69, var506, var61, var20, var22);
            this.a(var1, var68, var69, var66, var61, var20, var22);
         }
      }
   }

   private static double a(double var0) {
      return var0 < 0.22 ? 0.55 + 0.45 * Math.sin(var0 / 0.22 * Math.PI / 2.0) : Math.pow(Math.max(0.0, (1.0 - var0) / 0.78), 1.3);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[][] var2, double[] var3, double[] var4, double var5, double var7, int var9, int var10) {
      int var21 = var2.length;
      double[][] var22 = new double[var21][];
      double[][] var23 = new double[var21][];
      a(var2, var3, var4, var22, var23);

      for (int var24 = 0; var24 < var21 - 1; var24++) {
         double var10000 = var24 / (var21 - 1.0);
         double var27 = (var24 + 1) / (var21 - 1.0);
         double var86 = var10000;
         int var29 = a(var9, var10, var86, var5, var7);
         int var30 = a(var9, var10, var27, var5, var7);
         int var31 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var29, 0.22);
         int var32 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var30, 0.22);
         var1.a(var22[var24], var2[var24], var2[var24 + 1], var22[var24 + 1], var31, var29, var30, var32);
         var1.a(var2[var24], var23[var24], var23[var24 + 1], var2[var24 + 1], var29, var31, var32, var30);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[][] var2, double[] var3, double[] var4, double var5, double var7, int var9) {
      int var21 = var2.length;
      double[][] var22 = new double[var21][];
      double[][] var23 = new double[var21][];
      a(var2, var3, var4, var22, var23);
      int var24 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var9, 0.65);
      int var25 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var9, 0.15);

      for (int var26 = 0; var26 < var21 - 1; var26++) {
         double var27 = var26 / (var21 - 1.0);
         double var29 = (var26 + 1) / (var21 - 1.0);
         int var31 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var24, var25, var27), 0.92 * (1.0 - Math.pow(var27, 1.4)) * var5 * var7
         );
         int var32 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var24, var25, var29), 0.92 * (1.0 - Math.pow(var29, 1.4)) * var5 * var7
         );
         var1.a(var22[var26], var23[var26], var23[var26 + 1], var22[var26 + 1], var31, var31, var32, var32);
      }
   }

   private static int a(int var0, int var1, double var2, double var4, double var6) {
      double var40 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var2 - 0.06) / 0.62);
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var0, var1, var40), 0.8 * (1.0 - Math.pow(var2, 2.6)) * var4 * var6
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

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1,
      double[] var2,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      int var13,
      double var14,
      double var16,
      double var18,
      double var20,
      int var22,
      int var23
   ) {
      double var10000 = 0.34;
      double var43 = 0.17 + 0.07 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var13 * 19 + 2);
      double var79;
      if (var1.d) {
         var79 = TargetEffectMath.a(var14 * var43 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var13 * 19 + 1));
      } else {
         var79 = 0.35 + 0.5 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var13 * 19 + 1);
      }

      double var45 = var79;
      if (!(var79 < 0.07)) {
         double var47 = 1.12 * var9;
         double var49 = (Math.PI * 2) * (var13 / 4.0) + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var13 * 19 + 3);
         double var51 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((1.0 - var79) / 0.3) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var79 / 0.1);
         if (!(var51 < 0.03)) {
            double var53 = Math.min(0.34, var79);
            double[][] var55 = new double[8][];

            for (int var56 = 0; var56 < 8; var56++) {
               double var501 = var45 - var53 * (1.0 - var56 / 7.0);
               double var503 = var49 + var18 * var501 * 1.25 * (Math.PI * 2) + var16 * 0.55;
               double var267 = 1.16;
               double var356 = 0.1;
               double var429 = var501 * 5.0 + var13 * 1.7;
               double var484;
               if (var1.d) {
                  var484 = var14 * 0.9;
               } else {
                  var484 = 0.0;
               }

               double var433 = Math.sin(var429 + var484);
               double var358 = var356 * var433;
               double var269 = var267 + var358;
               double var505 = var7 * var269;
               var55[var56] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var505 * Math.cos(var503), var5 + 0.02 + var501 * var47, var505 * Math.sin(var503));
            }

            double[] var500 = var55[7];
            double var57 = TargetEffectMath.a(var2, var500[0], var500[1], var500[2], var3);
            if (!(var57 <= 0.03)) {
               double var59 = 0.03 * var11 * (0.85 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var13 * 19 + 4));
               int var507 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var22, 0.6);
               DoubleUnaryOperator var10003 = var2x -> var59 * (0.1 + 0.9 * Math.pow(var2x, 0.8));
               need.clarity.modules.visual.cosmetics.CosmeticColorSampler var329 = (var8, var10) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var23, var22, Math.pow(var10, 0.7)), 0.85 * Math.pow(var10, 1.3) * var51 * var57 * var20
               );
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var55, var10003, 3, var329, false, false);
               double var62 = var59 * 2.0;
               double var64 = var500[0];
               double var66 = var500[1];
               double var68 = var500[2];
               int var70 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var507, 0.95 * var51 * var57 * var20);
               var1.a(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64 - var62, var66, var68),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64, var66 - var62 * 1.5, var68),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64 + var62, var66, var68),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64, var66 + var62 * 1.5, var68),
                  var70
               );
               var1.a(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64, var66, var68 - var62),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64, var66 - var62 * 1.5, var68),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64, var66, var68 + var62),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var64, var66 + var62 * 1.5, var68),
                  var70
               );
            }
         }
      }
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1,
      double[] var2,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      int var19,
      int var20
   ) {
      for (int var36 = 0; var36 < 18; var36++) {
         double var37 = 2.2 + 2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 * 11 + 1);
         double var66;
         if (var1.d) {
            var66 = TargetEffectMath.a(var13 / var37 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 * 11 + 2));
         } else {
            var66 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 * 11 + 2);
         }

         double var41 = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 * 11 + 3) + var66 * 1.4 + var15 * 0.2;
         double var43 = var7 * (0.5 + 0.65 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 * 11 + 4)) * (1.0 - 0.3 * var66);
         double var45 = var43 * Math.cos(var41);
         double var47 = var43 * Math.sin(var41);
         double var49 = var5 + 0.02 + var66 * (var9 + 0.3);
         double var51 = 0.95 * Math.sin(Math.PI * Math.pow(var66, 0.7)) * TargetEffectMath.a(var2, var45, var49, var47, var3) * var17;
         if (!(var51 < 0.04)) {
            double var53 = 0.026 * var11 * (1.0 - 0.6 * var66) * (0.8 + 0.5 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 * 11 + 6));
            int var55 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var19, 0.5), var20, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var66 * 1.2)
               ),
               var51
            );
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var45 - var53, var49, var47),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var45, var49 - var53 * 1.6, var47),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var45 + var53, var49, var47),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var45, var49 + var53 * 1.6, var47),
               var55
            );
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var45, var49, var47 - var53),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var45, var49 - var53 * 1.6, var47),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var45, var49, var47 + var53),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var45, var49 + var53 * 1.6, var47),
               var55
            );
         }
      }
   }
}
