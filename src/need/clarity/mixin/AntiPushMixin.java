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
   private void cl$antiPushEntity(double var1, double var3, double var5, CallbackInfo var7) {
      if (Modules.antiPushShouldCancel()) {
         Minecraft var8 = Minecraft.getInstance();
         if (var8.player != null) {
            if (((Object)this) == var8.player) {
               var7.cancel();
            }
         }
      }
   }
}
