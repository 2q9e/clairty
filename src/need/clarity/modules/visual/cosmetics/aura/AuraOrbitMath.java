package need.clarity.modules.visual.cosmetics.aura;

public final class AuraOrbitMath {
   public static final double a = 4.3;
   public static final double b = 5.6;
   private static final double f = 0.5;
   private static final double g = 8.5;
   private static final double h = 0.12;
   private static final double i = 0.6;
   public static final double c = 10.0;
   public static final double d = 2.0;
   public static final AuraMotionParameters e;

   private AuraOrbitMath() {
   }

   public static double a(double var0) {
      return !(var0 > 0.5) ? 0.0 : Math.min(1.0, (var0 - 0.5) / 8.0);
   }

   public static double a(double var0, double var2, double var4) {
      if (var4 <= 0.0) {
         return var0;
      } else {
         double var38;
         if (var2 > var0) {
            var38 = 0.12;
         } else {
            var38 = 0.6;
         }

         double var18 = var0 + (var2 - var0) * (1.0 - Math.exp(-var4 / var38));
         double var36;
         if (var18 < 0.0) {
            var36 = 0.0;
         } else if (var18 > 1.0) {
            var36 = 1.0;
         } else {
            var36 = var18;
         }

         return var36;
      }
   }

   public static AuraMotionParameters a(double var0, double var2) {
      double var10000 = Math.max(0.0, Math.min(2.0, var2));
      double var26 = Math.max(0.0, Math.min(1.0, var0));
      double var41 = var10000;
      double var20 = var26 * var41;
      if (var20 <= 0.0) {
         return e;
      } else {
         double var47 = 1.0 + 1.5 * var20;
         double var57 = 1.0 + 0.6 * var20;
         double var65 = 1.0 + 0.1 * var20;
         double var73 = 1.0 + 0.12 * var20;
         return new AuraMotionParameters(var47, var57, var65, var73);
      }
   }

   static {
      double var1 = 1.0;
      double var3 = 1.0;
      double var5 = 1.0;
      double var7 = 1.0;
      AuraMotionParameters var0 = new AuraMotionParameters(var1, var3, var5, var7);
      e = var0;
   }
}
