package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;

public class CameraTweaks extends ModuleBase {
   private static CameraTweaks instance;

   public CameraTweaks() {
      super("Camera Tweaks", "Visual");
      instance = this;
      Hooks.bool0("CameraTweaks.isActive", CameraTweaks::isActive);
      Hooks.bool0("CameraTweaks.customDistanceEnabled", CameraTweaks::isCustomDistanceEnabled);
      Hooks.dbl0("CameraTweaks.customDistance", CameraTweaks::getCustomDistance);
      Hooks.bool0("CameraTweaks.noCameraClip", CameraTweaks::isCameraClipDisabled);
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }

   public static boolean isCameraClipDisabled() {
      return instance != null && instance.getSetting("No Camera Clip", true);
   }

   public static boolean isCustomDistanceEnabled() {
      return instance != null && instance.getSetting("Camera Distance", false);
   }

   public static float getCustomDistance() {
      return instance == null ? 4.0F : instance.getSetting("Distance", 4.0F);
   }
}
