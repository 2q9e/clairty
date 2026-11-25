package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public class PiercingMixin {
   @Shadow
   public HitResult hitResult;
   @Shadow
   public Entity crosshairPickEntity;

   @Inject(
      method = {"handleKeybinds"},
      at = {@At("HEAD")}
   )
   private void cl$piercingHandleKeybinds(CallbackInfo callbackInfo) {
      Minecraft minecraft = (Minecraft)(Object)this;
      if (minecraft.player != null && minecraft.level != null) {
         if (Modules.piercingEnabled()) {
            Modules.piercingHandleInput(minecraft);
         }
      }
   }
}
