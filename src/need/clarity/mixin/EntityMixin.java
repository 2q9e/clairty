package need.clarity.mixin;

import need.clarity.LocalPlayerRotationState;
import need.clarity.api.Movement;
import need.clarity.api.Rotation;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Entity.class})
public class EntityMixin {
   private static Vec3 cl$serverLookVector(Entity entity) {
      if (entity != Minecraft.getInstance().player) {
         return null;
      } else if (!Rotation.hasSilentRotation() && !Rotation.isActivelyTracking()) {
         return null;
      } else {
         float serverYaw;
         float serverPitch;
         if (LocalPlayerRotationState.tickServerTick == entity.tickCount) {
            serverYaw = LocalPlayerRotationState.tickServerYaw;
            serverPitch = LocalPlayerRotationState.tickServerPitch;
         } else {
            serverYaw = Rotation.getSilentServerYaw();
            serverPitch = Rotation.getSilentServerPitch();
         }

         return Rotation.getRotationVector(serverPitch, serverYaw);
      }
   }

   @Inject(
      method = {"getViewVector"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$silentViewVector(float partialTick, CallbackInfoReturnable<Vec3> callbackInfo) {
      Vec3 lookVector = cl$serverLookVector((Entity)(Object)this);
      if (lookVector != null) {
         callbackInfo.setReturnValue(lookVector);
      }
   }

   @Inject(
      method = {"getHeadLookAngle"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$silentHeadLookAngle(CallbackInfoReturnable<Vec3> callbackInfo) {
      Vec3 lookVector = cl$serverLookVector((Entity)(Object)this);
      if (lookVector != null) {
         callbackInfo.setReturnValue(lookVector);
      }
   }

   @Redirect(
      method = {"moveRelative"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;getYRot()F"
      )
   )
   private float cl$redirectMovementYaw(Entity entity) {
      return entity == Minecraft.getInstance().player && Rotation.hasSilentRotation() && Movement.shouldApplyRotationFix()
         ? Rotation.getSilentServerYaw()
         : entity.getYRot();
   }
}
