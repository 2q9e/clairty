package need.clarity.modules.visual.wings;

import java.util.function.DoubleUnaryOperator;

final class WingMeshBuilder {
   private WingMeshBuilder() {
   }

   private static double i(WingRenderSink var0) {
      double var4;
      if (var0.d) {
         var4 = var0.c;
      } else {
         var4 = 0.0;
      }

      return var4;
   }

   static void a(WingRenderSink var0) {
      int var32 = var0.a;
      int var33 = var0.b;
      double[] var34 = WingGeometry.a(0.03, 0.02, 0.0);
      double[] var35 = WingGeometry.a(0.3, 1.0, 0.0);
      double[] var36 = WingGeometry.a(1.04, 0.5, 0.0);
      double var37 = i(var0);
      double var8 = 0.04;
      double var12 = 1.0;
      double var16 = 0.98;
      double var18 = 0.0;
      double var20 = 0.17;
      double var22 = -0.2;
      int var218 = WingGeometry.d(var32, 0.55);
      int var225 = WingGeometry.a(WingGeometry.d(var32, 0.45), var33, 0.45);
      int var236 = WingGeometry.b(var33, 0.85);
      a(var0, var34, var35, var36, 11, var8, var12, var16, var18, var20, var22, var218, var225, var236, var37, 0);
      double var160 = 0.08;
      double var184 = 0.95;
      double var198 = 0.68;
      double var206 = 0.035;
      double var210 = 0.15;
      double var214 = -0.16;
      int var220 = WingGeometry.d(var32, 0.7);
      int var229 = WingGeometry.d(var32, 0.5);
      int var241 = WingGeometry.b(WingGeometry.d(var33, 0.35), 0.92);
      a(var0, var34, var35, var36, 10, var160, var184, var198, var206, var210, var214, var220, var229, var241, var37, 1);
      double var162 = 0.02;
      double var186 = 0.96;
      double var200 = 0.36;
      double var208 = 0.07;
      double var212 = 0.11;
      double var216 = -0.1;
      int var222 = WingGeometry.d(var32, 0.9);
      int var233 = WingGeometry.d(var32, 0.72);
      int var245 = WingGeometry.d(var32, 0.55);
      a(var0, var34, var35, var36, 12, var162, var186, var200, var208, var212, var216, var222, var233, var245, var37, 2);
      double[] var39 = a(var34, var35, var36, 0.0);

      for (int var40 = 1; var40 <= 12; var40++) {
         double[] var41 = a(var34, var35, var36, var40 / 12.0);
         double var10000 = 0.075 * (1.0 - (var40 - 1) / 12.0 * 0.55);
         double var44 = 0.075 * (1.0 - var40 / 12.0 * 0.55);
         double var130 = var10000;
         int var193 = WingGeometry.d(var32, 0.85);
         int var197 = WingGeometry.d(var32, 0.85);
         var0.a(var39, var41, var130, var44, var193, var197);
         var39 = var41;
      }

      double[] var262 = a(var34, var35, var36, 0.45);
      var0.a(WingGeometry.a(var262, -0.05, 0.0, 0.03), WingGeometry.a(var262, 0.0, 0.05, 0.03), WingGeometry.a(var262, 0.05, 0.0, 0.03), WingGeometry.a(var262, 0.0, -0.05, 0.03), -1);
   }

   private static double[] a(double[] var0, double[] var1, double[] var2, double var3) {
      double[] var12 = WingGeometry.a(var0, var1, var2, var3);
      double var23 = 0.11 * var12[0] * var12[0] + 0.012;
      var12[2] = var23;
      return var12;
   }

   private static void a(
      WingRenderSink var0,
      double[] var1,
      double[] var2,
      double[] var3,
      int var4,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      int var17,
      int var18,
      int var19,
      double var20,
      int var22
   ) {
      for (int var46 = 0; var46 < var4; var46++) {
         double var78 = var7 - var5;
         double var145;
         if (var4 == 1) {
            var145 = 0.0;
         } else {
            var145 = (double)var46 / (var4 - 1);
         }

         double var80 = var78 * var145;
         double var47 = var5 + var80;
         double[] var49 = a(var1, var2, var3, var47);
         double var85 = var49[2] + var11;
         var49[2] = var85;
         double var182 = -1.68 + 0.84 * Math.pow(var47, 0.9) + Math.sin(var20 * 1.7 + var46 * 0.45 + var22 + var0.j * 0.7) * 0.03;
         double var140 = var9 * (0.42 + 0.78 * Math.pow(var47, 1.15));
         double var157 = var13 * (0.75 + 0.5 * var47);
         double var173 = 0.1 + 0.12 * var47;
         boolean var181;
         if (var22 < 2) {
            var181 = true;
         } else {
            var181 = false;
         }

         var0.a(var49, var182, var140, var157, var15, var173, var17, var18, var19, var181);
      }
   }

   static void b(WingRenderSink var0) {
      int var23 = var0.a;
      int var24 = var0.b;
      double var25 = i(var0);
      double[] var27 = WingGeometry.a(0.04, 0.0, 0.0);
      double[] var28 = WingGeometry.a(0.36, 0.62, 0.06);
      double[] var29 = WingGeometry.a(0.74, 0.86, 0.14);
      double[] var30 = WingGeometry.a(0.05, -0.74, 0.02);
      double[][] var76 = new double[4][];
      double[] var386 = WingGeometry.a(1.45, 0.68, 0.36);
      var76[0] = var386;
      double[] var389 = WingGeometry.a(1.32, 0.12, 0.34);
      var76[1] = var389;
      double[] var392 = WingGeometry.a(1.06, -0.42, 0.3);
      var76[2] = var392;
      double[] var395 = WingGeometry.a(0.72, -0.84, 0.24);
      var76[3] = var395;
      double[][] var31 = var76;

      for (int var32 = 0; var32 < var31.length; var32++) {
         double[] var80 = var31[var32];
         double var294 = var80[0] + Math.sin(var25 * 1.5 + var32 * 1.1) * 0.02;
         var80[0] = var294;
         double[] var82 = var31[var32];
         double var298 = var82[1] + Math.sin(var25 * 1.9 + var32 * 0.8) * 0.025;
         var82[1] = var298;
      }

      double[][] var84 = new double[5][];
      double[] var397 = var31[0];
      var84[0] = var397;
      double[] var399 = var31[1];
      var84[1] = var399;
      double[] var401 = var31[2];
      var84[2] = var401;
      double[] var403 = var31[3];
      var84[3] = var403;
      var84[4] = var30;
      double[][] var848 = var84;
      double[] var86 = new double[5];
      double var405 = 0.09;
      var86[0] = var405;
      double var407 = 0.08;
      var86[1] = var407;
      double var409 = 0.07;
      var86[2] = var409;
      double var411 = 0.05;
      var86[3] = var411;
      double var413 = 0.0;
      var86[4] = var413;
      double[] var33 = var86;
      int var34 = WingGeometry.c(var23, 0.32);
      int var35 = WingGeometry.b(var23, 0.86);
      int var36 = WingGeometry.b(WingGeometry.d(var24, 0.25), 0.9);

      for (int var39 = 0; var39 < 4; var39++) {
         int var850 = var39;

         for (byte var852 = 0; var852 < 8; var852 += 1) {
            for (byte var855 = 0; var855 < 4; var855 += 1) {
               double var860 = var852 / 8.0;
               double var869 = (var852 + 1) / 8.0;
               double var874 = var855 / 4.0;
               double var876 = (var855 + 1) / 4.0;
               double[] var10000 = a(var29, var848, var33, var850, var860, var874, var25);
               double[] var54 = a(var29, var848, var33, var850, var869, var874, var25);
               double[] var55 = a(var29, var848, var33, var850, var869, var876, var25);
               double[] var56 = a(var29, var848, var33, var850, var860, var876, var25);
               double[] var270 = var10000;
               int var604 = a(var34, var35, var36, var874);
               int var673 = a(var34, var35, var36, var874);
               int var724 = a(var34, var35, var36, var876);
               int var772 = a(var34, var35, var36, var876);
               var0.a(var270, var54, var55, var56, var604, var673, var724, var772);
            }
         }

         double[] var853 = a(var29, var848, var33, var850, 0.0, 1.0, var25);

         for (byte var856 = 1; var856 <= 16; var856 += 1) {
            double[] var863 = a(var29, var848, var33, var850, var856 / 16.0, 1.0, var25);
            var0.a(var853, var863, 0.028, 0.028, var36, var36);
            var853 = var863;
         }

         double[] var857 = a(var29, var848, var33, var850, 0.5, 1.0, var25);
         var0.a(a(var29, var848, var33, var850, 0.5, 0.12, var25), var857, 0.022, 0.008, WingGeometry.b(WingGeometry.d(var23, 0.3), 0.55), WingGeometry.b(WingGeometry.d(var24, 0.3), 0.55));
         double[] var200 = new double[2];
         double var461 = 0.25;
         var200[0] = var461;
         double var463 = 0.75;
         var200[1] = var463;
         double[] var862 = var200;
         int var866 = var200.length;

         for (byte var871 = 0; var871 < var866; var871 += 1) {
            double var47 = var862[var871];
            var0.a(
               a(var29, var848, var33, var850, var47, 0.35, var25),
               a(var29, var848, var33, var850, var47, 0.95, var25),
               0.014,
               0.006,
               WingGeometry.b(WingGeometry.d(var23, 0.25), 0.4),
               WingGeometry.b(WingGeometry.d(var24, 0.25), 0.4)
            );
         }
      }

      var0.a(var27, var28, var29, var34, var34, var35);
      var0.a(var27, var29, var30, var34, var35, var34);
      var0.a(var27, var30, 0.03, 0.03, var36, var36);
      var0.e = 0.035;
      int var849 = WingGeometry.d(var24, 0.45);
      int var40 = WingGeometry.d(var24, 0.75);
      var0.a(var27, var28, 0.11, 0.085, var849, var849);
      var0.a(var28, var29, 0.085, 0.06, var849, var849);

      for (int var41 = 0; var41 < 4; var41++) {
         double[] var854 = a(var29, var848[var41], var33[var41], 0.0);

         for (byte var858 = 1; var858 <= 8; var858 += 1) {
            double[] var864 = a(var29, var848[var41], var33[var41], var858 / 8.0);
            var0.a(
               var854,
               var864,
               0.06 * (1.0 - (var858 - 1) / 8.0 * 0.8) + 0.012,
               0.06 * (1.0 - var858 / 8.0 * 0.8) + 0.012,
               WingGeometry.a(var849, var40, (var858 - 1) / 8.0),
               WingGeometry.a(var849, var40, var858 / 8.0)
            );
            var854 = var864;
         }

         double[] var859 = a(var29, var848[var41], var33[var41], 1.0);
         double[] var865 = a(var29, var848[var41], var33[var41], 0.92);
         double var45 = var859[0] - var865[0];
         double var49 = var859[1] - var865[1];
         double var51 = Math.hypot(var45, var49);
         double var867 = var45 / var51;
         double var872 = var49 / var51;
         double[] var10001 = WingGeometry.a(var859, -var872 * 0.028, var867 * 0.028, 0.0);
         double[] var10002 = WingGeometry.a(var859, var872 * 0.028, -var867 * 0.028, 0.0);
         double[] var10003 = WingGeometry.a(var859, var867 * 0.17 - var872 * 0.04, var872 * 0.17 + var867 * 0.04, 0.0);
         double var719 = 0.95;
         var0.a(var10001, var10002, var10003, var40, var40, WingGeometry.b(-1, var719));
      }

      var0.a(WingGeometry.a(var29, -0.03, -0.03, 0.0), WingGeometry.a(var29, 0.04, 0.03, 0.0), WingGeometry.a(var29, 0.13, 0.26, 0.0), var40, var40, -1);
      double[][] var112 = new double[][]{var28, var29};

      for (double[] var44 : var112) {
         var0.a(WingGeometry.a(var44, -0.05, 0.0, 0.045), WingGeometry.a(var44, 0.0, 0.05, 0.045), WingGeometry.a(var44, 0.05, 0.0, 0.045), WingGeometry.a(var44, 0.0, -0.05, 0.045), var40);
      }

      var0.e = 0.0;
   }

   private static double[] a(double[] var0, double[] var1, double var2, double var4) {
      double var18 = var1[0] - var0[0];
      double var20 = var1[1] - var0[1];
      double var22 = Math.hypot(var18, var20);
      double var24 = var2 * Math.sin(Math.PI * var4);
      return WingGeometry.a(var0[0] + var18 * var4 - var20 / var22 * var24, var0[1] + var20 * var4 + var18 / var22 * var24, var0[2] + (var1[2] - var0[2]) * var4);
   }

   private static double[] a(double[] var0, double[][] var1, double[] var2, int var3, double var4, double var6, double var8) {
      double var50 = 1.0 - 0.21 * Math.sin(Math.PI * var4);
      double var24 = var6 * var50;
      double[] var28 = WingGeometry.a(a(var0, var1[var3], var2[var3], var24), a(var0, var1[var3 + 1], var2[var3 + 1], var24), var4);
      double var65 = var28[2] + Math.sin(var8 * 2.0 + var24 * 4.0 + var4 * 3.0 + var3) * 0.022 * var24;
      var28[2] = var65;
      return var28;
   }

   private static int a(int var0, int var1, int var2, double var3) {
      int var15;
      if (var3 < 0.85) {
         var15 = WingGeometry.a(var0, var1, var3 / 0.85);
      } else {
         var15 = WingGeometry.a(var1, var2, (var3 - 0.85) / 0.15 * 0.8);
      }

      return var15;
   }

   static void c(WingRenderSink var0) {
      int var18 = var0.a;
      int var19 = var0.b;
      double var20 = i(var0);
      double[] var22 = WingGeometry.a(0.04, 0.05, 0.0);
      int var23 = WingGeometry.c(var18, 0.1);
      DoubleUnaryOperator var24 = var0x -> (0.72 + 0.36 * Math.exp(-a((var0x - 0.62) / 0.5))) * (1.0 - 0.035 * (0.5 + 0.5 * Math.cos(var0x * 18.0)));
      DoubleUnaryOperator var25 = var0x -> (0.52 + 0.26 * Math.exp(-a((var0x + 0.72) / 0.45)) + 0.42 * Math.exp(-a((var0x + 1.28) / 0.1)))
         * (1.0 - 0.035 * (0.5 + 0.5 * Math.cos(var0x * 20.0)));
      double var16 = 0.0;
      a(var0, var22, 0.03, 1.62, var24, 30, var23, var20, var16);
      double var282 = 0.012;
      a(var0, var22, -1.5, -0.02, var25, 30, var23, var20, var282);

      for (int var26 = 0; var26 < 6; var26++) {
         double var288 = 0.12 + var26 * 0.27;
         var0.a(WingGeometry.a(var22[0], var22[1], 0.02), a(var22, var288, var24.applyAsDouble(var288) * 0.93, 0.02), 0.016, 0.008, WingGeometry.b(var23, 0.55), WingGeometry.b(var23, 0.4));
      }

      for (byte var284 = 0; var284 < 5; var284 += 1) {
         double var27 = -1.38 + var284 * 0.28;
         var0.a(WingGeometry.a(var22[0], var22[1], 0.03), a(var22, var27, var25.applyAsDouble(var27) * 0.9, 0.03), 0.014, 0.007, WingGeometry.b(var23, 0.5), WingGeometry.b(var23, 0.35));
      }

      a(var0, a(var22, 0.78, 0.55, 0.04), 0.13, var18, var19);
      a(var0, a(var22, 0.3, 0.78, 0.04), 0.07, var18, var19);
      a(var0, a(var22, -0.68, 0.38, 0.04), 0.095, var18, var19);
      a(var0, a(var22, -0.4, 0.54, 0.04), 0.055, var18, var19);

      for (byte var285 = 0; var285 < 5; var285 += 1) {
         double var286 = -1.1 + var285 * 0.5;
         var0.a(
            WingGeometry.a(var22, -0.02, -0.02, 0.015),
            a(var22, var286 - 0.1, 0.11, 0.015),
            a(var22, var286 + 0.1, 0.11, 0.015),
            WingGeometry.b(WingGeometry.c(var18, 0.25), 0.9),
            WingGeometry.b(WingGeometry.c(var18, 0.25), 0.0),
            WingGeometry.b(WingGeometry.c(var18, 0.25), 0.0)
         );
      }
   }

   private static double a(double var0) {
      return var0 * var0;
   }

   private static double[] a(double[] var0, double var1, double var3, double var5) {
      return WingGeometry.a(var0[0] + Math.cos(var1) * var3, var0[1] + Math.sin(var1) * var3, var5 + 0.12 * (var3 * var3) * 0.6 + 0.04 * Math.abs(var1) * 0.0);
   }

   private static void a(WingRenderSink var0, double[] var1, double var2, double var4, DoubleUnaryOperator var6, int var7, int var8, double var9, double var11) {
      double[] var51 = new double[9];
      double var15 = 0.0;
      var51[0] = var15;
      double var227 = 0.12;
      var51[1] = var227;
      double var229 = 0.3;
      var51[2] = var229;
      double var231 = 0.5;
      var51[3] = var231;
      double var233 = 0.68;
      var51[4] = var233;
      double var235 = 0.76;
      var51[5] = var235;
      double var237 = 0.88;
      var51[6] = var237;
      double var239 = 0.95;
      var51[7] = var239;
      double var241 = 1.0;
      var51[8] = var241;
      double[] var27 = var51;
      int[] var28 = new int[var51.length];
      int var29 = WingGeometry.c(var0.a, 0.28);
      var28[0] = var29;
      var28[1] = var29;
      int var176 = WingGeometry.a(var0.a, var0.b, 0.1);
      var28[2] = var176;
      int var179 = WingGeometry.a(var0.a, var0.b, 0.4);
      var28[3] = var179;
      int var183 = WingGeometry.d(WingGeometry.a(var0.a, var0.b, 0.8), 0.12);
      var28[4] = var183;
      int var187 = WingGeometry.c(WingGeometry.a(var0.a, var0.b, 0.85), 0.45);
      var28[5] = var187;
      var28[6] = var8;
      var28[7] = var8;
      var28[8] = var8;

      for (int var30 = 0; var30 < var7; var30++) {
         double var31 = var2 + (var4 - var2) * var30 / var7;
         double var33 = var2 + (var4 - var2) * (var30 + 1) / var7;
         double var35 = var6.applyAsDouble(var31);
         double var37 = var6.applyAsDouble(var33);
         double var39 = Math.sin(var9 * 2.2 + var31 * 3.0) * 0.012;
         double var41 = Math.sin(var9 * 2.2 + var33 * 3.0) * 0.012;

         for (int var43 = 0; var43 < var27.length - 1; var43++) {
            double[] var44 = a(var1, var31, var35 * var27[var43], var11 + var39 * var27[var43]);
            double[] var45 = a(var1, var33, var37 * var27[var43], var11 + var41 * var27[var43]);
            double[] var46 = a(var1, var33, var37 * var27[var43 + 1], var11 + var41 * var27[var43 + 1]);
            double[] var47 = a(var1, var31, var35 * var27[var43 + 1], var11 + var39 * var27[var43 + 1]);
            int var48 = var28[var43];
            int var49 = var28[var43 + 1];
            if (var43 == 7) {
               int var121;
               if (var30 % 2 == 0) {
                  var121 = WingGeometry.b(WingGeometry.d(var0.a, 0.95), 0.97);
               } else {
                  var121 = var8;
               }

               var0.a(var44, var45, var46, var47, var121);
            } else {
               var0.a(var44, var45, var46, var47, var48, var48, var49, var49);
            }
         }
      }
   }

   private static void a(WingRenderSink var0, double[] var1, double var2, int var4, int var5) {
      double[] var29 = new double[5];
      double var8 = 0.0;
      var29[0] = var8;
      double var90 = 0.28;
      var29[1] = var90;
      double var92 = 0.55;
      var29[2] = var92;
      double var94 = 0.8;
      var29[3] = var94;
      double var96 = 1.0;
      var29[4] = var96;
      double[] var20 = var29;
      int[] var31 = new int[4];
      int var99 = WingGeometry.c(var4, 0.12);
      var31[0] = var99;
      int var101 = WingGeometry.d(var5, 0.35);
      var31[1] = var101;
      var31[2] = -1;
      int var104 = WingGeometry.c(var4, 0.12);
      var31[3] = var104;
      int[] var21 = var31;

      for (int var23 = 0; var23 < 4; var23++) {
         for (int var24 = 0; var24 < 14; var24++) {
            double var25 = var24 * 2 * Math.PI / 14;
            double var27 = (var24 + 1) * 2 * Math.PI / 14;
            var0.a(
               WingGeometry.a(var1, Math.cos(var25) * var2 * var20[var23], Math.sin(var25) * var2 * var20[var23], 0.0),
               WingGeometry.a(var1, Math.cos(var27) * var2 * var20[var23], Math.sin(var27) * var2 * var20[var23], 0.0),
               WingGeometry.a(var1, Math.cos(var27) * var2 * var20[var23 + 1], Math.sin(var27) * var2 * var20[var23 + 1], 0.0),
               WingGeometry.a(var1, Math.cos(var25) * var2 * var20[var23 + 1], Math.sin(var25) * var2 * var20[var23 + 1], 0.0),
               var21[var23]
            );
         }
      }
   }

   static void d(WingRenderSink var0) {
      int var32 = var0.a;
      int var33 = var0.b;
      double var34 = i(var0);
      double[] var36 = WingGeometry.a(0.05, 0.04, 0.0);
      double[] var37 = WingGeometry.a(0.34, 0.78, 0.0);
      double[] var38 = WingGeometry.a(0.95, 0.62, 0.0);

      for (int var40 = 0; var40 < 11; var40++) {
         double var587 = (double)var40 / 10;
         double[] var591 = WingGeometry.a(var36, var37, var38, 0.04 + 0.92 * var587);
         double var308 = 0.12 * var591[0] * var591[0];
         var591[2] = var308;
         double var10000 = 104.0 - 96.0 * Math.pow(var587, 0.9);
         double var596 = 0.95 + 0.7 * var587 + 0.15 * Math.sin(var587 * 3.14);
         double var324 = Math.toRadians(var10000);
         double var507 = 0.22;
         double var537 = -0.14;
         double var545 = 0.1 + 0.1 * var587;
         int var566 = WingGeometry.d(var32, 0.35);
         a(var0, var591, var324, var596, var507, var537, var545, var40, var34, var566, var32, var33);
      }

      for (byte var580 = 0; var580 < 6; var580 += 1) {
         double var41 = var580 / 5.0;
         double[] var172 = WingGeometry.a(0.07 + 0.05 * var41, 0.02 - 0.04 * var41, 0.03);
         double var219 = Math.toRadians(-6.0 - 62.0 * var41);
         double var373 = 1.05 - 0.48 * var41;
         double var475 = 0.19;
         double var527 = 0.12;
         double var19 = 0.06;
         int var547 = var580 + 40;
         int var562 = WingGeometry.d(var32, 0.3);
         a(var0, var172, var219, var373, var475, var527, var19, var547, var34, var562, var32, var33);
      }

      for (byte var581 = 0; var581 < 9; var581 += 1) {
         double var583 = var581 / 8.0;
         double[] var589 = WingGeometry.a(var36, var37, var38, 0.1 + 0.78 * var583);
         double var230 = 0.12 * var589[0] * var589[0] + 0.05;
         var589[2] = var230;
         double var238 = Math.toRadians(96.0 - 84.0 * Math.pow(var583, 0.9));
         double var389 = 0.5 + 0.28 * var583;
         double var483 = 0.13;
         double var531 = -0.08;
         double var541 = 0.05;
         int var549 = var581 + 20;
         int var564 = WingGeometry.d(var32, 0.85);
         int var571 = WingGeometry.d(var32, 0.5);
         int var578 = WingGeometry.a(var32, var33, 0.5);
         a(var0, var589, var238, var389, var483, var531, var541, var549, var34, var564, var571, var578);
      }

      for (byte var582 = 0; var582 < 16; var582 += 1) {
         double var585 = WingGeometry.f(var582 * 7 + 1);
         double[] var590 = WingGeometry.a(var36, var37, var38, 0.1 + 0.9 * var585);
         double var169;
         if (var0.d) {
            var169 = (var34 * (0.26 + 0.16 * WingGeometry.f(var582 * 7 + 3)) + WingGeometry.f(var582 * 7 + 4)) % 1.0;
         } else {
            var169 = WingGeometry.f(var582 * 7 + 5);
         }

         double var598 = var590[0] + 0.35 * (1.0 - var585) * 0.0 + Math.sin(var34 * 2.0 + var582) * 0.05 + (WingGeometry.f(var582 * 7 + 2) - 0.3) * 0.5;
         double var10001 = var590[1] + 0.15 + var169 * 0.65;
         double var50 = 0.05 * (1.0 - var169) + 0.008;
         int var52 = WingGeometry.b(WingGeometry.a(WingGeometry.d(var32, 0.7), var33, var169), (1.0 - var169) * WingGeometry.b(var169 * 8.0) * 0.95);
         double[] var53 = WingGeometry.a(var598, var10001, 0.12 + WingGeometry.f(var582 * 7 + 6) * 0.2);
         var0.a(WingGeometry.a(var53, -var50, 0.0, 0.0), WingGeometry.a(var53, 0.0, var50 * 1.5, 0.0), WingGeometry.a(var53, var50, 0.0, 0.0), WingGeometry.a(var53, 0.0, -var50 * 1.5, 0.0), var52);
      }
   }

   private static void a(
      WingRenderSink var0, double[] var1, double var2, double var4, double var6, double var8, double var10, int var12, double var13, int var15, int var16, int var17
   ) {
      double var32 = Math.cos(var2);
      double var34 = Math.sin(var2);
      double var36 = -var34;
      double var38 = var32;
      double[] var40 = null;
      double[] var41 = null;
      int var42 = 0;
      double[] var43 = null;

      for (int var44 = 0; var44 <= 9; var44++) {
         double var45 = var44 / 9.0;
         double var10000 = Math.sin(var13 * 3.0 + var12 * 0.8 + var45 * 5.0) * 0.045 * var45 * var45;
         double var117 = var8 * var4 * Math.sin(Math.PI * var45);
         double var252 = var10000;
         double var49 = var117 + var252;
         double var51 = var1[0] + var32 * var4 * var45 + var36 * var49;
         double var53 = var1[1] + var34 * var4 * var45 + var38 * var49 + var10 * var45 * var45 * var45;
         double var55 = var1[2] + 0.28 * var45 * var45 * var4 + Math.sin(var13 * 2.4 + var12 + var45 * 3.0) * 0.02 * var45;
         double var214;
         if (var44 == 9) {
            var214 = 0.0;
         } else {
            var214 = Math.max(0.22, Math.sin(Math.PI * Math.pow(var45, 0.65)));
         }

         double var59 = var6 * var214 * 0.5;
         double var61 = var32;
         double var63 = var34;
         if (var44 > 0) {
            double var433 = var51 - var43[0];
            double var435 = var53 - var43[1];
            double var65 = Math.hypot(var433, var435);
            var61 = var433 / var65;
            var63 = var435 / var65;
         }

         double var437 = -var63 * var59;
         double var67 = var61 * var59;
         double[] var69 = WingGeometry.a(var51 + var437, var53 + var67, var55);
         double[] var70 = WingGeometry.a(var51 - var437, var53 - var67, var55);
         int var202;
         if (var45 < 0.35) {
            var202 = WingGeometry.a(var15, var16, var45 / 0.35);
         } else {
            var202 = WingGeometry.a(var16, var17, (var45 - 0.35) / 0.65);
         }

         int var439 = WingGeometry.b(var202, 0.98 - 0.78 * var45 * var45);
         if (var44 > 0) {
            var0.a(var40, var41, var70, var69, var42, var42, var439, var439);
         }

         var40 = var69;
         var41 = var70;
         var42 = var439;
         var43 = WingGeometry.a(var51, var53, var55);
      }
   }

   static void e(WingRenderSink var0) {
      int var20 = var0.a;
      int var21 = var0.b;
      double var22 = i(var0);
      double[] var45 = new double[7];
      double var3 = 0.78;
      var45[0] = var3;
      double var211 = 1.02;
      var45[1] = var211;
      double var213 = 1.28;
      var45[2] = var213;
      double var215 = 1.34;
      var45[3] = var215;
      double var217 = 1.16;
      var45[4] = var217;
      double var219 = 0.94;
      var45[5] = var219;
      double var221 = 0.72;
      var45[6] = var221;
      double[] var24 = var45;

      for (int var25 = 0; var25 < 7; var25++) {
         double var28 = Math.toRadians(78.0 - var25 * 17.5);
         double[] var10000 = WingGeometry.a(0.05 + 0.06 * Math.cos(var28), 0.06 + 0.06 * Math.sin(var28), 0.0 + var25 * 0.004);
         double var31 = var25 / 6.0;
         double[] var120 = var10000;
         double var239 = var24[var25];
         double var307 = 0.17;
         double var337 = 0.075;
         int var356 = WingGeometry.a(var20, var21, var31 * 0.7);
         double var365 = 0.92;
         a(var0, var120, var28, var239, var307, var337, var356, var365);
      }

      for (byte var390 = 0; var390 < 6; var390 += 1) {
         double var396 = Math.toRadians(70.0 - var390 * 17.5);
         double[] var400 = WingGeometry.a(0.06, 0.05, -0.045);
         a(var0, var400, var396, 0.55 + 0.12 * Math.sin(var390 * 1.7), 0.12, 0.05, WingGeometry.a(var21, var20, var390 / 5.0 * 0.5), 0.8);
      }

      for (byte var391 = 0; var391 < 8; var391 += 1) {
         int var125 = var391 * 16;
         double var394 = 80 - var125 + (WingGeometry.f(var391 + 30) - 0.5) * 8.0;
         double var398 = Math.toRadians(var394);
         double var401 = 1.05 + WingGeometry.f(var391 + 50) * 0.22 + 0.3 * Math.exp(-a((var394 - 20.0) / 40.0));
         double var403 = Math.sin(var22 * 1.4 + var391 * 1.3) * 0.045;
         double var111 = 0.05 + Math.cos(var398) * var401;
         double var195 = 0.06 + Math.sin(var398) * var401;
         double var277 = var403;
         double var197 = var195 + var277;
         double var281 = 0.05 + WingGeometry.f(var391 + 70) * 0.12;
         double[] var404 = WingGeometry.a(var111, var197, var281);
         double var36 = 0.13 + WingGeometry.f(var391 + 90) * 0.12;
         double[] var126 = var404;
         double var209 = var398 + (WingGeometry.f(var391 + 110) - 0.5) * 0.6 + var22 * 0.0;
         double var335 = var36 * 0.38;
         double var354 = var36 * 0.22;
         int var364 = WingGeometry.a(var20, var21, WingGeometry.f(var391 + 130));
         double var371 = 0.9;
         a(var0, var126, var209, var36, var335, var354, var364, var371);
      }
   }

   private static void a(WingRenderSink var0, double[] var1, double var2, double var4, double var6, double var8, int var10, double var11) {
      double var28 = Math.cos(var2);
      double var30 = Math.sin(var2);
      double var32 = -var30;
      double[] var37 = WingGeometry.a(var1[0] + var28 * var4 * 0.38 + var32 * var6, var1[1] + var30 * var4 * 0.38 + var28 * var6, var1[2] + var8 * 0.3);
      double[] var38 = WingGeometry.a(var1[0] + var28 * var4 * 0.38 - var32 * var6, var1[1] + var30 * var4 * 0.38 - var28 * var6, var1[2] + var8 * 0.3);
      double[] var39 = WingGeometry.a(var1[0] + var28 * var4 * 0.48, var1[1] + var30 * var4 * 0.48, var1[2] + var8);
      double[] var40 = WingGeometry.a(var1[0] + var28 * var4, var1[1] + var30 * var4, var1[2] + var8 * 0.25);
      int var10000 = WingGeometry.b(WingGeometry.c(WingGeometry.d(var10, 0.25), 1.15), var11);
      int var42 = WingGeometry.b(WingGeometry.c(var10, 0.62), var11);
      int var43 = WingGeometry.b(WingGeometry.c(var10, 0.95), var11);
      int var44 = WingGeometry.b(WingGeometry.c(var10, 0.45), var11);
      int var283 = var10000;
      var0.a(var1, var37, var39, var283);
      var0.a(var1, var39, var38, var42);
      var0.a(var37, var40, var39, var43);
      var0.a(var39, var40, var38, var44);
      int var45 = WingGeometry.b(WingGeometry.d(var10, 0.8), 0.75);
      var0.a(WingGeometry.a(var1[0], var1[1], var1[2] + 0.01), WingGeometry.a(var40[0], var40[1], var40[2] + 0.01), var4 * 0.018, var4 * 0.006, var45, var45);
   }

   static void f(WingRenderSink var0) {
      int var18 = var0.a;
      int var19 = var0.b;
      double var20 = i(var0);
      double[] var60 = new double[6];
      double var3 = 1.38;
      var60[0] = var3;
      double var383 = 1.26;
      var60[1] = var383;
      double var385 = 1.12;
      var60[2] = var385;
      double var387 = 0.98;
      var60[3] = var387;
      double var389 = 0.84;
      var60[4] = var389;
      double var391 = 0.7;
      var60[5] = var391;
      double[] var23 = var60;
      double[] var62 = new double[6];
      double var393 = 20.0;
      var62[0] = var393;
      double var395 = 10.0;
      var62[1] = var395;
      double var397 = 0.0;
      var62[2] = var397;
      double var399 = -10.0;
      var62[3] = var399;
      double var401 = -20.0;
      var62[4] = var401;
      double var403 = -32.0;
      var62[5] = var403;
      double[] var24 = var62;
      double[][] var25 = new double[6][];
      double[][] var10000 = new double[6][];
      int var27 = WingGeometry.b(WingGeometry.c(var18, 0.55), 0.6);
      int var28 = WingGeometry.b(var18, 0.84);
      double[] var29 = WingGeometry.a(0.06, 0.04, 0.02);

      for (int var30 = 0; var30 < 6; var30++) {
         double var31 = (5 - var30) / 5.0;
         var25[var30] = WingGeometry.a(var29[0] + 0.62 * var31, var29[1] + 0.06 + 0.66 * var31, 0.02 + 0.004 * var30 + b(0.62 * var31) * 0.5);
      }

      for (byte var1060 = 0; var1060 < 5; var1060 += 1) {
         double[] var1070 = a(var25[var1060], var24[var1060], var23[var1060] * 0.72);
         double[] var1084 = a(var25[var1060 + 1], var24[var1060 + 1], var23[var1060 + 1] * 0.72);
         double[] var273 = var25[var1060];
         double[] var497 = var1084;
         double[] var608 = var25[var1060 + 1];
         int var717 = WingGeometry.b(var19, 0.34);
         int var865 = WingGeometry.b(var19, 0.04);
         int var930 = WingGeometry.b(var19, 0.04);
         int var1020 = WingGeometry.b(var19, 0.34);
         var0.a(var273, var1070, var497, var608, var717, var865, var930, var1020);
      }

      for (byte var1061 = 0; var1061 < 6; var1061 += 1) {
         double var1065 = Math.toRadians(var24[var1061]);
         double var34 = var23[var1061];
         double var36 = Math.cos(var1065);
         double var38 = Math.sin(var1065);
         double var40 = -var38;
         double var42 = var36;
         double[] var44 = var25[var1061];
         double[][] var113 = new double[6][];
         double[] var407 = new double[2];
         double var730 = 0.0;
         var407[0] = var730;
         double var732 = 0.06;
         var407[1] = var732;
         var113[0] = var407;
         double[] var409 = new double[2];
         double var736 = 0.26 * var34;
         var409[0] = var736;
         double var738 = 0.115;
         var409[1] = var738;
         var113[1] = var409;
         double[] var411 = new double[]{var34, 0.0};
         double var742 = 0.02;
         var411[1] = var742;
         var113[2] = var411;
         double[] var413 = new double[2];
         double var746 = 0.86 * var34;
         var413[0] = var746;
         double var748 = -0.125;
         var413[1] = var748;
         var113[3] = var413;
         double[] var415 = new double[2];
         double var752 = 0.26 * var34;
         var415[0] = var752;
         double var754 = -0.105;
         var415[1] = var754;
         var113[4] = var415;
         double[] var417 = new double[2];
         double var756 = 0.0;
         var417[0] = var756;
         double var758 = -0.06;
         var417[1] = var758;
         var113[5] = var417;
         double[][] var45 = var113;
         double[][] var46 = new double[6][];

         for (int var47 = 0; var47 < 6; var47++) {
            double var1078 = var45[var47][0];
            double var1082 = var45[var47][1];
            var46[var47] = WingGeometry.a(var44[0] + var36 * var1078 + var40 * var1082, var44[1] + var38 * var1078 + var42 * var1082, var44[2] + b(var1078));
         }

         var0.a(var46[0], var46[1], var46[4], var46[5], var27, var27, var28, var27);
         var0.a(var46[1], var46[2], var46[3], var46[4], var28, WingGeometry.b(var19, 0.92), WingGeometry.b(var19, 0.72), var28);

         for (byte var1074 = 0; var1074 < 5; var1074 += 1) {
            double var1076 = var1074 / 5.0;
            double var198;
            if (var0.d) {
               var198 = 0.35 + 0.65 * Math.pow(Math.max(0.0, Math.sin(6.283 * (var20 * 0.55 - var1076 * 0.8 + var1061 * 0.17))), 3.0);
            } else {
               var198 = 0.7;
            }

            int var1085 = WingGeometry.b(var19, 0.9);
            double var339 = var198 * 0.85;
            int var51 = WingGeometry.a(var1085, -1, var339);
            var0.a(
               WingGeometry.a(var46[var1074][0], var46[var1074][1], var46[var1074][2] + 0.006),
               WingGeometry.a(var46[var1074 + 1][0], var46[var1074 + 1][1], var46[var1074 + 1][2] + 0.006),
               0.02 + 0.014 * var198,
               0.02 + 0.014 * var198,
               var51,
               var51
            );
         }

         double[] var10001 = WingGeometry.a(var44[0] + var36 * 0.16 * var34, var44[1] + var38 * 0.16 * var34, var44[2] + b(0.16 * var34) + 0.008);
         double[] var10002 = WingGeometry.a(var44[0] + var36 * 0.9 * var34, var44[1] + var38 * 0.9 * var34, var44[2] + b(0.9 * var34) + 0.008);
         int var10005 = WingGeometry.b(WingGeometry.d(var19, 0.7), 0.85);
         double var1021 = 0.95;
         var0.a(var10001, var10002, 0.024, 0.008, var10005, WingGeometry.b(-1, var1021));

         for (byte var1075 = 1; var1075 <= 2; var1075 += 1) {
            double var48 = var34 * (0.3 + 0.22 * var1075);
            double[] var50 = WingGeometry.a(var44[0] + var36 * var48, var44[1] + var38 * var48, var44[2] + b(var48) + 0.01);
            var0.a(WingGeometry.a(var50, -0.024, 0.0, 0.0), WingGeometry.a(var50, 0.0, 0.024, 0.0), WingGeometry.a(var50, 0.024, 0.0, 0.0), WingGeometry.a(var50, 0.0, -0.024, 0.0), -1);
         }
      }

      var0.e = 0.02;

      for (byte var1062 = 0; var1062 < 5; var1062 += 1) {
         var0.a(var25[var1062], var25[var1062 + 1], 0.05, 0.05, WingGeometry.b(WingGeometry.d(var19, 0.55), 0.95), WingGeometry.b(WingGeometry.d(var19, 0.55), 0.95));
      }

      var0.a(var29, var25[5], 0.05, 0.05, WingGeometry.b(WingGeometry.d(var19, 0.55), 0.95), WingGeometry.b(WingGeometry.d(var19, 0.55), 0.95));

      for (byte var1063 = 0; var1063 < 6; var1063 += 1) {
         double[] var1067 = WingGeometry.a(var25[var1063], 0.0, 0.0, 0.03);
         var0.a(WingGeometry.a(var1067, -0.045, 0.0, 0.0), WingGeometry.a(var1067, 0.0, 0.045, 0.0), WingGeometry.a(var1067, 0.045, 0.0, 0.0), WingGeometry.a(var1067, 0.0, -0.045, 0.0), -1);
      }

      var0.e = 0.0;

      for (byte var1064 = 0; var1064 < 6; var1064 += 1) {
         double var1068 = var1064 * Math.PI / 3.0;
         double var1071 = (var1064 + 1) * Math.PI / 3.0;
         double[] var1073 = WingGeometry.a(var29, 0.0, 0.0, 0.03);
         var0.a(
            var1073,
            WingGeometry.a(var1073, Math.cos(var1068) * 0.15, Math.sin(var1068) * 0.15, 0.0),
            WingGeometry.a(var1073, Math.cos(var1071) * 0.15, Math.sin(var1071) * 0.15, 0.0),
            WingGeometry.b(WingGeometry.c(var18, 0.3), 0.95),
            WingGeometry.b(var19, 0.95),
            WingGeometry.b(var19, 0.95)
         );
         double[] var1086 = WingGeometry.a(var1073, Math.cos(var1068) * 0.075, Math.sin(var1068) * 0.075, 0.012);
         double[] var10003 = WingGeometry.a(var1073, Math.cos(var1071) * 0.075, Math.sin(var1071) * 0.075, 0.012);
         double var704 = 0.9;
         var0.a(var1073, var1086, var10003, WingGeometry.b(-1, var704), WingGeometry.b(WingGeometry.d(var19, 0.5), 0.9), WingGeometry.b(WingGeometry.d(var19, 0.5), 0.9));
      }
   }

   private static double[] a(double[] var0, double var1, double var3) {
      double var16 = Math.toRadians(var1);
      return WingGeometry.a(var0[0] + Math.cos(var16) * var3, var0[1] + Math.sin(var16) * var3, var0[2] + b(var3));
   }

   private static double b(double var0) {
      return 0.3 * var0 * var0;
   }

   static void g(WingRenderSink var0) {
      int var23 = var0.a;
      int var24 = var0.b;
      double var25 = i(var0);
      a(var0, WingGeometry.a(0.05, 0.06, 0.0), 1.02, 1.45, 0.32, 0.0, 0.0, var25);
      a(var0, WingGeometry.a(0.05, 0.05, 0.03), 0.42, 1.3, 0.27, 0.03, 1.7, var25);
      a(var0, WingGeometry.a(0.05, 0.04, 0.06), -0.28, 1.08, 0.24, 0.06, 3.1, var25);
      a(var0, WingGeometry.a(0.05, 0.03, 0.09), -0.8, 0.82, 0.17, 0.09, 4.4, var25);

      for (int var27 = 0; var27 < 12; var27++) {
         double var28 = 1.0 - WingGeometry.f(var27 * 3 + 1) * 1.8;
         double var30 = 0.5 + WingGeometry.f(var27 * 3 + 2) * 1.05;
         double var60;
         if (var0.d) {
            var60 = 0.5 + 0.5 * Math.sin(var25 * 3.0 + var27 * 2.1);
         } else {
            var60 = 0.7;
         }

         double var34 = 0.012 + 0.016 * var60;
         double[] var36 = WingGeometry.a(
            0.05 + Math.cos(var28) * var30, 0.05 + Math.sin(var28) * var30 + Math.sin(var25 * 0.8 + var27) * 0.03, 0.04 + WingGeometry.f(var27 * 3) * 0.12
         );
         int var37 = WingGeometry.b(WingGeometry.d(WingGeometry.a(var23, var24, WingGeometry.f(var27 + 5)), 0.8), 0.35 + 0.6 * var60);
         var0.a(WingGeometry.a(var36, -var34, 0.0, 0.0), WingGeometry.a(var36, 0.0, var34 * 2.2, 0.0), WingGeometry.a(var36, var34, 0.0, 0.0), WingGeometry.a(var36, 0.0, -var34 * 2.2, 0.0), var37);
         var0.a(WingGeometry.a(var36, -var34 * 2.2, 0.0, 0.0), WingGeometry.a(var36, 0.0, var34, 0.0), WingGeometry.a(var36, var34 * 2.2, 0.0, 0.0), WingGeometry.a(var36, 0.0, -var34, 0.0), var37);
      }
   }

   private static void a(WingRenderSink var0, double[] var1, double var2, double var4, double var6, double var8, double var10, double var12) {
      double var46 = Math.cos(var2);
      double var48 = Math.sin(var2);
      double var50 = -var48;
      double var52 = var46;
      double[] var81 = new double[7];
      double var17 = -1.0;
      var81[0] = var17;
      double var195 = -0.9;
      var81[1] = var195;
      double var197 = -0.45;
      var81[2] = var197;
      double var199 = 0.0;
      var81[3] = var199;
      double var201 = 0.45;
      var81[4] = var201;
      double var203 = 0.9;
      var81[5] = var203;
      double var205 = 1.0;
      var81[6] = var205;
      double[] var55 = var81;

      for (int var56 = 0; var56 < 9; var56++) {
         double var479 = var56 / 9.0;
         double var482 = (var56 + 1) / 9.0;

         for (int var62 = 0; var62 < var55.length - 1; var62++) {
            double[] var485 = a(var1, var46, var48, var50, var52, var4, var6, var479, var55[var62], var8);
            double[] var486 = a(var1, var46, var48, var50, var52, var4, var6, var479, var55[var62 + 1], var8);
            double[] var487 = a(var1, var46, var48, var50, var52, var4, var6, var482, var55[var62 + 1], var8);
            double[] var19 = a(var1, var46, var48, var50, var52, var4, var6, var482, var55[var62], var8);
            int var259 = a(var0, var479, var55[var62], var10, var12);
            int var261 = a(var0, var479, var55[var62 + 1], var10, var12);
            int var289 = a(var0, var482, var55[var62 + 1], var10, var12);
            int var306 = a(var0, var482, var55[var62], var10, var12);
            var0.a(var485, var486, var487, var19, var259, var261, var289, var306);
         }
      }

      int var478 = WingGeometry.b(WingGeometry.d(WingGeometry.a(var0.a, var0.b, 0.5), 0.75), 0.6);
      double[] var10000 = a(var1, var46, var48, var50, var52, var4, var6, 0.0, 0.0, var8 + 0.006);
      double[] var58 = a(var1, var46, var48, var50, var52, var4, var6, 0.96, 0.0, var8 + 0.006);
      double[] var148 = var10000;
      double var211 = 0.02;
      double var236 = 0.007;
      var0.a(var148, var58, var211, var236, var478, var478);

      for (int var59 = 1; var59 <= 6; var59++) {
         double var60 = var59 / 7.0 * 0.92;

         for (byte var63 = -1; var63 <= 1; var63 += 2) {
            var10000 = a(var1, var46, var48, var50, var52, var4, var6, var60, 0.0, var8 + 0.006);
            double[] var65 = a(var1, var46, var48, var50, var52, var4, var6, Math.min(0.97, var60 + 0.1), var63 * 0.93, var8 + 0.006);
            double[] var155 = var10000;
            double var217 = 0.011;
            double var242 = 0.006;
            int var291 = WingGeometry.b(var478, 0.35);
            var0.a(var155, var65, var217, var242, var478, var291);
         }
      }

      double[] var481 = a(var1, var46, var48, var50, var52, var4, var6, 0.74, 0.85, var8 + 0.008);
      double[] var484 = a(var1, var46, var48, var50, var52, var4, var6, 0.8, 0.85, var8 + 0.008);
      var0.a(var481, var484, 0.03, 0.03, WingGeometry.b(WingGeometry.c(var0.a, 0.3), 0.85), WingGeometry.b(WingGeometry.c(var0.a, 0.3), 0.85));
   }

   private static double[] a(
      double[] var0, double var1, double var3, double var5, double var7, double var9, double var11, double var13, double var15, double var17
   ) {
      double var10000 = Math.pow(Math.sin(Math.PI * Math.pow(Math.min(1.0, Math.max(0.0, var13)), 0.72)), 0.85);
      double var34 = var9 * var13;
      double var70 = var10000;
      double var36 = var11 * var70 * var15;
      return WingGeometry.a(var0[0] + var1 * var34 + var5 * var36, var0[1] + var3 * var34 + var7 * var36, var0[2] + var17 + 0.1 * var13 * var13 * var9);
   }

   private static int a(WingRenderSink var0, double var1, double var3, double var5, double var7) {
      double var24 = 0.5 + 0.5 * Math.sin(var1 * 4.2 + var3 * 1.3 + var7 * 1.3 + var5);
      int var10000 = WingGeometry.a(var0.a, var0.b, var24);
      double var27 = 0.26 + 0.62 * WingGeometry.b((Math.abs(var3) - 0.72) / 0.28) + 0.1 * (1.0 - var1);
      return WingGeometry.b(WingGeometry.d(var10000, 0.18 + 0.12 * var24), var27);
   }

   static void h(WingRenderSink var0) {
      int var10000 = WingGeometry.b(var0.a, 0.85);
      int var19 = WingGeometry.b(var0.b, 0.6);
      double[] var31 = WingGeometry.a(0.05, 0.12, 0.0);
      double[] var35 = WingGeometry.a(0.9, 0.34, 0.55);
      double[] var41 = WingGeometry.a(0.6, -0.6, 0.4);
      double[] var49 = WingGeometry.a(0.05, -0.4, 0.0);
      int var57 = var10000;
      var0.a(var31, var35, var41, var49, var57);
      var0.a(WingGeometry.a(0.05, 0.05, 0.0), WingGeometry.a(0.55, 0.16, 0.34), WingGeometry.a(0.4, -0.42, 0.28), WingGeometry.a(0.05, -0.28, 0.0), var19);
   }
}
