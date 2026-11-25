package need.clarity.modules.visual.player_model;

import java.util.Arrays;

final class PlayerModelMeshBuilder {
   private static final double a = Math.PI * 2;
   private double b = 0.0;
   private int c = -16119286;
   private final double[] d = need.clarity.modules.visual.player_model.AffineMatrix3x4.a();
   private float[] e = new float[12288];
   private int[] f = new int[4096];
   private int g;
   private final double[] h = new double[12];
   private final double[] i = new double[12];
   private final int[] j = new int[4];

   void a() {
      this.g = 0;
      this.b = 0.0;
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(this.d);
   }

   PlayerModelMesh b() {
      PlayerModelMesh var10;
      if (this.g == 0) {
         var10 = need.clarity.modules.visual.player_model.PlayerModelMesh.a;
      } else {
         float[] var12 = Arrays.copyOf(this.e, this.g * 3);
         int[] var17 = Arrays.copyOf(this.f, this.g);
         var10 = new PlayerModelMesh(var12, var17);
      }

      this.g = 0;
      return var10;
   }

   void a(int var1) {
      this.c = var1;
   }

   void a(double var1, double var3, double var5) {
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(this.d, var1, var3, var5);
   }

   void a(double var1, Runnable var3) {
      this.b = var1;

      try {
         var3.run();
      } catch (Throwable var4) {
         this.b = 0.0;
         throw var4;
      }

      this.b = 0.0;
      var3.run();
   }

   private void a(int var1, double var2, double var4, double var6, double var8, double var10, double var12, int var14) {
      int var19 = var1 * 3;
      this.h[var19] = var2;
      this.h[var19 + 1] = var4;
      this.h[var19 + 2] = var6;
      this.i[var19] = var8;
      this.i[var19 + 1] = var10;
      this.i[var19 + 2] = var12;
      this.j[var1] = var14;
   }

   private void c() {
      double var7 = this.h[6] - this.h[0];
      double var9 = this.h[7] - this.h[1];
      double var11 = this.h[8] - this.h[2];
      double var13 = this.h[9] - this.h[3];
      double var15 = this.h[10] - this.h[4];
      double var17 = this.h[11] - this.h[5];
      double var19 = var9 * var17 - var11 * var15;
      double var21 = var11 * var13 - var7 * var17;
      double var23 = var7 * var15 - var9 * var13;
      if (!(var19 * var19 + var21 * var21 + var23 * var23 < 1.0E-22)) {
         double var10000 = this.i[0] + this.i[3] + this.i[6] + this.i[9];
         double var27 = this.i[1] + this.i[4] + this.i[7] + this.i[10];
         double var29 = this.i[2] + this.i[5] + this.i[8] + this.i[11];
         double var255 = var10000;
         boolean var134;
         if (var19 * var255 + var21 * var27 + var23 * var29 >= 0.0) {
            var134 = true;
         } else {
            var134 = false;
         }

         boolean var148;
         if (this.b > 0.0) {
            var148 = true;
         } else {
            var148 = false;
         }

         if (var134 == var148) {
            this.b(0);
            this.b(1);
            this.b(2);
            this.b(3);
         } else {
            this.b(0);
            this.b(3);
            this.b(2);
            this.b(1);
         }
      }
   }

   private void b(int var1) {
      if (this.g == this.f.length) {
         this.e = Arrays.copyOf(this.e, this.g * 6);
         this.f = Arrays.copyOf(this.f, this.g * 2);
      }

      int var12 = var1 * 3;
      double var13 = this.h[var12];
      double var15 = this.h[var12 + 1];
      double var17 = this.h[var12 + 2];
      this.e[this.g * 3] = (float)need.clarity.modules.visual.player_model.AffineMatrix3x4.c(this.d, var13, var15, var17);
      this.e[this.g * 3 + 1] = (float)need.clarity.modules.visual.player_model.AffineMatrix3x4.d(this.d, var13, var15, var17);
      this.e[this.g * 3 + 2] = (float)need.clarity.modules.visual.player_model.AffineMatrix3x4.e(this.d, var13, var15, var17);
      int[] var43 = this.f;
      int var71 = this.g;
      int var107;
      if (this.b > 0.0) {
         var107 = this.c;
      } else {
         var107 = this.j[var1];
      }

      var43[var71] = var107;
      int var73 = this.g + 1;
      this.g = var73;
   }

   void a(double var1, double var3, double var5, double var7, int var9, int var10, int var11) {
      this.a(var1, var3, var5, var7, var7, var7, var9, var10, var11);
   }

   void a(double var1, double var3, double var5, double var7, double var9, double var11, int var13, int var14, int var15) {
      double var39 = this.b;
      double var256 = var7 + var39;
      double var258 = var9 + var39;
      double var260 = var11 + var39;

      for (int var41 = 0; var41 < var14; var41++) {
         double var42 = (-Math.PI / 2) + Math.PI * var41 / var14;
         double var44 = (-Math.PI / 2) + Math.PI * (var41 + 1) / var14;
         double var46 = Math.cos(var42);
         double var48 = Math.sin(var42);
         double var50 = Math.cos(var44);
         double var52 = Math.sin(var44);

         for (int var54 = 0; var54 < var13; var54++) {
            double var55 = var54 * (Math.PI * 2) / var13;
            double var57 = (var54 + 1) * (Math.PI * 2) / var13;
            double var59 = Math.cos(var55);
            double var61 = Math.sin(var55);
            double var63 = Math.cos(var57);
            double var65 = Math.sin(var57);
            this.a(0, var1, var3, var5, var256, var258, var260, var46, var48, var59, var61, var15);
            this.a(1, var1, var3, var5, var256, var258, var260, var46, var48, var63, var65, var15);
            this.a(2, var1, var3, var5, var256, var258, var260, var50, var52, var63, var65, var15);
            this.a(3, var1, var3, var5, var256, var258, var260, var50, var52, var59, var61, var15);
            this.c();
         }
      }
   }

   private void a(
      int var1,
      double var2,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      double var16,
      double var18,
      double var20,
      int var22
   ) {
      double var40 = var14 * var18;
      double var44 = var14 * var20;
      this.a(var1, var2 + var8 * var40, var4 + var10 * var16, var6 + var12 * var44, var40 / var8, var16 / var10, var44 / var12, var22);
   }

   void a(double var1, double var3, double var5, int var7, int var8) {
      double var24 = this.b;
      double var353 = var1 - var24;
      double var355 = var3 + var24;
      double var357 = var5 + var24;

      for (int var26 = 0; var26 < var7; var26++) {
         double var27 = var26 * (Math.PI * 2) / var7;
         double var29 = (var26 + 1) * (Math.PI * 2) / var7;
         double var31 = Math.cos(var27);
         double var33 = Math.sin(var27);
         double var35 = Math.cos(var29);
         double var37 = Math.sin(var29);
         double var130 = var357 * var31;
         double var214 = var357 * var33;
         double var19 = 0.0;
         this.a(0, var130, var353, var214, var31, var19, var33, var8);
         double var134 = var357 * var35;
         double var218 = var357 * var37;
         double var298 = 0.0;
         this.a(1, var134, var353, var218, var35, var298, var37, var8);
         double var138 = var357 * var35;
         double var222 = var357 * var37;
         double var300 = 0.0;
         this.a(2, var138, var355, var222, var35, var300, var37, var8);
         double var142 = var357 * var31;
         double var226 = var357 * var33;
         double var302 = 0.0;
         this.a(3, var142, var355, var226, var31, var302, var33, var8);
         this.c();
         double var144 = 0.0;
         double var228 = 0.0;
         double var270 = 0.0;
         double var304 = -1.0;
         double var326 = 0.0;
         this.a(0, var144, var353, var228, var270, var304, var326, var8);
         double var148 = var357 * var35;
         double var232 = var357 * var37;
         double var274 = 0.0;
         double var306 = -1.0;
         double var328 = 0.0;
         this.a(1, var148, var353, var232, var274, var306, var328, var8);
         double var152 = var357 * var31;
         double var236 = var357 * var33;
         double var278 = 0.0;
         double var308 = -1.0;
         double var330 = 0.0;
         this.a(2, var152, var353, var236, var278, var308, var330, var8);
         double var156 = var357 * var31;
         double var240 = var357 * var33;
         double var282 = 0.0;
         double var310 = -1.0;
         double var332 = 0.0;
         this.a(3, var156, var353, var240, var282, var310, var332, var8);
         this.c();
         double var158 = 0.0;
         double var242 = 0.0;
         double var284 = 0.0;
         double var312 = 1.0;
         double var334 = 0.0;
         this.a(0, var158, var355, var242, var284, var312, var334, var8);
         double var162 = var357 * var31;
         double var246 = var357 * var33;
         double var288 = 0.0;
         double var314 = 1.0;
         double var336 = 0.0;
         this.a(1, var162, var355, var246, var288, var314, var336, var8);
         double var166 = var357 * var35;
         double var250 = var357 * var37;
         double var292 = 0.0;
         double var316 = 1.0;
         double var338 = 0.0;
         this.a(2, var166, var355, var250, var292, var316, var338, var8);
         double var170 = var357 * var35;
         double var254 = var357 * var37;
         double var296 = 0.0;
         double var318 = 1.0;
         double var340 = 0.0;
         this.a(3, var170, var355, var254, var296, var318, var340, var8);
         this.c();
      }
   }

   void a(double[][] var1, double var2, int var4) {
      for (int var22 = 0; var22 + 1 < var1.length; var22++) {
         double[] var23 = var1[var22];
         double[] var24 = var1[var22 + 1];
         double var48 = var23[0] - var2 / 2.0;
         double var71 = var23[1];
         double var98 = var23[2];
         double var15 = 0.0;
         double var17 = 0.0;
         double var19 = 1.0;
         this.a(0, var48, var71, var98, var15, var17, var19, var4);
         double var53 = var23[0] + var2 / 2.0;
         double var78 = var23[1];
         double var103 = var23[2];
         double var118 = 0.0;
         double var124 = 0.0;
         double var130 = 1.0;
         this.a(1, var53, var78, var103, var118, var124, var130, var4);
         double var58 = var24[0] + var2 / 2.0;
         double var85 = var24[1];
         double var108 = var24[2];
         double var120 = 0.0;
         double var126 = 0.0;
         double var132 = 1.0;
         this.a(2, var58, var85, var108, var120, var126, var132, var4);
         double var63 = var24[0] - var2 / 2.0;
         double var92 = var24[1];
         double var113 = var24[2];
         double var122 = 0.0;
         double var128 = 0.0;
         double var134 = 1.0;
         this.a(3, var63, var92, var113, var122, var128, var134, var4);
         this.c();
      }
   }
}
