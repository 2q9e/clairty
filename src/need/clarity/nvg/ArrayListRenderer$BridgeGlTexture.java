package need.clarity.nvg;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.textures.TextureFormat;

final class ArrayListRenderer$BridgeGlTexture extends GlTexture {
   ArrayListRenderer$BridgeGlTexture(int var1, int var2, int var3) {
      super(12, "clarity-arraylist-overlay", TextureFormat.RGBA8, var2, var3, 1, 1, var1);
   }

   public void close() {
   }
}
