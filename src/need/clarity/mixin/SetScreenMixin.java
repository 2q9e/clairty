package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ChestMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public class SetScreenMixin {
   @Shadow
   public Screen screen;
   @Shadow
   public MouseHandler mouseHandler;

   @Inject(
      method = {"setScreen"},
      at = {@At("RETURN")}
   )
   private void cl$suppressChestScreenAfterOpen(Screen var1, CallbackInfo var2) {
      if (var1 instanceof AbstractContainerScreen var3) {
         if (var3.getMenu() instanceof ChestMenu) {
            if (Modules.chestStealerTryCapture()) {
               this.screen = null;
               this.mouseHandler.grabMouse();
            }
         }
      }
   }
}
