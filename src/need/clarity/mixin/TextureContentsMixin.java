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
   private static void cl$themeRecolor(ResourceManager var0, Identifier var1, CallbackInfoReturnable<TextureContents> var2) {
      try {
         TextureContents var3 = (TextureContents)var2.getReturnValue();
         if (var3 != null && var1 != null && Modules.themeTexturesShouldRecolor(var1.getPath())) {
            Modules.themeTexturesRecolor(var3.image());
         }
      } catch (Throwable var4) {
      }
   }
}
