package need.clarity.modules.visual.cosmetics.aura;

public final class AuraOrbitMath {
   public static final double ORBIT_VALUE_4_3 = 4.3;
   public static final double ORBIT_VALUE_5_6 = 5.6;
   private static final double MOTION_SPEED_THRESHOLD = 0.5;
   private static final double FULL_MOTION_SPEED = 8.5;
   private static final double SPEED_INCREASE_RESPONSE_SECONDS = 0.12;
   private static final double SPEED_DECREASE_RESPONSE_SECONDS = 0.6;
   public static final double MAX_MOTION_SAMPLE_DISTANCE = 10.0;
   public static final double MAX_SPEED_SCALE = 2.0;
   public static final AuraMotionParameters DEFAULT_MOTION_PARAMETERS;

   private AuraOrbitMath() {
   }

   public static double motionProgressFromSpeed(double motionAmount) {
      return !(motionAmount > MOTION_SPEED_THRESHOLD)
         ? 0.0
         : Math.min(1.0, (motionAmount - MOTION_SPEED_THRESHOLD) / (FULL_MOTION_SPEED - MOTION_SPEED_THRESHOLD));
   }

   public static double smoothUnitValue(double currentValue, double targetValue, double elapsedTime) {
      if (elapsedTime <= 0.0) {
         return currentValue;
      } else {
         double responseTime;
         if (targetValue > currentValue) {
            responseTime = SPEED_INCREASE_RESPONSE_SECONDS;
         } else {
            responseTime = SPEED_DECREASE_RESPONSE_SECONDS;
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

   public static AuraMotionParameters motionParameters(double motionProgress, double speedScale) {
      double clampedSpeedScale = Math.max(0.0, Math.min(MAX_SPEED_SCALE, speedScale));
      double clampedMotionProgress = Math.max(0.0, Math.min(1.0, motionProgress));
      double scaledMotionProgress = clampedMotionProgress * clampedSpeedScale;
      if (scaledMotionProgress <= 0.0) {
         return DEFAULT_MOTION_PARAMETERS;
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
      DEFAULT_MOTION_PARAMETERS = defaultMotionParameters;
   }
}
