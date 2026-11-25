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
   private void cl$spinBotOverride(Avatar var1, AvatarRenderState var2, float var3, CallbackInfo var4) {
      if (RenderApi.spinBotClientMode()) {
         if (var1 == Minecraft.getInstance().player) {
            var2.bodyRot = RenderApi.spinBotYaw(var3);
            var2.yRot = 0.0F;
         }
      }
   }
}
