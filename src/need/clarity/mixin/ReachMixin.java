package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.component.AttackRange;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AttackRange.class})
public abstract class ReachMixin {
   @Inject(
      method = {"effectiveMaxRange(Lnet/minecraft/world/entity/Entity;)F"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void reach$extendItemEntityRange(Entity entity, CallbackInfoReturnable<Float> callbackInfo) {
      if (entity == Minecraft.getInstance().player) {
         float reachDistance = Modules.reachEntity();
         if (reachDistance > 0.0F) {
            callbackInfo.setReturnValue(reachDistance);
         }
      }
   }
}
