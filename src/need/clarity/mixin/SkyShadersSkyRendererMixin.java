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
   private void clarity$skyDisc(int var1, CallbackInfo var2) {
      if (SkyApi.tryRender(false)) {
         var2.cancel();
      }
   }

   @Inject(
      method = {"renderEndSky()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$endSky(CallbackInfo var1) {
      if (SkyApi.tryRender(true)) {
         var1.cancel();
      }
   }

   @Inject(
      method = {"renderDarkDisc()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$darkDisc(CallbackInfo var1) {
      if (SkyApi.isActiveThisFrame()) {
         var1.cancel();
      }
   }

   @Inject(
      method = {"renderSunriseAndSunset(Lcom/mojang/blaze3d/vertex/PoseStack;FI)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$sunrise(PoseStack var1, float var2, int var3, CallbackInfo var4) {
      if (SkyApi.isActiveThisFrame()) {
         var4.cancel();
      }
   }

   @Inject(
      method = {"renderSunMoonAndStars(Lcom/mojang/blaze3d/vertex/PoseStack;FFFLnet/minecraft/world/level/MoonPhase;FF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$sunMoonStars(PoseStack var1, float var2, float var3, float var4, MoonPhase var5, float var6, float var7, CallbackInfo var8) {
      if (SkyApi.isActiveThisFrame() && !SkyApi.keepSunMoon()) {
         var8.cancel();
      }
   }

   @Inject(
      method = {"renderStars(FLcom/mojang/blaze3d/vertex/PoseStack;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$stars(float var1, PoseStack var2, CallbackInfo var3) {
      if (SkyApi.isActiveThisFrame()) {
         var3.cancel();
      }
   }

   @Inject(
      method = {"renderEndFlash(Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$endFlash(PoseStack var1, float var2, float var3, float var4, CallbackInfo var5) {
      if (SkyApi.isActiveThisFrame()) {
         var5.cancel();
      }
   }
}
