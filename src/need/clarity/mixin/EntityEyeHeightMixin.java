package need.clarity.mixin;

import need.clarity.api.OvertickApi;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Entity.class})
public class EntityEyeHeightMixin {
   @Inject(
      method = {"getEyeHeight()F"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$standingEyeWhileGlideHidden(CallbackInfoReturnable<Float> callbackInfo) {
      try {
         Entity entity = (Entity)(Object)this;
         if (entity != Minecraft.getInstance().player) {
            return;
         }

         if (!OvertickApi.isEnabled() || !OvertickApi.isElytraStopHeld()) {
            return;
         }

         callbackInfo.setReturnValue(entity.getEyeHeight(Pose.STANDING));
      } catch (Throwable ignored) {
      }
   }
}
