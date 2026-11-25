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
   private static float[] pos = new float[12288];
   private static int[] col = new int[4096];
   private static long[] keys = new long[1024];
   private final BufferSource vcp;
   private final RenderType type;
   private final VertexConsumer vc;
   private final Pose pose;
   private final Vec3 cam = ClarityRenderUtils.getCameraPos();
   private int n;

   ClarityRenderUtils$OrderedBatch(PoseStack poseStack, int renderLayerId) {
      this.vcp = ClarityRenderUtils.getVCP();
      this.type = ClarityRenderUtils.orderedType(renderLayerId);
      this.vc = this.vcp.getBuffer(this.type);
      this.pose = poseStack.last();
   }

   @Override
   public void quad(double[] pointA, double[] pointB, double[] pointC, double[] pointD, int colorA, int colorB, int colorC, int colorD) {
      if (this.n == keys.length) {
         keys = Arrays.copyOf(keys, this.n * 2);
         pos = Arrays.copyOf(pos, this.n * 24);
         col = Arrays.copyOf(col, this.n * 8);
      }

      int positionOffset = this.n * 12;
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

         float relativeX = (float)(vertexPosition[0] - this.cam.x);
         float relativeY = (float)(vertexPosition[1] - this.cam.y);
         float relativeZ = (float)(vertexPosition[2] - this.cam.z);
         pos[positionOffset + vertexIndex * 3] = relativeX;
         pos[positionOffset + vertexIndex * 3 + 1] = relativeY;
         pos[positionOffset + vertexIndex * 3 + 2] = relativeZ;
         relativeXSum += relativeX;
         relativeYSum += relativeY;
         relativeZSum += relativeZ;
      }

      double relativeCenterX = relativeXSum * 0.25;
      double relativeCenterY = relativeYSum * 0.25;
      double relativeCenterZ = relativeZSum * 0.25;
      int colorOffset = this.n * 4;
      col[colorOffset] = colorA;
      col[colorOffset + 1] = colorB;
      col[colorOffset + 2] = colorC;
      col[colorOffset + 3] = colorD;
      float cameraDistanceSquared = (float)(relativeCenterX * relativeCenterX + relativeCenterY * relativeCenterY + relativeCenterZ * relativeCenterZ);
      long[] sortKeys = keys;
      int sortKeyIndex = this.n;
      long sortKey = (long)Float.floatToIntBits(cameraDistanceSquared) << 32 | this.n;
      sortKeys[sortKeyIndex] = sortKey;
      int nextQuadCount = this.n + 1;
      this.n = nextQuadCount;
   }

   public void nextLayer() {
      if (this.n != 0) {
         int quadCount = this.n;
         Arrays.sort(keys, 0, quadCount);

         for (int sortedKeyIndex = this.n - 1; sortedKeyIndex >= 0; sortedKeyIndex += -1) {
            int quadIndex = (int)(keys[sortedKeyIndex] & 4294967295L);
            int positionOffset = quadIndex * 12;
            int colorOffset = quadIndex * 4;

            for (int vertexIndex = 0; vertexIndex < 4; vertexIndex++) {
               this.vc
                  .addVertex(this.pose, pos[positionOffset + vertexIndex * 3], pos[positionOffset + vertexIndex * 3 + 1], pos[positionOffset + vertexIndex * 3 + 2])
                  .setColor(ClarityRenderUtils.anim(col[colorOffset + vertexIndex]));
            }
         }

         this.n = 0;
      }
   }

   public void end() {
      this.nextLayer();
      this.vcp.endBatch(this.type);
   }
}
