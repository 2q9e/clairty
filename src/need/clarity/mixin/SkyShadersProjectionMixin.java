package need.clarity.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import need.clarity.api.SkyApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PerspectiveProjectionMatrixBuffer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PerspectiveProjectionMatrixBuffer.class})
public abstract class SkyShadersProjectionMixin {
   private boolean clarity$isLevelBuffer() {
      Minecraft var1 = Minecraft.getInstance();
      return var1 != null && var1.gameRenderer != null ? ((GameRendererSkyAccessor)var1.gameRenderer).clarity$getLevelProjectionMatrixBuffer() == (Object)this : false;
   }

   @Inject(
      method = {"getBuffer(Lorg/joml/Matrix4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"},
      at = {@At("HEAD")}
   )
   private void clarity$captureMatrix(Matrix4f var1, CallbackInfoReturnable<GpuBufferSlice> var2) {
      if (var1 != null && this.clarity$isLevelBuffer()) {
         SkyApi.captureProjection(var1);
      }
   }

}
