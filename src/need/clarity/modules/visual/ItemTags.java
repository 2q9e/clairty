package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;

public class ItemTags extends ModuleBase {
   public static ItemTags a;

   public ItemTags() {
      super("Item Tags", "Visual");
      a = this;
   }

   public boolean a() {
      return this.getSetting("Show Count", true);
   }

   public boolean b() {
      return this.getSetting("Background", true);
   }

   public float c() {
      return Math.max(0.5F, Math.min(1.5F, this.getSetting("Scale", 1.0F)));
   }

   public float d() {
      return this.getSetting("Max Distance", 32.0F);
   }
}
