package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Entity.class})
public class AntiPushMixin {
   @Inject(
      method = {"push(DDD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void cl$antiPushEntity(double pushX, double pushY, double pushZ, CallbackInfo callbackInfo) {
      if (Modules.antiPushShouldCancel()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null) {
            if (((Object)this) == minecraft.player) {
               callbackInfo.cancel();
            }
         }
      }
   }
}
