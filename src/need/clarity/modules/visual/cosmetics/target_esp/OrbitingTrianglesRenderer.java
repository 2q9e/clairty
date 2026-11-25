package need.clarity.modules.visual.cosmetics.target_esp;

public final class OrbitingTrianglesRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final int a = 5;
   private static final int b = 6;
   private static final double c = 0.13;
   private static final double d = Math.sqrt(3.0);
   private final TargetEffectSettings e;

   public OrbitingTrianglesRenderer() {
      this(TargetEffectSettings.a());
   }

   public OrbitingTrianglesRenderer(TargetEffectSettings var1) {
      this.e = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var65;
      if (var1.d) {
         var65 = var1.c;
      } else {
         var65 = 0.0;
      }

      double var22 = var65;
      double var24 = this.e.e();
      double var26 = this.e.f();
      double var28 = 1.0 - var24;
      double var30 = this.e.d();
      double var32 = (Math.PI * 2) * this.e.k() * 0.6 - var28 * 2.4 * var30;
      double var34 = TargetEffectMath.a(0.42 * var26, 0.22, 1.4);
      double var36 = this.e.b() + 0.26 * var26 + var28 * 1.2 * var26;
      double var38 = this.e.c() * 0.82;
      double[] var40 = var1.d();
      double var41 = var1.a();

      for (int var43 = 0; var43 < 5; var43++) {
         double var44 = (var43 + 0.5) / 5.0;
         double var131 = (var44 - 0.5) * 2.0 * var38;
         double var299;
         if (var1.d) {
            var299 = 0.05 * var26 * Math.sin(var22 * 1.5 + var43 * 1.7);
         } else {
            var299 = 0.0;
         }

         double var46 = var131 + var299;
         double var297;
         if (var1.d) {
            var297 = 0.04 * var26 * Math.sin(var22 * 1.1 + var43 * 2.3);
         } else {
            var297 = 0.0;
         }

         double var48 = var36 + var297;
         double var50 = var32 + (Math.PI * 2) * var43 / 5.0;
         double var52 = (Math.PI * 2) * this.e.k() * 1.8 + var43 * 1.3;
         int var54 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.a, var1.b, var44);

         for (byte var55 = 6; var55 >= 0; var55 += -1) {
            double var56 = var50 - var55 * 0.13 * var30;
            double var58 = var48 * Math.cos(var56);
            double var60 = var48 * Math.sin(var56);
            double var62 = var24 * TargetEffectMath.a(var40, var58, var46, var60, var41);
            if (!(var62 < 0.01)) {
               var1.b();
               var1.a(var58, var46, var60);
               var1.b((Math.PI / 2) - var56 + var52);
               var1.c(0.42);
               if (var55 == 0) {
                  this.a(var1, var34, var54, var44, var62, var43);
               } else {
                  a(var1, var34 * (1.0 - 0.09 * var55), var54, 0.3 * (1.0 - var55 / 7.0) * var62);
               }

               var1.c();
            }
         }
      }
   }

   private static double[][] a(double var0, double var2) {
      double var16 = var0 / d;
      double var18 = var0 / (2.0 * d);
      double[][] var27 = new double[3][];
      double[] var35 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var2 * var16, 0.0);
      var27[0] = var35;
      double[] var40 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-0.5 * var0, -var2 * var18, 0.0);
      var27[1] = var40;
      double[] var45 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.5 * var0, -var2 * var18, 0.0);
      var27[2] = var45;
      return var27;
   }

   private static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, int var3, double var4) {
      double[][] var18 = a(var1, 1.0);
      double[] var19 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0);
      int var20 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var3, var4);
      int var21 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var3, var4 * 0.2);

      for (int var22 = 0; var22 < 3; var22++) {
         var0.a(var19, var18[var22], var18[(var22 + 1) % 3], var21, var20, var20);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, int var4, double var5, double var7, int var9) {
      double[][] var24 = a(var2, 1.0);
      double[] var25 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0);
      double[] var137 = new double[3];
      double var17 = 0.0;
      var137[0] = var17;
      double var221 = 0.0;
      var137[1] = var221;
      double var223 = 1.0;
      var137[2] = var223;
      double var26 = Math.pow(var1.a(var25, var137), 3.0);
      double var28 = 0.75 + 0.25 * TargetEffectMath.a(var1, 2.4, var9 * 1.9) + 0.35 * var26;
      int var30 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var4, 0.35 * var26), Math.min(1.0, 0.4 * var28) * var7);
      int var31 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var4, 0.04 * var7);

      for (int var32 = 0; var32 < 3; var32++) {
         var1.a(var25, var24[var32], var24[(var32 + 1) % 3], var31, var30, var30);
      }

      double var256 = 0.0105 * this.e.f();
      int var33 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var4, 0.3 + 0.45 * var26), Math.min(1.0, 0.92 * var28) * var7
      );
      int var34 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var4, var1.b, 0.35), Math.min(1.0, 0.78 * var28) * var7);

      for (int var35 = 0; var35 < 3; var35++) {
         int var259 = (var35 + 1) % 3;
         double[] var132 = var24[var35];
         double[] var163 = var24[var259];
         int var243;
         if (var35 == 0) {
            var243 = var33;
         } else {
            var243 = var34;
         }

         int var248;
         if (var259 == 0) {
            var248 = var33;
         } else {
            var248 = var34;
         }

         TargetEffectMath.a(var1, var132, var163, var256, var243, var248, false);
      }

      double[][] var258 = a(var2 * 0.44, -1.0);
      int var36 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var4, 0.65), Math.min(1.0, 0.85 * var28) * var7);
      var1.a(
         var258[0], var258[1], var258[2], var36, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var36, 0.8), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var36, 0.8)
      );
   }
}
