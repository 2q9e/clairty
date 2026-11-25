package need.clarity.clickgui;

import java.util.Map;

public final class Theme {
   public int accent;
   public int accent2;
   public int bg;
   public int surface;
   public int border;
   public int text;
   public int muted;
   public boolean light;

   public static Theme from(Map<String, String> var0) {
      Theme var1 = new Theme();
      var1.accent = 0xFF000000 | hex((String)var0.get("accent"), 8037111);
      var1.accent2 = 0xFF000000 | hex((String)var0.get("accent2"), 4020641);
      var1.bg = 0xFF000000 | hex((String)var0.get("background"), 724503);
      var1.surface = 0xFF000000 | hex((String)var0.get("surface"), 1448742);
      var1.border = 0xFF000000 | hex((String)var0.get("border"), 2765122);
      var1.light = luma(var1.surface) > 0.55F;
      var1.text = 0xFF000000 | hex((String)var0.get("text"), var1.light ? 1447965 : 15592944);
      var1.muted = 0xFF000000 | hex((String)var0.get("muted"), var1.light ? 6120048 : 9145235);
      if (var1.light && luma(var1.text) > 0.6F) {
         var1.text = -15329251;
         var1.muted = -10657168;
      }

      return var1;
   }

   public static Theme lerp(Theme var0, Theme var1, float var2) {
      Theme var3 = new Theme();
      var3.accent = mix(var0.accent, var1.accent, var2);
      var3.accent2 = mix(var0.accent2, var1.accent2, var2);
      var3.bg = mix(var0.bg, var1.bg, var2);
      var3.surface = mix(var0.surface, var1.surface, var2);
      var3.border = mix(var0.border, var1.border, var2);
      var3.text = mix(var0.text, var1.text, var2);
      var3.muted = mix(var0.muted, var1.muted, var2);
      var3.light = var2 < 0.5F ? var0.light : var1.light;
      return var3;
   }

   public static int hex(String var0, int var1) {
      if (var0 == null) {
         return var1;
      } else {
         var0 = var0.trim();
         if (var0.startsWith("#")) {
            var0 = var0.substring(1);
         }

         if (var0.length() == 3) {
            var0 = "" + var0.charAt(0) + var0.charAt(0) + var0.charAt(1) + var0.charAt(1) + var0.charAt(2) + var0.charAt(2);
         }

         try {
            return Integer.parseInt(var0.substring(0, Math.min(6, var0.length())), 16) & 16777215;
         } catch (Exception var2) {
            return var1;
         }
      }
   }

   public static String toHex(int var0) {
      return String.format("#%06X", var0 & 16777215);
   }

   public static int a(int var0, float var1) {
      return Math.round((var0 >>> 24 & 0xFF) * Math.max(0.0F, Math.min(1.0F, var1))) << 24 | var0 & 16777215;
   }

   public static int mix(int var0, int var1, float var2) {
      var2 = Math.max(0.0F, Math.min(1.0F, var2));
      int var10000 = Math.round((var0 >>> 24 & 0xFF) + ((var1 >>> 24 & 0xFF) - (var0 >>> 24 & 0xFF)) * var2);
      int var4 = Math.round((var0 >> 16 & 0xFF) + ((var1 >> 16 & 0xFF) - (var0 >> 16 & 0xFF)) * var2);
      int var5 = Math.round((var0 >> 8 & 0xFF) + ((var1 >> 8 & 0xFF) - (var0 >> 8 & 0xFF)) * var2);
      int var6 = Math.round((var0 & 0xFF) + ((var1 & 0xFF) - (var0 & 0xFF)) * var2);
      return var10000 << 24 | var4 << 16 | var5 << 8 | var6;
   }

   public static float luma(int var0) {
      return ((var0 >> 16 & 0xFF) * 0.299F + (var0 >> 8 & 0xFF) * 0.587F + (var0 & 0xFF) * 0.114F) / 255.0F;
   }

   public static int onColor(int var0) {
      return luma(var0) > 0.62F ? -15658216 : -1;
   }

   public static float[] rgbToHsv(int var0) {
      float var1 = (var0 >> 16 & 0xFF) / 255.0F;
      float var2 = (var0 >> 8 & 0xFF) / 255.0F;
      float var3 = (var0 & 0xFF) / 255.0F;
      float var4 = Math.max(var1, Math.max(var2, var3));
      float var5 = Math.min(var1, Math.min(var2, var3));
      float var6 = var4 - var5;
      float var7 = 0.0F;
      if (var6 > 1.0E-6F) {
         if (var4 == var1) {
            var7 = (var2 - var3) / var6 % 6.0F;
         } else if (var4 == var2) {
            var7 = (var3 - var1) / var6 + 2.0F;
         } else {
            var7 = (var1 - var2) / var6 + 4.0F;
         }

         var7 /= 6.0F;
         if (var7 < 0.0F) {
            var7++;
         }
      }

      return new float[]{var7, var4 <= 0.0F ? 0.0F : var6 / var4, var4};
   }

   public static int hsvToRgb(float var0, float var1, float var2) {
      var0 = (var0 % 1.0F + 1.0F) % 1.0F;
      float var3 = var2 * var1;
      float var4 = var3 * (1.0F - Math.abs(var0 * 6.0F % 2.0F - 1.0F));
      float var5 = var2 - var3;
      float var6;
      float var7;
      float var8;
      switch ((int)(var0 * 6.0F)) {
         case 0:
            var6 = var3;
            var7 = var4;
            var8 = 0.0F;
            break;
         case 1:
            var6 = var4;
            var7 = var3;
            var8 = 0.0F;
            break;
         case 2:
            var6 = 0.0F;
            var7 = var3;
            var8 = var4;
            break;
         case 3:
            var6 = 0.0F;
            var7 = var4;
            var8 = var3;
            break;
         case 4:
            var6 = var4;
            var7 = 0.0F;
            var8 = var3;
            break;
         default:
            var6 = var3;
            var7 = 0.0F;
            var8 = var4;
      }

      return Math.round((var6 + var5) * 255.0F) << 16 | Math.round((var7 + var5) * 255.0F) << 8 | Math.round((var8 + var5) * 255.0F);
   }
}
