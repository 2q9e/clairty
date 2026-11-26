package need.clarity.modules.visual.cosmetics.aura;

public final class AuraRingRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int DEFAULT_RING_COUNT = 6;
   private static final double RING_HALF_WIDTH = 0.018;
   private static final double RING_HALF_HEIGHT = 0.015;
   private final AuraOrbitSettings settings;

   public AuraRingRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraOrbitSettings.defaults());
   }

   public AuraRingRenderer(AuraOrbitSettings settings) {
      this.settings = settings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      int orbitCount = this.settings.clampOrbitCount(6);
      int styleVariant = this.settings.qualityTierForCount(orbitCount);
      byte segmentCount;
      if (styleVariant == 2) {
         segmentCount = 36;
      } else if (styleVariant == 1) {
         segmentCount = 30;
      } else {
         segmentCount = 24;
      }

      byte ringSegmentCount = segmentCount;
      double animationTime;
      if (renderContext.animate) {
         animationTime = renderContext.animationTime;
      } else {
         animationTime = 0.0;
      }

      double elapsedAnimationTime = animationTime;
      double orbitPhase = this.settings.phase();
      double baseRadius = this.settings.radius();

      for (int orbitIndex = 0; orbitIndex < orbitCount; orbitIndex++) {
         double orbitProgress;
         if (orbitCount == 1) {
            orbitProgress = 0.0;
         } else {
            orbitProgress = (double)orbitIndex / (orbitCount - 1);
         }

         double orbitRadius = baseRadius * (0.8 + 0.22 * orbitProgress);
         double rotationDirection;
         if (orbitIndex % 2 == 0) {
            rotationDirection = 1.0;
         } else {
            rotationDirection = -1.0;
         }

         double orbitAngle = orbitIndex * 2.399 + (Math.PI * 2) * orbitPhase * 0.35 * rotationDirection;
         double ringTilt;
         if (orbitIndex == 0 && orbitCount >= 3) {
            ringTilt = 0.0;
         } else {
            ringTilt = 0.5 + 0.85 * orbitProgress;
         }

         double ringRotation = (Math.PI * 2) * orbitPhase * (1.0 + 0.3 * orbitIndex) * rotationDirection;
         double verticalBob;
         if (renderContext.animate) {
            verticalBob = 0.03 * Math.sin(elapsedAnimationTime * 1.3 + orbitIndex * 1.9);
         } else {
            verticalBob = 0.0;
         }

         renderContext.pushTransform();
         double localX = 0.0;
         double localZ = 0.0;
         renderContext.translate(localX, verticalBob, localZ);
         renderContext.rotateY(orbitAngle);
         renderContext.rotateX(ringTilt);
         renderContext.rotateY(ringRotation);
         drawOrbitRing(renderContext, orbitIndex, orbitRadius, ringSegmentCount, rotationDirection);
         renderContext.popTransform();
      }
   }

   private static void drawOrbitRing(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, int orbitIndex, double ringRadius, int segmentCount, double rotationDirection) {
      int primaryColor = renderContext.primaryColor;
      int secondaryColor = renderContext.secondaryColor;
      int alternatingColor;
      if (orbitIndex % 2 == 0) {
         alternatingColor = primaryColor;
      } else {
         alternatingColor = secondaryColor;
      }

      int ringBaseColor = alternatingColor;
      int ringAccentColor;
      if (orbitIndex % 2 == 0) {
         ringAccentColor = secondaryColor;
      } else {
         ringAccentColor = primaryColor;
      }

      double[] cameraPosition = renderContext.getCameraPositionInLocalSpace();
      double cameraScale = renderContext.getRenderScale();
      int alternateColor = ringAccentColor;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler ringColorSampler = (ringProgress, verticalShade) -> {
         double directedProgress;
         if (rotationDirection > 0.0) {
            directedProgress = ringProgress;
         } else {
            directedProgress = 1.0 - ringProgress;
         }

         double fullProgress = 1.0;
         double edgeIntensity = Math.pow(fullProgress - directedProgress, 2.2);
         int gradientColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(alternateColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(ringBaseColor, 0.35), edgeIntensity);
         double ringOpacity = 0.28 + 0.72 * edgeIntensity;
         double cameraVisibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(
            cameraPosition, ringRadius * Math.cos(ringProgress * (Math.PI * 2)), 0.0, ringRadius * Math.sin(ringProgress * (Math.PI * 2)), cameraScale
         );
         double combinedOpacity = ringOpacity * cameraVisibility * (0.55 + 0.45 * verticalShade);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(gradientColor, combinedOpacity);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(renderContext, 0.0, ringRadius - 0.018, ringRadius + 0.018, segmentCount, ringColorSampler);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler sideColorSampler = (sideProgress, sideShade) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleAlpha(ringColorSampler.at(sideProgress, 0.5), 0.75 + 0.25 * sideShade);
      double innerHeight = -0.015;
      double outerHeight = 0.015;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler sideSampler = sideColorSampler;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(renderContext, innerHeight, outerHeight, ringRadius, ringRadius, segmentCount, sideSampler, false, false);
      double centerVisibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(cameraPosition, ringRadius, 0.0, 0.0, cameraScale);
      if (centerVisibility > 0.02) {
         int centerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(ringBaseColor, 0.55);
         double centerX = 0.0;
         double centerY = 0.0;
         double centerRadius = 0.028;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler centerGlowSampler = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
            (sideProgress, sideShade) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(centerColor, 0.3), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(centerColor, 0.7), sideShade
            ),
            centerVisibility
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(renderContext, ringRadius, centerX, centerY, centerRadius, 6, 3, centerGlowSampler);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler centerCoreSampler = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
            (sideProgress, sideShade) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(ringBaseColor, 0.3), 0.2), centerVisibility
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(renderContext, ringRadius, 0.0, 0.0, 0.06, 6, 3, centerCoreSampler);
      }
   }
}
