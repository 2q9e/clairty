package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;

public class ItemTags extends ModuleBase {
   public static ItemTags instance;

   public ItemTags() {
      super("Item Tags", "Visual");
      instance = this;
   }

   public boolean isCountVisible() {
      return this.getSetting("Show Count", true);
   }

   public boolean isBackgroundEnabled() {
      return this.getSetting("Background", true);
   }

   public float getScaleFactor() {
      return Math.max(0.5F, Math.min(1.5F, this.getSetting("Scale", 1.0F)));
   }

   public float getMaxDistance() {
      return this.getSetting("Max Distance", 32.0F);
   }
}
