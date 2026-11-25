package need.clarity.modules.visual.wings;

import need.clarity.modules.visual.cosmetics.CosmeticGeometry;

final class WingGeometry {
   static final int OPAQUE_WHITE = -1;

   private WingGeometry() {
   }

   static int alpha(int color) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.alpha(color);
   }

   static int red(int color) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.red(color);
   }

   static int green(int color) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.green(color);
   }

   static int blue(int color) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blue(color);
   }

   static int argb(int alpha, int red, int green, int blue) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.argb(alpha, red, green, blue);
   }

   static int clampColorChannel(int channel) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.clampColorChannel(channel);
   }

   static double clampUnit(double value) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.clampUnit(value);
   }

   static int blendArgb(int startColor, int endColor, double blendAmount) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(startColor, endColor, blendAmount);
   }

   static int scaleAlpha(int color, double alphaScale) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleAlpha(color, alphaScale);
   }

   static int withAlpha(int color, double alpha) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(color, alpha);
   }

   static int scaleBrightness(int color, double brightnessScale) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(color, brightnessScale);
   }

   static int blendTowardWhite(int color, double blendAmount) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(color, blendAmount);
   }

   static int blendTowardBlack(int color, double blendAmount) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(color, blendAmount);
   }

   static double[] point(double x, double y, double z) {
      return CosmeticGeometry.vector3(x, y, z);
   }

   static double[] lerpPoint(double[] start, double[] end, double amount) {
      return CosmeticGeometry.interpolateVector(start, end, amount);
   }

   static double[] offsetPoint(double[] vector, double x, double y, double z) {
      return CosmeticGeometry.offsetVector(vector, x, y, z);
   }

   static double[] quadraticBezierPoint(double[] start, double[] control, double[] end, double amount) {
      return CosmeticGeometry.quadraticBezierPoint(start, control, end, amount);
   }

   static double smoothStep(double amount) {
      return CosmeticGeometry.smoothStep(amount);
   }

   static double seededRandom(int seed) {
      return CosmeticGeometry.seededRandom(seed);
   }
}
