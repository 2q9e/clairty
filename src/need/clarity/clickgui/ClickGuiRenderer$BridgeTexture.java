package need.clarity.clickgui;

import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.renderer.texture.AbstractTexture;

final class ClickGuiRenderer$BridgeTexture extends AbstractTexture {
   ClickGuiRenderer$BridgeTexture(GpuTexture texture, GpuTextureView textureView, GpuSampler sampler) {
      this.texture = texture;
      this.textureView = textureView;
      this.sampler = sampler;
   }

   public void close() {
   }
}
