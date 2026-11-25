package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.util.Mth;

public class ServerRotations extends ModuleBase {
   private static ServerRotations instance;
   private static float previousPitch;
   private static float currentPitch;

   public ServerRotations() {
      super("Server Rotations", "Visual");
      instance = this;
      Hooks.bool0("ServerRotations.shouldApply", ServerRotations::shouldApply);
      Hooks.dbl1("ServerRotations.pitchLerp", pitchDelta -> lerpPitch(((Float)pitchDelta).floatValue()));
      Hooks.act1("ServerRotations.captureLast", pitch -> capturePreviousPitch(((Float)pitch).floatValue()));
      Hooks.act1("ServerRotations.captureCurrent", pitch -> captureCurrentPitch(((Float)pitch).floatValue()));
   }

   public static boolean shouldApply() {
      return instance != null && instance.isEnabled();
   }

   public static void capturePreviousPitch(float pitch) {
      previousPitch = pitch;
   }

   public static void captureCurrentPitch(float pitch) {
      currentPitch = pitch;
   }

   public static float lerpPitch(float partialTick) {
      return Mth.lerp(Mth.clamp(partialTick, 0.0F, 1.0F), previousPitch, currentPitch);
   }
}
