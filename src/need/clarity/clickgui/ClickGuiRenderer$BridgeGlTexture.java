package need.clarity.clickgui;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.textures.TextureFormat;

final class ClickGuiRenderer$BridgeGlTexture extends GlTexture {
   ClickGuiRenderer$BridgeGlTexture(int var1, int var2, int var3) {
      super(12, "clarity-clickgui-overlay", TextureFormat.RGBA8, var2, var3, 1, 1, var1);
   }

   public void close() {
   }
}
