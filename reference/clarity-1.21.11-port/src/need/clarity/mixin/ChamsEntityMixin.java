package need.clarity.mixin;

import need.clarity.api.ChamsApi;
import need.clarity.api.RenderApi;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {LivingEntityRenderer.class},
   priority = 500
)
public abstract class ChamsEntityMixin {
   @Shadow
   public abstract Identifier getTextureLocation(LivingEntityRenderState renderState);

   @Inject(
      method = {"getRenderType"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void chams$renderType(
      LivingEntityRenderState renderState,
      boolean showBody,
      boolean translucent,
      boolean outline,
      CallbackInfoReturnable<RenderType> callbackInfo
   ) {
      Integer stateTint = ChamsApi.getStateTint(renderState);
      boolean throughWalls = ChamsApi.isThroughWalls();
      RenderApi.chamsSetActive(stateTint != null && throughWalls);
      RenderApi.chamsSetHideArmour(stateTint != null && !ChamsApi.isRenderArmour());
      RenderApi.chamsSetArmourThroughWalls(ChamsApi.isArmourThroughWalls());
      if (stateTint != null) {
         if (ChamsApi.isNormal()) {
            RenderType modelRenderType = RenderTypes.itemEntityTranslucentCull(this.getTextureLocation(renderState));
            callbackInfo.setReturnValue(throughWalls ? RenderApi.throughWallsConvert(modelRenderType) : modelRenderType);
         } else {
            callbackInfo.setReturnValue(RenderApi.chamsModelRenderType(throughWalls));
         }
      }
   }

   @Inject(
      method = {"getModelTint"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void chams$modelTint(LivingEntityRenderState renderState, CallbackInfoReturnable<Integer> callbackInfo) {
      Integer stateTint = ChamsApi.getStateTint(renderState);
      if (stateTint != null) {
         callbackInfo.setReturnValue(stateTint);
      }
   }

   @ModifyVariable(
      method = {"submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V"},
      at = @At("HEAD"),
      argsOnly = true
   )
   private SubmitNodeCollector chams$wrapCollector(SubmitNodeCollector collector) {
      if (!ChamsApi.isEnabled()) {
         return collector;
      } else {
         return !((Object)this instanceof AvatarRenderer) ? collector : RenderApi.chamsWrap(collector);
      }
   }
}
