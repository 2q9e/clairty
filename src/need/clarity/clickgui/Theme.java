package need.clarity.clickgui;

import java.util.Map;

public final class Theme {
   public int accent;
   public int accent2;
   public int backgroundColor;
   public int surface;
   public int border;
   public int text;
   public int muted;
   public boolean light;

   public static Theme from(Map<String, String> colorsByName) {
      Theme theme = new Theme();
      theme.accent = 0xFF000000 | hex((String)colorsByName.get("accent"), 8037111);
      theme.accent2 = 0xFF000000 | hex((String)colorsByName.get("accent2"), 4020641);
      theme.backgroundColor = 0xFF000000 | hex((String)colorsByName.get("background"), 724503);
      theme.surface = 0xFF000000 | hex((String)colorsByName.get("surface"), 1448742);
      theme.border = 0xFF000000 | hex((String)colorsByName.get("border"), 2765122);
      theme.light = luma(theme.surface) > 0.55F;
      theme.text = 0xFF000000 | hex((String)colorsByName.get("text"), theme.light ? 1447965 : 15592944);
      theme.muted = 0xFF000000 | hex((String)colorsByName.get("muted"), theme.light ? 6120048 : 9145235);
      if (theme.light && luma(theme.text) > 0.6F) {
         theme.text = -15329251;
         theme.muted = -10657168;
      }

      return theme;
   }

   public static Theme lerp(Theme startTheme, Theme endTheme, float progress) {
      Theme interpolatedTheme = new Theme();
      interpolatedTheme.accent = mix(startTheme.accent, endTheme.accent, progress);
      interpolatedTheme.accent2 = mix(startTheme.accent2, endTheme.accent2, progress);
      interpolatedTheme.backgroundColor = mix(startTheme.backgroundColor, endTheme.backgroundColor, progress);
      interpolatedTheme.surface = mix(startTheme.surface, endTheme.surface, progress);
      interpolatedTheme.border = mix(startTheme.border, endTheme.border, progress);
      interpolatedTheme.text = mix(startTheme.text, endTheme.text, progress);
      interpolatedTheme.muted = mix(startTheme.muted, endTheme.muted, progress);
      interpolatedTheme.light = progress < 0.5F ? startTheme.light : endTheme.light;
      return interpolatedTheme;
   }

   public static int hex(String colorText, int fallbackRgb) {
      if (colorText == null) {
         return fallbackRgb;
      } else {
         colorText = colorText.trim();
         if (colorText.startsWith("#")) {
            colorText = colorText.substring(1);
         }

         if (colorText.length() == 3) {
            colorText = "" + colorText.charAt(0) + colorText.charAt(0) + colorText.charAt(1) + colorText.charAt(1) + colorText.charAt(2) + colorText.charAt(2);
         }

         try {
            return Integer.parseInt(colorText.substring(0, Math.min(6, colorText.length())), 16) & 16777215;
         } catch (Exception ignoredHexParseFailure) {
            return fallbackRgb;
         }
      }
   }

   public static String toHex(int rgbColor) {
      return String.format("#%06X", rgbColor & 16777215);
   }

   public static int withAlpha(int color, float alpha) {
      return Math.round((color >>> 24 & 0xFF) * Math.max(0.0F, Math.min(1.0F, alpha))) << 24 | color & 16777215;
   }

   public static int mix(int startColor, int endColor, float progress) {
      progress = Math.max(0.0F, Math.min(1.0F, progress));
      int alpha = Math.round((startColor >>> 24 & 0xFF) + ((endColor >>> 24 & 0xFF) - (startColor >>> 24 & 0xFF)) * progress);
      int red = Math.round((startColor >> 16 & 0xFF) + ((endColor >> 16 & 0xFF) - (startColor >> 16 & 0xFF)) * progress);
      int green = Math.round((startColor >> 8 & 0xFF) + ((endColor >> 8 & 0xFF) - (startColor >> 8 & 0xFF)) * progress);
      int blue = Math.round((startColor & 0xFF) + ((endColor & 0xFF) - (startColor & 0xFF)) * progress);
      return alpha << 24 | red << 16 | green << 8 | blue;
   }

   public static float luma(int rgbColor) {
      return ((rgbColor >> 16 & 0xFF) * 0.299F + (rgbColor >> 8 & 0xFF) * 0.587F + (rgbColor & 0xFF) * 0.114F) / 255.0F;
   }

   public static int onColor(int rgbColor) {
      return luma(rgbColor) > 0.62F ? -15658216 : -1;
   }

   public static float[] rgbToHsv(int rgbColor) {
      float red = (rgbColor >> 16 & 0xFF) / 255.0F;
      float green = (rgbColor >> 8 & 0xFF) / 255.0F;
      float blue = (rgbColor & 0xFF) / 255.0F;
      float maxChannel = Math.max(red, Math.max(green, blue));
      float minChannel = Math.min(red, Math.min(green, blue));
      float chroma = maxChannel - minChannel;
      float hue = 0.0F;
      if (chroma > 1.0E-6F) {
         if (maxChannel == red) {
            hue = (green - blue) / chroma % 6.0F;
         } else if (maxChannel == green) {
            hue = (blue - red) / chroma + 2.0F;
         } else {
            hue = (red - green) / chroma + 4.0F;
         }

         hue /= 6.0F;
         if (hue < 0.0F) {
            hue++;
         }
      }

      return new float[]{hue, maxChannel <= 0.0F ? 0.0F : chroma / maxChannel, maxChannel};
   }

   public static int hsvToRgb(float hue, float saturation, float value) {
      hue = (hue % 1.0F + 1.0F) % 1.0F;
      float chroma = value * saturation;
      float secondaryComponent = chroma * (1.0F - Math.abs(hue * 6.0F % 2.0F - 1.0F));
      float minimumComponent = value - chroma;
      float redComponent;
      float greenComponent;
      float blueComponent;
      switch ((int)(hue * 6.0F)) {
         case 0:
            redComponent = chroma;
            greenComponent = secondaryComponent;
            blueComponent = 0.0F;
            break;
         case 1:
            redComponent = secondaryComponent;
            greenComponent = chroma;
            blueComponent = 0.0F;
            break;
         case 2:
            redComponent = 0.0F;
            greenComponent = chroma;
            blueComponent = secondaryComponent;
            break;
         case 3:
            redComponent = 0.0F;
            greenComponent = secondaryComponent;
            blueComponent = chroma;
            break;
         case 4:
            redComponent = secondaryComponent;
            greenComponent = 0.0F;
            blueComponent = chroma;
            break;
         default:
            redComponent = chroma;
            greenComponent = 0.0F;
            blueComponent = secondaryComponent;
      }

      return Math.round((redComponent + minimumComponent) * 255.0F) << 16 | Math.round((greenComponent + minimumComponent) * 255.0F) << 8 | Math.round((blueComponent + minimumComponent) * 255.0F);
   }
}
