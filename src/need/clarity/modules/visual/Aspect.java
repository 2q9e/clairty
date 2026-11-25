package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class Aspect extends ModuleBase {
   public static Aspect instance;

   public Aspect() {
      super("Aspect", "Visual");
      instance = this;
      Hooks.bool0("Aspect.isActive", Aspect::isActive);
      Hooks.dbl0("Aspect.factor", Aspect::getAspectFactor);
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }

   public static float getAspectFactor() {
      float aspectFactor = instance == null ? 1.0F : instance.getSetting("Aspect", 1.0F);
      return Math.max(0.5F, Math.min(2.0F, aspectFactor));
   }
}
