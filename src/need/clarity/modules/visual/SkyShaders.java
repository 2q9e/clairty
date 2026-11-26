package need.clarity.modules.visual;

import java.util.Locale;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;

public class SkyShaders extends ModuleBase {
   public static final String[] PRESETS;
   private static SkyShaders instance;
   private static float[] animatedPrimaryColor;
   private static float[] animatedSecondaryColor;
   private static long lastNaturalColorUpdateNanos = 0L;

   public SkyShaders() {
      super("Sky Shaders", "Visual");
      instance = this;
      Hooks.bool0("SkyShaders.matchFog", SkyShaders::matchFog);
      Hooks.bool0("SkyShaders.hideClouds", SkyShaders::hideClouds);
      Hooks.bool0("SkyShaders.keepSunMoon", SkyShaders::keepSunMoon);
      Hooks.obj0("SkyShaders.preset", SkyShaders::preset);
      Hooks.obj0("SkyShaders.colors", SkyShaders::colors);
      Hooks.obj1("SkyShaders.horizon", arguments -> {
         Object[] horizonArguments = (Object[])arguments;
         return horizon((String)horizonArguments[0], (float[])horizonArguments[1], (float[])horizonArguments[2]);
      });
   }

   public static boolean active() {
      SkyShaders skyShaders = instance;
      boolean isActive;
      if (skyShaders != null && skyShaders.isEnabled()) {
         isActive = true;
      } else {
         isActive = false;
      }

      return isActive;
   }

   public static String preset() {
      String configuredPreset;
      if (instance != null) {
         configuredPreset = instance.getSetting("Preset", "Aurora");
      } else {
         configuredPreset = "Aurora";
      }

      for (String availablePreset : PRESETS) {
         if (availablePreset.equals(configuredPreset)) {
            return availablePreset;
         }
      }

      return "Aurora";
   }

   public static String normalizePresetKey(String presetName) {
      return presetName.toLowerCase(Locale.ROOT).replace(" ", "");
   }

   public static float speed() {
      return clamp(getSettingValue("Speed", 1.0F), 0.0F, 5.0F);
   }

   public static float brightness() {
      return clamp(getSettingValue("Brightness", 1.0F), 0.0F, 3.0F);
   }

   public static float intensity() {
      return clamp(getSettingValue("Intensity", 1.0F), 0.0F, 3.0F);
   }

   public static float shaderScale() {
      return clamp(getSettingValue("Scale", 1.0F), 0.25F, 3.0F);
   }

   public static float starAmount() {
      return clamp(getSettingValue("Stars", 1.0F), 0.0F, 3.0F);
   }

   public static float skyRotation() {
      return clamp(getSettingValue("Sky Rotation", 0.3F), -5.0F, 5.0F);
   }

   public static float horizonBlend() {
      return clamp(getSettingValue("Horizon Blend", 0.5F), 0.0F, 1.0F);
   }

   public static boolean matchFog() {
      return getSettingValue("Match Fog", true);
   }

   public static boolean keepSunMoon() {
      return getSettingValue("Sun & Moon", false);
   }

   public static boolean hideClouds() {
      boolean shouldHideClouds;
      if (active() && getSettingValue("Hide Clouds", true)) {
         shouldHideClouds = true;
      } else {
         shouldHideClouds = false;
      }

      return shouldHideClouds;
   }

   public static boolean renderInEnd() {
      return getSettingValue("In The End", true);
   }

   public static float resolutionScale() {
      String resolutionName;
      if (instance != null) {
         resolutionName = instance.getSetting("Resolution", "Full");
      } else {
         resolutionName = "Full";
      }

      return switch (resolutionName) {
         case "50%" -> 0.5F;
         case "75%" -> 0.75F;
         default -> 1.0F;
      };
   }

   private static int[] presetRgbColors(String presetName) {
      return switch (presetName) {
         case "Galaxy" -> new int[]{16763274, 9413375};
         case "Black Hole" -> new int[]{16767392, 16738847};
         case "Thunderstorm" -> new int[]{13227775, 5923712};
         case "Nebula" -> new int[]{16727450, 3065343};
         case "Synthwave" -> new int[]{16722541, 383464};
         case "Blood Moon" -> new int[]{16726831, 5900810};
         case "Dreamscape" -> new int[]{8300543, 16757703};
         case "Prism" -> new int[]{ThemeColors.getAccentRgb(), ThemeColors.getAccent2Rgb()};
         default -> new int[]{2883464, 9063935};
      };
   }

   public static float[][] colors() {
      String presetName = preset();
      if ("Prism".equals(presetName) && getSettingValue("Natural Colors", true)) {
         return animatedThemeColors();
      } else {
         int[] presetColors = presetRgbColors(presetName);
         int primaryRgb = presetColors[0];
         int secondaryRgb = presetColors[1];
         if (!getSettingValue("Natural Colors", true) && instance != null) {
            Object configuredPrimaryColor = instance.getSetting("Color", null);
            Object configuredSecondaryColor = instance.getSetting("Second Color", null);
            primaryRgb = ThemeColors.resolveRgb(configuredPrimaryColor, primaryRgb, false);
            secondaryRgb = ThemeColors.resolveRgb(configuredSecondaryColor, secondaryRgb, true);
         }

         float[][] colorPair = new float[2][];
         float[] primaryColor = rgbToColorComponents(primaryRgb);
         colorPair[0] = primaryColor;
         float[] secondaryColor = rgbToColorComponents(secondaryRgb);
         colorPair[1] = secondaryColor;
         return colorPair;
      }
   }

   public static float[] horizon(String presetName, float[] primaryColor, float[] secondaryColor) {
      return switch (presetName) {
         case "Galaxy" -> blendColor(rgbToColorComponents(790300), secondaryColor, 0.1F);
         case "Black Hole" -> blendColor(rgbToColorComponents(657936), secondaryColor, 0.06F);
         case "Thunderstorm" -> scaleColor(secondaryColor, 0.45F);
         case "Nebula" -> blendColor(rgbToColorComponents(789014), blendColor(primaryColor, secondaryColor, 0.5F), 0.08F);
         case "Synthwave" -> scaleColor(primaryColor, 0.8F);
         case "Blood Moon" -> scaleColor(secondaryColor, 0.8F);
         case "Dreamscape" -> blendColor(secondaryColor, rgbToColorComponents(16769216), 0.25F);
         case "Prism" -> blendColor(rgbToColorComponents(460815), blendColor(primaryColor, secondaryColor, 0.5F), 0.14F);
         default -> blendColor(rgbToColorComponents(726562), primaryColor, 0.08F);
      };
   }

   public static synchronized float[][] animatedThemeColors() {
      float[] currentPrimaryColor = rgbToColorComponents(ThemeColors.getAccentRgb());
      float[] currentSecondaryColor = rgbToColorComponents(ThemeColors.getAccent2Rgb());
      long currentTimeNanos = System.nanoTime();
      if (animatedPrimaryColor == null) {
         animatedPrimaryColor = (float[])currentPrimaryColor.clone();
         animatedSecondaryColor = (float[])currentSecondaryColor.clone();
      }

      float deltaSeconds;
      if (lastNaturalColorUpdateNanos == 0L) {
         deltaSeconds = 0.0F;
      } else {
         deltaSeconds = Math.min(0.1F, (float)(currentTimeNanos - lastNaturalColorUpdateNanos) / 1.0E9F);
      }

      lastNaturalColorUpdateNanos = currentTimeNanos;
      float blendFactor = 1.0F - (float)Math.exp(deltaSeconds * 3.2F);
      animatedPrimaryColor = blendColor(animatedPrimaryColor, currentPrimaryColor, blendFactor);
      animatedSecondaryColor = blendColor(animatedSecondaryColor, currentSecondaryColor, blendFactor);
      float[][] blendedColors = new float[2][];
      float[] primaryColor = (float[])animatedPrimaryColor.clone();
      blendedColors[0] = primaryColor;
      float[] secondaryColor = (float[])animatedSecondaryColor.clone();
      blendedColors[1] = secondaryColor;
      return blendedColors;
   }

   private static float getSettingValue(String settingName, float fallbackValue) {
      SkyShaders skyShaders = instance;
      if (skyShaders == null) {
         return fallbackValue;
      }

      Object configuredValue = skyShaders.getSetting(settingName, fallbackValue);
      if (configuredValue instanceof Number numberValue) {
         return numberValue.floatValue();
      }

      return ((Float)configuredValue).floatValue();
   }

   private static boolean getSettingValue(String settingName, boolean fallbackValue) {
      SkyShaders skyShaders = instance;
      if (skyShaders == null) {
         return fallbackValue;
      }

      Object configuredValue = skyShaders.getSetting(settingName, fallbackValue);
      return configuredValue instanceof Boolean booleanValue ? booleanValue : fallbackValue;
   }

   private static float clamp(float value, float minimum, float maximum) {
      return Float.isNaN(value) ? minimum : Math.max(minimum, Math.min(maximum, value));
   }

   private static float[] rgbToColorComponents(int rgbColor) {
      float[] colorComponents = new float[3];
      float red = (rgbColor >> 16 & 0xFF) / 255.0F;
      colorComponents[0] = red;
      float green = (rgbColor >> 8 & 0xFF) / 255.0F;
      colorComponents[1] = green;
      float blue = (rgbColor & 0xFF) / 255.0F;
      colorComponents[2] = blue;
      return colorComponents;
   }

   private static float[] blendColor(float[] startColor, float[] targetColor, float blendFactor) {
      float[] blendedColor = new float[3];
      float red = startColor[0] + (targetColor[0] - startColor[0]) * blendFactor;
      blendedColor[0] = red;
      float green = startColor[1] + (targetColor[1] - startColor[1]) * blendFactor;
      blendedColor[1] = green;
      float blue = startColor[2] + (targetColor[2] - startColor[2]) * blendFactor;
      blendedColor[2] = blue;
      return blendedColor;
   }

   private static float[] scaleColor(float[] color, float scale) {
      float[] scaledColor = new float[3];
      float red = color[0] * scale;
      scaledColor[0] = red;
      float green = color[1] * scale;
      scaledColor[1] = green;
      float blue = color[2] * scale;
      scaledColor[2] = blue;
      return scaledColor;
   }

   static {
      String[] availablePresets = new String[9];
      String auroraPreset = "Aurora";
      availablePresets[0] = auroraPreset;
      String galaxyPreset = "Galaxy";
      availablePresets[1] = galaxyPreset;
      String blackHolePreset = "Black Hole";
      availablePresets[2] = blackHolePreset;
      String thunderstormPreset = "Thunderstorm";
      availablePresets[3] = thunderstormPreset;
      String nebulaPreset = "Nebula";
      availablePresets[4] = nebulaPreset;
      String synthwavePreset = "Synthwave";
      availablePresets[5] = synthwavePreset;
      String bloodMoonPreset = "Blood Moon";
      availablePresets[6] = bloodMoonPreset;
      String dreamscapePreset = "Dreamscape";
      availablePresets[7] = dreamscapePreset;
      String prismPreset = "Prism";
      availablePresets[8] = prismPreset;
      PRESETS = availablePresets;
   }
}
