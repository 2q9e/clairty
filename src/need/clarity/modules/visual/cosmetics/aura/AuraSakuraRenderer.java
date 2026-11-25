package need.clarity.modules.visual.cosmetics.aura;

public final class AuraSakuraRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int a = 16763103;
   public static final int b = 16735902;
   public static final int c = 284;
   private static final int d = 2;
   private static final int e = 22;
   private static final int f = 4;
   private static final int g = 14;
   private static final int h = 28;
   private static final int i = 15;
   private static final int j = 16771238;
   private final AuraElementSettings k;

   public AuraSakuraRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraElementSettings.a());
   }

   public AuraSakuraRenderer(AuraElementSettings var1) {
      this.k = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var27;
      if (var1.d) {
         var27 = var1.c;
      } else {
         var27 = 0.0;
      }

      double var17 = var27;
      double var19 = 0.45 + 0.5 * this.k.d();
      double var21 = this.k.e();
      double[] var23 = var1.d();
      this.a(var1, var19);

      for (int var24 = 0; var24 < 28; var24++) {
         this.a(var1, var19, var24, var17);
      }

      for (int var100 = 0; var100 < 2; var100++) {
         this.a(var1, var19, var21, var100, var17);

         for (int var25 = 0; var25 < 22; var25++) {
            this.a(var1, var23, var19, var21, var100, var25, var17);
         }
      }

      for (int var101 = 0; var101 < 14; var101++) {
         this.a(var1, var23, var19, var21, var101, var17);
      }

      for (int var102 = 0; var102 < 4; var102++) {
         this.b(var1, var23, var19, var21, var102, var17);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2) {
      int var14 = var1.b;
      int var15 = var1.a;
      double var5 = 0.014;
      double var7 = 0.1;
      double var21 = var2 * 1.2;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var24 = (var2x, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var14, var15, var4), 0.26 * Math.pow(1.0 - var4, 1.3)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var5, var7, var21, 24, var24);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6) {
      int var20 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.b, var1.a, 0.15), var4), 0.95
         ),
         var6
      );
      int var21 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.b, var1.a, 0.55), var4), 0.95
         ),
         var6
      );
      int var22 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.45), var4), 0.93
         ),
         var6
      );
      int var23 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.25), var4), 0.9
         ),
         var6
      );
      double var24 = 0.5 * var2;
      double[] var26 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0);
      double[] var10000 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var24, 0.1 * var2, 0.5 * var2);
      double[] var28 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var24, 0.1 * var2, 0.5 * var2);
      double[] var29 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-0.55 * var24, 0.18 * var2, var2);
      double[] var30 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.55 * var24, 0.18 * var2, var2);
      double[] var31 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.1 * var2, 0.86 * var2);
      double[] var148 = var10000;
      var1.a(var26, var148, var29, var31, var20, var21, var22, var23);
      var1.a(var26, var31, var30, var28, var20, var23, var22, var21);
   }

   private double b(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      return 0.78 + 0.34 * var1.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 1.0, 0.0));
   }

   private double a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, int var2, int var3, double var4) {
      double var10 = (var3 + 0.5 * var2) / 22.0;
      double var26;
      if (var1.d) {
         var26 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var10 + var4 * 0.075);
      } else {
         var26 = var10 % 1.0;
      }

      return var26;
   }

   private double[] a(int var1, double var2, double var4, double var6, double var8, boolean var10) {
      double var26 = Math.PI * var1 + var2 * (Math.PI * 2) * 1.6;
      double var68;
      if (var10) {
         var68 = var4 * 0.5;
      } else {
         var68 = 0.0;
      }

      double var20 = var26 + var68;
      double var32 = var6 * (0.62 + 0.55 * var2);
      double var54 = 1.0;
      double var87;
      if (var10) {
         var87 = 0.06 * Math.sin(var2 * 9.0 + var4);
      } else {
         var87 = 0.0;
      }

      double var56 = var54 + var87;
      double var22 = var32 * var56;
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var22 * Math.cos(var20), 0.03 + var2 * (var8 + 0.25), var22 * Math.sin(var20));
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, int var7, int var8, double var9) {
      double var26 = this.a(var1, var7, var8, var9);
      double[] var28 = this.a(var7, var26, var9, var3, var5, var1.d);
      double var29 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var26 / 0.08) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((1.0 - var26) / 0.15);
      double var31 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var28[0], var28[1], var28[2], var1.a()) * var29;
      if (!(var31 <= 0.03)) {
         int var33 = var7 * 50 + var8;
         double var34 = 0.13 + 0.05 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var33 * 17 + 1);
         double var10000 = Math.atan2(var28[2], var28[0]);
         var1.b();
         var1.a(var28[0], var28[1], var28[2]);
         double var99 = -var10000 + (Math.PI / 2);
         double var158;
         if (var1.d) {
            var158 = var9 * 1.4;
         } else {
            var158 = 0.0;
         }

         double var103 = var99 + var158 + var33;
         var1.b(var103);
         double var105 = 0.6;
         double var177;
         if (var1.d) {
            var177 = 0.9 * Math.sin(var9 * 2.0 + var33 * 1.3);
         } else {
            var177 = 0.3;
         }

         double var107 = var105 + var177;
         var1.c(var107);
         double var111;
         if (var1.d) {
            var111 = 0.6 * Math.sin(var9 * 1.5 + var33 * 0.7);
         } else {
            var111 = 0.2;
         }

         var1.d(var111);
         var1.a(0.0, 0.0, -0.5 * var34);
         this.a(var1, var34, this.b(var1), var31);
         var1.c();
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, int var6, double var7) {
      double[][] var25 = new double[16][];

      for (int var26 = 0; var26 <= 15; var26++) {
         var25[var26] = this.a(var6, 0.03 + 0.94 * var26 / 15, var7, var2, var4, var1.d);
      }

      double var207 = 0.07;
      int var27 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.2);
      int var28 = var1.b;

      for (int var29 = 0; var29 < 15; var29++) {
         double var30 = (double)var29 / 15;
         double var32 = (double)(var29 + 1) / 15;
         int var34 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var28, var27, var30), 0.28 * Math.sin(Math.PI * var30));
         int var35 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var28, var27, var32), 0.28 * Math.sin(Math.PI * var32));
         double[] var36 = var25[var29];
         double[] var37 = var25[var29 + 1];
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var36[0], var36[1] + var207, var36[2]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var36[0], var36[1] - var207, var36[2]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var37[0], var37[1] - var207, var37[2]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var37[0], var37[1] + var207, var37[2]),
            var34,
            var34,
            var35,
            var35
         );
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, int var7, double var8) {
      double var24 = 0.1 + 0.06 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 43 + 1);
      double var56;
      if (var1.d) {
         var56 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var8 * var24 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 43 + 2));
      } else {
         var56 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 43 + 2);
      }

      double var28 = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 43 + 3);
      double var30 = Math.max(0.36, var3 * 1.25 * Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 43 + 4)));
      double var125;
      if (var1.d) {
         var125 = 0.1 * Math.sin(var8 * 1.1 + var7 * 1.7);
      } else {
         var125 = 0.0;
      }

      double var72 = var30 * Math.cos(var28);
      double var34 = var72 + var125;
      double var78 = var30 * Math.sin(var28);
      double var223;
      if (var1.d) {
         var223 = 0.08 * Math.cos(var8 * 0.9 + var7);
      } else {
         var223 = 0.0;
      }

      double var36 = var78 + var223;
      double var38 = (var5 + 0.6) * (1.0 - var56) + 0.03;
      double var40 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var56 / 0.1) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((1.0 - var56) / 0.12);
      double var42 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var34, var38, var36, var1.a()) * var40;
      if (!(var42 <= 0.03)) {
         double var44 = 0.09 + 0.05 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 43 + 5);
         var1.b();
         var1.a(var34, var38, var36);
         double var234;
         if (var1.d) {
            var234 = var8 * 1.1;
         } else {
            var234 = 0.0;
         }

         double var136 = var28 + var234 + var7;
         var1.b(var136);
         double var138 = 0.8;
         double var255;
         if (var1.d) {
            var255 = 1.0 * Math.sin(var8 * 1.8 + var7 * 2.1);
         } else {
            var255 = 0.2;
         }

         double var140 = var138 + var255;
         var1.c(var140);
         double var146;
         if (var1.d) {
            var146 = 0.7 * Math.sin(var8 * 1.3 + var7);
         } else {
            var146 = 0.1;
         }

         var1.d(var146);
         var1.a(0.0, 0.0, -0.5 * var44);
         this.a(var1, var44, this.b(var1), var42);
         var1.c();
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, int var4, double var5) {
      double var20 = var2 * 1.3 * Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var4 * 41 + 1));
      if (var20 < 0.32) {
         var20 += 0.32;
      }

      double var22 = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var4 * 41 + 2);
      double var24 = 0.08 + 0.05 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var4 * 41 + 3);
      double var62;
      if (var1.d) {
         var62 = 0.05 * Math.sin(var5 * 0.7 + var4 * 1.3);
      } else {
         var62 = 0.0;
      }

      var1.b();
      var1.a(var20 * Math.cos(var22), 0.016 + 0.004 * (var4 % 3), var20 * Math.sin(var22));
      var1.b((Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var4 * 41 + 4) + var62);
      var1.a(0.0, 0.0, -0.5 * var24);
      this.a(var1, var24, 0.9, 1.0);
      var1.c();
   }

   private void b(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, int var7, double var8) {
      double var50 = (Math.PI * 2) * var7 / 4.0;
      double var157;
      if (var1.d) {
         var157 = var8 * 0.22;
      } else {
         var157 = 0.0;
      }

      double var30 = var50 + var157;
      double var32 = var3 * 1.05;
      double var60 = var5 * (0.24 + 0.52 * (var7 * 3 % 4) / 3.0);
      double var189;
      if (var1.d) {
         var189 = 0.06 * Math.sin(var8 * 1.2 + var7 * 1.9);
      } else {
         var189 = 0.0;
      }

      double var34 = var60 + var189;
      double var36 = var32 * Math.cos(var30);
      double var38 = var32 * Math.sin(var30);
      double var40 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var36, var34, var38, var1.a());
      if (!(var40 <= 0.03)) {
         double var42 = 0.17 + 0.03 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 47 + 1);
         var1.b();
         var1.a(var36, var34, var38);
         double var118 = -var30;
         double var213;
         if (var1.d) {
            var213 = 0.6 * Math.sin(var8 * 0.8 + var7);
         } else {
            var213 = 0.0;
         }

         double var122 = var118 + var213 + var7;
         var1.b(var122);
         double var124 = -0.9;
         double var211;
         if (var1.d) {
            var211 = 0.25 * Math.sin(var8 * 1.1 + var7 * 2.3);
         } else {
            var211 = 0.0;
         }

         double var126 = var124 + var211;
         var1.c(var126);
         double var44 = this.b(var1);

         for (int var46 = 0; var46 < 5; var46++) {
            var1.b();
            var1.b((Math.PI * 2) * var46 / 5.0);
            var1.c(-0.35);
            this.a(var1, var42, var44, var40);
            var1.c();
         }

         double var130 = 0.95;
         int var10000 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(16771238, var130), var40);
         int var135 = var1.b;
         double var181 = 0.4;
         int var47 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(16771238, var135, var181), 0.9), var40
         );
         double var140 = 0.0;
         double var202 = 0.0;
         double var250 = var42 * 0.22;
         double var286 = 0.006;
         double var26 = 0.0;
         int var28 = var10000;
         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, var140, var202, var250, var286, 5, var26, var28, var47);
         var1.c();
      }
   }
}
