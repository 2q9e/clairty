package need.clarity.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import need.clarity.modules.visual.cosmetics.CosmeticSink;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;

public final class ClarityRenderUtils$CosmeticBatch implements CosmeticSink {
   private final BufferSource vcp;
   private final RenderType type;
   private final VertexConsumer vc;
   private final Pose pose;
   private final Vec3 cam = ClarityRenderUtils.getCameraPos();

   ClarityRenderUtils$CosmeticBatch(PoseStack poseStack, int wallMode) {
      this.vcp = ClarityRenderUtils.getVCP();
      RenderType renderType;
      if (wallMode == 2) {
         renderType = ClarityRenderUtils.wingChamsType();
      } else if (wallMode == 1) {
         renderType = ClarityRenderUtils.WINGS_WALLS;
      } else {
         renderType = ClarityRenderUtils.WINGS_OCCLUDED;
      }

      this.type = renderType;
      this.vc = this.vcp.getBuffer(this.type);
      this.pose = poseStack.last();
   }

   private void put(double[] position, int color) {
      this.vc
         .addVertex(this.pose, (float)(position[0] - this.cam.x), (float)(position[1] - this.cam.y), (float)(position[2] - this.cam.z))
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
      this.vcp.endBatch(this.type);
   }
}
