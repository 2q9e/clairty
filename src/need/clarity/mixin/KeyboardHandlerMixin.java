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
   private void onKeyPress(long window, int action, KeyEvent keyEvent, CallbackInfo callbackInfo) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         int keyCode = keyEvent.key();
         if (action == 0 && (minecraft.screen != null || Modules.hudLayoutIsEditing())) {
            KeybindHandler.onKeyEvent(keyCode, false);
         }

         if (Modules.hudLayoutIsEditing()) {
            if (minecraft.screen == null) {
               if (action == 1 && (keyCode == 345 || keyCode == 256)) {
                  Modules.hudLayoutExit();
               }

               callbackInfo.cancel();
               return;
            }

            Modules.hudLayoutExitNoGrab();
         }

         if (minecraft.screen == null) {
            if (action == 1 && keyCode == 345) {
               Modules.hudLayoutEnter();
               if (Modules.hudLayoutIsEditing()) {
                  callbackInfo.cancel();
                  return;
               }
            }

            if (action == 1) {
               KeybindHandler.onKeyEvent(keyCode, true);
            } else if (action == 0) {
               KeybindHandler.onKeyEvent(keyCode, false);
            }
         }
      }
   }
}
