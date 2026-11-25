package need.clarity.mixin;

import need.clarity.LocalPlayerRotationState;
import need.clarity.api.Modules;
import need.clarity.api.Movement;
import need.clarity.api.Rotation;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LivingEntity.class})
public class LivingEntityMixin {
   @ModifyArg(
      method = {"jumpFromGround"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/LivingEntity;addDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"
      )
   )
   private Vec3 cl$adjustSprintJumpVelocity(Vec3 velocity) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || ((Object)this) != minecraft.player) {
         return velocity;
      } else if (LocalPlayerRotationState.silentActive && Movement.shouldApplyRotationFix()) {
         double horizontalSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
         if (horizontalSpeed < 1.0E-6) {
            return velocity;
         } else {
            float serverYawRadians = LocalPlayerRotationState.tickServerYaw * (float) (Math.PI / 180.0);
            double adjustedX = Mth.sin(serverYawRadians) * -1.0 * horizontalSpeed;
            double adjustedZ = Mth.cos(serverYawRadians) * horizontalSpeed;
            return new Vec3(adjustedX, velocity.y, adjustedZ);
         }
      } else {
         return velocity;
      }
   }

   @Redirect(
      method = {"updateFallFlyingMovement"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/LivingEntity;getXRot()F"
      )
   )
   private float cl$redirectElytraPitch(LivingEntity entity) {
      Minecraft minecraft = Minecraft.getInstance();
      return entity == minecraft.player && LocalPlayerRotationState.silentActive && Movement.shouldApplyRotationFix()
         ? LocalPlayerRotationState.tickServerPitch
         : entity.getXRot();
   }

   @Redirect(
      method = {"updateFallFlyingMovement"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/LivingEntity;getLookAngle()Lnet/minecraft/world/phys/Vec3;"
      )
   )
   private Vec3 cl$redirectElytraLookVector(LivingEntity entity) {
      Minecraft minecraft = Minecraft.getInstance();
      return entity == minecraft.player && LocalPlayerRotationState.silentActive && Movement.shouldApplyRotationFix()
         ? Rotation.getRotationVector(LocalPlayerRotationState.tickServerPitch, LocalPlayerRotationState.tickServerYaw)
         : entity.getLookAngle();
   }

   @Inject(
      method = {"getCurrentSwingDuration"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$overrideSwingDuration(CallbackInfoReturnable<Integer> callbackInfo) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && ((Object)this) == minecraft.player) {
         if (Modules.animationsOverrideSwing()) {
            callbackInfo.setReturnValue(Modules.animationsSwingSpeed());
         }
      }
   }
}
