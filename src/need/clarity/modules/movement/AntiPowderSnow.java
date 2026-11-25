package need.clarity.modules.movement;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class AntiPowderSnow extends ModuleBase {
   public static AntiPowderSnow a;

   public AntiPowderSnow() {
      super("Anti Powder Snow", "Movement");
      a = this;
      Hooks.bool0("AntiPowderSnow.enabled", () -> {
         boolean moduleEnabled;
         if (a != null && a.isEnabled()) {
            moduleEnabled = true;
         } else {
            moduleEnabled = false;
         }

         return moduleEnabled;
      });
   }
}
