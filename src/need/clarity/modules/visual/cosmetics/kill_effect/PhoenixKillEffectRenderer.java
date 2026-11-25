package need.clarity.modules.visual.cosmetics.kill_effect;

import java.util.function.DoubleUnaryOperator;

public final class PhoenixKillEffectRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int a = 16738842;
   public static final int b = 16773280;
   public static final int c = 7;
   static final int d = 6;
   static final int e = 5;
   static final int f = 5;
   static final int g = 4;
   static final int h = 6;
   static final int i = 3;
   static final int j = 4;
   static final int k = 3;
   static final int l = 2;
   static final int m = 7;
   static final int n = 8;
   static final int o = 7;
   static final int p = 6;
   static final int q = 3;
   static final int r = 4;
   static final int s = 16;
   static final int t = 28;
   static final int u = 16;
   static final int v = 14;
   static final int w = 14;
   static final int x = 22;
   static final int y = 8;
   private static final int A = 59;
   public static final int z = 386;
   private final KillEffectSettings B;

   public static int a(int var0) {
      byte var12;
      if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var0 * 67 + 4) < 0.5) {
         var12 = 0;
      } else {
         var12 = 1;
      }

      return 2 + var12;
   }

   public static double a(double var0, int var2) {
      double var10 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a((var0 - 0.12) / 0.78, 0.0, 1.0);
      double var12 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var0 - 0.8) / 0.15);
      return (0.12 + 0.62 * Math.cos((Math.PI * 2) * a(var2) * var10)) * (1.0 - var12) + 0.15 * var12;
   }

   public PhoenixKillEffectRenderer() {
      this(need.clarity.modules.visual.cosmetics.kill_effect.KillEffectSettings.a());
   }

   public PhoenixKillEffectRenderer(KillEffectSettings var1) {
      this.B = var1;
   }

   private static double[] a(double[] var0, double[] var1, double var2) {
      double[] var12 = new double[3];
      double var17 = var0[0] + var1[0] * var2;
      var12[0] = var17;
      double var22 = var0[1] + var1[1] * var2;
      var12[1] = var22;
      double var27 = var0[2] + var1[2] * var2;
      var12[2] = var27;
      return var12;
   }

   private static double[] a(double[] var0, double var1, double[] var3, double var4) {
      double[] var15 = new double[3];
      double var22 = var0[0] * var1 + var3[0] * var4;
      var15[0] = var22;
      double var29 = var0[1] * var1 + var3[1] * var4;
      var15[1] = var29;
      double var36 = var0[2] * var1 + var3[2] * var4;
      var15[2] = var36;
      return var15;
   }

   private static double[] b(double[] var0, double[] var1) {
      double var10 = Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var0, var0));
      double[] var20;
      if (var10 < 1.0E-9) {
         var20 = var1;
      } else {
         var20 = new double[3];
         double var26 = var0[0] / var10;
         var20[0] = var26;
         double var31 = var0[1] / var10;
         var20[1] = var31;
         double var36 = var0[2] / var10;
         var20[2] = var36;
      }

      return var20;
   }

   static double[] a(double[] var0, double[] var1) {
      double var9 = Math.atan2(var1[0], var1[2]);
      double var11 = Math.asin(need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(-var1[1], -1.0, 1.0));
      double var13 = Math.cos(var9);
      double var15 = Math.sin(var9);
      double var10000 = Math.cos(var11);
      double var19 = Math.sin(var11);
      double var10001 = var13 * var0[0] - var15 * var0[2];
      double var23 = var0[1];
      double var25 = var15 * var0[0] + var13 * var0[2];
      double var27 = var10001;
      var10000 = var10000 * var23 + var19 * var25;
      double[] var84 = new double[]{var9, var11, 0.0};
      double var122 = Math.atan2(var10000, var27);
      var84[2] = var122;
      return var84;
   }

   private double a() {
      return Math.max(0.1, 0.95 * this.B.g() + 0.25 * this.B.f());
   }

   private double[] a(double var1, double var3, double var5) {
      double var16 = this.B.g();
      double var18 = var1 * var1 * (1.7 - 0.7 * var1);
      double var20 = 1.15 * var3 * Math.pow(var1, 1.4);
      double var46 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(this.B.l() * 67 + 1) * (Math.PI * 2);
      double var92;
      if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(this.B.l() * 67 + 2) < 0.5) {
         var92 = -1.0;
      } else {
         var92 = 1.0;
      }

      double var101 = 0.9;
      double var80 = var92 * var101 * Math.PI * var1;
      double var22 = var46 + var80;
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var20 * Math.cos(var22), var5 + 0.5 * var16 + (2.6 * var16 + var3) * var18, var20 * Math.sin(var22));
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var34 = this.B.b();
      double var36 = this.B.h();
      if (!(var34 >= 1.0)) {
         double var38 = this.a();
         KillEffectGroundFunction var40 = this.B.m();
         double var41 = var40.at(0.0, 0.0);
         double var414;
         if (var1.a() > 1.0E-6) {
            var414 = var1.a();
         } else {
            var414 = 1.0;
         }

         double[] var45 = var1.d();
         int var46 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.8);
         int var47 = var1.b;
         int var48 = var1.a;
         double var49 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var34 / 0.04);
         this.a(var1, var40, var38, var34, var46, var47, var48);
         if (!(var49 < 0.01)) {
            double var51 = var38 * (0.55 + 0.45 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var34 / 0.12));
            double[] var53 = this.a(var34, var38, var41);
            double var54 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a((var53[1] - var41 - 0.3 * var51) / (1.6 * var51), 0.15, 1.0);
            double var56 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(this.B.l() * 67 + 3) * (Math.PI * 2);
            double[] var58 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(Math.cos(var56), 0.0, Math.sin(var56));
            double[] var59 = var58;
            double var60 = 0.0;
            double[] var62 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-Math.cos(var56), 0.25, -Math.sin(var56));
            if (var45 != null) {
               double var63 = var45[0] - var53[0];
               double var66 = var45[1] - var53[1];
               double var69 = var45[2] - var53[2];
               double var71 = Math.hypot(var63, var69);
               var60 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var71 / 1.5, 0.0, 1.0);
               if (var71 > 1.0E-6) {
                  var59 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var63 / var71, 0.0, -var69 / var71);
               }

               var62 = b(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var63, var66, var69), var62);
            }

            double[] var1033 = this.a(Math.min(1.0, var34 + 0.01), var38, var41);
            double[] var65 = this.a(Math.max(0.0, var34 - 0.01), var38, var41);
            double[] var10000 = b(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1033[0] - var65[0], 0.0, var1033[2] - var65[2]), var58);
            double[] var246 = a(var59, var60, var58, 1.0 - var60);
            double var440 = 0.62;
            double[] var723 = var10000;
            double var782 = 0.38;
            double[] var68 = b(a(var246, var440, var723, var782), var58);
            double var1035 = 1.15 - 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var34);
            double[] var1037 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var68[0] * Math.cos(var1035), Math.sin(var1035), var68[2] * Math.cos(var1035));
            double[] var448 = b(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 1.0, 0.0), var1037),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0)
            );
            double[] var75 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var1037, var448);
            double[] var76 = b(a(var62, 0.8, var75, 0.2), var75);
            double[] var77 = b(
               a(var1037, var76, -need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1037, var76)),
               b(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var76, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0)),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 1.0)
               )
            );
            double[] var78 = b(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var76, var77), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0));
            double[] var79 = a(var78, var77);
            double var1038 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var34 - 0.02) / 0.16);
            double var82 = 1.3 * var51 * var54 * (Math.max(0.0, var77[1]) + 0.25);
            double var580 = 0.35;
            double var806 = 0.8;
            double var931 = var1038;
            double var808 = var806 * var931;
            double var582 = var580 + var808;
            double var1039 = var51 * var582 * Math.abs(var78[1]) + 0.25 * var51 * Math.abs(var76[1]) + 1.3 * var51 * Math.max(0.0, var77[1]);
            double var304 = 0.0;
            double var936 = var1039;
            double var825 = Math.max(var82, var936);
            double var607 = var41 + var825 + 0.03 - var53[1];
            double var86 = Math.max(var304, var607);
            if (var86 > 0.0) {
               var53 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var53[0], var53[1] + var86, var53[2]);
            }

            int var88 = a(this.B.l());
            double var89 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var34 - 0.02) / 0.16);
            double var1040 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a((var34 - 0.12) / 0.78, 0.0, 1.0);
            double var337 = (Math.PI * 2) * var88;
            double var629 = var1040;
            double var93 = var337 * var629;
            double var95 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var34 - 0.8) / 0.15);
            double var97 = 0.95 * (1.0 - var89) + a(var34, this.B.l()) * var89;
            double var412;
            if (var34 > 0.12 && var34 < 0.9) {
               var412 = -0.62 * Math.sin(var93) * (Math.PI * 2) * var88 / 0.78 * var89 * (1.0 - var95);
            } else {
               var412 = 0.0;
            }

            double var1041 = 0.03 * var51 * Math.cos(var93) * var89 * (1.0 - var95);
            double var103 = 1.3 - 1.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var34 - 0.5) / 0.5);
            double var105 = var49 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var34 - 0.8) / 0.2));
            double var107 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var45, var53[0], var53[1], var53[2], var414);
            this.a(var1, var53, var51, var41, var34, var46, var48, var107);
            this.a(var1, var53, var51, var41, var62, var34, var105 * var107, var46, var48);
            var1.b();
            double var468 = var53[0];
            double var740 = var53[1];
            double var907 = var1041;
            double var742 = var740 + var907;
            double var910 = var53[2];
            var1.a(var468, var742, var910).b(var79[0]).c(var79[1]).d(var79[2]);
            double[] var109 = var1.d();
            this.a(var1, var51, var105 * var107, var46, var47, var48, var109, var414);
            this.a(var1, var51, var54, var36, var49 * var107, var103, var46, var47, var48, var109, var414);
            this.a(var1, 1.0, var51, var89, var97, var412, var36, var49 * var107, var103, var46, var47, var48, var109, var414);
            this.a(var1, -1.0, var51, var89, var97, var412, var36, var49 * var107, var103, var46, var47, var48, var109, var414);
            var1.c();
            this.a(var1, var45, var40, var38, var41, var36, var34, var46, var48, var414);
         }
      }
   }

   private static double a(double var0) {
      double var15;
      if (var0 < 0.3) {
         var15 = 0.35 + 0.65 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0 / 0.3);
      } else {
         var15 = 1.0 - 0.97 * Math.pow((var0 - 0.3) / 0.7, 1.4);
      }

      return var15;
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1,
      double[] var2,
      double[] var3,
      double var4,
      double var6,
      double[] var8,
      double[] var9,
      double var10,
      int var12,
      double var13,
      double var15,
      int var17,
      int var18,
      int var19,
      double[] var20,
      double var21
   ) {
      if (!(var13 < 0.01) && !(var4 < 1.0E-4)) {
         double[][] var38 = new double[var12 + 1][];

         for (int var39 = 0; var39 <= var12; var39++) {
            double var40 = (double)var39 / var12;
            var38[var39] = a(a(var2, var3, var4 * var40), var9, var10 * var4 * var40 * var40);
         }

         double var309 = var13 * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var20, var38[var12 / 2][0], var38[var12 / 2][1], var38[var12 / 2][2], var21);
         if (!(var309 < 0.01)) {
            double[][] var311 = new double[var12 + 1][];
            double[][] var312 = new double[var12 + 1][];
            int[] var42 = new int[var12 + 1];

            for (int var43 = 0; var43 <= var12; var43++) {
               double var44 = (double)var43 / var12;
               double[] var46 = b(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var38[Math.min(var43 + 1, var12)], var38[Math.max(var43 - 1, 0)]), var3);
               double[] var47 = b(
                  a(var8, var46, -need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var8, var46)),
                  b(
                     need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var46, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 1.0, 0.0)),
                     need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0)
                  )
               );
               double var48 = 0.5 * var6 * a(var44);
               var311[var43] = a(var38[var43], var47, var48);
               var312[var43] = a(var38[var43], var47, -var48);
               int var108;
               if (var44 < 0.25) {
                  var108 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var17, var18, var44 / 0.25);
               } else {
                  var108 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var18, var19, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var44 - 0.25) / 0.6));
               }

               int var193 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var108, var309 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var15 - var44) / 0.3));
               var42[var43] = var193;
            }

            for (byte var313 = 0; var313 < var12; var313 += 1) {
               var1.a(
                  var311[var313], var312[var313], var312[var313 + 1], var311[var313 + 1], var42[var313], var42[var313], var42[var313 + 1], var42[var313 + 1]
               );
            }
         }
      }
   }

   private double a(int var1, double var2) {
      return 0.5
         + 0.5
            * Math.sin(
               var2 * (7.0 + 7.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1)) + (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1 + 1)
            );
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, int var6, int var7, int var8, double[] var9, double var10) {
      if (!(var4 < 0.01)) {
         double[][] var47 = new double[5][];

         for (int var48 = 0; var48 < 5; var48++) {
            double var49 = var48 / 4.0;
            var47[var48] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var2 * (0.02 + 0.03 * Math.sin(Math.PI * var49)), var2 * (-0.32 + 0.62 * var49));
         }

         DoubleUnaryOperator var10002 = var2x -> var2 * 0.145 * Math.pow(Math.sin(Math.PI * (0.1 + 0.82 * var2x)), 0.7);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var183 = (var5, var7x) -> {
            double var10000x = 0.5 + 0.5 * Math.cos(var5 * (Math.PI * 2));
            int var28 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var8, var7, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var7x * 1.6));
            double var45 = 0.25;
            double var55 = 0.75;
            double var61 = var10000x;
            double var59 = var55 * var61 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var7x * 1.3);
            double var47x = var45 + var59;
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var28, var6, var47x), var4 * 0.92);
         };
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var47, var10002, 6, var183, true, true);
         double[][] var69 = new double[4][];
         double[] var152 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var2 * 0.03, var2 * 0.27);
         var69[0] = var152;
         double[] var155 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var2 * 0.11, var2 * 0.36);
         var69[1] = var155;
         double[] var158 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var2 * 0.2, var2 * 0.41);
         var69[2] = var158;
         double[] var161 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var2 * 0.25, var2 * 0.47);
         var69[3] = var161;
         var10002 = var2x -> var2 * (0.09 - 0.036 * var2x);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var185 = (var4x, var6x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var7, var6, 0.35 + 0.4 * var6x), var4 * 0.92
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var69, var10002, 5, var185, false, false);
         double var387 = var2 * 0.26;
         double var10003 = var2 * 0.52;
         double var10004 = var2 * 0.058;
         double var10005 = var2 * 0.058;
         double var10006 = var2 * 0.072;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var380 = (var4x, var6x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var7, var6, 0.4 + 0.5 * var6x), var4
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, var387, var10003, var10004, var10005, var10006, 6, 3, var380);
         double[] var10001 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var2 * 0.255, var2 * 0.565);
         double[] var388 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var2 * 0.232, var2 * 0.675);
         var10003 = var2 * 0.028;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var260 = (var4x, var6x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var7, var8, 0.25 + 0.5 * var6x), var4
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var10001, var388, var10003, 4, var260);

         for (byte var385 = 0; var385 < 3; var385 += 1) {
            double[] var53 = b(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(Math.sin((var385 - 1) * 0.3) * 0.5, 0.55, -0.8),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, -1.0)
            );
            double var148;
            if (var385 == 1) {
               var148 = 0.3;
            } else {
               var148 = 0.23;
            }

            double var10000 = var2 * var148 * (0.9 + 0.1 * this.a(this.B.l() * 71 + var385 * 5, this.B.h()));
            double[] var147 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var385 - 1) * 0.012 * var2, var2 * 0.305, var2 * 0.5);
            double var204 = var10000;
            double var272 = var2 * 0.035;
            double[] var335 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0);
            double[] var351 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 1.0, 0.0);
            double var362 = 0.1;
            double var381 = 1.5;
            this.a(var1, var147, var53, var204, var272, var335, var351, var362, 2, var4, var381, var6, var7, var8, var9, var10);
         }
      }
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1,
      double var2,
      double var4,
      double var6,
      double var8,
      double var10,
      int var12,
      int var13,
      int var14,
      double[] var15,
      double var16
   ) {
      double[] var41 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var2 * 0.01, var2 * -0.3);

      for (int var42 = 0; var42 < 7; var42++) {
         int var43 = this.B.l() * 73 + var42 * 11;
         double var44 = var42 - 3.0;
         double var46 = var44 * 0.13;
         double var48 = this.a(var43, var6);
         double var50 = this.a(var43 + 5, var6);
         double var52 = var2 * var4 * (1.3 - 0.22 * Math.abs(var44)) * (0.88 + 0.12 * var48);
         double[][] var54 = new double[8][];

         for (int var55 = 0; var55 <= 7; var55++) {
            double var56 = var55 / 7.0;
            double var10000 = 0.1 * var52 * var56 * Math.sin(8.168140899333462 * var56 - var6 * 5.0 + var42 * 0.9);
            double var60 = 0.08 * var52 * var56 * Math.sin((Math.PI * 11.0 / 5.0) * var56 - var6 * 4.0 + var42 * 0.7) - 0.15 * var52 * var56 * var56;
            double var194 = var41[0] + Math.sin(var46) * var52 * var56;
            double var252 = var10000;
            double[] var198 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var194 + var252, var41[1] + var60, var41[2] - Math.cos(var46) * var52 * var56);
            var54[var55] = var198;
         }

         this.a(var1, var54, var2 * (0.075 - 0.01 * Math.abs(var44)), var8 * (0.78 + 0.22 * var50), var10, var12, var13, var14, var15, var16);
      }
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1,
      double[][] var2,
      double var3,
      double var5,
      double var7,
      int var9,
      int var10,
      int var11,
      double[] var12,
      double var13
   ) {
      int var27 = var2.length;
      if (!(var5 < 0.01)) {
         double var259 = var5 * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var12, var2[var27 / 2][0], var2[var27 / 2][1], var2[var27 / 2][2], var13);
         if (!(var259 < 0.01)) {
            double[][] var28 = new double[var27][];
            double[][] var29 = new double[var27][];
            int[] var30 = new int[var27];

            for (int var31 = 0; var31 < var27; var31++) {
               double var32 = var31 / (var27 - 1.0);
               double[] var34 = b(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var2[Math.min(var31 + 1, var27 - 1)], var2[Math.max(var31 - 1, 0)]),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, -1.0)
               );
               double[] var35 = b(
                  a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0), var34, -var34[0]), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0)
               );
               double var36 = 0.5 * var3 * a(var32);
               var28[var31] = a(var2[var31], var35, var36);
               var29[var31] = a(var2[var31], var35, -var36);
               int var89;
               if (var32 < 0.2) {
                  var89 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var9, var10, var32 / 0.2);
               } else {
                  var89 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var10, var11, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var32 - 0.2) / 0.65));
               }

               int var153 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var89, var259 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var7 - var32) / 0.3));
               var30[var31] = var153;
            }

            for (byte var261 = 0; var261 < var27 - 1; var261 += 1) {
               var1.a(var28[var261], var29[var261], var29[var261 + 1], var28[var261 + 1], var30[var261], var30[var261], var30[var261 + 1], var30[var261 + 1]);
            }
         }
      }
   }

   private static double[] a(double var0, double[] var2, double[] var3) {
      double[] var14 = b(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var2, var3), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, -1.0));
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var0 * var14[0], -var0 * var14[1], -var0 * var14[2]);
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1,
      double var2,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      double var16,
      int var18,
      int var19,
      int var20,
      double[] var21,
      double var22
   ) {
      if (!(var14 < 0.01)) {
         double var55 = 1.25 * (1.0 - var6) + 0.3 * var6;
         double var57 = Math.cos(var8);
         double var59 = Math.sin(var8);
         double var61 = Math.cos(var55);
         double var10000 = Math.sin(var55);
         double var123 = var2 * var61 * var57;
         double var308 = var61 * var59;
         double var428 = -var10000;
         double[] var65 = b(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var123, var308, var428), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var2, 0.0, 0.0));
         double[] var66 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var2 * var59, var57, 0.0);
         double[] var67 = a(var2, var65, var66);
         double var68 = 0.3 * var6;
         double[] var70 = b(a(var65, Math.cos(var68), var67, Math.sin(var68)), var65);
         double[] var71 = a(var2, var70, var66);
         double var72 = 0.3 * var4;
         double var74 = 0.27 * var4;
         double[] var76 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var2 * 0.09 * var4, 0.03 * var4, 0.1 * var4);
         double[] var77 = a(var76, var65, var72);
         double[] var78 = a(var77, var70, var74);
         double var79 = (-0.08 + need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(-0.03 * var10, -0.3, 0.3)) * (0.3 + 0.7 * var6);
         int var175 = this.B.l() * 79;
         short var293;
         if (var2 > 0.0) {
            var293 = 0;
         } else {
            var293 = 500;
         }

         int var81 = var175 + var293;
         int var82 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var18, var19, 0.45);
         double[][] var263 = new double[][]{var76, var77, var78};
         DoubleUnaryOperator var348 = var2x -> var4 * (0.034 - 0.02 * var2x);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var454 = (var6x, var8x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var18, var19, 0.5 * var8x), var14 * 0.9 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var16 / 0.6)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var263, var348, 4, var454, false, false);
         double var83 = 0.12 + 0.88 * var6;

         for (int var85 = 0; var85 < 7; var85++) {
            double var86 = var85 / 6.0;
            var10000 = this.a(var81 + var85 * 7 + 100, var12);
            double var90 = (1.32 - 0.22 * var86) * var83;
            double[] var93 = a(var65, Math.cos(var90), var67, Math.sin(var90));
            double[] var10001 = a(var76, var65, var72 * (0.12 + 0.84 * var86));
            double[] var95 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var93, var66);
            double[] var370 = var10001;
            double var469 = var4 * (0.27 + 0.1 * var86);
            double var522 = 0.9;
            double var562 = 0.1;
            double var591 = var10000;
            double var564 = var562 * var591;
            double var524 = var522 + var564;
            double var471 = var469 * var524;
            double var528 = var4 * 0.105;
            double var609 = var14 * (0.8 + 0.2 * this.a(var81 + var85 * 7 + 101, var12));
            this.a(var1, var370, var93, var471, var528, var95, var66, var79, 3, var609, var16, var82, var19, var20, var21, var22);
         }

         for (byte var676 = 0; var676 < 8; var676 += 1) {
            double var678 = var676 / 7.0;
            double var682 = this.a(var81 + var676 * 7, var12);
            double var686 = (0.06 + 0.78 * var678) * var83;
            double[] var689 = a(var70, Math.cos(var686), var71, Math.sin(var686));
            double[] var690 = a(var77, var70, var74 * (1.0 - 0.85 * var678));
            double[] var691 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var689, var66);
            double var10004 = var4 * (0.44 - 0.12 * var678) * (0.88 + 0.12 * var682);
            double var10005 = var4 * 0.088;
            double var10008 = var79 * 1.3;
            double var613 = var14 * (0.78 + 0.22 * this.a(var81 + var676 * 7 + 1, var12));
            this.a(var1, var690, var689, var10004, var10005, var691, var66, var10008, 3, var613, var16, var18, var19, var20, var21, var22);
         }

         for (byte var677 = 0; var677 < 6; var677 += 1) {
            double var680 = var677 / 5.0;
            double var684 = (1.32 - 0.22 * var680) * var83;
            double[] var688 = a(var65, Math.cos(var684), var67, Math.sin(var684));
            double[] var404 = a(a(var76, var65, var72 * (0.1 + 0.8 * var680)), var66, 0.012 * var4);
            double var503 = var4 * 0.17;
            double var554 = var4 * 0.09;
            double[] var587 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var688, var66);
            double var617 = var14 * 0.95;
            this.a(var1, var404, var688, var503, var554, var587, var66, var79, 1, var617, var16, var18, var18, var19, var21, var22);
         }
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, KillEffectGroundFunction var2, double var3, double var5, int var7, int var8, int var9) {
      double var29 = 0.36 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.05) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var5 - 0.35) / 0.5));
      if (var29 > 0.01) {
         int var10000 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var9, 0.9);
         double var102 = 0.03;
         double var162 = 0.85 * var3;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var222 = (var3x, var5x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            var10000, var29 * Math.pow(1.0 - var5x, 0.8)
         );
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var1, var2, var102, var162, 16, var222);
      }

      if (var5 < 0.1) {
         double var254 = var5 / 0.1;
         double var32 = 0.9 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var254)) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.008);
         if (var32 > 0.01) {
            double var10003 = var3 * (0.5 + 0.9 * var254);
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var224 = (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var7, var9, var6), var32 * Math.pow(1.0 - var6, 1.1)
            );
            need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var1, var2, 0.06, var10003, 16, var224);
         }
      }

      double var256 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var5 / 0.34, 0.0, 1.0);
      double var258 = 0.95 * Math.pow(1.0 - var256, 1.2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.01);
      if (var258 > 0.01) {
         double var34 = var3 * (0.25 + 1.45 * (1.0 - Math.pow(1.0 - var256, 2.2)));
         double var36 = var3 * (0.1 * (1.0 - 0.5 * var256) + 0.03);
         double var260 = Math.max(0.0, var34 - var36);
         double var10004 = var34 + var36 * 0.5;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var246 = (var4, var6) -> {
            double var19 = Math.pow(Math.max(0.0, 1.0 - Math.abs(var6 - 0.7) / 0.7), 1.1);
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var9, var8, 0.2 + 0.8 * var6), var258 * var19);
         };
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var1, var2, 0.04, var260, var10004, 28, var246);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, double var7, int var9, int var10, double var11) {
      double var28 = 0.3
         * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var7 / 0.05)
         * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var7 - 0.55) / 0.35))
         * var11;
      if (!(var28 < 0.01)) {
         double var30 = Math.max(var2[1] - 0.3 * var3, var5 + 0.03 + 0.02);
         double var32 = 0.85 * var3;
         var1.b();
         var1.a(var2[0], 0.0, var2[2]);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var114 = (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var9, var10, Math.pow(var6, 0.7)), var28 * Math.pow(1.0 - var6, 1.3)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var30, var32, 14, var114);
         var1.c();
      }
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, double[] var7, double var8, double var10, int var12, int var13
   ) {
      double var195 = var10 * (0.2 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var8 - 0.6) / 0.35)));
      if (!(var195 < 0.01)) {
         double[] var93;
         if (Math.abs(var7[1]) > 0.97) {
            var93 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0);
         } else {
            var93 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 1.0, 0.0);
         }

         double[] var31 = b(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var93, var7), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0));
         double[] var32 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var7, var31);
         double var33 = Math.min(0.95 * var3, var2[1] - var5 - 0.05);
         if (!(var33 < 0.05)) {
            double[] var35 = a(var2, var7, -0.12 * Math.min(var3, var33));
            double[][] var36 = new double[15][];

            for (int var37 = 0; var37 <= 14; var37++) {
               double var38 = var37 % 14 / 14.0 * (Math.PI * 2);
               var36[var37] = a(a(var35, var31, Math.cos(var38) * var33), var32, Math.sin(var38) * var33);
            }

            int var197 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var12, var195);
            int var198 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var13, 0.0);

            for (int var40 = 0; var40 < 14; var40++) {
               var1.a(var35, var36[var40], var36[var40 + 1], var197, var198, var198);
            }
         }
      }
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1,
      double[] var2,
      KillEffectGroundFunction var3,
      double var4,
      double var6,
      double var8,
      double var10,
      int var12,
      int var13,
      double var14
   ) {
      double var33 = var4 * 0.024;

      for (int var35 = 0; var35 < 22; var35++) {
         int var1015 = this.B.l() * 83 + var35 * 13;
         double var1016 = 0.03 + 0.62 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1015 + 1);
         double var1018 = 0.2 + 0.25 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1015 + 2);
         double var1020 = (var10 - var1016) / var1018;
         if (!(var1020 <= 0.0) && !(var1020 >= 1.0)) {
            double var1022;
            double var1024;
            double var1026;
            if (var35 % 3 == 0) {
               double var1032 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1015 + 3) * (Math.PI * 2);
               double var1034 = (0.15 + 0.85 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1015 + 4)) * var4 * (0.9 + 0.4 * var1020);
               var1022 = var1034 * Math.cos(var1032);
               var1026 = var1034 * Math.sin(var1032);
               var1024 = var3.at(var1022, var1026) + 0.15 * var4 + var1020 * (0.9 + 1.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1015 + 5)) * var4;
            } else {
               double[] var52 = this.a(var1016, var4, var6);
               var1022 = var52[0] + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1015 + 3) - 0.5) * 0.9 * var4 + 0.25 * var4 * Math.sin(var1020 * 5.0 + var35);
               var1026 = var52[2]
                  + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1015 + 4) - 0.5) * 0.9 * var4
                  + 0.25 * var4 * Math.cos(var1020 * 5.0 + var35 * 1.3);
               var1024 = Math.max(
                  var52[1]
                     + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1015 + 6) - 0.5) * 0.5 * var4
                     + var1020 * (0.5 + 1.1 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1015 + 5)) * var4,
                  var3.at(var1022, var1026) + 0.03 + 1.7 * var33 * 1.4
               );
            }

            double var1030 = 0.95
               * Math.pow(Math.sin(Math.PI * var1020), 0.8)
               * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var10 - 0.85) / 0.15))
               * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var2, var1022, var1024, var1026, var14);
            if (!(var1030 < 0.04)) {
               double var55 = var33 * (0.6 + 0.8 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1015 + 7)) * (1.0 - 0.5 * var1020);
               double var59 = var55 * 1.7;
               int var63 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var12, var13, var1020), var1030);
               var1.a(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1022 - var55, var1024, var1026),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1022, var1024 - var59, var1026),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1022 + var55, var1024, var1026),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1022, var1024 + var59, var1026),
                  var63
               );
               var1.a(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1022, var1024, var1026 - var55),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1022, var1024 - var59, var1026),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1022, var1024, var1026 + var55),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1022, var1024 + var59, var1026),
                  var63
               );
            }
         }
      }

      for (byte var1014 = 0; var1014 < 8; var1014 += 1) {
         int var36 = this.B.l() * 89 + var1014 * 19;
         double var37 = 0.1 + 0.55 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 + 1);
         double var10000 = 0.25 + 0.2 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 + 2);
         double var93 = var10 - var37;
         double var352 = var10000;
         double var41 = var93 / var352;
         if (!(var41 <= 0.0) && !(var41 >= 1.0)) {
            double[] var43 = this.a(var37, var4, var6);
            double var44 = var43[0] + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 + 3) - 0.5) * 1.0 * var4 + 0.2 * var4 * Math.sin(var41 * 4.0 + var1014);
            double var48 = var43[2] + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 + 4) - 0.5) * 1.0 * var4 + 0.2 * var4 * Math.cos(var41 * 4.0 + var1014);
            double var1028 = Math.max(
               var43[1] - var41 * 0.7 * var4 + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 + 5) - 0.5) * 0.4 * var4,
               var3.at(var44, var48) + 0.03 + 0.075 * var4
            );
            double var53 = 0.85
               * Math.sin(Math.PI * var41)
               * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var10 - 0.85) / 0.15))
               * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var2, var44, var1028, var48, var14);
            if (!(var53 < 0.04)) {
               double var57 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 + 6) * (Math.PI * 2)
                  + (3.0 + 4.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 + 7)) * var41;
               double var61 = (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var36 + 8) - 0.5) * 1.6;
               double[] var64 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(Math.cos(var57) * Math.cos(var61), Math.sin(var61), Math.sin(var57) * Math.cos(var61));
               double[] var65 = b(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var64, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.3, 1.0, 0.2)),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0)
               );
               double var66 = 0.075 * var4;
               double var68 = 0.02 * var4;
               int var70 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var12, var13, 0.3 + 0.6 * var41), var53);
               int var1036 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var13, var53 * 0.6);
               double[] var317 = a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44, var1028, var48), var64, -var66);
               double[] var460 = a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44, var1028, var48), var65, var68);
               double[] var621 = a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44, var1028, var48), var64, var66);
               double[] var736 = a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44, var1028, var48), var65, -var68);
               int var977 = var1036;
               var1.a(var317, var460, var621, var736, var70, var70, var977, var70);
            }
         }
      }
   }
}
