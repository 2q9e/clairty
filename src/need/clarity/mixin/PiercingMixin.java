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
   private void cl$piercingHandleKeybinds(CallbackInfo var1) {
      Minecraft var2 = (Minecraft)(Object)this;
      if (var2.player != null && var2.level != null) {
         if (Modules.piercingEnabled()) {
            Modules.piercingHandleInput(var2);
         }
      }
   }
}
