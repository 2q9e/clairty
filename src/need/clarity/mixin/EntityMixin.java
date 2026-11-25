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
   private static Vec3 cl$serverLookVector(Entity var0) {
      if (var0 != Minecraft.getInstance().player) {
         return null;
      } else if (!Rotation.hasSilentRotation() && !Rotation.isActivelyTracking()) {
         return null;
      } else {
         float var1;
         float var2;
         if (LocalPlayerRotationState.tickServerTick == var0.tickCount) {
            var1 = LocalPlayerRotationState.tickServerYaw;
            var2 = LocalPlayerRotationState.tickServerPitch;
         } else {
            var1 = Rotation.getSilentServerYaw();
            var2 = Rotation.getSilentServerPitch();
         }

         return Rotation.getRotationVector(var2, var1);
      }
   }

   @Inject(
      method = {"getViewVector"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$silentViewVector(float var1, CallbackInfoReturnable<Vec3> var2) {
      Vec3 var3 = cl$serverLookVector((Entity)(Object)this);
      if (var3 != null) {
         var2.setReturnValue(var3);
      }
   }

   @Inject(
      method = {"getHeadLookAngle"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$silentHeadLookAngle(CallbackInfoReturnable<Vec3> var1) {
      Vec3 var2 = cl$serverLookVector((Entity)(Object)this);
      if (var2 != null) {
         var1.setReturnValue(var2);
      }
   }

   @Redirect(
      method = {"moveRelative"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/Entity;getYRot()F"
      )
   )
   private float cl$redirectMovementYaw(Entity var1) {
      return var1 == Minecraft.getInstance().player && Rotation.hasSilentRotation() && Movement.shouldApplyRotationFix()
         ? Rotation.getSilentServerYaw()
         : var1.getYRot();
   }
}
