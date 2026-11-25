package need.clarity.util;

import need.clarity.config.ClarityConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import need.clarity.util.OpaqueControlFlow;

public final class RotDebug {
   public static final float LIMIT = 80.0F;
   private static long last = 0L;

   private RotDebug() {
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public static boolean enabled() {
      int var17 = 963981319;
      var17 = 798484201;

      label97: {
         label98: {
            label99: {
               label76: {
                  label100: {
                     label64: {
                        try {
                           Object var2 = ClarityConfig.getSetting("Kill Aura", "Debug Pitch");
                           if (var2 instanceof Boolean) {
                              var17 = 1651111755;
                              if (!(Boolean)var2) {
                                 break label100;
                              }

                              var17 = 2103450446;
                              break label64;
                           }
                        } catch (Throwable var20) {
                           switch (OpaqueControlFlow.transformStateKey(var17)) {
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

                        var17 = 2103450446;
                     }

                     boolean var13;
                     try {
                        var13 = true;
                     } catch (Throwable var19) {
                        switch (OpaqueControlFlow.transformStateKey(var17)) {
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

                     var17 = 973672093;
                     var17 = 322647586;
                     var17 = 1581162708;
                     return var13;
                  }

                  var17 = 1943736751;

                  try {
                     boolean var26 = false;
                     var17 = 1581162708;
                     return var26;
                  } catch (Throwable var18) {
                     switch (OpaqueControlFlow.transformStateKey(var17)) {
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

               var17 = 1833026348 ^ var17;
               return (byte)(270653539 ^ var17) != 0;
            }

            var17 = dhkgkgcqmazxhozf(var17, 1917333289);
            return (byte)(270653539 ^ var17) != 0;
         }

         var17 = dhkgkgcqmazxhozf(var17, 1677380045);
         return (byte)(270653539 ^ var17) != 0;
      }

      var17 = dhkgkgcqmazxhozf(var17, 1068908171);
      return (byte)(270653539 ^ var17) != 0;
   }

   public static String callers(int var0, int var1) {
      Throwable var2 = new Throwable();
      StackTraceElement[] var4 = var2.getStackTrace();
      StringBuilder var9 = new StringBuilder();
      StringBuilder var5 = var9;

      for (int var6 = var0; var6 < var4.length && var6 < var0 + var1; var6++) {
         String var7 = var4[var6].getClassName();
         String var52 = var7.substring(var7.lastIndexOf(46) + 1);
         if (var5.length() > 0) {
            var5.append(" <- ");
         }

         var5.append(var52).append('.').append(var4[var6].getMethodName()).append(':').append(var4[var6].getLineNumber());
      }

      return var5.toString();
   }

   public static void report(String var0) {
      try {
         long var6 = System.currentTimeMillis();
         if (var6 - last < 1000L) {
            return;
         }

         last = var6;
         String var8 = "[Clarity rot] " + var0;
         Minecraft var9 = Minecraft.getInstance();
         if (var9 != null && var9.player != null) {
            var9.player.displayClientMessage(Component.literal(var8), false);
         }
      } catch (Throwable var10) {
      }
   }

   private static int dhkgkgcqmazxhozf(int var0, int var1) {
      return var1 ^ var0;
   }
}
