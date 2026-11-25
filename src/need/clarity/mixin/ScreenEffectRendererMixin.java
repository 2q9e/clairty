package need.clarity.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.api.Modules;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ScreenEffectRenderer.class})
public class ScreenEffectRendererMixin {
   @Inject(
      method = {"renderFire"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void clarity$noFire(PoseStack var0, MultiBufferSource var1, TextureAtlasSprite var2, CallbackInfo var3) {
      if (Modules.noRenderFire()) {
         var3.cancel();
      }
   }

   @Inject(
      method = {"renderItemActivationAnimation"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$noTotemAnimation(PoseStack var1, float var2, SubmitNodeCollector var3, CallbackInfo var4) {
      if (Modules.noRenderTotem()) {
         var4.cancel();
      }
   }
}
