package need.clarity.render;

import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.renderer.texture.AbstractTexture;

final class CrosshairRenderer$BridgeTexture extends AbstractTexture {
   CrosshairRenderer$BridgeTexture(GpuTexture var1, GpuTextureView var2, GpuSampler var3) {
      this.texture = var1;
      this.textureView = var2;
      this.sampler = var3;
   }

   public void close() {
   }
}
