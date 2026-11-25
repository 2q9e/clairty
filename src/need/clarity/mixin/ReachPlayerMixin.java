package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({LocalPlayer.class})
public abstract class ReachPlayerMixin {
   @Redirect(
      method = {"raycastHitResult(FLnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/phys/HitResult;"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/player/LocalPlayer;blockInteractionRange()D"
      )
   )
   private double reach$blockInteractionRange(LocalPlayer player) {
      float blockReach = Modules.reachBlock();
      return blockReach > 0.0F ? blockReach : player.blockInteractionRange();
   }

   @Redirect(
      method = {"raycastHitResult(FLnet/minecraft/world/entity/Entity;)Lnet/minecraft/world/phys/HitResult;"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/player/LocalPlayer;entityInteractionRange()D"
      )
   )
   private double reach$entityInteractionRange(LocalPlayer player) {
      float entityReach = Modules.reachEntity();
      return entityReach > 0.0F ? entityReach : player.entityInteractionRange();
   }
}
