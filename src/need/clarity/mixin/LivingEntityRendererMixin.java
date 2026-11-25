package need.clarity.mixin;

import need.clarity.api.Modules;
import need.clarity.api.Rotation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LivingEntityRenderer.class})
public abstract class LivingEntityRendererMixin {
   @Inject(
      method = {"extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void cl$silentRotPitch(LivingEntity var1, LivingEntityRenderState var2, float var3, CallbackInfo var4) {
      if (var1 instanceof LocalPlayer) {
         if (var1 == Minecraft.getInstance().player) {
            if (Modules.serverRotationsApply()) {
               if (Rotation.hasSilentRotation()) {
                  var2.xRot = Modules.serverRotationsPitchLerp(var3);
               }
            }
         }
      }
   }
}
