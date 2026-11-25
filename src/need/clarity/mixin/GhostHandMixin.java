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
   private void cl$ghostHandHandleKeybinds(CallbackInfo var1) {
      Minecraft var2 = (Minecraft)(Object)this;
      if (var2.player != null && var2.level != null) {
         if (Modules.ghostHandEnabled()) {
            Modules.ghostHandPick(var2);
         }
      }
   }
}
