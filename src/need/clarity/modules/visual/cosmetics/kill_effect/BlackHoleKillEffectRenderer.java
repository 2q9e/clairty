package need.clarity.modules.visual.cosmetics.kill_effect;

public final class BlackHoleKillEffectRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int PRIMARY_COLOR = 10837247;
   public static final int SECONDARY_COLOR = 16760952;
   private static final int BLACK_HOLE_SPHERE_LONGITUDE_SEGMENT_COUNT = 12;
   private static final int SPIRAL_ARM_COUNT = 6;
   private static final int DISK_SEGMENT_COUNT = 32;
   private static final int ACCRETION_ARM_COUNT = 4;
   private static final int GROUND_DISK_SEGMENT_COUNT = 20;
   private static final int ACCRETION_ARM_POINT_COUNT = 20;
   private static final int CLOUD_RING_SEGMENT_COUNT = 28;
   private static final int INNER_DISK_SEGMENT_COUNT = 16;
   private static final int DISK_SURFACE_LAYER_COUNT = 2;
   private static final int ACCRETION_RING_SEGMENT_COUNT = 24;
   private static final int BURST_RING_SEGMENT_COUNT = 24;
   private static final int BURST_PARTICLE_COUNT = 8;
   private static final int BLACK_HOLE_SPHERE_LATITUDE_SEGMENT_COUNT = 6;
   private static final int SPIRAL_PATH_SEGMENT_COUNT = 14;
   private static final int PARTICLE_STREAM_COUNT = 20;
   public static final int TRIANGLE_COUNT = 500;
   private final KillEffectSettings settings;

   public BlackHoleKillEffectRenderer() {
      this(need.clarity.modules.visual.cosmetics.kill_effect.KillEffectSettings.defaults());
   }

   public BlackHoleKillEffectRenderer(KillEffectSettings settings) {
      this.settings = settings;
   }

   private static double[][] createOrientationBasis(double[] direction) {
      double[] normalizedDirection;
      if (direction == null) {
         normalizedDirection = new double[]{0.0, 0.0, -1.0};
      } else {
         normalizedDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(direction);
      }

      double[] referenceAxis;
      if (Math.abs(normalizedDirection[1]) > 0.97) {
         referenceAxis = new double[]{1.0, 0.0, 0.0};
      } else {
         referenceAxis = new double[]{0.0, 1.0, 0.0};
      }

      double[] firstBasisAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(referenceAxis, normalizedDirection)
      );
      double[] secondBasisAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(normalizedDirection, firstBasisAxis);
      return new double[][]{firstBasisAxis, secondBasisAxis, normalizedDirection};
   }

   private static double[] pointOnPlane(double[][] basis, double angle, double radius) {
      double firstAxisOffset = Math.cos(angle) * radius;
      double secondAxisOffset = Math.sin(angle) * radius;
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
         basis[0][0] * firstAxisOffset + basis[1][0] * secondAxisOffset,
         basis[0][1] * firstAxisOffset + basis[1][1] * secondAxisOffset,
         basis[0][2] * firstAxisOffset + basis[1][2] * secondAxisOffset
      );
   }

   private static void drawBlackHoleAnnulus(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext,
      double[][] basis,
      double innerRadius,
      double outerRadius,
      int segmentCount,
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler
   ) {
      if (!(outerRadius <= innerRadius + 1.0E-6)) {
         for (int segment = 0; segment < segmentCount; segment++) {
            double startFraction = (double)segment / segmentCount;
            double endFraction = (double)(segment + 1) / segmentCount;
            double startAngle = startFraction * (Math.PI * 2);
            double endAngle = endFraction * (Math.PI * 2);
            renderContext.drawQuad(
               pointOnPlane(basis, startAngle, innerRadius),
               pointOnPlane(basis, startAngle, outerRadius),
               pointOnPlane(basis, endAngle, outerRadius),
               pointOnPlane(basis, endAngle, innerRadius),
               colorSampler.at(startFraction, 0.0),
               colorSampler.at(startFraction, 1.0),
               colorSampler.at(endFraction, 1.0),
               colorSampler.at(endFraction, 0.0)
            );
         }
      }
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double animationProgress = this.settings.ageProgress();
      double phase = this.settings.age();
      if (!(animationProgress >= 1.0)) {
         double effectScale = this.settings.height();
         double blackHoleRadius = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp(Math.pow(effectScale / 1.8, 0.6), 0.55, 2.6);
         double groundOffset;
         if (renderContext.getRenderScale() > 1.0E-6) {
            groundOffset = renderContext.getRenderScale();
         } else {
            groundOffset = 1.0;
         }

         KillEffectGroundFunction groundFunction = this.settings.ground();
         double rotationOffset = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(this.settings.seed() * 71 + 5) * (Math.PI * 2);
         double rotationDirection;
         if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(this.settings.seed() * 71 + 6) < 0.5) {
            rotationDirection = -1.0;
         } else {
            rotationDirection = 1.0;
         }

         double visibility = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(animationProgress / 0.06)
            * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((animationProgress - 0.94) / 0.06));
         double formationProgress = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(animationProgress / 0.16);
         double collapseProgress = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((animationProgress - 0.72) / 0.2);
         double accretionDiskRadius = 0.42 * blackHoleRadius * formationProgress * (1.0 - 0.92 * collapseProgress);
         double verticalOffset = 0.52 * effectScale + 0.3 * blackHoleRadius
            * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(animationProgress / 0.35);
         if (visibility > 0.004) {
            this.renderGroundAccretion(renderContext, groundFunction, blackHoleRadius, phase, rotationOffset, rotationDirection, visibility, formationProgress);
         }

         if (visibility > 0.004 && accretionDiskRadius > 0.01) {
            renderContext.pushTransform();
            renderContext.translate(0.0, verticalOffset, 0.0).rotateY(rotationOffset + 0.35 * phase).rotateX(0.42 + 0.1 * Math.sin(phase * 0.8));
            this.renderBlackHole(
               renderContext,
               groundOffset,
               blackHoleRadius,
               accretionDiskRadius,
               phase,
               animationProgress,
               rotationOffset,
               rotationDirection,
               visibility,
               formationProgress
            );
            renderContext.popTransform();
         }

         this.renderFinalBurst(renderContext, verticalOffset, blackHoleRadius, animationProgress);
      }
   }

   private void renderGroundAccretion(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext,
      KillEffectGroundFunction groundFunction,
      double blackHoleRadius,
      double phase,
      double rotationOffset,
      double rotationDirection,
      double visibility,
      double formationProgress
   ) {
      int primaryRgb = renderContext.primaryColor;
      int secondaryRgb = renderContext.secondaryColor;
      int brightPrimaryRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(renderContext.primaryColor, 0.9);
      double groundAlpha = 0.3 * visibility;
      double innerRadius = 0.03;
      double outerRadius = 1.6 * blackHoleRadius * formationProgress;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler groundColorSampler = (angleFraction, radialFraction) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         brightPrimaryRgb, groundAlpha * Math.pow(1.0 - radialFraction, 0.8)
      );
      need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.drawGroundDisk(
         renderContext, groundFunction, innerRadius, outerRadius, GROUND_DISK_SEGMENT_COUNT, groundColorSampler
      );
      double spiralAlpha = 0.5 * visibility;

      for (int spiral = 0; spiral < SPIRAL_ARM_COUNT; spiral++) {
         double startAngle = rotationOffset + (Math.PI * 2) * spiral / SPIRAL_ARM_COUNT;
         double[] spiralX = new double[SPIRAL_PATH_SEGMENT_COUNT + 1];
         double[] spiralZ = new double[SPIRAL_PATH_SEGMENT_COUNT + 1];
         double[] spiralWidth = new double[SPIRAL_PATH_SEGMENT_COUNT + 1];

         for (int point = 0; point <= SPIRAL_PATH_SEGMENT_COUNT; point++) {
            double progress = point / (double)SPIRAL_PATH_SEGMENT_COUNT;
            double radius = 3.6 * blackHoleRadius * formationProgress * (1.0 - 0.9 * progress);
            double angle = startAngle + rotationDirection * (phase * 0.8 + progress * 2.2 * Math.PI);
            spiralX[point] = radius * Math.cos(angle);
            spiralZ[point] = radius * Math.sin(angle);
            spiralWidth[point] = 0.1 * blackHoleRadius * (1.0 - 0.6 * progress);
         }

         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.drawGroundRibbon(
            renderContext,
            groundFunction,
            0.04,
            spiralX,
            spiralZ,
            spiralWidth,
            (angleFraction, progress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryRgb, secondaryRgb, progress),
               spiralAlpha * Math.sin(Math.PI * Math.pow(progress, 0.6))
            )
         );
      }
   }

   private void renderBlackHole(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext,
      double groundOffset,
      double blackHoleRadius,
      double diskRadius,
      double phase,
      double animationProgress,
      double rotationOffset,
      double rotationDirection,
      double visibility,
      double formationProgress
   ) {
      double[] cameraDirection = renderContext.getCameraPositionInLocalSpace();
      double[][] orientationBasis = createOrientationBasis(cameraDirection);
      double groundVisibility = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(cameraDirection, 0.0, 0.0, 0.0, groundOffset);
      int primaryRgb = renderContext.primaryColor;
      int secondaryRgb = renderContext.secondaryColor;
      int dimSecondaryRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(renderContext.secondaryColor, 0.75);
      double diskSurfaceOpacity = 0.2 * visibility * groundVisibility;
      double[][] diskBasis = orientationBasis;
      double diskTranslation = -0.1 * diskRadius;
      renderContext.pushTransform();
      renderContext.translate(orientationBasis[2][0] * diskTranslation, orientationBasis[2][1] * diskTranslation, orientationBasis[2][2] * diskTranslation);
      double diskRadiusOffset = 3.2 * diskRadius;

      for (int diskSegment = 0; diskSegment < INNER_DISK_SEGMENT_COUNT; diskSegment++) {
         double segmentStartFraction = diskSegment / (double)INNER_DISK_SEGMENT_COUNT;
         double segmentEndFraction = (diskSegment + 1) / (double)INNER_DISK_SEGMENT_COUNT;
         double[] diskCenter = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, 0.0);
         double segmentStartAngle = segmentStartFraction * (Math.PI * 2);
         double[] innerDiskPoint = pointOnPlane(diskBasis, segmentStartAngle, diskRadiusOffset);
         double[] outerDiskPoint = pointOnPlane(diskBasis, segmentEndFraction * (Math.PI * 2), diskRadiusOffset);
         int rimRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(secondaryRgb, diskSurfaceOpacity * 0.9);
         int transparentPrimaryRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(primaryRgb, 0.0);
         int transparentPrimaryRgbCopy = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(primaryRgb, 0.0);
         renderContext.drawTriangle(diskCenter, innerDiskPoint, outerDiskPoint, rimRgb, transparentPrimaryRgb, transparentPrimaryRgbCopy);
      }

      renderContext.popTransform();

      for (byte ringIndex = 0; ringIndex < 2; ringIndex += 1) {
         double ringProgress = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.wrapUnitInterval(phase * 0.55 + ringIndex * 0.5);
         double ringRadius = diskRadius * (1.6 + 4.2 * ringProgress);
         double ringOpacity = 0.28 * (1.0 - ringProgress) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ringProgress / 0.1) * visibility * groundVisibility * formationProgress;
         if (!(ringOpacity < 0.01)) {
            double ringHalfWidth = 0.06 * diskRadius * (1.0 + ringProgress);
            double ringInnerRadius = ringRadius - ringHalfWidth;
            double ringOuterRadius = ringRadius + ringHalfWidth;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler ringColorSampler = (angleFraction, radialFraction) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               primaryRgb, ringOpacity * (1.0 - Math.abs(2.0 * radialFraction - 1.0))
            );
            drawBlackHoleAnnulus(renderContext, orientationBasis, ringInnerRadius, ringOuterRadius, ACCRETION_RING_SEGMENT_COUNT, ringColorSampler);
         }
      }

      double innerDiskRingRadius = 1.55 * diskRadius;
      double outerDiskRingRadius = 3.9 * diskRadius;
      double[] diskLayerFractions = new double[3];
      double innerLayerFraction = 0.0;
      diskLayerFractions[0] = innerLayerFraction;
      double middleLayerFraction = 0.35;
      diskLayerFractions[1] = middleLayerFraction;
      double outerLayerFraction = 1.0;
      diskLayerFractions[2] = outerLayerFraction;
      double[] layerFractions = diskLayerFractions;
      double[][][] diskLayerPoints = new double[3][DISK_SEGMENT_COUNT + 1][];
      int[][] diskLayerColors = new int[3][DISK_SEGMENT_COUNT + 1];
      double diskRipplePhase = rotationOffset * 1.7;

      for (int layerIndex = 0; layerIndex < 3; layerIndex++) {
         double layerRadius = innerDiskRingRadius + (outerDiskRingRadius - innerDiskRingRadius) * layerFractions[layerIndex];
         int layerRgb;
         if (layerFractions[layerIndex] < 0.35) {
            layerRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(dimSecondaryRgb, secondaryRgb, layerFractions[layerIndex] / 0.35);
         } else {
            layerRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryRgb, primaryRgb, (layerFractions[layerIndex] - 0.35) / 0.65);
         }

         int layerColor = layerRgb;
         double layerOpacity;
         if (layerIndex == 0) {
            layerOpacity = 0.92;
         } else if (layerIndex == 1) {
            layerOpacity = 0.8;
         } else {
            layerOpacity = 0.0;
         }

         double layerAlpha = layerOpacity;

         for (int layerSegment = 0; layerSegment <= DISK_SEGMENT_COUNT; layerSegment++) {
            double segmentAngle = layerSegment % DISK_SEGMENT_COUNT / (double)DISK_SEGMENT_COUNT * (Math.PI * 2);
            diskLayerPoints[layerIndex][layerSegment] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(layerRadius * Math.cos(segmentAngle), 0.0, layerRadius * Math.sin(segmentAngle));
            double rippleAmount = 0.5 + 0.5 * Math.sin(2.0 * segmentAngle - rotationDirection * phase * (8.0 / (0.5 + layerFractions[layerIndex])) + 5.0 * layerFractions[layerIndex]);
            double waveModulation = 0.72 + 0.28 * Math.cos(segmentAngle - diskRipplePhase);
            double groundFade = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(cameraDirection, diskLayerPoints[layerIndex][layerSegment][0], diskLayerPoints[layerIndex][layerSegment][1], diskLayerPoints[layerIndex][layerSegment][2], groundOffset);
            int[] layerSegmentColors = diskLayerColors[layerIndex];
            double baseBrightness = 0.65;
            double rippleBrightness = 0.65 * rippleAmount;
            double waveBrightness = waveModulation;
            double combinedRippleBrightness = rippleBrightness * waveBrightness;
            double layerBrightness = baseBrightness + combinedRippleBrightness;
            int segmentRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(layerColor, layerBrightness), layerAlpha * (0.6 + 0.4 * rippleAmount) * visibility * groundFade
            );
            layerSegmentColors[layerSegment] = segmentRgb;
         }
      }

      boolean[] backFacingSegments = new boolean[DISK_SEGMENT_COUNT];

      for (byte segmentIndex = 0; segmentIndex < DISK_SEGMENT_COUNT; segmentIndex += 1) {
         if (cameraDirection == null) {
            backFacingSegments[segmentIndex] = true;
         } else {
            double[] surfacePoint = diskLayerPoints[1][segmentIndex];
            boolean isBackFacing;
            if (surfacePoint[0] * cameraDirection[0] + surfacePoint[1] * cameraDirection[1] + surfacePoint[2] * cameraDirection[2] < 0.0) {
               isBackFacing = true;
            } else {
               isBackFacing = false;
            }

            backFacingSegments[segmentIndex] = isBackFacing;
         }
      }

      this.drawDiskLayerSurface(renderContext, diskLayerPoints, diskLayerColors, backFacingSegments, true);
      this.renderJets(renderContext, cameraDirection, blackHoleRadius, diskRadius, phase, animationProgress, visibility, groundVisibility, true);
      int shadowRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryRgb, 0.2);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler blackHoleSurfaceSampler = (angleFraction, verticalFraction) -> {
         double polarAngle = (-Math.PI / 2) + Math.PI * verticalFraction;
         double azimuthAngle = angleFraction * (Math.PI * 2);
         double[] surfaceDirection = new double[3];
         double directionX = Math.cos(polarAngle) * Math.cos(azimuthAngle);
         surfaceDirection[0] = directionX;
         double directionY = Math.sin(polarAngle);
         surfaceDirection[1] = directionY;
         double directionZ = Math.cos(polarAngle) * Math.sin(azimuthAngle);
         surfaceDirection[2] = directionZ;
         double[] surfacePoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(diskRadius * surfaceDirection[0], diskRadius * surfaceDirection[1], diskRadius * surfaceDirection[2]);
         double surfaceOcclusion = renderContext.getCameraAlignment(surfacePoint, surfaceDirection);
         double sampledOcclusion = 1.0;
         double surfaceOcclusionValue = surfaceOcclusion;
         double shadowAmount = Math.pow(sampledOcclusion - surfaceOcclusionValue, 2.5) * 0.85;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(-16448760, shadowRgb, shadowAmount),
            0.97 * visibility * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(cameraDirection, surfacePoint[0], surfacePoint[1], surfacePoint[2], groundOffset)
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(
         renderContext,
         0.0,
         0.0,
         0.0,
         diskRadius,
         BLACK_HOLE_SPHERE_LONGITUDE_SEGMENT_COUNT,
         BLACK_HOLE_SPHERE_LATITUDE_SEGMENT_COUNT,
         blackHoleSurfaceSampler
      );
      double cloudOpacity = 0.95 * visibility * groundVisibility;
      double cloudInnerRadius = 1.1 * diskRadius;
      double cloudOuterRadius = 1.3 * diskRadius;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler cloudColorSampler = (angleFraction, radialFraction) -> {
         double edgeFade = Math.pow(Math.max(0.0, 1.0 - Math.abs(2.0 * radialFraction - 1.0)), 0.9);
         double surfaceOcclusion = 0.75 + 0.25 * Math.sin(phase * 2.0 + angleFraction * (Math.PI * 2) * 3.0);
         int cloudRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(dimSecondaryRgb, primaryRgb, radialFraction);
         double cloudOpacityAtSample = cloudOpacity * edgeFade;
         double cloudFlicker = surfaceOcclusion;
         double sampledCloudOpacity = cloudOpacityAtSample * cloudFlicker;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(cloudRgb, sampledCloudOpacity);
      };
      drawBlackHoleAnnulus(renderContext, orientationBasis, cloudInnerRadius, cloudOuterRadius, CLOUD_RING_SEGMENT_COUNT, cloudColorSampler);
      this.renderJets(renderContext, cameraDirection, blackHoleRadius, diskRadius, phase, animationProgress, visibility, groundVisibility, false);
      this.drawDiskLayerSurface(renderContext, diskLayerPoints, diskLayerColors, backFacingSegments, false);
      this.renderAccretionArms(
         renderContext,
         cameraDirection,
         groundOffset,
         blackHoleRadius,
         diskRadius,
         innerDiskRingRadius,
         outerDiskRingRadius,
         phase,
         rotationOffset,
         rotationDirection,
         visibility,
         dimSecondaryRgb,
         primaryRgb
      );
      this.renderParticleStream(
         renderContext,
         cameraDirection,
         groundOffset,
         blackHoleRadius,
         innerDiskRingRadius,
         outerDiskRingRadius,
         phase,
         rotationDirection,
         visibility,
         dimSecondaryRgb,
         primaryRgb
      );
   }

   private void drawDiskLayerSurface(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double[][][] layerPoints, int[][] layerColors, boolean[] backFacingSegments, boolean backFacingPass) {
      for (int segment = 0; segment < DISK_SEGMENT_COUNT; segment++) {
         if (backFacingSegments[segment] == backFacingPass) {
            for (int layerIndex = 0; layerIndex < DISK_SURFACE_LAYER_COUNT; layerIndex++) {
               renderContext.drawQuad(
                  layerPoints[layerIndex][segment],
                  layerPoints[layerIndex + 1][segment],
                  layerPoints[layerIndex + 1][segment + 1],
                  layerPoints[layerIndex][segment + 1],
                  layerColors[layerIndex][segment],
                  layerColors[layerIndex + 1][segment],
                  layerColors[layerIndex + 1][segment + 1],
                  layerColors[layerIndex][segment + 1]
               );
            }
         }
      }
   }

   private void renderJets(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext,
      double[] cameraDirection,
      double blackHoleRadius,
      double diskRadius,
      double phase,
      double animationProgress,
      double visibility,
      double groundVisibility,
      boolean backFacingPass
   ) {
      double jetVisibility = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((animationProgress - 0.12) / 0.1) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((animationProgress - 0.7) / 0.12));
      if (!(jetVisibility * visibility * groundVisibility < 0.01)) {
         int darkSecondaryRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(renderContext.secondaryColor, 0.5);
         int primaryRgb = renderContext.primaryColor;

         for (byte sideSign = -1; sideSign <= 1; sideSign += 2) {
            double sideWobble = 0.85 + 0.15 * Math.sin(phase * 9.0 + sideSign * 1.9) * Math.sin(phase * 5.3);
            double baseJetLength = 1.6;
            double wobbleScale = 1.4;
            double wobbleCopy = sideWobble;
            double wobbleDistance = wobbleScale * wobbleCopy;
            double jetLength = (baseJetLength + wobbleDistance) * blackHoleRadius * jetVisibility;
            boolean facesBack;
            if (cameraDirection != null && sideSign * cameraDirection[1] < 0.0) {
               facesBack = true;
            } else {
               facesBack = false;
            }

            boolean backFacing = facesBack;
            if (cameraDirection == null) {
               boolean defaultBackFacing;
               if (sideSign < 0) {
                  defaultBackFacing = true;
               } else {
                  defaultBackFacing = false;
               }

               backFacing = defaultBackFacing;
            }

            if (backFacing == backFacingPass) {
               double jetOpacity = 0.55 * jetVisibility * visibility * groundVisibility;
               double[] jetStart = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, sideSign * 0.9 * diskRadius, 0.0);
               double[] jetEnd = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, sideSign * (0.9 * diskRadius + jetLength), 0.0);
               double jetRadius = 0.28 * diskRadius;
               need.clarity.modules.visual.cosmetics.CosmeticColorSampler jetColorSampler = (progress, sampleProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(darkSecondaryRgb, primaryRgb, sampleProgress), jetOpacity * (1.0 - sampleProgress)
               );
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(renderContext, jetStart, jetEnd, jetRadius, 6, jetColorSampler);
               double[] highlightJetEnd = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, sideSign * (0.9 * diskRadius + jetLength * 1.15), 0.0);
               double highlightRadius = 0.11 * diskRadius;
               need.clarity.modules.visual.cosmetics.CosmeticColorSampler highlightColorSampler = (highlightAngle, highlightProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(darkSecondaryRgb, 0.5), Math.min(1.0, jetOpacity * 1.4) * (1.0 - 0.6 * highlightProgress)
               );
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(renderContext, jetStart, highlightJetEnd, highlightRadius, 4, highlightColorSampler);
            }
         }
      }
   }

   private void renderAccretionArms(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext,
      double[] cameraDirection,
      double groundOffset,
      double blackHoleRadius,
      double diskRadius,
      double innerRingRadius,
      double outerRingRadius,
      double phase,
      double rotationOffset,
      double rotationDirection,
      double visibility,
      int dimSecondaryRgb,
      int primaryRgb
   ) {
      for (int armIndex = 0; armIndex < ACCRETION_ARM_COUNT; armIndex++) {
         double armStartAngle = rotationOffset + (Math.PI * 2) * armIndex / ACCRETION_ARM_COUNT;
         double[][] armCenterline = new double[ACCRETION_ARM_POINT_COUNT + 1][];

         for (int pointIndex = 0; pointIndex <= ACCRETION_ARM_POINT_COUNT; pointIndex++) {
            double progress = pointIndex / (double)ACCRETION_ARM_POINT_COUNT;
            double radius = outerRingRadius * 1.9 + (innerRingRadius * 1.02 - outerRingRadius * 1.9) * progress;
            double angle = armStartAngle + rotationDirection * (phase * 1.1 + 8.168140899333462 * Math.pow(progress, 0.85));
            armCenterline[pointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(radius * Math.cos(angle), 0.0, radius * Math.sin(angle));
         }

         double[][] positiveEdge = new double[ACCRETION_ARM_POINT_COUNT + 1][];
         double[][] negativeEdge = new double[ACCRETION_ARM_POINT_COUNT + 1][];
         int[] vertexColors = new int[ACCRETION_ARM_POINT_COUNT + 1];

         for (int vertexIndex = 0; vertexIndex <= ACCRETION_ARM_POINT_COUNT; vertexIndex++) {
            double[] centerlinePoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalizedTangentAt(armCenterline, vertexIndex);
            double[] upDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 1.0, 0.0);
            double[] tangentDirection = centerlinePoint;
            double[] outwardDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(upDirection, tangentDirection));
            double progressAlongArm = vertexIndex / (double)ACCRETION_ARM_POINT_COUNT;
            double halfWidth = 0.05 * blackHoleRadius * (1.0 - 0.5 * progressAlongArm) * (0.6 + 0.4 * rampAnimation(progressAlongArm));
            positiveEdge[vertexIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(armCenterline[vertexIndex][0] + outwardDirection[0] * halfWidth, armCenterline[vertexIndex][1], armCenterline[vertexIndex][2] + outwardDirection[2] * halfWidth);
            negativeEdge[vertexIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(armCenterline[vertexIndex][0] - outwardDirection[0] * halfWidth, armCenterline[vertexIndex][1], armCenterline[vertexIndex][2] - outwardDirection[2] * halfWidth);
            double vertexOpacity = 0.6
               * visibility
               * Math.sin(Math.PI * Math.pow(progressAlongArm, 0.7))
               * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(cameraDirection, armCenterline[vertexIndex][0], armCenterline[vertexIndex][1], armCenterline[vertexIndex][2], groundOffset);
            int vertexRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryRgb, dimSecondaryRgb, progressAlongArm);
            double vertexOpacityCopy = vertexOpacity;
            int vertexColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(vertexRgb, vertexOpacityCopy);
            vertexColors[vertexIndex] = vertexColor;
         }

         for (byte armSegment = 0; armSegment < ACCRETION_ARM_POINT_COUNT; armSegment += 1) {
            renderContext.drawQuad(positiveEdge[armSegment], negativeEdge[armSegment], negativeEdge[armSegment + 1], positiveEdge[armSegment + 1], vertexColors[armSegment], vertexColors[armSegment], vertexColors[armSegment + 1], vertexColors[armSegment + 1]);
         }
      }
   }

   private static double rampAnimation(double progress) {
      return Math.min(1.0, progress * 2.0);
   }

   private void renderParticleStream(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext,
      double[] cameraDirection,
      double groundOffset,
      double blackHoleRadius,
      double innerRingRadius,
      double outerRingRadius,
      double phase,
      double rotationDirection,
      double visibility,
      int dimSecondaryRgb,
      int primaryRgb
   ) {
      for (int particleIndex = 0; particleIndex < PARTICLE_STREAM_COUNT; particleIndex++) {
         int randomSeed = this.settings.seed() * 97 + particleIndex * 19;
         double angularSpeed = 0.35 + 0.45 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 1);
         double phaseOffset = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 2);
         double startingAngle = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 3) * (Math.PI * 2);
         double speedVariation = angularSpeed;
         double progress = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.wrapUnitInterval(phase * speedVariation + phaseOffset);
         double radius = outerRingRadius * 1.8 + (innerRingRadius * 1.05 - outerRingRadius * 1.8) * Math.pow(progress, 1.15);
         double angle = startingAngle + rotationDirection * (phase * 0.9 + progress * 1.7 * Math.PI);
         double verticalJitter = (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 4) - 0.5) * 0.25 * radius * (1.0 - progress);
         double positionX = radius * Math.cos(angle);
         double positionY = verticalJitter;
         double positionZ = radius * Math.sin(angle);
         double[] particlePosition = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(positionX, positionY, positionZ);
         double[] tangentDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-rotationDirection * Math.sin(angle), 0.0, rotationDirection * Math.cos(angle));
         double particleLength = (0.05 + 0.32 * progress) * blackHoleRadius;
         double particleWidth = 0.02 * blackHoleRadius * (1.0 + progress);
         double particleOpacity = 0.9
            * visibility
            * Math.pow(Math.sin(Math.PI * progress), 0.9)
            * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(cameraDirection, particlePosition[0], particlePosition[1], particlePosition[2], groundOffset);
         if (!(particleOpacity < 0.03)) {
            double[] radialDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(Math.cos(angle), 0.0, Math.sin(angle));
            double[] innerPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particlePosition[0] - tangentDirection[0] * particleLength, particlePosition[1], particlePosition[2] - tangentDirection[2] * particleLength);
            double[] centerPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particlePosition[0] - tangentDirection[0] * particleLength * 0.5, particlePosition[1], particlePosition[2] - tangentDirection[2] * particleLength * 0.5);
            int primaryParticleRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(dimSecondaryRgb, particleOpacity);
            int secondaryParticleRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryRgb, dimSecondaryRgb, 0.5), particleOpacity * 0.6);
            int transparentParticleRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(primaryRgb, 0.0);
            double[] particleInnerPoint = innerPoint;
            double[] particleOuterPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(centerPoint[0] + radialDirection[0] * particleWidth, centerPoint[1], centerPoint[2] + radialDirection[2] * particleWidth);
            double[] otherParticlePoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(centerPoint[0] - radialDirection[0] * particleWidth, centerPoint[1], centerPoint[2] - radialDirection[2] * particleWidth);
            renderContext.drawQuad(particleInnerPoint, particleOuterPoint, particlePosition, otherParticlePoint, transparentParticleRgb, secondaryParticleRgb, primaryParticleRgb, secondaryParticleRgb);
         }
      }
   }

   private void renderFinalBurst(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double verticalOffset, double effectScale, double animationProgress) {
      if (!(animationProgress <= 0.9)) {
         double burstProgress = (animationProgress - 0.9) / 0.1;
         double burstOpacity = 0.9 * Math.pow(1.0 - burstProgress, 1.2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(burstProgress / 0.05);
         if (!(burstOpacity < 0.01)) {
            renderContext.pushTransform();
            renderContext.translate(0.0, verticalOffset, 0.0);
            double[][] orientationBasis = createOrientationBasis(renderContext.getCameraPositionInLocalSpace());
            double burstRadius = (0.25 + 1.7 * (1.0 - Math.pow(1.0 - burstProgress, 2.0))) * effectScale;
            double burstHalfWidth = 0.08 * effectScale * (1.0 - 0.5 * burstProgress);
            int darkSecondaryRgb = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(renderContext.secondaryColor, 0.85);
            int primaryRgb = renderContext.primaryColor;
            double burstInnerRadius = burstRadius - burstHalfWidth;
            double burstOuterRadius = burstRadius + burstHalfWidth;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler burstColorSampler = (angleFraction, radialFraction) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryRgb, darkSecondaryRgb, 1.0 - Math.abs(2.0 * radialFraction - 1.0)), burstOpacity * (1.0 - 0.5 * Math.abs(2.0 * radialFraction - 1.0))
            );
            drawBlackHoleAnnulus(renderContext, orientationBasis, burstInnerRadius, burstOuterRadius, BURST_RING_SEGMENT_COUNT, burstColorSampler);

            for (int burstParticle = 0; burstParticle < BURST_PARTICLE_COUNT; burstParticle++) {
               int randomSeed = this.settings.seed() * 83 + burstParticle * 31;
               double azimuth = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 1) * (Math.PI * 2);
               double elevation = Math.asin(2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 2) - 1.0);
               double[] direction = new double[3];
               double directionX = Math.cos(elevation) * Math.cos(azimuth);
               direction[0] = directionX;
               double directionY = Math.sin(elevation);
               direction[1] = directionY;
               double directionZ = Math.cos(elevation) * Math.sin(azimuth);
               direction[2] = directionZ;
               double particleStartDistance = 0.3 * burstRadius;
               double particleEndDistance = burstRadius * (1.05 + 0.35 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 3));
               double[] particleStart = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(direction[0] * particleStartDistance, direction[1] * particleStartDistance, direction[2] * particleStartDistance);
               double[] particleEnd = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(direction[0] * particleEndDistance, direction[1] * particleEndDistance, direction[2] * particleEndDistance);
               double particleRadius = 0.05 * effectScale;
               need.clarity.modules.visual.cosmetics.CosmeticColorSampler particleColorSampler = (angleFraction, radialFraction) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(darkSecondaryRgb, primaryRgb, radialFraction), 0.85 * burstOpacity * (1.0 - 0.6 * radialFraction)
               );
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(renderContext, particleStart, particleEnd, particleRadius, 3, particleColorSampler);
            }

            renderContext.popTransform();
         }
      }
   }
}
