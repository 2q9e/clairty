package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class NoHurtCam extends ModuleBase {
   public static NoHurtCam a;

   public NoHurtCam() {
      super("No Hurt Cam", "Visual");
      a = this;
      Hooks.bool0("NoHurtCam.isActive", NoHurtCam::a);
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
