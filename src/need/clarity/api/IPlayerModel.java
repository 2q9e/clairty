package need.clarity.api;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public interface IPlayerModel extends Capability {
   boolean isActive();

   boolean isModelState(LivingEntityRenderState renderState);

   void markModelState(LivingEntityRenderState renderState);

   void forget(LivingEntityRenderState renderState);

   double[] handPose(boolean rightHand);
}
