package need.clarity.modules.visual.cosmetics.target_esp;

import java.util.function.DoubleUnaryOperator;

public final class SpinningRingRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double a = 0.42;
   private static final double b = 0.78;
   private static final double c = 0.83;
   private static final int d = 12;
   private final TargetEffectSettings e;

   public SpinningRingRenderer() {
      this(TargetEffectSettings.a());
   }

   public SpinningRingRenderer(TargetEffectSettings var1) {
      this.e = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var96;
      if (var1.d) {
         var96 = var1.c;
      } else {
         var96 = 0.0;
      }

      double var26 = this.e.e();
      double var28 = this.e.f();
      double var30 = 1.0 - var26;
      double var32 = (Math.PI * 2) * this.e.k();
      double var34 = this.e.d();
      double var98;
      if (var1.d) {
         var98 = 0.1 * this.e.c() * Math.sin(var96 * 0.8);
      } else {
         var98 = 0.0;
      }

      double var38 = Math.max(this.e.b() * 1.1 / Math.cos(0.83), this.e.b() + 0.12 * var28);
      double var10000 = Math.max(this.e.b() + 0.3 * var28, var38 + 0.16 * var28);
      double var42 = 1.0 + var30 * 0.8;
      double var159 = var10000 * var42;
      double var171 = 0.026 * var28;
      double var179 = 0.42;
      double var12 = 0.06;
      double var248;
      if (var1.d) {
         var248 = Math.sin(var96 * 0.9);
      } else {
         var248 = 0.0;
      }

      double var193 = var12 * var248;
      double var183 = var179 + var193 + var30 * 1.1;
      double var201 = var32 * 0.12;
      int var264 = var1.b;
      int var267 = var1.a;
      this.a(var1, var98, var159, var171, var183, var201, var32, var34, var264, var267, true, 32, 4, var26);
      double var143 = -var98;
      double var163 = var38 * var42;
      double var177 = 0.023 * var28;
      double var187 = 0.78;
      double var203 = 0.05;
      double var234;
      if (var1.d) {
         var234 = Math.sin(var96 * 1.3 + 1.0);
      } else {
         var234 = 0.0;
      }

      double var205 = var203 * var234;
      double var191 = var187 + var205 + var30 * 1.1;
      double var213 = 1.2 - var32 * 0.2;
      double var246 = -var32 * 1.35;
      double var262 = -var34;
      int var266 = var1.a;
      int var269 = var1.b;
      this.a(var1, var143, var163, var177, var191, var213, var246, var262, var266, var269, false, 0, 3, var26);
   }

   private void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1,
      double var2,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      int var16,
      int var17,
      boolean var18,
      int var19,
      int var20,
      double var21
   ) {
      var1.b();
      var1.a(0.0, var2, 0.0);
      var1.b(var10);
      var1.c(var8);
      var1.b(var12);
      double[] direction = var1.d();
      double var10001 = var1.a();
      double var47 = this.e.f();
      DoubleUnaryOperator var49 = var2x -> {
         double var33;
         if (var14 > 0.0) {
            var33 = var2x;
         } else {
            var33 = 1.0 - var2x;
         }

         double var10000x = Math.exp(-4.5 * var33) + 0.55 * Math.exp(-4.5 * TargetEffectMath.a(var33 + 0.5));
         double var27 = 1.0;
         double var41 = var10000x;
         return Math.min(var27, var41);
      };
      double var192 = var10001;
      DoubleUnaryOperator var50 = var5 -> {
         double var19x = (Math.PI * 2) * var5;
         return TargetEffectMath.a(direction, var4 * Math.cos(var19x), 0.0, var4 * Math.sin(var19x), var192);
      };
      double var147 = 0.0;
      byte var243;
      if (var18) {
         var243 = 40;
      } else {
         var243 = 32;
      }

      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var252 = (var6x, var8x) -> {
         double var23 = var49.applyAsDouble(var6x);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var16, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var17, 0.45), var23),
               0.72 + 0.28 * Math.cos((var8x - 0.25) * (Math.PI * 2))
            ),
            (0.34 + 0.62 * var23) * var50.applyAsDouble(var6x) * var21
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var147, var4, var6, var243, var20, var252);
      if (var18) {
         double var10003 = var6 * 3.0;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var254 = (var6x, var8x) -> {
            double var21x = var49.applyAsDouble(var6x);
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var16, var17, var21x), (0.05 + 0.13 * var21x) * var50.applyAsDouble(var6x) * var21
            );
         };
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, var4, var10003, var19, 3, var254);
         double var51 = 0.075 * var47;
         double var53 = var6 * 0.95;

         for (int var55 = 0; var55 < 12; var55++) {
            double var56 = var55 / 12.0;
            double var58 = (Math.PI * 2) * var56;
            double var60 = var49.applyAsDouble(var56);
            double var62 = var50.applyAsDouble(var56);
            double[] var10000 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var4 + var6 * 0.8) * Math.cos(var58), 0.0, (var4 + var6 * 0.8) * Math.sin(var58));
            double[] var65 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var4 + var6 + var51) * Math.cos(var58), 0.0, (var4 + var6 + var51) * Math.sin(var58));
            int var66 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var16, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var17, 0.5), 0.4 + 0.6 * var60);
            double[] var158 = var10000;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler var242 = (var5, var7) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
               var66, (0.75 - 0.35 * var7) * var62 * var21
            );
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var158, var65, var53, 3, var242);
         }
      }

      var1.c();
   }
}
