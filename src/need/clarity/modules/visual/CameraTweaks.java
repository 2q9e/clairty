package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class CameraTweaks extends ModuleBase {
   private static CameraTweaks a;

   public CameraTweaks() {
      super("Camera Tweaks", "Visual");
      a = this;
      Hooks.bool0("CameraTweaks.isActive", CameraTweaks::a);
      Hooks.bool0("CameraTweaks.customDistanceEnabled", CameraTweaks::c);
      Hooks.dbl0("CameraTweaks.customDistance", CameraTweaks::d);
      Hooks.bool0("CameraTweaks.noCameraClip", CameraTweaks::b);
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

   public static boolean b() {
      return a == null ? false : a.getSetting("No Camera Clip", true);
   }

   public static boolean c() {
      return a == null ? false : a.getSetting("Camera Distance", false);
   }

   public static float d() {
      return a == null ? 4.0F : a.getSetting("Distance", 4.0F);
   }
}
