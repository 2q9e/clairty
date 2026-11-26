package need.clarity.modules.visual.cosmetics.kill_effect;

public final class LightningStrikeKillEffectRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int PRIMARY_COLOR = 7314431;
   public static final int SECONDARY_COLOR = 15135487;
   static final int STRIKE_PATH_POINT_COUNT = 17;
   static final int BRANCH_COUNT = 5;
   static final int BRANCH_PATH_POINT_COUNT = 6;
   static final int GROUND_ARC_COUNT = 9;
   static final int GROUND_ARC_POINT_COUNT = 4;
   static final int RISING_FLARE_SEGMENT_COUNT = 24;
   static final int GROUND_GLOW_SEGMENT_COUNT = 20;
   static final int GROUND_SHOCKWAVE_SEGMENT_COUNT = 16;
   static final int CENTRAL_STRIKE_COLUMN_SEGMENT_COUNT = 12;
   static final int SPARK_COUNT = 10;
   public static final int TRIANGLE_COUNT = 347;
   private final KillEffectSettings settings;

   public LightningStrikeKillEffectRenderer() {
      this(need.clarity.modules.visual.cosmetics.kill_effect.KillEffectSettings.defaults());
   }

   public LightningStrikeKillEffectRenderer(KillEffectSettings settings) {
      this.settings = settings;
   }

   static double calculateStrikePulse(double progress, double duration) {
      if (!(progress <= 0.0) && !(progress >= duration)) {
         double earlyPulse = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(progress / 0.02) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((progress - 0.06) / 0.05));
         double latePulse = 0.85
            * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((progress - 0.11) / 0.015)
            * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((progress - 0.14) / (duration - 0.14)));
         return Math.max(earlyPulse, latePulse);
      } else {
         return 0.0;
      }
   }

   private static double[][] buildJitteredStrikePath(double[] startPoint, double[] endPoint, int pointCount, double jitterAmplitude, int primarySeed, int secondarySeed) {
      double[][] points = new double[pointCount][];

      for (int pointIndex = 0; pointIndex < pointCount; pointIndex++) {
         double progressAlongStrike = pointIndex / (pointCount - 1.0);
         double centerTaper = Math.pow(Math.sin(Math.PI * progressAlongStrike), 0.7);
         double xJitter = (
               0.6 * (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(primarySeed + pointIndex * 2) - 1.0)
                  + 0.4 * (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(secondarySeed + pointIndex * 2) - 1.0)
            )
            * jitterAmplitude
            * centerTaper;
         double zJitter = (
               0.6 * (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(primarySeed + pointIndex * 2 + 1) - 1.0)
                  + 0.4 * (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(secondarySeed + pointIndex * 2 + 1) - 1.0)
            )
            * jitterAmplitude
            * centerTaper;
         double xPosition = startPoint[0] + (endPoint[0] - startPoint[0]) * progressAlongStrike;
         double xOffset = xJitter;
         double[] point = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
            xPosition + xOffset, startPoint[1] + (endPoint[1] - startPoint[1]) * progressAlongStrike, startPoint[2] + (endPoint[2] - startPoint[2]) * progressAlongStrike + zJitter
         );
         points[pointIndex] = point;
      }

      return points;
   }

   private static void drawLightningRibbon(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double[][] centerline,
      double[] opacitySamples,
      double innerWidth,
      double outerWidth,
      int coreColor,
      double alpha,
      boolean fadeAtTail,
      double[] sideVector,
      double[] forwardVector
   ) {
      if (!(alpha < 0.004)) {
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler = (sideFraction, longitudinalFraction) -> {
            double ribbonOpacity = alpha * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.sampleProfile(opacitySamples, longitudinalFraction);
            double tailFade;
            if (fadeAtTail) {
               tailFade = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(longitudinalFraction / 0.22);
            } else {
               tailFade = 1.0;
            }

            double finalOpacity = ribbonOpacity * tailFade;
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(coreColor, finalOpacity);
         };
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVariableWidthRibbon(context, centerline, innerWidth, outerWidth, sideVector, colorSampler);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVariableWidthRibbon(context, centerline, innerWidth, outerWidth, forwardVector, colorSampler);
      }
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double effectAge = this.settings.ageProgress();
      double strikeProgress = this.settings.age();
      double effectScale = this.settings.life();
      if (!(effectAge >= 1.0)) {
         double maximumHeight = this.settings.height();
         double spread = this.settings.heightScale();
         KillEffectGroundFunction groundFunction = this.settings.ground();
         double timeScale;
         if (context.getRenderScale() > 1.0E-6) {
            timeScale = context.getRenderScale();
         } else {
            timeScale = 1.0;
         }

         double[] surfaceOrigin = context.getCameraPositionInLocalSpace();
         double scale = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp(Math.pow(maximumHeight / 1.8, 0.5), 0.6, 2.2);
         double pulseDuration = Math.min(0.42, 0.45 * effectScale);
         double pulse = calculateStrikePulse(strikeProgress, pulseDuration);
         double lifetimeFade = 1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((effectAge - 0.72) / 0.28);
         double rotation = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(this.settings.seed() * 61 + 3) * (Math.PI * 2);
         int segmentIndex = (int)Math.floor(Math.min(Math.max(strikeProgress, 0.0), pulseDuration) * 24.0);
         int primarySeed = this.settings.seed() * 7 + 1000;
         int secondarySeedBase = this.settings.seed() * 13;
         int segmentSeedOffset = segmentIndex * 1013;
         int seed = secondarySeedBase + segmentSeedOffset + 77;
         int primaryColor = context.primaryColor;
         int highlightColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(context.primaryColor, context.secondaryColor, 0.55);
         int secondaryColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.secondaryColor, 0.7);
         int outerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.secondaryColor, 0.85);
         double configuredStrikeHeight = 13.0 + 4.0 * spread;
         double strikeAngle = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(this.settings.seed() * 61 + 1) * (Math.PI * 2);
         double strikeRadius = 1.6 + 1.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(this.settings.seed() * 61 + 2);
         double groundLevel = groundFunction.at(0.0, 0.0);
         double startX = strikeRadius * Math.cos(strikeAngle);
         double strikeHeight = configuredStrikeHeight;
         double startY = groundLevel + strikeHeight;
         double startZ = strikeRadius * Math.sin(strikeAngle);
         double[] startPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(startX, startY, startZ);
         double[] endPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, groundLevel + 0.03, 0.0);
         double jitterAmplitude = 0.62 * (0.8 + 0.2 * spread);
         double[][] strikePoints = buildJitteredStrikePath(startPoint, endPoint, STRIKE_PATH_POINT_COUNT, jitterAmplitude, primarySeed, seed);
         double[] strikeOpacitySamples = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.visibilitySamplesAlongPath(surfaceOrigin, strikePoints, timeScale);
         double[] sideVector = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(1.0, 0.0, 0.0);
         double[] forwardVector = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, 1.0);
         this.drawGroundGlow(context, groundFunction, scale, strikeProgress, effectAge);
         this.drawCentralStrikeColumn(context, surfaceOrigin, timeScale, maximumHeight, scale, pulse);
         this.drawRisingFlare(context, groundFunction, scale, strikeProgress, lifetimeFade, outerColor);
         this.drawGroundLightningArcs(context, groundFunction, scale, strikeProgress, rotation, pulse, lifetimeFade, seed, secondaryColor);
         this.drawGroundShockwave(context, groundFunction, scale, strikeProgress, outerColor);
         double trunkOpacity = 0.28
            * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((strikeProgress - 0.06) / 0.12)
            * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((strikeProgress - pulseDuration) / 0.5))
            * lifetimeFade;
         double lineScale = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp(0.85 + 0.2 * spread, 0.9, 1.5);
         double innerGlowWidth = 0.05 * lineScale;
         double outerGlowWidth = 0.16 * lineScale;
         double glowOpacity = trunkOpacity;
         drawLightningRibbon(context, strikePoints, strikeOpacitySamples, innerGlowWidth, outerGlowWidth, highlightColor, glowOpacity, true, sideVector, forwardVector);
         if (pulse > 0.02) {
            drawLightningRibbon(context, strikePoints, strikeOpacitySamples, 0.2 * lineScale, 0.62 * lineScale, primaryColor, 0.15 * pulse, true, sideVector, forwardVector);
            drawLightningRibbon(context, strikePoints, strikeOpacitySamples, 0.07 * lineScale, 0.24 * lineScale, highlightColor, 0.5 * pulse, true, sideVector, forwardVector);
            drawLightningRibbon(context, strikePoints, strikeOpacitySamples, 0.022 * lineScale, 0.08 * lineScale, outerColor, 1.0 * pulse, true, sideVector, forwardVector);
            this.drawBranchingLightning(context, groundFunction, strikePoints, scale, pulse, seed, highlightColor, outerColor, surfaceOrigin, timeScale);
         }

         this.drawLightningSparks(context, groundFunction, scale, strikeProgress, lifetimeFade, rotation, outerColor, highlightColor, surfaceOrigin, timeScale);
      }
   }

   private void drawBranchingLightning(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      KillEffectGroundFunction groundFunction,
      double[][] strikePath,
      double scale,
      double pulse,
      int seed,
      int innerColor,
      int outerColor,
      double[] surfaceOrigin,
      double timeScale
   ) {
      for (int branchIndex = 0; branchIndex < BRANCH_COUNT; branchIndex++) {
         int branchSeed = this.settings.seed() * 43 + branchIndex * 19;
         if (!(need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + branchIndex * 31 + 5) > 0.8)) {
            int pathIndexOffset = 2 * branchIndex;
            int pathIndex = 3 + pathIndexOffset;
            double[] branchStart = strikePath[pathIndex];
            double branchAngle = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(branchSeed + 1) * (Math.PI * 2);
            double branchTilt = 0.45 + 0.55 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(branchSeed + 2);
            double[] direction = new double[3];
            double directionX = Math.cos(branchAngle) * Math.sin(branchTilt);
            direction[0] = directionX;
            double directionY = -Math.cos(branchTilt);
            direction[1] = directionY;
            double directionZ = Math.sin(branchAngle) * Math.sin(branchTilt);
            direction[2] = directionZ;
            double branchLength = (2.5 + 3.5 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(branchSeed + 3)) * scale;
            double groundClearance = groundFunction.at(branchStart[0], branchStart[2]) + 0.05;
            double endHeight = branchStart[1] + direction[1] * branchLength;
            if (endHeight < groundClearance) {
               branchLength *= Math.max(0.05, (branchStart[1] - groundClearance) / (branchStart[1] - endHeight));
            }

            double[] branchEnd = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(branchStart[0] + direction[0] * branchLength, branchStart[1] + direction[1] * branchLength, branchStart[2] + direction[2] * branchLength);
            double jitterAmplitude = 0.3 * branchLength / 3.0;
            int primaryBranchSeed = this.settings.seed() * 5 + branchIndex * 101;
            int secondaryBranchSeed = seed + branchIndex * 7919;
            double[][] branchPoints = buildJitteredStrikePath(branchStart, branchEnd, BRANCH_PATH_POINT_COUNT, jitterAmplitude, primaryBranchSeed, secondaryBranchSeed);
            double[] sideVector = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(direction, need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 1.0, 0.0))
            );
            double[] forwardVector = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(direction, sideVector));
            double[] branchOpacitySamples = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.visibilitySamplesAlongPath(surfaceOrigin, branchPoints, timeScale);
            double[] fadedOpacitySamples = new double[branchPoints.length];

            for (int pointIndex = 0; pointIndex < branchPoints.length; pointIndex++) {
               fadedOpacitySamples[pointIndex] = branchOpacitySamples[pointIndex] * Math.pow(1.0 - pointIndex / (branchPoints.length - 1.0), 0.8);
            }

            drawLightningRibbon(context, branchPoints, fadedOpacitySamples, 0.12, 0.02, innerColor, 0.55 * pulse, false, sideVector, forwardVector);
            drawLightningRibbon(context, branchPoints, fadedOpacitySamples, 0.04, 0.008, outerColor, 1.0 * pulse, false, sideVector, forwardVector);
         }
      }
   }

   private void drawGroundGlow(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, KillEffectGroundFunction groundFunction, double scale, double age, double effectProgress) {
      double opacity = 0.38 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(age / 0.06) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((effectProgress - 0.3) / 0.7));
      if (!(opacity < 0.01)) {
         int glowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(context.primaryColor, 0.9);
         double innerRadius = 0.03;
         double outerRadius = 0.75 + 0.5 * scale;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler = (samplePosition, distanceAlongRing) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            glowColor, opacity * Math.pow(1.0 - distanceAlongRing, 0.8)
         );
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.drawGroundDisk(context, groundFunction, innerRadius, outerRadius, GROUND_GLOW_SEGMENT_COUNT, colorSampler);
      }
   }

   private void drawCentralStrikeColumn(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] opacitySamples, double timeScale, double maximumHeight, double scale, double pulse) {
      double opacity = 0.32 * pulse * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(opacitySamples, 0.0, 0.5 * maximumHeight, 0.0, timeScale);
      if (!(opacity < 0.01)) {
         int secondaryColor = context.secondaryColor;
         int primaryColor = context.primaryColor;
         double innerRadius = 0.03;
         double height = 1.4 * maximumHeight + 0.5;
         double horizontalRadius = 0.45 * scale;
         double verticalRadius = 0.3 * scale;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler = (samplePosition, distanceAlongRing) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, distanceAlongRing), opacity * Math.pow(1.0 - distanceAlongRing, 1.2)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(
            context,
            innerRadius,
            height,
            horizontalRadius,
            verticalRadius,
            CENTRAL_STRIKE_COLUMN_SEGMENT_COUNT,
            colorSampler,
            false,
            false
         );
      }
   }

   private void drawRisingFlare(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, KillEffectGroundFunction groundFunction, double scale, double age, double effectProgress, int color) {
      double normalizedAge = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp(age / 0.55, 0.0, 1.0);
      double opacity = 0.75 * Math.pow(1.0 - normalizedAge, 1.2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(age / 0.01) * effectProgress;
      if (!(opacity < 0.01)) {
         double flareHeight = 0.3 + (2.6 * scale - 0.3) * (1.0 - Math.pow(1.0 - normalizedAge, 2.2));
         double flareWidth = 0.09 * scale + 0.05 * (1.0 - normalizedAge);
         int baseColor = context.primaryColor;
         double thickness = 0.04;
         double innerRadius = Math.max(0.0, flareHeight - flareWidth);
         double outerRadius = flareHeight + flareWidth * 0.4;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler = (samplePosition, distanceAlongFlare) -> {
            double spatialFade = Math.pow(Math.max(0.0, 1.0 - Math.abs(distanceAlongFlare - 0.75) / 0.75), 1.1);
            int flareColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(baseColor, color, distanceAlongFlare);
            double colorFade = spatialFade;
            double flareOpacity = opacity * colorFade;
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(flareColor, flareOpacity);
         };
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.drawGroundAnnulus(context, groundFunction, thickness, innerRadius, outerRadius, RISING_FLARE_SEGMENT_COUNT, colorSampler);
      }
   }

   private void drawGroundLightningArcs(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, KillEffectGroundFunction groundFunction, double scale, double age, double rotation, double pulse, double opacity, int seed, int secondaryColor) {
      double arcOpacity = 0.85
         * Math.max(pulse, 0.4 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(age / 0.9)))
         * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(age / 0.015)
         * opacity;
      if (!(arcOpacity < 0.01)) {
         double arcExpansion = 1.0 - Math.pow(1.0 - Math.min(1.0, age / 0.1), 2.0);
         int primaryColor = context.primaryColor;

         for (int arcIndex = 0; arcIndex < GROUND_ARC_COUNT; arcIndex++) {
            int arcSeed = this.settings.seed() * 29 + arcIndex * 13;
            double arcAngle = rotation + (Math.PI * 2) * (arcIndex + 0.4 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(arcSeed + 1) - 0.5)) / GROUND_ARC_COUNT;
            double arcRadius = (1.3 + 1.7 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(arcSeed + 2)) * scale * arcExpansion;
            double cosAngle = Math.cos(arcAngle);
            double sinAngle = Math.sin(arcAngle);
            double[] xOffsets = new double[GROUND_ARC_POINT_COUNT];
            double[] zOffsets = new double[GROUND_ARC_POINT_COUNT];
            double[] widths = new double[GROUND_ARC_POINT_COUNT];

            for (int pointIndex = 0; pointIndex < GROUND_ARC_POINT_COUNT; pointIndex++) {
               double distanceAlongArc = arcRadius * pointIndex / (GROUND_ARC_POINT_COUNT - 1.0);
               double jitterOffset;
               if (pointIndex == 0) {
                  jitterOffset = 0.0;
               } else {
                  jitterOffset = (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 200 + arcIndex * 7 + pointIndex) - 1.0) * 0.28 * arcRadius / 1.5;
               }

               xOffsets[pointIndex] = distanceAlongArc * cosAngle - jitterOffset * sinAngle;
               zOffsets[pointIndex] = distanceAlongArc * sinAngle + jitterOffset * cosAngle;
               widths[pointIndex] = 0.085 * scale * (1.0 - 0.7 * pointIndex / (GROUND_ARC_POINT_COUNT - 1.0));
            }

            need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.drawGroundRibbon(
               context,
               groundFunction,
               0.05,
               xOffsets,
               zOffsets,
               widths,
               (samplePosition, distanceAlongArcSample) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, distanceAlongArcSample), arcOpacity * (1.0 - 0.8 * distanceAlongArcSample)
               )
            );
         }
      }
   }

   private void drawGroundShockwave(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, KillEffectGroundFunction groundFunction, double scale, double age, int color) {
      if (!(age >= 0.22)) {
         double opacity = 0.85 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(age / 0.22)) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(age / 0.01);
         int highlightColor = context.primaryColor;
         double radius = 0.9 + 0.6 * scale;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler = (samplePosition, distanceAlongRing) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(color, highlightColor, distanceAlongRing), opacity * Math.pow(1.0 - distanceAlongRing, 1.2)
         );
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.drawGroundDisk(context, groundFunction, 0.06, radius, GROUND_SHOCKWAVE_SEGMENT_COUNT, colorSampler);
      }
   }

   private void drawLightningSparks(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      KillEffectGroundFunction groundFunction,
      double scale,
      double age,
      double effectProgress,
      double rotation,
      int innerColor,
      int outerColor,
      double[] opacitySamples,
      double timeScale
   ) {
      for (int sparkIndex = 0; sparkIndex < SPARK_COUNT; sparkIndex++) {
         int sparkSeed = this.settings.seed() * 53 + sparkIndex * 13;
         double rawSparkDelay = 0.06 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkSeed + 1);
         double sparkDuration = 0.5 + 0.7 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkSeed + 2);
         double sparkStartProgress = rawSparkDelay;
         double sparkProgress = (age - sparkStartProgress) / sparkDuration;
         if (!(sparkProgress <= 0.0) && !(sparkProgress >= 1.0)) {
            double sparkAngle = rotation + (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkSeed + 3);
            double sparkRadius = (0.2 + 0.9 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkSeed + 4)) * scale * (1.0 + 0.5 * sparkProgress);
            double sparkX = sparkRadius * Math.cos(sparkAngle);
            double sparkZ = sparkRadius * Math.sin(sparkAngle);
            double sparkHeight = groundFunction.at(sparkX, sparkZ) + 0.2 + sparkProgress * (1.0 + 2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkSeed + 5));
            double sparkOpacity = 0.9
               * Math.pow(Math.sin(Math.PI * sparkProgress), 0.8)
               * effectProgress
               * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(opacitySamples, sparkX, sparkHeight, sparkZ, timeScale);
            if (!(sparkOpacity < 0.04)) {
               double sparkSize = 0.035 * scale * (1.0 - 0.5 * sparkProgress);
               int sparkColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(innerColor, outerColor, sparkProgress), sparkOpacity);
               context.drawQuad(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX - sparkSize, sparkHeight, sparkZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkHeight - sparkSize * 1.6, sparkZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX + sparkSize, sparkHeight, sparkZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkHeight + sparkSize * 1.6, sparkZ),
                  sparkColor
               );
               context.drawQuad(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkHeight, sparkZ - sparkSize),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkHeight - sparkSize * 1.6, sparkZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkHeight, sparkZ + sparkSize),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkHeight + sparkSize * 1.6, sparkZ),
                  sparkColor
               );
            }
         }
      }
   }
}
