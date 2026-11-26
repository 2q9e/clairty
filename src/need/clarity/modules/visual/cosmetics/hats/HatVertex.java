package need.clarity.modules.visual.cosmetics.hats;

import java.util.Arrays;
import java.util.function.DoubleUnaryOperator;

final class HatVertex {
   private static final double[] DEFAULT_REFERENCE_AXIS;

   private HatVertex() {
   }

   static void drawHollowPathMesh(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext,
      double[][] path,
      DoubleUnaryOperator outerRadiusAt,
      DoubleUnaryOperator innerRadiusAt,
      int radialSegments,
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler outerColors,
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerColors,
      double outerRadiusScale,
      double innerRadiusScale,
      double pathLengthFraction
   ) {
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawEllipticalTubeAlongPath(renderContext, path, DEFAULT_REFERENCE_AXIS, outerRadiusAt, innerRadiusAt, radialSegments, outerColors);
      int maxPathSegmentIndex = (int)Math.round(pathLengthFraction * (path.length - 1));
      int truncatedPathLength = Math.min(path.length, Math.max(2, maxPathSegmentIndex) + 1);
      double[][] shortenedPath = Arrays.copyOf(path, truncatedPathLength);
      double pathProgressScale = (double)(truncatedPathLength - 1) / (path.length - 1);
      DoubleUnaryOperator curveProfile = progress -> Math.sqrt(Math.max(0.0, 1.0 - progress * progress * progress));
      double[] referenceUp = DEFAULT_REFERENCE_AXIS;
      DoubleUnaryOperator radialRadiusAt = progress -> outerRadiusAt.applyAsDouble(progress * pathProgressScale)
         * outerRadiusScale * curveProfile.applyAsDouble(progress);
      DoubleUnaryOperator secondaryRadiusAt = progress -> innerRadiusAt.applyAsDouble(progress * pathProgressScale)
         * innerRadiusScale * curveProfile.applyAsDouble(progress);
      DoubleUnaryOperator centerOffsetAt = progress -> innerRadiusAt.applyAsDouble(progress * pathProgressScale)
         * (1.0 - innerRadiusScale) + 0.007 * (1.0 - progress);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler shortenedPathColors =
         (angularProgress, pathProgress) -> innerColors.at(angularProgress, pathProgress * pathProgressScale);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawEllipticalTubeAlongPath(
         renderContext, shortenedPath, referenceUp, radialRadiusAt, secondaryRadiusAt, centerOffsetAt, radialSegments, shortenedPathColors
      );
   }

   static {
      double[] referenceUp = new double[3];
      double referenceX = 1.0;
      referenceUp[0] = referenceX;
      double referenceY = 0.0;
      referenceUp[1] = referenceY;
      double referenceZ = 0.0;
      referenceUp[2] = referenceZ;
      DEFAULT_REFERENCE_AXIS = referenceUp;
   }
}
