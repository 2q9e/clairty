package need.clarity.modules.visual.cosmetics;

public final class CosmeticColorUtils {
   public static final int a = -1;

   private CosmeticColorUtils() {
   }

   public static int a(int var0) {
      return var0 >>> 24 & 0xFF;
   }

   public static int b(int var0) {
      return var0 >>> 16 & 0xFF;
   }

   public static int c(int var0) {
      return var0 >>> 8 & 0xFF;
   }

   public static int d(int var0) {
      return var0 & 0xFF;
   }

   public static int a(int var0, int var1, int var2, int var3) {
      return e(var0) << 24 | e(var1) << 16 | e(var2) << 8 | e(var3);
   }

   public static int e(int var0) {
      int var4;
      if (var0 < 0) {
         var4 = 0;
      } else {
         var4 = Math.min(var0, 255);
      }

      return var4;
   }

   public static double a(double var0) {
      double var7;
      if (var0 < 0.0) {
         var7 = 0.0;
      } else {
         var7 = Math.min(var0, 1.0);
      }

      return var7;
   }

   public static int a(int var0, int var1, double var2) {
      double var81 = a(var2);
      return a(
         (int)(a(var0) + (a(var1) - a(var0)) * var81),
         (int)(b(var0) + (b(var1) - b(var0)) * var81),
         (int)(c(var0) + (c(var1) - c(var0)) * var81),
         (int)(d(var0) + (d(var1) - d(var0)) * var81)
      );
   }

   public static int a(int var0, double var1) {
      return a((int)(a(var0) * var1), b(var0), c(var0), d(var0));
   }

   public static int b(int var0, double var1) {
      return a((int)(255.0 * a(var1)), b(var0), c(var0), d(var0));
   }

   public static int c(int var0, double var1) {
      return a(a(var0), (int)(b(var0) * var1), (int)(c(var0) * var1), (int)(d(var0) * var1));
   }

   public static int d(int var0, double var1) {
      return a(var0, var0 & 0xFF000000 | 16777215, var1);
   }

   public static int e(int var0, double var1) {
      return a(var0, var0 & 0xFF000000, var1);
   }
}
