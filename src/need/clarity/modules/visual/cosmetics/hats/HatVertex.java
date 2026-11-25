package need.clarity.modules.visual.cosmetics.hats;

import java.util.Arrays;
import java.util.function.DoubleUnaryOperator;

final class HatVertex {
   private static final double[] a;

   private HatVertex() {
   }

   static void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0,
      double[][] var1,
      DoubleUnaryOperator var2,
      DoubleUnaryOperator var3,
      int var4,
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var5,
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var6,
      double var7,
      double var9,
      double var11
   ) {
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, var1, a, var2, var3, var4, var5);
      int var55 = (int)Math.round(var11 * (var1.length - 1));
      int var24 = Math.min(var1.length, Math.max(2, var55) + 1);
      double[][] var10000 = Arrays.copyOf(var1, var24);
      double var26 = (double)(var24 - 1) / (var1.length - 1);
      DoubleUnaryOperator var28 = var0x -> Math.sqrt(Math.max(0.0, 1.0 - var0x * var0x * var0x));
      double[][] var48 = var10000;
      double[] var62 = a;
      DoubleUnaryOperator var65 = var6x -> var2.applyAsDouble(var6x * var26) * var7 * var28.applyAsDouble(var6x);
      DoubleUnaryOperator var74 = var6x -> var3.applyAsDouble(var6x * var26) * var9 * var28.applyAsDouble(var6x);
      DoubleUnaryOperator var79 = var5x -> var3.applyAsDouble(var5x * var26) * (1.0 - var9) + 0.007 * (1.0 - var5x);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var86 = (var3x, var5x) -> var6.at(var3x, var5x * var26);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var0, var48, var62, var65, var74, var79, var4, var86);
   }

   static {
      double[] var4 = new double[3];
      double var2 = 1.0;
      var4[0] = var2;
      double var7 = 0.0;
      var4[1] = var7;
      double var9 = 0.0;
      var4[2] = var9;
      a = var4;
   }
}
