package need.clarity.modules.visual.cosmetics.aura;

public final class AuraStormRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int DEFAULT_PRIMARY_COLOR = 13624319;
   public static final int DEFAULT_SECONDARY_COLOR = 5661583;
   public static final int TRIANGLE_COUNT = 384;
   private static final int PLASMA_ORB_COUNT = 7;
   private static final int LIGHTNING_TRAIL_COUNT = 30;
   private static final int EXPANDING_RING_COUNT = 5;
   private static final int ELECTRIC_TRAIL_COUNT = 3;
   private static final int TRAIL_SEGMENT_COUNT = 10;
   private static final double LIGHTNING_CYCLE_DURATION = 1.9;
   private static final double LIGHTNING_FLASH_DURATION = 0.3;
   private final AuraElementSettings settings;

   public AuraStormRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraElementSettings.defaults());
   }

   public AuraStormRenderer(AuraElementSettings settings) {
      this.settings = settings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double elapsedTime;
      if (context.animate) {
         elapsedTime = context.animationTime;
      } else {
         elapsedTime = 0.0;
      }

      double particleTime = elapsedTime;
      double particleRadius = 0.35 + 0.45 * this.settings.radius();
      double effectHeight = this.settings.bodyHeight();
      double bodyRadius = 0.55 + 0.3 * this.settings.radius();
      double particleHeight = effectHeight + 0.55;
      double outerRadius = bodyRadius * 1.15;
      double[] groundSamples = context.getCameraPositionInLocalSpace();
      AuraParticleSample particleSample = this.createLightningSample(context, elapsedTime, particleRadius);
      this.drawPlasmaBody(context, groundSamples, bodyRadius, particleHeight, particleSample.flashOpacity(), elapsedTime);

      for (int particleIndex = 0; particleIndex < 30; particleIndex++) {
         this.drawLightningTrails(context, groundSamples, outerRadius, particleHeight, particleIndex, particleTime);
      }

      for (byte haloIndex = 0; haloIndex < 5; haloIndex += 1) {
         this.drawExpandingRing(context, outerRadius, haloIndex, particleTime);
      }

      for (byte trailIndex = 0; trailIndex < 3; trailIndex += 1) {
         this.drawElectricTrail(context, groundSamples, particleRadius, effectHeight, trailIndex, particleTime);
      }

      if (particleSample.flashOpacity() > 0.02) {
         this.drawLightningStrike(context, particleSample, bodyRadius, particleHeight);
      }
   }

   private AuraParticleSample createLightningSample(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double animationTime, double particleRadius) {
      int cycleNumber;
      if (context.animate) {
         cycleNumber = (int)Math.floor(animationTime / 1.9);
      } else {
         cycleNumber = 1;
      }

      byte cycleIndex = (byte)cycleNumber;
      double phaseOffset = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(cycleIndex * 7 + 1) * 1.4999999999999998;
      double cycleProgress;
      if (context.animate) {
         cycleProgress = animationTime - cycleIndex * 1.9 - phaseOffset;
      } else {
         cycleProgress = 0.0;
      }

      double flashOpacity = 0.0;
      if (context.animate) {
         if (cycleProgress >= 0.0 && cycleProgress < 0.3) {
            if (cycleProgress < 0.07) {
               flashOpacity = 1.0;
            } else if (cycleProgress < 0.13) {
               flashOpacity = 0.25;
            } else if (cycleProgress < 0.23) {
               flashOpacity = 0.9;
            } else {
               flashOpacity = 0.9 * (1.0 - (cycleProgress - 0.23) / 0.06999999999999998);
            }
         }
      } else {
         flashOpacity = 1.0;
      }

      double angle = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(cycleIndex * 7 + 2);
      double radius = Math.max(0.55, particleRadius * (0.9 + 0.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(cycleIndex * 7 + 3)) + 0.25);
      double xOffset = radius * Math.cos(angle);
      double zOffset = radius * Math.sin(angle);
      return new AuraParticleSample(cycleIndex, flashOpacity, xOffset, zOffset);
   }

   private void drawPlasmaBody(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] groundSamples, double orbitRadius, double upperHeight, double flashOpacity, double elapsedTime) {
      for (int orbIndex = 0; orbIndex < 7; orbIndex++) {
         double xOffset;
         double zOffset;
         double height;
         double orbRadius;
         if (orbIndex == 0) {
            xOffset = 0.0;
            zOffset = 0.0;
            height = upperHeight;
            orbRadius = orbitRadius * 0.62;
         } else if (orbIndex <= 5) {
            double orbAngle = (Math.PI * 2) * (orbIndex - 1) / 5.0;
            double rotationOffset;
            if (context.animate) {
               rotationOffset = elapsedTime * 0.1;
            } else {
               rotationOffset = 0.0;
            }

            double rotatedAngle = orbAngle + rotationOffset;
            double radialDistance = orbitRadius * 0.58 * (0.9 + 0.2 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(orbIndex * 59 + 1));
            xOffset = radialDistance * Math.cos(rotatedAngle);
            zOffset = radialDistance * Math.sin(rotatedAngle);
            double baseHeight = upperHeight + orbitRadius * (-0.05 + 0.16 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(orbIndex * 59 + 2) - 0.5));
            double verticalPulse;
            if (context.animate) {
               verticalPulse = 0.03 * Math.sin(elapsedTime * 0.9 + orbIndex * 1.7);
            } else {
               verticalPulse = 0.0;
            }

            height = baseHeight + verticalPulse;
            orbRadius = orbitRadius * (0.34 + 0.14 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(orbIndex * 59 + 3));
         } else {
            xOffset = orbitRadius * 0.12 * Math.cos(elapsedTime * 0.1);
            zOffset = orbitRadius * 0.12 * Math.sin(elapsedTime * 0.1);
            height = upperHeight + orbitRadius * 0.24;
            orbRadius = orbitRadius * 0.36;
         }

         double strandWidth = orbRadius * 0.72;
         double visibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(groundSamples, xOffset, height, zOffset, context.getRenderScale());
         if (!(visibility <= 0.03)) {
            double colorVariation = 0.92 + 0.16 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(orbIndex * 59 + 4);
            int accentColor = context.secondaryColor;
            double colorScale = 0.5;
            double scaledColorVariation = colorVariation;
            double shadedColorScale = colorScale * scaledColorVariation;
            int strandColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(accentColor, shadedColorScale);
            int blendedColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(context.secondaryColor, context.primaryColor, 0.45);
            int highlightColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.7);
            double phaseOffset = orbIndex * 1.9;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
               (strandFraction, edgeFraction) -> {
                  double shimmer = 0.94 + 0.06 * Math.cos(strandFraction * (Math.PI * 2) * 2.0 + phaseOffset);
                  int edgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(strandColor, blendedColor, Math.pow(edgeFraction, 0.9));
                  double shimmerAmount = shimmer;
                  return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
                        need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(edgeColor, shimmerAmount), highlightColor, flashOpacity * 0.85 * (1.0 - 0.5 * edgeFraction)
                     ),
                     0.92
                  );
               },
               visibility
            );
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawEllipsoid(context, xOffset, height, zOffset, orbRadius, strandWidth, orbRadius, 7, 4, colorSampler);
         }
      }
   }

   private void drawLightningTrails(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] groundSamples, double orbitRadius, double upperHeight, int orbIndex, double elapsedTime) {
      double sizeVariation = 0.9 + 0.5 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(orbIndex * 61 + 1);
      double particleProgress;
      if (context.animate) {
         particleProgress = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.wrapUnitInterval(elapsedTime * sizeVariation + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(orbIndex * 61 + 2));
      } else {
         particleProgress = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(orbIndex * 61 + 2);
      }

      double angle = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(orbIndex * 61 + 3);
      double radialDistance = 0.35 + (orbitRadius - 0.35) * Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(orbIndex * 61 + 4));
      double baseHeight = upperHeight - 0.2;
      double fullProgress = 1.0;
      double remainingProgress = fullProgress - particleProgress;
      double height = baseHeight * remainingProgress + 0.03;
      double verticalExtent = 0.3;
      double widthScale = 0.1;
      double xPosition = radialDistance * Math.cos(angle) + widthScale * (baseHeight - height);
      double zPosition = radialDistance * Math.sin(angle);
      double visibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(groundSamples, xPosition, height, zPosition, context.getRenderScale())
         * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((height - 0.02) / 0.15);
      if (!(visibility < 0.04)) {
         double strandHalfWidth = 0.007;
         int accentShade = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.5), 0.8 * visibility);
         int transparentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(context.primaryColor, 0.0);
         double strandHeight = widthScale * verticalExtent;
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(xPosition - strandHalfWidth, height, zPosition),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(xPosition + strandHalfWidth, height, zPosition),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(xPosition + strandHalfWidth + strandHeight, height + verticalExtent, zPosition),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(xPosition - strandHalfWidth + strandHeight, height + verticalExtent, zPosition),
            accentShade,
            accentShade,
            transparentColor,
            transparentColor
         );
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(xPosition, height, zPosition - strandHalfWidth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(xPosition, height, zPosition + strandHalfWidth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(xPosition + strandHeight, height + verticalExtent, zPosition + strandHalfWidth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(xPosition + strandHeight, height + verticalExtent, zPosition - strandHalfWidth),
            accentShade,
            accentShade,
            transparentColor,
            transparentColor
         );
      }
   }

   private void drawExpandingRing(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double radius, int ringIndex, double elapsedTime) {
      double ringDuration = 0.9 + 0.7 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(ringIndex * 67 + 1);
      double ringProgress;
      if (context.animate) {
         ringProgress = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.wrapUnitInterval(elapsedTime / ringDuration + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(ringIndex * 67 + 2));
      } else {
         ringProgress = 0.35;
      }

      double angle = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(ringIndex * 67 + 3);
      double ringRadius = 0.35 + (radius - 0.35) * Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(ringIndex * 67 + 4));
      double ringWidth = 0.04 + 0.2 * ringProgress;
      double opacity = 0.55 * Math.pow(1.0 - ringProgress, 1.2);
      if (!(opacity < 0.03)) {
         int ringColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.4), opacity);
         context.pushTransform();
         context.translate(ringRadius * Math.cos(angle), 0.018, ringRadius * Math.sin(angle));
         double innerRadius = ringWidth - 0.018;
         double outerRadius = ringWidth + 0.018;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler = (samplePosition, sampleProgress) -> ringColor;
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, 0.0, innerRadius, outerRadius, 8, colorSampler);
         context.popTransform();
      }
   }

   private void drawElectricTrail(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] groundSamples, double particleRadius, double baseHeight, int trailIndex, double elapsedTime) {
      double trailHeight = baseHeight * (0.18 + 0.3 * trailIndex) + 0.1;
      double directionSign;
      if (trailIndex % 2 == 0) {
         directionSign = 1.0;
      } else {
         directionSign = -1.0;
      }

      double direction = directionSign;
      double initialAngle = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(trailIndex * 71 + 1);
      double animatedRotation;
      if (context.animate) {
         animatedRotation = elapsedTime * (2.0 + 0.5 * trailIndex) * directionSign;
      } else {
         animatedRotation = 0.0;
      }

      double trailAngle = initialAngle + animatedRotation;
      double trailRadius = particleRadius * (0.95 + 0.1 * trailIndex);
      int trailColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.3);
      double[][] trailPoints = new double[11][];

      for (int pointIndex = 0; pointIndex <= 10; pointIndex++) {
         double pointProgress = pointIndex / 10.0;
         double pointAngle = trailAngle + direction * pointProgress * (Math.PI * 2) * 0.55;
         trailPoints[pointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(trailRadius * Math.cos(pointAngle), trailHeight + 0.12 * (pointProgress - 0.5), trailRadius * Math.sin(pointAngle));
      }

      for (byte segmentIndex = 0; segmentIndex < 10; segmentIndex += 1) {
         double segmentStartProgress = segmentIndex / 10.0;
         double segmentEndProgress = (segmentIndex + 1) / 10.0;
         double visibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(groundSamples, trailPoints[segmentIndex][0], trailPoints[segmentIndex][1], trailPoints[segmentIndex][2], context.getRenderScale());
         if (!(visibility <= 0.03)) {
            double startHalfWidth = 0.055 * Math.pow(Math.sin(Math.PI * segmentStartProgress), 0.8) + 0.004;
            double endHalfWidth = 0.055 * Math.pow(Math.sin(Math.PI * segmentEndProgress), 0.8) + 0.004;
            int startColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(trailColor, 0.38 * Math.sin(Math.PI * segmentStartProgress) * visibility);
            int endColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(trailColor, 0.38 * Math.sin(Math.PI * segmentEndProgress) * visibility);
            double[] segmentStart = trailPoints[segmentIndex];
            double[] segmentEnd = trailPoints[segmentIndex + 1];
            context.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(segmentStart[0], segmentStart[1] + startHalfWidth, segmentStart[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(segmentStart[0], segmentStart[1] - startHalfWidth, segmentStart[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(segmentEnd[0], segmentEnd[1] - endHalfWidth, segmentEnd[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(segmentEnd[0], segmentEnd[1] + endHalfWidth, segmentEnd[2]),
               startColor,
               startColor,
               endColor,
               endColor
            );
         }
      }
   }

   private void drawLightningStrike(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, AuraParticleSample particleSample, double bodyRadius, double particleHeight) {
      int cycleIndex = particleSample.cycleIndex();
      double flashOpacity = particleSample.flashOpacity();
      double[] lightningStart = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleSample.xOffset() * 0.35, particleHeight - 0.12, particleSample.zOffset() * 0.35);
      double[] lightningEnd = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleSample.xOffset(), 0.03, particleSample.zOffset());
      double[][] lightningPoints = new double[9][];

      for (int pointIndex = 0; pointIndex <= 8; pointIndex++) {
         double pointProgress = (double)pointIndex / 8;
         double lightningEnvelope = Math.sin(Math.PI * pointProgress) * 0.9;
         double interiorBoost = 0.1;
         byte interiorPoint;
         if (pointIndex > 0 && pointIndex < 8) {
            interiorPoint = 1;
         } else {
            interiorPoint = 0;
         }

         double isInterior = interiorPoint;
         double interiorEnvelope = interiorBoost * isInterior;
         double envelopeWithInteriorBoost = lightningEnvelope + interiorEnvelope;
         double xJitter = (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(cycleIndex * 53 + pointIndex * 2) - 0.5) * 0.36 * envelopeWithInteriorBoost;
         double zJitter = (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(cycleIndex * 53 + pointIndex * 2 + 1) - 0.5) * 0.36 * envelopeWithInteriorBoost;
         double xPosition = lightningStart[0] + (lightningEnd[0] - lightningStart[0]) * pointProgress;
         double xOffset = xJitter;
         double[] point = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
            xPosition + xOffset, lightningStart[1] + (lightningEnd[1] - lightningStart[1]) * pointProgress, lightningStart[2] + (lightningEnd[2] - lightningStart[2]) * pointProgress + zJitter
         );
         lightningPoints[pointIndex] = point;
      }

      this.drawLightningRibbon(context, lightningPoints, 0.036, flashOpacity);
      double branchAngle = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(cycleIndex * 53 + 40);
      double[][] branchPoints = new double[5][];
      double[] branchStart = lightningPoints[3];
      branchPoints[0] = branchStart;

      for (int branchPointIndex = 1; branchPointIndex <= 4; branchPointIndex++) {
         double branchProgress = branchPointIndex / 4.0;
         branchPoints[branchPointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
            lightningPoints[3][0] + Math.cos(branchAngle) * 0.32 * branchProgress + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(cycleIndex * 53 + 41 + branchPointIndex) - 0.5) * 0.14,
            lightningPoints[3][1] - (lightningPoints[3][1] - 0.35) * branchProgress * 0.85,
            lightningPoints[3][2] + Math.sin(branchAngle) * 0.32 * branchProgress + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(cycleIndex * 53 + 51 + branchPointIndex) - 0.5) * 0.14
         );
      }

      this.drawLightningRibbon(context, branchPoints, 0.022, flashOpacity);
      double sparkX = particleSample.xOffset();
      double sparkZ = particleSample.zOffset();
      double zeroOffset = 0.0;
      double sparkOpacity = 0.55 * flashOpacity;
      int sparkColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(-1, sparkOpacity);
      int transparentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(context.primaryColor, 0.0);
      need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.drawRadialGradientDisk(context, sparkX, sparkZ, 0.55, 0.03, 10, zeroOffset, sparkColor, transparentColor);
   }

   private void drawLightningRibbon(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[][] lightningPoints, double halfWidth, double flashOpacity) {
      int baseColor = context.primaryColor;
      double blendFactor = 0.2;
      int innerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(-1, baseColor, blendFactor), flashOpacity);
      int outerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(context.primaryColor, 0.32 * flashOpacity);

      for (int segmentIndex = 0; segmentIndex < lightningPoints.length - 1; segmentIndex++) {
         double[] segmentStart = lightningPoints[segmentIndex];
         double[] segmentEnd = lightningPoints[segmentIndex + 1];
         double widthFade = 1.0 - 0.4 * segmentIndex / (lightningPoints.length - 1.0);

         for (int ribbonIndex = 0; ribbonIndex < 2; ribbonIndex++) {
            double baseRibbonWidth;
            if (ribbonIndex == 0) {
               baseRibbonWidth = halfWidth * 2.0;
            } else {
               baseRibbonWidth = halfWidth * 0.5;
            }

            double ribbonWidth = baseRibbonWidth * widthFade;
            int ribbonColor;
            if (ribbonIndex == 0) {
               ribbonColor = outerColor;
            } else {
               ribbonColor = innerColor;
            }

            context.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(segmentStart[0] - ribbonWidth, segmentStart[1], segmentStart[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(segmentStart[0] + ribbonWidth, segmentStart[1], segmentStart[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(segmentEnd[0] + ribbonWidth, segmentEnd[1], segmentEnd[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(segmentEnd[0] - ribbonWidth, segmentEnd[1], segmentEnd[2]),
               ribbonColor
            );
            context.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(segmentStart[0], segmentStart[1], segmentStart[2] - ribbonWidth),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(segmentStart[0], segmentStart[1], segmentStart[2] + ribbonWidth),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(segmentEnd[0], segmentEnd[1], segmentEnd[2] + ribbonWidth),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(segmentEnd[0], segmentEnd[1], segmentEnd[2] - ribbonWidth),
               ribbonColor
            );
         }
      }
   }
}
