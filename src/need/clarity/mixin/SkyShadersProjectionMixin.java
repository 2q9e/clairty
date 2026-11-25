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
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft != null && minecraft.gameRenderer != null ? ((GameRendererSkyAccessor)minecraft.gameRenderer).clarity$getLevelProjectionMatrixBuffer() == (Object)this : false;
   }

   @Inject(
      method = {"getBuffer(Lorg/joml/Matrix4f;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"},
      at = {@At("HEAD")}
   )
   private void clarity$captureMatrix(Matrix4f projectionMatrix, CallbackInfoReturnable<GpuBufferSlice> callbackInfo) {
      if (projectionMatrix != null && this.clarity$isLevelBuffer()) {
         SkyApi.captureProjection(projectionMatrix);
      }
   }

}
