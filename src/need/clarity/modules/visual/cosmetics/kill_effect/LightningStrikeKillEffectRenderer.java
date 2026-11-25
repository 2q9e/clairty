package need.clarity.modules.visual.cosmetics.kill_effect;

public final class LightningStrikeKillEffectRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int a = 7314431;
   public static final int b = 15135487;
   static final int c = 17;
   static final int d = 5;
   static final int e = 6;
   static final int f = 9;
   static final int g = 4;
   static final int h = 24;
   static final int i = 20;
   static final int j = 16;
   static final int k = 12;
   static final int l = 10;
   public static final int m = 347;
   private final KillEffectSettings n;

   public LightningStrikeKillEffectRenderer() {
      this(need.clarity.modules.visual.cosmetics.kill_effect.KillEffectSettings.a());
   }

   public LightningStrikeKillEffectRenderer(KillEffectSettings var1) {
      this.n = var1;
   }

   static double a(double var0, double var2) {
      if (!(var0 <= 0.0) && !(var0 >= var2)) {
         double var14 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0 / 0.02) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var0 - 0.06) / 0.05));
         double var62 = 0.85
            * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var0 - 0.11) / 0.015)
            * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var0 - 0.14) / (var2 - 0.14)));
         return Math.max(var14, var62);
      } else {
         return 0.0;
      }
   }

   private static double[][] a(double[] var0, double[] var1, int var2, double var3, int var5, int var6) {
      double[][] var20 = new double[var2][];

      for (int var21 = 0; var21 < var2; var21++) {
         double var22 = var21 / (var2 - 1.0);
         double var24 = Math.pow(Math.sin(Math.PI * var22), 0.7);
         double var10000 = (
               0.6 * (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var5 + var21 * 2) - 1.0)
                  + 0.4 * (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var6 + var21 * 2) - 1.0)
            )
            * var3
            * var24;
         double var28 = (
               0.6 * (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var5 + var21 * 2 + 1) - 1.0)
                  + 0.4 * (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var6 + var21 * 2 + 1) - 1.0)
            )
            * var3
            * var24;
         double var108 = var0[0] + (var1[0] - var0[0]) * var22;
         double var145 = var10000;
         double[] var112 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var108 + var145, var0[1] + (var1[1] - var0[1]) * var22, var0[2] + (var1[2] - var0[2]) * var22 + var28
         );
         var20[var21] = var112;
      }

      return var20;
   }

   private static void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0,
      double[][] var1,
      double[] var2,
      double var3,
      double var5,
      int var7,
      double var8,
      boolean var10,
      double[] var11,
      double[] var12
   ) {
      if (!(var8 < 0.004)) {
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var23 = (var5x, var7x) -> {
            double var18 = var8 * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var2, var7x);
            double var29;
            if (var10) {
               var29 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var7x / 0.22);
            } else {
               var29 = 1.0;
            }

            double var20 = var18 * var29;
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var7, var20);
         };
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, var1, var3, var5, var11, var23);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, var1, var3, var5, var12, var23);
      }
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var25 = this.n.b();
      double var27 = this.n.h();
      double var29 = this.n.i();
      if (!(var25 >= 1.0)) {
         double var31 = this.n.g();
         double var33 = this.n.c();
         KillEffectGroundFunction var35 = this.n.m();
         double var234;
         if (var1.a() > 1.0E-6) {
            var234 = var1.a();
         } else {
            var234 = 1.0;
         }

         double[] var38 = var1.d();
         double var39 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(Math.pow(var31 / 1.8, 0.5), 0.6, 2.2);
         double var41 = Math.min(0.42, 0.45 * var29);
         double var43 = a(var27, var41);
         double var45 = 1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var25 - 0.72) / 0.28);
         double var47 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(this.n.l() * 61 + 3) * (Math.PI * 2);
         int var10000 = (int)Math.floor(Math.min(Math.max(var27, 0.0), var41) * 24.0);
         int var50 = this.n.l() * 7 + 1000;
         int var154 = this.n.l() * 13;
         int var241 = var10000 * 1013;
         int var51 = var154 + var241 + 77;
         int var52 = var1.a;
         int var53 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.a, var1.b, 0.55);
         int var54 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.7);
         int var55 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.85);
         double var557 = 13.0 + 4.0 * var33;
         double var58 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(this.n.l() * 61 + 1) * (Math.PI * 2);
         double var60 = 1.6 + 1.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(this.n.l() * 61 + 2);
         double var62 = var35.at(0.0, 0.0);
         double var190 = var60 * Math.cos(var58);
         double var409 = var557;
         double var315 = var62 + var409;
         double var413 = var60 * Math.sin(var58);
         double[] var558 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var190, var315, var413);
         double[] var10001 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var62 + 0.03, 0.0);
         double var363 = 0.62 * (0.8 + 0.2 * var33);
         double[][] var66 = a(var558, var10001, 17, var363, var50, var51);
         double[] var67 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var38, var66, var234);
         double[] var68 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(1.0, 0.0, 0.0);
         double[] var69 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 1.0);
         this.a(var1, var35, var39, var27, var25);
         this.a(var1, var38, var234, var31, var39, var43);
         this.a(var1, var35, var39, var27, var45, var55);
         this.a(var1, var35, var39, var27, var47, var43, var45, var51, var54);
         this.a(var1, var35, var39, var27, var55);
         double var559 = 0.28
            * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var27 - 0.06) / 0.12)
            * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var27 - var41) / 0.5))
            * var45;
         double var72 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(0.85 + 0.2 * var33, 0.9, 1.5);
         double var377 = 0.05 * var72;
         double var461 = 0.16 * var72;
         double var15 = var559;
         a(var1, var66, var67, var377, var461, var53, var15, true, var68, var69);
         if (var43 > 0.02) {
            a(var1, var66, var67, 0.2 * var72, 0.62 * var72, var52, 0.15 * var43, true, var68, var69);
            a(var1, var66, var67, 0.07 * var72, 0.24 * var72, var53, 0.5 * var43, true, var68, var69);
            a(var1, var66, var67, 0.022 * var72, 0.08 * var72, var55, 1.0 * var43, true, var68, var69);
            this.a(var1, var35, var66, var39, var43, var51, var53, var55, var38, var234);
         }

         this.a(var1, var35, var39, var27, var45, var47, var55, var53, var38, var234);
      }
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1,
      KillEffectGroundFunction var2,
      double[][] var3,
      double var4,
      double var6,
      int var8,
      int var9,
      int var10,
      double[] var11,
      double var12
   ) {
      for (int var30 = 0; var30 < 5; var30++) {
         int var31 = this.n.l() * 43 + var30 * 19;
         if (!(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var8 + var30 * 31 + 5) > 0.8)) {
            int var134 = 2 * var30;
            int var135 = 3 + var134;
            double[] var33 = var3[var135];
            double var34 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var31 + 1) * (Math.PI * 2);
            double var36 = 0.45 + 0.55 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var31 + 2);
            double[] var79 = new double[3];
            double var208 = Math.cos(var34) * Math.sin(var36);
            var79[0] = var208;
            double var214 = -Math.cos(var36);
            var79[1] = var214;
            double var220 = Math.sin(var34) * Math.sin(var36);
            var79[2] = var220;
            double var39 = (2.5 + 3.5 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var31 + 3)) * var4;
            double var41 = var2.at(var33[0], var33[2]) + 0.05;
            double var43 = var33[1] + var79[1] * var39;
            if (var43 < var41) {
               var39 *= Math.max(0.05, (var33[1] - var41) / (var33[1] - var43));
            }

            double[] var142 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var33[0] + var79[0] * var39, var33[1] + var79[1] * var39, var33[2] + var79[2] * var39);
            double var232 = 0.3 * var39 / 3.0;
            int var296 = this.n.l() * 5 + var30 * 101;
            int var319 = var8 + var30 * 7919;
            double[][] var46 = a(var33, var142, 6, var232, var296, var319);
            double[] var47 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var79, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 1.0, 0.0))
            );
            double[] var48 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var79, var47));
            double[] var49 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var11, var46, var12);
            double[] var50 = new double[var46.length];

            for (int var51 = 0; var51 < var46.length; var51++) {
               var50[var51] = var49[var51] * Math.pow(1.0 - var51 / (var46.length - 1.0), 0.8);
            }

            a(var1, var46, var50, 0.12, 0.02, var9, 0.55 * var6, false, var47, var48);
            a(var1, var46, var50, 0.04, 0.008, var10, 1.0 * var6, false, var47, var48);
         }
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, KillEffectGroundFunction var2, double var3, double var5, double var7) {
      double var22 = 0.38 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.06) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var7 - 0.3) / 0.7));
      if (!(var22 < 0.01)) {
         int var10000 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var1.a, 0.9);
         double var47 = 0.03;
         double var59 = 0.75 + 0.5 * var3;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var68 = (var3x, var5x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            var10000, var22 * Math.pow(1.0 - var5x, 0.8)
         );
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var1, var2, var47, var59, 20, var68);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, double var7, double var9) {
      double var29 = 0.32 * var9 * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var2, 0.0, 0.5 * var5, 0.0, var3);
      if (!(var29 < 0.01)) {
         int var30 = var1.b;
         int var31 = var1.a;
         double var13 = 0.03;
         double var54 = 1.4 * var5 + 0.5;
         double var64 = 0.45 * var7;
         double var72 = 0.3 * var7;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var77 = (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var30, var31, var6), var29 * Math.pow(1.0 - var6, 1.2)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var13, var54, var64, var72, 12, var77, false, false);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, KillEffectGroundFunction var2, double var3, double var5, double var7, int var9) {
      double var26 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var5 / 0.55, 0.0, 1.0);
      double var28 = 0.75 * Math.pow(1.0 - var26, 1.2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.01) * var7;
      if (!(var28 < 0.01)) {
         double var30 = 0.3 + (2.6 * var3 - 0.3) * (1.0 - Math.pow(1.0 - var26, 2.2));
         double var32 = 0.09 * var3 + 0.05 * (1.0 - var26);
         int var10000 = var1.a;
         double var95 = 0.04;
         double var117 = Math.max(0.0, var30 - var32);
         double var131 = var30 + var32 * 0.4;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var142 = (var4, var6) -> {
            double var10000x = Math.pow(Math.max(0.0, 1.0 - Math.abs(var6 - 0.75) / 0.75), 1.1);
            int var26x = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var10000, var9, var6);
            double var13 = var10000x;
            double var30x = var28 * var13;
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var26x, var30x);
         };
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var1, var2, var95, var117, var131, 24, var142);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, KillEffectGroundFunction var2, double var3, double var5, double var7, double var9, double var11, int var13, int var14) {
      double var32 = 0.85
         * Math.max(var9, 0.4 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.9)))
         * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.015)
         * var11;
      if (!(var32 < 0.01)) {
         double var34 = 1.0 - Math.pow(1.0 - Math.min(1.0, var5 / 0.1), 2.0);
         int var36 = var1.a;

         for (int var37 = 0; var37 < 9; var37++) {
            int var38 = this.n.l() * 29 + var37 * 13;
            double var39 = var7 + (Math.PI * 2) * (var37 + 0.4 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var38 + 1) - 0.5)) / 9.0;
            double var41 = (1.3 + 1.7 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var38 + 2)) * var3 * var34;
            double var43 = Math.cos(var39);
            double var45 = Math.sin(var39);
            double[] var47 = new double[4];
            double[] var48 = new double[4];
            double[] var49 = new double[4];

            for (int var50 = 0; var50 < 4; var50++) {
               double var51 = var41 * var50 / 3.0;
               double var112;
               if (var50 == 0) {
                  var112 = 0.0;
               } else {
                  var112 = (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var13 + 200 + var37 * 7 + var50) - 1.0) * 0.28 * var41 / 1.5;
               }

               var47[var50] = var51 * var43 - var112 * var45;
               var48[var50] = var51 * var45 + var112 * var43;
               var49[var50] = 0.085 * var3 * (1.0 - 0.7 * var50 / 3.0);
            }

            need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(
               var1,
               var2,
               0.05,
               var47,
               var48,
               var49,
               (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var14, var36, var6), var32 * (1.0 - 0.8 * var6)
               )
            );
         }
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, KillEffectGroundFunction var2, double var3, double var5, int var7) {
      if (!(var5 >= 0.22)) {
         double var22 = 0.85 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.22)) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.01);
         int var24 = var1.a;
         double var10003 = 0.9 + 0.6 * var3;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var62 = (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var7, var24, var6), var22 * Math.pow(1.0 - var6, 1.2)
         );
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var1, var2, 0.06, var10003, 16, var62);
      }
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1,
      KillEffectGroundFunction var2,
      double var3,
      double var5,
      double var7,
      double var9,
      int var11,
      int var12,
      double[] var13,
      double var14
   ) {
      for (int var31 = 0; var31 < 10; var31++) {
         int var32 = this.n.l() * 53 + var31 * 13;
         double var10000 = 0.06 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var32 + 1);
         double var35 = 0.5 + 0.7 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var32 + 2);
         double var153 = var10000;
         double var37 = (var5 - var153) / var35;
         if (!(var37 <= 0.0) && !(var37 >= 1.0)) {
            double var39 = var9 + (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var32 + 3);
            double var41 = (0.2 + 0.9 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var32 + 4)) * var3 * (1.0 + 0.5 * var37);
            double var43 = var41 * Math.cos(var39);
            double var45 = var41 * Math.sin(var39);
            double var47 = var2.at(var43, var45) + 0.2 + var37 * (1.0 + 2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var32 + 5));
            double var49 = 0.9
               * Math.pow(Math.sin(Math.PI * var37), 0.8)
               * var7
               * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var13, var43, var47, var45, var14);
            if (!(var49 < 0.04)) {
               double var51 = 0.035 * var3 * (1.0 - 0.5 * var37);
               int var53 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var11, var12, var37), var49);
               var1.a(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43 - var51, var47, var45),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47 - var51 * 1.6, var45),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43 + var51, var47, var45),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47 + var51 * 1.6, var45),
                  var53
               );
               var1.a(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47, var45 - var51),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47 - var51 * 1.6, var45),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47, var45 + var51),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47 + var51 * 1.6, var45),
                  var53
               );
            }
         }
      }
   }
}
