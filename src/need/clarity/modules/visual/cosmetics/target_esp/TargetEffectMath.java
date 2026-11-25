package need.clarity.modules.visual.cosmetics.target_esp;

final class TargetEffectMath {
   static final double TWO_PI = Math.PI * 2;
   private static final double CAMERA_FADE_START_DISTANCE = 0.3;
   private static final double CAMERA_FADE_END_DISTANCE = 0.85;

   private TargetEffectMath() {
   }

   static double cameraVisibility(double[] cameraPosition, double x, double y, double z, double distanceScale) {
      if (cameraPosition == null) {
         return 1.0;
      } else {
         double deltaX = cameraPosition[0] - x;
         double deltaY = cameraPosition[1] - y;
         double deltaZ = cameraPosition[2] - z;
         return need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ) * distanceScale - CAMERA_FADE_START_DISTANCE) / (CAMERA_FADE_END_DISTANCE - CAMERA_FADE_START_DISTANCE));
      }
   }

   static double animatedPulse(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double frequency, double phase) {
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

   static double clamp(double value, double lowerBound, double upperBound) {
      double clampedValue;
      if (value < lowerBound) {
         clampedValue = lowerBound;
      } else if (value > upperBound) {
         clampedValue = upperBound;
      } else {
         clampedValue = value;
      }

      return clampedValue;
   }

   static double[][] perpendicularBasis(double[] direction) {
      double[] referenceAxis;
      if (Math.abs(direction[1]) < 0.9) {
         referenceAxis = new double[3];
         double axisX = 0.0;
         referenceAxis[0] = axisX;
         double axisY = 1.0;
         referenceAxis[1] = axisY;
         double axisZ = 0.0;
         referenceAxis[2] = axisZ;
      } else {
         referenceAxis = new double[3];
         double fallbackAxisX = 1.0;
         referenceAxis[0] = fallbackAxisX;
         double fallbackAxisY = 0.0;
         referenceAxis[1] = fallbackAxisY;
         double fallbackAxisZ = 0.0;
         referenceAxis[2] = fallbackAxisZ;
      }

      double[] firstTangent = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(direction, referenceAxis));
      double[][] tangentBasis = new double[][]{firstTangent, null};
      double[] secondTangent = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(direction, firstTangent);
      tangentBasis[1] = secondTangent;
      return tangentBasis;
   }

   static void drawPrismSegment(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double[] startPoint, double[] endPoint, double halfWidth, int startColor, int endColor, boolean drawEndCap) {
      double[][] perpendicularAxes = perpendicularBasis(need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(endPoint, startPoint)));
      double[][] startCorners = new double[4][];
      double[][] endCorners = new double[4][];
      double[] firstSideSigns = new double[4];
      double firstPositiveSide = 1.0;
      firstSideSigns[0] = firstPositiveSide;
      double firstNegativeSide = -1.0;
      firstSideSigns[1] = firstNegativeSide;
      double secondNegativeSide = -1.0;
      firstSideSigns[2] = secondNegativeSide;
      double secondPositiveSide = 1.0;
      firstSideSigns[3] = secondPositiveSide;
      double[] horizontalSideSigns = firstSideSigns;
      double[] verticalSideSigns = new double[4];
      double topPositiveSide = 1.0;
      verticalSideSigns[0] = topPositiveSide;
      double topNegativeSide = 1.0;
      verticalSideSigns[1] = topNegativeSide;
      double bottomNegativeSide = -1.0;
      verticalSideSigns[2] = bottomNegativeSide;
      double bottomPositiveSide = -1.0;
      verticalSideSigns[3] = bottomPositiveSide;
      double[] crossSideSigns = verticalSideSigns;

      for (int cornerIndex = 0; cornerIndex < 4; cornerIndex++) {
         double horizontalOffset = horizontalSideSigns[cornerIndex] * halfWidth;
         double verticalOffset = crossSideSigns[cornerIndex] * halfWidth;
         startCorners[cornerIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
            startPoint[0] + perpendicularAxes[0][0] * horizontalOffset + perpendicularAxes[1][0] * verticalOffset,
            startPoint[1] + perpendicularAxes[0][1] * horizontalOffset + perpendicularAxes[1][1] * verticalOffset,
            startPoint[2] + perpendicularAxes[0][2] * horizontalOffset + perpendicularAxes[1][2] * verticalOffset
         );
         endCorners[cornerIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
            endPoint[0] + perpendicularAxes[0][0] * horizontalOffset + perpendicularAxes[1][0] * verticalOffset,
            endPoint[1] + perpendicularAxes[0][1] * horizontalOffset + perpendicularAxes[1][1] * verticalOffset,
            endPoint[2] + perpendicularAxes[0][2] * horizontalOffset + perpendicularAxes[1][2] * verticalOffset
         );
      }

      double[] colorShadeFactors = new double[4];
      double fullShade = 1.0;
      colorShadeFactors[0] = fullShade;
      double mediumShade = 0.72;
      colorShadeFactors[1] = mediumShade;
      double darkShade = 0.58;
      colorShadeFactors[2] = darkShade;
      double highlightShade = 0.86;
      colorShadeFactors[3] = highlightShade;
      double[] shadeFactors = colorShadeFactors;

      for (byte segmentIndex = 0; segmentIndex < 4; segmentIndex += 1) {
         int nextSegmentIndex = segmentIndex + 1 & 3;
         int shadedStartColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(startColor, shadeFactors[segmentIndex]);
         int shadedEndColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(endColor, shadeFactors[segmentIndex]);
         renderContext.drawQuad(startCorners[segmentIndex], startCorners[nextSegmentIndex], endCorners[nextSegmentIndex], endCorners[segmentIndex], shadedStartColor, shadedStartColor, shadedEndColor, shadedEndColor);
      }

      if (drawEndCap) {
         int endCapColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(endColor, 1.1);
         double[] firstEndCapCorner = endCorners[0];
         double[] secondEndCapCorner = endCorners[1];
         double[] thirdEndCapCorner = endCorners[2];
         double[] fourthEndCapCorner = endCorners[3];
         int drawnEndCapColor = endCapColor;
         renderContext.drawQuad(firstEndCapCorner, secondEndCapCorner, thirdEndCapCorner, fourthEndCapCorner, drawnEndCapColor);
      }
   }
}
