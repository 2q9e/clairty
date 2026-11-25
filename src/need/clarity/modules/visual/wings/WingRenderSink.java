package need.clarity.modules.visual.wings;

import need.clarity.modules.visual.cosmetics.CosmeticSink;

public final class WingRenderSink extends need.clarity.modules.visual.cosmetics.CosmeticRenderContext {
   private double k;
   private double l;
   private double m;
   private double n;
   private double o;
   private double p;
   private double q;
   private double r;
   private double s = 1.0;
   private double t = 0.0;
   private double u = 1.0;
   private double v = 0.0;
   public int j;
   private static final double[] w;

   public WingRenderSink(CosmeticSink var1, int var2, int var3, double var4, double var6, boolean var8) {
      super(var1, var2, var3, var4, var6, var8);
   }

   public void a(double[] var1, double var2, double var4, double var6, double var8, double var10, double var12, double var14, int var16) {
      this.k = var1[0];
      this.l = var1[1];
      this.m = var1[2];
      this.n = var2;
      this.o = var4;
      this.p = var6;
      this.q = var8;
      this.r = var10;
      this.j = var16;
      this.s = Math.cos(var12);
      this.t = Math.sin(var12);
      this.u = Math.cos(var14);
      this.v = Math.sin(var14);
   }

   @Override
   public double[] a(double[] var1) {
      double var12 = var1[0];
      double var14 = var1[1];
      double var10000 = var1[2];
      double var18 = var12 * this.s - var14 * this.t;
      double var20 = var12 * this.t + var14 * this.s;
      double var22 = var18 * this.u;
      double var24 = var10000 + var18 * this.v;
      double[] var55 = new double[3];
      double var83 = this.k + (this.n * var22 - this.p * var24) * this.r;
      var55[0] = var83;
      double var88 = this.l + var20 * this.r;
      var55[1] = var88;
      double var93 = this.m + (this.o * var22 - this.q * var24) * this.r;
      var55[2] = var93;
      return var55;
   }

   public void a(double[] var1, double var2, double var4, double var6, double var8, double var10, int var12, int var13, int var14, boolean var15) {
      int var29 = w.length - 1;
      double var30 = var4 / var29;
      double var32 = var1[0];
      double var34 = var1[1];
      double var36 = var2;
      double[] var38 = null;
      double[] var39 = null;
      int var40 = var12;
      double[] var41 = var1;

      for (int var42 = 0; var42 <= var29; var42++) {
         double var43 = (double)var42 / var29;
         double var45 = var1[2] + var10 * var43 * var43;
         double var47 = -Math.sin(var36);
         double var49 = Math.cos(var36);
         double var51 = var6 * w[var42] * 0.5;
         double[] var53 = need.clarity.modules.visual.wings.WingGeometry.a(var32 + var47 * var51, var34 + var49 * var51, var45);
         double[] var54 = need.clarity.modules.visual.wings.WingGeometry.a(var32 - var47 * var51, var34 - var49 * var51, var45);
         int var143;
         if (var43 < 0.5) {
            var143 = need.clarity.modules.visual.wings.WingGeometry.a(var12, var13, var43 * 2.0);
         } else {
            var143 = need.clarity.modules.visual.wings.WingGeometry.a(var13, var14, (var43 - 0.5) * 2.0);
         }

         if (var42 > 0) {
            this.a(var38, var39, var54, var53, var40, var40, var143, var143);
         }

         var38 = var53;
         var39 = var54;
         var40 = var143;
         var41 = need.clarity.modules.visual.wings.WingGeometry.a(var32, var34, var45);
         var32 += Math.cos(var36) * var30;
         var34 += Math.sin(var36) * var30;
         var36 += var8 * var30;
      }

      if (var15) {
         double[] var148 = need.clarity.modules.visual.wings.WingGeometry.a(var1[0], var1[1], var1[2] + 0.004);
         double[] var161 = need.clarity.modules.visual.wings.WingGeometry.a(var41[0], var41[1], var41[2] + 0.004);
         double var226 = var6 * 0.09;
         double var277 = var6 * 0.02;
         int var293 = need.clarity.modules.visual.wings.WingGeometry.d(var13, 0.6);
         int var299 = need.clarity.modules.visual.wings.WingGeometry.a(need.clarity.modules.visual.wings.WingGeometry.d(var14, 0.5), 0.8);
         this.a(var148, var161, var226, var277, var293, var299);
      }
   }

   static {
      double[] var4 = new double[5];
      double var2 = 0.55;
      var4[0] = var2;
      double var9 = 0.92;
      var4[1] = var9;
      double var11 = 1.0;
      var4[2] = var11;
      double var13 = 0.72;
      var4[3] = var13;
      double var15 = 0.0;
      var4[4] = var15;
      w = var4;
   }
}
