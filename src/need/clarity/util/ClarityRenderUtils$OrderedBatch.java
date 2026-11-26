package need.clarity.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.Arrays;
import need.clarity.modules.visual.cosmetics.CosmeticSink;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;

public final class ClarityRenderUtils$OrderedBatch implements CosmeticSink {
   private static float[] positionBuffer = new float[12288];
   private static int[] colorBuffer = new int[4096];
   private static long[] sortKeyBuffer = new long[1024];
   private final BufferSource bufferSource;
   private final RenderType type;
   private final VertexConsumer vertexConsumer;
   private final Pose pose;
   private final Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
   private int quadCount;

   ClarityRenderUtils$OrderedBatch(PoseStack poseStack, int renderLayerId) {
      this.bufferSource = ClarityRenderUtils.getVCP();
      this.type = ClarityRenderUtils.orderedType(renderLayerId);
      this.vertexConsumer = this.bufferSource.getBuffer(this.type);
      this.pose = poseStack.last();
   }

   @Override
   public void quad(double[] pointA, double[] pointB, double[] pointC, double[] pointD, int colorA, int colorB, int colorC, int colorD) {
      if (this.quadCount == sortKeyBuffer.length) {
         sortKeyBuffer = Arrays.copyOf(sortKeyBuffer, this.quadCount * 2);
         positionBuffer = Arrays.copyOf(positionBuffer, this.quadCount * 24);
         colorBuffer = Arrays.copyOf(colorBuffer, this.quadCount * 8);
      }

      int positionOffset = this.quadCount * 12;
      double relativeXSum = 0.0;
      double relativeYSum = 0.0;
      double relativeZSum = 0.0;

      for (int vertexIndex = 0; vertexIndex < 4; vertexIndex++) {
         double[] vertexPosition;
         if (vertexIndex == 0) {
            vertexPosition = pointA;
         } else if (vertexIndex == 1) {
            vertexPosition = pointB;
         } else if (vertexIndex == 2) {
            vertexPosition = pointC;
         } else {
            vertexPosition = pointD;
         }

         float relativeX = (float)(vertexPosition[0] - this.cameraPosition.x);
         float relativeY = (float)(vertexPosition[1] - this.cameraPosition.y);
         float relativeZ = (float)(vertexPosition[2] - this.cameraPosition.z);
         positionBuffer[positionOffset + vertexIndex * 3] = relativeX;
         positionBuffer[positionOffset + vertexIndex * 3 + 1] = relativeY;
         positionBuffer[positionOffset + vertexIndex * 3 + 2] = relativeZ;
         relativeXSum += relativeX;
         relativeYSum += relativeY;
         relativeZSum += relativeZ;
      }

      double relativeCenterX = relativeXSum * 0.25;
      double relativeCenterY = relativeYSum * 0.25;
      double relativeCenterZ = relativeZSum * 0.25;
      int colorOffset = this.quadCount * 4;
      colorBuffer[colorOffset] = colorA;
      colorBuffer[colorOffset + 1] = colorB;
      colorBuffer[colorOffset + 2] = colorC;
      colorBuffer[colorOffset + 3] = colorD;
      float cameraDistanceSquared = (float)(relativeCenterX * relativeCenterX + relativeCenterY * relativeCenterY + relativeCenterZ * relativeCenterZ);
      long[] sortKeys = sortKeyBuffer;
      int sortKeyIndex = this.quadCount;
      long sortKey = (long)Float.floatToIntBits(cameraDistanceSquared) << 32 | this.quadCount;
      sortKeys[sortKeyIndex] = sortKey;
      int nextQuadCount = this.quadCount + 1;
      this.quadCount = nextQuadCount;
   }

   public void nextLayer() {
      if (this.quadCount != 0) {
         int quadCount = this.quadCount;
         Arrays.sort(sortKeyBuffer, 0, quadCount);

         for (int sortedKeyIndex = this.quadCount - 1; sortedKeyIndex >= 0; sortedKeyIndex += -1) {
            int quadIndex = (int)(sortKeyBuffer[sortedKeyIndex] & 4294967295L);
            int positionOffset = quadIndex * 12;
            int colorOffset = quadIndex * 4;

            for (int vertexIndex = 0; vertexIndex < 4; vertexIndex++) {
               this.vertexConsumer
                  .addVertex(this.pose, positionBuffer[positionOffset + vertexIndex * 3], positionBuffer[positionOffset + vertexIndex * 3 + 1], positionBuffer[positionOffset + vertexIndex * 3 + 2])
                  .setColor(ClarityRenderUtils.anim(colorBuffer[colorOffset + vertexIndex]));
            }
         }

         this.quadCount = 0;
      }
   }

   public void end() {
      this.nextLayer();
      this.bufferSource.endBatch(this.type);
   }
}
