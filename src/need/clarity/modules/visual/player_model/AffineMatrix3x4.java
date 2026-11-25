package need.clarity.modules.visual.player_model;

public final class AffineMatrix3x4 {
   private static final double[] a = new double[12];

   private AffineMatrix3x4() {
   }

   public static double[] a() {
      double[] var4 = new double[12];
      double var2 = 1.0;
      var4[0] = var2;
      double var16 = 0.0;
      var4[1] = var16;
      double var18 = 0.0;
      var4[2] = var18;
      double var20 = 0.0;
      var4[3] = var20;
      double var22 = 0.0;
      var4[4] = var22;
      double var24 = 1.0;
      var4[5] = var24;
      double var26 = 0.0;
      var4[6] = var26;
      double var28 = 0.0;
      var4[7] = var28;
      double var30 = 0.0;
      var4[8] = var30;
      double var32 = 0.0;
      var4[9] = var32;
      double var34 = 1.0;
      var4[10] = var34;
      double var36 = 0.0;
      var4[11] = var36;
      return var4;
   }

   public static void a(double[] var0) {
      double var3 = 1.0;
      var0[0] = var3;
      double var27 = 0.0;
      var0[1] = var27;
      double var29 = 0.0;
      var0[2] = var29;
      double var31 = 0.0;
      var0[3] = var31;
      double var33 = 0.0;
      var0[4] = var33;
      double var35 = 1.0;
      var0[5] = var35;
      double var37 = 0.0;
      var0[6] = var37;
      double var39 = 0.0;
      var0[7] = var39;
      double var41 = 0.0;
      var0[8] = var41;
      double var43 = 0.0;
      var0[9] = var43;
      double var45 = 1.0;
      var0[10] = var45;
      double var47 = 0.0;
      var0[11] = var47;
   }

   public static void a(double[] var0, double[] var1) {
      System.arraycopy(var0, 0, var1, 0, 12);
   }

   public static void a(double[] var0, double[] var1, double[] var2) {
      double[] var11 = a;

      for (int var12 = 0; var12 < 3; var12++) {
         int var13 = var12 * 4;
         double var14 = var0[var13];
         double var16 = var0[var13 + 1];
         double var18 = var0[var13 + 2];
         var11[var13] = var14 * var1[0] + var16 * var1[4] + var18 * var1[8];
         var11[var13 + 1] = var14 * var1[1] + var16 * var1[5] + var18 * var1[9];
         var11[var13 + 2] = var14 * var1[2] + var16 * var1[6] + var18 * var1[10];
         var11[var13 + 3] = var14 * var1[3] + var16 * var1[7] + var18 * var1[11] + var0[var13 + 3];
      }

      System.arraycopy(var11, 0, var2, 0, 12);
   }

   public static void a(double[] var0, double var1, double var3, double var5) {
      double var22 = var0[3] + (var0[0] * var1 + var0[1] * var3 + var0[2] * var5);
      var0[3] = var22;
      double var26 = var0[7] + (var0[4] * var1 + var0[5] * var3 + var0[6] * var5);
      var0[7] = var26;
      double var30 = var0[11] + (var0[8] * var1 + var0[9] * var3 + var0[10] * var5);
      var0[11] = var30;
   }

   public static void a(double[] var0, double var1) {
      double var25 = var0[0] * var1;
      var0[0] = var25;
      double var29 = var0[1] * var1;
      var0[1] = var29;
      double var33 = var0[2] * var1;
      var0[2] = var33;
      double var37 = var0[4] * var1;
      var0[4] = var37;
      double var41 = var0[5] * var1;
      var0[5] = var41;
      double var45 = var0[6] * var1;
      var0[6] = var45;
      double var49 = var0[8] * var1;
      var0[8] = var49;
      double var53 = var0[9] * var1;
      var0[9] = var53;
      double var57 = var0[10] * var1;
      var0[10] = var57;
   }

   public static void b(double[] var0, double var1) {
      if (var1 != 0.0) {
         double var12 = Math.cos(var1);
         double var14 = Math.sin(var1);

         for (byte var16 = 0; var16 < 12; var16 += 4) {
            double var17 = var0[var16 + 1];
            double var19 = var0[var16 + 2];
            var0[var16 + 1] = var17 * var12 + var19 * var14;
            var0[var16 + 2] = -var17 * var14 + var19 * var12;
         }
      }
   }

   public static void c(double[] var0, double var1) {
      if (var1 != 0.0) {
         double var12 = Math.cos(var1);
         double var14 = Math.sin(var1);

         for (byte var16 = 0; var16 < 12; var16 += 4) {
            double var17 = var0[var16];
            double var19 = var0[var16 + 2];
            var0[var16] = var17 * var12 - var19 * var14;
            var0[var16 + 2] = var17 * var14 + var19 * var12;
         }
      }
   }

   public static void d(double[] var0, double var1) {
      if (var1 != 0.0) {
         double var12 = Math.cos(var1);
         double var14 = Math.sin(var1);

         for (byte var16 = 0; var16 < 12; var16 += 4) {
            double var17 = var0[var16];
            double var19 = var0[var16 + 1];
            var0[var16] = var17 * var12 + var19 * var14;
            var0[var16 + 1] = -var17 * var14 + var19 * var12;
         }
      }
   }

   public static void b(double[] var0, double var1, double var3, double var5) {
      a(var0);
      var0[3] = var1;
      var0[7] = var3;
      var0[11] = var5;
   }

   public static double c(double[] var0, double var1, double var3, double var5) {
      return var0[0] * var1 + var0[1] * var3 + var0[2] * var5 + var0[3];
   }

   public static double d(double[] var0, double var1, double var3, double var5) {
      return var0[4] * var1 + var0[5] * var3 + var0[6] * var5 + var0[7];
   }

   public static double e(double[] var0, double var1, double var3, double var5) {
      return var0[8] * var1 + var0[9] * var3 + var0[10] * var5 + var0[11];
   }
}
