package need.clarity.util;

import com.mojang.blaze3d.platform.NativeImage;
import need.clarity.api.Hooks;
import net.minecraft.client.Minecraft;

public final class ThemeTextures {
   private static volatile boolean enabled = false;
   private static volatile float strength = 0.6F;
   private static volatile float tintR = 0.48F;
   private static volatile float tintG = 0.64F;
   private static volatile float tintB = 1.0F;

   private ThemeTextures() {
   }

   public static void set(boolean shouldEnable, float requestedStrength, boolean useThemeAccent, int customAccentRgb) {
      enabled = shouldEnable;
      strength = Math.max(0.0F, Math.min(1.0F, requestedStrength));
      int accentRgb;
      if (useThemeAccent) {
         accentRgb = ThemeColors.getAccentRgb();
      } else {
         accentRgb = customAccentRgb;
      }

      setAccent(accentRgb);
   }

   public static void refreshAccent() {
      setAccent(ThemeColors.getAccentRgb());
   }

   private static void setAccent(int accentRgb) {
      int red = accentRgb >> 16 & 0xFF;
      int green = accentRgb >> 8 & 0xFF;
      int blue = accentRgb & 0xFF;
      float brightestChannel = Math.max(red, Math.max(green, blue));
      if (brightestChannel < 1.0F) {
         brightestChannel = 1.0F;
      }

      tintR = red / brightestChannel;
      tintG = green / brightestChannel;
      tintB = blue / brightestChannel;
   }

   public static boolean enabled() {
      return enabled;
   }

   public static void reload() {
      try {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft != null) {
            minecraft.reloadResourcePacks();
         }
      } catch (Throwable reloadFailure) {
      }
   }

   public static boolean shouldRecolor(String resourcePath) {
      if (resourcePath == null) {
         return false;
      } else if (!resourcePath.startsWith("block/") && !resourcePath.startsWith("item/")) {
         boolean isGuiTexture;
         if (!resourcePath.startsWith("textures/gui/") && !resourcePath.contains("/gui/")) {
            isGuiTexture = false;
         } else {
            isGuiTexture = true;
         }

         return isGuiTexture;
      } else {
         return true;
      }
   }

   public static void recolor(NativeImage image) {
      if (enabled && image != null) {
         float recolorStrength = strength;
         if (!(recolorStrength <= 0.001F)) {
            float redTint = tintR;
            float greenTint = tintG;
            float blueTint = tintB;

            try {
               int imageWidth = image.getWidth();
               int imageHeight = image.getHeight();

               for (int y = 0; y < imageHeight; y++) {
                  for (int x = 0; x < imageWidth; x++) {
                     int pixelColor = image.getPixel(x, y);
                     int alpha = pixelColor >>> 24 & 0xFF;
                     if (alpha != 0) {
                        int red = pixelColor >>> 16 & 0xFF;
                        int green = pixelColor >>> 8 & 0xFF;
                        int blue = pixelColor & 0xFF;
                        float luminance = 0.299F * red + 0.587F * green + 0.114F * blue;
                        int recoloredRed = (int)(red + (luminance * redTint - red) * recolorStrength);
                        int recoloredGreen = (int)(green + (luminance * greenTint - green) * recolorStrength);
                        int recoloredBlue = (int)(blue + (luminance * blueTint - blue) * recolorStrength);
                        image.setPixel(x, y, alpha << 24 | recoloredRed << 16 | recoloredGreen << 8 | recoloredBlue);
                     }
                  }
               }
            } catch (Throwable recolorFailure) {
            }
         }
      }
   }

   static {
      Hooks.bool1("ThemeTextures.shouldRecolor", resourcePath -> shouldRecolor((String)resourcePath));
      Hooks.act1("ThemeTextures.recolor", nativeImage -> recolor((NativeImage)nativeImage));
   }
}
