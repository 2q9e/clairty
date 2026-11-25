package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public class GhostHandMixin {
   @Inject(
      method = {"handleKeybinds"},
      at = {@At("HEAD")}
   )
   private void cl$ghostHandHandleKeybinds(CallbackInfo callbackInfo) {
      Minecraft minecraft = (Minecraft)(Object)this;
      if (minecraft.player != null && minecraft.level != null) {
         if (Modules.ghostHandEnabled()) {
            Modules.ghostHandPick(minecraft);
         }
      }
   }
}
