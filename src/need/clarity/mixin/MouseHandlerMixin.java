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
   private void clarity$freecamRedirectTurn(LocalPlayer var1, double var2, double var4, Operation<Void> var6) {
      if (!FreecamApi.isActive()) {
         var6.call(new Object[]{var1, var2, var4});
      } else {
         FreecamApi.setCameraYaw(Mth.wrapDegrees(FreecamApi.getCameraYaw() + (float)(var2 * 0.15)));
         FreecamApi.setCameraPitch(Mth.clamp(FreecamApi.getCameraPitch() + (float)(var4 * 0.15), -90.0F, 90.0F));
      }
   }

   @Inject(
      method = {"onScroll"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$zoomScroll(long var1, double var3, double var5, CallbackInfo var7) {
      Minecraft var8 = Minecraft.getInstance();
      if (var8 != null) {
         if (Modules.hudLayoutIsEditing() && var8.screen == null) {
            var7.cancel();
         } else if (var8.screen == null) {
            if (Modules.zoomActive() && var5 != 0.0) {
               Modules.zoomScroll(var5);
            }
         }
      }
   }

   @Inject(
      method = {"onButton"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onMouseButton(long var1, MouseButtonInfo var3, int var4, CallbackInfo var5) {
      Minecraft var6 = Minecraft.getInstance();
      if (var6.player != null) {
         int var7 = var3.button();
         if (Modules.hudLayoutIsEditing()) {
            if (var6.screen == null) {
               Modules.hudLayoutOnMouseButton(var7, var4);
               var5.cancel();
               return;
            }

            Modules.hudLayoutExitNoGrab();
         }

         if (var6.screen == null) {
            if (var4 == 1) {
               KeybindHandler.onMouseEvent(var7, true);
            } else if (var4 == 0) {
               KeybindHandler.onMouseEvent(var7, false);
            }
         }
      }
   }
}
