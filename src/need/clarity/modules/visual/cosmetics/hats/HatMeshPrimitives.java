package need.clarity.modules.visual.cosmetics.hats;

final class HatMeshPrimitives {
   private HatMeshPrimitives() {
   }

   static void drawEllipticalDoubleCone(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double radiusX, double radiusZ, double upperCenterY, double lowerCenterOffset, int segmentCount, int primaryColor, int secondaryColor, double phaseOffset) {
      double animationTime;
      if (context.animate) {
         animationTime = context.animationTime;
      } else {
         animationTime = 0.0;
      }

      double rotationTime = animationTime;
      double[] upperCenter = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, upperCenterY, 0.0);
      double[] lowerCenter = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, -lowerCenterOffset, 0.0);

      for (int segmentIndex = 0; segmentIndex < segmentCount; segmentIndex++) {
         double startAngle = (double)segmentIndex / segmentCount * (Math.PI * 2);
         double endAngle = (double)(segmentIndex + 1) / segmentCount * (Math.PI * 2);
         double[] startVertex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(radiusX * Math.cos(startAngle), 0.0, radiusZ * Math.sin(startAngle));
         double[] endVertex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(radiusX * Math.cos(endAngle), 0.0, radiusZ * Math.sin(endAngle));

         for (int sideIndex = 0; sideIndex < 2; sideIndex++) {
            double[] centerVertex;
            if (sideIndex == 0) {
               centerVertex = upperCenter;
            } else {
               centerVertex = lowerCenter;
            }

            double[] computedFaceNormal = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(endVertex, startVertex), need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(centerVertex, startVertex)
            );
            double[] faceCenter = new double[3];
            double faceCenterX = (startVertex[0] + endVertex[0] + centerVertex[0]) / 3.0;
            faceCenter[0] = faceCenterX;
            double faceCenterY = (startVertex[1] + endVertex[1] + centerVertex[1]) / 3.0;
            faceCenter[1] = faceCenterY;
            double faceCenterZ = (startVertex[2] + endVertex[2] + centerVertex[2]) / 3.0;
            faceCenter[2] = faceCenterZ;
            double[] faceNormal = computedFaceNormal;
            int faceIndex = segmentIndex + sideIndex * segmentCount;
            int faceColor = coneFacetColor(context, faceCenter, faceNormal, primaryColor, secondaryColor, rotationTime, phaseOffset, faceIndex);
            int highlightColorA = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(faceColor, 0.88);
            int highlightColorB = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(faceColor, 0.88);
            double sideBrightness;
            if (sideIndex == 0) {
               sideBrightness = 1.18;
            } else {
               sideBrightness = 1.04;
            }

            int sideColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(faceColor, sideBrightness);
            context.drawTriangle(startVertex, endVertex, centerVertex, highlightColorA, highlightColorB, sideColor);
         }
      }
   }

   static void drawDoubleCone(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double radius, double upperCenterY, double lowerCenterOffset, int segmentCount, int primaryColor, int accentColor, double phaseOffset) {
      drawEllipticalDoubleCone(context, radius, radius, upperCenterY, lowerCenterOffset, segmentCount, primaryColor, accentColor, phaseOffset);
   }

   private static int coneFacetColor(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] faceCenter, double[] faceNormal, int primaryColor, int accentColor, double animationTime, double phaseOffset, int faceIndex) {
      double faceLighting = context.getCameraAlignment(faceCenter, faceNormal);
      double baseBrightnessFactor = 0.5 + 0.65 * faceLighting;
      double edgeShade = (1.0 - faceLighting) * (1.0 - faceLighting);
      double brightnessFactor = baseBrightnessFactor;
      int shadedBaseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(primaryColor, brightnessFactor), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(accentColor, 0.35), 0.5 * edgeShade
      );
      double glowAlpha = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.clampUnit(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((faceLighting - 0.45) / 0.4) * (0.35 + 0.65 * (0.5 + 0.5 * Math.sin(animationTime * 3.1 + phaseOffset + faceIndex * 2.1))) * 0.85
      );
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(shadedBaseColor, glowAlpha);
   }

   static void drawBillboardSpike(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] spikeTip, double spikeLength, int spikeColor, double pulse) {
      if (!(pulse < 0.04)) {
         double[] initialRightAxis = new double[3];
         double rightAxisX = 1.0;
         initialRightAxis[0] = rightAxisX;
         double rightAxisY = 0.0;
         initialRightAxis[1] = rightAxisY;
         double rightAxisZ = 0.0;
         initialRightAxis[2] = rightAxisZ;
         double[] rightAxis = initialRightAxis;
         double[] initialUpAxis = new double[3];
         double upAxisX = 0.0;
         initialUpAxis[0] = upAxisX;
         double upAxisY = 1.0;
         initialUpAxis[1] = upAxisY;
         double upAxisZ = 0.0;
         initialUpAxis[2] = upAxisZ;
         double[] upAxis = initialUpAxis;
         double[] cameraPosition = context.getCameraPositionInLocalSpace();
         if (cameraPosition != null) {
            double[] viewDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(cameraPosition, spikeTip));
            double[] referenceAxis;
            if (Math.abs(viewDirection[1]) > 0.95) {
               referenceAxis = new double[3];
               double referenceAxisX = 1.0;
               referenceAxis[0] = referenceAxisX;
               double referenceAxisY = 0.0;
               referenceAxis[1] = referenceAxisY;
               double referenceAxisZ = 0.0;
               referenceAxis[2] = referenceAxisZ;
            } else {
               referenceAxis = new double[3];
               double fallbackAxisX = 0.0;
               referenceAxis[0] = fallbackAxisX;
               double fallbackAxisY = 1.0;
               referenceAxis[1] = fallbackAxisY;
               double fallbackAxisZ = 0.0;
               referenceAxis[2] = fallbackAxisZ;
            }

            rightAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(referenceAxis, viewDirection));
            upAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(viewDirection, rightAxis);
            spikeTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(spikeTip, viewDirection[0] * spikeLength * 0.2, viewDirection[1] * spikeLength * 0.2, viewDirection[2] * spikeLength * 0.2);
         }

         double scaledRadius = spikeLength * (0.35 + 0.65 * pulse);
         double crossSectionWidth = scaledRadius * 0.13;
         int visibleColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(spikeColor, 0.85), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.clampUnit(pulse)
         );
         int transparentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(spikeColor, 0.0);
         drawCrossFlareLayer(context, spikeTip, rightAxis, upAxis, scaledRadius, crossSectionWidth, visibleColor, transparentColor);
         drawCrossFlareLayer(context, spikeTip, upAxis, rightAxis, scaledRadius * 0.8, crossSectionWidth, visibleColor, transparentColor);
      }
   }

   private static void drawCrossFlareLayer(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] origin, double[] firstAxis, double[] secondAxis, double firstExtent, double secondExtent, int visibleColor, int transparentColor
   ) {
      context.drawQuad(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(origin, firstAxis[0] * firstExtent, firstAxis[1] * firstExtent, firstAxis[2] * firstExtent),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(origin, secondAxis[0] * secondExtent, secondAxis[1] * secondExtent, secondAxis[2] * secondExtent),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(origin, -firstAxis[0] * firstExtent, -firstAxis[1] * firstExtent, -firstAxis[2] * firstExtent),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(origin, -secondAxis[0] * secondExtent, -secondAxis[1] * secondExtent, -secondAxis[2] * secondExtent),
         transparentColor,
         visibleColor,
         transparentColor,
         visibleColor
      );
   }

   static void drawBead(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] beadCenter, double beadRadius, int beadColor) {
      if (need.clarity.modules.visual.cosmetics.CosmeticColorUtils.alpha(beadColor) >= 6 && !(beadRadius <= 0.0)) {
         double[] initialRightAxis = new double[3];
         double rightAxisX = 1.0;
         initialRightAxis[0] = rightAxisX;
         double rightAxisY = 0.0;
         initialRightAxis[1] = rightAxisY;
         double rightAxisZ = 0.0;
         initialRightAxis[2] = rightAxisZ;
         double[] rightAxis = initialRightAxis;
         double[] initialUpAxis = new double[3];
         double upAxisX = 0.0;
         initialUpAxis[0] = upAxisX;
         double upAxisY = 1.0;
         initialUpAxis[1] = upAxisY;
         double upAxisZ = 0.0;
         initialUpAxis[2] = upAxisZ;
         double[] upAxis = initialUpAxis;
         double[] cameraPosition = context.getCameraPositionInLocalSpace();
         if (cameraPosition != null) {
            double[] viewDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(cameraPosition, beadCenter));
            double[] referenceAxis;
            if (Math.abs(viewDirection[1]) > 0.95) {
               referenceAxis = new double[3];
               double referenceAxisX = 1.0;
               referenceAxis[0] = referenceAxisX;
               double referenceAxisY = 0.0;
               referenceAxis[1] = referenceAxisY;
               double referenceAxisZ = 0.0;
               referenceAxis[2] = referenceAxisZ;
            } else {
               referenceAxis = new double[3];
               double fallbackAxisX = 0.0;
               referenceAxis[0] = fallbackAxisX;
               double fallbackAxisY = 1.0;
               referenceAxis[1] = fallbackAxisY;
               double fallbackAxisZ = 0.0;
               referenceAxis[2] = fallbackAxisZ;
            }

            rightAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(referenceAxis, viewDirection));
            upAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(viewDirection, rightAxis);
         }

         double outerRadius = beadRadius * 1.35;
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(beadCenter, upAxis[0] * outerRadius, upAxis[1] * outerRadius, upAxis[2] * outerRadius),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(beadCenter, rightAxis[0] * beadRadius, rightAxis[1] * beadRadius, rightAxis[2] * beadRadius),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(beadCenter, -upAxis[0] * outerRadius, -upAxis[1] * outerRadius, -upAxis[2] * outerRadius),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(beadCenter, -rightAxis[0] * beadRadius, -rightAxis[1] * beadRadius, -rightAxis[2] * beadRadius),
            beadColor
         );
      }
   }

   static double animationPulse(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double pulsePeriod, double phaseOffset) {
      double pulse;
      if (context.animate) {
         pulse = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.pulseEnvelope(context.animationTime, pulsePeriod, phaseOffset, 0.16);
      } else {
         pulse = 0.0;
      }

      return pulse;
   }

   static void drawFacetedOrb(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double centerX, double centerY, double centerZ, double radius, int baseColor) {
      int highlightColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(baseColor, 0.62);
      int shadowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(baseColor, 0.93);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler = (u, v) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(highlightColor, shadowColor, v);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(context, centerX, centerY, centerZ, radius, 5, 3, colorSampler);
   }

   static int waveHighlightColor(int baseColor, double angle, double verticalPosition, double animationTime, double phaseOffset) {
      double wavePosition = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.wrapUnitInterval(angle - animationTime * phaseOffset + 0.5) - 0.5;
      double waveAlpha = Math.exp(-(wavePosition / 0.09) * (wavePosition / 0.09));
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(baseColor, 0.74 + 0.3 * verticalPosition), 0.42 * waveAlpha);
   }

   static double[] pointOnRing(double radius, double angle, double height) {
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(radius * Math.cos(angle), height, radius * Math.sin(angle));
   }

   static void pushRadialTransform(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double radius, double angle, double height) {
      double[] position = pointOnRing(radius, angle, height);
      context.pushTransform();
      context.translate(position[0], position[1], position[2]);
      context.rotateY((Math.PI / 2) - angle);
      context.rotateX(Math.PI / 2);
   }
}
