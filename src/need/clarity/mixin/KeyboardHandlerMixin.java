package need.clarity.mixin;

import need.clarity.api.Modules;
import need.clarity.keybind.KeybindHandler;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({KeyboardHandler.class})
public class KeyboardHandlerMixin {
   @Inject(
      method = {"keyPress"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onKeyPress(long var1, int var3, KeyEvent var4, CallbackInfo var5) {
      Minecraft var6 = Minecraft.getInstance();
      if (var6.player != null) {
         int var7 = var4.key();
         if (var3 == 0 && (var6.screen != null || Modules.hudLayoutIsEditing())) {
            KeybindHandler.onKeyEvent(var7, false);
         }

         if (Modules.hudLayoutIsEditing()) {
            if (var6.screen == null) {
               if (var3 == 1 && (var7 == 345 || var7 == 256)) {
                  Modules.hudLayoutExit();
               }

               var5.cancel();
               return;
            }

            Modules.hudLayoutExitNoGrab();
         }

         if (var6.screen == null) {
            if (var3 == 1 && var7 == 345) {
               Modules.hudLayoutEnter();
               if (Modules.hudLayoutIsEditing()) {
                  var5.cancel();
                  return;
               }
            }

            if (var3 == 1) {
               KeybindHandler.onKeyEvent(var7, true);
            } else if (var3 == 0) {
               KeybindHandler.onKeyEvent(var7, false);
            }
         }
      }
   }
}
