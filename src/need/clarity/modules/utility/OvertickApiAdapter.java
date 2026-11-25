package need.clarity.modules.utility;

import need.clarity.api.IOvertick;
import net.minecraft.client.renderer.state.LevelRenderState;

final class OvertickApiAdapter implements IOvertick {
   @Override
   public boolean isEnabled() {
      Overtick overtick = Overtick.aj;
      return overtick != null && overtick.isEnabled();
   }

   @Override
   public boolean isElytraStopHeld() {
      return false;
   }

   @Override
   public void addGhostRenderStates(LevelRenderState renderState, float partialTick) {
      Overtick overtick = Overtick.aj;
      if (overtick != null) {
         overtick.addGhostRenderStates(renderState, partialTick);
      }
   }

   @Override
   public boolean isGhostState(Object renderState) {
      Overtick overtick = Overtick.aj;
      return overtick != null && overtick.isGhostState(renderState);
   }

   @Override
   public int ghostOpacityAlpha() {
      Overtick overtick = Overtick.aj;
      return overtick == null ? 255 : overtick.ghostOpacityAlpha();
   }
}
