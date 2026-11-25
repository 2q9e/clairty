package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;

public class Ambience extends ModuleBase {
   private static Ambience instance;
   private static final int DEFAULT_FOG_COLOUR_RGB = 12638463;
   private static final int DEFAULT_LIGHTMAP_COLOUR_RGB = 16777215;
   private static final int DEFAULT_SKY_COLOUR_RGB = 7907327;
   private static final int DEFAULT_SKY_GRADIENT_COLOUR_RGB = 1714796;

   public Ambience() {
      super("Ambience", "Visual");
      instance = this;
      Hooks.bool0("Ambience.overrideTime", Ambience::isTimeOverrideEnabled);
      Hooks.dbl0("Ambience.dayTime", Ambience::timeOfDay);
      Hooks.bool0("Ambience.overrideWeather", Ambience::isWeatherOverrideEnabled);
      Hooks.obj0("Ambience.weatherMode", Ambience::weatherMode);
      Hooks.bool0("Ambience.overrideFogColour", Ambience::isFogColourOverrideEnabled);
      Hooks.obj0("Ambience.fogColour", Ambience::fogColourComponents);
      Hooks.bool0("Ambience.overrideFogDistance", Ambience::isFogDistanceOverrideEnabled);
      Hooks.dbl0("Ambience.fogDistanceChunks", Ambience::fogDistanceChunks);
      Hooks.bool0("Ambience.overrideLightmap", Ambience::isLightmapOverrideEnabled);
      Hooks.obj0("Ambience.lightmapColour", Ambience::lightmapColourComponents);
      Hooks.bool0("Ambience.overrideSkyColour", Ambience::isSkyColourOverrideEnabled);
      Hooks.obj0("Ambience.skyColour", Ambience::skyColourComponents);
      Hooks.bool0("Ambience.skyGradient", Ambience::isSkyGradientEnabled);
      Hooks.obj0("Ambience.skyGradientColour2", Ambience::skyGradientSecondaryColourComponents);
   }

   @Override
   public void onEnable() {
      String[] settingsToEnable = {
         "Override Time",
         "Override Weather",
         "Override Fog Colour",
         "Override Fog Distance",
         "Override Lightmap",
         "Override Sky Colour"
      };

      for (String settingName : settingsToEnable) {
         try {
            ClarityConfig.putSetting(this.getName(), settingName, true);
         } catch (Throwable ignored) {
         }
      }
   }

   @Override
   public void onDisable() {
   }

   public static boolean isTimeOverrideEnabled() {
      Ambience ambience = instance;
      return ambience != null && ambience.isEnabled() && ambience.getSetting("Override Time", false);
   }

   public static long timeOfDay() {
      Ambience ambience = instance;
      int timeOfDay = ambience != null ? ambience.getSetting("Time of Day", 6000) : 6000;
      return Math.clamp((long)timeOfDay, 0, 23999);
   }

   public static float resolveTimeOfDayFraction(float vanillaFraction) {
      return isTimeOverrideEnabled() ? (float)timeOfDay() / 24000.0F : vanillaFraction;
   }

   public static boolean isWeatherOverrideEnabled() {
      Ambience ambience = instance;
      return ambience != null && ambience.isEnabled() && ambience.getSetting("Override Weather", false);
   }

   public static String weatherMode() {
      Ambience ambience = instance;
      return ambience != null ? ambience.getSetting("Weather", "Clear") : "Clear";
   }

   public static boolean isFogColourOverrideEnabled() {
      Ambience ambience = instance;
      return ambience != null && ambience.isEnabled() && ambience.getSetting("Override Fog Colour", false);
   }

   public static float[] fogColourComponents() {
      Ambience ambience = instance;
      String colour = ambience != null ? ambience.getSetting("Fog Colour", "#c0d8ff") : "#c0d8ff";
      return resolveColourComponents(colour, DEFAULT_FOG_COLOUR_RGB, false);
   }

   public static boolean isFogDistanceOverrideEnabled() {
      Ambience ambience = instance;
      return ambience != null && ambience.isEnabled() && ambience.getSetting("Override Fog Distance", false);
   }

   public static int fogDistanceChunks() {
      Ambience ambience = instance;
      int distance = ambience != null ? ambience.getSetting("Fog Distance", 16) : 16;
      return Math.max(0, (byte)distance);
   }

   public static boolean isLightmapOverrideEnabled() {
      Ambience ambience = instance;
      return ambience != null && ambience.isEnabled() && ambience.getSetting("Override Lightmap", false);
   }

   public static float[] lightmapColourComponents() {
      Ambience ambience = instance;
      String colour = ambience != null ? ambience.getSetting("Lightmap Colour", "#ffffff") : "#ffffff";
      int rgb = ThemeColors.resolveRgb(colour, DEFAULT_LIGHTMAP_COLOUR_RGB, false);
      return toColourComponents(rgb);
   }

   public static boolean isSkyColourOverrideEnabled() {
      Ambience ambience = instance;
      return ambience != null && ambience.isEnabled() && ambience.getSetting("Override Sky Colour", false);
   }

   public static float[] skyColourComponents() {
      Ambience ambience = instance;
      String colour = ambience != null ? ambience.getSetting("Sky Colour", "#78a7ff") : "#78a7ff";
      return resolveColourComponents(colour, DEFAULT_SKY_COLOUR_RGB, false);
   }

   public static boolean isSkyGradientEnabled() {
      Ambience ambience = instance;
      return ambience != null && ambience.isEnabled() && ambience.getSetting("Sky Gradient", false);
   }

   public static float[] skyGradientSecondaryColourComponents() {
      Ambience ambience = instance;
      String colour = ambience != null ? ambience.getSetting("Sky Gradient Colour 2", "#1a2a6c") : "#1a2a6c";
      return resolveColourComponents(colour, DEFAULT_SKY_GRADIENT_COLOUR_RGB, true);
   }

   private static float[] resolveColourComponents(String colour, int fallbackRgb, boolean allowTheme) {
      return toColourComponents(ThemeColors.resolveRgb(colour, fallbackRgb, allowTheme));
   }

   private static float[] toColourComponents(int rgb) {
      return new float[]{
         (rgb >> 16 & 0xFF) / 255.0F,
         (rgb >> 8 & 0xFF) / 255.0F,
         (rgb & 0xFF) / 255.0F
      };
   }
}
