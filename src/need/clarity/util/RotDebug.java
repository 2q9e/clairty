package need.clarity.util;

import need.clarity.config.ClarityConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import need.clarity.util.OpaqueControlFlow;

public final class RotDebug {
   public static final float LIMIT = 80.0F;
   private static long lastReportTimeMillis = 0L;

   private RotDebug() {
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public static boolean enabled() {
      int controlFlowStateKey = 963981319;
      controlFlowStateKey = 798484201;

      label97: {
         label98: {
            label99: {
               label76: {
                  label100: {
                     label64: {
                        try {
                           Object debugSettingValue = ClarityConfig.getSetting("Kill Aura", "Debug Pitch");
                           if (debugSettingValue instanceof Boolean) {
                              controlFlowStateKey = 1651111755;
                              if (!(Boolean)debugSettingValue) {
                                 break label100;
                              }

                              controlFlowStateKey = 2103450446;
                              break label64;
                           }
                        } catch (Throwable settingReadFailure) {
                           switch (OpaqueControlFlow.transformStateKey(controlFlowStateKey)) {
                              case -1629975173:
                                 break label98;
                              case -352265613:
                                 break label76;
                              case 323992155:
                                 break label99;
                              case 2092906313:
                                 break label97;
                              default:
                                 throw new RuntimeException("Error in hash");
                           }
                        }

                        controlFlowStateKey = 2103450446;
                     }

                     boolean enabled;
                     try {
                        enabled = true;
                     } catch (Throwable defaultEnableFailure) {
                        switch (OpaqueControlFlow.transformStateKey(controlFlowStateKey)) {
                           case -1629975173:
                              break label98;
                           case -352265613:
                              break label76;
                           case 323992155:
                              break label99;
                           case 2092906313:
                              break label97;
                           default:
                              throw new RuntimeException("Error in hash");
                        }
                     }

                     controlFlowStateKey = 973672093;
                     controlFlowStateKey = 322647586;
                     controlFlowStateKey = 1581162708;
                     return enabled;
                  }

                  controlFlowStateKey = 1943736751;

                  try {
                     boolean disabled = false;
                     controlFlowStateKey = 1581162708;
                     return disabled;
                  } catch (Throwable disabledStateFailure) {
                     switch (OpaqueControlFlow.transformStateKey(controlFlowStateKey)) {
                        case -1629975173:
                           break label98;
                        case -352265613:
                           break;
                        case 323992155:
                           break label99;
                        case 2092906313:
                           break label97;
                        default:
                           throw new RuntimeException("Error in hash");
                     }
                  }
               }

               controlFlowStateKey = 1833026348 ^ controlFlowStateKey;
               return (byte)(270653539 ^ controlFlowStateKey) != 0;
            }

            controlFlowStateKey = dhkgkgcqmazxhozf(controlFlowStateKey, 1917333289);
            return (byte)(270653539 ^ controlFlowStateKey) != 0;
         }

         controlFlowStateKey = dhkgkgcqmazxhozf(controlFlowStateKey, 1677380045);
         return (byte)(270653539 ^ controlFlowStateKey) != 0;
      }

      controlFlowStateKey = dhkgkgcqmazxhozf(controlFlowStateKey, 1068908171);
      return (byte)(270653539 ^ controlFlowStateKey) != 0;
   }

   public static String callers(int startFrame, int frameLimit) {
      Throwable stackTraceCapture = new Throwable();
      StackTraceElement[] stackTrace = stackTraceCapture.getStackTrace();
      StringBuilder callChainBuilder = new StringBuilder();
      StringBuilder resultBuilder = callChainBuilder;

      for (int frameIndex = startFrame; frameIndex < stackTrace.length && frameIndex < startFrame + frameLimit; frameIndex++) {
         String className = stackTrace[frameIndex].getClassName();
         String simpleClassName = className.substring(className.lastIndexOf(46) + 1);
         if (resultBuilder.length() > 0) {
            resultBuilder.append(" <- ");
         }

         resultBuilder.append(simpleClassName).append('.').append(stackTrace[frameIndex].getMethodName()).append(':').append(stackTrace[frameIndex].getLineNumber());
      }

      return resultBuilder.toString();
   }

   public static void report(String message) {
      try {
         long currentTimeMillis = System.currentTimeMillis();
         if (currentTimeMillis - lastReportTimeMillis < 1000L) {
            return;
         }

         lastReportTimeMillis = currentTimeMillis;
         String prefixedMessage = "[Clarity rot] " + message;
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft != null && minecraft.player != null) {
            minecraft.player.displayClientMessage(Component.literal(prefixedMessage), false);
         }
      } catch (Throwable reportingFailure) {
      }
   }

   private static int dhkgkgcqmazxhozf(int state, int xorMask) {
      return xorMask ^ state;
   }
}
