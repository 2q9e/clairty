package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class FlameCrownRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double a = 0.262;
   static final double b = 0.285;
   static final double c = 0.075;
   static final double d = 0.06;
   static final int e = 28;
   static final int f = 7;
   static final int g = 5;
   static final int h = 12;
   static final double[] i;
   private static final double j = Math.PI * 2;
   private final HatRenderSettings k;

   public FlameCrownRenderer() {
      this(HatRenderSettings.a());
   }

   public FlameCrownRenderer(HatRenderSettings var1) {
      this.k = var1;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1) {
      double var130;
      if (var1.d) {
         var130 = var1.c;
      } else {
         var130 = 0.0;
      }

      double var22 = var130;
      int var24 = var1.a;
      int var25 = var1.b;
      int var26 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var25, 0.78);
      var1.b();
      double var132 = 0.0;
      double var259;
      if (this.k.i()) {
         var259 = 0.06;
      } else {
         var259 = 0.0;
      }

      double var10 = 0.0;
      var1.a(var132, var259, var10);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var415 = (var4, var6) -> {
         double var21 = 0.5 + 0.5 * Math.sin(var4 * (Math.PI * 2) * 7.0 + var22 * 1.6 + 1.7 * Math.sin(var4 * (Math.PI * 2) * 3.0));
         double var10000x = (0.1 + 0.75 * var6 * var6) * (0.45 + 0.55 * var21);
         int var35 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var25, 0.1);
         double var50 = var10000x;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var26, var35, var50);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.075, 0.262, 0.285, 28, var415, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var418 = (var4, var6) -> {
         double var19 = 0.5 + 0.5 * Math.sin(var22 * 5.0 + var4 * (Math.PI * 2) * 4.0);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var25, var24, 0.35 + 0.5 * var19);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.062, 0.079, 0.283, 0.29, 28, var418, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var420 = (var1x, var3) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(var25, 0.68);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, 0.0, 0.014, 0.265, 0.272, 28, var420, false, false);

      for (int var27 = 0; var27 < 7; var27++) {
         this.a(var1, var27, (Math.PI / 2) + var27 * (Math.PI * 2) / 7.0, i[var27], var22, var24, var25);
      }

      for (byte var429 = 0; var429 < 7; var429 += 1) {
         double var431 = (Math.PI / 2) + (var429 + 0.5) * (Math.PI * 2) / 7.0;
         double var433 = 0.85 + 0.15 * Math.sin(var22 * 7.3 + var429 * 2.3);
         double[] var435 = HatMeshPrimitives.a(0.27299999999999996, var431, 0.071);
         double var34 = 0.014 * Math.sin(var22 * 3.1 + var429 * 1.7);
         double[] var229 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var435, 0.028 * Math.cos(var431) - var34 * Math.sin(var431), 0.095 * var433, 0.028 * Math.sin(var431) + var34 * Math.cos(var431)
         );
         double var253 = 0.03;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler var376 = (var2, var4) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var25, var24, var4 * 0.7), 0.9 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var4 - 0.3) / 0.7))
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var435, var229, var253, 3, var376);
      }

      for (byte var430 = 0; var430 < 12; var430 += 1) {
         double var28 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var430 * 7 + 3);
         double var30 = a(var22 * (0.2 + 0.1 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var430 + 41)) + var28);
         double var81 = (Math.PI / 2) + var430 * (Math.PI * 2) / 12.0;
         double var174 = var22 * 0.7;
         byte var271;
         if (var430 % 2 == 0) {
            var271 = 1;
         } else {
            var271 = -1;
         }

         double var272 = var271;
         double var176 = var174 * var272;
         double var32 = var81 + var176 + var30 * 1.4;
         double var36 = 0.07 + 0.19 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var430 * 5 + 11) + 0.03 * var30;
         double var10000 = 0.14500000000000002 + var30 * (0.3 + 0.24 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(var430 * 3 + 17));
         double var10001 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var30 * 7.0) * (1.0 - var30 * var30);
         int var107 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var24, 0.55), var25, var30);
         double var148 = var10001;
         int var43 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(var107, var148);
         double var328 = var10000;
         double[] var152 = HatMeshPrimitives.a(var36, var32, var328);
         double var204 = 0.011 * (1.0 - 0.55 * var30);
         HatMeshPrimitives.a(var1, var152, var204, var43);
      }

      var1.c();
   }

   private static double a(double var0) {
      return var0 - Math.floor(var0);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var1, int var2, double var3, double var5, double var7, int var9, int var10) {
      double var10000 = 0.86 + 0.14 * Math.sin(var7 * 6.3 + var2 * 1.9) * Math.sin(var7 * 3.7 + var2 * 0.7) + 0.05 * Math.sin(var7 * 11.0 + var2 * 2.7);
      double var130 = 0.55;
      double var203 = var10000;
      double var132 = Math.max(var130, var203);
      double var36 = var5 * var132;
      double var38 = 0.035 + 0.05 * var5;
      double var40 = 0.03 * Math.sin(var7 * 2.1 + var2 * 1.3) + 0.02 * Math.sin(var7 * 3.6 + var2 * 0.9);
      double var42 = Math.cos(var3);
      double var44 = Math.sin(var3);
      double var46 = -var44;
      double[] var50 = HatMeshPrimitives.a(0.26499999999999996, var3, 0.071);
      double[][] var115 = new double[4][];
      var115[0] = var50;
      double[] var226 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
         var50, var42 * var38 * 0.15 + var46 * var40 * 0.2, var36 * 0.35, var44 * var38 * 0.15 + var42 * var40 * 0.2
      );
      var115[1] = var226;
      double[] var228 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
         var50, var42 * var38 * 0.6 + var46 * var40 * 0.7, var36 * 0.72, var44 * var38 * 0.6 + var42 * var40 * 0.7
      );
      var115[2] = var228;
      double[] var230 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var50, var42 * var38 + var46 * var40, var36, var44 * var38 + var42 * var40);
      var115[3] = var230;
      double[][] var51 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(5, var115);
      double[] var114;
      if (var2 % 2 == 0) {
         var114 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var46, 0.0, var42);
      } else {
         var114 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var42, 0.0, var44);
      }

      double var53 = 0.058 + 0.05 * var5;
      DoubleUnaryOperator var10003 = var2x -> var53 * Math.pow(1.0 - var2x, 1.15) * (0.75 + 0.55 * Math.sin(Math.PI * Math.pow(var2x, 0.8)));
      DoubleUnaryOperator var10004 = var2x -> 0.3 * var53 * Math.pow(1.0 - var2x, 1.15) * (0.75 + 0.55 * Math.sin(Math.PI * Math.pow(var2x, 0.8)));
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var309 = (var5x, var7x) -> {
         int var10000x = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var10, 0.8), var10, need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var7x / 0.35)
            ),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var10, var9, 0.6),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var7x - 0.45) / 0.4)
         );
         double var27 = Math.abs(Math.cos(var5x * (Math.PI * 2)));
         double var29 = 0.9 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var7x - 0.55) / 0.45)) * (1.0 - 0.5 * var27 * var27);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var10000x, 1.0 + 0.14 * Math.sin(var7 * 9.0 + var7x * 6.0 + var2)), var29
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var51, var114, var10003, var10004, 5, var309);
      double[][] var56 = new double[var51.length][];

      for (int var57 = 0; var57 < var51.length; var57++) {
         var56[var57] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
            var50, (var51[var57][0] - var50[0]) * 0.6, (var51[var57][1] - var50[1]) * 0.6, (var51[var57][2] - var50[2]) * 0.6
         );
      }

      var10003 = var2x -> 0.5 * var53 * (1.0 - var2x) * (0.8 + 0.4 * Math.sin(Math.PI * var2x));
      var10004 = var2x -> 0.36 * var53 * (1.0 - 0.5 * var2x) * (1.0 - Math.pow(var2x, 4.0));
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var311 = (var4, var6) -> {
         int var10000x = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var9, 0.3),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(var9, 0.85),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var6)
         );
         double var26 = Math.abs(Math.cos(var4 * (Math.PI * 2)));
         double var28 = (0.98 - 0.55 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((var6 - 0.5) / 0.5)) * (1.0 - 0.35 * var26 * var26);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(var10000x, 1.0 + 0.12 * Math.sin(var7 * 12.0 + var2 * 1.3)), var28
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var56, var114, var10003, var10004, 4, var311);
   }

   static {
      double[] var4 = new double[7];
      double var2 = 0.34;
      var4[0] = var2;
      double var11 = 0.22;
      var4[1] = var11;
      double var13 = 0.29;
      var4[2] = var13;
      double var15 = 0.2;
      var4[3] = var15;
      double var17 = 0.2;
      var4[4] = var17;
      double var19 = 0.29;
      var4[5] = var19;
      double var21 = 0.22;
      var4[6] = var21;
      i = var4;
   }
}
