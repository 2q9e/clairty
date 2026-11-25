package need.clarity.modules.visual.cosmetics.aura;

final class AuraGeometryUtils {
   static final double a = Math.PI * 2;
   private static final double b = 0.3;
   private static final double c = 0.85;

   private AuraGeometryUtils() {
   }

   static double a(double[] var0, double var1, double var3, double var5, double var7) {
      if (var0 == null) {
         return 1.0;
      } else {
         double var15 = var0[0] - var1;
         double var17 = var0[1] - var3;
         double var19 = var0[2] - var5;
         return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((Math.sqrt(var15 * var15 + var17 * var17 + var19 * var19) * var7 - 0.3) / 0.55);
      }
   }

   static double a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0) {
      return a(var0.d(), 0.0, 0.0, 0.0, var0.a());
   }

   static int a(int var0, double var1) {
      int var11;
      if (var1 >= 0.999) {
         var11 = var0;
      } else {
         var11 = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var0, var1);
      }

      return var11;
   }

   static need.clarity.modules.visual.cosmetics.CosmeticColorSampler a(need.clarity.modules.visual.cosmetics.CosmeticColorSampler var0, double var1) {
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler var11;
      if (var1 >= 0.999) {
         var11 = var0;
      } else {
         var11 = (var3, var5) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(var0.at(var3, var5), var1);
      }

      return var11;
   }

   static double a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3) {
      double var14;
      if (var0.d) {
         var14 = 0.5 + 0.5 * Math.sin(var0.c * var1 + var3);
      } else {
         var14 = 0.5;
      }

      return var14;
   }

   static double a(double var0) {
      return var0 - Math.floor(var0);
   }

   static void a(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, double var5, double var7, double var9, double var11, int var13, int var14
   ) {
      double var37 = var5 - var1;
      double var39 = var7 - var3;
      double var41 = Math.sqrt(var37 * var37 + var39 * var39);
      if (!(var41 < 1.0E-9)) {
         double var43 = -var39 / var41 * var9 * 0.5;
         double var45 = var37 / var41 * var9 * 0.5;
         var0.a(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1 + var43, var11, var3 + var45),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1 - var43, var11, var3 - var45),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 - var43, var11, var7 - var45),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var5 + var43, var11, var7 + var45),
            var13,
            var13,
            var14,
            var14
         );
      }
   }

   static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, double var5, double var7, int var9, double var10, int var12, int var13) {
      double[] var36 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var7, var3);

      for (int var37 = 0; var37 < var9; var37++) {
         double var38 = var10 + (Math.PI * 2) * var37 / var9;
         double var40 = var10 + (Math.PI * 2) * (var37 + 1) / var9;
         var0.a(
            var36,
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1 + var5 * Math.cos(var38), var7, var3 + var5 * Math.sin(var38)),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1 + var5 * Math.cos(var40), var7, var3 + var5 * Math.sin(var40)),
            var12,
            var13,
            var13
         );
      }
   }

   static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext var0, double var1, double var3, double var5, double var7, double var9, int var11, int var12) {
      double var39 = var9 * 0.5;
      var0.a(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1 - var39, var3, var5),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1 + var39, var3, var5),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1 + var39 * 0.4, var3 + var7, var5),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1 - var39 * 0.4, var3 + var7, var5),
         var11,
         var11,
         var12,
         var12
      );
      var0.a(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var3, var5 - var39),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var3, var5 + var39),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var3 + var7, var5 + var39 * 0.4),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(var1, var3 + var7, var5 - var39 * 0.4),
         var11,
         var11,
         var12,
         var12
      );
   }
}
