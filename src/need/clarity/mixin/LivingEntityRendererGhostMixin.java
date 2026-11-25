package need.clarity.mixin;

import need.clarity.api.OvertickApi;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LivingEntityRenderer.class})
public abstract class LivingEntityRendererGhostMixin {
   @Shadow
   public abstract Identifier getTextureLocation(LivingEntityRenderState renderState);

   @Inject(
      method = {"getRenderType"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$ghostRenderType(
      LivingEntityRenderState renderState,
      boolean showBody,
      boolean translucent,
      boolean outline,
      CallbackInfoReturnable<RenderType> callbackInfo
   ) {
      if (OvertickApi.isGhostState(renderState)) {
         callbackInfo.setReturnValue(RenderTypes.itemEntityTranslucentCull(this.getTextureLocation(renderState)));
      }
   }

   @Inject(
      method = {"getModelTint"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$ghostModelTint(LivingEntityRenderState renderState, CallbackInfoReturnable<Integer> callbackInfo) {
      if (OvertickApi.isGhostState(renderState)) {
         int opacityAlpha = OvertickApi.ghostOpacityAlpha();
         callbackInfo.setReturnValue(opacityAlpha << 24 | 16777215);
      }
   }
}
