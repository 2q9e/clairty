package need.clarity.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.WorldRenderEvent;
import need.clarity.api.OvertickApi;
import need.clarity.api.RenderApi;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.LevelRenderState;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LevelRenderer.class})
public class LevelRendererMixin {
   @Inject(
      method = {"renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V"},
      at = {@At("RETURN")}
   )
   private void clarity$onRenderReturn(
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
      PoseStack poseStack = new PoseStack();
      poseStack.mulPose(viewMatrix);
      float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
      WorldRenderEvent.fire(poseStack, partialTick);
      RenderApi.motionBlurApply();
   }

   @Inject(
      method = {"extractVisibleEntities(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/culling/Frustum;Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/client/renderer/state/LevelRenderState;)V"},
      at = {@At("TAIL")}
   )
   private void clarity$overtickGhostEntities(
      Camera camera,
      Frustum frustum,
      DeltaTracker deltaTracker,
      LevelRenderState renderState,
      CallbackInfo callbackInfo
   ) {
      try {
         OvertickApi.addGhostRenderStates(renderState, deltaTracker.getGameTimeDeltaPartialTick(false));
      } catch (Throwable ignored) {
      }
   }
}
