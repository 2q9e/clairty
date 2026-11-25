package need.clarity.render.handshader;

import net.minecraft.world.item.ItemDisplayContext;

public class HandShaderConfig {
   public static boolean enabled = false;
   public static boolean applyToArm = true;
   public static boolean applyToItems = true;
   public static int color = -1727996673;
   public static double opacity = 0.6;
   public static boolean textured = true;
   public static boolean fullbright = false;
   public static boolean outline = true;
   public static int outlineColor = -16720641;
   public static double outlineWidth = 1.0;
   public static boolean outlineGlow = true;
   public static double glowSpread = 1.0;
   public static boolean antialiasing = true;

   public static int getArmColor() {
      int var19 = (int)Math.round(opacity * 255.0);
      int var11 = Math.min(255, var19);
      return Math.max(1, var11) << 24 | color & 16777215;
   }

   public static int getEffectiveOutlineColor() {
      return outlineColor;
   }

   public static int getEffectiveLight(int var0) {
      return fullbright ? 15728880 : var0;
   }

   public static int getItemColor(int var0) {
      int var7 = var0 >> 24 & 0xFF;
      int var8 = var0 >> 16 & 0xFF;
      int var9 = var0 >> 8 & 0xFF;
      int var10 = var0 & 0xFF;
      int var101 = (int)Math.round(opacity * 255.0);
      int var71 = Math.min(255, var101);
      int var10000 = Math.max(1, var71);
      int var12 = color;
      int var13 = var12 >> 16 & 0xFF;
      int var14 = var12 >> 8 & 0xFF;
      int var15 = var12 & 0xFF;
      int var77 = var10000;
      int var16 = var7 * var77 / 255;
      if (!textured) {
         return var16 << 24 | var13 << 16 | var14 << 8 | var15;
      } else {
         var10000 = var8 * var13 / 255;
         int var18 = var9 * var14 / 255;
         int var19 = var10 * var15 / 255;
         int var60 = var16 << 24;
         int var93 = var10000 << 16;
         return var60 | var93 | var18 << 8 | var19;
      }
   }

   public static boolean shouldApplyToItem(ItemDisplayContext var0) {
      boolean var6;
      if (enabled && applyToItems && var0 != null && var0.firstPerson()) {
         var6 = true;
      } else {
         var6 = false;
      }

      return var6;
   }
}
