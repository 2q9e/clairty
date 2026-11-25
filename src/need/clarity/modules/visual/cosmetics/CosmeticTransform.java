package need.clarity.modules.visual.cosmetics;

public final class CosmeticTransform {
   public final double a;
   public final double b;
   public final double c;
   public final double d;
   public final double e;
   public final double f;
   public final double g;
   public final double h;
   public final double i;
   public final double j;
   public final double k;
   public final double l;

   public CosmeticTransform(
      double var1,
      double var3,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      double var19,
      double var21,
      double var23
   ) {
      this.a = var1;
      this.b = var3;
      this.c = var5;
      this.d = var7;
      this.e = var9;
      this.f = var11;
      this.g = var13;
      this.h = var15;
      this.i = var17;
      this.j = var19;
      this.k = var21;
      this.l = var23;
   }

   public static CosmeticTransform a() {
      double var1 = 0.0;
      double var3 = 0.0;
      double var5 = 0.0;
      double var7 = 1.0;
      double var9 = 0.0;
      double var11 = 0.0;
      double var13 = 0.0;
      double var15 = 1.0;
      double var17 = 0.0;
      double var19 = 0.0;
      double var21 = 0.0;
      double var23 = 1.0;
      return new CosmeticTransform(var1, var3, var5, var7, var9, var11, var13, var15, var17, var19, var21, var23);
   }

   public double[] a(double var1, double var3, double var5) {
      double[] var13 = new double[3];
      double var22 = this.a + this.d * var1 + this.g * var3 + this.j * var5;
      var13[0] = var22;
      double var31 = this.b + this.e * var1 + this.h * var3 + this.k * var5;
      var13[1] = var31;
      double var40 = this.c + this.f * var1 + this.i * var3 + this.l * var5;
      var13[2] = var40;
      return var13;
   }

   public double[] a(double[] var1) {
      return this.a(var1[0], var1[1], var1[2]);
   }

   public CosmeticTransform b(double var1, double var3, double var5) {
      double[] var27 = this.a(var1, var3, var5);
      double var30 = var27[0];
      double var33 = var27[1];
      double var36 = var27[2];
      double var38 = this.d;
      double var40 = this.e;
      double var42 = this.f;
      double var44 = this.g;
      double var46 = this.h;
      double var48 = this.i;
      double var50 = this.j;
      double var52 = this.k;
      double var54 = this.l;
      return new CosmeticTransform(var30, var33, var36, var38, var40, var42, var44, var46, var48, var50, var52, var54);
   }
}
