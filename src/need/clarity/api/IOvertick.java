package need.clarity.api;

import net.minecraft.client.renderer.state.LevelRenderState;

public interface IOvertick extends Capability {
   boolean isEnabled();

   boolean isElytraStopHeld();

   void addGhostRenderStates(LevelRenderState levelRenderState, float partialTick);

   boolean isGhostState(Object renderState);

   int ghostOpacityAlpha();
}
