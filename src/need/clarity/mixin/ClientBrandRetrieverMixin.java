package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.ClientBrandRetriever;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientBrandRetriever.class})
public class ClientBrandRetrieverMixin {
   @Inject(
      method = {"getClientModName"},
      at = {@At("RETURN")},
      cancellable = true,
      remap = false
   )
   private static void cl$spoofBrand(CallbackInfoReturnable<String> var0) {
      if (Modules.clientSpooferEnabled()) {
         var0.setReturnValue(Modules.clientSpooferBrand());
      }
   }
}
