package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;

public class ThemeTextures extends ModuleBase {
   private float appliedStrength = -1.0F;
   private int appliedColor = Integer.MIN_VALUE;
   private long reloadRequestedAtMillis;

   public ThemeTextures() {
      super("Theme Textures", "Visual");
      this.applyTextureSettings();
   }

   private float strengthSetting() {
      return this.getSetting("Strength", 0.6F);
   }

   private String colorModeSetting() {
      return this.getSetting("Color Mode", "Theme");
   }

   private boolean usesThemeColor() {
      return !"Custom".equalsIgnoreCase(this.colorModeSetting());
   }

   private int resolveColor() {
      if (this.usesThemeColor()) {
         return ThemeColors.getAccentRgb();
      }
      return ThemeColors.parseHexRgb(this.getSetting("Color", "#7AA2F7"), 8037111);
   }

   private void applyTextureSettings() {
      int color = this.resolveColor();
      float strength = this.strengthSetting();
      need.clarity.util.ThemeTextures.set(this.isEnabled(), strength, this.usesThemeColor(), color);
      this.appliedStrength = strength;
      this.appliedColor = color;
   }

   @Override
   public void onEnable() {
      this.applyTextureSettings();
      need.clarity.util.ThemeTextures.reload();
   }

   @Override
   public void onDisable() {
      this.applyTextureSettings();
      need.clarity.util.ThemeTextures.reload();
   }

   @Override
   public void onTick() {
      if (Math.abs(this.strengthSetting() - this.appliedStrength) > 0.001F || this.resolveColor() != this.appliedColor) {
         this.applyTextureSettings();
         this.reloadRequestedAtMillis = System.currentTimeMillis();
      }

      if (this.reloadRequestedAtMillis != 0L && System.currentTimeMillis() - this.reloadRequestedAtMillis > 400L) {
         this.reloadRequestedAtMillis = 0L;
         need.clarity.util.ThemeTextures.reload();
      }
   }
}
