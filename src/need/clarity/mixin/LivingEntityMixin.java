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
   private Vec3 cl$adjustSprintJumpVelocity(Vec3 var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player == null || ((Object)this) != var2.player) {
         return var1;
      } else if (LocalPlayerRotationState.silentActive && Movement.shouldApplyRotationFix()) {
         double var3 = Math.sqrt(var1.x * var1.x + var1.z * var1.z);
         if (var3 < 1.0E-6) {
            return var1;
         } else {
            float var5 = LocalPlayerRotationState.tickServerYaw * (float) (Math.PI / 180.0);
            double var6 = Mth.sin(var5) * -1.0 * var3;
            double var8 = Mth.cos(var5) * var3;
            return new Vec3(var6, var1.y, var8);
         }
      } else {
         return var1;
      }
   }

   @Redirect(
      method = {"updateFallFlyingMovement"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/LivingEntity;getXRot()F"
      )
   )
   private float cl$redirectElytraPitch(LivingEntity var1) {
      Minecraft var2 = Minecraft.getInstance();
      return var1 == var2.player && LocalPlayerRotationState.silentActive && Movement.shouldApplyRotationFix()
         ? LocalPlayerRotationState.tickServerPitch
         : var1.getXRot();
   }

   @Redirect(
      method = {"updateFallFlyingMovement"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/LivingEntity;getLookAngle()Lnet/minecraft/world/phys/Vec3;"
      )
   )
   private Vec3 cl$redirectElytraLookVector(LivingEntity var1) {
      Minecraft var2 = Minecraft.getInstance();
      return var1 == var2.player && LocalPlayerRotationState.silentActive && Movement.shouldApplyRotationFix()
         ? Rotation.getRotationVector(LocalPlayerRotationState.tickServerPitch, LocalPlayerRotationState.tickServerYaw)
         : var1.getLookAngle();
   }

   @Inject(
      method = {"getCurrentSwingDuration"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$overrideSwingDuration(CallbackInfoReturnable<Integer> var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (var2.player != null && ((Object)this) == var2.player) {
         if (Modules.animationsOverrideSwing()) {
            var1.setReturnValue(Modules.animationsSwingSpeed());
         }
      }
   }
}
