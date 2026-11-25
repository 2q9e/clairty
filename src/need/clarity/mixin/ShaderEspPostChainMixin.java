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
      PostChainConfig config,
      TextureManager textureManager,
      Set<?> externalTargets,
      Identifier chainId,
      CachedOrthoProjectionMatrixBuffer projectionBuffer,
      CallbackInfoReturnable<PostChain> callbackInfo
   ) {
      PostChain postChain = (PostChain)callbackInfo.getReturnValue();
      if (postChain != null && chainId != null && "entity_outline".equals(chainId.getPath())) {
         RenderApi.shaderEspRegisterOutlinePasses(((PostChainAccessor)postChain).clarity$getPasses());
      }
   }
}
