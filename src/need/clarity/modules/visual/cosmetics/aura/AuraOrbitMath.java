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

   public static double a(double motionAmount) {
      return !(motionAmount > 0.5) ? 0.0 : Math.min(1.0, (motionAmount - 0.5) / 8.0);
   }

   public static double a(double currentValue, double targetValue, double elapsedTime) {
      if (elapsedTime <= 0.0) {
         return currentValue;
      } else {
         double responseTime;
         if (targetValue > currentValue) {
            responseTime = 0.12;
         } else {
            responseTime = 0.6;
         }

         double smoothedValue = currentValue + (targetValue - currentValue) * (1.0 - Math.exp(-elapsedTime / responseTime));
         double clampedValue;
         if (smoothedValue < 0.0) {
            clampedValue = 0.0;
         } else if (smoothedValue > 1.0) {
            clampedValue = 1.0;
         } else {
            clampedValue = smoothedValue;
         }

         return clampedValue;
      }
   }

   public static AuraMotionParameters a(double motionProgress, double speedScale) {
      double clampedSpeedScale = Math.max(0.0, Math.min(2.0, speedScale));
      double clampedMotionProgress = Math.max(0.0, Math.min(1.0, motionProgress));
      double scaledMotionProgress = clampedMotionProgress * clampedSpeedScale;
      if (scaledMotionProgress <= 0.0) {
         return e;
      } else {
         double turnMultiplier = 1.0 + 1.5 * scaledMotionProgress;
         double clockMultiplier = 1.0 + 0.6 * scaledMotionProgress;
         double radiusMultiplier = 1.0 + 0.1 * scaledMotionProgress;
         double reachMultiplier = 1.0 + 0.12 * scaledMotionProgress;
         return new AuraMotionParameters(turnMultiplier, clockMultiplier, radiusMultiplier, reachMultiplier);
      }
   }

   static {
      double defaultTurnMultiplier = 1.0;
      double defaultClockMultiplier = 1.0;
      double defaultRadiusMultiplier = 1.0;
      double defaultReachMultiplier = 1.0;
      AuraMotionParameters defaultMotionParameters = new AuraMotionParameters(
         defaultTurnMultiplier, defaultClockMultiplier, defaultRadiusMultiplier, defaultReachMultiplier
      );
      e = defaultMotionParameters;
   }
}
