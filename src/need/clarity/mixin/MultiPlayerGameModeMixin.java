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
   private void mpgm$useItemHead(Player var1, InteractionHand var2, CallbackInfoReturnable<InteractionResult> var3) {
      if (!Rotation.hasSilentRotation()) {
         this.mpgm$swapActive = false;
      } else {
         float var4;
         float var5;
         if (LocalPlayerRotationState.tickServerTick == var1.tickCount) {
            var4 = LocalPlayerRotationState.tickServerYaw;
            var5 = LocalPlayerRotationState.tickServerPitch;
         } else {
            var4 = Rotation.getSilentServerYaw();
            var5 = Rotation.getSilentServerPitch();
         }

         float var6 = var1.getYRot();
         float var7 = var1.getXRot();
         float var10000 = wrapDeg(var4 - var6);
         float var9 = wrapDeg(var5 - var7);
         if (Math.abs(var10000) < 0.05F && Math.abs(var9) < 0.05F) {
            this.mpgm$swapActive = false;
         } else {
            this.mpgm$savedYRot = var6;
            this.mpgm$savedXRot = var7;
            this.mpgm$swapActive = true;
            Rotation.commitUseItemRotation(var4, var5);
            var1.setYRot(var4);
            var1.setXRot(var5);
         }
      }
   }

   @Inject(
      method = {"useItem"},
      at = {@At("RETURN")}
   )
   private void mpgm$useItemReturn(Player var1, InteractionHand var2, CallbackInfoReturnable<InteractionResult> var3) {
      if (this.mpgm$swapActive) {
         this.mpgm$swapActive = false;
         var1.setYRot(this.mpgm$savedYRot);
         var1.setXRot(this.mpgm$savedXRot);
      }
   }

   private static float wrapDeg(float var0) {
      var0 %= 360.0F;
      if (var0 >= 180.0F) {
         var0 -= 360.0F;
      }

      if (var0 < -180.0F) {
         var0 += 360.0F;
      }

      return var0;
   }
}
