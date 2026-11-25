package need.clarity.api;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public interface IPlayerModel extends Capability {
   boolean isActive();

   boolean isModelState(LivingEntityRenderState var1);

   void markModelState(LivingEntityRenderState var1);

   void forget(LivingEntityRenderState var1);

   double[] handPose(boolean var1);
}
