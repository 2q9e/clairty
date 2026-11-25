package need.clarity.mixin;

import need.clarity.PerFrameEvents;
import need.clarity.api.Modules;
import need.clarity.api.RenderApi;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {GameRenderer.class},
   priority = 1001
)
public class GameRendererMixin {
   @Inject(
      method = {"renderLevel"},
      at = {@At("HEAD")}
   )
   public void clarity$firePerFrame(DeltaTracker var1, CallbackInfo var2) {
      PerFrameEvents.fire();
   }

   @Inject(
      method = {"renderLevel"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand(FZLorg/joml/Matrix4f;)V"
      )}
   )
   public void beforeRenderHand(DeltaTracker var1, CallbackInfo var2) {
      if (!RenderApi.shaderIsInitialized()) {
         RenderApi.shaderInitIfNeeded();
      }

      if (Modules.handShadersActive()) {
         if ("Invert".equals(Modules.handShadersShader()) && Modules.handShadersInvertHideHand()) {
            RenderApi.forceColorMaskOff(true);
         }

         RenderApi.shaderCaptureBackground();
      }
   }

   @Inject(
      method = {"renderLevel"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand(FZLorg/joml/Matrix4f;)V",
         shift = Shift.AFTER
      )}
   )
   public void afterRenderHand(DeltaTracker var1, CallbackInfo var2) {
      if (Modules.handShadersActive()) {
         if (RenderApi.isColorMaskForcedOff()) {
            RenderApi.forceColorMaskOff(false);
         }

         RenderApi.shaderCheckFramebuffers();
         Modules.handShadersRender();
      }
   }
}
