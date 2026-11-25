package need.clarity.modules.visual.cosmetics.aura;

import java.util.ArrayList;

final class AuraIcosphereState {
   final int a;
   final int b;
   final int c;
   final double d;
   final double e;
   final double f;
   final double g;
   final boolean h;
   final double[] i;
   final double[][] j;
   final double[] k;

   AuraIcosphereState(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, AuraIcosphereSettings var2) {
      this.a = var1.a;
      this.b = var1.b;
      this.c = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var1.a, var1.b, 0.5), 0.82);
      this.h = var1.d;
      double var115;
      if (this.h) {
         var115 = var1.c;
      } else {
         var115 = 0.0;
      }

      this.e = var115;
      this.f = var1.a();
      double var85 = var2.d();
      double var156;
      if (this.h) {
         var156 = 1.0 + 0.012 * Math.sin(this.e * 1.6);
      } else {
         var156 = 1.0;
      }

      double var87 = var85 * var156;
      this.d = var87;
      this.i = var1.d();
      double var100;
      if (this.i != null && Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(this.i, this.i)) < var2.d() * 0.98) {
         var100 = 0.55;
      } else {
         var100 = 1.0;
      }

      this.g = var100;
      ArrayList<double[]> var16 = new ArrayList<>();
      ArrayList<Double> var17 = new ArrayList<>();

      for (AuraRippleSample var19 : var2.f()) {
         double var20 = Math.sqrt(var19.c() * var19.c() + var19.d() * var19.d() + var19.e() * var19.e());
         if (!(var20 < 1.0E-9) && !(var19.f() < 0.0) && !(var19.f() > 1.3)) {
            double[] var103 = new double[3];
            double var166 = var19.c() / var20;
            var103[0] = var166;
            double var171 = var19.d() / var20;
            var103[1] = var171;
            double var176 = var19.e() / var20;
            var103[2] = var176;
            var16.add(var103);
            var17.add(var19.f());
         }
      }

      this.j = var16.toArray(new double[0][]);
      this.k = var17.stream().mapToDouble(Double::doubleValue).toArray();
   }

   double a(double[] var1) {
      double var12 = 0.0;

      for (int var14 = 0; var14 < this.j.length; var14++) {
         double var15 = Math.acos(Math.max(-1.0, Math.min(1.0, need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1, this.j[var14]))));
         double var17 = this.k[var14];
         double var19 = var17 / 1.3;
         double var21 = 3.2 * var17;
         double var23 = 0.4 + 0.25 * var19;
         double var25 = (var15 - var21) / var23;
         double var27 = (var15 - var21 * 0.62) / var23;
         double var10000 = Math.pow(1.0 - var19, 1.0);
         double var10001 = Math.exp(-var25 * var25) + 0.45 * Math.exp(-var27 * var27);
         double var33 = Math.exp(-var15 * var15 / 0.3) * Math.max(0.0, 1.0 - var17 / 0.3);
         double var148 = var10001;
         double var176 = var10000;
         double var154 = var148 * var176 * 1.2 + var33;
         var12 += var154;
      }

      return Math.min(1.3, var12);
   }

   AuraIcosphereVertex a(double[] var1, double var2) {
      AuraIcosphereVertex var4 = new AuraIcosphereVertex();
      var4.b = var1[1];
      double var108;
      if (this.j.length == 0) {
         var108 = 0.0;
      } else {
         var108 = this.a(var1);
      }

      var4.f = var108;
      double var17 = this.d * (var2 + 0.035 * var4.f);
      var4.a = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1[0] * var17, var1[1] * var17, var1[2] * var17);
      if (this.i == null) {
         var4.c = 0.5;
         var4.d = false;
         var4.g = 1.0;
      } else {
         double var267 = this.i[0] - var4.a[0];
         double var269 = this.i[1] - var4.a[1];
         double var23 = this.i[2] - var4.a[2];
         double var25 = Math.sqrt(var267 * var267 + var269 * var269 + var23 * var23);
         double var100;
         if (var25 < 1.0E-9) {
            var100 = 0.5;
         } else {
            var100 = (var267 * var1[0] + var269 * var1[1] + var23 * var1[2]) / var25;
         }

         var4.c = 1.0 - Math.abs(var100);
         boolean var142;
         if (var100 < 0.0) {
            var142 = true;
         } else {
            var142 = false;
         }

         var4.d = var142;
         var4.g = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.a(this.i, var4.a[0], var4.a[1], var4.a[2], this.f);
      }

      var4.e = 0.0;
      if (this.h) {
         double var10000 = -1.05 + 2.1 * (this.e * 0.22 % 1.0);
         double var50 = var1[1];
         double var157 = var10000;
         double var21 = (var50 - var157) / 0.16;
         var4.e = Math.exp(-var21 * var21);
      }

      return var4;
   }

   double a(int var1, boolean var2) {
      double var16 = 0.85 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1 * 7 + 1);
      if (this.h) {
         double var10000 = 0.5
            + 0.5
               * Math.sin(
                  this.e * (0.9 + 1.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1 * 7 + 2))
                     + 6.283 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var1 * 7 + 3)
               );
         double var43 = 0.55;
         double var64 = Math.pow(var10000, 9.0);
         double var45 = var43 * var64;
         var16 += var45;
      }

      double var35;
      if (var2) {
         var35 = var16 * 1.45;
      } else {
         var35 = var16;
      }

      return var35;
   }

   private int a(AuraIcosphereVertex var1, double var2) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(this.b, this.a, 0.5 + 0.5 * var1.b), var2);
   }

   int a(AuraIcosphereVertex var1, double var2, boolean var4) {
      int var17 = this.a(var1, 0.1 + 0.3 * var1.c);
      if (var4) {
         var17 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            var17, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(this.a, this.b, 0.5 - 0.5 * var1.b), 0.35), 0.5
         );
      }

      int var125 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var17, this.c, Math.min(1.0, var1.f * 0.8));
      double var36 = (0.055 + 0.22 * var1.c * var1.c + 0.16 * var1.e + 0.7 * var1.f) * var2;
      double var86;
      if (var1.d) {
         var86 = 0.6;
      } else {
         var86 = 1.0;
      }

      double var112 = this.g;
      double var84 = var86 * var112 * var1.g;
      double var126 = var36 * var84;
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var125, Math.min(0.85, var126));
   }

   int a(AuraIcosphereVertex var1) {
      int var93 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(this.a(var1, 0.35 + 0.3 * var1.c), this.c, Math.min(1.0, var1.f * 0.9));
      double var25 = 0.32 + 0.42 * Math.pow(var1.c, 1.5) + 0.45 * var1.e + 0.6 * var1.f;
      double var61;
      if (var1.d) {
         var61 = 0.65;
      } else {
         var61 = 1.0;
      }

      double var82 = this.g;
      double var59 = var61 * var82 * var1.g;
      double var94 = var25 * var59;
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var93, Math.min(0.95, var94));
   }
}
