package need.clarity.modules.visual.cosmetics.aura;

public final class AuraFlameRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int DEFAULT_PRIMARY_COLOR = 16761395;
   public static final int DEFAULT_SECONDARY_COLOR = 16726802;
   public static final int TRIANGLE_COUNT = 412;
   private static final int FLAME_COUNT = 10;
   private static final int WISP_COUNT = 10;
   private static final int EMBER_COUNT = 16;
   private static final double GROUND_OFFSET = 0.02;
   private final AuraElementSettings settings;

   public AuraFlameRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraElementSettings.defaults());
   }

   public AuraFlameRenderer(AuraElementSettings settings) {
      this.settings = settings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double animationTime;
      if (context.animate) {
         animationTime = context.animationTime;
      } else {
         animationTime = 0.0;
      }

      double elapsedTime = animationTime;
      double orbitRadius = 0.35 + 0.27 * this.settings.radius();
      double flameHeight = this.settings.bodyHeight();
      double[] groundSamples = context.getCameraPositionInLocalSpace();
      this.drawFlameBaseRings(context, orbitRadius, need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.animationPulse(context, 3.1, 0.0));

      for (int flameIndex = 0; flameIndex < 10; flameIndex++) {
         double angle = (Math.PI * 2)
            * (flameIndex + 0.35 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(flameIndex * 13 + 1) - 0.5))
            / 10.0;
         double radius = orbitRadius * (0.94 + 0.12 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(flameIndex * 13 + 2));
         double height = flameHeight * (0.58 + 0.47 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(flameIndex * 13 + 3));
         double width = 0.28
            * (0.85 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(flameIndex * 13 + 4))
            * Math.sqrt(this.settings.radius());
         double offsetX = radius * Math.cos(angle);
         double offsetZ = radius * Math.sin(angle);
         this.drawFlameColumn(context, groundSamples, offsetX, offsetZ, height, width, flameIndex, elapsedTime, true);
      }

      for (int wispIndex = 0; wispIndex < 10; wispIndex++) {
         double angle = (Math.PI * 2) * (wispIndex + 0.5) / 10.0;
         double radius = orbitRadius * 1.06;
         double height = flameHeight * (0.2 + 0.2 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(wispIndex * 17 + 5));
         double offsetX = radius * Math.cos(angle);
         double offsetZ = radius * Math.sin(angle);
         double width = 0.17 * Math.sqrt(this.settings.radius());
         int seed = wispIndex + 40;
         this.drawFlameColumn(context, groundSamples, offsetX, offsetZ, height, width, seed, elapsedTime, false);
      }

      this.drawEmberParticles(context, groundSamples, orbitRadius, flameHeight, elapsedTime);
   }

   private void drawFlameBaseRings(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double radius, double progress) {
      double opacity = 0.34 + 0.1 * progress;
      int darkColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.2);
      int baseColor = context.secondaryColor;
      double innerRadius = radius - 0.28;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerFlameColors = (sampleX, sampleProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(baseColor, darkColor, sampleProgress),
         opacity * sampleProgress * sampleProgress
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, 0.02, innerRadius, radius, 20, innerFlameColors);
      double outerRadius = radius + 0.32;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler outerFlameColors = (sampleX, sampleProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(darkColor, baseColor, sampleProgress),
         opacity * (1.0 - sampleProgress) * (1.0 - sampleProgress)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, 0.02, radius, outerRadius, 20, outerFlameColors);
   }

   private void drawFlameColumn(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double[] groundSamples,
      double offsetX,
      double offsetZ,
      double flameHeight,
      double flameWidth,
      int seed,
      double animationTime,
      boolean coreEnabled
   ) {
      int segmentCount;
      if (coreEnabled) {
         segmentCount = 4;
      } else {
         segmentCount = 3;
      }

      double horizontalRadius = Math.sqrt(offsetX * offsetX + offsetZ * offsetZ);
      double forwardX = offsetX / horizontalRadius;
      double forwardZ = offsetZ / horizontalRadius;
      double perpendicularX = -forwardZ;
      double perpendicularZ = forwardX;
      double heightScale;
      if (context.animate) {
         heightScale = 0.86 + 0.1 * Math.sin(animationTime * 8.0 + seed * 2.1)
            + 0.06 * Math.sin(animationTime * 13.7 + seed * 0.9);
      } else {
         heightScale = 0.93;
      }

      double scaledHeight = flameHeight * heightScale;
      double visibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(
         groundSamples, offsetX, scaledHeight * 0.5, offsetZ, context.getRenderScale()
      );
      if (!(visibility <= 0.03)) {
         double[][] centerlinePoints = new double[segmentCount + 1][];
         double[] ribbonHalfWidths = new double[segmentCount + 1];

         for (int segmentIndex = 0; segmentIndex <= segmentCount; segmentIndex++) {
            double progress = (double)segmentIndex / segmentCount;
            double sidewaysBend = 0.2 * scaledHeight * Math.pow(progress, 1.7);
            double forwardBend = -0.14 * scaledHeight * Math.pow(progress, 1.5);
            double sidewaysWind = 0.0;
            double forwardWind = 0.0;
            if (context.animate) {
               sidewaysWind = 0.06 * progress * Math.sin(animationTime * 3.1 + seed * 1.7 - progress * 2.6);
               forwardWind = 0.05 * progress * Math.sin(animationTime * 2.3 + seed * 2.3 - progress * 2.1);
            }

            double xDrift = perpendicularX * (sidewaysBend + sidewaysWind) + forwardX * (forwardBend + forwardWind);
            double zDrift = perpendicularZ * (sidewaysBend + sidewaysWind) + forwardZ * (forwardBend + forwardWind);
            centerlinePoints[segmentIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
               offsetX + xDrift,
               0.02 + scaledHeight * progress,
               offsetZ + zDrift
            );
            ribbonHalfWidths[segmentIndex] = flameWidth * flameWidthFactor(progress);
         }

         double[] sideAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(perpendicularX, 0.0, perpendicularZ);
         double[] forwardAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(forwardX, 0.0, forwardZ);
         this.drawFlameRibbon(context, centerlinePoints, ribbonHalfWidths, sideAxis, visibility, 0.85);
         this.drawFlameRibbon(context, centerlinePoints, ribbonHalfWidths, forwardAxis, visibility, 0.85);
         if (coreEnabled) {
            double[][] corePoints = new double[4][];
            double[] coreHalfWidths = new double[4];

            for (int coreIndex = 0; coreIndex <= 3; coreIndex++) {
               double coreProgress = (double)coreIndex / 3;
               corePoints[coreIndex] = centerlinePoints[(int)Math.round(coreProgress * 0.75 * segmentCount)];
               coreHalfWidths[coreIndex] = flameWidth * 0.42 * flameWidthFactor(coreProgress * 0.8);
            }

            this.drawFlameRibbonHighlight(context, corePoints, coreHalfWidths, sideAxis, visibility);
            this.drawFlameRibbonHighlight(context, corePoints, coreHalfWidths, forwardAxis, visibility);
         }
      }
   }

   private static double flameWidthFactor(double progress) {
      return progress < 0.28
         ? 0.6 + 0.4 * Math.sin(progress / 0.28 * Math.PI / 2.0)
         : Math.pow(Math.max(0.0, (1.0 - progress) / 0.72), 0.9);
   }

   private void drawFlameRibbon(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double[][] centerlinePoints,
      double[] ribbonHalfWidths,
      double[] sideAxis,
      double visibility,
      double opacity
   ) {
      int pointCount = centerlinePoints.length;
      int darkColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.15);
      int baseColor = context.secondaryColor;
      double[][] positiveEdgePoints = new double[pointCount][];
      double[][] negativeEdgePoints = new double[pointCount][];
      calculateRibbonEdges(centerlinePoints, ribbonHalfWidths, sideAxis, positiveEdgePoints, negativeEdgePoints);

      for (int segmentIndex = 0; segmentIndex < pointCount - 1; segmentIndex++) {
         double startProgress = segmentIndex / (pointCount - 1.0);
         double endProgress = (segmentIndex + 1) / (pointCount - 1.0);
         int startColor = flameRibbonColor(darkColor, baseColor, startProgress, opacity, visibility);
         int endColor = flameRibbonColor(darkColor, baseColor, endProgress, opacity, visibility);
         int startEdgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleAlpha(startColor, 0.22);
         int endEdgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleAlpha(endColor, 0.22);
         context.drawQuad(
            positiveEdgePoints[segmentIndex],
            centerlinePoints[segmentIndex],
            centerlinePoints[segmentIndex + 1],
            positiveEdgePoints[segmentIndex + 1],
            startEdgeColor,
            startColor,
            endColor,
            endEdgeColor
         );
         context.drawQuad(
            centerlinePoints[segmentIndex],
            negativeEdgePoints[segmentIndex],
            negativeEdgePoints[segmentIndex + 1],
            centerlinePoints[segmentIndex + 1],
            startColor,
            startEdgeColor,
            endEdgeColor,
            endColor
         );
      }
   }

   private void drawFlameRibbonHighlight(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double[][] centerlinePoints,
      double[] ribbonHalfWidths,
      double[] sideAxis,
      double visibility
   ) {
      int pointCount = centerlinePoints.length;
      double[][] positiveEdgePoints = new double[pointCount][];
      double[][] negativeEdgePoints = new double[pointCount][];
      calculateRibbonEdges(centerlinePoints, ribbonHalfWidths, sideAxis, positiveEdgePoints, negativeEdgePoints);
      int outerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.75);
      int innerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.25);

      for (int segmentIndex = 0; segmentIndex < pointCount - 1; segmentIndex++) {
         double startProgress = segmentIndex / (pointCount - 1.0);
         double endProgress = (segmentIndex + 1) / (pointCount - 1.0);
         int startColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(outerColor, innerColor, startProgress),
               0.95 * (1.0 - Math.pow(startProgress, 1.4))
            ),
            visibility
         );
         int endColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(outerColor, innerColor, endProgress),
               0.95 * (1.0 - Math.pow(endProgress, 1.4))
            ),
            visibility
         );
         context.drawQuad(
            positiveEdgePoints[segmentIndex],
            negativeEdgePoints[segmentIndex],
            negativeEdgePoints[segmentIndex + 1],
            positiveEdgePoints[segmentIndex + 1],
            startColor,
            startColor,
            endColor,
            endColor
         );
      }
   }

   private static int flameRibbonColor(int startColor, int endColor, double progress, double opacity, double visibility) {
      double blendProgress = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((progress - 0.06) / 0.62);
      return need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(startColor, endColor, blendProgress),
            opacity * (1.0 - Math.pow(progress, 3.2))
         ),
         visibility
      );
   }

   private static void calculateRibbonEdges(
      double[][] centerlinePoints,
      double[] ribbonHalfWidths,
      double[] sideAxis,
      double[][] positiveEdgePoints,
      double[][] negativeEdgePoints
   ) {
      for (int pointIndex = 0; pointIndex < centerlinePoints.length; pointIndex++) {
         double[] surfaceNormal = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalizedTangentAt(centerlinePoints, pointIndex);
         double axisProjection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.dotProduct(sideAxis, surfaceNormal);
         double[] projectedSideAxis = new double[] {
            sideAxis[0] - surfaceNormal[0] * axisProjection,
            sideAxis[1] - surfaceNormal[1] * axisProjection,
            sideAxis[2] - surfaceNormal[2] * axisProjection
         };
         double[] normalizedSideAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(projectedSideAxis);
         double halfWidth = ribbonHalfWidths[pointIndex] * 0.5;
         positiveEdgePoints[pointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
            centerlinePoints[pointIndex][0] + normalizedSideAxis[0] * halfWidth,
            centerlinePoints[pointIndex][1] + normalizedSideAxis[1] * halfWidth,
            centerlinePoints[pointIndex][2] + normalizedSideAxis[2] * halfWidth
         );
         negativeEdgePoints[pointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
            centerlinePoints[pointIndex][0] - normalizedSideAxis[0] * halfWidth,
            centerlinePoints[pointIndex][1] - normalizedSideAxis[1] * halfWidth,
            centerlinePoints[pointIndex][2] - normalizedSideAxis[2] * halfWidth
         );
      }
   }

   private void drawEmberParticles(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double[] groundSamples,
      double orbitRadius,
      double flameHeight,
      double animationTime
   ) {
      for (int particleIndex = 0; particleIndex < 16; particleIndex++) {
         double cycleDuration = 2.2 + 2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 11 + 1);
         double particleProgress;
         if (context.animate) {
            particleProgress = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.wrapUnitInterval(
               animationTime / cycleDuration + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 11 + 2)
            );
         } else {
            particleProgress = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 11 + 2);
         }

         double angle = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 11 + 3)
            + particleProgress * 1.4;
         double radius = orbitRadius
            * (0.55 + 0.55 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 11 + 4))
            * (1.0 - 0.25 * particleProgress);
         double x = radius * Math.cos(angle);
         double z = radius * Math.sin(angle);
         double y = 0.02 + particleProgress * (flameHeight + 0.35);
         double visibility = 0.95
            * Math.sin(Math.PI * Math.pow(particleProgress, 0.7))
            * need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(groundSamples, x, y, z, context.getRenderScale());
         if (!(visibility < 0.04)) {
            double particleSize = 0.028
               * (1.0 - 0.6 * particleProgress)
               * (0.8 + 0.5 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 11 + 6));
            int particleColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.5),
                  context.secondaryColor,
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(particleProgress * 1.2)
               ),
               visibility
            );
            context.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(x - particleSize, y, z),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(x, y - particleSize * 1.6, z),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(x + particleSize, y, z),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(x, y + particleSize * 1.6, z),
               particleColor
            );
            context.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(x, y, z - particleSize),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(x, y - particleSize * 1.6, z),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(x, y, z + particleSize),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(x, y + particleSize * 1.6, z),
               particleColor
            );
         }
      }
   }
}
