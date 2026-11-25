package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LivingEntity.class})
public class FlyMixin {
   @Inject(
      method = {"travel"},
      at = {@At("HEAD")}
   )
   private void cl$flyNoGravity(Vec3 travelInput, CallbackInfo callbackInfo) {
      if (Modules.flyActive()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null && ((Object)this) == minecraft.player) {
            LivingEntity livingEntity = (LivingEntity)(Object)this;
            if (livingEntity.getDeltaMovement().y < 0.0 && !Modules.flyJumpDown(minecraft) && !Modules.flyDescendDown(minecraft)) {
               livingEntity.setDeltaMovement(livingEntity.getDeltaMovement().x, 0.0, livingEntity.getDeltaMovement().z);
            }
         }
      }
   }

   @Inject(
      method = {"travel"},
      at = {@At("RETURN")}
   )
   private void cl$flyApplyVelocity(Vec3 travelInput, CallbackInfo callbackInfo) {
      if (Modules.flyActive() && Modules.flyHasPending()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null && ((Object)this) == minecraft.player) {
            LivingEntity livingEntity = (LivingEntity)(Object)this;
            String flyMode = Modules.flyMode();
            if ("Full".equals(flyMode)) {
               livingEntity.setDeltaMovement(Modules.flyPendingX(), Modules.flyPendingY(), Modules.flyPendingZ());
            } else {
               Vec3 currentMovement = livingEntity.getDeltaMovement();
               livingEntity.setDeltaMovement(currentMovement.x * 0.91 + Modules.flyPendingX(), Modules.flyPendingY(), currentMovement.z * 0.91 + Modules.flyPendingZ());
            }

            Modules.flyClearPending();
         }
      }
   }

   @Inject(
      method = {"causeFallDamage"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$flyNoFallDamage(double fallDistance, float damageMultiplier, DamageSource damageSource, CallbackInfoReturnable<Boolean> callbackInfo) {
      if (Modules.flyActive()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null && ((Object)this) == minecraft.player) {
            callbackInfo.setReturnValue(false);
         }
      }
   }
}
