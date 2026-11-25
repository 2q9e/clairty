package need.clarity.modules.visual.cosmetics;

public final class CosmeticColorUtils {
   public static final int OPAQUE_WHITE = -1;

   private CosmeticColorUtils() {
   }

   public static int alpha(int color) {
      return color >>> 24 & 0xFF;
   }

   public static int red(int color) {
      return color >>> 16 & 0xFF;
   }

   public static int green(int color) {
      return color >>> 8 & 0xFF;
   }

   public static int blue(int color) {
      return color & 0xFF;
   }

   public static int argb(int alpha, int red, int green, int blue) {
      return clampColorChannel(alpha) << 24 | clampColorChannel(red) << 16 | clampColorChannel(green) << 8 | clampColorChannel(blue);
   }

   public static int clampColorChannel(int channel) {
      int clampedChannel;
      if (channel < 0) {
         clampedChannel = 0;
      } else {
         clampedChannel = Math.min(channel, 255);
      }

      return clampedChannel;
   }

   public static double clampUnit(double value) {
      double clampedValue;
      if (value < 0.0) {
         clampedValue = 0.0;
      } else {
         clampedValue = Math.min(value, 1.0);
      }

      return clampedValue;
   }

   public static int blendArgb(int startColor, int endColor, double blendAmount) {
      double clampedBlendAmount = clampUnit(blendAmount);
      return argb(
         (int)(alpha(startColor) + (alpha(endColor) - alpha(startColor)) * clampedBlendAmount),
         (int)(red(startColor) + (red(endColor) - red(startColor)) * clampedBlendAmount),
         (int)(green(startColor) + (green(endColor) - green(startColor)) * clampedBlendAmount),
         (int)(blue(startColor) + (blue(endColor) - blue(startColor)) * clampedBlendAmount)
      );
   }

   public static int scaleAlpha(int color, double alphaScale) {
      return argb((int)(alpha(color) * alphaScale), red(color), green(color), blue(color));
   }

   public static int withAlpha(int color, double alpha) {
      return argb((int)(255.0 * clampUnit(alpha)), red(color), green(color), blue(color));
   }

   public static int scaleBrightness(int color, double brightnessScale) {
      return argb(alpha(color), (int)(red(color) * brightnessScale), (int)(green(color) * brightnessScale), (int)(blue(color) * brightnessScale));
   }

   public static int blendTowardWhite(int color, double blendAmount) {
      return blendArgb(color, color & 0xFF000000 | 16777215, blendAmount);
   }

   public static int blendTowardBlack(int color, double blendAmount) {
      return blendArgb(color, color & 0xFF000000, blendAmount);
   }
}
