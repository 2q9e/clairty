package need.clarity.render;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.textures.TextureFormat;

final class CrosshairRenderer$BridgeGlTexture extends GlTexture {
   CrosshairRenderer$BridgeGlTexture(int textureId, int textureSize) {
      super(12, "clarity-crosshair", TextureFormat.RGBA8, textureSize, textureSize, 1, 1, textureId);
   }

   public void close() {
   }
}
