package need.clarity.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import need.clarity.config.ClarityConfig;

public final class ThemeColors {
   public static final int DEFAULT_ACCENT_RGB = 8037111;
   public static final int DEFAULT_ACCENT2_RGB = 4020641;

   private ThemeColors() {
   }

   private static JsonObject themeObject() {
      try {
         JsonElement themeElement = ClarityConfig.getCurrent().get("__theme");
         if (themeElement != null && themeElement.isJsonObject()) {
            return themeElement.getAsJsonObject();
         }
      } catch (Throwable ignoredThemeLookupFailure) {
      }

      return null;
   }

   public static boolean isEnabled() {
      JsonObject themeSettings = themeObject();
      if (themeSettings == null) {
         return true;
      }

      try {
         JsonElement enabledSettingElement = themeSettings.get("enabled");
         if (enabledSettingElement == null || !enabledSettingElement.isJsonPrimitive()) {
            return true;
         }

         return enabledSettingElement.getAsBoolean();
      } catch (Throwable ignoredEnabledReadFailure) {
         return true;
      }
   }

   private static int readHex(String themeKey, int fallbackRgb) {
      JsonObject themeSettings = themeObject();
      if (themeSettings == null) {
         return fallbackRgb;
      } else {
         try {
            JsonElement themeValue = themeSettings.get(themeKey);
            if (themeValue != null && themeValue.isJsonPrimitive()) {
               return parseHexRgb(themeValue.getAsString(), fallbackRgb);
            }
         } catch (Throwable ignoredThemeValueFailure) {
         }

         return fallbackRgb;
      }
   }

   public static int getAccentRgb() {
      return readHex("accent", 8037111);
   }

   public static int getAccent2Rgb() {
      return readHex("accent2", 4020641);
   }

   public static int getAccentArgb() {
      int accentRgb = getAccentRgb();
      return 0xFF000000 | accentRgb;
   }

   public static int getAccent2Argb() {
      int accentRgb = getAccent2Rgb();
      return 0xFF000000 | accentRgb;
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
      int surfaceRgb = getSurfaceRgb();
      int surfaceRed = surfaceRgb >> 16 & 0xFF;
      int surfaceGreen = surfaceRgb >> 8 & 0xFF;
      int surfaceBlue = surfaceRgb & 0xFF;
      double redLuminanceWeight = 0.299;
      double redChannel = surfaceRed;
      boolean lightSurface;
      if (redLuminanceWeight * redChannel + 0.587 * surfaceGreen + 0.114 * surfaceBlue > 140.0) {
         lightSurface = true;
      } else {
         lightSurface = false;
      }

      return lightSurface;
   }

   public static int resolveRgb(Object colorValue, int fallbackRgb, boolean useSecondAccent) {
      int themedColor = themedRgb(colorValue, useSecondAccent);
      return themedColor >= 0 ? themedColor : parseHexRgb(colorValue, fallbackRgb);
   }

   public static int resolveArgb(Object colorValue, int fallbackArgb, boolean useSecondAccent) {
      if (isThemeValue(colorValue)) {
         int explicitThemeColor;
         if (colorValue.toString().trim().equalsIgnoreCase("theme2")) {
            explicitThemeColor = getAccent2Argb();
         } else {
            explicitThemeColor = getAccentArgb();
         }

         return explicitThemeColor;
      } else if (isEnabled()) {
         int configuredAccentColor;
         if (useSecondAccent) {
            configuredAccentColor = getAccent2Argb();
         } else {
            configuredAccentColor = getAccentArgb();
         }

         return configuredAccentColor;
      } else {
         return parseArgb(colorValue, fallbackArgb);
      }
   }

   public static boolean isThemeValue(Object colorValue) {
      if (colorValue == null) {
         return false;
      } else {
         String normalizedValue = colorValue.toString().trim();
         boolean isThemeToken;
         if (!normalizedValue.equalsIgnoreCase("theme") && !normalizedValue.equalsIgnoreCase("theme2")) {
            isThemeToken = false;
         } else {
            isThemeToken = true;
         }

         return isThemeToken;
      }
   }

   private static int themedRgb(Object colorValue, boolean useSecondAccent) {
      if (isThemeValue(colorValue)) {
         int explicitThemeRgb;
         if (colorValue.toString().trim().equalsIgnoreCase("theme2")) {
            explicitThemeRgb = getAccent2Rgb();
         } else {
            explicitThemeRgb = getAccentRgb();
         }

         return explicitThemeRgb;
      } else if (isEnabled()) {
         int configuredAccentRgb;
         if (useSecondAccent) {
            configuredAccentRgb = getAccent2Rgb();
         } else {
            configuredAccentRgb = getAccentRgb();
         }

         return configuredAccentRgb;
      } else {
         return -1;
      }
   }

   private static boolean looksLikeHex(String value) {
      if (value == null) {
         return false;
      } else {
         String unprefixedHex;
         if (value.startsWith("#")) {
            unprefixedHex = value.substring(1);
         } else {
            unprefixedHex = value;
         }

         String hexDigits = unprefixedHex;
         if (unprefixedHex.length() != 6 && unprefixedHex.length() != 8) {
            return false;
         } else {
            for (int digitIndex = 0; digitIndex < hexDigits.length(); digitIndex++) {
               if (Character.digit(hexDigits.charAt(digitIndex), 16) < 0) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   public static int parseHexRgb(Object value, int fallbackRgb) {
      if (value == null) {
         return fallbackRgb;
      } else {
         String hexText = value.toString().trim();
         if (hexText.startsWith("#")) {
            hexText = hexText.substring(1);
         }

         try {
            if (hexText.length() == 6) {
               return (int)Long.parseLong(hexText, 16) & 16777215;
            }

            if (hexText.length() == 8) {
               return (int)Long.parseLong(hexText, 16) & 16777215;
            }
         } catch (NumberFormatException ignoredHexParseFailure) {
         }

         return fallbackRgb;
      }
   }

   public static int parseArgb(Object value, int fallbackArgb) {
      if (value == null) {
         return fallbackArgb;
      } else {
         String hexText = value.toString().trim();
         if (hexText.startsWith("#")) {
            hexText = hexText.substring(1);
         }

         try {
            if (hexText.length() == 6) {
               return (int)(4278190080L | Long.parseLong(hexText, 16));
            }

            if (hexText.length() == 8) {
               return (int)Long.parseLong(hexText, 16);
            }
         } catch (NumberFormatException ignoredHexParseFailure) {
         }

         return fallbackArgb;
      }
   }
}
