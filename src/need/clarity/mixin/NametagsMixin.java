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
   private void clarity$hideVanillaNametag(Entity var1, double var2, CallbackInfoReturnable<Boolean> var4) {
      if (Modules.nametagsActive() && Modules.nametagsHideVanilla()) {
         var4.setReturnValue(false);
      }
   }
}
