package need.clarity.util;

import need.clarity.config.ClarityConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import need.clarity.util.OpaqueControlFlow;

public final class RotationGcd {
   private RotationGcd() {
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public static boolean enabled() {
      int controlFlowStateKey = 1724183377;
      controlFlowStateKey = 737045068;

      label97: {
         label98: {
            label99: {
               label76: {
                  label100: {
                     label64: {
                        try {
                           Object enabledSetting = ClarityConfig.getSetting("Kill Aura", "GCD Fix");
                           if (enabledSetting instanceof Boolean) {
                              controlFlowStateKey = 1289474571;
                              if (!(Boolean)enabledSetting) {
                                 break label100;
                              }

                              controlFlowStateKey = 700352360;
                              break label64;
                           }
                        } catch (Throwable settingReadFailure) {
                           switch (OpaqueControlFlow.transformStateKey(controlFlowStateKey)) {
                              case -9232901:
                                 break label99;
                              case 1307851585:
                                 break label97;
                              case 1601393249:
                                 break label98;
                              case 1725861978:
                                 break label76;
                              default:
                                 throw new RuntimeException("Error in hash");
                           }
                        }

                        controlFlowStateKey = 700352360;
                     }

                     boolean enabled;
                     try {
                        enabled = true;
                     } catch (Throwable defaultEnableFailure) {
                        switch (OpaqueControlFlow.transformStateKey(controlFlowStateKey)) {
                           case -9232901:
                              break label99;
                           case 1307851585:
                              break label97;
                           case 1601393249:
                              break label98;
                           case 1725861978:
                              break label76;
                           default:
                              throw new RuntimeException("Error in hash");
                        }
                     }

                     controlFlowStateKey = 848589953;
                     controlFlowStateKey = 1340632802;
                     controlFlowStateKey = 733697976;
                     return enabled;
                  }

                  controlFlowStateKey = 2146329535;

                  try {
                     boolean disabled = false;
                     controlFlowStateKey = 733697976;
                     return disabled;
                  } catch (Throwable disabledStateFailure) {
                     switch (OpaqueControlFlow.transformStateKey(controlFlowStateKey)) {
                        case -9232901:
                           break label99;
                        case 1307851585:
                           break label97;
                        case 1601393249:
                           break label98;
                        case 1725861978:
                           break;
                        default:
                           throw new RuntimeException("Error in hash");
                     }
                  }
               }

               controlFlowStateKey = 465258010 ^ controlFlowStateKey;
               return (byte)(1465947152 ^ controlFlowStateKey) != 0;
            }

            controlFlowStateKey = 680458158 ^ controlFlowStateKey;
            return (byte)(1465947152 ^ controlFlowStateKey) != 0;
         }

         controlFlowStateKey = ybfkqdmzummboceu(controlFlowStateKey, 2089746013);
         return (byte)(1465947152 ^ controlFlowStateKey) != 0;
      }

      controlFlowStateKey = ybfkqdmzummboceu(controlFlowStateKey, 2128483193);
      return (byte)(1465947152 ^ controlFlowStateKey) != 0;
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

   private static int ybfkqdmzummboceu(int state, int xorMask) {
      return xorMask ^ state;
   }
}
