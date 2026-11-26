package need.clarity.render;

import java.util.Arrays;

public final class SwingEngine {
   public static final int X = 0;
   public static final int Y = 1;
   public static final int Z = 2;
   public static final int YAW = 3;
   public static final int ROLL = 4;
   public static final int CHOP = 5;
   public static final int FLIP = 6;
   public static final int POSE_COMPONENT_COUNT = 7;
   public static final String[] MODES;
   private static final float COMBO_WINDOW = 0.75F;
   private static final float RETURN_TIME = 0.35F;
   public static final float[] pose = new float[POSE_COMPONENT_COUNT];
   private static final float[] poseVelocity = new float[POSE_COMPONENT_COUNT];
   private static final float[] targetPoseComponents = new float[POSE_COMPONENT_COUNT];
   private static final float[] swingStartPose = new float[POSE_COMPONENT_COUNT];
   private static final float[] swingEndPose = new float[POSE_COMPONENT_COUNT];
   private static String selectedModeName = "";
   private static float lastSwingProgress = 0.0F;
   private static int combo = 0;
   private static float secondsSinceSwingEnd = 99.0F;
   private static boolean swinging = false;
   private static float momentum = 0.0F;
   private static float spin = 0.0F;
   private static float whirl = 0.0F;
   private static float time = 0.0F;

   private SwingEngine() {
   }

   public static void step(String selectedMode, float swingProgress, float deltaSeconds, float swingStrength) {
      if (!selectedMode.equals(selectedModeName)) {
         reset();
         selectedModeName = selectedMode;
      }

      float frameDelta = Math.max(0.0F, Math.min(deltaSeconds, 0.05F));
      time += frameDelta;
      boolean newSwingStarted;
      if ((!(swingProgress > 0.001F) || !(lastSwingProgress <= 0.001F)) && (!(swingProgress < lastSwingProgress - 0.25F) || !(swingProgress > 0.0F))) {
         newSwingStarted = false;
      } else {
         newSwingStarted = true;
      }

      if (newSwingStarted) {
         boolean continuesCombo;
         if (!swinging && !(secondsSinceSwingEnd < 0.75F)) {
            continuesCombo = false;
         } else {
            continuesCombo = true;
         }

         int nextCombo;
         if (continuesCombo) {
            nextCombo = combo + 1;
         } else {
            nextCombo = 0;
         }

         combo = nextCombo;
         swinging = true;
         System.arraycopy(pose, 0, swingStartPose, 0, POSE_COMPONENT_COUNT);
         if ("Momentum".equals(selectedModeName)) {
            momentum = Math.min(6.0F, momentum + 1.0F);
         }

         if ("Whirlwind".equals(selectedModeName)) {
            whirl += 90.0F;
         }
      }

      if (swinging && swingProgress <= 0.001F && !newSwingStarted) {
         swinging = false;
         secondsSinceSwingEnd = 0.0F;
      }

      if (!swinging) {
         secondsSinceSwingEnd += frameDelta;
      }

      lastSwingProgress = swingProgress;
      compute(swingProgress, frameDelta, 0.75F + 0.5F * swingStrength);

      for (byte rotationIndex = CHOP; rotationIndex <= FLIP; rotationIndex += 1) {
         while (pose[rotationIndex] - targetPoseComponents[rotationIndex] > 180.0F) {
            float[] rotationPose = pose;
            float wrappedRotation = rotationPose[rotationIndex] - 360.0F;
            rotationPose[rotationIndex] = wrappedRotation;
         }

         while (pose[rotationIndex] - targetPoseComponents[rotationIndex] < -180.0F) {
            float[] rotationPose = pose;
            float wrappedRotation = rotationPose[rotationIndex] + 360.0F;
            rotationPose[rotationIndex] = wrappedRotation;
         }
      }

      boolean smoothMode = "Smooth".equals(selectedModeName);
      float springFrequency;
      if (smoothMode) {
         springFrequency = 20.0F;
      } else {
         springFrequency = 34.0F;
      }

      float dampingRatio;
      if (smoothMode) {
         dampingRatio = 0.55F;
      } else {
         dampingRatio = 0.82F;
      }

      int substepCount = Math.max(1, (int)Math.ceil(frameDelta * 240.0F));
      float substepDelta = frameDelta / substepCount;

      for (int substepIndex = 0; substepIndex < substepCount; substepIndex++) {
         for (int componentIndex = 0; componentIndex < POSE_COMPONENT_COUNT; componentIndex++) {
            float springAcceleration = springFrequency * springFrequency * (targetPoseComponents[componentIndex] - pose[componentIndex])
               - 2.0F * dampingRatio * springFrequency * poseVelocity[componentIndex];
            float[] componentVelocity = poseVelocity;
            float updatedVelocity = componentVelocity[componentIndex] + springAcceleration * substepDelta;
            componentVelocity[componentIndex] = updatedVelocity;
            float[] componentPose = pose;
            float updatedPosition = componentPose[componentIndex] + poseVelocity[componentIndex] * substepDelta;
            componentPose[componentIndex] = updatedPosition;
         }
      }
   }

   public static void reset() {
      Arrays.fill(pose, 0.0F);
      Arrays.fill(poseVelocity, 0.0F);
      Arrays.fill(targetPoseComponents, 0.0F);
      Arrays.fill(swingStartPose, 0.0F);
      Arrays.fill(swingEndPose, 0.0F);
      combo = 0;
      secondsSinceSwingEnd = 99.0F;
      swinging = false;
      lastSwingProgress = 0.0F;
      momentum = 0.0F;
      spin = 0.0F;
      whirl = 0.0F;
   }

   public static boolean handles(String requestedMode) {
      for (String supportedMode : MODES) {
         if (supportedMode.equals(requestedMode)) {
            return true;
         }
      }

      return false;
   }

   private static float clamp01(float value) {
      float clampedValue;
      if (value < 0.0F) {
         clampedValue = 0.0F;
      } else if (value > 1.0F) {
         clampedValue = 1.0F;
      } else {
         clampedValue = value;
      }

      return clampedValue;
   }

   private static float smooth(float value) {
      float clampedValue = clamp01(value);
      return clampedValue * clampedValue * (3.0F - 2.0F * clampedValue);
   }

   private static float outCubic(float value) {
      float inverseProgress = 1.0F - clamp01(value);
      return 1.0F - inverseProgress * inverseProgress * inverseProgress;
   }

   private static float inOut(float value) {
      float clampedValue = clamp01(value);
      float easedValue;
      if (clampedValue < 0.5F) {
         easedValue = 4.0F * clampedValue * clampedValue * clampedValue;
      } else {
         easedValue = 1.0F - (float)Math.pow(-2.0F * clampedValue + 2.0F, 3.0) / 2.0F;
      }

      return easedValue;
   }

   private static float outBack(float value) {
      float shiftedProgress = clamp01(value) - 1.0F;
      float overshoot = 1.9F;
      return 1.0F + (overshoot + 1.0F) * shiftedProgress * shiftedProgress * shiftedProgress
         + overshoot * shiftedProgress * shiftedProgress;
   }

   private static float bump(float value) {
      return (float)Math.sin(Math.PI * clamp01(value));
   }

   private static float sinD(float degrees) {
      return (float)Math.sin(Math.toRadians(degrees));
   }

   private static float cosD(float degrees) {
      return (float)Math.cos(Math.toRadians(degrees));
   }

   private static void set(float[] values, float x, float y, float z, float yaw, float roll, float chop, float flip) {
      values[X] = x;
      values[Y] = y;
      values[Z] = z;
      values[YAW] = yaw;
      values[ROLL] = roll;
      values[CHOP] = chop;
      values[FLIP] = flip;
   }

   private static void blend(float progress) {
      for (int componentIndex = 0; componentIndex < POSE_COMPONENT_COUNT; componentIndex++) {
         targetPoseComponents[componentIndex] = swingStartPose[componentIndex] + (swingEndPose[componentIndex] - swingStartPose[componentIndex]) * progress;
      }
   }

   private static boolean settle() {
      if (!swinging && !(secondsSinceSwingEnd < 0.75F)) {
         float returnProgress = smooth((secondsSinceSwingEnd - 0.75F) / 0.35F);

         for (int componentIndex = 0; componentIndex < POSE_COMPONENT_COUNT; componentIndex++) {
            targetPoseComponents[componentIndex] = swingEndPose[componentIndex] * (1.0F - returnProgress);
         }

         if (returnProgress >= 1.0F) {
            combo = 0;
            Arrays.fill(swingEndPose, 0.0F);
         }

         return true;
      } else {
         return false;
      }
   }

   private static void compute(float swingProgress, float deltaSeconds, float swingScale) {
      float sqrtProgress = (float)Math.sqrt(swingProgress);
      float animationProgress;
      if (swinging) {
         animationProgress = swingProgress;
      } else {
         animationProgress = 1.0F;
      }

      float swingPulse = bump(swingProgress);
      String activeMode = selectedModeName;
      switch (activeMode) {
         case "Smooth": {
            set(
               targetPoseComponents,
               -0.32F * bump(sqrtProgress) * swingScale,
               0.2F * (float)Math.sin(sqrtProgress * 2.0F * Math.PI),
               -0.2F * swingPulse,
               -20.0F * (float)Math.sin(swingProgress * swingProgress * Math.PI),
               -20.0F * bump(sqrtProgress),
               -80.0F * bump(sqrtProgress) * swingScale,
               0.0F
            );
            break;
         }
         case "Stab": {
            float strokeOpacity;
            if (swingProgress < 0.35F) {
               strokeOpacity = outCubic(swingProgress / 0.35F);
            } else {
               strokeOpacity = 1.0F - smooth((swingProgress - 0.35F) / 0.65F);
            }

            set(
               targetPoseComponents,
               -0.08F * strokeOpacity,
               0.06F * strokeOpacity,
               -0.42F * strokeOpacity * swingScale,
               -12.0F * strokeOpacity,
               70.0F * strokeOpacity,
               12.0F * strokeOpacity,
               0.0F
            );
            break;
         }
         case "Slice": {
            float chargeProgress = inOut(swingProgress);
            set(
               targetPoseComponents,
               (0.15F - 0.55F * chargeProgress) * swingPulse * swingScale,
               0.05F * swingPulse,
               -0.18F * swingPulse,
               (55.0F - 120.0F * chargeProgress) * swingPulse * swingScale,
               -45.0F * swingPulse,
               -35.0F * swingPulse,
               0.0F
            );
            break;
         }
         case "Windmill": {
            set(
               targetPoseComponents,
               -0.12F * swingPulse,
               0.1F * swingPulse,
               -0.15F * swingPulse,
               0.0F,
               -10.0F * swingPulse,
               -360.0F * inOut(swingProgress),
               0.0F
            );
            break;
         }
         case "Combo Slash": {
            if (settle()) {
               return;
            }

            int threePartComboStep = combo % 3;
            switch (threePartComboStep) {
               case 0:
                  set(swingEndPose, -0.26F * swingScale, -0.04F, -0.08F, -38.0F * swingScale, 32.0F, -68.0F * swingScale, 0.0F);
                  break;
               case 1:
                  set(swingEndPose, 0.12F * swingScale, 0.1F, -0.06F, 42.0F * swingScale, -38.0F, -18.0F, 0.0F);
                  break;
               default:
                  set(swingEndPose, -0.05F, -0.06F, -0.18F, 0.0F, 0.0F, -100.0F * swingScale, -360.0F);
                  break;
            }

            float easingProgress;
            if (threePartComboStep == 2) {
               easingProgress = inOut(animationProgress);
            } else {
               easingProgress = outBack(animationProgress);
            }

            blend(easingProgress);
            targetPoseComponents[Z] -= 0.1F * swingPulse;
            if (threePartComboStep == 2) {
               targetPoseComponents[Y] += 0.12F * bump(Math.min(1.0F, swingProgress * 1.6F));
            }
            break;
         }
         case "Blade Dance": {
            if (settle()) {
               return;
            }

            int comboStep = combo % 4;
            switch (comboStep) {
               case 0: {
                  set(swingEndPose, 0.02F, 0.04F, -0.04F, 15.0F, 10.0F, -25.0F, -360.0F);
                  blend(inOut(animationProgress));
                  targetPoseComponents[X] -= 0.12F * swingPulse;
                  return;
               }
               case 1: {
                  set(swingEndPose, -0.05F, 0.04F, -0.1F, -8.0F, 80.0F, 10.0F, -360.0F);
                  blend(outBack(animationProgress));
                  targetPoseComponents[Z] -= 0.3F * swingPulse * swingScale;
                  return;
               }
               case 2: {
                  set(swingEndPose, -0.3F * swingScale, 0.0F, -0.08F, -50.0F * swingScale, 20.0F, -55.0F, -360.0F);
                  blend(outBack(animationProgress));
                  return;
               }
               default: {
                  set(swingEndPose, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -90.0F * swingScale, -1080.0F);
                  blend(inOut(animationProgress));
                  targetPoseComponents[Y] += 0.1F * swingPulse;
                  targetPoseComponents[Z] -= 0.15F * swingPulse;
                  return;
               }
            }
         }
         case "Heavy Charge": {
            if (settle()) {
               return;
            }

            int comboStep = combo % 4;
            if (comboStep < 3) {
               float comboOrdinal = comboStep + 1;
               set(swingEndPose, -0.04F * comboOrdinal, 0.05F * comboOrdinal, 0.01F * comboOrdinal, -6.0F * comboOrdinal, 12.0F * comboOrdinal * swingScale, 0.0F, 0.0F);
               blend(outBack(animationProgress));
               targetPoseComponents[CHOP] -= 14.0F * swingPulse;
               float shakeAmplitude = 0.0045F * comboOrdinal * comboOrdinal;
               targetPoseComponents[X] += shakeAmplitude * (float)Math.sin(time * 61.0F);
               targetPoseComponents[Y] += shakeAmplitude * (float)Math.sin(time * 47.0F + 1.0F);
            } else {
               set(swingEndPose, -0.04F, -0.16F, -0.25F, -6.0F, -12.0F, -115.0F * swingScale, -90.0F);
               float strokeProgress;
               if (animationProgress < 0.45F) {
                  strokeProgress = outCubic(animationProgress / 0.45F);
               } else {
                  strokeProgress = 1.0F;
               }

               blend(strokeProgress);
               float recoveryFade = smooth((animationProgress - 0.55F) / 0.45F);
               for (int componentIndex = 0; componentIndex < POSE_COMPONENT_COUNT; componentIndex++) {
                  targetPoseComponents[componentIndex] *= 1.0F - 0.75F * recoveryFade;
               }
            }
            break;
         }
         case "Momentum": {
            float momentumDecayRate;
            if (swinging) {
               momentumDecayRate = 0.4F;
            } else {
               momentumDecayRate = 1.3F;
            }

            momentum = Math.max(0.0F, momentum - deltaSeconds * momentumDecayRate);
            spin -= (float)Math.pow(momentum, 1.35) * 120.0F * deltaSeconds;
            if (momentum < 0.05F) {
               spin = Math.round(spin / 360.0F) * 360.0F;
            }

            if (spin < -36000.0F) {
               spin += 36000.0F;
            }

            float normalizedMomentum = momentum / 6.0F;
            set(
               targetPoseComponents,
               -0.06F * normalizedMomentum - 0.1F * swingPulse,
               0.05F * normalizedMomentum + 0.04F * swingPulse,
               -0.1F * normalizedMomentum - 0.12F * swingPulse,
               -10.0F * normalizedMomentum,
               20.0F * normalizedMomentum,
               -20.0F * normalizedMomentum * swingScale - 30.0F * swingPulse,
               spin
            );
            break;
         }
         case "Whirlwind": {
            if (!swinging && secondsSinceSwingEnd > 0.95F) {
               whirl = Math.round(whirl / 360.0F) * 360.0F;
            }

            if (whirl > 36000.0F) {
               whirl -= 36000.0F;
            }

            float accumulatedRotation = whirl;
            set(
               targetPoseComponents,
               0.18F * sinD(accumulatedRotation) * swingScale - 0.08F * swingPulse,
               0.06F * swingPulse,
               -0.06F * (1.0F - cosD(accumulatedRotation)) - 0.1F * swingPulse,
               30.0F * sinD(accumulatedRotation),
               -15.0F * swingPulse + 25.0F * sinD(accumulatedRotation),
               -50.0F * swingPulse * swingScale,
               0.0F
            );
            break;
         }
         default:
            Arrays.fill(targetPoseComponents, 0.0F);
      }
   }

   static {
      MODES = new String[]{"Smooth", "Stab", "Slice", "Windmill", "Combo Slash", "Blade Dance", "Heavy Charge", "Momentum", "Whirlwind"};
   }
}
