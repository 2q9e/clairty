package need.clarity.modules.visual.cosmetics.kill_effect;

public final class BlackHoleKillEffectRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int a = 10837247;
   public static final int b = 16760952;
   private static final int d = 12;
   private static final int e = 6;
   private static final int f = 32;
   private static final int g = 4;
   private static final int h = 20;
   private static final int i = 20;
   private static final int j = 28;
   private static final int k = 16;
   private static final int l = 2;
   private static final int m = 24;
   private static final int n = 24;
   private static final int o = 8;
   private static final int p = 6;
   private static final int q = 14;
   private static final int r = 20;
   public static final int c = 500;
   private final KillEffectSettings s;

   public BlackHoleKillEffectRenderer() {
      this(need.clarity.modules.visual.cosmetics.kill_effect.KillEffectSettings.a());
   }

   public BlackHoleKillEffectRenderer(KillEffectSettings var1) {
      this.s = var1;
   }

   private static double[][] a(double[] var0) {
      double[] var27;
      if (var0 == null) {
         var27 = new double[3];
         double var55 = 0.0;
         var27[0] = var55;
         double var57 = 0.0;
         var27[1] = var57;
         double var59 = -1.0;
         var27[2] = var59;
      } else {
         var27 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0);
      }

      double[] var26;
      if (Math.abs(var27[1]) > 0.97) {
         var26 = new double[3];
         double var49 = 1.0;
         var26[0] = var49;
         double var51 = 0.0;
         var26[1] = var51;
         double var53 = 0.0;
         var26[2] = var53;
      } else {
         var26 = new double[3];
         double var5 = 0.0;
         var26[0] = var5;
         double var41 = 1.0;
         var26[1] = var41;
         double var43 = 0.0;
         var26[2] = var43;
      }

      double[] var10 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var26, var27));
      double[][] var23 = new double[][]{var10, null, null};
      double[] var47 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var27, var10);
      var23[1] = var47;
      var23[2] = var27;
      return var23;
   }

   private static double[] a(double[][] var0, double var1, double var3) {
      double var19 = Math.cos(var1) * var3;
      double var21 = Math.sin(var1) * var3;
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
         var0[0][0] * var19 + var0[1][0] * var21, var0[0][1] * var19 + var0[1][1] * var21, var0[0][2] * var19 + var0[1][2] * var21
      );
   }

   private static void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double[][] var1, double var2, double var4, int var6, need.clarity.modules.visual.cosmetics.CosmeticColorSampler var7
   ) {
      if (!(var4 <= var2 + 1.0E-6)) {
         for (int var31 = 0; var31 < var6; var31++) {
            double var32 = (double)var31 / var6;
            double var34 = (double)(var31 + 1) / var6;
            double var36 = var32 * (Math.PI * 2);
            double var38 = var34 * (Math.PI * 2);
            var0.a(
               a(var1, var36, var2),
               a(var1, var36, var4),
               a(var1, var38, var4),
               a(var1, var38, var2),
               var7.at(var32, 0.0),
               var7.at(var32, 1.0),
               var7.at(var34, 1.0),
               var7.at(var34, 0.0)
            );
         }
      }
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var36 = this.s.b();
      double var38 = this.s.h();
      if (!(var36 >= 1.0)) {
         double var40 = this.s.g();
         double var42 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(Math.pow(var40 / 1.8, 0.6), 0.55, 2.6);
         double var87;
         if (var1.a() > 1.0E-6) {
            var87 = var1.a();
         } else {
            var87 = 1.0;
         }

         KillEffectGroundFunction var46 = this.s.m();
         double var47 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(this.s.l() * 71 + 5) * (Math.PI * 2);
         double var165;
         if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(this.s.l() * 71 + 6) < 0.5) {
            var165 = -1.0;
         } else {
            var165 = 1.0;
         }

         double var51 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var36 / 0.06) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var36 - 0.94) / 0.06));
         double var53 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var36 / 0.16);
         double var55 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var36 - 0.72) / 0.2);
         double var57 = 0.42 * var42 * var53 * (1.0 - 0.92 * var55);
         double var59 = 0.52 * var40 + 0.3 * var42 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var36 / 0.35);
         if (var51 > 0.004) {
            this.a(var1, var46, var42, var38, var47, var165, var51, var53);
         }

         if (var51 > 0.004 && var57 > 0.01) {
            var1.b();
            var1.a(0.0, var59, 0.0).b(var47 + 0.35 * var38).c(0.42 + 0.1 * Math.sin(var38 * 0.8));
            this.a(var1, var87, var42, var57, var38, var36, var47, var165, var51, var53, var55);
            var1.c();
         }

         this.a(var1, var59, var42, var36, var47);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, KillEffectGroundFunction var2, double var3, double var5, double var7, double var9, double var11, double var13) {
      int var30 = var1.a;
      int var31 = var1.b;
      int var10000 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var1.a, 0.9);
      double var10001 = 0.3 * var11;
      double var107 = 0.03;
      double var149 = 1.6 * var3 * var13;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var199 = (var3x, var5x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         var10000, var10001 * Math.pow(1.0 - var5x, 0.8)
      );
      need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var1, var2, var107, var149, 20, var199);
      double var35 = 0.5 * var11;

      for (int var37 = 0; var37 < 6; var37++) {
         double var38 = var7 + (Math.PI * 2) * var37 / 6.0;
         double[] var40 = new double[15];
         double[] var41 = new double[15];
         double[] var42 = new double[15];

         for (int var43 = 0; var43 <= 14; var43++) {
            double var44 = var43 / 14.0;
            double var46 = 3.6 * var3 * var13 * (1.0 - 0.9 * var44);
            double var48 = var38 + var9 * (var5 * 0.8 + var44 * 2.2 * Math.PI);
            var40[var43] = var46 * Math.cos(var48);
            var41[var43] = var46 * Math.sin(var48);
            var42[var43] = 0.1 * var3 * (1.0 - 0.6 * var44);
         }

         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(
            var1,
            var2,
            0.04,
            var40,
            var41,
            var42,
            (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var30, var31, var6), var35 * Math.sin(Math.PI * Math.pow(var6, 0.6))
            )
         );
      }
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
      double var18,
      double var20
   ) {
      double[] var53 = var1.d();
      double[][] var54 = a(var53);
      double var55 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var53, 0.0, 0.0, 0.0, var2);
      int var57 = var1.a;
      int var58 = var1.b;
      int var59 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.75);
      double var60 = 0.2 * var16 * var55;
      double[][] var110 = new double[3][];
      double[] var445 = var54[0];
      var110[0] = var445;
      double[] var447 = var54[1];
      var110[1] = var447;
      double[] var449 = var54[2];
      var110[2] = var449;
      double[][] var62 = var110;
      double var63 = -0.1 * var6;
      var1.b();
      var1.a(var54[2][0] * var63, var54[2][1] * var63, var54[2][2] * var63);
      double var66 = 3.2 * var6;

      for (int var69 = 0; var69 < 16; var69++) {
         double var10000 = var69 / 16.0;
         double var73 = (var69 + 1) / 16.0;
         double[] var273 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0);
         double var462 = var10000 * (Math.PI * 2);
         double[] var326 = a(var62, var462, var66);
         double[] var465 = a(var62, var73 * (Math.PI * 2), var66);
         int var513 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var58, var60 * 0.9);
         int var610 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var57, 0.0);
         int var654 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var57, 0.0);
         var1.a(var273, var326, var465, var513, var610, var654);
      }

      var1.c();

      for (byte var790 = 0; var790 < 2; var790 += 1) {
         double var793 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var8 * 0.55 + var790 * 0.5);
         double var800 = var6 * (1.6 + 4.2 * var793);
         double var804 = 0.28 * (1.0 - var793) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var793 / 0.1) * var16 * var55 * var18;
         if (!(var804 < 0.01)) {
            double var79 = 0.06 * var6 * (1.0 + var793);
            double var10002 = var800 - var79;
            double var10003 = var800 + var79;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var722 = (var3, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
               var57, var804 * (1.0 - Math.abs(2.0 * var5 - 1.0))
            );
            a(var1, var54, var10002, var10003, 24, var722);
         }
      }

      double var785 = 1.55 * var6;
      double var787 = 3.9 * var6;
      double[] var150 = new double[3];
      double var466 = 0.0;
      var150[0] = var466;
      double var468 = 0.35;
      var150[1] = var468;
      double var470 = 1.0;
      var150[2] = var470;
      double[] var65 = var150;
      double[][][] var789 = new double[3][33][];
      int[][] var68 = new int[3][33];
      double var791 = var12 * 1.7;

      for (int var72 = 0; var72 < 3; var72++) {
         double var796 = var785 + (var787 - var785) * var65[var72];
         int var258;
         if (var65[var72] < 0.35) {
            var258 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var59, var58, var65[var72] / 0.35);
         } else {
            var258 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var58, var57, (var65[var72] - 0.35) / 0.65);
         }

         int var76 = var258;
         double var259;
         if (var72 == 0) {
            var259 = 0.92;
         } else if (var72 == 1) {
            var259 = 0.8;
         } else {
            var259 = 0.0;
         }

         double var77 = var259;

         for (int var81 = 0; var81 <= 32; var81++) {
            double var82 = var81 % 32 / 32.0 * (Math.PI * 2);
            var789[var72][var81] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var796 * Math.cos(var82), 0.0, var796 * Math.sin(var82));
            double var84 = 0.5 + 0.5 * Math.sin(2.0 * var82 - var14 * var8 * (8.0 / (0.5 + var65[var72])) + 5.0 * var65[var72]);
            double var806 = 0.72 + 0.28 * Math.cos(var82 - var791);
            double var88 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var53, var789[var72][var81][0], var789[var72][var81][1], var789[var72][var81][2], var2);
            int[] var195 = var68[var72];
            double var478 = 0.65;
            double var619 = 0.65 * var84;
            double var700 = var806;
            double var621 = var619 * var700;
            double var480 = var478 + var621;
            int var373 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var76, var480), var77 * (0.6 + 0.4 * var84) * var16 * var88
            );
            var195[var81] = var373;
         }
      }

      boolean[] var795 = new boolean[32];

      for (byte var798 = 0; var798 < 32; var798 += 1) {
         if (var53 == null) {
            var795[var798] = true;
         } else {
            double[] var75 = var789[1][var798];
            boolean var443;
            if (var75[0] * var53[0] + var75[1] * var53[1] + var75[2] * var53[2] < 0.0) {
               var443 = true;
            } else {
               var443 = false;
            }

            var795[var798] = var443;
         }
      }

      this.a(var1, var789, var68, var795, true);
      this.a(var1, var53, var4, var6, var8, var10, var16, var55, true);
      int var799 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var57, 0.2);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var754 = (var9, var11) -> {
         double var29 = (-Math.PI / 2) + Math.PI * var11;
         double var31 = var9 * (Math.PI * 2);
         double[] var46 = new double[3];
         double var97 = Math.cos(var29) * Math.cos(var31);
         var46[0] = var97;
         double var101 = Math.sin(var29);
         var46[1] = var101;
         double var107 = Math.cos(var29) * Math.sin(var31);
         var46[2] = var107;
         double[] var34 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var6 * var46[0], var6 * var46[1], var6 * var46[2]);
         double var10000x = var1.a(var34, var46);
         double var55x = 1.0;
         double var87 = var10000x;
         double var93 = Math.pow(var55x - var87, 2.5) * 0.85;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(-16448760, var799, var93),
            0.97 * var16 * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var53, var34[0], var34[1], var34[2], var2)
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.0, 0.0, var6, 12, 6, var754);
      double var802 = 0.95 * var16 * var55;
      double var807 = 1.1 * var6;
      double var808 = 1.3 * var6;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var714 = (var6x, var8x) -> {
         double var23 = Math.pow(Math.max(0.0, 1.0 - Math.abs(2.0 * var8x - 1.0)), 0.9);
         double var10000x = 0.75 + 0.25 * Math.sin(var8 * 2.0 + var6x * (Math.PI * 2) * 3.0);
         int var36 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var59, var57, var8x);
         double var40 = var802 * var23;
         double var54x = var10000x;
         double var42 = var40 * var54x;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var36, var42);
      };
      a(var1, var54, var807, var808, 28, var714);
      this.a(var1, var53, var4, var6, var8, var10, var16, var55, false);
      this.a(var1, var789, var68, var795, false);
      this.a(var1, var53, var2, var4, var6, var785, var787, var8, var12, var14, var16, var59, var57);
      this.a(var1, var53, var2, var4, var785, var787, var8, var14, var16, var59, var57);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[][][] var2, int[][] var3, boolean[] var4, boolean var5) {
      for (int var17 = 0; var17 < 32; var17++) {
         if (var4[var17] == var5) {
            for (int var18 = 0; var18 < 2; var18++) {
               var1.a(
                  var2[var18][var17],
                  var2[var18 + 1][var17],
                  var2[var18 + 1][var17 + 1],
                  var2[var18][var17 + 1],
                  var3[var18][var17],
                  var3[var18 + 1][var17],
                  var3[var18 + 1][var17 + 1],
                  var3[var18][var17 + 1]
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
      boolean var15
   ) {
      double var34 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var9 - 0.12) / 0.1) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var9 - 0.7) / 0.12));
      if (!(var34 * var11 * var13 < 0.01)) {
         int var36 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.5);
         int var37 = var1.a;

         for (byte var38 = -1; var38 <= 1; var38 += 2) {
            double var10000 = 0.85 + 0.15 * Math.sin(var7 * 9.0 + var38 * 1.9) * Math.sin(var7 * 5.3);
            double var74 = 1.6;
            double var132 = 1.4;
            double var195 = var10000;
            double var134 = var132 * var195;
            double var41 = (var74 + var134) * var3 * var34;
            boolean var109;
            if (var2 != null && var38 * var2[1] < 0.0) {
               var109 = true;
            } else {
               var109 = false;
            }

            boolean var43 = var109;
            if (var2 == null) {
               boolean var108;
               if (var38 < 0) {
                  var108 = true;
               } else {
                  var108 = false;
               }

               var43 = var108;
            }

            if (var43 == var15) {
               double var44 = 0.55 * var34 * var11 * var13;
               double[] var46 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var38 * 0.9 * var5, 0.0);
               double[] var163 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var38 * (0.9 * var5 + var41), 0.0);
               double var169 = 0.28 * var5;
               need.clarity.modules.visual.cosmetics.CosmeticColorSampler var236 = (var4, var6) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var36, var37, var6), var44 * (1.0 - var6)
               );
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var46, var163, var169, 6, var236);
               double[] var10002 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var38 * (0.9 * var5 + var41 * 1.15), 0.0);
               double var10003 = 0.11 * var5;
               need.clarity.modules.visual.cosmetics.CosmeticColorSampler var246 = (var3x, var5x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var36, 0.5), Math.min(1.0, var44 * 1.4) * (1.0 - 0.6 * var5x)
               );
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var46, var10002, var10003, 4, var246);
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
      double var19,
      int var21,
      int var22
   ) {
      for (int var35 = 0; var35 < 4; var35++) {
         double var36 = var15 + (Math.PI * 2) * var35 / 4.0;
         double[][] var38 = new double[21][];

         for (int var39 = 0; var39 <= 20; var39++) {
            double var377 = var39 / 20.0;
            double var380 = var11 * 1.9 + (var9 * 1.02 - var11 * 1.9) * var377;
            double var382 = var36 + var17 * (var13 * 1.1 + 8.168140899333462 * Math.pow(var377, 0.85));
            var38[var39] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var380 * Math.cos(var382), 0.0, var380 * Math.sin(var382));
         }

         double[][] var376 = new double[21][];
         double[][] var40 = new double[21][];
         int[] var41 = new int[21];

         for (int var42 = 0; var42 <= 20; var42++) {
            double[] var10000 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var38, var42);
            double[] var75 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 1.0, 0.0);
            double[] var124 = var10000;
            double[] var44 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var75, var124));
            double var45 = var42 / 20.0;
            double var47 = 0.05 * var5 * (1.0 - 0.5 * var45) * (0.6 + 0.4 * a(var45));
            var376[var42] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var38[var42][0] + var44[0] * var47, var38[var42][1], var38[var42][2] + var44[2] * var47);
            var40[var42] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var38[var42][0] - var44[0] * var47, var38[var42][1], var38[var42][2] - var44[2] * var47);
            double var384 = 0.6
               * var19
               * Math.sin(Math.PI * Math.pow(var45, 0.7))
               * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var2, var38[var42][0], var38[var42][1], var38[var42][2], var3);
            int var176 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var22, var21, var45);
            double var210 = var384;
            int var177 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var176, var210);
            var41[var42] = var177;
         }

         for (byte var379 = 0; var379 < 20; var379 += 1) {
            var1.a(var376[var379], var40[var379], var40[var379 + 1], var376[var379 + 1], var41[var379], var41[var379], var41[var379 + 1], var41[var379 + 1]);
         }
      }
   }

   private static double a(double var0) {
      return Math.min(1.0, var0 * 2.0);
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
      int var17,
      int var18
   ) {
      for (int var37 = 0; var37 < 20; var37++) {
         int var38 = this.s.l() * 97 + var37 * 19;
         double var10000 = 0.35 + 0.45 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var38 + 1);
         double var41 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var38 + 2);
         double var43 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var38 + 3) * (Math.PI * 2);
         double var201 = var10000;
         double var45 = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var11 * var201 + var41);
         double var47 = var9 * 1.8 + (var7 * 1.05 - var9 * 1.8) * Math.pow(var45, 1.15);
         double var49 = var43 + var13 * (var11 * 0.9 + var45 * 1.7 * Math.PI);
         var10000 = (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var38 + 4) - 0.5) * 0.25 * var47 * (1.0 - var45);
         double var119 = var47 * Math.cos(var49);
         double var233 = var10000;
         double var329 = var47 * Math.sin(var49);
         double[] var53 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var119, var233, var329);
         double[] var54 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var13 * Math.sin(var49), 0.0, var13 * Math.cos(var49));
         double var55 = (0.05 + 0.32 * var45) * var5;
         double var57 = 0.02 * var5 * (1.0 + var45);
         double var59 = 0.9
            * var15
            * Math.pow(Math.sin(Math.PI * var45), 0.9)
            * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.a(var2, var53[0], var53[1], var53[2], var3);
         if (!(var59 < 0.03)) {
            double[] var61 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(Math.cos(var49), 0.0, Math.sin(var49));
            double[] var465 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var53[0] - var54[0] * var55, var53[1], var53[2] - var54[2] * var55);
            double[] var63 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var53[0] - var54[0] * var55 * 0.5, var53[1], var53[2] - var54[2] * var55 * 0.5);
            int var64 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var17, var59);
            int var65 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var18, var17, 0.5), var59 * 0.6);
            int var66 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var18, 0.0);
            double[] var194 = var465;
            double[] var295 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var63[0] + var61[0] * var57, var63[1], var63[2] + var61[2] * var57);
            double[] var377 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var63[0] - var61[0] * var57, var63[1], var63[2] - var61[2] * var57);
            var1.a(var194, var295, var53, var377, var66, var65, var64, var65);
         }
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6, double var8) {
      if (!(var6 <= 0.9)) {
         double var29 = (var6 - 0.9) / 0.1;
         double var31 = 0.9 * Math.pow(1.0 - var29, 1.2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var29 / 0.05);
         if (!(var31 < 0.01)) {
            var1.b();
            var1.a(0.0, var2, 0.0);
            double[][] var34 = a(var1.d());
            double var35 = (0.25 + 1.7 * (1.0 - Math.pow(1.0 - var29, 2.0))) * var4;
            double var37 = 0.08 * var4 * (1.0 - 0.5 * var29);
            int var39 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.85);
            int var40 = var1.a;
            double var10002 = var35 - var37;
            double var10003 = var35 + var37;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var302 = (var4x, var6x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var40, var39, 1.0 - Math.abs(2.0 * var6x - 1.0)), var31 * (1.0 - 0.5 * Math.abs(2.0 * var6x - 1.0))
            );
            a(var1, var34, var10002, var10003, 24, var302);

            for (int var41 = 0; var41 < 8; var41++) {
               int var42 = this.s.l() * 83 + var41 * 31;
               double var43 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var42 + 1) * (Math.PI * 2);
               double var45 = Math.asin(2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var42 + 2) - 1.0);
               double[] var116 = new double[3];
               double var206 = Math.cos(var45) * Math.cos(var43);
               var116[0] = var206;
               double var210 = Math.sin(var45);
               var116[1] = var210;
               double var216 = Math.cos(var45) * Math.sin(var43);
               var116[2] = var216;
               double var48 = 0.3 * var35;
               double var50 = var35 * (1.05 + 0.35 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var42 + 3));
               double[] var10001 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var116[0] * var48, var116[1] * var48, var116[2] * var48);
               double[] var303 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var116[0] * var50, var116[1] * var50, var116[2] * var50);
               var10003 = 0.05 * var4;
               need.clarity.modules.visual.cosmetics.CosmeticColorSampler var301 = (var4x, var6x) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var39, var40, var6x), 0.85 * var31 * (1.0 - 0.6 * var6x)
               );
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var10001, var303, var10003, 3, var301);
            }

            var1.c();
         }
      }
   }
}
