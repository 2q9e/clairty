package need.clarity.modules.visual.player_model;

import com.mojang.blaze3d.vertex.VertexConsumer;

public final class PlayerModelTriangleRenderer {
   private static final double[] a = new double[12];
   private static final int[] b = new int[3];
   private static final double[] c = new double[3];

   private PlayerModelTriangleRenderer() {
   }

   public static void a(VertexConsumer vertexConsumer, double[] worldTransform, double[] viewMatrixValues, double[][] partTransforms, float animationFactor) {
      byte farLegIndex;
      if (a(worldTransform, 4) >= a(worldTransform, 5)) {
         farLegIndex = 4;
      } else {
         farLegIndex = 5;
      }

      a(vertexConsumer, worldTransform, viewMatrixValues, partTransforms, farLegIndex, animationFactor);
      byte nearLegIndex;
      if (farLegIndex == 4) {
         nearLegIndex = 5;
      } else {
         nearLegIndex = 4;
      }

      a(vertexConsumer, worldTransform, viewMatrixValues, partTransforms, nearLegIndex, animationFactor);
      int[] sortedPartIndices = b;
      double[] sortedPartDistances = c;
      sortedPartIndices[0] = 0;
      sortedPartIndices[1] = 2;
      sortedPartIndices[2] = 3;

      for (int partOrderIndex = 0; partOrderIndex < 3; partOrderIndex++) {
         sortedPartDistances[partOrderIndex] = a(worldTransform, sortedPartIndices[partOrderIndex]);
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
         a(vertexConsumer, worldTransform, viewMatrixValues, partTransforms, sortedPartIndices[renderOrderIndex], animationFactor);
      }

      a(vertexConsumer, worldTransform, viewMatrixValues, partTransforms, 1, animationFactor);
      if (a(worldTransform, partTransforms[1])) {
         need.clarity.modules.visual.player_model.AffineMatrix3x4.a(worldTransform, partTransforms[1], a);
         need.clarity.modules.visual.player_model.AffineMatrix3x4.a(viewMatrixValues, a, a);
         need.clarity.modules.visual.player_model.PlayerModelGeometry.b().a(vertexConsumer, a, animationFactor);
      }
   }

   private static void a(VertexConsumer vertexConsumer, double[] worldTransform, double[] viewMatrixValues, double[][] partTransforms, int partIndex, float animationFactor) {
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(worldTransform, partTransforms[partIndex], a);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(viewMatrixValues, a, a);
      need.clarity.modules.visual.player_model.PlayerModelGeometry.a(partIndex).a(vertexConsumer, a, animationFactor);
   }

   private static double a(double[] worldTransform, int partIndex) {
      double[] partAnchorPosition = need.clarity.modules.visual.player_model.PlayerModelGeometry.j[partIndex];
      double worldX = need.clarity.modules.visual.player_model.AffineMatrix3x4.c(worldTransform, partAnchorPosition[0], partAnchorPosition[1], partAnchorPosition[2]);
      double worldY = need.clarity.modules.visual.player_model.AffineMatrix3x4.d(worldTransform, partAnchorPosition[0], partAnchorPosition[1], partAnchorPosition[2]);
      double worldZ = need.clarity.modules.visual.player_model.AffineMatrix3x4.e(worldTransform, partAnchorPosition[0], partAnchorPosition[1], partAnchorPosition[2]);
      return worldX * worldX + worldY * worldY + worldZ * worldZ;
   }

   private static boolean a(double[] worldTransform, double[] headTransform) {
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(worldTransform, headTransform, a);
      double headBasisLengthSquared = a[0] * a[0] + a[4] * a[4] + a[8] * a[8];
      if (headBasisLengthSquared < 1.0E-12) {
         return true;
      } else {
         boolean isHeadVisible;
         if (-(a[2] * a[3] + a[6] * a[7] + a[10] * a[11]) / headBasisLengthSquared >= 0.3) {
            isHeadVisible = true;
         } else {
            isHeadVisible = false;
         }

         return isHeadVisible;
      }
   }
}
