package need.clarity.modules.visual.cosmetics.kill_effect;

public final class AscendKillEffectRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int PRIMARY_COLOR = 16763213;
   public static final int SECONDARY_COLOR = 16774876;
   static final int STAGE_COUNT = 4;
   static final int STAGE_RING_SEGMENT_COUNT = 24;
   static final int CONTOUR_SEGMENT_COUNT = 14;
   static final int CENTRAL_PLUME_SEGMENT_COUNT = 12;
   static final int ORBIT_PARTICLE_COUNT = 20;
   static final int GROUND_RING_SEGMENT_COUNT = 24;
   static final int OUTER_GLOW_SEGMENT_COUNT = 16;
   public static final int TRIANGLE_COUNT = 456;
   static final double[] STAGE_BASE_HEIGHTS;
   static final double[] STAGE_TOP_HEIGHTS;
   private final KillEffectSettings settings;

   public AscendKillEffectRenderer() {
      this(need.clarity.modules.visual.cosmetics.kill_effect.KillEffectSettings.defaults());
   }

   public AscendKillEffectRenderer(KillEffectSettings settings) {
      this.settings = settings;
   }

   static double stageStartProgress(int stageIndex) {
      return 0.12 + 0.07 * stageIndex;
   }

   public static double stageProgress(int stageIndex, double ageProgress) {
      return need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp(
         (ageProgress - stageStartProgress(stageIndex)) / (1.0 - stageStartProgress(stageIndex)), 0.0, 1.0
      );
   }

   private static double easeStageProgress(int stageIndex, double progress) {
      return 1.0 - Math.pow(1.0 - progress, 2.4 - 0.25 * stageIndex);
   }

   private static double stageActivationProgress(int stageIndex, double ageProgress) {
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((ageProgress - 0.015 * stageIndex) / 0.09);
   }

   static double effectRadiusForDimensions(double width, double height) {
      return 0.5 * width + 0.15 * height + 0.1;
   }

   private double[] computeStageGeometry(int stageIndex, double ageProgress, double easedAgeProgress, double radius, double groundY) {
      double entityHeight = this.settings.height();
      double verticalProgress = easeStageProgress(stageIndex, easedAgeProgress);
      double centerY = groundY + (STAGE_BASE_HEIGHTS[stageIndex] + (STAGE_TOP_HEIGHTS[stageIndex] - STAGE_BASE_HEIGHTS[stageIndex]) * verticalProgress) * entityHeight;
      double stageActivation = stageActivationProgress(stageIndex, ageProgress);
      double easedActivation = 1.0 - Math.pow(1.0 - stageActivation, 3.0);
      double stageRadius = radius * (1.0 - 0.07 * stageIndex);
      double radiusActivation = 0.3 + 0.7 * easedActivation;
      double animatedRadius = stageRadius
         * radiusActivation
         * (1.0 + 0.1 * Math.sin(Math.PI * Math.min(1.0, stageActivation)))
         * (1.0 - 0.62 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((easedAgeProgress - 0.25) / 0.75));
      double rotation = this.stageRotationAtProgress(stageIndex, ageProgress);
      double orbitRadius = 0.1 * radius * verticalProgress;
      return new double[] {
         centerY,
         animatedRadius,
         orbitRadius * Math.cos(rotation + 1.0),
         orbitRadius * Math.sin(rotation + 1.0)
      };
   }

   private double stageRotationAtProgress(int stageIndex, double ageProgress) {
      int seed = this.settings.seed() * 47 + stageIndex * 13;
      double rotationDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 2) < 0.5 ? -1.0 : 1.0;
      double initialRotation = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 1) * (Math.PI * 2);
      double rotationRate = rotationDirection * (0.8 + 0.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 3));
      return initialRotation + rotationRate * (Math.PI * 2) * ageProgress;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double ageProgress = this.settings.ageProgress();
      double particleProgress = this.settings.age();
      if (!(ageProgress >= 1.0)) {
         double entityWidth = this.settings.width();
         double entityHeight = this.settings.height();
         KillEffectGroundFunction groundFunction = this.settings.ground();
         double scaleFactor;
         if (context.getRenderScale() > 1.0E-6) {
            scaleFactor = context.getRenderScale();
         } else {
            scaleFactor = 1.0;
         }

         double normalizedScale = scaleFactor;
         double[] transform = context.getCameraPositionInLocalSpace();
         double effectRadius = effectRadiusForDimensions(entityWidth, entityHeight);
         double groundY = groundFunction.at(0.0, 0.0);
         int secondaryColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.secondaryColor, 0.55);
         int primaryColor = context.primaryColor;
         this.drawGroundRings(context, groundFunction, effectRadius, ageProgress, secondaryColor, primaryColor);
         double plumeTopY = groundY;

         for (int stageIndex = 0; stageIndex < STAGE_COUNT; stageIndex++) {
            double stageProgress = stageProgress(stageIndex, ageProgress);
            double stageActivation = stageActivationProgress(stageIndex, ageProgress)
               * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((stageProgress - 0.45) / 0.55));
            double[] stageGeometry = this.computeStageGeometry(stageIndex, ageProgress, stageProgress, effectRadius, groundY);
            if (stageIndex == 0 && stageActivation > 0.02) {
               plumeTopY = stageGeometry[0];
            }

            if (!(stageActivation < 0.01) && !(stageGeometry[1] < 0.001)) {
               int seed = this.settings.seed() * 47 + stageIndex * 13;
               double tiltDirection;
               if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 4) < 0.5) {
                  tiltDirection = -1.0;
               } else {
                  tiltDirection = 1.0;
               }

               double tilt = tiltDirection
                  * (0.12 + 0.22 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 5))
                  * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(stageProgress / 0.5);
               double ringRotation = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 6) * (Math.PI * 2)
                  + (1.5 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 7)) * (Math.PI * 2) * ageProgress;
               context.pushTransform();
               need.clarity.modules.visual.cosmetics.CosmeticRenderContext transformedContext = context.translate(
                  stageGeometry[2], stageGeometry[0], stageGeometry[3]
               ).rotateY(this.stageRotationAtProgress(stageIndex, ageProgress));
               transformedContext.rotateZ(tilt);
               this.drawStageRingAndPlume(
                  context,
                  stageGeometry[1],
                  stageActivation,
                  ringRotation,
                  normalizedScale,
                  stageGeometry[0] - groundY - 0.03,
                  secondaryColor,
                  primaryColor
               );
               context.popTransform();
            }
         }

         this.drawCentralPlume(context, transform, normalizedScale, effectRadius, groundY, plumeTopY, ageProgress, secondaryColor, primaryColor);
         this.drawOrbitParticles(context, transform, normalizedScale, effectRadius, groundY, particleProgress, ageProgress, secondaryColor);
      }
   }

   private static double[][] createBasisFromNormal(double[] normalVector) {
      double[] normal;
      if (normalVector == null) {
         normal = new double[3];
         double x = 0.0;
         normal[0] = x;
         double y = 0.0;
         normal[1] = y;
         double z = -1.0;
         normal[2] = z;
      } else {
         normal = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(normalVector);
      }

      double[] referenceAxis;
      if (Math.abs(normal[1]) > 0.97) {
         referenceAxis = new double[3];
         double x = 1.0;
         referenceAxis[0] = x;
         double y = 0.0;
         referenceAxis[1] = y;
         double z = 0.0;
         referenceAxis[2] = z;
      } else {
         referenceAxis = new double[3];
         double x = 0.0;
         referenceAxis[0] = x;
         double y = 1.0;
         referenceAxis[1] = y;
         double z = 0.0;
         referenceAxis[2] = z;
      }

      double[] firstBasis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(referenceAxis, normal)
      );
      double[][] basis = new double[][]{firstBasis, null, null};
      double[] secondBasis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(normal, firstBasis);
      basis[1] = secondBasis;
      basis[2] = normal;
      return basis;
   }

   private void drawStageRingAndPlume(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double radius,
      double opacity,
      double ringRotation,
      double normalizedScale,
      double plumeTopOffset,
      int secondaryColor,
      int primaryColor
   ) {
      double[] transform = context.getCameraPositionInLocalSpace();
      double plumeBaseWidth = 0.05 * radius + 0.01;
      double plumeHeight = 0.22 * radius + 0.03;
      double innerRingWidth = 0.7 * plumeBaseWidth + 0.012;
      double innerRadius = Math.max(0.0, radius - plumeBaseWidth);
      double outerRadius = radius + plumeBaseWidth;
      double plumeOuterRadius = outerRadius + plumeHeight;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler plumeColorSampler = (angleProgress, heightProgress) -> {
         double sampleRadius = outerRadius + heightProgress * plumeHeight;
         double angle = angleProgress * (Math.PI * 2);
         double brightness = opacity
            * 0.34
            * Math.pow(1.0 - heightProgress, 1.6)
            * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(
               transform, sampleRadius * Math.cos(angle), 0.0, sampleRadius * Math.sin(angle), normalizedScale
            );
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, secondaryColor, 0.25 * (1.0 - heightProgress)),
            brightness
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, 0.0, outerRadius, plumeOuterRadius, STAGE_RING_SEGMENT_COUNT, plumeColorSampler);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler ringColorSampler = (angleProgress, radialProgress) -> {
         double sampleRadius = innerRadius + radialProgress * (outerRadius - innerRadius);
         double angle = angleProgress * (Math.PI * 2);
         double angularBrightness = 0.62 + 0.38 * Math.pow(0.5 + 0.5 * Math.cos(angle - ringRotation), 1.5);
         double brightness = opacity
            * angularBrightness
            * (0.62 + 0.38 * (1.0 - radialProgress))
            * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(
               transform, sampleRadius * Math.cos(angle), 0.0, sampleRadius * Math.sin(angle), normalizedScale
            );
         int color = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            secondaryColor, primaryColor, need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(radialProgress * 1.1)
         );
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(color, brightness);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, 0.0, innerRadius, outerRadius, STAGE_RING_SEGMENT_COUNT, ringColorSampler);
      double spokeRadius = radius + 0.4 * plumeBaseWidth;
      double innerRingOffset = -innerRingWidth;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler spokeColorSampler = (angleProgress, radialProgress) -> {
         double angle = angleProgress * (Math.PI * 2);
         double angularBrightness = 0.62 + 0.38 * Math.pow(0.5 + 0.5 * Math.cos(angle - ringRotation), 1.5);
         double brightness = opacity
            * 0.55
            * angularBrightness
            * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(
               transform, spokeRadius * Math.cos(angle), 0.0, spokeRadius * Math.sin(angle), normalizedScale
            );
         int color = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, 0.45);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(color, brightness);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(
         context, innerRingOffset, innerRingWidth, spokeRadius, spokeRadius, STAGE_RING_SEGMENT_COUNT, spokeColorSampler, false, false
      );
      double surfaceOrientationFade = 1.0
         - context.getCameraAlignment(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, 0.0),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 1.0, 0.0)
         );
      double contourOpacity = opacity
         * (0.07 + 0.2 * surfaceOrientationFade * surfaceOrientationFade)
         * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(transform, 0.0, 0.0, 0.0, normalizedScale);
      if (contourOpacity > 0.01 && plumeTopOffset > 0.05) {
         double[][] basis = createBasisFromNormal(transform);
         double contourRadius = Math.min(1.05 * radius, plumeTopOffset);
         double[][] contourVertices = new double[CONTOUR_SEGMENT_COUNT + 1][];

         for (int vertexIndex = 0; vertexIndex <= CONTOUR_SEGMENT_COUNT; vertexIndex++) {
            double angle = vertexIndex % CONTOUR_SEGMENT_COUNT / (double)CONTOUR_SEGMENT_COUNT * (Math.PI * 2);
            double firstOffset = Math.cos(angle) * contourRadius;
            double secondOffset = Math.sin(angle) * contourRadius;
            contourVertices[vertexIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
               basis[0][0] * firstOffset + basis[1][0] * secondOffset,
               basis[0][1] * firstOffset + basis[1][1] * secondOffset,
               basis[0][2] * firstOffset + basis[1][2] * secondOffset
            );
         }

         int contourColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(secondaryColor, contourOpacity);
         int transparentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(primaryColor, 0.0);
         double[] origin = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, 0.0);

         for (int segmentIndex = 0; segmentIndex < CONTOUR_SEGMENT_COUNT; segmentIndex++) {
            context.drawTriangle(origin, contourVertices[segmentIndex], contourVertices[segmentIndex + 1], contourColor, transparentColor, transparentColor);
         }
      }
   }

   private void drawCentralPlume(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double[] transform,
      double normalizedScale,
      double effectRadius,
      double groundY,
      double plumeTopY,
      double ageProgress,
      int secondaryColor,
      int primaryColor
   ) {
         double plumeOpacity = 0.85
         * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ageProgress / 0.06)
         * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((ageProgress - 0.62) / 0.33))
         * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(
            transform, 0.0, 0.5 * this.settings.height(), 0.0, normalizedScale
         );
      double plumeBaseY = groundY + 0.03;
      if (!(plumeOpacity < 0.01) && !(plumeTopY <= plumeBaseY + 0.1)) {
         int plumeCoreColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, 0.45), 0.2 * plumeOpacity
         );
         int plumeEdgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(primaryColor, 0.035 * plumeOpacity);
         double plumeBaseRadius = 0.7 * effectRadius;
         double plumeTopRadius = 0.45 * effectRadius;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler plumeColorSampler = (angleProgress, heightProgress) ->
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(plumeCoreColor, plumeEdgeColor, heightProgress);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(
            context, plumeBaseY, plumeTopY, plumeBaseRadius, plumeTopRadius, CENTRAL_PLUME_SEGMENT_COUNT, plumeColorSampler, false, false
         );
      }
   }

   private void drawGroundRings(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      KillEffectGroundFunction groundFunction,
      double effectRadius,
      double ageProgress,
      int secondaryColor,
      int primaryColor
   ) {
      double groundRingOpacity = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ageProgress / 0.04)
         * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((ageProgress - 0.3) / 0.35));
      if (!(groundRingOpacity < 0.01)) {
         double expansionProgress = 1.0 - Math.pow(1.0 - Math.min(1.0, ageProgress / 0.4), 2.0);
         double groundRingRadius = effectRadius * (0.85 + 0.45 * expansionProgress);
         double ringHalfWidth = 0.05 * effectRadius + 0.02;
         double ringInnerRadius = Math.max(0.0, groundRingRadius - ringHalfWidth);
         double ringOuterRadius = groundRingRadius + ringHalfWidth;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler groundRingColorSampler = (angleProgress, radialProgress) -> {
            double radialOpacity = Math.pow(Math.max(0.0, 1.0 - Math.abs(radialProgress - 0.5) / 0.5), 0.9);
            int color = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, radialProgress);
            double opacity = 0.85 * groundRingOpacity * radialOpacity;
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(color, opacity);
         };
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.drawGroundAnnulus(
            context, groundFunction, 0.04, ringInnerRadius, ringOuterRadius, GROUND_RING_SEGMENT_COUNT, groundRingColorSampler
         );
         double outerGlowRadius = 1.25 * effectRadius;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler outerGlowColorSampler = (angleProgress, radialProgress) ->
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, radialProgress),
               0.34 * groundRingOpacity * Math.pow(1.0 - radialProgress, 1.4)
            );
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.drawGroundDisk(
            context, groundFunction, 0.03, outerGlowRadius, OUTER_GLOW_SEGMENT_COUNT, outerGlowColorSampler
         );
      }
   }

   private void drawOrbitParticles(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double[] transform,
      double normalizedScale,
      double effectRadius,
      double groundY,
      double particleProgress,
      double ageProgress,
      int secondaryColor
   ) {
      double entityHeight = this.settings.height();
      double particleScale = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp(
         Math.sqrt(effectRadius / 0.67), 0.6, 3.5
      );

      for (int particleIndex = 0; particleIndex < ORBIT_PARTICLE_COUNT; particleIndex++) {
         int seed = this.settings.seed() * 53 + particleIndex * 17;
         int stageIndex = particleIndex % STAGE_COUNT;
         double particleAge = stageProgress(stageIndex, ageProgress)
            - (0.03 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 1));
         if (!(particleAge <= 0.0)) {
            double[] stageGeometry = this.computeStageGeometry(stageIndex, ageProgress, particleAge, effectRadius, groundY);
            double initialOrbitRotation = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 2) * (Math.PI * 2);
            double orbitDirection;
            if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 3) < 0.5) {
               orbitDirection = -1.0;
            } else {
               orbitDirection = 1.0;
            }

            double orbitRate = 0.4 + 0.4 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 4);
            double orbitRotation = initialOrbitRotation + orbitDirection * orbitRate * (Math.PI * 2) * ageProgress;
            double orbitRadius = (0.25 + 0.8 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 5)) * stageGeometry[1];
            double particleX = stageGeometry[2] + orbitRadius * Math.cos(orbitRotation);
            double particleZ = stageGeometry[3] + orbitRadius * Math.sin(orbitRotation);
            double particleY = stageGeometry[0]
               + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 6) - 0.65) * 0.1 * entityHeight;
            double flicker = Math.pow(
               0.5
                  + 0.5
                     * Math.sin(
                        particleProgress * (5.0 + 6.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 7))
                           + (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 8)
                     ),
               2.0
            );
            double particleOpacity = 0.95
               * (0.25 + 0.75 * flicker)
               * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(particleAge / 0.1)
               * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((particleAge - 0.6) / 0.4))
               * stageActivationProgress(stageIndex, ageProgress)
               * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((ageProgress - 0.8) / 0.2))
               * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(
                  transform, particleX, particleY, particleZ, normalizedScale
               );
            if (!(particleOpacity < 0.04)) {
               double particleWidth = 0.045
                  * particleScale
                  * (0.6 + 0.8 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 9))
                  * (1.0 - 0.4 * particleAge);
               double particleHeight = particleWidth * 1.7;
               int particleColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
                     secondaryColor, context.primaryColor, 0.25 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 10)
                  ),
                  particleOpacity
               );
               context.drawQuad(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX - particleWidth, particleY, particleZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY - particleHeight, particleZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX + particleWidth, particleY, particleZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY + particleHeight, particleZ),
                  particleColor
               );
               context.drawQuad(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY, particleZ - particleWidth),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY - particleHeight, particleZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY, particleZ + particleWidth),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY + particleHeight, particleZ),
                  particleColor
               );
               context.drawQuad(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX - particleHeight, particleY, particleZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY, particleZ - particleWidth),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX + particleHeight, particleY, particleZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY, particleZ + particleWidth),
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleAlpha(particleColor, 0.6)
               );
            }
         }
      }
   }

   static {
      double[] stageBaseHeights = new double[STAGE_COUNT];
      double firstStageBaseHeight = 0.8;
      stageBaseHeights[0] = firstStageBaseHeight;
      double secondStageBaseHeight = 0.64;
      stageBaseHeights[1] = secondStageBaseHeight;
      double thirdStageBaseHeight = 0.48;
      stageBaseHeights[2] = thirdStageBaseHeight;
      double fourthStageBaseHeight = 0.32;
      stageBaseHeights[3] = fourthStageBaseHeight;
      STAGE_BASE_HEIGHTS = stageBaseHeights;
      double[] stageTopHeights = new double[STAGE_COUNT];
      double firstStageTopHeight = 3.0;
      stageTopHeights[0] = firstStageTopHeight;
      double secondStageTopHeight = 2.83;
      stageTopHeights[1] = secondStageTopHeight;
      double thirdStageTopHeight = 2.67;
      stageTopHeights[2] = thirdStageTopHeight;
      double fourthStageTopHeight = 2.5;
      stageTopHeights[3] = fourthStageTopHeight;
      STAGE_TOP_HEIGHTS = stageTopHeights;
   }
}
