package need.clarity.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import need.clarity.api.SkyApi;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LevelRenderer.class})
public abstract class SkyShadersLevelRendererMixin {
   @Inject(
      method = {"renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V"},
      at = {@At("HEAD")}
   )
   private void clarity$skyBeginFrame(
      GraphicsResourceAllocator resourceAllocator,
      DeltaTracker deltaTracker,
      boolean renderFlag,
      Camera camera,
      Matrix4f viewMatrix,
      Matrix4f projectionMatrix,
      Matrix4f cullingProjectionMatrix,
      GpuBufferSlice fogBuffer,
      Vector4f fogColor,
      boolean renderBlockOutline,
      CallbackInfo ci
   ) {
      SkyApi.beginFrame(viewMatrix, camera);
   }

   @Inject(
      method = {"addCloudsPass"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clarity$hideClouds(CallbackInfo callbackInfo) {
      if (SkyApi.hideClouds()) {
         callbackInfo.cancel();
      }
   }
}
