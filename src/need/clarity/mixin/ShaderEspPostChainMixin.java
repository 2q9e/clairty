package need.clarity.mixin;

import java.util.Set;
import need.clarity.api.RenderApi;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostChainConfig;
import net.minecraft.client.renderer.CachedOrthoProjectionMatrixBuffer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PostChain.class})
public abstract class ShaderEspPostChainMixin {
   @Inject(
      method = {"load(Lnet/minecraft/client/renderer/PostChainConfig;Lnet/minecraft/client/renderer/texture/TextureManager;Ljava/util/Set;Lnet/minecraft/resources/Identifier;Lnet/minecraft/client/renderer/CachedOrthoProjectionMatrixBuffer;)Lnet/minecraft/client/renderer/PostChain;"},
      at = {@At("RETURN")}
   )
   private static void clarity$shaderEspRememberOutlineChain(
      PostChainConfig var0,
      TextureManager var1,
      Set<?> var2,
      Identifier var3,
      CachedOrthoProjectionMatrixBuffer var4,
      CallbackInfoReturnable<PostChain> var6
   ) {
      PostChain var7 = (PostChain)var6.getReturnValue();
      if (var7 != null && var3 != null && "entity_outline".equals(var3.getPath())) {
         RenderApi.shaderEspRegisterOutlinePasses(((PostChainAccessor)var7).clarity$getPasses());
      }
   }
}
