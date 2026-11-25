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
   private void clarity$customCrosshair(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
      if (RenderApi.crosshairRender(guiGraphics)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderConfusionOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noNausea(GuiGraphics guiGraphics, float partialTick, CallbackInfo callbackInfo) {
      if (Modules.noRenderNausea()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderPortalOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noPortal(GuiGraphics guiGraphics, float partialTick, CallbackInfo callbackInfo) {
      if (Modules.noRenderPortal()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderSpyglassOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noSpyglass(GuiGraphics guiGraphics, float partialTick, CallbackInfo callbackInfo) {
      if (Modules.noRenderSpyglass()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderScoreboardSidebar"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noScoreboard(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo callbackInfo) {
      if (Modules.noRenderScoreboard()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderVignette"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noVignette(GuiGraphics guiGraphics, Entity cameraEntity, CallbackInfo callbackInfo) {
      if (Modules.noRenderVignette()) {
         callbackInfo.cancel();
      }
   }
}
