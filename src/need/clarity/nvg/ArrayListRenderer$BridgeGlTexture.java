package need.clarity.nvg;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.textures.TextureFormat;

final class ArrayListRenderer$BridgeGlTexture extends GlTexture {
   ArrayListRenderer$BridgeGlTexture(int textureId, int width, int height) {
      super(12, "clarity-arraylist-overlay", TextureFormat.RGBA8, width, height, 1, 1, textureId);
   }

   public void close() {
   }
}
