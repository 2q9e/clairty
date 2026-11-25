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

   public static void set(boolean var0, float var1, boolean var2, int var3) {
      enabled = var0;
      strength = Math.max(0.0F, Math.min(1.0F, var1));
      int var10;
      if (var2) {
         var10 = ThemeColors.getAccentRgb();
      } else {
         var10 = var3;
      }

      setAccent(var10);
   }

   public static void refreshAccent() {
      setAccent(ThemeColors.getAccentRgb());
   }

   private static void setAccent(int var0) {
      int var4 = var0 >> 16 & 0xFF;
      int var5 = var0 >> 8 & 0xFF;
      int var6 = var0 & 0xFF;
      float var7 = Math.max(var4, Math.max(var5, var6));
      if (var7 < 1.0F) {
         var7 = 1.0F;
      }

      tintR = var4 / var7;
      tintG = var5 / var7;
      tintB = var6 / var7;
   }

   public static boolean enabled() {
      return enabled;
   }

   public static void reload() {
      try {
         Minecraft var1 = Minecraft.getInstance();
         if (var1 != null) {
            var1.reloadResourcePacks();
         }
      } catch (Throwable var2) {
      }
   }

   public static boolean shouldRecolor(String var0) {
      if (var0 == null) {
         return false;
      } else if (!var0.startsWith("block/") && !var0.startsWith("item/")) {
         boolean var13;
         if (!var0.startsWith("textures/gui/") && !var0.contains("/gui/")) {
            var13 = false;
         } else {
            var13 = true;
         }

         return var13;
      } else {
         return true;
      }
   }

   public static void recolor(NativeImage var0) {
      if (enabled && var0 != null) {
         float var7 = strength;
         if (!(var7 <= 0.001F)) {
            float var8 = tintR;
            float var9 = tintG;
            float var10 = tintB;

            try {
               int var11 = var0.getWidth();
               int var12 = var0.getHeight();

               for (int var13 = 0; var13 < var12; var13++) {
                  for (int var14 = 0; var14 < var11; var14++) {
                     int var15 = var0.getPixel(var14, var13);
                     int var16 = var15 >>> 24 & 0xFF;
                     if (var16 != 0) {
                        int var17 = var15 >>> 16 & 0xFF;
                        int var18 = var15 >>> 8 & 0xFF;
                        int var19 = var15 & 0xFF;
                        float var20 = 0.299F * var17 + 0.587F * var18 + 0.114F * var19;
                        int var21 = (int)(var17 + (var20 * var8 - var17) * var7);
                        int var22 = (int)(var18 + (var20 * var9 - var18) * var7);
                        int var23 = (int)(var19 + (var20 * var10 - var19) * var7);
                        var0.setPixel(var14, var13, var16 << 24 | var21 << 16 | var22 << 8 | var23);
                     }
                  }
               }
            } catch (Throwable var24) {
            }
         }
      }
   }

   static {
      Hooks.bool1("ThemeTextures.shouldRecolor", var0 -> shouldRecolor((String)var0));
      Hooks.act1("ThemeTextures.recolor", var0 -> recolor((NativeImage)var0));
   }
}
