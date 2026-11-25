package need.clarity.mixin;

import need.clarity.api.Modules;
import need.clarity.api.RenderApi;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Gui.class})
public class GuiMixin {
   @Inject(
      method = {"renderCrosshair"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$customCrosshair(GuiGraphics var1, DeltaTracker var2, CallbackInfo var3) {
      if (RenderApi.crosshairRender(var1)) {
         var3.cancel();
      }
   }

   @Inject(
      method = {"renderConfusionOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noNausea(GuiGraphics var1, float var2, CallbackInfo var3) {
      if (Modules.noRenderNausea()) {
         var3.cancel();
      }
   }

   @Inject(
      method = {"renderPortalOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noPortal(GuiGraphics var1, float var2, CallbackInfo var3) {
      if (Modules.noRenderPortal()) {
         var3.cancel();
      }
   }

   @Inject(
      method = {"renderSpyglassOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noSpyglass(GuiGraphics var1, float var2, CallbackInfo var3) {
      if (Modules.noRenderSpyglass()) {
         var3.cancel();
      }
   }

   @Inject(
      method = {"renderScoreboardSidebar"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noScoreboard(GuiGraphics var1, DeltaTracker var2, CallbackInfo var3) {
      if (Modules.noRenderScoreboard()) {
         var3.cancel();
      }
   }

   @Inject(
      method = {"renderVignette"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noVignette(GuiGraphics var1, Entity var2, CallbackInfo var3) {
      if (Modules.noRenderVignette()) {
         var3.cancel();
      }
   }
}
