package need.clarity.modules.visual.cosmetics.kill_effect;

public final class ShatterKillEffectRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int a = 72;
   public static final int b = 30;
   public static final int c = 7;
   public static final int d = 4;
   public static final int e = 20;
   public static final int f = 8;
   public static final int g = 4;
   public static final int h = 542;
   static final double i = 2.2;
   private static final double j = 0.1;
   private static final double k = 0.36;
   private static final double l = 1.8;
   private static final double m = 1.2;
   private final KillEffectSettings n;

   public ShatterKillEffectRenderer() {
      this(need.clarity.modules.visual.cosmetics.kill_effect.KillEffectSettings.a());
   }

   public ShatterKillEffectRenderer(KillEffectSettings var1) {
      this.n = var1;
   }

   public static int[] a(double var0, double var2) {
      double var11 = Math.cbrt(var0 * var0 * var2 / 64.0);

      for (int var13 = 0; var13 < 60; var13++) {
         int var47 = (int)Math.round(var0 / var11);
         int var14 = Math.max(2, var47);
         int var54 = (int)Math.round(var2 / var11);
         int var15 = Math.max(2, var54);
         if (var14 * var14 * var15 <= 72) {
            return new int[]{var14, var15};
         }

         var11 *= 1.07;
      }

      return new int[]{2, 2};
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var36 = this.n.b();
      double var38 = this.n.h();
      double var40 = this.n.i();
      double var42 = this.n.f();
      double var44 = this.n.g();
      if (!(var36 >= 1.0)) {
         double var46 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var38 / 0.03) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var36 - 0.58) / 0.42));
         if (!(var46 < 0.004)) {
            double var180 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(2.2 / var40, 0.5, 2.5);
            double var50 = var38 * var180;
            double var52 = Math.max(0.0, var50 - 0.1);
            double var54 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(Math.pow(var44 / 1.8, 0.45), 0.6, 2.2);
            double var56 = 13.0 * var54;
            KillEffectGroundFunction var58 = this.n.m();
            double var160;
            if (var1.a() > 1.0E-6) {
               var160 = var1.a();
            } else {
               var160 = 1.0;
            }

            double[] var61 = var1.d();
            double var62 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(this.n.l() * 41 + 7) * (Math.PI * 2);
            double var151;
            if (var50 < 0.1) {
               var151 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var50 / 0.1);
            } else {
               var151 = 1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var50 - 0.1) / 0.35);
            }

            this.a(var1, var58, var54, var52, var46);
            this.a(var1, var58, var54, var36, var52, var62);
            this.a(var1, var61, var58, var42, var44, var54, var56, var160, var38, var50, var52, var36, var46, var151);
            this.b(var1, var58, var54, var56, var52, var46);
            this.a(var1, var42, var44, var52);
         }
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, KillEffectGroundFunction var2, double var3, double var5, double var7) {
      double var24 = 0.45 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.02) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.7)) * var7;
      if (!(var5 <= 0.0) && !(var24 < 0.01)) {
         int var26 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.6);
         int var27 = var1.a;
         double var10003 = 0.55 + 0.8 * var3;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var78 = (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var26, var27, var6), var24 * Math.pow(1.0 - var6, 1.3)
         );
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var1, var2, 0.03, var10003, 20, var78);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, KillEffectGroundFunction var2, double var3, double var5, double var7, double var9) {
      if (!(var7 <= 0.0)) {
         double var31 = 1.0 - Math.pow(1.0 - Math.min(1.0, var7 / 0.28), 3.0);
         double var33 = 0.9 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var7 / 0.02) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var5 - 0.5) / 0.5));
         if (!(var33 < 0.01)) {
            int var35 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.6);
            int var36 = var1.a;
            double var37 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.5);

            for (int var39 = 0; var39 < 7; var39++) {
               int var40 = this.n.l() * 89 + var39 * 23;
               double var41 = var9 + (Math.PI * 2) * (var39 + 0.35 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var40 + 1) - 0.5)) / 7.0;
               double var43 = (0.9 + 1.4 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var40 + 2)) * var3 * var31;
               double var45 = Math.cos(var41);
               double var47 = Math.sin(var41);
               double[] var49 = new double[5];
               double[] var50 = new double[5];
               double[] var51 = new double[5];

               for (int var52 = 0; var52 <= 4; var52++) {
                  double var53 = var43 * var52 / 4.0;
                  double var125;
                  if (var52 == 0) {
                     var125 = 0.0;
                  } else {
                     var125 = (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var40 + 10 + var52) - 1.0) * 0.16 * var43;
                  }

                  var49[var52] = var53 * var45 - var125 * var47;
                  var50[var52] = var53 * var47 + var125 * var45;
                  var51[var52] = 0.11 * var3 * (1.0 - 0.8 * var52 / 4.0) * (0.6 + 0.4 * (1.0 - var5));
               }

               need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(
                  var1,
                  var2,
                  0.04,
                  var49,
                  var50,
                  var51,
                  (var6, var8) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
                        need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var35, var36, var37),
                        need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var36, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var36, 0.3), var37),
                        var8
                     ),
                     var33 * (1.0 - 0.75 * var8)
                  )
               );
            }
         }
      }
   }

   private static double a(double var0, double var2, double var4) {
      return (var2 + Math.sqrt(var2 * var2 + 2.0 * var4 * Math.max(0.0, var0))) / var4;
   }

   private static double a(double var0, double var2, double var4, double var6) {
      double var17 = a(var2, var4, var6);
      if (var0 <= var17) {
         return Math.max(0.0, var2 + var4 * var0 - 0.5 * var6 * var0 * var0);
      } else {
         double var19 = -(var4 - var6 * var17) * 0.36;
         double var21 = var0 - var17;

         for (int var23 = 0; var23 < 4; var23++) {
            if (var19 < 0.5) {
               return 0.0;
            }

            double var24 = 2.0 * var19 / var6;
            if (var21 < var24) {
               return Math.max(0.0, var19 * var21 - 0.5 * var6 * var21 * var21);
            }

            var21 -= var24;
            var19 *= 0.36;
         }

         return 0.0;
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
      double var12,
      double var14,
      double var16,
      double var18,
      double var20,
      double var22,
      double var24
   ) {
      int[] var52 = a(var4, var6);
      int var53 = var52[0];
      int var54 = var52[1];
      double var55 = var4 / var53;
      double var57 = var6 / var54;
      double var59 = 0.47 * Math.min(var55, var57);
      double var61 = var59 * (1.0 - 0.55 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var20 - 0.7) / 0.3));
      double var10000 = Math.PI / 2;
      double var171;
      if (var18 <= 0.0) {
         var171 = 0.06 * var59 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var16 / 0.1);
      } else {
         var171 = 0.0;
      }

      double var65 = var171;

      for (int var67 = 0; var67 < var54; var67++) {
         for (int var68 = 0; var68 < var53; var68++) {
            for (int var69 = 0; var69 < var53; var69++) {
               int var70 = (var67 * var53 + var68) * var53 + var69;
               int var71 = this.n.l() * 131 + var70 * 17;
               double var72 = -0.5 * var4 + (var69 + 0.5) * var55;
               double var74 = (var67 + 0.5) * var57;
               double var76 = -0.5 * var4 + (var68 + 0.5) * var55;
               double var78 = Math.hypot(var72, var76);
               double var80 = var74 - 0.5 * var6;
               double var422;
               if (var78 > 1.0E-4) {
                  var422 = Math.atan2(var76, var72) + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var71 + 1) - 0.5) * 0.9;
               } else {
                  var422 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var71 + 1) * (Math.PI * 2);
               }

               double var84 = (1.3 + 2.4 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var71 + 2))
                  * var8
                  * (0.55 + 0.45 * Math.min(1.0, var78 / (0.5 * var4 + 1.0E-6)));
               double var86 = (2.6 + 3.4 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var71 + 3) + 2.0 * var80 / var6) * var8;
               double var88 = var84 * Math.cos(var422);
               double var90 = var84 * Math.sin(var422);
               double var92 = (1.0 - Math.exp(-1.8 * var18)) / 1.8;
               double var94 = var72 + var88 * var92;
               double var96 = var76 + var90 * var92;
               double var98 = var74 - var59;
               var10000 = a(var98, var86, var10);
               double var269 = 1.0;
               double var578 = -1.8;
               double var799 = var10000;
               double var582 = Math.exp(var578 * var799);
               double var102 = (var269 - var582) / 1.8;
               double var104 = var3.at(var72 + var88 * var102, var76 + var90 * var102);
               double var106 = Math.max(0.0, var98 - var104);
               double var926;
               if (var18 <= 0.0) {
                  var926 = var98;
               } else {
                  var926 = Math.max(var104 + a(var18, var106, var86, var10), var3.at(var94, var96));
               }

               var10000 = a(var106, var86, var10) + 0.5;
               double var293 = 1.0;
               double var805 = var10000;
               double var598 = var18 / var805;
               var10000 = Math.min(var293, var598);
               double var297 = 1.0;
               double var600 = 1.0;
               double var807 = var10000;
               double var604 = Math.pow(var600 - var807, 3.0);
               double var112 = var297 - var604;
               double var408;
               if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var71 + 7) < 0.5) {
                  var408 = -1.0;
               } else {
                  var408 = 1.0;
               }

               int var733 = (int)(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var71 + 4) * 4.0);
               double var116 = var408 * (2 + var733) * (Math.PI / 2) * var112;
               var10000 = -var408;
               int var740 = (int)(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var71 + 5) * 4.0);
               double var118 = var10000 * (1 + var740) * (Math.PI / 2) * var112;
               double var120 = (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var71 + 6) - 1.0) * Math.PI * 1.5 * var112;
               double var817 = Math.abs(Math.cos(var116) * Math.sin(var118)) + Math.abs(Math.cos(var116) * Math.cos(var118)) + Math.abs(Math.sin(var116));
               double var656 = var61 * var817;
               double var124 = var926 + var656;
               double var126 = var65 * Math.sin(var14 * 71.0 + var70 * 1.7);
               double var128 = var65 * Math.cos(var14 * 63.0 + var70 * 2.3);
               double var130 = 0.85 * var22 * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var2, var94, var124, var96, var12);
               if (!(var130 < 0.01)) {
                  var10000 = (var67 + 0.5) / var54;
                  int var377 = var1.a;
                  int var442 = var1.b;
                  double var686 = var10000;
                  int var134 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var377, var442, var686);
                  var10000 = Math.pow(
                     Math.max(
                        0.0,
                        Math.sin(
                           var14 * (5.0 + 5.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var71 + 9))
                              + (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var71 + 10)
                        )
                     ),
                     12.0
                  );
                  double var387 = var24 * 0.55;
                  double var702 = var10000 * 0.5;
                  double var137 = var387 + var702;
                  int var934 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var134, 0.82), var137 * 0.6), var130
                  );
                  int var140 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var134, 0.3 + var137), var130);
                  var1.b();
                  var1.a(var94 + var126, var124, var96 + var128).b(var120).c(var116).d(var118);
                  double var469 = -var61;
                  double var754 = -var61;
                  double var868 = -var61;
                  int var50 = var934;
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var469, var754, var868, var61, var61, var61, var50, var140);
                  var1.c();
               }
            }
         }
      }
   }

   private void b(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, KillEffectGroundFunction var2, double var3, double var5, double var7, double var9) {
      if (!(var7 <= 0.0)) {
         double var25 = var9 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var7 / 0.02) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var7 / 1.2));
         if (!(var25 < 0.01)) {
            double var27 = this.n.f();
            double var29 = this.n.g();
            int var31 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.7), 0.95 * var25);
            int var32 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var1.a, 0.55 * var25);

            for (int var33 = 0; var33 < 30; var33++) {
               int var34 = this.n.l() * 337 + var33 * 29;
               double var10000 = (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 1) - 0.5) * var27 * 0.8;
               double var37 = var29 * (0.2 + 0.7 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 2));
               double var39 = (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 3) - 0.5) * var27 * 0.8;
               double var41 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 4) * (Math.PI * 2);
               double var43 = 0.15 + 0.75 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 5);
               double var45 = (2.5 + 3.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 6)) * var3;
               double var10001 = var45 * Math.cos(var43) * Math.cos(var41);
               double var49 = var45 * Math.cos(var43) * Math.sin(var41);
               double var51 = var45 * Math.sin(var43) + 1.0 * var3;
               double var53 = (1.0 - Math.exp(-1.2 * var7)) / 1.2;
               double var55 = var10000 + var10001 * var53;
               double var57 = var39 + var49 * var53;
               var10000 = Math.max(var37 + var51 * var7 - 0.5 * var5 * var7 * var7, var2.at(var55, var57) + 0.03);
               double var61 = (0.16 + 0.22 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 7)) * var3;
               double var63 = 0.4 * var61;
               double var65 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 8) * (Math.PI * 2)
                  + (4.0 + 6.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 9)) * var7;
               double var67 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 11) * (Math.PI * 2)
                  + (3.0 + 5.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 12)) * var7;
               var1.b();
               double var373 = var10000;
               var1.a(var55, var373, var57).b(var65).c(var67);
               var1.a(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var61, 0.0),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var63, -0.4 * var61, 0.0),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var63, -0.4 * var61, 0.0),
                  var31,
                  var32,
                  var32
               );
               var1.c();
            }
         }
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6) {
      if (!(var6 <= 0.0) && !(var6 >= 0.24)) {
         double var38 = var6 / 0.24;
         double var40 = 0.4 * Math.max(0.55 * var4, var2) * (0.35 + 1.5 * (1.0 - Math.pow(1.0 - var38, 2.0)));
         double var42 = 0.55 * Math.pow(1.0 - var38, 1.5);
         double var44 = Math.max(0.5 * var4, var40 + 0.03);
         int var46 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.8);
         int var47 = var1.a;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var127 = (var9, var11) -> {
            double var27 = (-Math.PI / 2) + Math.PI * var11;
            double var29 = var9 * (Math.PI * 2);
            double[] var41 = new double[3];
            double var70 = Math.cos(var27) * Math.cos(var29);
            var41[0] = var70;
            double var74 = Math.sin(var27);
            var41[1] = var74;
            double var80 = Math.cos(var27) * Math.sin(var29);
            var41[2] = var80;
            double var32 = var1.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var40 * var41[0], var44 + var40 * var41[1], var40 * var41[2]), var41);
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var47, var46, var32), var42 * (0.25 + 0.75 * Math.pow(var32, 1.5))
            );
         };
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, var44, 0.0, var40, 8, 4, var127);
      }
   }
}
