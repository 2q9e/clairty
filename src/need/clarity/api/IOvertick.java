package need.clarity.api;

import net.minecraft.client.renderer.state.LevelRenderState;

public interface IOvertick extends Capability {
   boolean isEnabled();

   boolean isElytraStopHeld();

   void addGhostRenderStates(LevelRenderState var1, float var2);

   boolean isGhostState(Object var1);

   int ghostOpacityAlpha();
}
