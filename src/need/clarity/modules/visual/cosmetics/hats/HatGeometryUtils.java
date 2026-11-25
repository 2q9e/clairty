package need.clarity.modules.visual.cosmetics.hats;

final class HatGeometryUtils {
   static final double a = Math.PI * 2;

   private HatGeometryUtils() {
   }

   static double a(double var0) {
      return var0 - Math.floor(var0);
   }

   static double a(double var0, double var2, double var4, double var6) {
      double var16 = a(var0 / var2 + var4);
      double var27;
      if (var16 < var6) {
         var27 = 0.5 - 0.5 * Math.cos(var16 / var6 * (Math.PI * 2));
      } else {
         var27 = 0.0;
      }

      return var27;
   }

   static double a(double var0, double var2, double var4) {
      double var10 = (var0 - var2) / var4;
      return Math.exp(-var10 * var10);
   }
}
