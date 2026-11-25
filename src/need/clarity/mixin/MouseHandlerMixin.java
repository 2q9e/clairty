package need.clarity.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import need.clarity.api.FreecamApi;
import need.clarity.api.Modules;
import need.clarity.keybind.KeybindHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MouseHandler.class})
public class MouseHandlerMixin {
   @WrapOperation(
      method = {"turnPlayer(D)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"
      )}
   )
   private void clarity$freecamRedirectTurn(LocalPlayer player, double yawDelta, double pitchDelta, Operation<Void> originalTurn) {
      if (!FreecamApi.isActive()) {
         originalTurn.call(new Object[]{player, yawDelta, pitchDelta});
      } else {
         FreecamApi.setCameraYaw(Mth.wrapDegrees(FreecamApi.getCameraYaw() + (float)(yawDelta * 0.15)));
         FreecamApi.setCameraPitch(Mth.clamp(FreecamApi.getCameraPitch() + (float)(pitchDelta * 0.15), -90.0F, 90.0F));
      }
   }

   @Inject(
      method = {"onScroll"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$zoomScroll(long windowHandle, double horizontalScroll, double verticalScroll, CallbackInfo callbackInfo) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null) {
         if (Modules.hudLayoutIsEditing() && minecraft.screen == null) {
            callbackInfo.cancel();
         } else if (minecraft.screen == null) {
            if (Modules.zoomActive() && verticalScroll != 0.0) {
               Modules.zoomScroll(verticalScroll);
            }
         }
      }
   }

   @Inject(
      method = {"onButton"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onMouseButton(long windowHandle, MouseButtonInfo buttonInfo, int action, CallbackInfo callbackInfo) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         int button = buttonInfo.button();
         if (Modules.hudLayoutIsEditing()) {
            if (minecraft.screen == null) {
               Modules.hudLayoutOnMouseButton(button, action);
               callbackInfo.cancel();
               return;
            }

            Modules.hudLayoutExitNoGrab();
         }

         if (minecraft.screen == null) {
            if (action == 1) {
               KeybindHandler.onMouseEvent(button, true);
            } else if (action == 0) {
               KeybindHandler.onMouseEvent(button, false);
            }
         }
      }
   }
}
