package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class NoHurtCam extends ModuleBase {
   public static NoHurtCam instance;

   public NoHurtCam() {
      super("No Hurt Cam", "Visual");
      instance = this;
      Hooks.bool0("NoHurtCam.isActive", NoHurtCam::isActive);
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }
}
