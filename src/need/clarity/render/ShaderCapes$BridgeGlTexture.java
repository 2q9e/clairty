package need.clarity.render;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.textures.TextureFormat;

final class ShaderCapes$BridgeGlTexture extends GlTexture {
   ShaderCapes$BridgeGlTexture(int textureId) {
      super(12, "clarity-shader-cape", TextureFormat.RGBA8, 512, 256, 1, 1, textureId);
   }

   public void close() {
   }
}
