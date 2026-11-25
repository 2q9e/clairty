package need.clarity.mixin;

import need.clarity.api.FreecamApi;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Camera.class})
public abstract class FreecamCameraMixin {
   @Shadow
   private boolean detached;

   @Shadow
   protected abstract void setPosition(Vec3 position);

   @Shadow
   protected abstract void setRotation(float yaw, float pitch);

   @Inject(
      method = {"setup(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;ZZF)V"},
      at = {@At("RETURN")}
   )
   private void clarity$freecamOverrideCamera(CallbackInfo ci) {
      if (FreecamApi.isActive()) {
         this.detached = true;
         this.setPosition(FreecamApi.getCameraPos());
         this.setRotation(FreecamApi.getCameraYaw(), FreecamApi.getCameraPitch());
      }
   }

   @Inject(
      method = {"position"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$freecamPosition(CallbackInfoReturnable<Vec3> callbackInfo) {
      if (FreecamApi.isActive()) {
         callbackInfo.setReturnValue(FreecamApi.getCameraPos());
      }
   }
}
