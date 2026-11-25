package need.clarity.modules.visual.cosmetics.hats;

final class HatGeometryUtils {
   private HatGeometryUtils() {
   }

   static double wrapUnitInterval(double value) {
      return value - Math.floor(value);
   }

   static double pulseEnvelope(double phase, double period, double offset, double pulseLength) {
      double normalizedPhase = wrapUnitInterval(phase / period + offset);
      double easedPulse;
      if (normalizedPhase < pulseLength) {
         easedPulse = 0.5 - 0.5 * Math.cos(normalizedPhase / pulseLength * (Math.PI * 2));
      } else {
         easedPulse = 0.0;
      }

      return easedPulse;
   }

   static double gaussianEnvelope(double value, double center, double width) {
      double normalizedDistance = (value - center) / width;
      return Math.exp(-normalizedDistance * normalizedDistance);
   }
}
