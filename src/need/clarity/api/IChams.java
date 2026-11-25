package need.clarity.api;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Avatar;

public interface IChams extends Capability {
   boolean isEnabled();

   boolean isNormal();

   boolean isThroughWalls();

   boolean isHideSelf();

   boolean isRenderArmour();

   boolean isArmourThroughWalls();

   void updateState(Avatar avatar, AvatarRenderState renderState);

   Integer getStateTint(LivingEntityRenderState renderState);
}
