package need.clarity.modules.visual.cosmetics.target_esp;

import java.util.function.DoubleUnaryOperator;

public final class SoulFlameRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int SOUL_FLAME_DEFAULT_PRIMARY_COLOR = 11860223;
   public static final int SOUL_FLAME_DEFAULT_SECONDARY_COLOR = 2788607;
   public static final int UNUSED_VALUE_420 = 420;
   private static final int OUTER_TONGUE_COUNT = 8;
   private static final int INNER_TONGUE_COUNT = 8;
   private static final int RISING_FLARE_COUNT = 4;
   private static final int RIBBON_POINT_COUNT = 8;
   private static final int EMBER_COUNT = 18;
   private static final int CENTRAL_FLAME_SEGMENT_COUNT = 20;
   private static final int GLOW_RING_SEGMENT_COUNT = 24;
   private static final double FLAME_Y_OFFSET = 0.02;
   private final TargetEffectSettings settings;

   public SoulFlameRenderer() {
      this(TargetEffectSettings.defaults());
   }

   public SoulFlameRenderer(TargetEffectSettings settings) {
      this.settings = settings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double animationTime = context.animate ? context.animationTime : 0.0;
      double ageProgress = this.settings.ageProgress();
      double heightScale = this.settings.heightScale();
      double contextScale = context.getRenderScale() > 1.0E-6 ? context.getRenderScale() : 1.0;
      double phaseAngle = (Math.PI * 2) * this.settings.phase();
      double travelDirection = this.settings.directionSign();
      double targetHeight = this.settings.height();
      double baseY = -0.5 * targetHeight / contextScale;
      double flameHeight = Math.max(targetHeight, 0.9);
      double baseRadius = this.settings.horizontalExtent() + 0.08 * heightScale;
      double ageEnvelope = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ageProgress);
      double radiusEnvelope = 0.15 + 0.85 * ageEnvelope;
      double opacity = (0.4 + 0.6 * ageProgress) * (context.animate ? 0.92 + 0.08 * Math.sin(animationTime * 2.2) : 1.0);
      double[] targetAnchor = context.getCameraPositionInLocalSpace();
      int primaryFlameColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.35);
      int secondaryFlameColor = context.secondaryColor;

      this.drawCentralFlame(
         context,
         baseY,
         baseRadius,
         heightScale,
         opacity,
         ageProgress,
         primaryFlameColor,
         secondaryFlameColor,
         animationTime
      );

      for (int tongueIndex = 0; tongueIndex < OUTER_TONGUE_COUNT; tongueIndex++) {
         double angle = (Math.PI * 2)
            * (tongueIndex + 0.3 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(tongueIndex * 13 + 1) - 0.5))
            / OUTER_TONGUE_COUNT
            + phaseAngle * 0.1;
         double tongueRadius = baseRadius * (0.94 + 0.12 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(tongueIndex * 13 + 2));
         double tongueHeight = flameHeight
            * (0.74 + 0.34 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(tongueIndex * 13 + 3))
            * radiusEnvelope;
         double tongueWidth = 0.26
            * (0.85 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(tongueIndex * 13 + 4))
            * Math.sqrt(heightScale);
         double tongueX = tongueRadius * Math.cos(angle);
         double tongueZ = tongueRadius * Math.sin(angle);
         this.drawFlameTongue(
            context,
            targetAnchor,
            contextScale,
            baseY,
            tongueX,
            tongueZ,
            tongueHeight,
            tongueWidth,
            tongueIndex,
            animationTime,
            travelDirection,
            opacity,
            primaryFlameColor,
            secondaryFlameColor,
            true
         );
      }

      for (int tongueIndex = 0; tongueIndex < INNER_TONGUE_COUNT; tongueIndex++) {
         double angle = (Math.PI * 2) * (tongueIndex + 0.5) / INNER_TONGUE_COUNT + phaseAngle * 0.1;
         double tongueRadius = baseRadius * 1.08;
         double tongueHeight = flameHeight
            * (0.18 + 0.18 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(tongueIndex * 17 + 5))
            * radiusEnvelope;
         double tongueWidth = 0.16 * Math.sqrt(heightScale);
         this.drawFlameTongue(
            context,
            targetAnchor,
            contextScale,
            baseY,
            tongueRadius * Math.cos(angle),
            tongueRadius * Math.sin(angle),
            tongueHeight,
            tongueWidth,
            tongueIndex + 40,
            animationTime,
            travelDirection,
            opacity,
            primaryFlameColor,
            secondaryFlameColor,
            false
         );
      }

      for (int flareIndex = 0; flareIndex < RISING_FLARE_COUNT; flareIndex++) {
         this.drawRisingFlare(
            context,
            targetAnchor,
            contextScale,
            baseY,
            baseRadius,
            flameHeight,
            heightScale,
            flareIndex,
            animationTime,
            phaseAngle,
            travelDirection,
            opacity,
            primaryFlameColor,
            secondaryFlameColor
         );
      }

      this.drawFloatingEmbers(
         context,
         targetAnchor,
         contextScale,
         baseY,
         baseRadius,
         flameHeight,
         heightScale,
         animationTime,
         phaseAngle,
         opacity,
         primaryFlameColor,
         secondaryFlameColor
      );
   }

   private void drawCentralFlame(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double baseY,
      double baseRadius,
      double heightScale,
      double opacity,
      double ageProgress,
      int primaryFlameColor,
      int secondaryFlameColor,
      double animationTime
   ) {
      double flameY = baseY + FLAME_Y_OFFSET;
      double pulseOpacity = context.animate ? 0.85 + 0.15 * Math.sin(animationTime * 2.6) : 1.0;
      double glowRadius = baseRadius * 1.1;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler flameGlowColors = (u, v) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryFlameColor, secondaryFlameColor, v),
         0.5 * Math.pow(1.0 - v, 1.2) * pulseOpacity * opacity
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalDisk(
         context,
         flameY,
         glowRadius,
         CENTRAL_FLAME_SEGMENT_COUNT,
         flameGlowColors
      );

      double ringProgress = context.animate ? TargetEffectMath.wrapUnitInterval(animationTime / 1.9) : 0.35;
      double ringRadius = baseRadius * (0.95 + 0.55 * ringProgress);
      double ringThickness = 0.05 * heightScale * (1.0 - 0.5 * ringProgress);
      double ringOpacity = 0.55
         * Math.pow(1.0 - ringProgress, 1.5)
         * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ringProgress * 8.0)
         * opacity;
      double ringY = flameY + 0.01;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler ringColors = (u, v) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryFlameColor, 0.2),
         ringOpacity * (1.0 - Math.abs(2.0 * v - 1.0) * 0.7)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(
         context,
         ringY,
         ringRadius - ringThickness,
         ringRadius + ringThickness,
         GLOW_RING_SEGMENT_COUNT,
         ringColors
      );

      double remainingAge = 1.0 - ageProgress;
      if (remainingAge > 0.01) {
         double outerGlowRadius = baseRadius * (1.0 + 1.6 * ageProgress);
         double outerGlowThickness = 0.09 * heightScale;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler outerGlowColors = (u, v) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryFlameColor, 0.4),
            0.7 * remainingAge * (1.0 - Math.abs(2.0 * v - 1.0) * 0.6)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(
            context,
            flameY + 0.02,
            outerGlowRadius - outerGlowThickness,
            outerGlowRadius + outerGlowThickness,
            GLOW_RING_SEGMENT_COUNT,
            outerGlowColors
         );
      }
   }

   private void drawFlameTongue(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double[] targetAnchor,
      double contextScale,
      double baseY,
      double x,
      double z,
      double tongueHeight,
      double ribbonWidth,
      int seed,
      double animationTime,
      double travelDirection,
      double opacity,
      int primaryFlameColor,
      int secondaryFlameColor,
      boolean outerTongue
   ) {
      int ribbonSideCount = outerTongue ? 4 : 3;
      double horizontalRadius = Math.sqrt(x * x + z * z);
      double radialX = x / horizontalRadius;
      double radialZ = z / horizontalRadius;
      double sideX = -radialZ;
      double sideZ = radialX;
      double heightVariation = context.animate
         ? 0.84 + 0.1 * Math.sin(animationTime * 7.3 + seed * 2.1) + 0.06 * Math.sin(animationTime * 12.1 + seed * 0.9)
         : 0.9;
      double actualHeight = tongueHeight * heightVariation;
      double targetVisibility = TargetEffectMath.cameraVisibility(targetAnchor, x, baseY + actualHeight * 0.5, z, contextScale);
      if (targetVisibility <= 0.03 || actualHeight < 0.001) {
         return;
      }

      double[][] ribbonPoints = new double[ribbonSideCount + 1][];
      double[] ribbonWidths = new double[ribbonSideCount + 1];
      for (int pointIndex = 0; pointIndex <= ribbonSideCount; pointIndex++) {
         double progress = (double)pointIndex / ribbonSideCount;
         double curlOffset = travelDirection * 0.22 * actualHeight * Math.pow(progress, 1.8);
         double risingOffset = -0.22 * actualHeight * Math.pow(progress, 1.4);
         double lateralWave = 0.0;
         double radialWave = 0.0;
         if (context.animate) {
            lateralWave = 0.06 * progress * Math.sin(animationTime * 3.0 + seed * 1.7 - progress * 2.4);
            radialWave = 0.05
               * progress
               * Math.sin(animationTime * 2.4 + seed * 2.3 - progress * 1.9 + Math.sin(progress * Math.PI * 1.4));
         }

         double sideOffset = curlOffset + lateralWave;
         double radiusOffset = risingOffset + radialWave;
         ribbonPoints[pointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
            x + sideX * sideOffset + radialX * radiusOffset,
            baseY + FLAME_Y_OFFSET + actualHeight * progress,
            z + sideZ * sideOffset + radialZ * radiusOffset
         );
         ribbonWidths[pointIndex] = ribbonWidth * ribbonWidthEnvelope(progress);
      }

      double[] sideNormal = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sideX, 0.0, sideZ);
      double[] radialNormal = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(radialX, 0.0, radialZ);
      this.drawPrimaryRibbon(
         context,
         ribbonPoints,
         ribbonWidths,
         sideNormal,
         targetVisibility,
         opacity,
         primaryFlameColor,
         secondaryFlameColor
      );
      if (outerTongue) {
         this.drawPrimaryRibbon(
            context,
            ribbonPoints,
            ribbonWidths,
            radialNormal,
            targetVisibility,
            opacity,
            primaryFlameColor,
            secondaryFlameColor
         );
         double[][] corePoints = new double[4][];
         double[] coreWidths = new double[4];
         for (int corePointIndex = 0; corePointIndex <= 3; corePointIndex++) {
            double progress = (double)corePointIndex / 3;
            corePoints[corePointIndex] = ribbonPoints[(int)Math.round(progress * 0.7 * ribbonSideCount)];
            coreWidths[corePointIndex] = ribbonWidth * 0.4 * ribbonWidthEnvelope(progress * 0.75);
         }

         this.drawRibbonCore(context, corePoints, coreWidths, sideNormal, targetVisibility, opacity, primaryFlameColor);
         this.drawRibbonCore(context, corePoints, coreWidths, radialNormal, targetVisibility, opacity, primaryFlameColor);
      }
   }

   private static double ribbonWidthEnvelope(double progress) {
      return progress < 0.22
         ? 0.55 + 0.45 * Math.sin(progress / 0.22 * Math.PI / 2.0)
         : Math.pow(Math.max(0.0, (1.0 - progress) / 0.78), 1.3);
   }

   private void drawPrimaryRibbon(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double[][] centerline,
      double[] widths,
      double[] sideNormal,
      double targetVisibility,
      double opacity,
      int primaryFlameColor,
      int secondaryFlameColor
   ) {
      int pointCount = centerline.length;
      double[][] positiveEdges = new double[pointCount][];
      double[][] negativeEdges = new double[pointCount][];
      buildRibbonEdges(centerline, widths, sideNormal, positiveEdges, negativeEdges);

      for (int segmentIndex = 0; segmentIndex < pointCount - 1; segmentIndex++) {
         double startProgress = segmentIndex / (pointCount - 1.0);
         double endProgress = (segmentIndex + 1) / (pointCount - 1.0);
         int startColor = sampleRibbonColor(primaryFlameColor, secondaryFlameColor, startProgress, targetVisibility, opacity);
         int endColor = sampleRibbonColor(primaryFlameColor, secondaryFlameColor, endProgress, targetVisibility, opacity);
         int startEdgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleAlpha(startColor, 0.22);
         int endEdgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleAlpha(endColor, 0.22);
         context.drawQuad(
            positiveEdges[segmentIndex],
            centerline[segmentIndex],
            centerline[segmentIndex + 1],
            positiveEdges[segmentIndex + 1],
            startEdgeColor,
            startColor,
            endColor,
            endEdgeColor
         );
         context.drawQuad(
            centerline[segmentIndex],
            negativeEdges[segmentIndex],
            negativeEdges[segmentIndex + 1],
            centerline[segmentIndex + 1],
            startColor,
            startEdgeColor,
            endEdgeColor,
            endColor
         );
      }
   }

   private void drawRibbonCore(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double[][] centerline,
      double[] widths,
      double[] sideNormal,
      double targetVisibility,
      double opacity,
      int primaryFlameColor
   ) {
      int pointCount = centerline.length;
      double[][] positiveEdges = new double[pointCount][];
      double[][] negativeEdges = new double[pointCount][];
      buildRibbonEdges(centerline, widths, sideNormal, positiveEdges, negativeEdges);
      int brightCoreColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryFlameColor, 0.65);
      int shadedCoreColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryFlameColor, 0.15);

      for (int segmentIndex = 0; segmentIndex < pointCount - 1; segmentIndex++) {
         double startProgress = segmentIndex / (pointCount - 1.0);
         double endProgress = (segmentIndex + 1) / (pointCount - 1.0);
         int startColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(brightCoreColor, shadedCoreColor, startProgress),
            0.92 * (1.0 - Math.pow(startProgress, 1.4)) * targetVisibility * opacity
         );
         int endColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(brightCoreColor, shadedCoreColor, endProgress),
            0.92 * (1.0 - Math.pow(endProgress, 1.4)) * targetVisibility * opacity
         );
         context.drawQuad(
            positiveEdges[segmentIndex],
            negativeEdges[segmentIndex],
            negativeEdges[segmentIndex + 1],
            positiveEdges[segmentIndex + 1],
            startColor,
            startColor,
            endColor,
            endColor
         );
      }
   }

   private static int sampleRibbonColor(
      int primaryFlameColor,
      int secondaryFlameColor,
      double progress,
      double targetVisibility,
      double opacity
   ) {
      double colorBlend = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((progress - 0.06) / 0.62);
      int blendedColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
         primaryFlameColor,
         secondaryFlameColor,
         colorBlend
      );
      double alpha = 0.8 * (1.0 - Math.pow(progress, 2.6)) * targetVisibility * opacity;
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(blendedColor, alpha);
   }

   private static void buildRibbonEdges(
      double[][] centerline,
      double[] widths,
      double[] sideNormal,
      double[][] positiveEdges,
      double[][] negativeEdges
   ) {
      for (int pointIndex = 0; pointIndex < centerline.length; pointIndex++) {
         double[] tangent = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalizedTangentAt(centerline, pointIndex);
         double normalProjection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.dotProduct(sideNormal, tangent);
         double[] perpendicular = new double[] {
            sideNormal[0] - tangent[0] * normalProjection,
            sideNormal[1] - tangent[1] * normalProjection,
            sideNormal[2] - tangent[2] * normalProjection
         };
         double[] normalizedPerpendicular = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(perpendicular);
         double halfWidth = widths[pointIndex] * 0.5;
         positiveEdges[pointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
            centerline[pointIndex][0] + normalizedPerpendicular[0] * halfWidth,
            centerline[pointIndex][1] + normalizedPerpendicular[1] * halfWidth,
            centerline[pointIndex][2] + normalizedPerpendicular[2] * halfWidth
         );
         negativeEdges[pointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
            centerline[pointIndex][0] - normalizedPerpendicular[0] * halfWidth,
            centerline[pointIndex][1] - normalizedPerpendicular[1] * halfWidth,
            centerline[pointIndex][2] - normalizedPerpendicular[2] * halfWidth
         );
      }
   }

   private void drawRisingFlare(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double[] targetAnchor,
      double contextScale,
      double baseY,
      double baseRadius,
      double flameHeight,
      double heightScale,
      int flareIndex,
      double animationTime,
      double phaseAngle,
      double travelDirection,
      double opacity,
      int primaryFlameColor,
      int secondaryFlameColor
   ) {
      double progressSpeed = 0.17 + 0.07 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(flareIndex * 19 + 2);
      double flareProgress = context.animate
         ? TargetEffectMath.wrapUnitInterval(animationTime * progressSpeed + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(flareIndex * 19 + 1))
         : 0.35 + 0.5 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(flareIndex * 19 + 1);
      if (flareProgress < 0.07) {
         return;
      }

      double flareHeight = 1.12 * flameHeight;
      double flareAngle = (Math.PI * 2) * (flareIndex / 4.0)
         + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(flareIndex * 19 + 3);
      double flareVisibility = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((1.0 - flareProgress) / 0.3)
         * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(flareProgress / 0.1);
      if (flareVisibility < 0.03) {
         return;
      }

      double trailLength = Math.min(0.34, flareProgress);
      double[][] trailPoints = new double[RIBBON_POINT_COUNT][];
      for (int pointIndex = 0; pointIndex < RIBBON_POINT_COUNT; pointIndex++) {
         double trailProgress = flareProgress - trailLength * (1.0 - pointIndex / 7.0);
         double angle = flareAngle
            + travelDirection * trailProgress * 1.25 * (Math.PI * 2)
            + phaseAngle * 0.55;
         double radiusVariation = 1.16 + 0.1 * Math.sin(trailProgress * 5.0 + flareIndex * 1.7 + (context.animate ? animationTime * 0.9 : 0.0));
         double radius = baseRadius * radiusVariation;
         trailPoints[pointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
            radius * Math.cos(angle),
            baseY + FLAME_Y_OFFSET + trailProgress * flareHeight,
            radius * Math.sin(angle)
         );
      }

      double[] flareTip = trailPoints[7];
      double targetVisibility = TargetEffectMath.cameraVisibility(targetAnchor, flareTip[0], flareTip[1], flareTip[2], contextScale);
      if (targetVisibility <= 0.03) {
         return;
      }

      double flareRadius = 0.03
         * heightScale
         * (0.85 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(flareIndex * 19 + 4));
      int brightFlareColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryFlameColor, 0.6);
      DoubleUnaryOperator radiusAt = progress -> flareRadius * (0.1 + 0.9 * Math.pow(progress, 0.8));
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler trailColors = (u, v) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            secondaryFlameColor,
            primaryFlameColor,
            Math.pow(v, 0.7)
         ),
         0.85 * Math.pow(v, 1.3) * flareVisibility * targetVisibility * opacity
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTubeAlongPath(context, trailPoints, radiusAt, 3, trailColors, false, false);

      double sparkleSize = flareRadius * 2.0;
      double tipX = flareTip[0];
      double tipY = flareTip[1];
      double tipZ = flareTip[2];
      int sparkleColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         brightFlareColor,
         0.95 * flareVisibility * targetVisibility * opacity
      );
      context.drawQuad(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(tipX - sparkleSize, tipY, tipZ),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(tipX, tipY - sparkleSize * 1.5, tipZ),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(tipX + sparkleSize, tipY, tipZ),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(tipX, tipY + sparkleSize * 1.5, tipZ),
         sparkleColor
      );
      context.drawQuad(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(tipX, tipY, tipZ - sparkleSize),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(tipX, tipY - sparkleSize * 1.5, tipZ),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(tipX, tipY, tipZ + sparkleSize),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(tipX, tipY + sparkleSize * 1.5, tipZ),
         sparkleColor
      );
   }

   private void drawFloatingEmbers(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double[] targetAnchor,
      double contextScale,
      double baseY,
      double baseRadius,
      double flameHeight,
      double heightScale,
      double animationTime,
      double phaseAngle,
      double opacity,
      int primaryFlameColor,
      int secondaryFlameColor
   ) {
      for (int emberIndex = 0; emberIndex < EMBER_COUNT; emberIndex++) {
         double emberRiseSpeed = 2.2 + 2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(emberIndex * 11 + 1);
         double emberProgress = context.animate
            ? TargetEffectMath.wrapUnitInterval(animationTime / emberRiseSpeed + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(emberIndex * 11 + 2))
            : need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(emberIndex * 11 + 2);
         double emberAngle = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(emberIndex * 11 + 3)
            + emberProgress * 1.4
            + phaseAngle * 0.2;
         double emberRadius = baseRadius
            * (0.5 + 0.65 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(emberIndex * 11 + 4))
            * (1.0 - 0.3 * emberProgress);
         double emberX = emberRadius * Math.cos(emberAngle);
         double emberZ = emberRadius * Math.sin(emberAngle);
         double emberY = baseY + FLAME_Y_OFFSET + emberProgress * (flameHeight + 0.3);
         double targetVisibility = TargetEffectMath.cameraVisibility(targetAnchor, emberX, emberY, emberZ, contextScale);
         double emberOpacity = 0.95
            * Math.sin(Math.PI * Math.pow(emberProgress, 0.7))
            * targetVisibility
            * opacity;
         if (emberOpacity < 0.04) {
            continue;
         }

         double emberSize = 0.026
            * heightScale
            * (1.0 - 0.6 * emberProgress)
            * (0.8 + 0.5 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(emberIndex * 11 + 6));
         int emberColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryFlameColor, 0.5),
               secondaryFlameColor,
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(emberProgress * 1.2)
            ),
            emberOpacity
         );
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(emberX - emberSize, emberY, emberZ),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(emberX, emberY - emberSize * 1.6, emberZ),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(emberX + emberSize, emberY, emberZ),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(emberX, emberY + emberSize * 1.6, emberZ),
            emberColor
         );
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(emberX, emberY, emberZ - emberSize),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(emberX, emberY - emberSize * 1.6, emberZ),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(emberX, emberY, emberZ + emberSize),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(emberX, emberY + emberSize * 1.6, emberZ),
            emberColor
         );
      }
   }
}
