package need.clarity.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.api.SkyApi;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.world.level.MoonPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({SkyRenderer.class})
public abstract class SkyShadersSkyRendererMixin {
   @Inject(
      method = {"renderSkyDisc(I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$skyDisc(int light, CallbackInfo callbackInfo) {
      if (SkyApi.tryRender(false)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderEndSky()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$endSky(CallbackInfo callbackInfo) {
      if (SkyApi.tryRender(true)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderDarkDisc()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$darkDisc(CallbackInfo callbackInfo) {
      if (SkyApi.isActiveThisFrame()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderSunriseAndSunset(Lcom/mojang/blaze3d/vertex/PoseStack;FI)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$sunrise(PoseStack poseStack, float partialTick, int sunriseColor, CallbackInfo callbackInfo) {
      if (SkyApi.isActiveThisFrame()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderSunMoonAndStars(Lcom/mojang/blaze3d/vertex/PoseStack;FFFLnet/minecraft/world/level/MoonPhase;FF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$sunMoonStars(
      PoseStack poseStack,
      float partialTick,
      float sunAngle,
      float moonAngle,
      MoonPhase moonPhase,
      float sunFade,
      float moonFade,
      CallbackInfo callbackInfo
   ) {
      if (SkyApi.isActiveThisFrame() && !SkyApi.keepSunMoon()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderStars(FLcom/mojang/blaze3d/vertex/PoseStack;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$stars(float starBrightness, PoseStack poseStack, CallbackInfo callbackInfo) {
      if (SkyApi.isActiveThisFrame()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderEndFlash(Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$endFlash(PoseStack poseStack, float red, float green, float blue, CallbackInfo callbackInfo) {
      if (SkyApi.isActiveThisFrame()) {
         callbackInfo.cancel();
      }
   }
}
