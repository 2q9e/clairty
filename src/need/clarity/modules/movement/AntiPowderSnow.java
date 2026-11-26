package need.clarity.modules.movement;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class AntiPowderSnow extends ModuleBase {
   public static AntiPowderSnow instance;

   public AntiPowderSnow() {
      super("Anti Powder Snow", "Movement");
      instance = this;
      Hooks.bool0("AntiPowderSnow.enabled", () -> {
         boolean moduleEnabled;
         if (instance != null && instance.isEnabled()) {
            moduleEnabled = true;
         } else {
            moduleEnabled = false;
         }

         return moduleEnabled;
      });
   }
}
