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
   public abstract Identifier getTextureLocation(LivingEntityRenderState var1);

   @Inject(
      method = {"getRenderType"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void chams$renderType(LivingEntityRenderState var1, boolean var2, boolean var3, boolean var4, CallbackInfoReturnable<RenderType> var5) {
      Integer var6 = ChamsApi.getStateTint(var1);
      boolean var7 = ChamsApi.isThroughWalls();
      RenderApi.chamsSetActive(var6 != null && var7);
      RenderApi.chamsSetHideArmour(var6 != null && !ChamsApi.isRenderArmour());
      RenderApi.chamsSetArmourThroughWalls(ChamsApi.isArmourThroughWalls());
      if (var6 != null) {
         if (ChamsApi.isNormal()) {
            RenderType var8 = RenderTypes.itemEntityTranslucentCull(this.getTextureLocation(var1));
            var5.setReturnValue(var7 ? RenderApi.throughWallsConvert(var8) : var8);
         } else {
            var5.setReturnValue(RenderApi.chamsModelRenderType(var7));
         }
      }
   }

   @Inject(
      method = {"getModelTint"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void chams$modelTint(LivingEntityRenderState var1, CallbackInfoReturnable<Integer> var2) {
      Integer var3 = ChamsApi.getStateTint(var1);
      if (var3 != null) {
         var2.setReturnValue(var3);
      }
   }

   @ModifyVariable(
      method = {"submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V"},
      at = @At("HEAD"),
      argsOnly = true
   )
   private SubmitNodeCollector chams$wrapCollector(SubmitNodeCollector var1) {
      if (!ChamsApi.isEnabled()) {
         return var1;
      } else {
         return !((Object)this instanceof AvatarRenderer) ? var1 : RenderApi.chamsWrap(var1);
      }
   }
}
