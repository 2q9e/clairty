package need.clarity.modules.visual.cosmetics.aura;

public final class AuraOrbRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int DEFAULT_ORB_COUNT = 12;
   private static final double ORB_RADIUS = 0.055;
   private static final double VERTICAL_BOB_AMPLITUDE = 0.2;
   private static final double VERTICAL_BOB_FREQUENCY = 0.9;
   private final AuraOrbitSettings settings;

   public AuraOrbRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraOrbitSettings.defaults());
   }

   public AuraOrbRenderer(AuraOrbitSettings orbitSettings) {
      this.settings = orbitSettings;
   }

   private static double orbVerticalOffset(double orbitAngle, double animationTime) {
      return 0.2 * Math.sin(3.0 * orbitAngle + animationTime * 0.9);
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      int orbCount = this.settings.clampOrbitCount(12);
      int detailTier = this.settings.qualityTierForCount(orbCount);
      byte outerOrbSegments;
      if (detailTier == 2) {
         outerOrbSegments = 8;
      } else if (detailTier == 1) {
         outerOrbSegments = 6;
      } else {
         outerOrbSegments = 5;
      }

      byte sphereLongitudeSegments = outerOrbSegments;
      byte sphereLatitudeSegments;
      if (detailTier == 2) {
         sphereLatitudeSegments = 4;
      } else {
         sphereLatitudeSegments = 3;
      }

      byte sphereRingSegments = sphereLatitudeSegments;
      byte trailSegmentCount;
      if (detailTier == 2) {
         trailSegmentCount = 6;
      } else if (detailTier == 1) {
         trailSegmentCount = 4;
      } else {
         trailSegmentCount = 3;
      }

      byte trailRingSegments = trailSegmentCount;
      byte trailSideCount;
      if (detailTier == 2) {
         trailSideCount = 4;
      } else {
         trailSideCount = 3;
      }

      byte trailSideSegments = trailSideCount;
      double animationTime;
      if (renderContext.animate) {
         animationTime = renderContext.animationTime;
      } else {
         animationTime = 0.0;
      }

      double elapsedAnimationTime = animationTime;
      double orbitRadius = this.settings.radius();
      double orbitDirection = this.settings.rotationDirectionSign();

      for (int orbIndex = 0; orbIndex < orbCount; orbIndex++) {
         int primaryColor;
         if (orbIndex % 2 == 0) {
            primaryColor = renderContext.primaryColor;
         } else {
            primaryColor = renderContext.secondaryColor;
         }

         int firstTrailColor = primaryColor;
         int secondaryColor;
         if (orbIndex % 2 == 0) {
            secondaryColor = renderContext.secondaryColor;
         } else {
            secondaryColor = renderContext.primaryColor;
         }

         int secondTrailColor = secondaryColor;
         double orbitAngle = this.settings.angleForIndex(orbIndex, orbCount);
         double[] orbPosition = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(orbitRadius * Math.sin(orbitAngle), orbVerticalOffset(orbitAngle, elapsedAnimationTime), orbitRadius * Math.cos(orbitAngle));
         double cameraVisibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(renderContext.getCameraPositionInLocalSpace(), orbPosition[0], orbPosition[1], orbPosition[2], renderContext.getRenderScale());
         if (!(cameraVisibility <= 0.02)) {
            double[][] trailPositions = new double[trailRingSegments + 1][];

            for (int trailSampleIndex = 0; trailSampleIndex <= trailRingSegments; trailSampleIndex++) {
               double trailSampleAngle = orbitAngle - orbitDirection * 0.9 * trailSampleIndex / trailRingSegments;
               trailPositions[trailSampleIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(orbitRadius * Math.sin(trailSampleAngle), orbVerticalOffset(trailSampleAngle, elapsedAnimationTime), orbitRadius * Math.cos(trailSampleAngle));
            }

            for (byte trailSegmentIndex = 0; trailSegmentIndex < trailRingSegments; trailSegmentIndex += 1) {
               int capturedStart = trailSideSegments;
               int capturedCount = trailRingSegments;
               double segmentStartRadius = 0.030250000000000003 * (1.0 - (double)trailSegmentIndex / trailRingSegments) + 0.003;
               double segmentEndRadius = 0.030250000000000003 * (1.0 - (double)(trailSegmentIndex + 1) / trailRingSegments) + 0.003;
               double[] segmentStartPosition = trailPositions[trailSegmentIndex];
               double[] segmentEndPosition = trailPositions[trailSegmentIndex + 1];
               double segmentRadius = segmentStartRadius;
               need.clarity.modules.visual.cosmetics.CosmeticColorSampler trailColorSampler = (ignoredPosition, shade) -> {
                  double segmentShadeProgress = (capturedStart + shade) / capturedCount;
                  return need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                        need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(firstTrailColor, secondTrailColor, segmentShadeProgress), 0.25),
                        0.75 * Math.pow(1.0 - segmentShadeProgress, 1.4)
                     ),
                     cameraVisibility
                  );
               };
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTaperedTube(renderContext, segmentStartPosition, segmentEndPosition, segmentRadius, segmentEndRadius, trailSideSegments, trailColorSampler, false);
            }

            double orbPulseScale;
            if (renderContext.animate) {
               orbPulseScale = 1.0 + 0.1 * Math.sin(elapsedAnimationTime * 3.0 + orbIndex * 1.3);
            } else {
               orbPulseScale = 1.0;
            }

            double orbRadius = 0.055 * orbPulseScale;
            int orbColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(firstTrailColor, 0.35);
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(
               renderContext,
               orbPosition[0],
               orbPosition[1],
               orbPosition[2],
               orbRadius,
               sphereLongitudeSegments,
               sphereRingSegments,
               need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
                  (vertexPosition, shadeFactor) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(orbColor, 0.35), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(orbColor, 0.65), shadeFactor
                  ),
                  cameraVisibility
               )
            );
            double coreOpacity = 0.16 + 0.08 * need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.animationPulse(renderContext, 2.2, orbIndex * 1.7);
            double orbX = orbPosition[0];
            double orbY = orbPosition[1];
            double orbZ = orbPosition[2];
            double glowRadius = orbRadius * 2.1;
            double glowOpacity = coreOpacity;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler glowColorSampler = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
               (ignoredGlowPosition, shadeFactor) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(firstTrailColor, 0.3), glowOpacity), cameraVisibility
            );
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(renderContext, orbX, orbY, orbZ, glowRadius, sphereLongitudeSegments, sphereRingSegments, glowColorSampler);
         }
      }
   }
}
