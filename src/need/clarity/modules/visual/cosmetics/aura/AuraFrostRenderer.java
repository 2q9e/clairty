package need.clarity.modules.visual.cosmetics.aura;

public final class AuraFrostRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int a = 12907007;
   public static final int b = 4033791;
   public static final int c = 432;
   private static final int d = 9;
   private static final int e = 7;
   private static final int f = 20;
   private final AuraElementSettings g;

   public AuraFrostRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraElementSettings.a());
   }

   public AuraFrostRenderer(AuraElementSettings var1) {
      this.g = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var42;
      if (var1.d) {
         var42 = var1.c;
      } else {
         var42 = 0.0;
      }

      double var14 = var42;
      double var16 = 0.35 + 0.6 * this.g.d();
      double var18 = this.g.e();
      double[] var20 = var1.d();
      this.a(var1, var16);

      for (int var21 = 0; var21 < 9; var21++) {
         this.a(var1, var20, var16, var18, var21, var14);
      }

      for (int var72 = 0; var72 < 7; var72++) {
         this.b(var1, var20, var16, var18, var72, var14);
      }

      this.a(var1, var20, var16, var18, var14);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2) {
      int var14 = var1.b;
      int var15 = var1.a;
      double var5 = 0.02;
      double var7 = 0.1;
      double var21 = var2 * 1.2;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var24 = (var2x, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var14, var15, var4), 0.3 * Math.pow(1.0 - var4, 1.3)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var5, var7, var21, 28, var24);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, int var7, double var8) {
      double var28 = (Math.PI * 2) * (var7 + 0.4 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 19 + 1) - 0.5)) / 9.0;
      double var30 = var3 * (0.9 + 0.2 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 19 + 2));
      double var32 = var5 * (0.24 + 0.36 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 19 + 3));
      double var34 = 0.1 + 0.32 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 19 + 4);
      double var36 = 0.075 + 0.045 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 19 + 5);
      double var38 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var30 * Math.sin(var28), var32 * 0.5, var30 * Math.cos(var28), var1.a());
      if (!(var38 <= 0.03)) {
         int var40 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var1.b, 0.85), 0.78);
         int var41 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.35), 0.86);
         int var42 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.85), 0.94);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var10000 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
            (var2x, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var40, var41, Math.pow(var4, 0.8)), var38
         );
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var44 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
            (var2x, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var41, var42, var4), var38
         );
         var1.b();
         var1.a(var30 * Math.sin(var28), 0.0, var30 * Math.cos(var28));
         var1.b(var28);
         var1.c(var34);
         double var45 = var32 * 0.72;
         double var179 = 0.0;
         double var536 = Math.PI / 6;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var26 = var10000;
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var179, var45, var36, 6, var536, var26, false);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var1, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var45, 0.0), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var32, 0.0), var36, 6, var44
         );
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var47 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
            (var2x, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var40, var42, var4), var38
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var1,
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var36 * 1.7, 0.0, var36 * 0.4),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var36 * 3.0, var32 * 0.36, var36 * 1.5),
            var36 * 0.75,
            5,
            var47
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var1,
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var36 * 1.6, 0.0, -var36 * 0.5),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var36 * 2.6, var32 * 0.28, -var36 * 1.9),
            var36 * 0.65,
            5,
            var47
         );
         double var124;
         if (var1.d) {
            var124 = Math.pow(Math.max(0.0, Math.sin(var8 * 2.3 + var7 * 2.1)), 10.0);
         } else {
            byte var123;
            if (var7 % 3 == 0) {
               var123 = 1;
            } else {
               var123 = 0;
            }

            var124 = var123;
         }

         if (var124 > 0.05) {
            double var50 = 0.05 + 0.07 * var124;
            double var52 = var32 + 0.03;
            double var202 = 0.9 * var124;
            int var54 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(-1, var202), var38);
            int var55 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var1.a, 0.0);
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var52 - var50 * 1.9, 0.0),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var50 * 0.5, var52, 0.0),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var52 + var50 * 1.9, 0.0),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var50 * 0.5, var52, 0.0),
               var55,
               var54,
               var55,
               var54
            );
            var1.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var52 - var50 * 1.9, 0.0),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var52, var50 * 0.5),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var52 + var50 * 1.9, 0.0),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var52, -var50 * 0.5),
               var55,
               var54,
               var55,
               var54
            );
         }

         var1.c();
      }
   }

   private void b(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, int var7, double var8) {
      double var31 = 0.1 * (0.7 + 0.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 23 + 1));
      double var204;
      if (var1.d) {
         var204 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var8 * var31 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 23 + 2));
      } else {
         var204 = (var7 + 0.5) / 7.0;
      }

      double var37 = (var5 + 0.3) * (1.0 - var204) - 0.05;
      double var196;
      if (var7 % 2 == 0) {
         var196 = 1.0;
      } else {
         var196 = -1.0;
      }

      double var98 = (Math.PI * 2) * (var7 / 7.0 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 23 + 3) * 0.3);
      double var280;
      if (var1.d) {
         var280 = var8 * 0.12 * var196 * (0.6 + 0.8 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 23 + 4));
      } else {
         var280 = 0.0;
      }

      double var41 = var98 + var280;
      double var43 = var3 * (0.75 + 0.5 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 23 + 5));
      double var45 = var43 * Math.sin(var41);
      double var47 = var43 * Math.cos(var41);
      double var10000 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var204 / 0.12) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((1.0 - var204) / 0.15);
      double var123 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var45, var37, var47, var1.a());
      double var304 = var10000;
      double var51 = var123 * var304;
      if (!(var51 <= 0.03)) {
         double var53 = 0.17 + 0.09 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var7 * 23 + 6);
         int var55 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var1.a, 0.65), 0.92), var51
         );
         double var214 = 0.95;
         int var56 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(-1, var214), var51);
         var1.b();
         var1.a(var45, var37, var47);
         double var249;
         if (var1.d) {
            var249 = var8 * 1.3 * var196 + var7;
         } else {
            var249 = var7;
         }

         var1.b(var249);
         double var247;
         if (var1.d) {
            var247 = 0.55 * Math.sin(var8 * 0.9 + var7 * 1.7) + 0.4;
         } else {
            var247 = 0.5;
         }

         var1.c(var247);
         double var57 = 0.026;

         for (int var59 = 0; var59 < 6; var59++) {
            double var60 = var59 * Math.PI / 3.0;
            double var62 = Math.cos(var60);
            double var64 = Math.sin(var60);
            need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
               var1, var62 * var53 * 0.12, var64 * var53 * 0.12, var62 * var53, var64 * var53, var57, 0.0, var55, var56
            );
            double var66 = var62 * var53 * 0.58;
            double var68 = var64 * var53 * 0.58;
            double var70 = var53 * 0.32;

            for (byte var72 = -1; var72 <= 1; var72 += 2) {
               double var73 = var60 + var72 * 0.6;
               need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(
                  var1, var66, var68, var66 + Math.cos(var73) * var70, var68 + Math.sin(var73) * var70, var57 * 0.8, 0.0, var55, var56
               );
            }
         }

         double var10003 = var53 * 0.17;
         double var24 = 0.0;
         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var1, 0.0, 0.0, var10003, 0.002, 6, var24, var56, var55);
         var1.c();
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double[] var2, double var3, double var5, double var7) {
      for (int var23 = 0; var23 < 20; var23++) {
         double var24 = 0.06 + 0.06 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var23 * 29 + 1);
         double var135;
         if (var1.d) {
            var135 = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var7 * var24 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var23 * 29 + 2));
         } else {
            var135 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var23 * 29 + 2);
         }

         double var62 = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var23 * 29 + 3);
         double var237;
         if (var1.d) {
            var237 = var7 * 0.08;
         } else {
            var237 = 0.0;
         }

         double var28 = var62 + var237;
         double var30 = var3 * (0.35 + 0.95 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var23 * 29 + 4));
         double var72 = var30 * Math.cos(var28);
         double var186;
         if (var1.d) {
            var186 = 0.05 * Math.sin(var7 * 0.8 + var23);
         } else {
            var186 = 0.0;
         }

         double var32 = var72 + var186;
         double var34 = var30 * Math.sin(var28);
         double var36 = (var5 + 0.3) * (1.0 - var135);
         double var10000 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var135 / 0.1) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((1.0 - var135) / 0.12);
         double var94 = 0.9;
         double var208 = var10000;
         double var40 = var94 * var208 * need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(var2, var32, var36, var34, var1.a());
         double var137;
         if (var1.d) {
            var137 = var7 * (1.5 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var23 * 29 + 5) * 2.0) + var23;
         } else {
            var137 = var23;
         }

         double var353 = var40 * (0.25 + 0.75 * Math.abs(Math.sin(var137)));
         if (!(var353 < 0.04)) {
            double var44 = 0.018 + 0.014 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var23 * 29 + 6);
            var1.b();
            var1.a(var32, var36, var34);
            var1.b(var137);
            var1.c(var137 * 0.7 + var23);
            int var150 = var1.a;
            double var223 = 0.4;
            int var355 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(-1, var150, var223), var353);
            double[] var155 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var44, 0.0, 0.0);
            double[] var227 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, var44 * 0.6);
            double[] var257 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-var44, 0.0, 0.0);
            double[] var293 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, -var44 * 0.6);
            int var314 = var355;
            var1.a(var155, var227, var257, var293, var314);
            var1.c();
         }
      }
   }
}
