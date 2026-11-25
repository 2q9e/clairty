package need.clarity.mixin;

import need.clarity.api.RenderApi;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Gui.class})
public class ArrayListRenderMixin {
   @Inject(
      method = {"render"},
      at = {@At("TAIL")}
   )
   private void clarity$arrayListOverlay(GuiGraphics var1, DeltaTracker var2, CallbackInfo var3) {
      Minecraft var4 = Minecraft.getInstance();
      if (var4 != null) {
         RenderApi.arrayListRender(
            var1, var4.getWindow().getGuiScaledWidth(), var4.getWindow().getGuiScaledHeight(), var4.getWindow().getWidth(), var4.getWindow().getHeight()
         );
      }
   }
}
