package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class NoSwing extends ModuleBase {
   public static NoSwing a;

   public NoSwing() {
      super("No Swing", "Visual");
      a = this;
      Hooks.bool0("NoSwing.isActive", NoSwing::a);
   }

   public static boolean a() {
      boolean var3;
      if (a != null && a.isEnabled()) {
         var3 = true;
      } else {
         var3 = false;
      }

      return var3;
   }
}
