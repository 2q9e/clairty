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
      boolean var4;
      if (Chams.b != null && Chams.b.isEnabled()) {
         var4 = true;
      } else {
         var4 = false;
      }

      return var4;
   }

   @Override
   public boolean isNormal() {
      return Chams.b();
   }

   @Override
   public boolean isThroughWalls() {
      return Chams.h();
   }

   @Override
   public boolean isHideSelf() {
      return Chams.i();
   }

   @Override
   public boolean isRenderArmour() {
      return Chams.f();
   }

   @Override
   public boolean isArmourThroughWalls() {
      return Chams.g();
   }

   @Override
   public void updateState(Avatar var1, AvatarRenderState var2) {
      Chams.a(var1, var2);
   }

   @Override
   public Integer getStateTint(LivingEntityRenderState var1) {
      return Chams.a(var1);
   }
}
