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
   public abstract Identifier getTextureLocation(LivingEntityRenderState var1);

   @Inject(
      method = {"getRenderType"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$ghostRenderType(LivingEntityRenderState var1, boolean var2, boolean var3, boolean var4, CallbackInfoReturnable<RenderType> var5) {
      if (OvertickApi.isGhostState(var1)) {
         var5.setReturnValue(RenderTypes.itemEntityTranslucentCull(this.getTextureLocation(var1)));
      }
   }

   @Inject(
      method = {"getModelTint"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$ghostModelTint(LivingEntityRenderState var1, CallbackInfoReturnable<Integer> var2) {
      if (OvertickApi.isGhostState(var1)) {
         int var3 = OvertickApi.ghostOpacityAlpha();
         var2.setReturnValue(var3 << 24 | 16777215);
      }
   }
}
