package need.clarity.modules.movement;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class AntiPush extends ModuleBase {
   public static AntiPush instance;

   public AntiPush() {
      super("Anti Push", "Movement");
      instance = this;
      Hooks.bool0("AntiPush.shouldCancel", AntiPush::shouldCancelPush);
   }

   public static boolean shouldCancelPush() {
      boolean shouldCancel;
      if (instance != null && instance.isEnabled()) {
         shouldCancel = true;
      } else {
         shouldCancel = false;
      }

      return shouldCancel;
   }
}
