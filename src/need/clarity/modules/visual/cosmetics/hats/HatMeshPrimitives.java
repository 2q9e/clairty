package need.clarity.modules.visual.cosmetics.hats;

final class HatMeshPrimitives {
   private static final double a = Math.PI * 2;

   private HatMeshPrimitives() {
   }

   static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, double var5, double var7, int var9, int var10, int var11, double var12) {
      double var92;
      if (var0.d) {
         var92 = var0.c;
      } else {
         var92 = 0.0;
      }

      double var29 = var92;
      double[] var31 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, var5, 0.0);
      double[] var32 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, -var7, 0.0);

      for (int var33 = 0; var33 < var9; var33++) {
         double var34 = (double)var33 / var9 * (Math.PI * 2);
         double var36 = (double)(var33 + 1) / var9 * (Math.PI * 2);
         double[] var38 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1 * Math.cos(var34), 0.0, var3 * Math.sin(var34));
         double[] var39 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1 * Math.cos(var36), 0.0, var3 * Math.sin(var36));

         for (int var40 = 0; var40 < 2; var40++) {
            double[] var82;
            if (var40 == 0) {
               var82 = var31;
            } else {
               var82 = var32;
            }

            double[] var10000 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var39, var38), need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var82, var38)
            );
            double[] var87 = new double[3];
            double var139 = (var38[0] + var39[0] + var82[0]) / 3.0;
            var87[0] = var139;
            double var148 = (var38[1] + var39[1] + var82[1]) / 3.0;
            var87[1] = var148;
            double var157 = (var38[2] + var39[2] + var82[2]) / 3.0;
            var87[2] = var157;
            double[] var131 = var10000;
            int var225 = var33 + var40 * var9;
            int var44 = a(var0, var87, var131, var10, var11, var29, var12, var225);
            int var176 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var44, 0.88);
            int var205 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var44, 0.88);
            double var223;
            if (var40 == 0) {
               var223 = 1.18;
            } else {
               var223 = 1.04;
            }

            int var221 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var44, var223);
            var0.a(var38, var39, var82, var176, var205, var221);
         }
      }
   }

   static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, double var5, int var7, int var8, int var9, double var10) {
      a(var0, var1, var1, var3, var5, var7, var8, var9, var10);
   }

   private static int a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double[] var1, double[] var2, int var3, int var4, double var5, double var7, int var9) {
      double var27 = var0.a(var1, var2);
      double var10000 = 0.5 + 0.65 * var27;
      double var31 = (1.0 - var27) * (1.0 - var27);
      double var63 = var10000;
      int var33 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var3, var63), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var4, 0.35), 0.5 * var31
      );
      double var71 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var27 - 0.45) / 0.4) * (0.35 + 0.65 * (0.5 + 0.5 * Math.sin(var5 * 3.1 + var7 + var9 * 2.1))) * 0.85
      );
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var33, var71);
   }

   static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double[] var1, double var2, int var4, double var5) {
      if (!(var5 < 0.04)) {
         double[] var32 = new double[3];
         double var11 = 1.0;
         var32[0] = var11;
         double var116 = 0.0;
         var32[1] = var116;
         double var118 = 0.0;
         var32[2] = var118;
         double[] var21 = var32;
         double[] var34 = new double[3];
         double var120 = 0.0;
         var34[0] = var120;
         double var122 = 1.0;
         var34[1] = var122;
         double var124 = 0.0;
         var34[2] = var124;
         double[] var22 = var34;
         double[] var23 = var0.d();
         if (var23 != null) {
            double[] var24 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var23, var1));
            double[] var71;
            if (Math.abs(var24[1]) > 0.95) {
               var71 = new double[3];
               double var145 = 1.0;
               var71[0] = var145;
               double var147 = 0.0;
               var71[1] = var147;
               double var149 = 0.0;
               var71[2] = var149;
            } else {
               var71 = new double[3];
               double var126 = 0.0;
               var71[0] = var126;
               double var128 = 1.0;
               var71[1] = var128;
               double var130 = 0.0;
               var71[2] = var130;
            }

            var21 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var71, var24));
            var22 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var24, var21);
            var1 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var24[0] * var2 * 0.2, var24[1] * var2 * 0.2, var24[2] * var2 * 0.2);
         }

         double var182 = var2 * (0.35 + 0.65 * var5);
         double var26 = var182 * 0.13;
         int var28 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var4, 0.85), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var5)
         );
         int var29 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var4, 0.0);
         a(var0, var1, var21, var22, var182, var26, var28, var29);
         a(var0, var1, var22, var21, var182 * 0.8, var26, var28, var29);
      }
   }

   private static void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double[] var1, double[] var2, double[] var3, double var4, double var6, int var8, int var9
   ) {
      var0.a(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var2[0] * var4, var2[1] * var4, var2[2] * var4),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var3[0] * var6, var3[1] * var6, var3[2] * var6),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, -var2[0] * var4, -var2[1] * var4, -var2[2] * var4),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, -var3[0] * var6, -var3[1] * var6, -var3[2] * var6),
         var9,
         var8,
         var9,
         var8
      );
   }

   static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double[] var1, double var2, int var4) {
      if (need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var4) >= 6 && !(var2 <= 0.0)) {
         double[] var35 = new double[3];
         double var9 = 1.0;
         var35[0] = var9;
         double var92 = 0.0;
         var35[1] = var92;
         double var94 = 0.0;
         var35[2] = var94;
         double[] var25 = var35;
         double[] var37 = new double[3];
         double var96 = 0.0;
         var37[0] = var96;
         double var98 = 1.0;
         var37[1] = var98;
         double var100 = 0.0;
         var37[2] = var100;
         double[] var26 = var37;
         double[] var27 = var0.d();
         if (var27 != null) {
            double[] var28 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var27, var1));
            double[] var62;
            if (Math.abs(var28[1]) > 0.95) {
               var62 = new double[3];
               double var116 = 1.0;
               var62[0] = var116;
               double var118 = 0.0;
               var62[1] = var118;
               double var120 = 0.0;
               var62[2] = var120;
            } else {
               var62 = new double[3];
               double var102 = 0.0;
               var62[0] = var102;
               double var104 = 1.0;
               var62[1] = var104;
               double var106 = 0.0;
               var62[2] = var106;
            }

            var25 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var62, var28));
            var26 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(var28, var25);
         }

         double var208 = var2 * 1.35;
         var0.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var26[0] * var208, var26[1] * var208, var26[2] * var208),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var25[0] * var2, var25[1] * var2, var25[2] * var2),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, -var26[0] * var208, -var26[1] * var208, -var26[2] * var208),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, -var25[0] * var2, -var25[1] * var2, -var25[2] * var2),
            var4
         );
      }
   }

   static double a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3) {
      double var16;
      if (var0.d) {
         var16 = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(var0.c, var1, var3, 0.16);
      } else {
         var16 = 0.0;
      }

      return var16;
   }

   static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, double var5, double var7, int var9) {
      int var0x = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var9, 0.62);
      int var1x = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var9, 0.93);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var33 = (var2, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var0x, var1x, var4);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, var1, var3, var5, var7, 5, 3, var33);
   }

   static int a(int var0, double var1, double var3, double var5, double var7) {
      double var21 = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(var1 - var5 * var7 + 0.5) - 0.5;
      double var23 = Math.exp(-(var21 / 0.09) * (var21 / 0.09));
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var0, 0.74 + 0.3 * var3), 0.42 * var23);
   }

   static double[] a(double var0, double var2, double var4) {
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0 * Math.cos(var2), var4, var0 * Math.sin(var2));
   }

   static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, double var5) {
      double[] var17 = a(var1, var3, var5);
      var0.b();
      var0.a(var17[0], var17[1], var17[2]);
      var0.b((Math.PI / 2) - var3);
      var0.c(Math.PI / 2);
   }
}
