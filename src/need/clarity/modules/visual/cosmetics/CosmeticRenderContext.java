package need.clarity.modules.visual.cosmetics;

import java.util.ArrayDeque;
import java.util.function.Predicate;

public class CosmeticRenderContext {
   public final int a;
   public final int b;
   public final double c;
   public final boolean d;
   public double e;
   public double[] f;
   public Predicate<double[][]> g;
   protected final CosmeticSink h;
   protected final double i;
   private CosmeticTransform j = CosmeticTransform.a();
   private double k = 1.0;
   private boolean l = false;
   private double[] m = e();
   private final ArrayDeque<double[]> n;

   public CosmeticRenderContext(CosmeticSink var1, int var2, int var3, double var4, double var6, boolean var8) {
      ArrayDeque var26 = new ArrayDeque();
      this.n = var26;
      this.h = var1;
      this.a = var2 | 0xFF000000;
      this.b = var3 | 0xFF000000;
      this.i = var4;
      this.c = var6;
      this.d = var8;
   }

   private static double[] e() {
      double[] var4 = new double[12];
      double var2 = 1.0;
      var4[0] = var2;
      double var16 = 0.0;
      var4[1] = var16;
      double var18 = 0.0;
      var4[2] = var18;
      double var20 = 0.0;
      var4[3] = var20;
      double var22 = 1.0;
      var4[4] = var22;
      double var24 = 0.0;
      var4[5] = var24;
      double var26 = 0.0;
      var4[6] = var26;
      double var28 = 0.0;
      var4[7] = var28;
      double var30 = 1.0;
      var4[8] = var30;
      double var32 = 0.0;
      var4[9] = var32;
      double var34 = 0.0;
      var4[10] = var34;
      double var36 = 0.0;
      var4[11] = var36;
      return var4;
   }

   public void a(CosmeticTransform var1, double var2) {
      this.j = var1;
      this.k = var2;
      this.m = e();
      this.n.clear();
      this.l = false;
   }

   public double a() {
      return this.k;
   }

   public CosmeticRenderContext a(boolean var1) {
      this.l = var1;
      return this;
   }

   public CosmeticRenderContext b() {
      this.n.push((double[])this.m.clone());
      return this;
   }

   public CosmeticRenderContext c() {
      this.m = this.n.pop();
      return this;
   }

   public CosmeticRenderContext a(double var1, double var3, double var5) {
      double[] var16 = this.m;
      double var26 = var16[9] + (this.m[0] * var1 + this.m[1] * var3 + this.m[2] * var5);
      var16[9] = var26;
      double[] var18 = this.m;
      double var30 = var18[10] + (this.m[3] * var1 + this.m[4] * var3 + this.m[5] * var5);
      var18[10] = var30;
      double[] var20 = this.m;
      double var34 = var20[11] + (this.m[6] * var1 + this.m[7] * var3 + this.m[8] * var5);
      var20[11] = var34;
      return this;
   }

   public CosmeticRenderContext a(double var1) {
      for (int var7 = 0; var7 < 9; var7++) {
         double[] var11 = this.m;
         double var15 = var11[var7] * var1;
         var11[var7] = var15;
      }

      return this;
   }

   public CosmeticRenderContext b(double var1) {
      double var9 = Math.cos(var1);
      double var11 = Math.sin(var1);
      double[] var21 = new double[9];
      var21[0] = var9;
      double var30 = 0.0;
      var21[1] = var30;
      var21[2] = var11;
      double var34 = 0.0;
      var21[3] = var34;
      double var36 = 1.0;
      var21[4] = var36;
      double var38 = 0.0;
      var21[5] = var38;
      double var42 = -var11;
      var21[6] = var42;
      double var44 = 0.0;
      var21[7] = var44;
      var21[8] = var9;
      return this.b(var21);
   }

   public CosmeticRenderContext c(double var1) {
      double var9 = Math.cos(var1);
      double var11 = Math.sin(var1);
      double[] var21 = new double[9];
      double var7 = 1.0;
      var21[0] = var7;
      double var30 = 0.0;
      var21[1] = var30;
      double var32 = 0.0;
      var21[2] = var32;
      double var34 = 0.0;
      var21[3] = var34;
      var21[4] = var9;
      double var40 = -var11;
      var21[5] = var40;
      double var42 = 0.0;
      var21[6] = var42;
      var21[7] = var11;
      var21[8] = var9;
      return this.b(var21);
   }

   public CosmeticRenderContext d(double var1) {
      double var9 = Math.cos(var1);
      double var11 = Math.sin(var1);
      double[] var21 = new double[9];
      var21[0] = var9;
      double var32 = -var11;
      var21[1] = var32;
      double var34 = 0.0;
      var21[2] = var34;
      var21[3] = var11;
      var21[4] = var9;
      double var40 = 0.0;
      var21[5] = var40;
      double var42 = 0.0;
      var21[6] = var42;
      double var44 = 0.0;
      var21[7] = var44;
      double var46 = 1.0;
      var21[8] = var46;
      return this.b(var21);
   }

   private CosmeticRenderContext b(double... var1) {
      double[] var11 = new double[12];

      for (int var12 = 0; var12 < 3; var12++) {
         for (int var13 = 0; var13 < 3; var13++) {
            var11[var12 * 3 + var13] = this.m[var12 * 3] * var1[var13] + this.m[var12 * 3 + 1] * var1[3 + var13] + this.m[var12 * 3 + 2] * var1[6 + var13];
         }
      }

      double var46 = this.m[9];
      var11[9] = var46;
      double var50 = this.m[10];
      var11[10] = var50;
      double var54 = this.m[11];
      var11[11] = var54;
      this.m = var11;
      return this;
   }

   public double[] d() {
      if (this.f != null && this.k != 0.0) {
         double var18 = this.f[0] - this.j.a;
         double var20 = this.f[1] - this.j.b;
         double var22 = this.f[2] - this.j.c;
         double var24 = 1.0 / this.k;
         double var26 = (this.j.d * var18 + this.j.e * var20 + this.j.f * var22) * var24;
         double var28 = (this.j.g * var18 + this.j.h * var20 + this.j.i * var22) * var24;
         double var30 = (this.j.j * var18 + this.j.k * var20 + this.j.l * var22) * var24;
         if (this.l) {
            var26 = -var26;
         }

         double var523 = var26 - this.m[9];
         double var525 = var28 - this.m[10];
         double var527 = var30 - this.m[11];
         double var32 = this.m[0];
         double var34 = this.m[1];
         double var36 = this.m[2];
         double var38 = this.m[3];
         double var40 = this.m[4];
         double var42 = this.m[5];
         double var44 = this.m[6];
         double var46 = this.m[7];
         double var48 = this.m[8];
         double var50 = var32 * (var40 * var48 - var42 * var46) - var34 * (var38 * var48 - var42 * var44) + var36 * (var38 * var46 - var40 * var44);
         if (Math.abs(var50) < 1.0E-12) {
            return null;
         } else {
            double var52 = 1.0 / var50;
            double[] var189 = new double[3];
            double var313 = ((var40 * var48 - var42 * var46) * var523 + (var36 * var46 - var34 * var48) * var525 + (var34 * var42 - var36 * var40) * var527)
               * var52;
            var189[0] = var313;
            double var327 = ((var42 * var44 - var38 * var48) * var523 + (var32 * var48 - var36 * var44) * var525 + (var36 * var38 - var32 * var42) * var527)
               * var52;
            var189[1] = var327;
            double var341 = ((var38 * var46 - var40 * var44) * var523 + (var34 * var44 - var32 * var46) * var525 + (var32 * var40 - var34 * var38) * var527)
               * var52;
            var189[2] = var341;
            return var189;
         }
      } else {
         return null;
      }
   }

   public double a(double[] var1, double[] var2) {
      double[] var10 = this.d();
      if (var10 == null) {
         return 0.5;
      } else {
         double var11 = var10[0] - var1[0];
         double var13 = var10[1] - var1[1];
         double var15 = var10[2] - var1[2];
         double var17 = Math.sqrt(var11 * var11 + var13 * var13 + var15 * var15);
         double var19 = Math.sqrt(var2[0] * var2[0] + var2[1] * var2[1] + var2[2] * var2[2]);
         return !(var17 < 1.0E-9) && !(var19 < 1.0E-9) ? Math.abs((var11 * var2[0] + var13 * var2[1] + var15 * var2[2]) / (var17 * var19)) : 0.5;
      }
   }

   public double[] a(double[] var1) {
      double var9 = this.m[0] * var1[0] + this.m[1] * var1[1] + this.m[2] * var1[2] + this.m[9];
      double var11 = this.m[3] * var1[0] + this.m[4] * var1[1] + this.m[5] * var1[2] + this.m[10];
      double var13 = this.m[6] * var1[0] + this.m[7] * var1[1] + this.m[8] * var1[2] + this.m[11];
      if (this.l) {
         var9 = -var9;
      }

      return this.j.a(var9 * this.k, var11 * this.k, var13 * this.k);
   }

   protected final int a(int var1) {
      int var10;
      if (this.i >= 0.999) {
         var10 = var1;
      } else {
         var10 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1, this.i);
      }

      return var10;
   }

   public void a(double[] var1, double[] var2, double[] var3, double[] var4, int var5, int var6, int var7, int var8) {
      double[] var18 = this.a(var1);
      double[] var19 = this.a(var2);
      double[] var20 = this.a(var3);
      double[] var21 = this.a(var4);
      if (this.g != null) {
         double[][] var40 = new double[][]{var18, var19, var20, var21};
         if (!this.g.test(var40)) {
            return;
         }
      }

      this.h.quad(var18, var19, var20, var21, this.a(var5), this.a(var6), this.a(var7), this.a(var8));
   }

   public void a(double[] var1, double[] var2, double[] var3, double[] var4, int var5) {
      this.a(var1, var2, var3, var4, var5, var5, var5, var5);
   }

   public void a(double[] var1, double[] var2, double[] var3, int var4, int var5, int var6) {
      this.a(var1, var2, var3, var3, var4, var5, var6, var6);
   }

   public void a(double[] var1, double[] var2, double[] var3, int var4) {
      this.a(var1, var2, var3, var4, var4, var4);
   }

   public void a(double[] var1, double[] var2, double var3, double var5, int var7, int var8) {
      double var26 = var2[0] - var1[0];
      double var28 = var2[1] - var1[1];
      double var30 = Math.sqrt(var26 * var26 + var28 * var28);
      if (!(var30 < 1.0E-9)) {
         double var32 = -var28 / var30;
         double var34 = var26 / var30;

         for (byte var36 = -1; var36 <= 1; var36 += 2) {
            double var37 = this.e + 0.005 * var36;
            this.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1[0] + var32 * var3 * 0.5, var1[1] + var34 * var3 * 0.5, var1[2] + var37),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1[0] - var32 * var3 * 0.5, var1[1] - var34 * var3 * 0.5, var1[2] + var37),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var2[0] - var32 * var5 * 0.5, var2[1] - var34 * var5 * 0.5, var2[2] + var37),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var2[0] + var32 * var5 * 0.5, var2[1] + var34 * var5 * 0.5, var2[2] + var37),
               var7,
               var7,
               var8,
               var8
            );
         }
      }
   }
}
