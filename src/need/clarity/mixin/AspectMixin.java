package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({GameRenderer.class})
public abstract class AspectMixin {
   @Inject(
      method = {"getProjectionMatrix"},
      at = {@At("RETURN")}
   )
   private void clarity$aspect(float aspectRatio, CallbackInfoReturnable<Matrix4f> callbackInfo) {
      if (Modules.aspectActive()) {
         Matrix4f projection = callbackInfo.getReturnValue();
         if (projection != null) {
            projection.scale(Modules.aspectFactor(), 1.0F, 1.0F);
         }
      }
   }
}
