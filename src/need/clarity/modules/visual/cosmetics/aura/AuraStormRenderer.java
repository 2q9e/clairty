package need.clarity.modules.visual.cosmetics.aura;

public final class AuraStormRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int a = 13624319;
   public static final int b = 5661583;
   public static final int c = 384;
   private static final int d = 7;
   private static final int e = 30;
   private static final int f = 5;
   private static final int g = 3;
   private static final int h = 10;
   private static final double i = 1.9;
   private static final double j = 0.3;
   private final AuraElementSettings k;

   public AuraStormRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraElementSettings.a());
   }

   public AuraStormRenderer(AuraElementSettings var1) {
      this.k = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var72;
      if (var1.d) {
         var72 = var1.c;
      } else {
         var72 = 0.0;
      }

      double var16 = var72;
      double var18 = 0.35 + 0.45 * this.k.d();
      double var20 = this.k.e();
      double var22 = 0.55 + 0.3 * this.k.d();
      double var24 = var20 + 0.55;
      double var26 = var22 * 1.15;
      double[] var28 = var1.d();
      AuraParticleSample var29 = this.a(var1, var72, var18);
      this.a(var1, var28, var22, var24, var29.flash(), var72);

      for (int var30 = 0; var30 < 30; var30++) {
         this.a(var1, var28, var26, var24, var30, var16);
      }

      for (byte var132 = 0; var132 < 5; var132 += 1) {
         this.a(var1, var26, var132, var16);
      }

      for (byte var133 = 0; var133 < 3; var133 += 1) {
         this.b(var1, var28, var18, var20, var133, var16);
      }

      if (var29.flash() > 0.02) {
         this.a(var1, var29, var22, var24);
      }
   }

   private AuraParticleSample a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4) {
      int var92;
      if (var1.d) {
         var92 = (int)Math.floor(var2 / 1.9);
      } else {
         var92 = 1;
      }

      byte var21 = (byte)var92;
      double var22 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var21 * 7 + 1) * 1.4999999999999998;
      double var93;
      if (var1.d) {
         var93 = var2 - var21 * 1.9 - var22;
      } else {
         var93 = 0.0;
      }

      double var26 = 0.0;
      if (var1.d) {
         if (var93 >= 0.0 && var93 < 0.3) {
            if (var93 < 0.07) {
               var26 = 1.0;
            } else if (var93 < 0.13) {
               var26 = 0.25;
            } else if (var93 < 0.23) {
               var26 = 0.9;
            } else {
               var26 = 0.9 * (1.0 - (var93 - 0.23) / 0.06999999999999998);
            }
         }
      } else {
         var26 = 1.0;
      }

      double var28 = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var21 * 7 + 2);
      double var30 = Math.max(0.55, var4 * (0.9 + 0.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var21 * 7 + 3)) + 0.25);
      double var146 = var30 * Math.cos(var28);
      double var158 = var30 * Math.sin(var28);
      return new AuraParticleSample(var21, var26, var146, var158);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, double var7, double var9) {
      for (int var40 = 0; var40 < 7; var40++) {
         double var41;
         double var43;
         double var45;
         double var47;
         if (var40 == 0) {
            var41 = 0.0;
            var43 = 0.0;
            var45 = var5;
            var47 = var3 * 0.62;
         } else if (var40 <= 5) {
            double var126 = (Math.PI * 2) * (var40 - 1) / 5.0;
            double var239;
            if (var1.d) {
               var239 = var9 * 0.1;
            } else {
               var239 = 0.0;
            }

            double var322 = var126 + var239;
            double var324 = var3 * 0.58 * (0.9 + 0.2 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var40 * 59 + 1));
            var41 = var324 * Math.cos(var322);
            var43 = var324 * Math.sin(var322);
            double var146 = var5 + var3 * (-0.05 + 0.16 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var40 * 59 + 2) - 0.5));
            double var235;
            if (var1.d) {
               var235 = 0.03 * Math.sin(var9 * 0.9 + var40 * 1.7);
            } else {
               var235 = 0.0;
            }

            var45 = var146 + var235;
            var47 = var3 * (0.34 + 0.14 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var40 * 59 + 3));
         } else {
            var41 = var3 * 0.12 * Math.cos(var9 * 0.1);
            var43 = var3 * 0.12 * Math.sin(var9 * 0.1);
            var45 = var5 + var3 * 0.24;
            var47 = var3 * 0.36;
         }

         double var49 = var47 * 0.72;
         double var51 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var41, var45, var43, var1.a());
         if (!(var51 <= 0.03)) {
            double var10000 = 0.92 + 0.16 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var40 * 59 + 4);
            int var87 = var1.b;
            double var156 = 0.5;
            double var241 = var10000;
            double var158 = var156 * var241;
            int var55 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var87, var158);
            int var56 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.b, var1.a, 0.45);
            int var57 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.7);
            double var136 = var40 * 1.9;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var321 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
               (var7x, var9x) -> {
                  double var10000x = 0.94 + 0.06 * Math.cos(var7x * (Math.PI * 2) * 2.0 + var136);
                  int var28 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var55, var56, Math.pow(var9x, 0.9));
                  double var33 = var10000x;
                  return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
                        need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var28, var33), var57, var7 * 0.85 * (1.0 - 0.5 * var9x)
                     ),
                     0.92
                  );
               },
               var51
            );
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var41, var45, var43, var47, var49, var47, 7, 4, var321);
         }
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, int var7, double var8) {
      double var28 = 0.9 + 0.5 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 61 + 1);
      double var124;
      if (var1.d) {
         var124 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var8 * var28 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 61 + 2));
      } else {
         var124 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 61 + 2);
      }

      double var32 = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 61 + 3);
      double var34 = 0.35 + (var3 - 0.35) * Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 61 + 4));
      double var36 = var5 - 0.2;
      double var166 = 1.0;
      double var168 = var166 - var124;
      double var38 = var36 * var168 + 0.03;
      double var40 = 0.3;
      double var42 = 0.1;
      double var44 = var34 * Math.cos(var32) + var42 * (var36 - var38);
      double var46 = var34 * Math.sin(var32);
      double var48 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var44, var38, var46, var1.a())
         * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var38 - 0.02) / 0.15);
      if (!(var48 < 0.04)) {
         double var50 = 0.007;
         int var52 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.5), 0.8 * var48);
         int var53 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var1.a, 0.0);
         double var54 = var42 * var40;
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44 - var50, var38, var46),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44 + var50, var38, var46),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44 + var50 + var54, var38 + var40, var46),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44 - var50 + var54, var38 + var40, var46),
            var52,
            var52,
            var53,
            var53
         );
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44, var38, var46 - var50),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44, var38, var46 + var50),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44 + var54, var38 + var40, var46 + var50),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44 + var54, var38 + var40, var46 - var50),
            var52,
            var52,
            var53,
            var53
         );
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, int var4, double var5) {
      double var19 = 0.9 + 0.7 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var4 * 67 + 1);
      double var72;
      if (var1.d) {
         var72 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var5 / var19 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var4 * 67 + 2));
      } else {
         var72 = 0.35;
      }

      double var23 = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var4 * 67 + 3);
      double var25 = 0.35 + (var2 - 0.35) * Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var4 * 67 + 4));
      double var27 = 0.04 + 0.2 * var72;
      double var29 = 0.55 * Math.pow(1.0 - var72, 1.2);
      if (!(var29 < 0.03)) {
         int var31 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.4), var29);
         var1.b();
         var1.a(var25 * Math.cos(var23), 0.018, var25 * Math.sin(var23));
         double var10002 = var27 - 0.018;
         double var10003 = var27 + 0.018;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var164 = (var1x, var3) -> var31;
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, var10002, var10003, 8, var164);
         var1.c();
      }
   }

   private void b(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, int var7, double var8) {
      double var25 = var5 * (0.18 + 0.3 * var7) + 0.1;
      double var123;
      if (var7 % 2 == 0) {
         var123 = 1.0;
      } else {
         var123 = -1.0;
      }

      double var27 = var123;
      double var58 = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 71 + 1);
      double var222;
      if (var1.d) {
         var222 = var8 * (2.0 + 0.5 * var7) * var123;
      } else {
         var222 = 0.0;
      }

      double var29 = var58 + var222;
      double var31 = var3 * (0.95 + 0.1 * var7);
      int var33 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.3);
      double[][] var34 = new double[11][];

      for (int var35 = 0; var35 <= 10; var35++) {
         double var382 = var35 / 10.0;
         double var384 = var29 + var27 * var382 * (Math.PI * 2) * 0.55;
         var34[var35] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var31 * Math.cos(var384), var25 + 0.12 * (var382 - 0.5), var31 * Math.sin(var384));
      }

      for (byte var381 = 0; var381 < 10; var381 += 1) {
         double var36 = var381 / 10.0;
         double var38 = (var381 + 1) / 10.0;
         double var40 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var34[var381][0], var34[var381][1], var34[var381][2], var1.a());
         if (!(var40 <= 0.03)) {
            double var42 = 0.055 * Math.pow(Math.sin(Math.PI * var36), 0.8) + 0.004;
            double var44 = 0.055 * Math.pow(Math.sin(Math.PI * var38), 0.8) + 0.004;
            int var46 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var33, 0.38 * Math.sin(Math.PI * var36) * var40);
            int var47 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var33, 0.38 * Math.sin(Math.PI * var38) * var40);
            double[] var48 = var34[var381];
            double[] var49 = var34[var381 + 1];
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var48[0], var48[1] + var42, var48[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var48[0], var48[1] - var42, var48[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var49[0], var49[1] - var44, var49[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var49[0], var49[1] + var44, var49[2]),
               var46,
               var46,
               var47,
               var47
            );
         }
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, AuraParticleSample var2, double var3, double var5) {
      int var33 = var2.c();
      double var34 = var2.d();
      double[] var36 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var2.e() * 0.35, var5 - 0.12, var2.f() * 0.35);
      double[] var37 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var2.e(), 0.03, var2.f());
      double[][] var39 = new double[9][];

      for (int var40 = 0; var40 <= 8; var40++) {
         double var41 = (double)var40 / 8;
         double var100 = Math.sin(Math.PI * var41) * 0.9;
         double var178 = 0.1;
         byte var265;
         if (var40 > 0 && var40 < 8) {
            var265 = 1;
         } else {
            var265 = 0;
         }

         double var249 = var265;
         double var180 = var178 * var249;
         double var393 = var100 + var180;
         double var10000 = (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var33 * 53 + var40 * 2) - 0.5) * 0.36 * var393;
         double var49 = (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var33 * 53 + var40 * 2 + 1) - 0.5) * 0.36 * var393;
         double var199 = var36[0] + (var37[0] - var36[0]) * var41;
         double var258 = var10000;
         double[] var203 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var199 + var258, var36[1] + (var37[1] - var36[1]) * var41, var36[2] + (var37[2] - var36[2]) * var41 + var49
         );
         var39[var40] = var203;
      }

      this.a(var1, var39, 0.036, var34);
      double var391 = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var33 * 53 + 40);
      double[][] var43 = new double[5][];
      double[] var158 = var39[3];
      var43[0] = var158;

      for (int var44 = 1; var44 <= 4; var44++) {
         double var45 = var44 / 4.0;
         var43[var44] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var39[3][0] + Math.cos(var391) * 0.32 * var45 + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var33 * 53 + 41 + var44) - 0.5) * 0.14,
            var39[3][1] - (var39[3][1] - 0.35) * var45 * 0.85,
            var39[3][2] + Math.sin(var391) * 0.32 * var45 + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var33 * 53 + 51 + var44) - 0.5) * 0.14
         );
      }

      this.a(var1, var43, 0.022, var34);
      double var10001 = var2.e();
      double var10002 = var2.f();
      double var378 = 0.0;
      double var386 = 0.55 * var34;
      int var385 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(-1, var386);
      int var390 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var1.a, 0.0);
      need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, var10001, var10002, 0.55, 0.03, 10, var378, var385, var390);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[][] var2, double var3, double var5) {
      int var63 = var1.a;
      double var9 = 0.2;
      int var22 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(-1, var63, var9), var5);
      int var23 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var1.a, 0.32 * var5);

      for (int var24 = 0; var24 < var2.length - 1; var24++) {
         double[] var25 = var2[var24];
         double[] var26 = var2[var24 + 1];
         double var27 = 1.0 - 0.4 * var24 / (var2.length - 1.0);

         for (int var29 = 0; var29 < 2; var29++) {
            double var61;
            if (var29 == 0) {
               var61 = var3 * 2.0;
            } else {
               var61 = var3 * 0.5;
            }

            double var30 = var61 * var27;
            int var58;
            if (var29 == 0) {
               var58 = var23;
            } else {
               var58 = var22;
            }

            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var25[0] - var30, var25[1], var25[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var25[0] + var30, var25[1], var25[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var26[0] + var30, var26[1], var26[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var26[0] - var30, var26[1], var26[2]),
               var58
            );
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var25[0], var25[1], var25[2] - var30),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var25[0], var25[1], var25[2] + var30),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var26[0], var26[1], var26[2] + var30),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var26[0], var26[1], var26[2] - var30),
               var58
            );
         }
      }
   }
}
