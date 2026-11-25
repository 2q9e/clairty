package need.clarity.modules.visual.cosmetics;

public final class CosmeticColorUtils {
   public static final int a = -1;

   private CosmeticColorUtils() {
   }

   public static int a(int color) {
      return color >>> 24 & 0xFF;
   }

   public static int b(int color) {
      return color >>> 16 & 0xFF;
   }

   public static int c(int color) {
      return color >>> 8 & 0xFF;
   }

   public static int d(int color) {
      return color & 0xFF;
   }

   public static int a(int alpha, int red, int green, int blue) {
      return e(alpha) << 24 | e(red) << 16 | e(green) << 8 | e(blue);
   }

   public static int e(int channel) {
      int clampedChannel;
      if (channel < 0) {
         clampedChannel = 0;
      } else {
         clampedChannel = Math.min(channel, 255);
      }

      return clampedChannel;
   }

   public static double a(double value) {
      double clampedValue;
      if (value < 0.0) {
         clampedValue = 0.0;
      } else {
         clampedValue = Math.min(value, 1.0);
      }

      return clampedValue;
   }

   public static int a(int startColor, int endColor, double blendAmount) {
      double clampedBlendAmount = a(blendAmount);
      return a(
         (int)(a(startColor) + (a(endColor) - a(startColor)) * clampedBlendAmount),
         (int)(b(startColor) + (b(endColor) - b(startColor)) * clampedBlendAmount),
         (int)(c(startColor) + (c(endColor) - c(startColor)) * clampedBlendAmount),
         (int)(d(startColor) + (d(endColor) - d(startColor)) * clampedBlendAmount)
      );
   }

   public static int a(int color, double alphaScale) {
      return a((int)(a(color) * alphaScale), b(color), c(color), d(color));
   }

   public static int b(int color, double alpha) {
      return a((int)(255.0 * a(alpha)), b(color), c(color), d(color));
   }

   public static int c(int color, double brightnessScale) {
      return a(a(color), (int)(b(color) * brightnessScale), (int)(c(color) * brightnessScale), (int)(d(color) * brightnessScale));
   }

   public static int d(int color, double blendAmount) {
      return a(color, color & 0xFF000000 | 16777215, blendAmount);
   }

   public static int e(int color, double blendAmount) {
      return a(color, color & 0xFF000000, blendAmount);
   }
}
