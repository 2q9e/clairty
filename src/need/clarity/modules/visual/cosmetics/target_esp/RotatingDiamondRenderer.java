package need.clarity.modules.visual.cosmetics.target_esp;

public final class RotatingDiamondRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final int a = 6;
   private final TargetEffectSettings b;

   public RotatingDiamondRenderer() {
      this(TargetEffectSettings.a());
   }

   public RotatingDiamondRenderer(TargetEffectSettings var1) {
      this.b = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var44;
      if (var1.d) {
         var44 = var1.c;
      } else {
         var44 = 0.0;
      }

      double var23 = this.b.e();
      double var25 = this.b.f();
      double var27 = 0.16 * var25;
      double var29 = 0.3 * var25;
      double var31 = 0.4 * var25;
      double var117;
      if (var1.d) {
         var117 = 0.045 * var25 * Math.sin(var44 * 2.1);
      } else {
         var117 = 0.0;
      }

      double var76 = this.b.c() + 0.12 * var25 + var31;
      double var37 = var76 + var117 + (1.0 - var23) * 0.9 * var25;
      double var39 = (Math.PI * 2) * this.b.k();
      var1.b();
      var1.a(0.0, var37, 0.0);
      double var121;
      if (var1.d) {
         var121 = 0.1 * Math.sin(var44 * 1.4);
      } else {
         var121 = 0.0;
      }

      var1.d(var121);
      this.a(var1, var25, var27, var31, var37, var23);
      var1.b();
      var1.b(var39);
      this.a(var1, var27, var29, var31, var23);
      var1.c();
      var1.b();
      var1.b(-var39 * 1.7 + 0.5);
      this.b(var1, var27 * 0.46, var29 * 0.5, var31 * 0.5, var23);
      var1.c();
      this.a(var1, var44, var25, var27, var29, var31, var23);
      var1.c();
   }

   private static double[][] a(double var0, double var2) {
      double[][] var13 = new double[6][];

      for (int var14 = 0; var14 < 6; var14++) {
         double var15 = var2 + (Math.PI * 2) * var14 / 6.0;
         var13[var14] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0 * Math.cos(var15), 0.0, var0 * Math.sin(var15));
      }

      return var13;
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6, double var8) {
      double[][] var28 = a(var2, 0.0);
      double[] var29 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var4, 0.0);
      double[] var30 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -var6, 0.0);
      int var31 = var1.a;
      int var32 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.b, var1.a, 0.3);

      for (int var33 = 0; var33 < 6; var33++) {
         int var185 = (var33 + 1) % 6;
         this.a(var1, var28[var33], var28[var185], var29, var31, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var31, 0.55), var33, var8, false);
         this.a(var1, var28[var185], var28[var33], var30, var32, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var32, 0.5), var33, var8, true);
      }

      int var184 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.75), 0.92 * var8);
      int var34 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var32, 0.65), 0.85 * var8);
      double var35 = 0.0065 * this.b.f();

      for (int var37 = 0; var37 < 6; var37++) {
         int var38 = (var37 + 1) % 6;
         TargetEffectMath.a(var1, var28[var37], var29, var35, var184, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var184, 0.98 * var8), false);
         TargetEffectMath.a(var1, var28[var37], var30, var35, var34, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var34, 0.98 * var8), false);
         TargetEffectMath.a(var1, var28[var37], var28[var38], var35 * 1.2, var184, var184, false);
      }
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double[] var3, double[] var4, int var5, int var6, int var7, double var8, boolean var10
   ) {
      double[] var10000 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
         (var2[0] + var3[0] + var4[0]) / 3.0, (var2[1] + var3[1] + var4[1]) / 3.0, (var2[2] + var3[2] + var4[2]) / 3.0
      );
      double[] var20 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var3, var2), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var4, var2)
      );
      double[] var71 = var10000;
      double var21 = Math.pow(var1.a(var71, var20), 6.0);
      double var47 = 0.68;
      double var105 = 0.3;
      int var152 = var7 * 5;
      byte var172;
      if (var10) {
         var172 = 2;
      } else {
         var172 = 0;
      }

      double var155 = (var152 + var172) % 6;
      double var109 = var105 * var155 / 5.0;
      double var183 = var47 + var109;
      int var52 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var5, var6, 0.15);
      double var73 = var183;
      int var182 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var52, var73), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var5, 0.85), 0.55 * var21
      );
      double var26 = (0.7 + 0.22 * var21) * var8;
      int var28 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var182, var26);
      int var180 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var182, var6, 0.65), Math.min(1.0, var26 + 0.12));
      var1.a(var2, var3, var4, var28, var28, var180);
   }

   private void b(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6, double var8) {
      double[][] var25 = new double[4][];

      for (int var26 = 0; var26 < 4; var26++) {
         double var158 = (Math.PI * 2) * var26 / 4.0;
         var25[var26] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var2 * Math.cos(var158), 0.0, var2 * Math.sin(var158));
      }

      double[] var157 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var4, 0.0);
      double[] var27 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -var6, 0.0);
      int var28 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.85), 0.95 * var8);
      int var29 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.b, 0.75), 0.9 * var8);

      for (int var30 = 0; var30 < 4; var30++) {
         int var31 = var30 + 1 & 3;
         double var56 = 0.75;
         double var93 = 0.25;
         double var133;
         if ((var30 & 1) == 0) {
            var133 = 1.0;
         } else {
            var133 = 0.6;
         }

         double var95 = var93 * var133;
         double var32 = var56 + var95;
         var1.a(
            var25[var30],
            var25[var31],
            var157,
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var28, var32),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var28, var32),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var28, 0.4)
         );
         var1.a(
            var25[var31],
            var25[var30],
            var27,
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var29, var32),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var29, var32),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var29, 0.4)
         );
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6, double var8, double var10) {
      double var29 = -var6;
      double var31 = -(var8 - this.b.c()) + 0.02;
      if (!(var31 > var29 - 0.05)) {
         int var33 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.4), 0.3 * var10);
         int var34 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var1.b, 0.0);
         double var35 = var4 * 0.1;
         double var37 = var4 * 0.95;
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var35, var29, 0.0),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var35, var29, 0.0),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var37, var31, 0.0),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var37, var31, 0.0),
            var33,
            var33,
            var34,
            var34
         );
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var29, -var35),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var29, var35),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var31, var37),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var31, -var37),
            var33,
            var33,
            var34,
            var34
         );
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6, double var8, double var10, double var12) {
      for (int var31 = 0; var31 < 4; var31++) {
         double var46 = Math.PI * 2;
         double var107 = var31 / 4.0;
         double var170 = 0.11;
         double var259;
         if (var1.d) {
            var259 = var2;
         } else {
            var259 = 0.0;
         }

         double var174 = var170 * var259 * this.b.d();
         double var109 = var107 + var174;
         double var32 = var46 * var109 + var31 * 0.7;
         double var34 = var6 * 2.15;
         double var58;
         if (var31 % 2 == 0) {
            var58 = 0.55;
         } else {
            var58 = -0.45;
         }

         double var148;
         if (var31 % 2 == 0) {
            var148 = var8;
         } else {
            var148 = var10;
         }

         double var60 = var58 * var148;
         double var146;
         if (var1.d) {
            var146 = 0.05 * var4 * Math.sin(var2 * 1.7 + var31 * 1.9);
         } else {
            var146 = 0.0;
         }

         double var36 = var60 + var146;
         double var38 = 0.032 * var4 * (0.7 + 0.5 * TargetEffectMath.a(var1, 3.1, var31 * 1.7));
         double var40 = var34 * Math.cos(var32);
         double var42 = var34 * Math.sin(var32);
         int var81;
         if (var31 % 2 == 0) {
            var81 = var1.a;
         } else {
            var81 = var1.b;
         }

         double var89 = 0.7;
         int var44 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var81, var89), (0.55 + 0.4 * TargetEffectMath.a(var1, 3.1, var31 * 1.7)) * var12
         );
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var40 - var38, var36, var42),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var40, var36 + var38 * 1.5, var42),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var40 + var38, var36, var42),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var40, var36 - var38 * 1.5, var42),
            var44
         );
         var1.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var40, var36, var42 - var38),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var40, var36 + var38 * 1.5, var42),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var40, var36, var42 + var38),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var40, var36 - var38 * 1.5, var42),
            var44
         );
      }
   }
}
