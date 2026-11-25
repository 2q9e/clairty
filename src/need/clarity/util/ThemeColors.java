package need.clarity.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import need.clarity.config.ClarityConfig;
import need.clarity.util.OpaqueControlFlow;

public final class ThemeColors {
   public static final int DEFAULT_ACCENT_RGB = 8037111;
   public static final int DEFAULT_ACCENT2_RGB = 4020641;

   private ThemeColors() {
   }

   private static JsonObject themeObject() {
      try {
         JsonElement var2 = ClarityConfig.getCurrent().get("__theme");
         if (var2 != null && var2.isJsonObject()) {
            return var2.getAsJsonObject();
         }
      } catch (Throwable var9) {
      }

      return null;
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public static boolean isEnabled() {
      int var19 = 1635479113;
      var19 = 886666133;
      JsonObject var2 = themeObject();
      if (var2 == null) {
         var19 = 1959391947;
         return true;
      } else {
         var19 = 994218988;

         JsonElement var3;
         label83: {
            label84: {
               label85: {
                  label57: {
                     label56: {
                        try {
                           var3 = var2.get("enabled");
                           if (var3 != null) {
                              var19 = 800769909;
                              if (var3.isJsonPrimitive()) {
                                 break label83;
                              }

                              var19 = 1563815747;
                              break label56;
                           }
                        } catch (Throwable var22) {
                           switch (OpaqueControlFlow.transformStateKey(var19)) {
                              case -636182687:
                                 break label57;
                              case -374375910:
                                 break label84;
                              case 2111191977:
                                 break label85;
                              default:
                                 throw new RuntimeException("Error in hash");
                           }
                        }

                        var19 = 1563815747;
                     }

                     try {
                        var19 = 514722947;
                        return true;
                     } catch (Throwable var21) {
                        switch (OpaqueControlFlow.transformStateKey(var19)) {
                           case -636182687:
                              break;
                           case -374375910:
                              break label84;
                           case 2111191977:
                              break label85;
                           default:
                              throw new RuntimeException("Error in hash");
                        }
                     }
                  }

                  var19 = nmcfwaikpiazabqj(var19, 162635515);
                  return (byte)(854789398 ^ var19) != 0;
               }

               var19 = nmcfwaikpiazabqj(var19, 491375202);
               return (byte)(854789398 ^ var19) != 0;
            }

            var19 = nmcfwaikpiazabqj(var19, 1875305044);
            return (byte)(854789398 ^ var19) != 0;
         }

         var19 = 462178700;

         try {
            boolean var11 = var3.getAsBoolean();
            var19 = 2112612033;
            return var11;
         } catch (Throwable var20) {
            var19 = 854789399;
            return (byte)(854789398 ^ var19) != 0;
         }
      }
   }

   private static int readHex(String var0, int var1) {
      JsonObject var4 = themeObject();
      if (var4 == null) {
         return var1;
      } else {
         try {
            JsonElement var5 = var4.get(var0);
            if (var5 != null && var5.isJsonPrimitive()) {
               return parseHexRgb(var5.getAsString(), var1);
            }
         } catch (Throwable var18) {
         }

         return var1;
      }
   }

   public static int getAccentRgb() {
      return readHex("accent", 8037111);
   }

   public static int getAccent2Rgb() {
      return readHex("accent2", 4020641);
   }

   public static int getAccentArgb() {
      int var1 = getAccentRgb();
      return 0xFF000000 | var1;
   }

   public static int getAccent2Argb() {
      int var1 = getAccent2Rgb();
      return 0xFF000000 | var1;
   }

   public static int getSurfaceRgb() {
      return readHex("surface", 1448742);
   }

   public static int getBorderRgb() {
      return readHex("border", 2765122);
   }

   public static int getTextRgb() {
      return readHex("text", 15592944);
   }

   public static int getMutedRgb() {
      return readHex("muted", 9145235);
   }

   public static boolean isLight() {
      int var4 = getSurfaceRgb();
      int var10000 = var4 >> 16 & 0xFF;
      int var6 = var4 >> 8 & 0xFF;
      int var7 = var4 & 0xFF;
      double var16 = 0.299;
      double var30 = var10000;
      boolean var25;
      if (var16 * var30 + 0.587 * var6 + 0.114 * var7 > 140.0) {
         var25 = true;
      } else {
         var25 = false;
      }

      return var25;
   }

   public static int resolveRgb(Object var0, int var1, boolean var2) {
      int var5 = themedRgb(var0, var2);
      return var5 >= 0 ? var5 : parseHexRgb(var0, var1);
   }

   public static int resolveArgb(Object var0, int var1, boolean var2) {
      if (isThemeValue(var0)) {
         int var12;
         if (var0.toString().trim().equalsIgnoreCase("theme2")) {
            var12 = getAccent2Argb();
         } else {
            var12 = getAccentArgb();
         }

         return var12;
      } else if (isEnabled()) {
         int var17;
         if (var2) {
            var17 = getAccent2Argb();
         } else {
            var17 = getAccentArgb();
         }

         return var17;
      } else {
         return parseArgb(var0, var1);
      }
   }

   public static boolean isThemeValue(Object var0) {
      if (var0 == null) {
         return false;
      } else {
         String var3 = var0.toString().trim();
         boolean var12;
         if (!var3.equalsIgnoreCase("theme") && !var3.equalsIgnoreCase("theme2")) {
            var12 = false;
         } else {
            var12 = true;
         }

         return var12;
      }
   }

   private static int themedRgb(Object var0, boolean var1) {
      if (isThemeValue(var0)) {
         int var14;
         if (var0.toString().trim().equalsIgnoreCase("theme2")) {
            var14 = getAccent2Rgb();
         } else {
            var14 = getAccentRgb();
         }

         return var14;
      } else if (isEnabled()) {
         int var15;
         if (var1) {
            var15 = getAccent2Rgb();
         } else {
            var15 = getAccentRgb();
         }

         return var15;
      } else {
         return -1;
      }
   }

   private static boolean looksLikeHex(String var0) {
      if (var0 == null) {
         return false;
      } else {
         String var8;
         if (var0.startsWith("#")) {
            var8 = var0.substring(1);
         } else {
            var8 = var0;
         }

         String var3 = var8;
         if (var8.length() != 6 && var8.length() != 8) {
            return false;
         } else {
            for (int var4 = 0; var4 < var3.length(); var4++) {
               if (Character.digit(var3.charAt(var4), 16) < 0) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   public static int parseHexRgb(Object var0, int var1) {
      if (var0 == null) {
         return var1;
      } else {
         String var4 = var0.toString().trim();
         if (var4.startsWith("#")) {
            var4 = var4.substring(1);
         }

         try {
            if (var4.length() == 6) {
               return (int)Long.parseLong(var4, 16) & 16777215;
            }

            if (var4.length() == 8) {
               return (int)Long.parseLong(var4, 16) & 16777215;
            }
         } catch (NumberFormatException var29) {
         }

         return var1;
      }
   }

   public static int parseArgb(Object var0, int var1) {
      if (var0 == null) {
         return var1;
      } else {
         String var6 = var0.toString().trim();
         if (var6.startsWith("#")) {
            var6 = var6.substring(1);
         }

         try {
            if (var6.length() == 6) {
               return (int)(4278190080L | Long.parseLong(var6, 16));
            }

            if (var6.length() == 8) {
               return (int)Long.parseLong(var6, 16);
            }
         } catch (NumberFormatException var31) {
         }

         return var1;
      }
   }

   private static int nmcfwaikpiazabqj(int var0, int var1) {
      return var0 ^ var1;
   }
}
