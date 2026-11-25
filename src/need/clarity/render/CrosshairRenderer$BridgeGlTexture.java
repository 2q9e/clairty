package need.clarity.render;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.textures.TextureFormat;

final class CrosshairRenderer$BridgeGlTexture extends GlTexture {
   CrosshairRenderer$BridgeGlTexture(int var1, int var2) {
      super(12, "clarity-crosshair", TextureFormat.RGBA8, var2, var2, 1, 1, var1);
   }

   public void close() {
   }
}
