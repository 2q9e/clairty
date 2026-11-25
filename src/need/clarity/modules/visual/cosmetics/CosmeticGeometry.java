package need.clarity.modules.visual.cosmetics;

import java.util.function.DoubleUnaryOperator;

public final class CosmeticGeometry {
   private static final double a = Math.PI * 2;

   private CosmeticGeometry() {
   }

   public static CosmeticColorSampler a(int var0) {
      return (var1, var3) -> var0;
   }

   public static CosmeticColorSampler a(int var0, int var1) {
      return (var2, var4) -> CosmeticColorUtils.a(var0, var1, var4);
   }

   public static CosmeticColorSampler b(int var0, int var1) {
      return (var2, var4) -> CosmeticColorUtils.a(var0, var1, 1.0 - Math.abs(2.0 * var2 - 1.0));
   }

   public static double[] a(double var0, double var2, double var4) {
      return new double[]{var0, var2, var4};
   }

   public static double[] a(double[] var0, double[] var1, double var2) {
      double[] var12 = new double[3];
      double var17 = var0[0] + (var1[0] - var0[0]) * var2;
      var12[0] = var17;
      double var22 = var0[1] + (var1[1] - var0[1]) * var2;
      var12[1] = var22;
      double var27 = var0[2] + (var1[2] - var0[2]) * var2;
      var12[2] = var27;
      return var12;
   }

   public static double[] a(double[] var0, double var1, double var3, double var5) {
      double[] var13 = new double[3];
      double var18 = var0[0] + var1;
      var13[0] = var18;
      double var23 = var0[1] + var3;
      var13[1] = var23;
      double var28 = var0[2] + var5;
      var13[2] = var28;
      return var13;
   }

   public static double[] a(double[] var0, double[] var1, double[] var2, double var3) {
      double var17 = 1.0 - var3;
      double[] var22 = new double[3];
      double var32 = var17 * var17 * var0[0] + 2.0 * var17 * var3 * var1[0] + var3 * var3 * var2[0];
      var22[0] = var32;
      double var42 = var17 * var17 * var0[1] + 2.0 * var17 * var3 * var1[1] + var3 * var3 * var2[1];
      var22[1] = var42;
      double var52 = var17 * var17 * var0[2] + 2.0 * var17 * var3 * var1[2] + var3 * var3 * var2[2];
      var22[2] = var52;
      return var22;
   }

   public static double a(double var0) {
      double var24 = CosmeticColorUtils.a(var0);
      return var24 * var24 * (3.0 - 2.0 * var24);
   }

   public static double b(int var0) {
      long var5 = var0 * -7046029254386353131L;
      long var48 = (var5 ^ var5 >>> 29) * -4658895280553007687L;
      return ((var48 ^ var48 >>> 32) & 16777215L) / 1.6777216E7;
   }

   public static double[] a(double[] var0, double[] var1) {
      double[] var8 = new double[3];
      double var13 = var0[0] - var1[0];
      var8[0] = var13;
      double var18 = var0[1] - var1[1];
      var8[1] = var18;
      double var23 = var0[2] - var1[2];
      var8[2] = var23;
      return var8;
   }

   public static double b(double[] var0, double[] var1) {
      return var0[0] * var1[0] + var0[1] * var1[1] + var0[2] * var1[2];
   }

   public static double[] c(double[] var0, double[] var1) {
      double[] var10 = new double[3];
      double var17 = var0[1] * var1[2] - var0[2] * var1[1];
      var10[0] = var17;
      double var24 = var0[2] * var1[0] - var0[0] * var1[2];
      var10[1] = var24;
      double var31 = var0[0] * var1[1] - var0[1] * var1[0];
      var10[2] = var31;
      return var10;
   }

   public static double[] a(double[] var0) {
      double var9 = Math.sqrt(b(var0, var0));
      double[] var19;
      if (var9 < 1.0E-12) {
         var19 = new double[3];
         double var41 = 0.0;
         var19[0] = var41;
         double var43 = 1.0;
         var19[1] = var43;
         double var45 = 0.0;
         var19[2] = var45;
      } else {
         var19 = new double[3];
         double var29 = var0[0] / var9;
         var19[0] = var29;
         double var34 = var0[1] / var9;
         var19[1] = var34;
         double var39 = var0[2] / var9;
         var19[2] = var39;
      }

      return var19;
   }

   private static double[] a(double[] var0, double[] var1, double var2, double[] var4, double var5) {
      double[] var15 = new double[3];
      double var22 = var0[0] + var1[0] * var2 + var4[0] * var5;
      var15[0] = var22;
      double var29 = var0[1] + var1[1] * var2 + var4[1] * var5;
      var15[1] = var29;
      double var36 = var0[2] + var1[2] * var2 + var4[2] * var5;
      var15[2] = var36;
      return var15;
   }

   private static double[][] b(double[] var0) {
      double[] var22;
      if (Math.abs(var0[1]) < 0.9) {
         var22 = new double[3];
         double var5 = 0.0;
         var22[0] = var5;
         double var32 = 1.0;
         var22[1] = var32;
         double var34 = 0.0;
         var22[2] = var34;
      } else {
         var22 = new double[3];
         double var39 = 1.0;
         var22[0] = var39;
         double var41 = 0.0;
         var22[1] = var41;
         double var43 = 0.0;
         var22[2] = var43;
      }

      double[] var9 = a(c(var0, var22));
      double[][] var20 = new double[][]{var9, null};
      double[] var38 = c(var0, var9);
      var20[1] = var38;
      return var20;
   }

   public static void a(CosmeticRenderContext var0, double var1, double var3, double var5, int var7, CosmeticColorSampler var8) {
      for (int var30 = 0; var30 < var7; var30++) {
         double var31 = (double)var30 / var7;
         double var33 = (double)(var30 + 1) / var7;
         double var35 = var31 * (Math.PI * 2);
         double var37 = var33 * (Math.PI * 2);
         double var39 = Math.cos(var35);
         double var41 = Math.sin(var35);
         double var43 = Math.cos(var37);
         double var45 = Math.sin(var37);
         var0.a(
            a(var3 * var39, var1, var3 * var41),
            a(var5 * var39, var1, var5 * var41),
            a(var5 * var43, var1, var5 * var45),
            a(var3 * var43, var1, var3 * var45),
            var8.at(var31, 0.0),
            var8.at(var31, 1.0),
            var8.at(var33, 1.0),
            var8.at(var33, 0.0)
         );
      }
   }

   public static void a(CosmeticRenderContext var0, double var1, double var3, int var5, CosmeticColorSampler var6) {
      double[] var30 = a(0.0, var1, 0.0);

      for (int var31 = 0; var31 < var5; var31++) {
         double var32 = (double)var31 / var5;
         double var34 = (double)(var31 + 1) / var5;
         var0.a(
            var30,
            a(var3 * Math.cos(var32 * (Math.PI * 2)), var1, var3 * Math.sin(var32 * (Math.PI * 2))),
            a(var3 * Math.cos(var34 * (Math.PI * 2)), var1, var3 * Math.sin(var34 * (Math.PI * 2))),
            var6.at(var32, 0.0),
            var6.at(var32, 1.0),
            var6.at(var34, 1.0)
         );
      }
   }

   public static void a(CosmeticRenderContext var0, double var1, int var3, double var4, double var6, double var8, CosmeticColorSampler var10) {
      int var32 = var3 * 2;
      double[] var33 = a(0.0, var1, 0.0);

      for (int var34 = 0; var34 < var32; var34++) {
         double var35 = var8 + Math.PI * var34 / var3;
         double var37 = var8 + Math.PI * (var34 + 1) / var3;
         double var65;
         if (var34 % 2 == 0) {
            var65 = var4;
         } else {
            var65 = var6;
         }

         double var62;
         if ((var34 + 1) % 2 == 0) {
            var62 = var4;
         } else {
            var62 = var6;
         }

         var0.a(
            var33,
            a(var65 * Math.cos(var35), var1, var65 * Math.sin(var35)),
            a(var62 * Math.cos(var37), var1, var62 * Math.sin(var37)),
            var10.at((double)var34 / var32, 0.0),
            var10.at((double)var34 / var32, var65 / var4),
            var10.at((double)(var34 + 1) / var32, var62 / var4)
         );
      }
   }

   public static void a(CosmeticRenderContext var0, double var1, double var3, double var5, int var7, CosmeticColorSampler var8, boolean var9) {
      double[] var28 = a(0.0, var1 + var5, 0.0);
      double[] var29 = a(0.0, var1, 0.0);

      for (int var30 = 0; var30 < var7; var30++) {
         double var31 = (double)var30 / var7;
         double var33 = (double)(var30 + 1) / var7;
         double var35 = (var31 + var33) * 0.5;
         double[] var37 = a(var3 * Math.cos(var31 * (Math.PI * 2)), var1, var3 * Math.sin(var31 * (Math.PI * 2)));
         double[] var38 = a(var3 * Math.cos(var33 * (Math.PI * 2)), var1, var3 * Math.sin(var33 * (Math.PI * 2)));
         var0.a(var37, var38, var28, var8.at(var31, 0.0), var8.at(var33, 0.0), var8.at(var35, 1.0));
         if (var9) {
            var0.a(var29, var38, var37, var8.at(var35, 0.0), var8.at(var33, 0.0), var8.at(var31, 0.0));
         }
      }
   }

   public static void a(CosmeticRenderContext var0, double var1, double var3, double var5, double var7, int var9, CosmeticColorSampler var10, boolean var11, boolean var12) {
      for (int var34 = 0; var34 < var9; var34++) {
         double var35 = (double)var34 / var9;
         double var37 = (double)(var34 + 1) / var9;
         double var39 = (var35 + var37) * 0.5;
         double var41 = Math.cos(var35 * (Math.PI * 2));
         double var43 = Math.sin(var35 * (Math.PI * 2));
         double var45 = Math.cos(var37 * (Math.PI * 2));
         double var47 = Math.sin(var37 * (Math.PI * 2));
         var0.a(
            a(var5 * var41, var1, var5 * var43),
            a(var5 * var45, var1, var5 * var47),
            a(var7 * var45, var3, var7 * var47),
            a(var7 * var41, var3, var7 * var43),
            var10.at(var35, 0.0),
            var10.at(var37, 0.0),
            var10.at(var37, 1.0),
            var10.at(var35, 1.0)
         );
         if (var11 && var5 > 1.0E-9) {
            var0.a(
               a(0.0, var1, 0.0),
               a(var5 * var45, var1, var5 * var47),
               a(var5 * var41, var1, var5 * var43),
               var10.at(var39, 0.0),
               var10.at(var37, 0.0),
               var10.at(var35, 0.0)
            );
         }

         if (var12 && var7 > 1.0E-9) {
            var0.a(
               a(0.0, var3, 0.0),
               a(var7 * var41, var3, var7 * var43),
               a(var7 * var45, var3, var7 * var47),
               var10.at(var39, 1.0),
               var10.at(var35, 1.0),
               var10.at(var37, 1.0)
            );
         }
      }
   }

   public static void a(CosmeticRenderContext var0, double var1, double var3, double var5, int var7, int var8, CosmeticColorSampler var9) {
      for (int var31 = 0; var31 < var7; var31++) {
         double var32 = (double)var31 / var7;
         double var34 = (double)(var31 + 1) / var7;
         double var36 = Math.cos(var32 * (Math.PI * 2));
         double var38 = Math.sin(var32 * (Math.PI * 2));
         double var40 = Math.cos(var34 * (Math.PI * 2));
         double var42 = Math.sin(var34 * (Math.PI * 2));

         for (int var44 = 0; var44 < var8; var44++) {
            double var45 = (double)var44 / var8;
            double var47 = (double)(var44 + 1) / var8;
            double var49 = var3 + var5 * Math.cos(var45 * (Math.PI * 2));
            double var51 = var1 + var5 * Math.sin(var45 * (Math.PI * 2));
            double var53 = var3 + var5 * Math.cos(var47 * (Math.PI * 2));
            double var55 = var1 + var5 * Math.sin(var47 * (Math.PI * 2));
            var0.a(
               a(var49 * var36, var51, var49 * var38),
               a(var49 * var40, var51, var49 * var42),
               a(var53 * var40, var55, var53 * var42),
               a(var53 * var36, var55, var53 * var38),
               var9.at(var32, var45),
               var9.at(var34, var45),
               var9.at(var34, var47),
               var9.at(var32, var47)
            );
         }
      }
   }

   public static void a(CosmeticRenderContext var0, double var1, double var3, double var5, double var7, int var9, int var10, CosmeticColorSampler var11) {
      a(var0, var1, var3, var5, var7, var7, var7, var9, var10, var11);
   }

   public static void a(CosmeticRenderContext var0, double var1, double var3, double var5, double var7, double var9, double var11, int var13, int var14, CosmeticColorSampler var15) {
      for (int var39 = 0; var39 < var14; var39++) {
         double var40 = (double)var39 / var14;
         double var42 = (double)(var39 + 1) / var14;
         double var44 = (-Math.PI / 2) + Math.PI * var40;
         double var46 = (-Math.PI / 2) + Math.PI * var42;
         double var48 = Math.cos(var44);
         double var50 = Math.sin(var44);
         double var52 = Math.cos(var46);
         double var54 = Math.sin(var46);

         for (int var56 = 0; var56 < var13; var56++) {
            double var57 = (double)var56 / var13;
            double var59 = (double)(var56 + 1) / var13;
            double var61 = Math.cos(var57 * (Math.PI * 2));
            double var63 = Math.sin(var57 * (Math.PI * 2));
            double var65 = Math.cos(var59 * (Math.PI * 2));
            double var67 = Math.sin(var59 * (Math.PI * 2));
            var0.a(
               a(var1 + var7 * var48 * var61, var3 + var9 * var50, var5 + var11 * var48 * var63),
               a(var1 + var7 * var48 * var65, var3 + var9 * var50, var5 + var11 * var48 * var67),
               a(var1 + var7 * var52 * var65, var3 + var9 * var54, var5 + var11 * var52 * var67),
               a(var1 + var7 * var52 * var61, var3 + var9 * var54, var5 + var11 * var52 * var63),
               var15.at(var57, var40),
               var15.at(var59, var40),
               var15.at(var59, var42),
               var15.at(var57, var42)
            );
         }
      }
   }

   public static void a(CosmeticRenderContext var0, double var1, double var3, double var5, int var7, double var8, CosmeticColorSampler var10, boolean var11) {
      for (int var33 = 0; var33 < var7; var33++) {
         double var34 = (double)var33 / var7;
         double var36 = (double)(var33 + 1) / var7;
         double var38 = (var34 + var36) * 0.5;
         double var40 = var8 + var34 * (Math.PI * 2);
         double var42 = var8 + var36 * (Math.PI * 2);
         double var44 = b(var8 + var38 * (Math.PI * 2));
         double var46 = Math.cos(var40);
         double var48 = Math.sin(var40);
         double var50 = Math.cos(var42);
         double var52 = Math.sin(var42);
         var0.a(
            a(var5 * var46, var1, var5 * var48),
            a(var5 * var50, var1, var5 * var52),
            a(var5 * var50, var3, var5 * var52),
            a(var5 * var46, var3, var5 * var48),
            CosmeticColorUtils.c(var10.at(var38, 0.0), var44),
            CosmeticColorUtils.c(var10.at(var38, 0.0), var44),
            CosmeticColorUtils.c(var10.at(var38, 1.0), var44),
            CosmeticColorUtils.c(var10.at(var38, 1.0), var44)
         );
         if (var11) {
            var0.a(
               a(0.0, var1, 0.0),
               a(var5 * var50, var1, var5 * var52),
               a(var5 * var46, var1, var5 * var48),
               CosmeticColorUtils.c(var10.at(var38, 0.0), 0.7),
               CosmeticColorUtils.c(var10.at(var38, 0.0), 0.7),
               CosmeticColorUtils.c(var10.at(var38, 0.0), 0.7)
            );
            var0.a(
               a(0.0, var3, 0.0),
               a(var5 * var46, var3, var5 * var48),
               a(var5 * var50, var3, var5 * var52),
               CosmeticColorUtils.c(var10.at(var38, 1.0), 1.1),
               CosmeticColorUtils.c(var10.at(var38, 1.0), 1.1),
               CosmeticColorUtils.c(var10.at(var38, 1.0), 1.1)
            );
         }
      }
   }

   public static void a(CosmeticRenderContext var0, double var1, double var3, double var5, double var7, double var9, double var11, int var13, int var14) {
      double[][] var30 = new double[8][];
      double[] var95 = new double[]{var1, var3, var5};
      var30[0] = var95;
      double[] var97 = new double[]{var7, var3, var5};
      var30[1] = var97;
      double[] var99 = new double[]{var7, var9, var5};
      var30[2] = var99;
      double[] var101 = new double[]{var1, var9, var5};
      var30[3] = var101;
      double[] var103 = new double[]{var1, var3, var11};
      var30[4] = var103;
      double[] var105 = new double[]{var7, var3, var11};
      var30[5] = var105;
      double[] var107 = new double[]{var7, var9, var11};
      var30[6] = var107;
      double[] var109 = new double[]{var1, var9, var11};
      var30[7] = var109;
      double[][] var23 = var30;
      int[][] var32 = new int[4][];
      int[] var111 = new int[]{0, 1, 2, 3};
      var32[0] = var111;
      int[] var113 = new int[]{5, 4, 7, 6};
      var32[1] = var113;
      int[] var115 = new int[]{4, 0, 3, 7};
      var32[2] = var115;
      int[] var117 = new int[]{1, 5, 6, 2};
      var32[3] = var117;
      int[][] var24 = var32;
      double[] var34 = new double[4];
      double var118 = 0.8;
      var34[0] = var118;
      double var120 = 0.8;
      var34[1] = var120;
      double var122 = 0.9;
      var34[2] = var122;
      double var124 = 0.9;
      var34[3] = var124;
      double[] var25 = var34;

      for (int var26 = 0; var26 < 4; var26++) {
         int[] var27 = var24[var26];
         int var28 = CosmeticColorUtils.c(var13, var25[var26]);
         int var29 = CosmeticColorUtils.c(var14, var25[var26]);
         var0.a(var23[var27[0]], var23[var27[1]], var23[var27[2]], var23[var27[3]], var28, var28, var29, var29);
      }

      int var10000 = CosmeticColorUtils.c(var14, 1.1);
      int var260 = CosmeticColorUtils.c(var13, 0.6);
      double[] var65 = var23[3];
      double[] var91 = var23[2];
      double[] var133 = var23[6];
      double[] var144 = var23[7];
      int var192 = var10000;
      var0.a(var65, var91, var133, var144, var192);
      var0.a(var23[0], var23[4], var23[5], var23[1], var260);
   }

   public static void a(CosmeticRenderContext var0, double[] var1, double[] var2, double var3, double var5, int var7, CosmeticColorSampler var8, boolean var9) {
      double[][] var30 = b(a(a(var2, var1)));

      for (int var31 = 0; var31 < var7; var31++) {
         double var32 = (double)var31 / var7;
         double var34 = (double)(var31 + 1) / var7;
         double var36 = (var32 + var34) * 0.5;
         double var38 = Math.cos(var32 * (Math.PI * 2));
         double var40 = Math.sin(var32 * (Math.PI * 2));
         double var42 = Math.cos(var34 * (Math.PI * 2));
         double var44 = Math.sin(var34 * (Math.PI * 2));
         double[] var46 = a(var1, var30[0], var3 * var38, var30[1], var3 * var40);
         double[] var47 = a(var1, var30[0], var3 * var42, var30[1], var3 * var44);
         double[] var48 = a(var2, var30[0], var5 * var38, var30[1], var5 * var40);
         double[] var49 = a(var2, var30[0], var5 * var42, var30[1], var5 * var44);
         var0.a(var46, var47, var49, var48, var8.at(var32, 0.0), var8.at(var34, 0.0), var8.at(var34, 1.0), var8.at(var32, 1.0));
         if (var9 && var3 > 1.0E-9) {
            var0.a(var1, var47, var46, var8.at(var36, 0.0), var8.at(var34, 0.0), var8.at(var32, 0.0));
         }

         if (var9 && var5 > 1.0E-9) {
            var0.a(var2, var48, var49, var8.at(var36, 1.0), var8.at(var32, 1.0), var8.at(var34, 1.0));
         }
      }
   }

   public static void a(CosmeticRenderContext var0, double[] var1, double[] var2, double var3, int var5, CosmeticColorSampler var6) {
      double[][] var22 = b(a(a(var2, var1)));

      for (int var23 = 0; var23 < var5; var23++) {
         double var24 = (double)var23 / var5;
         double var26 = (double)(var23 + 1) / var5;
         double var28 = (var24 + var26) * 0.5;
         double var30 = b(var28 * (Math.PI * 2));
         double[] var32 = a(var1, var22[0], var3 * Math.cos(var24 * (Math.PI * 2)), var22[1], var3 * Math.sin(var24 * (Math.PI * 2)));
         double[] var95 = a(var1, var22[0], var3 * Math.cos(var26 * (Math.PI * 2)), var22[1], var3 * Math.sin(var26 * (Math.PI * 2)));
         int var112 = CosmeticColorUtils.c(var6.at(var28, 0.0), var30);
         int var128 = CosmeticColorUtils.c(var6.at(var28, 0.0), var30);
         int var137 = CosmeticColorUtils.c(var6.at(var28, 1.0), var30);
         var0.a(var32, var95, var2, var112, var128, var137);
      }
   }

   public static void a(CosmeticRenderContext var0, double[][] var1, double var2, double var4, double[] var6, CosmeticColorSampler var7) {
      int var24 = var1.length;
      if (var24 >= 2) {
         double[][] var25 = new double[var24][];
         double[][] var26 = new double[var24][];

         for (int var27 = 0; var27 < var24; var27++) {
            double[] var28 = a(a(var1[Math.min(var27 + 1, var24 - 1)], var1[Math.max(var27 - 1, 0)]));
            double[] var83 = new double[3];
            double var144 = var28[0] * b(var6, var28);
            var83[0] = var144;
            double var149 = var28[1] * b(var6, var28);
            var83[1] = var149;
            double var154 = var28[2] * b(var6, var28);
            var83[2] = var154;
            double[] var29 = a(var6, var83);
            double[] var52;
            if (b(var29, var29) < 1.0E-10) {
               var52 = b(var28)[0];
            } else {
               var52 = a(var29);
            }

            double var30 = (var2 + (var4 - var2) * var27 / (var24 - 1.0)) * 0.5;
            var25[var27] = a(var1[var27], var52, var30, var52, 0.0);
            var26[var27] = a(var1[var27], var52, -var30, var52, 0.0);
         }

         for (byte var220 = 0; var220 < var24 - 1; var220 += 1) {
            double var221 = var220 / (var24 - 1.0);
            double var224 = (var220 + 1) / (var24 - 1.0);
            var0.a(
               var25[var220],
               var26[var220],
               var26[var220 + 1],
               var25[var220 + 1],
               var7.at(0.0, var221),
               var7.at(1.0, var221),
               var7.at(1.0, var224),
               var7.at(0.0, var224)
            );
         }
      }
   }

   public static double[][] a(int var0, double[]... var1) {
      if (var1.length != 3 && var1.length != 4) {
         String var4 = "3 or 4 control points";
         IllegalArgumentException var24 = new IllegalArgumentException(var4);
         throw var24;
      } else {
         double[][] var15 = new double[var0 + 1][];

         for (int var16 = 0; var16 <= var0; var16++) {
            double var17 = (double)var16 / var0;
            double var19 = 1.0 - var17;
            double[] var55;
            if (var1.length == 3) {
               var55 = a(var1[0], var1[1], var1[2], var17);
            } else {
               var55 = new double[3];
               double var74 = var19 * var19 * var19 * var1[0][0]
                  + 3.0 * var19 * var19 * var17 * var1[1][0]
                  + 3.0 * var19 * var17 * var17 * var1[2][0]
                  + var17 * var17 * var17 * var1[3][0];
               var55[0] = var74;
               double var88 = var19 * var19 * var19 * var1[0][1]
                  + 3.0 * var19 * var19 * var17 * var1[1][1]
                  + 3.0 * var19 * var17 * var17 * var1[2][1]
                  + var17 * var17 * var17 * var1[3][1];
               var55[1] = var88;
               double var102 = var19 * var19 * var19 * var1[0][2]
                  + 3.0 * var19 * var19 * var17 * var1[1][2]
                  + 3.0 * var19 * var17 * var17 * var1[2][2]
                  + var17 * var17 * var17 * var1[3][2];
               var55[2] = var102;
            }

            var15[var16] = var55;
         }

         return var15;
      }
   }

   public static double[] a(double[][] var0, int var1) {
      return a(a(var0[Math.min(var1 + 1, var0.length - 1)], var0[Math.max(var1 - 1, 0)]));
   }

   public static void a(CosmeticRenderContext var0, double[][] var1, DoubleUnaryOperator var2, int var3, CosmeticColorSampler var4, boolean var5, boolean var6) {
      int var24 = var1.length;
      if (var24 >= 2) {
         double[][] var25 = new double[var24][];
         double[][] var26 = new double[var24][];
         double[] var27 = b(a(var1, 0))[0];

         for (int var28 = 0; var28 < var24; var28++) {
            double[] var29 = a(var1, var28);
            double var30 = b(var27, var29);
            double[] var69 = new double[3];
            double var202 = var27[0] - var29[0] * var30;
            var69[0] = var202;
            double var207 = var27[1] - var29[1] * var30;
            var69[1] = var207;
            double var212 = var27[2] - var29[2] * var30;
            var69[2] = var212;
            var27 = a(var69);
            var25[var28] = var27;
            var26[var28] = c(var29, var27);
         }

         for (byte var379 = 0; var379 < var24 - 1; var379 += 1) {
            double var380 = var379 / (var24 - 1.0);
            double var32 = (var379 + 1) / (var24 - 1.0);
            double var34 = var2.applyAsDouble(var380);
            double var36 = var2.applyAsDouble(var32);

            for (int var38 = 0; var38 < var3; var38++) {
               double var39 = (double)var38 / var3;
               double var41 = (double)(var38 + 1) / var3;
               double var43 = Math.cos(var39 * (Math.PI * 2));
               double var45 = Math.sin(var39 * (Math.PI * 2));
               double var47 = Math.cos(var41 * (Math.PI * 2));
               double var49 = Math.sin(var41 * (Math.PI * 2));
               var0.a(
                  a(var1[var379], var25[var379], var34 * var43, var26[var379], var34 * var45),
                  a(var1[var379], var25[var379], var34 * var47, var26[var379], var34 * var49),
                  a(var1[var379 + 1], var25[var379 + 1], var36 * var47, var26[var379 + 1], var36 * var49),
                  a(var1[var379 + 1], var25[var379 + 1], var36 * var43, var26[var379 + 1], var36 * var45),
                  var4.at(var39, var380),
                  var4.at(var41, var380),
                  var4.at(var41, var32),
                  var4.at(var39, var32)
               );
            }
         }

         if (var5) {
            a(var0, var1[0], var25[0], var26[0], var2.applyAsDouble(0.0), var3, var4, 0.0);
         }

         if (var6) {
            a(var0, var1[var24 - 1], var25[var24 - 1], var26[var24 - 1], var2.applyAsDouble(1.0), var3, var4, 1.0);
         }
      }
   }

   private static void a(CosmeticRenderContext var0, double[] var1, double[] var2, double[] var3, double var4, int var6, CosmeticColorSampler var7, double var8) {
      if (!(var4 < 1.0E-9)) {
         for (int var34 = 0; var34 < var6; var34++) {
            double var35 = (double)var34 / var6;
            double var37 = (double)(var34 + 1) / var6;
            var0.a(
               var1,
               a(var1, var2, var4 * Math.cos(var35 * (Math.PI * 2)), var3, var4 * Math.sin(var35 * (Math.PI * 2))),
               a(var1, var2, var4 * Math.cos(var37 * (Math.PI * 2)), var3, var4 * Math.sin(var37 * (Math.PI * 2))),
               var7.at((var35 + var37) * 0.5, var8),
               var7.at(var35, var8),
               var7.at(var37, var8)
            );
         }
      }
   }

   public static void a(CosmeticRenderContext var0, double[][] var1, double var2, double var4, int var6, CosmeticColorSampler var7, boolean var8) {
      a(var0, var1, var4x -> var2 + (var4 - var2) * var4x, var6, var7, var8, var8);
   }

   public static void a(CosmeticRenderContext var0, double[][] var1, double[] var2, DoubleUnaryOperator var3, DoubleUnaryOperator var4, DoubleUnaryOperator var5, int var6, CosmeticColorSampler var7) {
      int var25 = var1.length;
      if (var25 >= 2) {
         double[][] var26 = new double[var25][];
         double[][] var27 = new double[var25][];

         for (int var28 = 0; var28 < var25; var28++) {
            double[] var422 = a(var1, var28);
            double var31 = b(var2, var422);
            double[] var144 = new double[3];
            double var239 = var2[0] - var422[0] * var31;
            var144[0] = var239;
            double var244 = var2[1] - var422[1] * var31;
            var144[1] = var244;
            double var249 = var2[2] - var422[2] * var31;
            var144[2] = var249;
            double[] var219;
            if (b(var144, var144) < 1.0E-10) {
               var219 = b(var422)[0];
            } else {
               var219 = a(var144);
            }

            var26[var28] = var219;
            var27[var28] = c(var26[var28], var422);
         }

         for (byte var421 = 0; var421 < var25 - 1; var421 += 1) {
            double var29 = var421 / (var25 - 1.0);
            double var33 = (var421 + 1) / (var25 - 1.0);
            double var36 = var3.applyAsDouble(var29);
            double var38 = var4.applyAsDouble(var29);
            double var40 = var5.applyAsDouble(var29);
            double var42 = var3.applyAsDouble(var33);
            double var44 = var4.applyAsDouble(var33);
            double var46 = var5.applyAsDouble(var33);

            for (int var48 = 0; var48 < var6; var48++) {
               double var49 = (double)var48 / var6;
               double var51 = (double)(var48 + 1) / var6;
               double var53 = Math.cos(var49 * (Math.PI * 2));
               double var55 = Math.sin(var49 * (Math.PI * 2));
               double var57 = Math.cos(var51 * (Math.PI * 2));
               double var59 = Math.sin(var51 * (Math.PI * 2));
               var0.a(
                  a(a(var1[var421], var27[var421], var40, var27[var421], 0.0), var26[var421], var36 * var53, var27[var421], var38 * var55),
                  a(a(var1[var421], var27[var421], var40, var27[var421], 0.0), var26[var421], var36 * var57, var27[var421], var38 * var59),
                  a(a(var1[var421 + 1], var27[var421 + 1], var46, var27[var421 + 1], 0.0), var26[var421 + 1], var42 * var57, var27[var421 + 1], var44 * var59),
                  a(a(var1[var421 + 1], var27[var421 + 1], var46, var27[var421 + 1], 0.0), var26[var421 + 1], var42 * var53, var27[var421 + 1], var44 * var55),
                  var7.at(var49, var29),
                  var7.at(var51, var29),
                  var7.at(var51, var33),
                  var7.at(var49, var33)
               );
            }
         }
      }
   }

   public static void a(CosmeticRenderContext var0, double[][] var1, double[] var2, DoubleUnaryOperator var3, DoubleUnaryOperator var4, int var5, CosmeticColorSampler var6) {
      a(var0, var1, var2, var3, var4, var0x -> 0.0, var5, var6);
   }

   public static void a(CosmeticRenderContext var0, double var1, double var3, double var5, int var7, double var8, double var10, int var12, int var13, CosmeticColorSampler var14) {
      for (int var47 = 0; var47 < var12; var47++) {
         double var48 = (double)var47 / var12;
         double var50 = (double)(var47 + 1) / var12;

         for (int var52 = 0; var52 < var13; var52++) {
            double var53 = (double)var52 / var13;
            double var55 = (double)(var52 + 1) / var13;
            var0.a(
               a(var1, var3, var5, var7, var8, var10, var53, var48),
               a(var1, var3, var5, var7, var8, var10, var55, var48),
               a(var1, var3, var5, var7, var8, var10, var55, var50),
               a(var1, var3, var5, var7, var8, var10, var53, var50),
               var14.at(var53, var48),
               var14.at(var55, var48),
               var14.at(var55, var50),
               var14.at(var53, var50)
            );
         }
      }
   }

   private static double[] a(double var0, double var2, double var4, int var6, double var7, double var9, double var11, double var13) {
      double var26 = var2 * (1.0 - var13) * (1.0 + var9 * Math.cos(var6 * var11 * (Math.PI * 2) - var7 * (Math.PI * 2) * var13));
      return a(var26 * Math.cos(var11 * (Math.PI * 2)), var0 + var4 * var13, var26 * Math.sin(var11 * (Math.PI * 2)));
   }

   public static void a(CosmeticRenderContext var0, CosmeticMeshState var1, double[] var2, double[] var3, double var4, double var6, CosmeticColorSampler3D var8) {
      a(var0, var1, var2, a(var3), var4, var6, 0, 1, var8);
   }

   private static void a(CosmeticRenderContext var0, CosmeticMeshState var1, double[] var2, double[] var3, double var4, double var6, int var8, int var9, CosmeticColorSampler3D var10) {
      int var162;
      if (var8 == 0) {
         var162 = var1.c;
      } else {
         var162 = var1.d;
      }

      int var25 = var162;
      double var26 = var4 / var162;
      double[][] var28 = new double[var162 + 1][];
      double[][] var29 = new double[var162 + 1][];
      var28[0] = var2;
      var29[0] = var3;
      double[] var30 = var3;

      for (int var31 = 1; var31 <= var25; var31++) {
         double[] var71 = new double[3];
         double var302 = var30[0] + var1.p[0] * var1.m * var26;
         var71[0] = var302;
         double var307 = var30[1] + var1.p[1] * var1.m * var26;
         var71[1] = var307;
         double var312 = var30[2] + var1.p[2] * var1.m * var26;
         var71[2] = var312;
         var30 = a(var71);
         var29[var31] = var30;
         var28[var31] = a(var28[var31 - 1], var30, var26, var30, 0.0);
      }

      double var502 = var6 * var1.l;
      int var173 = var1.e - var8;
      int var10000 = Math.max(3, var173);
      DoubleUnaryOperator var222 = var4x -> var6 + (var502 - var6) * var4x;
      int var317 = var10000;
      CosmeticColorSampler var336 = (var2x, var4x) -> var10.at(var8, var2x, var4x);
      a(var0, var28, var222, var317, var336, false, true);
      boolean var160;
      if (var8 < var1.a) {
         var160 = true;
      } else {
         var160 = false;
      }

      double[] var34 = var29[var25];
      if (var160) {
         for (int var35 = 0; var35 < var1.b; var35++) {
            double var163;
            if (var1.b == 1) {
               var163 = (var1.g + var1.h) * 0.5;
            } else {
               var163 = var1.g + (var1.h - var1.g) * var35 / (var1.b - 1.0);
            }

            double var39 = var163 * var25;
            int var41 = Math.min((int)var39, var25 - 1);
            double var42 = var39 - var41;
            double[] var506 = a(var28[var41], var28[var41 + 1], var42);
            double[] var45 = a(a(var29[var41], var29[var41 + 1], var42));
            double[][] var46 = d(var45, var1.q);
            double var47 = var1.o * (b(var1.f * 977 + var9 * 31 + var35 * 7) - 0.5);
            double var49 = var1.r[(var35 + var9) % var1.r.length] + var47 * 2.0;
            double[] var51 = a(
               a(
                  a(new double[3], var45, Math.cos(var1.i), var46[0], Math.sin(var1.i) * Math.cos(var49)),
                  var46[1],
                  Math.sin(var1.i) * Math.sin(var49),
                  var46[1],
                  0.0
               )
            );
            double var52 = var4 * var1.j * (1.0 + var47 * 1.2);
            double[] var280 = var506;
            double var429 = (var6 + (var502 - var6) * var163) * var1.k;
            int var475 = var8 + 1;
            int var483 = var9 * 8 + var35 + 1;
            a(var0, var1, var280, var51, var52, var429, var475, var483, var10);
         }

         if (var1.s) {
            double[][] var504 = d(var34, var1.q);

            for (byte var505 = -1; var505 <= 1; var505 += 2) {
               double[] var507 = a(a(new double[3], var34, Math.cos(var1.n), var504[1], var505 * Math.sin(var1.n)));
               double[] var296 = var28[var25];
               double[] var327 = var507;
               double var375 = var4 * var1.j * 0.9;
               double var440 = var502 * 0.95;
               int var479 = var8 + 1;
               int var488 = var9 * 8 + 6 + (var505 + 1) / 2;
               a(var0, var1, var296, var327, var375, var440, var479, var488, var10);
            }
         }
      }

      if ((!var160 || !var1.s) && var1.t != null) {
         var1.t.accept(var28[var25], var8);
      }
   }

   private static double[][] d(double[] var0, double[] var1) {
      double var11 = b(var1, var0);
      double[] var17 = new double[3];
      double var38 = var1[0] - var0[0] * var11;
      var17[0] = var38;
      double var43 = var1[1] - var0[1] * var11;
      var17[1] = var43;
      double var48 = var1[2] - var0[2] * var11;
      var17[2] = var48;
      double[] var27;
      if (b(var17, var17) < 1.0E-10) {
         var27 = b(var0)[0];
      } else {
         var27 = a(var17);
      }

      double[][] var25 = new double[][]{var27, null};
      double[] var52 = c(var0, var27);
      var25[1] = var52;
      return var25;
   }

   private static double b(double var0) {
      return 0.78 + 0.22 * Math.cos(var0 - 0.8);
   }
}
