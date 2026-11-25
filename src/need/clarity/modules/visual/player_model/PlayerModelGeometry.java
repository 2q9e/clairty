package need.clarity.modules.visual.player_model;

import need.clarity.util.OpaqueControlFlow;

public final class PlayerModelGeometry {
   private static final int k = -423139;
   private static final int l = -2594292;
   private static final int m = -9551068;
   private static final int n = -405080;
   private static final int o = -1;
   private static final int p = -16119286;
   private static final double q = 0.024;
   private static final double r = 0.27;
   private static final double s = 0.1;
   private static final double t = 0.27;
   private static final double u = 0.3;
   private static final double v = 0.4;
   private static final double w = 0.28;
   private static final double x = 0.4;
   private static final double y = 0.3;
   private static final double z = 0.28;
   public static final int a = 0;
   public static final int b = 1;
   public static final int c = 2;
   public static final int d = 3;
   public static final int e = 4;
   public static final int f = 5;
   public static final int g = 6;
   private static final int A = 0;
   private static final int B = 1;
   private static final int C = 2;
   private static final int D = 3;
   private static final int E = 4;
   private static final int F = 5;
   static final double h = 0.3;
   static final double i = 0.28;
   private static PlayerModelMesh[] G;
   static final double[][] j;

   private PlayerModelGeometry() {
   }

   public static PlayerModelMesh[] a() {
      PlayerModelMesh[] var21 = G;
      if (var21 != null) {
         return var21;
      } else {
         PlayerModelMeshBuilder var38 = new PlayerModelMeshBuilder();
         PlayerModelMeshBuilder var22 = var38;
         var38.a(-16119286);
         PlayerModelMesh[] var243 = new PlayerModelMesh[5];
         var38.a();
         double var23 = 0.19;
         double var25 = 0.24;
         double var27 = 0.21;
         var38.a(0.024, () -> var38.a(0.0, var23, 0.0, 0.27, var25, var27, 20, 12, -423139));
         double[][] var30 = new double[9][];

         for (int var31 = 0; var31 <= 8; var31++) {
            double var32 = var23 - 0.2 + 0.36 * var31 / 8;
            double var35 = (var32 - var23) / var25;
            double[] var153 = new double[3];
            double var6 = 0.0;
            var153[0] = var6;
            var153[1] = var32;
            double var217 = var27 * Math.sqrt(Math.max(0.0, 1.0 - var35 * var35)) + 0.006;
            var153[2] = var217;
            var30[var31] = var153;
         }

         var38.a(var30, 0.014, -16119286);
         PlayerModelMesh var157 = var38.b();
         var243[0] = var157;
         var38.a();
         var38.a(0.0, 0.28, 0.0);
         var38.a(0.024, () -> var38.a(0.0, 0.0, 0.0, 0.38, 0.36, 0.36, 24, 14, -423139));
         PlayerModelMesh var159 = var38.b();
         var243[1] = var159;
         var38.a();
         var38.a(0.0, 0.28, 0.0);
         double var244 = -0.01;
         var38.a(0.016, () -> var38.a(0.0, var244, 0.27, 0.255, 0.175, 0.095, 18, 10, -2594292));
         var38.a(0.014, () -> var38.a(0.0, var244, 0.29, 0.185, 0.12, 0.09, 16, 10, -405080));

         for (byte var34 = -1; var34 <= 1; var34 += 2) {
            double var247 = var34 * 0.088;
            var22.a(0.01, () -> var22.a(var247, var244 + 0.005, 0.31, 0.082, 0.088, 0.07, 12, 8, -1));
         }

         for (byte var246 = -1; var246 <= 1; var246 += 2) {
            var22.a(var246 * 0.068, var244 + 0.005, 0.376, 0.02, 8, 5, -16119286);
         }

         PlayerModelMesh var163 = var22.b();
         var243[2] = var163;
         var22.a();
         var22.a(0.024, () -> var22.a(0.0, -0.13, 0.0, 0.075, 0.155, 0.075, 12, 8, -423139));
         var22.a(0.024, () -> var22.a(0.0, -0.3, 0.0, 0.085, 12, 8, -9551068));
         PlayerModelMesh var165 = var22.b();
         var243[3] = var165;
         var22.a();
         var22.a(0.024, () -> var22.a(-0.19, 0.02, 0.09, 12, -423139));
         var22.a(0.024, () -> var22.a(0.0, -0.215, 0.04, 0.1, 0.055, 0.15, 12, 8, -9551068));
         PlayerModelMesh var167 = var22.b();
         var243[4] = var167;
         G = var243;
         return var243;
      }
   }

   public static void a(double var0, double var2, double var4, boolean var6, double var7, double var9, double[][] var11) {
      double var31 = Math.sin(var0) * var2 * 0.7;
      double var71;
      if (var6) {
         var71 = 0.4;
      } else {
         var71 = 0.0;
      }

      double var35 = Math.sin(var4 * Math.PI);
      double[] var37 = var11[0];
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(var37, 0.0, 0.27, 0.0);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(var37, var71);
      double[] var38 = var11[1];
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(var38, 0.0, 0.27 + 0.4 * Math.cos(var71), 0.4 * Math.sin(var71));
      need.clarity.modules.visual.player_model.AffineMatrix3x4.c(var38, var7);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(var38, var9);
      a(var37, var11[2], 0.27, 0.28, -var31 - var35 * 1.6);
      a(var37, var11[3], -0.27, -0.28, var31);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(var11[4], 0.1, 0.27, 0.0);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(var11[4], var31);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(var11[5], -0.1, 0.27, 0.0);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(var11[5], -var31);
   }

   private static void a(double[] var0, double[] var1, double var2, double var4, double var6) {
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(var0, var1);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(var1, var2, 0.3, 0.0);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.d(var1, var4);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(var1, var6);
   }

   public static void a(double[] var0, double[] var1) {
      double var33 = need.clarity.modules.visual.player_model.AffineMatrix3x4.c(var0, 0.0, -0.3, 0.0);
      var1[0] = var33;
      double var36 = need.clarity.modules.visual.player_model.AffineMatrix3x4.d(var0, 0.0, -0.3, 0.0);
      var1[1] = var36;
      double var39 = need.clarity.modules.visual.player_model.AffineMatrix3x4.e(var0, 0.0, -0.3, 0.0);
      var1[2] = var39;
      double var42 = var0[0];
      var1[3] = var42;
      double var45 = var0[4];
      var1[4] = var45;
      double var48 = var0[8];
      var1[5] = var48;
      double var51 = var0[1];
      var1[6] = var51;
      double var54 = var0[5];
      var1[7] = var54;
      double var57 = var0[9];
      var1[8] = var57;
      double var60 = var0[2];
      var1[9] = var60;
      double var63 = var0[6];
      var1[10] = var63;
      double var66 = var0[10];
      var1[11] = var66;
   }

   static PlayerModelMesh a(int var0) {
      PlayerModelMesh[] var3 = a();

      return switch (OpaqueControlFlow.transformSwitchKey(var0 ^ 1892807309)) {
         case 177648928 -> var3[0];
         case 177648930, 177648932 -> var3[3];
         case 177648958 -> var3[1];
         default -> var3[4];
      };
   }

   static PlayerModelMesh b() {
      return a()[2];
   }

   static {
      double[][] var6 = new double[6][];
      double[] var12 = new double[3];
      double var4 = 0.0;
      var12[0] = var4;
      double var36 = 0.47000000000000003;
      var12[1] = var36;
      double var38 = 0.0;
      var12[2] = var38;
      var6[0] = var12;
      Object var13 = null;
      var6[1] = (double[])var13;
      double[] var15 = new double[3];
      double var40 = 0.27;
      var15[0] = var40;
      double var42 = 0.47000000000000003;
      var15[1] = var42;
      double var44 = 0.0;
      var15[2] = var44;
      var6[2] = var15;
      double[] var17 = new double[3];
      double var46 = -0.27;
      var17[0] = var46;
      double var48 = 0.47000000000000003;
      var17[1] = var48;
      double var50 = 0.0;
      var17[2] = var50;
      var6[3] = var17;
      double[] var19 = new double[3];
      double var52 = 0.1;
      var19[0] = var52;
      double var54 = 0.13;
      var19[1] = var54;
      double var56 = 0.0;
      var19[2] = var56;
      var6[4] = var19;
      double[] var21 = new double[3];
      double var58 = -0.1;
      var21[0] = var58;
      double var60 = 0.13;
      var21[1] = var60;
      double var62 = 0.0;
      var21[2] = var62;
      var6[5] = var21;
      j = var6;
   }
}
