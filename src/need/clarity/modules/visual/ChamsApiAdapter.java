package need.clarity.modules.visual;

import need.clarity.api.IChams;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Avatar;

final class ChamsApiAdapter implements IChams {
   ChamsApiAdapter() {
   }

   @Override
   public boolean isEnabled() {
      return Chams.instance != null && Chams.instance.isEnabled();
   }

   @Override
   public boolean isNormal() {
      return Chams.isNormalMode();
   }

   @Override
   public boolean isThroughWalls() {
      return Chams.throughWalls();
   }

   @Override
   public boolean isHideSelf() {
      return Chams.hideSelf();
   }

   @Override
   public boolean isRenderArmour() {
      return Chams.renderArmour();
   }

   @Override
   public boolean isArmourThroughWalls() {
      return Chams.armourThroughWalls();
   }

   @Override
   public void updateState(Avatar avatar, AvatarRenderState renderState) {
      Chams.updateRenderState(avatar, renderState);
   }

   @Override
   public Integer getStateTint(LivingEntityRenderState renderState) {
      return Chams.getStateTint(renderState);
   }
}
