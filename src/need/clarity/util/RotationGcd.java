package need.clarity.util;

import need.clarity.config.ClarityConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class RotationGcd {
   private RotationGcd() {
   }

   public static boolean enabled() {
      try {
         Object enabledSetting = ClarityConfig.getSetting("Kill Aura", "GCD Fix");
         return !(enabledSetting instanceof Boolean) || (Boolean)enabledSetting;
      } catch (Throwable ignoredSettingReadFailure) {
         return true;
      }
   }

   public static float step() {
      try {
         double sensitivityScale = (Double)Minecraft.getInstance().options.sensitivity().get() * 0.6 + 0.2;
         return (float)(sensitivityScale * sensitivityScale * sensitivityScale * 8.0 * 0.15);
      } catch (Throwable sensitivityReadFailure) {
         return 0.15F;
      }
   }

   public static float snapYaw(float currentYaw, float targetYaw) {
      float rotationStep = step();
      if (rotationStep < 1.0E-4F) {
         return targetYaw;
      } else {
         float snappedYawDelta = Math.round(Mth.wrapDegrees(targetYaw - currentYaw) / rotationStep) * rotationStep;
         return currentYaw + snappedYawDelta;
      }
   }

   public static float snapPitch(float currentPitch, float targetPitch) {
      float rotationStep = step();
      if (rotationStep < 1.0E-4F) {
         return Mth.clamp(targetPitch, -90.0F, 90.0F);
      } else {
         float snappedPitchDelta = Math.round((targetPitch - currentPitch) / rotationStep) * rotationStep;
         float snappedPitch = currentPitch + snappedPitchDelta;

         while (snappedPitch > 90.0F) {
            snappedPitch -= rotationStep;
         }

         while (snappedPitch < -90.0F) {
            snappedPitch += rotationStep;
         }

         return snappedPitch;
      }
   }
}
