package need.clarity.mixin;

import need.clarity.api.RenderApi;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LevelRenderer.class})
public abstract class ShaderEspLevelRendererMixin {
   @Inject(
      method = {"extractVisibleEntities(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/culling/Frustum;Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/client/renderer/state/LevelRenderState;)V"},
      at = {@At("TAIL")}
   )
   private void clarity$shaderEspExtract(Camera var1, Frustum var2, DeltaTracker var3, LevelRenderState var4, CallbackInfo var5) {
      RenderApi.shaderEspAfterExtract(var4);
   }

   @Inject(
      method = {"method_62214"},
      at = {@At("TAIL")}
   )
   private void clarity$shaderEspMainPassEnd(CallbackInfo var1) {
      RenderApi.shaderEspCaptureMask();
   }

   @Inject(
      method = {"doEntityOutline()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$shaderEspComposite(CallbackInfo var1) {
      if (RenderApi.shaderEspOnDoEntityOutline()) {
         var1.cancel();
      }
   }
}
