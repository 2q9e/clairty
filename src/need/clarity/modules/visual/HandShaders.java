package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.render.ShaderHelper;
import need.clarity.util.ThemeColors;

public class HandShaders extends ModuleBase {
   public static final String[] SHADER_OPTIONS = {
      "None", "Chroma", "Invert", "Outline", "Glass", "Glow", "Hologram", "Prism", "Blur", "Pixelate", "Galaxy", "Neon", "Wisp"
   };
   public static HandShaders instance;

   public HandShaders() {
      super("Hand Shaders", "Visual");
      instance = this;
      Hooks.bool0("HandShaders.enabled", () -> instance != null && instance.isEnabled());
      Hooks.obj0("HandShaders.shader", HandShaders::selectedShader);
      Hooks.bool0("HandShaders.glowArm", HandShaders::appliesToArm);
      Hooks.bool0("HandShaders.glowItems", HandShaders::appliesToItems);
      Hooks.dbl0("HandShaders.glowColor", HandShaders::glowColor);
      Hooks.dbl0("HandShaders.glowOpacity", HandShaders::opacity);
      Hooks.bool0("HandShaders.glowTextured", HandShaders::textured);
      Hooks.bool0("HandShaders.glowFullbright", HandShaders::fullbright);
      Hooks.bool0("HandShaders.glowOutline", HandShaders::outlineEnabled);
      Hooks.dbl0("HandShaders.glowOutlineColor", HandShaders::glowOutlineColor);
      Hooks.dbl0("HandShaders.glowOutlineWidth", HandShaders::outlineWidth);
      Hooks.bool0("HandShaders.glowBloom", HandShaders::bloomEnabled);
      Hooks.dbl0("HandShaders.glowSpread", HandShaders::glowSpread);
      Hooks.bool0("HandShaders.glowAA", HandShaders::antialiasingEnabled);
      Hooks.bool0("HandShaders.invertHideHand", HandShaders::hideHand);
      Hooks.act0("HandShaders.render", () -> {
         if (instance != null) {
            instance.render();
         }
      });
      Hooks.dbl0("HandShaders.chromaSpeed", HandShaders::chromaSpeed);
      Hooks.dbl0("HandShaders.chromaSat", HandShaders::chromaSaturation);
      Hooks.dbl0("HandShaders.chromaBright", HandShaders::chromaBrightness);
      Hooks.dbl0("HandShaders.invertIntensity", HandShaders::invertIntensity);
      Hooks.bool0("HandShaders.invertHue", HandShaders::invertHue);
      Hooks.bool0("HandShaders.invertSat", HandShaders::invertSaturation);
      Hooks.bool0("HandShaders.invertBright", HandShaders::invertBrightness);
      Hooks.dbl0("HandShaders.invertEdgeGlow", HandShaders::edgeGlow);
      Hooks.dbl0("HandShaders.invertGlowColor", HandShaders::invertGlowColor);
      Hooks.dbl0("HandShaders.outlineColor", HandShaders::outlineColor);
      Hooks.dbl0("HandShaders.outlineThickness", HandShaders::outlineThickness);
      Hooks.bool0("HandShaders.tintEnabled", HandShaders::tintEnabled);
      Hooks.dbl0("HandShaders.tintColor", HandShaders::tintColor);
      Hooks.dbl0("HandShaders.tintAmount", HandShaders::tintAmount);
   }

   public void render() {
      ShaderHelper.render();
   }

   public static String selectedShader() {
      return instance != null ? instance.getSetting("Shader", "Chroma") : "None";
   }

   private static int parseArgbColor(String value, int fallback) {
      if (value == null || value.isEmpty()) {
         return fallback;
      }

      String digits = value.startsWith("#") ? value.substring(1) : value;
      try {
         if (digits.length() == 6) {
            return (int)(0xFF000000L | Long.parseLong(digits, 16));
         }
         if (digits.length() == 8) {
            return (int)Long.parseLong(digits, 16);
         }
      } catch (NumberFormatException ignored) {
      }

      return fallback;
   }

   private static int colorSetting(String settingName, int fallback) {
      String value = instance.getSetting(settingName, "");
      return !value.isEmpty() ? parseArgbColor(value, fallback) : fallback;
   }

   private static int themeColorSetting(String settingName, int fallback, boolean allowTheme) {
      String value = instance.getSetting(settingName, "");
      return ThemeColors.resolveArgb(value.isEmpty() ? null : value, fallback, allowTheme);
   }

   public static float chromaSpeed() {
      return instance.getSetting("Chroma Speed", 0.3F);
   }

   public static float chromaSaturation() {
      return instance.getSetting("Chroma Saturation", 1.0F);
   }

   public static float chromaBrightness() {
      return instance.getSetting("Chroma Brightness", 1.0F);
   }

   public static boolean hideHand() {
      return instance.getSetting("Hide Hand", true);
   }

   public static float invertIntensity() {
      return instance.getSetting("Invert Intensity", 1.0F);
   }

   public static boolean invertHue() {
      return instance.getSetting("Invert Hue", false);
   }

   public static boolean invertSaturation() {
      return instance.getSetting("Invert Saturation", false);
   }

   public static boolean invertBrightness() {
      return instance.getSetting("Invert Brightness", false);
   }

   public static float edgeGlow() {
      return instance.getSetting("Edge Glow", 0.5F);
   }

   public static int invertGlowColor() {
      return colorSetting("Invert Glow Color", 0xFF0000FF);
   }

   public static boolean appliesToArm() {
      return instance.getSetting("Apply To Arm", true);
   }

   public static boolean appliesToItems() {
      return instance.getSetting("Apply To Items", true);
   }

   public static int glowColor() {
      return colorSetting("Glow Color", 0xFF00DCFF);
   }

   public static double opacity() {
      return instance.getSetting("Opacity", 0.6F).floatValue();
   }

   public static boolean textured() {
      return instance.getSetting("Textured", true);
   }

   public static boolean fullbright() {
      return instance.getSetting("Fullbright", false);
   }

   public static boolean outlineEnabled() {
      return instance.getSetting("Outline", true);
   }

   public static int glowOutlineColor() {
      return colorSetting("Glow Outline Color", 0xFF00DCFF);
   }

   public static double outlineWidth() {
      return instance.getSetting("Outline Width", 1.0F).floatValue();
   }

   public static boolean bloomEnabled() {
      return instance.getSetting("Bloom", true);
   }

   public static double glowSpread() {
      return instance.getSetting("Glow Spread", 1.0F).floatValue();
   }

   public static boolean antialiasingEnabled() {
      return instance.getSetting("Antialiasing", true);
   }

   public static int outlineColor() {
      return themeColorSetting("Outline Color", -1, false);
   }

   public static float outlineThickness() {
      return instance.getSetting("Outline Thickness", 1.5F);
   }

   public static boolean tintEnabled() {
      return instance.getSetting("Tint", false);
   }

   public static int tintColor() {
      return themeColorSetting("Tint Color", 0xFFFF0000, true);
   }

   public static float tintAmount() {
      return instance.getSetting("Tint Amount", 0.4F);
   }

   public static boolean blurTargetsHandItself() {
      return "Hand Itself".equals(instance.getSetting("Blur Target", "Behind Hand"));
   }

   public static float pixelSize() {
      return instance.getSetting("Pixel Size", 6.0F);
   }

   public static float blurRadius() {
      return instance.getSetting("Blur", 10.0F);
   }

   public static int glassTint() {
      return themeColorSetting("Glass Tint", -3151617, false);
   }

   public static float glassTintAmount() {
      return instance.getSetting("Glass Tint Amount", 0.2F);
   }

   public static float refraction() {
      return instance.getSetting("Refraction", 1.0F);
   }

   public static float detail() {
      return instance.getSetting("Detail", 0.35F);
   }

   public static float rimLight() {
      return instance.getSetting("Rim Light", 0.6F);
   }

   public static String glowMode() {
      return instance.getSetting("Glow Mode", "Custom");
   }

   public static int glowModeColor() {
      return themeColorSetting("Glow Color", -8740097, false);
   }

   public static float glowRadius() {
      return instance.getSetting("Glow Radius", 18.0F);
   }

   public static float glowIntensity() {
      return instance.getSetting("Glow Intensity", 1.0F);
   }

   public static boolean glowPulseEnabled() {
      return instance.getSetting("Glow Pulse", false);
   }

   public static String wispMode() {
      return instance.getSetting("Wisp Mode", "Custom");
   }

   public static int wispColor() {
      return themeColorSetting("Wisp Color", -7701249, false);
   }

   public static float trailLength() {
      return instance.getSetting("Trail Length", 0.45F);
   }

   public static float turbulence() {
      return instance.getSetting("Turbulence", 1.0F);
   }

   public static float inertia() {
      return instance.getSetting("Inertia", 1.0F);
   }

   public static float wispIntensity() {
      return instance.getSetting("Wisp Intensity", 1.0F);
   }

   public static int hologramColor() {
      return themeColorSetting("Holo Color", -13047553, false);
   }

   public static float hologramOpacity() {
      return instance.getSetting("Holo Opacity", 0.55F);
   }

   public static boolean scanlinesEnabled() {
      return instance.getSetting("Scanlines", true);
   }

   public static boolean glitchEnabled() {
      return instance.getSetting("Glitch", true);
   }

   public static float haloStrength() {
      return instance.getSetting("Halo", 0.6F);
   }
}
