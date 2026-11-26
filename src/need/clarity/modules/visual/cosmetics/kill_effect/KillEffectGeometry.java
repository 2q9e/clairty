package need.clarity.modules.visual.cosmetics.kill_effect;

final class KillEffectGeometry {
   private static final double FULL_CIRCLE_RADIANS = Math.PI * 2;
   private static final double VISIBILITY_FADE_START_DISTANCE = 0.3;
   private static final double VISIBILITY_FADE_END_DISTANCE = 0.85;

   private KillEffectGeometry() {
   }

   static double distanceVisibility(double[] referencePosition, double pointX, double pointY, double pointZ, double distanceScale) {
      if (referencePosition == null) {
         return 1.0;
      } else {
         double offsetX = referencePosition[0] - pointX;
         double offsetY = referencePosition[1] - pointY;
         double offsetZ = referencePosition[2] - pointZ;
         return need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(
            (Math.sqrt(offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ) * distanceScale - VISIBILITY_FADE_START_DISTANCE)
               / (VISIBILITY_FADE_END_DISTANCE - VISIBILITY_FADE_START_DISTANCE)
         );
      }
   }

   static double wrapUnitInterval(double progress) {
      return progress - Math.floor(progress);
   }

   static double clamp(double value, double minimum, double maximum) {
      double clampedValue;
      if (value < minimum) {
         clampedValue = minimum;
      } else if (value > maximum) {
         clampedValue = maximum;
      } else {
         clampedValue = value;
      }

      return clampedValue;
   }

   static double[] pointOnGround(KillEffectGroundFunction groundFunction, double heightOffset, double x, double z) {
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(x, groundFunction.at(x, z) + heightOffset, z);
   }

   static void drawGroundAnnulus(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, KillEffectGroundFunction ground, double heightOffset, double innerRadius, double outerRadius, int segmentCount, need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler
   ) {
      if (!(outerRadius <= innerRadius + 1.0E-6)) {
         double[][] innerRingPoints = new double[segmentCount + 1][];
         double[][] outerRingPoints = new double[segmentCount + 1][];

         for (int pointIndex = 0; pointIndex <= segmentCount; pointIndex++) {
            double angleRadians = (double)(pointIndex % segmentCount) / segmentCount * FULL_CIRCLE_RADIANS;
            double angleCosine = Math.cos(angleRadians);
            double angleSine = Math.sin(angleRadians);
            innerRingPoints[pointIndex] = pointOnGround(ground, heightOffset, innerRadius * angleCosine, innerRadius * angleSine);
            outerRingPoints[pointIndex] = pointOnGround(ground, heightOffset, outerRadius * angleCosine, outerRadius * angleSine);
         }

         for (byte segmentIndex = 0; segmentIndex < segmentCount; segmentIndex += 1) {
            double segmentStart = (double)segmentIndex / segmentCount;
            double segmentEnd = (double)(segmentIndex + 1) / segmentCount;
            context.drawQuad(
               innerRingPoints[segmentIndex],
               outerRingPoints[segmentIndex],
               outerRingPoints[segmentIndex + 1],
               innerRingPoints[segmentIndex + 1],
               colorSampler.at(segmentStart, 0.0),
               colorSampler.at(segmentStart, 1.0),
               colorSampler.at(segmentEnd, 1.0),
               colorSampler.at(segmentEnd, 0.0)
            );
         }
      }
   }

   static void drawGroundDisk(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, KillEffectGroundFunction ground, double heightOffset, double radius, int segmentCount, need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler) {
      if (!(radius <= 1.0E-6)) {
         double[] diskCenter = pointOnGround(ground, heightOffset, 0.0, 0.0);
         double[][] circlePoints = new double[segmentCount + 1][];

         for (int pointIndex = 0; pointIndex <= segmentCount; pointIndex++) {
            double angleRadians = (double)(pointIndex % segmentCount) / segmentCount * FULL_CIRCLE_RADIANS;
            circlePoints[pointIndex] = pointOnGround(ground, heightOffset, radius * Math.cos(angleRadians), radius * Math.sin(angleRadians));
         }

         for (int segmentIndex = 0; segmentIndex < segmentCount; segmentIndex++) {
            double segmentStart = (double)segmentIndex / segmentCount;
            double segmentEnd = (double)(segmentIndex + 1) / segmentCount;
            context.drawTriangle(diskCenter, circlePoints[segmentIndex], circlePoints[segmentIndex + 1], colorSampler.at(segmentStart, 0.0), colorSampler.at(segmentStart, 1.0), colorSampler.at(segmentEnd, 1.0));
         }
      }
   }

   static double sampleProfile(double[] values, double progress) {
      int valueCount = values.length;
      if (valueCount == 1) {
         return values[0];
      } else {
         double scaledProgress = clamp(progress, 0.0, 1.0) * (valueCount - 1);
         int lowerIndex = Math.min(valueCount - 2, (int)scaledProgress);
         double segmentProgress = scaledProgress - lowerIndex;
         double lowerValue = values[lowerIndex];
         double valueDelta = values[lowerIndex + 1] - values[lowerIndex];
         double segmentFraction = segmentProgress;
         double upperContribution = valueDelta * segmentFraction;
         return lowerValue + upperContribution;
      }
   }

   static double[] visibilitySamplesAlongPath(double[] cameraPosition, double[][] samplePositions, double distanceScale) {
      double[] resolvedValues = new double[samplePositions.length];

      for (int positionIndex = 0; positionIndex < samplePositions.length; positionIndex++) {
         resolvedValues[positionIndex] = distanceVisibility(
            cameraPosition, samplePositions[positionIndex][0], samplePositions[positionIndex][1], samplePositions[positionIndex][2], distanceScale
         );
      }

      return resolvedValues;
   }

   static void drawGroundRibbon(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      KillEffectGroundFunction ground,
      double heightOffset,
      double[] xCoordinates,
      double[] zCoordinates,
      double[] halfWidths,
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler
   ) {
      int pointCount = xCoordinates.length;
      if (pointCount >= 2) {
         double[][] leftEdgePoints = new double[pointCount][];
         double[][] rightEdgePoints = new double[pointCount][];

         for (int pointIndex = 0; pointIndex < pointCount; pointIndex++) {
            int previousIndex = Math.max(pointIndex - 1, 0);
            int nextIndex = Math.min(pointIndex + 1, pointCount - 1);
            double tangentX = xCoordinates[nextIndex] - xCoordinates[previousIndex];
            double tangentZ = zCoordinates[nextIndex] - zCoordinates[previousIndex];
            double tangentLength = Math.hypot(tangentX, tangentZ);
            double normalX;
            if (tangentLength < 1.0E-9) {
               normalX = 0.0;
            } else {
               normalX = -tangentZ / tangentLength;
            }

            double normalZ;
            if (tangentLength < 1.0E-9) {
               normalZ = 1.0;
            } else {
               normalZ = tangentX / tangentLength;
            }

            double halfWidth = 0.5 * halfWidths[pointIndex];
            leftEdgePoints[pointIndex] = pointOnGround(ground, heightOffset, xCoordinates[pointIndex] + normalX * halfWidth, zCoordinates[pointIndex] + normalZ * halfWidth);
            rightEdgePoints[pointIndex] = pointOnGround(ground, heightOffset, xCoordinates[pointIndex] - normalX * halfWidth, zCoordinates[pointIndex] - normalZ * halfWidth);
         }

         for (byte segmentIndex = 0; segmentIndex < pointCount - 1; segmentIndex += 1) {
            double segmentStart = segmentIndex / (pointCount - 1.0);
            double segmentEnd = (segmentIndex + 1) / (pointCount - 1.0);
            context.drawQuad(
               leftEdgePoints[segmentIndex],
               rightEdgePoints[segmentIndex],
               rightEdgePoints[segmentIndex + 1],
               leftEdgePoints[segmentIndex + 1],
               colorSampler.at(0.0, segmentStart),
               colorSampler.at(1.0, segmentStart),
               colorSampler.at(1.0, segmentEnd),
               colorSampler.at(0.0, segmentEnd)
            );
         }
      }
   }
}
