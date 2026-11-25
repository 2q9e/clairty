package need.clarity.modules.visual.cosmetics.kill_effect;

public final class AscendKillEffectRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int a = 16763213;
   public static final int b = 16774876;
   static final int c = 4;
   static final int d = 24;
   static final int e = 14;
   static final int f = 12;
   static final int g = 20;
   static final int h = 24;
   static final int i = 16;
   public static final int j = 456;
   static final double[] k;
   static final double[] l;
   private final KillEffectSettings m;

   public AscendKillEffectRenderer() {
      this(need.clarity.modules.visual.cosmetics.kill_effect.KillEffectSettings.a());
   }

   public AscendKillEffectRenderer(KillEffectSettings var1) {
      this.m = var1;
   }

   static double a(int var0) {
      return 0.12 + 0.07 * var0;
   }

   public static double a(int var0, double var1) {
      return need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a((var1 - a(var0)) / (1.0 - a(var0)), 0.0, 1.0);
   }

   private static double b(int var0, double var1) {
      return 1.0 - Math.pow(1.0 - var1, 2.4 - 0.25 * var0);
   }

   private static double c(int var0, double var1) {
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var1 - 0.015 * var0) / 0.09);
   }

   static double a(double var0, double var2) {
      return 0.5 * var0 + 0.15 * var2 + 0.1;
   }

   private double[] a(int var1, double var2, double var4, double var6, double var8) {
      double var23 = this.m.g();
      double var25 = b(var1, var4);
      double var27 = var8 + (k[var1] + (l[var1] - k[var1]) * var25) * var23;
      double var29 = c(var1, var2);
      double var10000 = 1.0 - Math.pow(1.0 - var29, 3.0);
      double var58 = var6 * (1.0 - 0.07 * var1);
      double var96 = 0.3;
      double var146 = 0.7;
      double var177 = var10000;
      double var148 = var146 * var177;
      double var98 = var96 + var148;
      var10000 = var58
         * var98
         * (1.0 + 0.1 * Math.sin(Math.PI * Math.min(1.0, var29)))
         * (1.0 - 0.62 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var4 - 0.25) / 0.75));
      double var35 = this.d(var1, var2);
      double var37 = 0.1 * var6 * var25;
      double[] var76 = new double[4];
      var76[0] = var27;
      double var120 = var10000;
      var76[1] = var120;
      double var124 = var37 * Math.cos(var35 + 1.0);
      var76[2] = var124;
      double var128 = var37 * Math.sin(var35 + 1.0);
      var76[3] = var128;
      return var76;
   }

   private double d(int var1, double var2) {
      int var13 = this.m.l() * 47 + var1 * 13;
      double var33;
      if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var13 + 2) < 0.5) {
         var33 = -1.0;
      } else {
         var33 = 1.0;
      }

      double var29 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var13 + 1) * (Math.PI * 2);
      double var49 = var33 * (0.8 + 0.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var13 + 3)) * (Math.PI * 2) * var2;
      return var29 + var49;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var25 = this.m.b();
      double var27 = this.m.h();
      if (!(var25 >= 1.0)) {
         double var29 = this.m.f();
         double var31 = this.m.g();
         KillEffectGroundFunction var33 = this.m.m();
         double var168;
         if (var1.a() > 1.0E-6) {
            var168 = var1.a();
         } else {
            var168 = 1.0;
         }

         double var34 = var168;
         double[] var36 = var1.d();
         double var37 = a(var29, var31);
         double var39 = var33.at(0.0, 0.0);
         int var41 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.55);
         int var42 = var1.a;
         this.a(var1, var33, var37, var25, var41, var42);
         double var43 = var39;

         for (int var45 = 0; var45 < 4; var45++) {
            double var46 = a(var45, var25);
            double var50 = c(var45, var25) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var46 - 0.45) / 0.55));
            double[] var52 = this.a(var45, var25, var46, var37, var39);
            if (var45 == 0 && var50 > 0.02) {
               var43 = var52[0];
            }

            if (!(var50 < 0.01) && !(var52[1] < 0.001)) {
               int var53 = this.m.l() * 47 + var45 * 13;
               double var163;
               if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var53 + 4) < 0.5) {
                  var163 = -1.0;
               } else {
                  var163 = 1.0;
               }

               double var10000 = var163
                  * (0.12 + 0.22 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var53 + 5))
                  * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var46 / 0.5);
               double var58 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var53 + 6) * (Math.PI * 2)
                  + (1.5 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var53 + 7)) * (Math.PI * 2) * var25;
               var1.b();
               need.clarity.modules.visual.cosmetics.CosmeticRenderContext var158 = var1.a(var52[2], var52[0], var52[3]).b(this.d(var45, var25));
               double var192 = var10000;
               var158.d(var192);
               this.a(var1, var52[1], var50, var58, var34, var52[0] - var39 - 0.03, var41, var42);
               var1.c();
            }
         }

         this.a(var1, var36, var34, var37, var39, var43, var25, var41, var42);
         this.a(var1, var36, var34, var37, var39, var27, var25, var41);
      }
   }

   private static double[][] a(double[] var0) {
      double[] var26;
      if (var0 == null) {
         var26 = new double[3];
         double var55 = 0.0;
         var26[0] = var55;
         double var57 = 0.0;
         var26[1] = var57;
         double var59 = -1.0;
         var26[2] = var59;
      } else {
         var26 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0);
      }

      double[] var27;
      if (Math.abs(var26[1]) > 0.97) {
         var27 = new double[3];
         double var49 = 1.0;
         var27[0] = var49;
         double var51 = 0.0;
         var27[1] = var51;
         double var53 = 0.0;
         var27[2] = var53;
      } else {
         var27 = new double[3];
         double var5 = 0.0;
         var27[0] = var5;
         double var41 = 1.0;
         var27[1] = var41;
         double var43 = 0.0;
         var27[2] = var43;
      }

      double[] var10 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var27, var26));
      double[][] var23 = new double[][]{var10, null, null};
      double[] var47 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var26, var10);
      var23[1] = var47;
      var23[2] = var26;
      return var23;
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6, double var8, double var10, int var12, int var13) {
      double[] var45 = var1.d();
      double var46 = 0.05 * var2 + 0.01;
      double var48 = 0.22 * var2 + 0.03;
      double var50 = 0.7 * var46 + 0.012;
      double var52 = Math.max(0.0, var2 - var46);
      double var54 = var2 + var46;
      double var10003 = var54 + var48;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var336 = (var11, var13x) -> {
         double var32 = var54 + var13x * var48;
         double var34 = var11 * (Math.PI * 2);
         double var36 = var4
            * 0.34
            * Math.pow(1.0 - var13x, 1.6)
            * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var45, var32 * Math.cos(var34), 0.0, var32 * Math.sin(var34), var8);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var13, var12, 0.25 * (1.0 - var13x)), var36);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, var54, var10003, 24, var336);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var339 = (var13x, var15) -> {
         double var38 = var52 + var15 * (var54 - var52);
         double var40 = var13x * (Math.PI * 2);
         double var77 = 0.62 + 0.38 * Math.pow(0.5 + 0.5 * Math.cos(var40 - var6), 1.5);
         double var10000 = var4
            * var77
            * (0.62 + 0.38 * (1.0 - var15))
            * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var45, var38 * Math.cos(var40), 0.0, var38 * Math.sin(var40), var8);
         int var65x = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var12, var13, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var15 * 1.1));
         double var67x = var10000;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var65x, var67x);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, var52, var54, 24, var339);
      double var56 = var2 + 0.4 * var46;
      double var10001 = -var50;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var360 = (var11, var13x) -> {
         double var36 = var11 * (Math.PI * 2);
         double var10000 = 0.62 + 0.38 * Math.pow(0.5 + 0.5 * Math.cos(var36 - var6), 1.5);
         double var50x = var4 * 0.55;
         double var67x = var10000;
         var10000 = var50x * var67x * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var45, var56 * Math.cos(var36), 0.0, var56 * Math.sin(var36), var8);
         int var57 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var12, var13, 0.45);
         double var59 = var10000;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var57, var59);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var10001, var50, var56, var56, 24, var360, false, false);
      double var58 = 1.0 - var1.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 1.0, 0.0));
      double var60 = var4 * (0.07 + 0.2 * var58 * var58) * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var45, 0.0, 0.0, 0.0, var8);
      if (var60 > 0.01 && var10 > 0.05) {
         double[][] var62 = a(var45);
         double var63 = Math.min(1.05 * var2, var10);
         double[][] var65 = new double[15][];

         for (int var66 = 0; var66 <= 14; var66++) {
            double var380 = var66 % 14 / 14.0 * (Math.PI * 2);
            double var382 = Math.cos(var380) * var63;
            double var70 = Math.sin(var380) * var63;
            var65[var66] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
               var62[0][0] * var382 + var62[1][0] * var70, var62[0][1] * var382 + var62[1][1] * var70, var62[0][2] * var382 + var62[1][2] * var70
            );
         }

         int var379 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var12, var60);
         int var67 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var13, 0.0);
         double[] var68 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0);

         for (int var69 = 0; var69 < 14; var69++) {
            var1.a(var68, var65[var69], var65[var69 + 1], var379, var67, var67);
         }
      }
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, double var7, double var9, double var11, int var13, int var14
   ) {
      double var34 = 0.85
         * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var11 / 0.06)
         * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var11 - 0.62) / 0.33))
         * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var2, 0.0, 0.5 * this.m.g(), 0.0, var3);
      double var36 = var7 + 0.03;
      if (!(var34 < 0.01) && !(var9 <= var36 + 0.1)) {
         int var40 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var13, var14, 0.45), 0.2 * var34);
         int var41 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var14, 0.035 * var34);
         double var10003 = 0.7 * var5;
         double var10004 = 0.45 * var5;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var135 = (var2x, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var40, var41, var4);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var36, var9, var10003, var10004, 12, var135, false, false);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, KillEffectGroundFunction var2, double var3, double var5, int var7, int var8) {
      double var25 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 / 0.04) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var5 - 0.3) / 0.35));
      if (!(var25 < 0.01)) {
         double var10000 = 1.0 - Math.pow(1.0 - Math.min(1.0, var5 / 0.4), 2.0);
         double var71 = 0.85;
         double var95 = 0.45;
         double var113 = var10000;
         double var97 = var95 * var113;
         double var73 = var71 + var97;
         double var29 = var3 * var73;
         double var31 = 0.05 * var3 + 0.02;
         double var10003 = Math.max(0.0, var29 - var31);
         double var10004 = var29 + var31;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var133 = (var4, var6) -> {
            double var10000x = Math.pow(Math.max(0.0, 1.0 - Math.abs(var6 - 0.5) / 0.5), 0.9);
            int var26 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var7, var8, var6);
            double var30 = 0.85 * var25;
            double var40 = var10000x;
            double var32 = var30 * var40;
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var26, var32);
         };
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var1, var2, 0.04, var10003, var10004, 24, var133);
         var10003 = 1.25 * var3;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var126 = (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var7, var8, var6), 0.34 * var25 * Math.pow(1.0 - var6, 1.4)
         );
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var1, var2, 0.03, var10003, 16, var126);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, double var7, double var9, double var11, int var13) {
      double var29 = this.m.g();
      double var31 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(Math.sqrt(var5 / 0.67), 0.6, 3.5);

      for (int var33 = 0; var33 < 20; var33++) {
         int var34 = this.m.l() * 53 + var33 * 17;
         int var35 = var33 % 4;
         double var36 = a(var35, var11) - (0.03 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 1));
         if (!(var36 <= 0.0)) {
            double[] var38 = this.a(var35, var11, var36, var5, var7);
            double var92 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 2) * (Math.PI * 2);
            double var292;
            if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 3) < 0.5) {
               var292 = -1.0;
            } else {
               var292 = 1.0;
            }

            double var333 = 0.4 + 0.4 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 4);
            double var208 = var292 * var333 * (Math.PI * 2) * var11;
            double var39 = var92 + var208;
            double var41 = (0.25 + 0.8 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 5)) * var38[1];
            double var43 = var38[2] + var41 * Math.cos(var39);
            double var45 = var38[3] + var41 * Math.sin(var39);
            double var47 = var38[0] + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 6) - 0.65) * 0.1 * var29;
            double var10000 = Math.pow(
               0.5
                  + 0.5
                     * Math.sin(
                        var9 * (5.0 + 6.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 7))
                           + (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 8)
                     ),
               2.0
            );
            double var123 = 0.95;
            double var241 = 0.25;
            double var365 = 0.75;
            double var460 = var10000;
            double var367 = var365 * var460;
            double var243 = var241 + var367;
            double var51 = var123
               * var243
               * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var36 / 0.1)
               * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var36 - 0.6) / 0.4))
               * c(var35, var11)
               * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var11 - 0.8) / 0.2))
               * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var2, var43, var47, var45, var3);
            if (!(var51 < 0.04)) {
               double var53 = 0.045 * var31 * (0.6 + 0.8 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 9)) * (1.0 - 0.4 * var36);
               double var55 = var53 * 1.7;
               int var57 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var13, var1.a, 0.25 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var34 + 10)), var51
               );
               var1.a(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43 - var53, var47, var45),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47 - var55, var45),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43 + var53, var47, var45),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47 + var55, var45),
                  var57
               );
               var1.a(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47, var45 - var53),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47 - var55, var45),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47, var45 + var53),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47 + var55, var45),
                  var57
               );
               var1.a(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43 - var55, var47, var45),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47, var45 - var53),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43 + var55, var47, var45),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var43, var47, var45 + var53),
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var57, 0.6)
               );
            }
         }
      }
   }

   static {
      double[] var4 = new double[4];
      double var2 = 0.8;
      var4[0] = var2;
      double var14 = 0.64;
      var4[1] = var14;
      double var16 = 0.48;
      var4[2] = var16;
      double var18 = 0.32;
      var4[3] = var18;
      k = var4;
      double[] var6 = new double[4];
      double var20 = 3.0;
      var6[0] = var20;
      double var22 = 2.83;
      var6[1] = var22;
      double var24 = 2.67;
      var6[2] = var24;
      double var26 = 2.5;
      var6[3] = var26;
      l = var6;
   }
}
