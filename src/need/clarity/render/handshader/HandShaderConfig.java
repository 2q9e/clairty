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
      int requestedAlpha = (int)Math.round(opacity * 255.0);
      int clampedAlpha = Math.min(255, requestedAlpha);
      return Math.max(1, clampedAlpha) << 24 | color & 16777215;
   }

   public static int getEffectiveOutlineColor() {
      return outlineColor;
   }

   public static int getEffectiveLight(int packedLight) {
      return fullbright ? 15728880 : packedLight;
   }

   public static int getItemColor(int itemColor) {
      int itemAlpha = itemColor >> 24 & 0xFF;
      int itemRed = itemColor >> 16 & 0xFF;
      int itemGreen = itemColor >> 8 & 0xFF;
      int itemBlue = itemColor & 0xFF;
      int requestedAlpha = (int)Math.round(opacity * 255.0);
      int clampedAlpha = Math.min(255, requestedAlpha);
      int outputAlpha = Math.max(1, clampedAlpha);
      int tintColor = color;
      int tintRed = tintColor >> 16 & 0xFF;
      int tintGreen = tintColor >> 8 & 0xFF;
      int tintBlue = tintColor & 0xFF;
      int itemOutputAlpha = outputAlpha;
      int combinedAlpha = itemAlpha * itemOutputAlpha / 255;
      if (!textured) {
         return combinedAlpha << 24 | tintRed << 16 | tintGreen << 8 | tintBlue;
      } else {
         int combinedRed = itemRed * tintRed / 255;
         int combinedGreen = itemGreen * tintGreen / 255;
         int combinedBlue = itemBlue * tintBlue / 255;
         int alphaBits = combinedAlpha << 24;
         int redBits = combinedRed << 16;
         return alphaBits | redBits | combinedGreen << 8 | combinedBlue;
      }
   }

   public static boolean shouldApplyToItem(ItemDisplayContext displayContext) {
      boolean shouldApply;
      if (enabled && applyToItems && displayContext != null && displayContext.firstPerson()) {
         shouldApply = true;
      } else {
         shouldApply = false;
      }

      return shouldApply;
   }
}
