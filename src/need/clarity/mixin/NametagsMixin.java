package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EntityRenderer.class})
public class NametagsMixin {
   @Inject(
      method = {"shouldShowName"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$hideVanillaNametag(Entity entity, double distance, CallbackInfoReturnable<Boolean> callbackInfo) {
      if (Modules.nametagsActive() && Modules.nametagsHideVanilla()) {
         callbackInfo.setReturnValue(false);
      }
   }
}
