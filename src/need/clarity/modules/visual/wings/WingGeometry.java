package need.clarity.modules.visual.wings;

import need.clarity.modules.visual.cosmetics.CosmeticGeometry;

final class WingGeometry {
   static final int a = -1;

   private WingGeometry() {
   }

   static int a(int color) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(color);
   }

   static int b(int color) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(color);
   }

   static int c(int color) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(color);
   }

   static int d(int color) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(color);
   }

   static int a(int alpha, int red, int green, int blue) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(alpha, red, green, blue);
   }

   static int e(int channel) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(channel);
   }

   static double a(double value) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(value);
   }

   static int a(int startColor, int endColor, double blendAmount) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(startColor, endColor, blendAmount);
   }

   static int a(int color, double alphaScale) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(color, alphaScale);
   }

   static int b(int color, double alpha) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.b(color, alpha);
   }

   static int c(int color, double brightnessScale) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(color, brightnessScale);
   }

   static int d(int color, double blendAmount) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(color, blendAmount);
   }

   static int e(int color, double blendAmount) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(color, blendAmount);
   }

   static double[] a(double x, double y, double z) {
      return CosmeticGeometry.a(x, y, z);
   }

   static double[] a(double[] start, double[] end, double amount) {
      return CosmeticGeometry.a(start, end, amount);
   }

   static double[] a(double[] vector, double x, double y, double z) {
      return CosmeticGeometry.a(vector, x, y, z);
   }

   static double[] a(double[] start, double[] control, double[] end, double amount) {
      return CosmeticGeometry.a(start, control, end, amount);
   }

   static double b(double amount) {
      return CosmeticGeometry.a(amount);
   }

   static double f(int seed) {
      return CosmeticGeometry.b(seed);
   }
}
