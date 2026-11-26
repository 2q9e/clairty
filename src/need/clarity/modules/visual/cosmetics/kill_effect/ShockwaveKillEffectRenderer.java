package need.clarity.modules.visual.cosmetics.kill_effect;

public final class ShockwaveKillEffectRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final int DEBRIS_COUNT = 16;
   private static final int SPARK_COUNT = 12;
   private static final int INITIAL_RING_SEGMENT_COUNT = 24;
   private final KillEffectSettings settings;

   public static int estimateTriangleCount(int segmentCount) {
      int boundedSegmentCount = Math.min(128, segmentCount);
      int effectiveSegmentCount = Math.max(12, boundedSegmentCount);
      return 4 * effectiveSegmentCount + INITIAL_RING_SEGMENT_COUNT + DEBRIS_COUNT + 3 * SPARK_COUNT;
   }

   public ShockwaveKillEffectRenderer() {
      this(KillEffectSettings.defaults());
   }

   public ShockwaveKillEffectRenderer(KillEffectSettings settings) {
      this.settings = settings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double ageProgress = this.settings.ageProgress();
      double elapsedTime = this.settings.age();
      int segmentCount = this.settings.segmentCount();
      double effectSize = this.settings.reach();
      KillEffectGroundFunction groundFunction = this.settings.ground();
      double unusedValue = Math.PI * 2;
      unusedValue = 0.03;
      double effectScale = KillEffectGeometry.clamp(effectSize / 5.0, 0.6, 3.0);
      double shockwaveRadius = effectSize * (1.0 - Math.pow(1.0 - ageProgress, 2.2));
      double fadeProgress = Math.pow(1.0 - ageProgress, 1.15)
         * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ageProgress / 0.03);
      int darkColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.55);
      int primaryColor = context.primaryColor;
      int secondaryColor = context.secondaryColor;
      double shockwaveThickness = (0.07 + 0.1 * (1.0 - ageProgress)) * effectScale;
      double rotationOffset = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(this.settings.seed() * 977 + 3) * (Math.PI * 2);
      if (!(fadeProgress < 0.004) || !(ageProgress > 0.5)) {
         this.drawInitialRing(context, groundFunction, ageProgress, effectScale, shockwaveRadius, darkColor, primaryColor);
         if (!(shockwaveRadius <= 0.04)) {
            double ringWidth = Math.min(
               shockwaveRadius,
               (0.9 + 0.7 * effectScale) * (0.45 + 0.55 * (1.0 - ageProgress))
            );
            double ringThickness = 0.03;
            double innerRingRadius = shockwaveRadius - ringWidth;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler expandingRingColors = (angleProgress, radialProgress) -> {
               double flicker = 0.88 + 0.12 * Math.sin(angleProgress * (Math.PI * 2) * 9.0 + elapsedTime * 18.0);
               int ringColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
                  secondaryColor,
                  primaryColor,
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(radialProgress)
               );
               double ringOpacity = 0.6 * fadeProgress * Math.pow(radialProgress, 1.6) * flicker;
               return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(ringColor, ringOpacity);
            };
            KillEffectGeometry.drawGroundAnnulus(
               context,
               groundFunction,
               ringThickness,
               innerRingRadius,
               shockwaveRadius,
               segmentCount,
               expandingRingColors
            );
            double innerPulseRadius = shockwaveRadius * 0.66;
            if (innerPulseRadius > 0.15) {
               double pulseHalfWidth = shockwaveThickness * 0.9;
               double pulseOpacity = 0.5 * fadeProgress
                  * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ageProgress / 0.14);
               double pulseInnerRadius = Math.max(0.0, innerPulseRadius - pulseHalfWidth);
               double pulseOuterRadius = innerPulseRadius + pulseHalfWidth * 0.5;
               need.clarity.modules.visual.cosmetics.CosmeticColorSampler pulseColors = (angleProgress, radialProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.25),
                  pulseOpacity * Math.max(0.0, 1.0 - Math.abs(2.0 * radialProgress - 1.0))
               );
               KillEffectGeometry.drawGroundAnnulus(
                  context,
                  groundFunction,
                  0.04,
                  pulseInnerRadius,
                  pulseOuterRadius,
                  segmentCount,
                  pulseColors
               );
            }

            need.clarity.modules.visual.cosmetics.CosmeticColorSampler trailingRingColors = (angleProgress, radialProgress) -> {
               double ringFalloff = Math.pow(Math.max(0.0, 1.0 - Math.abs(radialProgress - 0.75) / 0.75), 1.1);
               int ringColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
                  primaryColor,
                  darkColor,
                  Math.min(1.0, radialProgress * 1.2)
               );
               double ringOpacity = 0.95 * fadeProgress * ringFalloff;
               return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(ringColor, ringOpacity);
            };
            KillEffectGeometry.drawGroundAnnulus(
               context,
               groundFunction,
               0.05,
               Math.max(0.0, shockwaveRadius - shockwaveThickness * 1.6),
               shockwaveRadius + shockwaveThickness * 0.4,
               segmentCount,
               trailingRingColors
            );
            this.drawShockwaveWall(
               context,
               groundFunction,
               ageProgress,
               elapsedTime,
               effectScale,
               shockwaveRadius,
               effectSize,
               segmentCount,
               fadeProgress,
               primaryColor,
               darkColor
            );
            if (shockwaveRadius > 0.3) {
               this.drawDebris(
                  context,
                  groundFunction,
                  ageProgress,
                  effectScale,
                  shockwaveRadius,
                  rotationOffset,
                  fadeProgress,
                  darkColor,
                  primaryColor
               );
               this.drawShockwaveSparks(context, groundFunction, ageProgress, effectScale, shockwaveRadius, fadeProgress, darkColor, primaryColor);
            }
         }
      }
   }

   private void drawInitialRing(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      KillEffectGroundFunction groundFunction,
      double ageProgress,
      double effectScale,
      double shockwaveRadius,
      int darkColor,
      int primaryColor
   ) {
      if (!(ageProgress >= 0.22)) {
         double ringProgress = ageProgress / 0.22;
         double ringRadius = 0.5 * effectScale + Math.max(shockwaveRadius, 0.3) * 0.35;
         double fadeStart = 0.7;
         double fullOpacity = 1.0;
         double easedProgress = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ringProgress);
         double opacity = fullOpacity - easedProgress;
         double ringOpacity = fadeStart * opacity;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler initialRingColors = (angleProgress, radialProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(darkColor, primaryColor, radialProgress),
            ringOpacity * Math.pow(1.0 - radialProgress, 1.3)
         );
         KillEffectGeometry.drawGroundDisk(context, groundFunction, 0.06, ringRadius, INITIAL_RING_SEGMENT_COUNT, initialRingColors);
      }
   }

   private void drawShockwaveWall(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      KillEffectGroundFunction groundFunction,
      double ageProgress,
      double elapsedTime,
      double effectScale,
      double shockwaveRadius,
      double effectSize,
      int segmentCount,
      double fadeProgress,
      int primaryColor,
      int darkColor
   ) {
      double wallHeight = (0.3 + 0.16 * Math.min(effectSize, 12.0)) * Math.pow(1.0 - ageProgress, 0.9);
      if (!(wallHeight < 0.02)) {
         double[] cameraPosition = context.getCameraPositionInLocalSpace();
         double renderScale;
         if (context.getRenderScale() > 1.0E-6) {
            renderScale = context.getRenderScale();
         } else {
            renderScale = 1.0;
         }

         double[][] lowerPoints = new double[segmentCount + 1][];
         double[][] upperPoints = new double[segmentCount + 1][];
         double[] lowerVisibility = new double[segmentCount + 1];
         double[] upperVisibility = new double[segmentCount + 1];

         for (int pointIndex = 0; pointIndex <= segmentCount; pointIndex++) {
            double angle = (double)(pointIndex % segmentCount) / segmentCount * (Math.PI * 2);
            double heightVariation = 0.85 + 0.15 * Math.sin(angle * 7.0 + elapsedTime * 10.0);
            double x = shockwaveRadius * Math.cos(angle);
            double z = shockwaveRadius * Math.sin(angle);
            double groundY = groundFunction.at(x, z) + 0.03;
            double upperRadius = shockwaveRadius + 0.12 * wallHeight;
            lowerPoints[pointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(x, groundY, z);
            double upperX = upperRadius * Math.cos(angle);
            double upperY = groundY + wallHeight * heightVariation;
            double upperZ = upperRadius * Math.sin(angle);
            upperPoints[pointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(upperX, upperY, upperZ);
            lowerVisibility[pointIndex] = KillEffectGeometry.distanceVisibility(
               cameraPosition,
               lowerPoints[pointIndex][0],
               lowerPoints[pointIndex][1],
               lowerPoints[pointIndex][2],
               renderScale
            );
            upperVisibility[pointIndex] = KillEffectGeometry.distanceVisibility(
               cameraPosition,
               upperPoints[pointIndex][0],
               upperPoints[pointIndex][1],
               upperPoints[pointIndex][2],
               renderScale
            );
         }

         for (byte segmentIndex = 0; segmentIndex < segmentCount; segmentIndex += 1) {
            int nextPointIndex = segmentIndex + 1;
            double colorOpacity = 0.5 * fadeProgress;
            int startColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               primaryColor,
               colorOpacity * lowerVisibility[segmentIndex]
            );
            int endColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               primaryColor,
               colorOpacity * lowerVisibility[nextPointIndex]
            );
            int transparentEndColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(darkColor, 0.0);
            int transparentStartColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(darkColor, 0.0);
            context.drawQuad(
               lowerPoints[segmentIndex],
               lowerPoints[nextPointIndex],
               upperPoints[nextPointIndex],
               upperPoints[segmentIndex],
               startColor,
               endColor,
               transparentEndColor,
               transparentStartColor
            );
         }
      }
   }

   private void drawDebris(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      KillEffectGroundFunction groundFunction,
      double ageProgress,
      double effectScale,
      double shockwaveRadius,
      double rotationOffset,
      double fadeProgress,
      int darkColor,
      int primaryColor
   ) {
      for (int debrisIndex = 0; debrisIndex < DEBRIS_COUNT; debrisIndex++) {
         int seed = this.settings.seed() * 131 + debrisIndex * 7;
         double angle = rotationOffset
            + (Math.PI * 2) * (debrisIndex + 0.7 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 1) - 0.5))
               / 16.0;
         double travelDistance = Math.min(
            shockwaveRadius * 0.9,
            effectScale
               * (0.5 + 1.4 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 2))
               * (0.35 + 0.65 * (1.0 - ageProgress))
         );
         double debrisWidth = 0.05 * effectScale
            * (0.7 + 0.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 3));
         double innerRadius = shockwaveRadius - travelDistance;
         double outerRadius = shockwaveRadius + 0.05 * effectScale;
         double directionX = Math.cos(angle);
         double directionZ = Math.sin(angle);
         double tangentX = -directionZ;
         double[] firstPoint = KillEffectGeometry.pointOnGround(
            groundFunction,
            0.045,
            innerRadius * directionX + tangentX * debrisWidth,
            innerRadius * directionZ + directionX * debrisWidth
         );
         double[] secondPoint = KillEffectGeometry.pointOnGround(
            groundFunction,
            0.045,
            innerRadius * directionX - tangentX * debrisWidth,
            innerRadius * directionZ - directionX * debrisWidth
         );
         double[] tipPoint = KillEffectGeometry.pointOnGround(groundFunction, 0.045, outerRadius * directionX, outerRadius * directionZ);
         int transparentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(primaryColor, 0.0);
         int debrisColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(darkColor, 0.85 * fadeProgress);
         context.drawTriangle(firstPoint, secondPoint, tipPoint, transparentColor, transparentColor, debrisColor);
      }
   }

   private void drawShockwaveSparks(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      KillEffectGroundFunction groundFunction,
      double ageProgress,
      double effectScale,
      double shockwaveRadius,
      double fadeProgress,
      int darkColor,
      int primaryColor
   ) {
      double ageEase = 1.0 - Math.pow(1.0 - ageProgress, 2.0);
      double rotationOffset = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(this.settings.seed() * 313 + 9) * (Math.PI * 2);

      for (int sparkIndex = 0; sparkIndex < SPARK_COUNT; sparkIndex++) {
         int seed = this.settings.seed() * 313 + sparkIndex * 11;
         double angle = rotationOffset + (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 1);
         double radius = shockwaveRadius * (0.55 + 0.45 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 2));
         double x = radius * Math.cos(angle);
         double z = radius * Math.sin(angle);
         double sparkHeight = (0.15 + 0.9 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 3))
            * effectScale
            * ageEase
            * (1.0 - 0.5 * ageProgress);
         double groundY = groundFunction.at(x, z) + 0.03;
         double sparkTopY = groundY + sparkHeight;
         double extension = 0.16 * effectScale * (1.0 - ageProgress) + 0.05;
         double[] basePoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(x, sparkTopY, z);
         double[] tipPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(x, sparkTopY + extension, z);
         double sparkRadius = 0.022 * effectScale;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler sparkColors = (angleProgress, verticalProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(darkColor, primaryColor, verticalProgress),
            0.9 * fadeProgress * (1.0 - 0.7 * verticalProgress)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(context, basePoint, tipPoint, sparkRadius, 3, sparkColors);
      }
   }
}
