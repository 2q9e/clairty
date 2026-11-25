package need.clarity.modules.visual.cosmetics.target_esp;

final class TargetEffectContext {
   final int a;
   final int b;
   final double c;
   final double d;
   final double e;
   final double f;
   final double g;
   final boolean h;
   final double[] i;

   TargetEffectContext(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, double var2, double var4, double var6) {
      this.a = var1.a;
      this.b = var1.b;
      this.h = var1.d;
      double var50;
      if (this.h) {
         var50 = var1.c;
      } else {
         var50 = 0.0;
      }

      this.c = var50;
      this.d = var1.a();
      this.e = var4;
      this.g = var6;
      this.i = var1.d();
      double var52;
      if (this.i != null && Math.hypot(this.i[0], this.i[2]) < var2 * 0.98) {
         var52 = 0.55;
      } else {
         var52 = 1.0;
      }

      this.f = var52;
   }

   TargetEffectVertex a(double[] var1, int var2) {
      TargetEffectVertex var3 = new TargetEffectVertex();
      var3.a = var2;
      var3.b = var1[1] / this.e;
      double var17 = Math.hypot(var1[0], var1[2]);
      double var136;
      if (var17 < 1.0E-9) {
         var136 = 1.0;
      } else {
         var136 = var1[0] / var17;
      }

      double var140;
      if (var17 < 1.0E-9) {
         var140 = 0.0;
      } else {
         var140 = var1[2] / var17;
      }

      if (this.i == null) {
         var3.c = 0.5;
         var3.d = false;
         var3.h = 1.0;
      } else {
         double var346 = this.i[0] - var1[0];
         double var348 = this.i[1] - var1[1];
         double var350 = this.i[2] - var1[2];
         double var352 = Math.sqrt(var346 * var346 + var348 * var348 + var350 * var350);
         double var138;
         if (var352 < 1.0E-9) {
            var138 = 0.5;
         } else {
            var138 = (var346 * var136 + var350 * var140) / var352;
         }

         var3.c = 1.0 - Math.abs(var138);
         boolean var192;
         if (var138 < 0.0) {
            var192 = true;
         } else {
            var192 = false;
         }

         var3.d = var192;
         var3.h = TargetEffectMath.a(this.i, var1[0], var1[1], var1[2], this.d);
      }

      if (this.h) {
         double var10000 = -this.e + 2.0 * this.e * (this.c * 0.32 % 1.0);
         double var64 = var1[1];
         double var208 = var10000;
         double var25 = (var64 - var208) / (0.16 * this.e + 0.08);
         var3.e = Math.exp(-var25 * var25);
         var10000 = Math.atan2(var1[2], var1[0]);
         double var79 = this.c * 0.28;
         double var223 = var10000 / (Math.PI * 2);
         double var171 = Math.exp(-TargetEffectMath.a(var79 - var223) / 0.12);
         var3.f = var171;
         if (var2 >= 0) {
            double var175 = Math.pow(
               0.5
                  + 0.5
                     * Math.sin(
                        this.c * (0.9 + 1.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var2 * 7 + 2))
                           + 6.283 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var2 * 7 + 3)
                     ),
               9.0
            );
            var3.g = var175;
         }
      }

      return var3;
   }

   private int a(TargetEffectVertex var1, double var2) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(this.b, this.a, 0.5 + 0.5 * var1.b), var2);
   }

   int a(TargetEffectVertex var1, TargetEffectVertex var2) {
      int var15 = this.a(var1, 0.1 + 0.3 * var1.c);
      double var10000 = 0.85 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var2.a * 7 + 1);
      double var33 = 0.05 + 0.2 * var1.c * var1.c + 0.22 * var1.e + 0.24 * var1.f + 0.4 * var2.g;
      double var75 = var10000;
      double var37 = var33 * var75;
      double var79;
      if (var1.d) {
         var79 = 0.6;
      } else {
         var79 = 1.0;
      }

      double var117 = this.f;
      double var85 = var79 * var117 * var1.h * this.g;
      double var142 = var37 * var85;
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var15, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(this.a, 0.6), Math.min(1.0, var1.f * 0.5 + var1.e * 0.4)),
         Math.min(0.8, var142)
      );
   }

   int a(TargetEffectVertex var1) {
      int var11 = this.a(var1, 0.35 + 0.3 * var1.c);
      double var23 = 0.34 + 0.4 * Math.pow(var1.c, 1.5) + 0.4 * var1.e + 0.35 * var1.f;
      double var55;
      if (var1.d) {
         var55 = 0.65;
      } else {
         var55 = 1.0;
      }

      double var71 = this.f;
      double var53 = var55 * var71 * var1.h * this.g;
      double var10000 = var23 * var53;
      double var29 = 0.95;
      double var6 = var10000;
      double var31 = Math.min(var29, var6);
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var11, var31);
   }

   int a(TargetEffectVertex var1, boolean var2) {
      double var43;
      if (var2) {
         var43 = 0.35;
      } else {
         var43 = 0.15;
      }

      int var11 = this.a(var1, var43);
      double var16;
      if (var2) {
         var16 = 0.05;
      } else {
         var16 = 0.2;
      }

      double var32 = 0.25 * var1.e;
      double var59;
      if (Math.abs(var1.b) > 0.9) {
         var59 = 0.0;
      } else {
         var59 = 1.0;
      }

      double var34 = var32 * var59;
      double var61 = (var16 + var34) * (this.f * var1.h * this.g);
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var11, Math.min(0.5, var61));
   }
}
