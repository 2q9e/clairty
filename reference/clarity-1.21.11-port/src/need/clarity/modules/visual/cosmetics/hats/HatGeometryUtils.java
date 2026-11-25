package need.clarity.modules.visual.cosmetics.hats;

final class HatGeometryUtils {
   static final double a = Math.PI * 2;

   private HatGeometryUtils() {
   }

   static double a(double value) {
      return value - Math.floor(value);
   }

   static double a(double phase, double period, double offset, double pulseLength) {
      double normalizedPhase = a(phase / period + offset);
      double easedPulse;
      if (normalizedPhase < pulseLength) {
         easedPulse = 0.5 - 0.5 * Math.cos(normalizedPhase / pulseLength * (Math.PI * 2));
      } else {
         easedPulse = 0.0;
      }

      return easedPulse;
   }

   static double a(double value, double center, double width) {
      double normalizedDistance = (value - center) / width;
      return Math.exp(-normalizedDistance * normalizedDistance);
   }
}
