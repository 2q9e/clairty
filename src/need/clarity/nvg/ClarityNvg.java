package need.clarity.nvg;

import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

public final class ClarityNvg {
   private ClarityNvg() {
   }

   public static NVGColor argb(int argb, NVGColor outputColor) {
      int alpha = argb >>> 24 & 0xFF;
      int red = argb >> 16 & 0xFF;
      int green = argb >> 8 & 0xFF;
      int blue = argb & 0xFF;
      return NanoVG.nvgRGBA((byte)red, (byte)green, (byte)blue, (byte)alpha, outputColor);
   }

   public static NVGColor rgb(int rgb, float alpha, NVGColor outputColor) {
      int red = rgb >> 16 & 0xFF;
      int green = rgb >> 8 & 0xFF;
      int blue = rgb & 0xFF;
      return NanoVG.nvgRGBA((byte)red, (byte)green, (byte)blue, (byte)clamp255(alpha * 255.0F), outputColor);
   }

   public static NVGColor white(float alpha, NVGColor outputColor) {
      byte alphaByte = (byte)clamp255(alpha * 255.0F);
      return NanoVG.nvgRGBA((byte)-1, (byte)-1, (byte)-1, alphaByte, outputColor);
   }

   public static NVGColor black(float alpha, NVGColor outputColor) {
      byte alphaByte = (byte)clamp255(alpha * 255.0F);
      return NanoVG.nvgRGBA((byte)0, (byte)0, (byte)0, alphaByte, outputColor);
   }

   public static int withAlpha(int rgb, float alpha) {
      return clamp255(alpha * 255.0F) << 24 | rgb & 16777215;
   }

   public static NVGColor color(MemoryStack stack) {
      return NVGColor.malloc(stack);
   }

   private static int clamp255(float value) {
      int roundedValue = Math.round(value);
      int clampedValue;
      if (roundedValue < 0) {
         clampedValue = 0;
      } else if (roundedValue > 255) {
         clampedValue = 255;
      } else {
         clampedValue = roundedValue;
      }

      return clampedValue;
   }
}
