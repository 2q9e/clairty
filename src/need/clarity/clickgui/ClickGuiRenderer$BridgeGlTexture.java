package need.clarity.clickgui;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.textures.TextureFormat;

final class ClickGuiRenderer$BridgeGlTexture extends GlTexture {
   ClickGuiRenderer$BridgeGlTexture(int textureId, int width, int height) {
      super(12, "clarity-clickgui-overlay", TextureFormat.RGBA8, width, height, 1, 1, textureId);
   }

   public void close() {
   }
}
