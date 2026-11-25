package need.clarity.mixin;

import need.clarity.api.Modules;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({TextureContents.class})
public class TextureContentsMixin {
   @Inject(
      method = {"load"},
      at = {@At("RETURN")}
   )
   private static void cl$themeRecolor(ResourceManager resourceManager, Identifier textureId, CallbackInfoReturnable<TextureContents> callbackInfo) {
      try {
         TextureContents textureContents = (TextureContents)callbackInfo.getReturnValue();
         if (textureContents != null && textureId != null && Modules.themeTexturesShouldRecolor(textureId.getPath())) {
            Modules.themeTexturesRecolor(textureContents.image());
         }
      } catch (Throwable ignored) {
      }
   }
}
