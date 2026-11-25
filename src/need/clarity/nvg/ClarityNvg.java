package need.clarity.nvg;

import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

public final class ClarityNvg {
   private ClarityNvg() {
   }

   public static NVGColor argb(int var0, NVGColor var1) {
      int var7 = var0 >>> 24 & 0xFF;
      int var10000 = var0 >> 16 & 0xFF;
      int var9 = var0 >> 8 & 0xFF;
      int var10 = var0 & 0xFF;
      return NanoVG.nvgRGBA((byte)var10000, (byte)var9, (byte)var10, (byte)var7, var1);
   }

   public static NVGColor rgb(int var0, float var1, NVGColor var2) {
      int var10000 = var0 >> 16 & 0xFF;
      int var9 = var0 >> 8 & 0xFF;
      int var10 = var0 & 0xFF;
      return NanoVG.nvgRGBA((byte)var10000, (byte)var9, (byte)var10, (byte)clamp255(var1 * 255.0F), var2);
   }

   public static NVGColor white(float var0, NVGColor var1) {
      byte var10 = (byte)clamp255(var0 * 255.0F);
      return NanoVG.nvgRGBA((byte)-1, (byte)-1, (byte)-1, var10, var1);
   }

   public static NVGColor black(float var0, NVGColor var1) {
      byte var10 = (byte)clamp255(var0 * 255.0F);
      return NanoVG.nvgRGBA((byte)0, (byte)0, (byte)0, var10, var1);
   }

   public static int withAlpha(int var0, float var1) {
      return clamp255(var1 * 255.0F) << 24 | var0 & 16777215;
   }

   public static NVGColor color(MemoryStack var0) {
      return NVGColor.malloc(var0);
   }

   private static int clamp255(float var0) {
      int var3 = Math.round(var0);
      int var7;
      if (var3 < 0) {
         var7 = 0;
      } else if (var3 > 255) {
         var7 = 255;
      } else {
         var7 = var3;
      }

      return var7;
   }
}
