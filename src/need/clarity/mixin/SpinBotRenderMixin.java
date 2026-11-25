package need.clarity.mixin;

import need.clarity.api.RenderApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {AvatarRenderer.class},
   priority = 5000
)
public class SpinBotRenderMixin {
   @Inject(
      method = {"extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void cl$spinBotOverride(Avatar avatar, AvatarRenderState renderState, float partialTick, CallbackInfo callbackInfo) {
      if (RenderApi.spinBotClientMode()) {
         if (avatar == Minecraft.getInstance().player) {
            renderState.bodyRot = RenderApi.spinBotYaw(partialTick);
            renderState.yRot = 0.0F;
         }
      }
   }
}
