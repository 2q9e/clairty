package need.clarity.api;

import net.minecraft.client.renderer.state.LevelRenderState;

public final class OvertickApi {
   private OvertickApi() {
   }

   private static IOvertick getOvertickService() {
      return Bus.get(IOvertick.class);
   }

   public static boolean isEnabled() {
      IOvertick overtick = getOvertickService();
      boolean enabled;
      if (overtick != null && overtick.isEnabled()) {
         enabled = true;
      } else {
         enabled = false;
      }

      return enabled;
   }

   public static boolean isElytraStopHeld() {
      IOvertick overtick = getOvertickService();
      boolean held;
      if (overtick != null && overtick.isElytraStopHeld()) {
         held = true;
      } else {
         held = false;
      }

      return held;
   }

   public static boolean isGhostState(Object renderState) {
      IOvertick overtick = getOvertickService();
      boolean isGhost;
      if (overtick != null && overtick.isGhostState(renderState)) {
         isGhost = true;
      } else {
         isGhost = false;
      }

      return isGhost;
   }

   public static int ghostOpacityAlpha() {
      IOvertick overtick = getOvertickService();
      int alpha;
      if (overtick != null) {
         alpha = overtick.ghostOpacityAlpha();
      } else {
         alpha = 255;
      }

      return alpha;
   }

   public static void addGhostRenderStates(LevelRenderState renderState, float partialTick) {
      IOvertick overtick = getOvertickService();
      if (overtick != null) {
         overtick.addGhostRenderStates(renderState, partialTick);
      }
   }
}
