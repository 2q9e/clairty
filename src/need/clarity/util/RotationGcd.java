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
      int var17 = 1724183377;
      var17 = 737045068;

      label97: {
         label98: {
            label99: {
               label76: {
                  label100: {
                     label64: {
                        try {
                           Object var2 = ClarityConfig.getSetting("Kill Aura", "GCD Fix");
                           if (var2 instanceof Boolean) {
                              var17 = 1289474571;
                              if (!(Boolean)var2) {
                                 break label100;
                              }

                              var17 = 700352360;
                              break label64;
                           }
                        } catch (Throwable var20) {
                           switch (OpaqueControlFlow.transformStateKey(var17)) {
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

                        var17 = 700352360;
                     }

                     boolean var13;
                     try {
                        var13 = true;
                     } catch (Throwable var19) {
                        switch (OpaqueControlFlow.transformStateKey(var17)) {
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

                     var17 = 848589953;
                     var17 = 1340632802;
                     var17 = 733697976;
                     return var13;
                  }

                  var17 = 2146329535;

                  try {
                     boolean var26 = false;
                     var17 = 733697976;
                     return var26;
                  } catch (Throwable var18) {
                     switch (OpaqueControlFlow.transformStateKey(var17)) {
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

               var17 = 465258010 ^ var17;
               return (byte)(1465947152 ^ var17) != 0;
            }

            var17 = 680458158 ^ var17;
            return (byte)(1465947152 ^ var17) != 0;
         }

         var17 = ybfkqdmzummboceu(var17, 2089746013);
         return (byte)(1465947152 ^ var17) != 0;
      }

      var17 = ybfkqdmzummboceu(var17, 2128483193);
      return (byte)(1465947152 ^ var17) != 0;
   }

   public static float step() {
      try {
         double var5 = (Double)Minecraft.getInstance().options.sensitivity().get() * 0.6 + 0.2;
         return (float)(var5 * var5 * var5 * 8.0 * 0.15);
      } catch (Throwable var30) {
         return 0.15F;
      }
   }

   public static float snapYaw(float var0, float var1) {
      float var5 = step();
      if (var5 < 1.0E-4F) {
         return var1;
      } else {
         float var20 = Math.round(Mth.wrapDegrees(var1 - var0) / var5) * var5;
         return var0 + var20;
      }
   }

   public static float snapPitch(float var0, float var1) {
      float var5 = step();
      if (var5 < 1.0E-4F) {
         return Mth.clamp(var1, -90.0F, 90.0F);
      } else {
         float var31 = Math.round((var1 - var0) / var5) * var5;
         float var7 = var0 + var31;

         while (var7 > 90.0F) {
            var7 -= var5;
         }

         while (var7 < -90.0F) {
            var7 += var5;
         }

         return var7;
      }
   }

   private static int ybfkqdmzummboceu(int var0, int var1) {
      return var1 ^ var0;
   }
}
