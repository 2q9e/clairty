package need.clarity.mixin;

import need.clarity.LocalPlayerRotationState;
import need.clarity.api.Movement;
import need.clarity.api.Rotation;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({Player.class})
public class PlayerMixin {
   @Redirect(
      method = {"travel"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/player/Player;getLookAngle()Lnet/minecraft/world/phys/Vec3;"
      )
   )
   private Vec3 cl$redirectSwimmingLookVector(Player var1) {
      Minecraft var2 = Minecraft.getInstance();
      return var1 == var2.player && LocalPlayerRotationState.silentActive && Movement.shouldApplyRotationFix()
         ? Rotation.getRotationVector(LocalPlayerRotationState.tickServerPitch, LocalPlayerRotationState.tickServerYaw)
         : var1.getLookAngle();
   }

   @Redirect(
      method = {"causeExtraKnockback", "doSweepAttack"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/player/Player;getYRot()F"
      )
   )
   private float cl$redirectAttackYaw(Player var1) {
      Minecraft var2 = Minecraft.getInstance();
      return var1 == var2.player && LocalPlayerRotationState.silentActive ? var1.getYRot() : var1.getYRot();
   }
}
