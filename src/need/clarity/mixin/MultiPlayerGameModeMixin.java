package need.clarity.mixin;

import need.clarity.LocalPlayerRotationState;
import need.clarity.api.Rotation;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({MultiPlayerGameMode.class})
public class MultiPlayerGameModeMixin {
   @Unique
   private boolean mpgm$swapActive = false;
   @Unique
   private float mpgm$savedYRot = 0.0F;
   @Unique
   private float mpgm$savedXRot = 0.0F;

   @Inject(
      method = {"useItem"},
      at = {@At("HEAD")}
   )
   private void mpgm$useItemHead(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> callbackInfo) {
      if (!Rotation.hasSilentRotation()) {
         this.mpgm$swapActive = false;
      } else {
         float serverYaw;
         float serverPitch;
         if (LocalPlayerRotationState.tickServerTick == player.tickCount) {
            serverYaw = LocalPlayerRotationState.tickServerYaw;
            serverPitch = LocalPlayerRotationState.tickServerPitch;
         } else {
            serverYaw = Rotation.getSilentServerYaw();
            serverPitch = Rotation.getSilentServerPitch();
         }

         float currentYaw = player.getYRot();
         float currentPitch = player.getXRot();
         float yawDifference = wrapDeg(serverYaw - currentYaw);
         float pitchDifference = wrapDeg(serverPitch - currentPitch);
         if (Math.abs(yawDifference) < 0.05F && Math.abs(pitchDifference) < 0.05F) {
            this.mpgm$swapActive = false;
         } else {
            this.mpgm$savedYRot = currentYaw;
            this.mpgm$savedXRot = currentPitch;
            this.mpgm$swapActive = true;
            Rotation.commitUseItemRotation(serverYaw, serverPitch);
            player.setYRot(serverYaw);
            player.setXRot(serverPitch);
         }
      }
   }

   @Inject(
      method = {"useItem"},
      at = {@At("RETURN")}
   )
   private void mpgm$useItemReturn(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> callbackInfo) {
      if (this.mpgm$swapActive) {
         this.mpgm$swapActive = false;
         player.setYRot(this.mpgm$savedYRot);
         player.setXRot(this.mpgm$savedXRot);
      }
   }

   private static float wrapDeg(float degrees) {
      degrees %= 360.0F;
      if (degrees >= 180.0F) {
         degrees -= 360.0F;
      }

      if (degrees < -180.0F) {
         degrees += 360.0F;
      }

      return degrees;
   }
}
