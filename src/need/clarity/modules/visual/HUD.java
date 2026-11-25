package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;

public class HUD extends ModuleBase {
   public static HUD instance;

   public HUD() {
      super("HUD", "Visual");
      instance = this;
   }

   public boolean isWatermarkEnabled() {
      return this.getSetting("Watermark", true);
   }

   public String getWatermarkText() {
      return this.getSetting("Watermark Text", "Clarity");
   }

   public boolean isFpsVisible() {
      return this.getSetting("FPS", true);
   }

   public boolean isPingVisible() {
      return this.getSetting("Ping", true);
   }

   public boolean isCoordinatesVisible() {
      return this.getSetting("Coords", true);
   }

   public boolean isBlurEnabled() {
      return this.getSetting("Blur", false);
   }

   public int getBlurStrength() {
      int configuredStrength = this.getSetting("Blur Strength", 2);
      int cappedStrength = Math.min(4, configuredStrength);
      return Math.max(1, cappedStrength);
   }

   public float getBlurTint() {
      return Math.max(0.0F, Math.min(1.0F, this.getSetting("Blur Tint", 0.45F)));
   }

   public boolean isBackgroundEnabled() {
      return this.getSetting("Background", true);
   }

   public boolean isBorderEnabled() {
      return this.getSetting("Border", true);
   }

   public boolean areSeparatorsEnabled() {
      return this.getSetting("Separators", true);
   }

   public boolean isHighlightEnabled() {
      return this.getSetting("Highlight", true);
   }

   public int getHudX() {
      return this.getSetting("X", 12);
   }

   public int getHudY() {
      return this.getSetting("Y", 12);
   }

   public float getHorizontalPadding() {
      return this.getSetting("Padding X", 13.0F);
   }

   public float getVerticalPadding() {
      return this.getSetting("Padding Y", 6.0F);
   }

   public float getItemGap() {
      return this.getSetting("Item Gap", 13.0F);
   }

   public float getCornerRadius() {
      return this.getSetting("Corner Radius", 5.0F);
   }

   public boolean isAutoScaleEnabled() {
      return this.getSetting("Auto Scale", true);
   }

   public float getOverlayScale() {
      return this.getSetting("Overlay Scale", 1.0F);
   }

   public String getSupersampleMode() {
      return this.getSetting("Supersample", "2x");
   }

   public float getScaleFactor() {
      return Math.max(0.5F, Math.min(1.5F, this.getSetting("Scale", 1.0F)));
   }
}
