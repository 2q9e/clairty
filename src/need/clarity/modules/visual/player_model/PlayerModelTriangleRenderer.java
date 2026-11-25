package need.clarity.modules.visual.player_model;

import com.mojang.blaze3d.vertex.VertexConsumer;

public final class PlayerModelTriangleRenderer {
   private static final double[] transformScratch = new double[12];
   private static final int[] sortedPartIndicesScratch = new int[3];
   private static final double[] sortedPartDistancesScratch = new double[3];

   private PlayerModelTriangleRenderer() {
   }

   public static void render(VertexConsumer vertexConsumer, double[] worldTransform, double[] viewMatrixValues, double[][] partTransforms, float animationFactor) {
      byte farLegIndex;
      if (distanceSquaredFromCamera(worldTransform, PlayerModelGeometry.RIGHT_LEG_PART_INDEX)
         >= distanceSquaredFromCamera(worldTransform, PlayerModelGeometry.LEFT_LEG_PART_INDEX)) {
         farLegIndex = PlayerModelGeometry.RIGHT_LEG_PART_INDEX;
      } else {
         farLegIndex = PlayerModelGeometry.LEFT_LEG_PART_INDEX;
      }

      renderPart(vertexConsumer, worldTransform, viewMatrixValues, partTransforms, farLegIndex, animationFactor);
      byte nearLegIndex;
      if (farLegIndex == PlayerModelGeometry.RIGHT_LEG_PART_INDEX) {
         nearLegIndex = PlayerModelGeometry.LEFT_LEG_PART_INDEX;
      } else {
         nearLegIndex = PlayerModelGeometry.RIGHT_LEG_PART_INDEX;
      }

      renderPart(vertexConsumer, worldTransform, viewMatrixValues, partTransforms, nearLegIndex, animationFactor);
      int[] sortedPartIndices = sortedPartIndicesScratch;
      double[] sortedPartDistances = sortedPartDistancesScratch;
      sortedPartIndices[0] = PlayerModelGeometry.BODY_PART_INDEX;
      sortedPartIndices[1] = PlayerModelGeometry.RIGHT_ARM_PART_INDEX;
      sortedPartIndices[2] = PlayerModelGeometry.LEFT_ARM_PART_INDEX;

      for (int partOrderIndex = 0; partOrderIndex < 3; partOrderIndex++) {
         sortedPartDistances[partOrderIndex] = distanceSquaredFromCamera(worldTransform, sortedPartIndices[partOrderIndex]);
      }

      for (byte sortIndex = 1; sortIndex < 3; sortIndex += 1) {
         int partIndexToInsert = sortedPartIndices[sortIndex];
         double partDistanceToInsert = sortedPartDistances[sortIndex];

         int insertionIndex;
         for (insertionIndex = sortIndex - 1; insertionIndex >= 0 && sortedPartDistances[insertionIndex] < partDistanceToInsert; insertionIndex += -1) {
            sortedPartIndices[insertionIndex + 1] = sortedPartIndices[insertionIndex];
            sortedPartDistances[insertionIndex + 1] = sortedPartDistances[insertionIndex];
         }

         sortedPartIndices[insertionIndex + 1] = partIndexToInsert;
         sortedPartDistances[insertionIndex + 1] = partDistanceToInsert;
      }

      for (byte renderOrderIndex = 0; renderOrderIndex < 3; renderOrderIndex += 1) {
         renderPart(vertexConsumer, worldTransform, viewMatrixValues, partTransforms, sortedPartIndices[renderOrderIndex], animationFactor);
      }

      renderPart(vertexConsumer, worldTransform, viewMatrixValues, partTransforms, PlayerModelGeometry.HEAD_PART_INDEX, animationFactor);
      if (isHeadVisible(worldTransform, partTransforms[PlayerModelGeometry.HEAD_PART_INDEX])) {
         AffineMatrix3x4.multiply(worldTransform, partTransforms[PlayerModelGeometry.HEAD_PART_INDEX], transformScratch);
         AffineMatrix3x4.multiply(viewMatrixValues, transformScratch, transformScratch);
         PlayerModelGeometry.faceMesh().render(vertexConsumer, transformScratch, animationFactor);
      }
   }

   private static void renderPart(VertexConsumer vertexConsumer, double[] worldTransform, double[] viewMatrixValues, double[][] partTransforms, int partIndex, float animationFactor) {
      AffineMatrix3x4.multiply(worldTransform, partTransforms[partIndex], transformScratch);
      AffineMatrix3x4.multiply(viewMatrixValues, transformScratch, transformScratch);
      PlayerModelGeometry.meshForPart(partIndex).render(vertexConsumer, transformScratch, animationFactor);
   }

   private static double distanceSquaredFromCamera(double[] worldTransform, int partIndex) {
      double[] partAnchorPosition = PlayerModelGeometry.PART_ANCHOR_POSITIONS[partIndex];
      double worldX = AffineMatrix3x4.transformX(worldTransform, partAnchorPosition[0], partAnchorPosition[1], partAnchorPosition[2]);
      double worldY = AffineMatrix3x4.transformY(worldTransform, partAnchorPosition[0], partAnchorPosition[1], partAnchorPosition[2]);
      double worldZ = AffineMatrix3x4.transformZ(worldTransform, partAnchorPosition[0], partAnchorPosition[1], partAnchorPosition[2]);
      return worldX * worldX + worldY * worldY + worldZ * worldZ;
   }

   private static boolean isHeadVisible(double[] worldTransform, double[] headTransform) {
      AffineMatrix3x4.multiply(worldTransform, headTransform, transformScratch);
      double headBasisLengthSquared = transformScratch[0] * transformScratch[0] + transformScratch[4] * transformScratch[4] + transformScratch[8] * transformScratch[8];
      if (headBasisLengthSquared < 1.0E-12) {
         return true;
      } else {
         boolean isHeadVisible;
         if (-(transformScratch[2] * transformScratch[3] + transformScratch[6] * transformScratch[7] + transformScratch[10] * transformScratch[11]) / headBasisLengthSquared >= 0.3) {
            isHeadVisible = true;
         } else {
            isHeadVisible = false;
         }

         return isHeadVisible;
      }
   }
}
