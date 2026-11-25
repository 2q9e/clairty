package need.clarity.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.api.RenderApi;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ModelPart.class})
public abstract class ModelPartHandMixin {
   @Inject(
      method = {"translateAndRotate"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$modelHand(PoseStack poseStack, CallbackInfo callbackInfo) {
      if (RenderApi.modelHandsActive()) {
         try {
            if (RenderApi.modelHandsApply((ModelPart)(Object)this, poseStack)) {
               callbackInfo.cancel();
            }
         } catch (Throwable ignored) {
         }
      }
   }
}
