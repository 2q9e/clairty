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

   void updateState(Avatar var1, AvatarRenderState var2);

   Integer getStateTint(LivingEntityRenderState var1);
}
