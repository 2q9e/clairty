package need.clarity.modules.visual.cosmetics.aura;

final class AuraGeometryUtils {
   private static final double FULL_CIRCLE_RADIANS = Math.PI * 2;
   private static final double VISIBILITY_FADE_START_DISTANCE = 0.3;
   private static final double VISIBILITY_FADE_END_DISTANCE = 0.85;

   private AuraGeometryUtils() {
   }

   static double cameraDistanceVisibility(double[] cameraPosition, double pointX, double pointY, double pointZ, double distanceScale) {
      if (cameraPosition == null) {
         return 1.0;
      } else {
         double deltaX = cameraPosition[0] - pointX;
         double deltaY = cameraPosition[1] - pointY;
         double deltaZ = cameraPosition[2] - pointZ;
         return need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(
            (Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ) * distanceScale - VISIBILITY_FADE_START_DISTANCE)
               / (VISIBILITY_FADE_END_DISTANCE - VISIBILITY_FADE_START_DISTANCE)
         );
      }
   }

   static double cameraDistanceVisibilityAtOrigin(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      return cameraDistanceVisibility(renderContext.getCameraPositionInLocalSpace(), 0.0, 0.0, 0.0, renderContext.getRenderScale());
   }

   static int scaleAlpha(int color, double alpha) {
      int adjustedColor;
      if (alpha >= 0.999) {
         adjustedColor = color;
      } else {
         adjustedColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleAlpha(color, alpha);
      }

      return adjustedColor;
   }

   static need.clarity.modules.visual.cosmetics.CosmeticColorSampler scaleAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler, double alpha) {
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler adjustedSampler;
      if (alpha >= 0.999) {
         adjustedSampler = colorSampler;
      } else {
         adjustedSampler = (angularProgress, surfaceProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleAlpha(colorSampler.at(angularProgress, surfaceProgress), alpha);
      }

      return adjustedSampler;
   }

   static double animationPulse(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double frequency, double phase) {
      double oscillation;
      if (renderContext.animate) {
         oscillation = 0.5 + 0.5 * Math.sin(renderContext.animationTime * frequency + phase);
      } else {
         oscillation = 0.5;
      }

      return oscillation;
   }

   static double wrapUnitInterval(double value) {
      return value - Math.floor(value);
   }

   static void drawGradientLineSegment(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double startX, double startZ, double endX, double endZ, double lineWidth, double lineY, int startColor, int endColor
   ) {
      double deltaX = endX - startX;
      double deltaZ = endZ - startZ;
      double lineLength = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
      if (!(lineLength < 1.0E-9)) {
         double perpendicularX = -deltaZ / lineLength * lineWidth * 0.5;
         double perpendicularZ = deltaX / lineLength * lineWidth * 0.5;
         renderContext.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(startX + perpendicularX, lineY, startZ + perpendicularZ),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(startX - perpendicularX, lineY, startZ - perpendicularZ),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(endX - perpendicularX, lineY, endZ - perpendicularZ),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(endX + perpendicularX, lineY, endZ + perpendicularZ),
            startColor,
            startColor,
            endColor,
            endColor
         );
      }
   }

   static void drawRadialGradientDisk(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double centerX, double centerZ, double radius, double ringY, int segmentCount, double startAngle, int centerColor, int edgeColor) {
      double[] centerPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(centerX, ringY, centerZ);

      for (int segmentIndex = 0; segmentIndex < segmentCount; segmentIndex++) {
         double segmentStartAngle = startAngle + FULL_CIRCLE_RADIANS * segmentIndex / segmentCount;
         double segmentEndAngle = startAngle + FULL_CIRCLE_RADIANS * (segmentIndex + 1) / segmentCount;
      renderContext.drawTriangle(
            centerPoint,
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(centerX + radius * Math.cos(segmentStartAngle), ringY, centerZ + radius * Math.sin(segmentStartAngle)),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(centerX + radius * Math.cos(segmentEndAngle), ringY, centerZ + radius * Math.sin(segmentEndAngle)),
            centerColor,
            edgeColor,
            edgeColor
         );
      }
   }

   static void drawCrossedTaperedPanels(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double centerX, double baseY, double centerZ, double height, double width, int foregroundColor, int highlightColor) {
      double halfWidth = width * 0.5;
      renderContext.drawQuad(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(centerX - halfWidth, baseY, centerZ),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(centerX + halfWidth, baseY, centerZ),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(centerX + halfWidth * 0.4, baseY + height, centerZ),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(centerX - halfWidth * 0.4, baseY + height, centerZ),
         foregroundColor,
         foregroundColor,
         highlightColor,
         highlightColor
      );
      renderContext.drawQuad(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(centerX, baseY, centerZ - halfWidth),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(centerX, baseY, centerZ + halfWidth),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(centerX, baseY + height, centerZ + halfWidth * 0.4),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(centerX, baseY + height, centerZ - halfWidth * 0.4),
         foregroundColor,
         foregroundColor,
         highlightColor,
         highlightColor
      );
   }
}
