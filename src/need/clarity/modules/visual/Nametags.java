package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class Nametags extends ModuleBase {
   public static Nametags instance;

   public Nametags() {
      super("Nametags", "Visual");
      instance = this;
      Hooks.bool0("Nametags.active", Nametags::isActive);
      Hooks.bool0("Nametags.hideVanilla", Nametags::shouldHideVanilla);
   }

   public boolean isHealthVisible() {
      return this.getSetting("Health", true);
   }

   public boolean isDistanceVisible() {
      return this.getSetting("Distance", true);
   }

   public boolean isArmorVisible() {
      return this.getSetting("Armour", true);
   }

   public boolean isHeldItemVisible() {
      return this.getSetting("Held Item", false);
   }

   public boolean isPingVisible() {
      return this.getSetting("Ping", false);
   }

   public static boolean shouldHideVanilla() {
      return instance != null && instance.getSetting("Hide Vanilla", true);
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }

   public boolean isMobOwnersEnabled() {
      return this.getSetting("Mob Owners", false);
   }

   public boolean isBackgroundEnabled() {
      return this.getSetting("Background", true);
   }

   public boolean isSelfHidden() {
      return this.getSetting("Hide Self", true);
   }

   public float getScaleFactor() {
      return Math.max(0.5F, Math.min(1.5F, this.getSetting("Scale", 1.0F)));
   }

   public float getMaxDistance() {
      return this.getSetting("Max Distance", 64.0F);
   }
}
