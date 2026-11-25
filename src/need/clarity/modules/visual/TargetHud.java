package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;

public class TargetHud extends ModuleBase {
   public static TargetHud instance;

   public TargetHud() {
      super("Target Hud", "Visual");
      instance = this;
   }

   public int getHudX() {
      return this.getSetting("X", 12);
   }

   public int getHudY() {
      return this.getSetting("Y", 12);
   }

   public String getAnchor() {
      return this.getSetting("Anchor", "Bottom Right");
   }

   public int getWidth() {
      int width = this.getSetting("Width", 224);
      return Math.max(120, width);
   }

   public boolean isHealthVisible() {
      return this.getSetting("Show Health", true);
   }

   public boolean isDistanceVisible() {
      return this.getSetting("Show Distance", true);
   }

   public boolean isBlurEnabled() {
      return this.getSetting("Blur", false);
   }

   public int getBlurStrength() {
      int blurStrength = this.getSetting("Blur Strength", 2);
      return Math.max(1, Math.min(4, blurStrength));
   }

   public float getBlurTint() {
      return Math.max(0.0F, Math.min(1.0F, this.getSetting("Blur Tint", 0.45F)));
   }

   public boolean isGearVisible() {
      return this.getSetting("Show Gear", true);
   }
}
