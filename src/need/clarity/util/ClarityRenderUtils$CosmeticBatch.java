package need.clarity.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import need.clarity.modules.visual.cosmetics.CosmeticSink;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;

public final class ClarityRenderUtils$CosmeticBatch implements CosmeticSink {
   private final BufferSource bufferSource;
   private final RenderType renderType;
   private final VertexConsumer vertexConsumer;
   private final Pose pose;
   private final Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();

   ClarityRenderUtils$CosmeticBatch(PoseStack poseStack, int wallMode) {
      this.bufferSource = ClarityRenderUtils.getVCP();
      RenderType renderType;
      if (wallMode == 2) {
         renderType = ClarityRenderUtils.wingChamsType();
      } else if (wallMode == 1) {
         renderType = ClarityRenderUtils.WINGS_WALLS;
      } else {
         renderType = ClarityRenderUtils.WINGS_OCCLUDED;
      }

      this.renderType = renderType;
      this.vertexConsumer = this.bufferSource.getBuffer(this.renderType);
      this.pose = poseStack.last();
   }

   private void put(double[] position, int color) {
      this.vertexConsumer
         .addVertex(
            this.pose,
            (float)(position[0] - this.cameraPosition.x),
            (float)(position[1] - this.cameraPosition.y),
            (float)(position[2] - this.cameraPosition.z)
         )
         .setColor(ClarityRenderUtils.anim(color));
   }

   @Override
   public void quad(double[] firstVertex, double[] secondVertex, double[] thirdVertex, double[] fourthVertex, int firstColor, int secondColor, int thirdColor, int fourthColor) {
      this.put(firstVertex, firstColor);
      this.put(secondVertex, secondColor);
      this.put(thirdVertex, thirdColor);
      this.put(fourthVertex, fourthColor);
   }

   public void end() {
      this.bufferSource.endBatch(this.renderType);
   }
}
