package need.clarity.modules.visual.wings;

import need.clarity.modules.visual.cosmetics.CosmeticGeometry;

final class WingGeometry {
   static final int OPAQUE_WHITE = -1;

   private WingGeometry() {
   }

   static int alpha(int color) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(color);
   }

   static int red(int color) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(color);
   }

   static int green(int color) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(color);
   }

   static int blue(int color) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(color);
   }

   static int argb(int alpha, int red, int green, int blue) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(alpha, red, green, blue);
   }

   static int clampColorChannel(int channel) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(channel);
   }

   static double clampUnit(double value) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(value);
   }

   static int blendArgb(int startColor, int endColor, double blendAmount) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(startColor, endColor, blendAmount);
   }

   static int scaleAlpha(int color, double alphaScale) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(color, alphaScale);
   }

   static int withAlpha(int color, double alpha) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(color, alpha);
   }

   static int scaleBrightness(int color, double brightnessScale) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(color, brightnessScale);
   }

   static int blendTowardWhite(int color, double blendAmount) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(color, blendAmount);
   }

   static int blendTowardBlack(int color, double blendAmount) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(color, blendAmount);
   }

   static double[] point(double x, double y, double z) {
      return CosmeticGeometry.a(x, y, z);
   }

   static double[] lerpPoint(double[] start, double[] end, double amount) {
      return CosmeticGeometry.a(start, end, amount);
   }

   static double[] offsetPoint(double[] vector, double x, double y, double z) {
      return CosmeticGeometry.a(vector, x, y, z);
   }

   static double[] quadraticBezierPoint(double[] start, double[] control, double[] end, double amount) {
      return CosmeticGeometry.a(start, control, end, amount);
   }

   static double smoothStep(double amount) {
      return CosmeticGeometry.a(amount);
   }

   static double seededRandom(int seed) {
      return CosmeticGeometry.b(seed);
   }
}
