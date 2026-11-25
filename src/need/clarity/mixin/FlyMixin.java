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
   private void cl$flyNoGravity(Vec3 var1, CallbackInfo var2) {
      if (Modules.flyActive()) {
         Minecraft var3 = Minecraft.getInstance();
         if (var3.player != null && ((Object)this) == var3.player) {
            LivingEntity var4 = (LivingEntity)(Object)this;
            if (var4.getDeltaMovement().y < 0.0 && !Modules.flyJumpDown(var3) && !Modules.flyDescendDown(var3)) {
               var4.setDeltaMovement(var4.getDeltaMovement().x, 0.0, var4.getDeltaMovement().z);
            }
         }
      }
   }

   @Inject(
      method = {"travel"},
      at = {@At("RETURN")}
   )
   private void cl$flyApplyVelocity(Vec3 var1, CallbackInfo var2) {
      if (Modules.flyActive() && Modules.flyHasPending()) {
         Minecraft var3 = Minecraft.getInstance();
         if (var3.player != null && ((Object)this) == var3.player) {
            LivingEntity var4 = (LivingEntity)(Object)this;
            String var5 = Modules.flyMode();
            if ("Full".equals(var5)) {
               var4.setDeltaMovement(Modules.flyPendingX(), Modules.flyPendingY(), Modules.flyPendingZ());
            } else {
               Vec3 var6 = var4.getDeltaMovement();
               var4.setDeltaMovement(var6.x * 0.91 + Modules.flyPendingX(), Modules.flyPendingY(), var6.z * 0.91 + Modules.flyPendingZ());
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
   private void cl$flyNoFallDamage(double var1, float var3, DamageSource var4, CallbackInfoReturnable<Boolean> var5) {
      if (Modules.flyActive()) {
         Minecraft var6 = Minecraft.getInstance();
         if (var6.player != null && ((Object)this) == var6.player) {
            var5.setReturnValue(false);
         }
      }
   }
}
