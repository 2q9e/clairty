package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class NoSwing extends ModuleBase {
   public static NoSwing instance;

   public NoSwing() {
      super("No Swing", "Visual");
      instance = this;
      Hooks.bool0("NoSwing.isActive", NoSwing::isActive);
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }
}
