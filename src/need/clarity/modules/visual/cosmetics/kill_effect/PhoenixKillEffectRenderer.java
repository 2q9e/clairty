package need.clarity.modules.visual.cosmetics.kill_effect;

import java.util.function.DoubleUnaryOperator;

public final class PhoenixKillEffectRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int PRIMARY_COLOR = 16738842;
   public static final int SECONDARY_COLOR = 16773280;
   public static final int FEATHER_PATH_SEGMENT_COUNT = 7;
   static final int BODY_TUBE_SEGMENT_COUNT = 6;
   static final int BODY_CENTERLINE_POINT_COUNT = 5;
   static final int NECK_TUBE_SEGMENT_COUNT = 5;
   static final int NECK_CENTERLINE_POINT_COUNT = 4;
   static final int BEAK_LONGITUDE_SEGMENT_COUNT = 6;
   static final int BEAK_LATITUDE_SEGMENT_COUNT = 3;
   static final int CREST_TUBE_SEGMENT_COUNT = 4;
   static final int VECTOR_COMPONENT_COUNT = 3;
   static final int BASE_ORBIT_COUNT = 2;
   static final int TAIL_FEATHER_COUNT = 7;
   static final int FEATHER_PATH_POINT_COUNT = 8;
   static final int INNER_WING_FEATHER_COUNT = 7;
   static final int ACCENT_FEATHER_COUNT = 6;
   static final int CREST_COUNT = 3;
   static final int WING_TUBE_SEGMENT_COUNT = 4;
   static final int GROUND_RING_SEGMENT_COUNT = 16;
   static final int WAVE_RING_SEGMENT_COUNT = 28;
   static final int GROUND_PULSE_SEGMENT_COUNT = 16;
   static final int GROUND_GLOW_SEGMENT_COUNT = 14;
   static final int FLAME_RING_SEGMENT_COUNT = 14;
   static final int EMBER_COUNT = 22;
   static final int SPARK_COUNT = 8;
   public static final int TRIANGLE_COUNT = 386;
   private final KillEffectSettings settings;

   public static int orbitCount(int seed) {
      byte branch;
      if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed * 67 + 4) < 0.5) {
         branch = 0;
      } else {
         branch = 1;
      }

      return BASE_ORBIT_COUNT + branch;
   }

   public static double bodyBobAtProgress(double progress, int seed) {
      double cycleProgress = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp((progress - 0.12) / 0.78, 0.0, 1.0);
      double fadeProgress = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((progress - 0.8) / 0.15);
      return (0.12 + 0.62 * Math.cos((Math.PI * 2) * orbitCount(seed) * cycleProgress)) * (1.0 - fadeProgress) + 0.15 * fadeProgress;
   }

   public PhoenixKillEffectRenderer() {
      this(need.clarity.modules.visual.cosmetics.kill_effect.KillEffectSettings.defaults());
   }

   public PhoenixKillEffectRenderer(KillEffectSettings settings) {
      this.settings = settings;
   }

   private static double[] offsetVector(double[] origin, double[] direction, double distance) {
      double[] result = new double[VECTOR_COMPONENT_COUNT];
      double x = origin[0] + direction[0] * distance;
      result[0] = x;
      double y = origin[1] + direction[1] * distance;
      result[1] = y;
      double z = origin[2] + direction[2] * distance;
      result[2] = z;
      return result;
   }

   private static double[] weightedVectorSum(double[] firstVector, double firstWeight, double[] secondVector, double secondWeight) {
      double[] result = new double[VECTOR_COMPONENT_COUNT];
      double x = firstVector[0] * firstWeight + secondVector[0] * secondWeight;
      result[0] = x;
      double y = firstVector[1] * firstWeight + secondVector[1] * secondWeight;
      result[1] = y;
      double z = firstVector[2] * firstWeight + secondVector[2] * secondWeight;
      result[2] = z;
      return result;
   }

   private static double[] normalizeOr(double[] vector, double[] fallback) {
      double length = Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.dotProduct(vector, vector));
      double[] normalized;
      if (length < 1.0E-9) {
         normalized = fallback;
      } else {
         normalized = new double[VECTOR_COMPONENT_COUNT];
         double x = vector[0] / length;
         normalized[0] = x;
         double y = vector[1] / length;
         normalized[1] = y;
         double z = vector[2] / length;
         normalized[2] = z;
      }

      return normalized;
   }

   static double[] orientationAnglesFor(double[] forward, double[] position) {
      double yaw = Math.atan2(position[0], position[2]);
      double pitch = Math.asin(need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp(-position[1], -1.0, 1.0));
      double cosYaw = Math.cos(yaw);
      double sinYaw = Math.sin(yaw);
      double cosPitch = Math.cos(pitch);
      double sinPitch = Math.sin(pitch);
      double rotatedX = cosYaw * forward[0] - sinYaw * forward[2];
      double rotatedY = forward[1];
      double rotatedZ = sinYaw * forward[0] + cosYaw * forward[2];
      double horizontalComponent = rotatedX;
      cosPitch = cosPitch * rotatedY + sinPitch * rotatedZ;
      double[] angles = new double[]{yaw, pitch, 0.0};
      double roll = Math.atan2(cosPitch, horizontalComponent);
      angles[2] = roll;
      return angles;
   }

   private double effectScale() {
      return Math.max(0.1, 0.95 * this.settings.height() + 0.25 * this.settings.width());
   }

   private double[] positionAtProgress(double progress, double height, double groundHeight) {
      double baseHeight = this.settings.height();
      double riseProgress = progress * progress * (1.7 - 0.7 * progress);
      double horizontalRadius = 1.15 * height * Math.pow(progress, 1.4);
      double orbitAngle = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(this.settings.seed() * 67 + 1) * (Math.PI * 2);
      double orbitDirection;
      if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(this.settings.seed() * 67 + 2) < 0.5) {
         orbitDirection = -1.0;
      } else {
         orbitDirection = 1.0;
      }

      double orbitSpeed = 0.9;
      double rotation = orbitDirection * orbitSpeed * Math.PI * progress;
      double angle = orbitAngle + rotation;
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(horizontalRadius * Math.cos(angle), groundHeight + 0.5 * baseHeight + (2.6 * baseHeight + height) * riseProgress, horizontalRadius * Math.sin(angle));
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double ageProgress = this.settings.ageProgress();
      double elapsedAge = this.settings.age();
      if (!(ageProgress >= 1.0)) {
         double effectHeight = this.effectScale();
         KillEffectGroundFunction groundFunction = this.settings.ground();
         double groundLevel = groundFunction.at(0.0, 0.0);
         double renderScale;
         if (renderContext.getRenderScale() > 1.0E-6) {
            renderScale = renderContext.getRenderScale();
         } else {
            renderScale = 1.0;
         }

         double[] referencePosition = renderContext.getCameraPositionInLocalSpace();
         int shadowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(renderContext.secondaryColor, 0.8);
         int secondaryColor = renderContext.secondaryColor;
         int primaryColor = renderContext.primaryColor;
         double revealProgress = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ageProgress / 0.04);
         drawGroundEffects(renderContext, groundFunction, effectHeight, ageProgress, shadowColor, secondaryColor, primaryColor);
         if (!(revealProgress < 0.01)) {
            double bodyScale = effectHeight * (0.55 + 0.45 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ageProgress / 0.12));
            double[] bodyPosition = this.positionAtProgress(ageProgress, effectHeight, groundLevel);
            double headProgress = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp((bodyPosition[1] - groundLevel - 0.3 * bodyScale) / (1.6 * bodyScale), 0.15, 1.0);
            double initialHeadingAngle = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(this.settings.seed() * 67 + 3) * (Math.PI * 2);
            double[] fallbackDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(Math.cos(initialHeadingAngle), 0.0, Math.sin(initialHeadingAngle));
            double[] targetDirection = fallbackDirection;
            double targetInfluence = 0.0;
            double[] groundFacingDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-Math.cos(initialHeadingAngle), 0.25, -Math.sin(initialHeadingAngle));
            if (referencePosition != null) {
               double targetDx = referencePosition[0] - bodyPosition[0];
               double targetDy = referencePosition[1] - bodyPosition[1];
               double targetDz = referencePosition[2] - bodyPosition[2];
               double horizontalTargetDistance = Math.hypot(targetDx, targetDz);
               targetInfluence = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp(horizontalTargetDistance / 1.5, 0.0, 1.0);
               if (horizontalTargetDistance > 1.0E-6) {
                  targetDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-targetDx / horizontalTargetDistance, 0.0, -targetDz / horizontalTargetDistance);
               }

               groundFacingDirection = normalizeOr(need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(targetDx, targetDy, targetDz), groundFacingDirection);
            }

            double[] nextPathPosition = this.positionAtProgress(Math.min(1.0, ageProgress + 0.01), effectHeight, groundLevel);
            double[] previousPathPosition = this.positionAtProgress(Math.max(0.0, ageProgress - 0.01), effectHeight, groundLevel);
            double[] pathDirection = normalizeOr(need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(nextPathPosition[0] - previousPathPosition[0], 0.0, nextPathPosition[2] - previousPathPosition[2]), fallbackDirection);
            double[] weightedTargetDirection = weightedVectorSum(targetDirection, targetInfluence, fallbackDirection, 1.0 - targetInfluence);
            double targetDirectionWeight = 0.62;
            double[] pathTangent = pathDirection;
            double pathDirectionWeight = 0.38;
            double[] bodyDirection = normalizeOr(weightedVectorSum(weightedTargetDirection, targetDirectionWeight, pathTangent, pathDirectionWeight), fallbackDirection);
            double bodyPitch = 1.15 - 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ageProgress);
            double[] bodyAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(bodyDirection[0] * Math.cos(bodyPitch), Math.sin(bodyPitch), bodyDirection[2] * Math.cos(bodyPitch));
            double[] lateralAxis = normalizeOr(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 1.0, 0.0), bodyAxis),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(1.0, 0.0, 0.0)
            );
            double[] upwardAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(bodyAxis, lateralAxis);
            double[] facingAxis = normalizeOr(weightedVectorSum(groundFacingDirection, 0.8, upwardAxis, 0.2), upwardAxis);
            double[] verticalAxis = normalizeOr(
               offsetVector(bodyAxis, facingAxis, -need.clarity.modules.visual.cosmetics.CosmeticGeometry.dotProduct(bodyAxis, facingAxis)),
               normalizeOr(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(facingAxis, need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(1.0, 0.0, 0.0)),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, 1.0)
               )
            );
            double[] sideAxis = normalizeOr(need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(facingAxis, verticalAxis), need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(1.0, 0.0, 0.0));
            double[] orientationAngles = orientationAnglesFor(sideAxis, verticalAxis);
            double bodyRiseProgress = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((ageProgress - 0.02) / 0.16);
            double minimumLift = 1.3 * bodyScale * headProgress * (Math.max(0.0, verticalAxis[1]) + 0.25);
            double baseLiftFactor = 0.35;
            double progressLiftFactor = 0.8;
            double scaledRiseProgress = progressLiftFactor * bodyRiseProgress;
            double liftFactor = baseLiftFactor + scaledRiseProgress;
            double requiredClearance = bodyScale * liftFactor * Math.abs(sideAxis[1]) + 0.25 * bodyScale * Math.abs(facingAxis[1]) + 1.3 * bodyScale * Math.max(0.0, verticalAxis[1]);
            double minimumClearance = 0.0;
            double clearance = requiredClearance;
            double maximumClearance = Math.max(minimumLift, clearance);
            double groundCorrection = groundLevel + maximumClearance + 0.03 - bodyPosition[1];
            double positionCorrection = Math.max(minimumClearance, groundCorrection);
            if (positionCorrection > 0.0) {
               bodyPosition = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(bodyPosition[0], bodyPosition[1] + positionCorrection, bodyPosition[2]);
            }

            int orbitCount = orbitCount(this.settings.seed());
            double movementBlend = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((ageProgress - 0.02) / 0.16);
            double orbitTransition = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp((ageProgress - 0.12) / 0.78, 0.0, 1.0);
            double orbitRadians = (Math.PI * 2) * orbitCount;
            double orbitProgress = orbitTransition;
            double orbitAngle = orbitRadians * orbitProgress;
            double endFade = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((ageProgress - 0.8) / 0.15);
            double bodyBob = 0.95 * (1.0 - movementBlend) + bodyBobAtProgress(ageProgress, this.settings.seed()) * movementBlend;
            double angularVelocity;
            if (ageProgress > 0.12 && ageProgress < 0.9) {
               angularVelocity = -0.62 * Math.sin(orbitAngle) * (Math.PI * 2) * orbitCount / 0.78 * movementBlend * (1.0 - endFade);
            } else {
               angularVelocity = 0.0;
            }

            double verticalBob = 0.03 * bodyScale * Math.cos(orbitAngle) * movementBlend * (1.0 - endFade);
            double wingSpread = 1.3 - 1.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((ageProgress - 0.5) / 0.5);
            double detailOpacity = revealProgress * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((ageProgress - 0.8) / 0.2));
            double contextVisibility = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(referencePosition, bodyPosition[0], bodyPosition[1], bodyPosition[2], renderScale);
            drawGroundHalo(renderContext, bodyPosition, bodyScale, groundLevel, ageProgress, shadowColor, primaryColor, contextVisibility);
            drawFlameRing(renderContext, bodyPosition, bodyScale, groundLevel, groundFacingDirection, ageProgress, detailOpacity * contextVisibility, shadowColor, primaryColor);
            renderContext.pushTransform();
            double positionX = bodyPosition[0];
            double positionY = bodyPosition[1];
            double verticalOffset = verticalBob;
            double adjustedPositionY = positionY + verticalOffset;
            double positionZ = bodyPosition[2];
            renderContext.translate(positionX, adjustedPositionY, positionZ).rotateY(orientationAngles[0]).rotateX(orientationAngles[1]).rotateZ(orientationAngles[2]);
            double[] renderDirection = renderContext.getCameraPositionInLocalSpace();
            drawPhoenixBody(renderContext, bodyScale, detailOpacity * contextVisibility, shadowColor, secondaryColor, primaryColor, renderDirection, renderScale);
            drawTailFeathers(renderContext, bodyScale, headProgress, elapsedAge, revealProgress * contextVisibility, wingSpread, shadowColor, secondaryColor, primaryColor, renderDirection, renderScale);
            drawWings(renderContext, 1.0, bodyScale, movementBlend, bodyBob, angularVelocity, elapsedAge, revealProgress * contextVisibility, wingSpread, shadowColor, secondaryColor, primaryColor, renderDirection, renderScale);
            drawWings(renderContext, -1.0, bodyScale, movementBlend, bodyBob, angularVelocity, elapsedAge, revealProgress * contextVisibility, wingSpread, shadowColor, secondaryColor, primaryColor, renderDirection, renderScale);
            renderContext.popTransform();
            drawEmbers(renderContext, referencePosition, groundFunction, effectHeight, groundLevel, elapsedAge, ageProgress, shadowColor, primaryColor, renderScale);
         }
      }
   }

   private static double ribbonWidthFactor(double progress) {
      double widthFactor;
      if (progress < 0.3) {
         widthFactor = 0.35 + 0.65 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(progress / 0.3);
      } else {
         widthFactor = 1.0 - 0.97 * Math.pow((progress - 0.3) / 0.7, 1.4);
      }

      return widthFactor;
   }

   private void drawTaperedRibbon(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext,
      double[] startPoint,
      double[] forwardDirection,
      double length,
      double width,
      double[] initialNormal,
      double[] curveDirection,
      double curveAmount,
      int segmentCount,
      double opacity,
      double visibleThrough,
      int startColor,
      int middleColor,
      int endColor,
      double[] referencePosition,
      double renderScale
   ) {
      if (!(opacity < 0.01) && !(length < 1.0E-4)) {
         double[][] centerlinePoints = new double[segmentCount + 1][];

         for (int pointIndex = 0; pointIndex <= segmentCount; pointIndex++) {
            double progress = (double)pointIndex / segmentCount;
            centerlinePoints[pointIndex] = offsetVector(offsetVector(startPoint, forwardDirection, length * progress), curveDirection, curveAmount * length * progress * progress);
         }

         double visibility = opacity * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(referencePosition, centerlinePoints[segmentCount / 2][0], centerlinePoints[segmentCount / 2][1], centerlinePoints[segmentCount / 2][2], renderScale);
         if (!(visibility < 0.01)) {
            double[][] leftEdgePoints = new double[segmentCount + 1][];
            double[][] rightEdgePoints = new double[segmentCount + 1][];
            int[] segmentColors = new int[segmentCount + 1];

            for (int pointIndex = 0; pointIndex <= segmentCount; pointIndex++) {
               double segmentProgress = (double)pointIndex / segmentCount;
               double[] tangent = normalizeOr(need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(centerlinePoints[Math.min(pointIndex + 1, segmentCount)], centerlinePoints[Math.max(pointIndex - 1, 0)]), forwardDirection);
               double[] sideNormal = normalizeOr(
                  offsetVector(initialNormal, tangent, -need.clarity.modules.visual.cosmetics.CosmeticGeometry.dotProduct(initialNormal, tangent)),
                  normalizeOr(
                     need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(tangent, need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 1.0, 0.0)),
                     need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(1.0, 0.0, 0.0)
                  )
               );
               double halfWidth = 0.5 * width * ribbonWidthFactor(segmentProgress);
               leftEdgePoints[pointIndex] = offsetVector(centerlinePoints[pointIndex], sideNormal, halfWidth);
               rightEdgePoints[pointIndex] = offsetVector(centerlinePoints[pointIndex], sideNormal, -halfWidth);
               int interpolatedColor;
               if (segmentProgress < 0.25) {
                  interpolatedColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(startColor, middleColor, segmentProgress / 0.25);
               } else {
                  interpolatedColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(middleColor, endColor, need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((segmentProgress - 0.25) / 0.6));
               }

               int segmentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(interpolatedColor, visibility * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((visibleThrough - segmentProgress) / 0.3));
               segmentColors[pointIndex] = segmentColor;
            }

            for (byte segmentIndex = 0; segmentIndex < segmentCount; segmentIndex += 1) {
               renderContext.drawQuad(
                  leftEdgePoints[segmentIndex], rightEdgePoints[segmentIndex], rightEdgePoints[segmentIndex + 1], leftEdgePoints[segmentIndex + 1], segmentColors[segmentIndex], segmentColors[segmentIndex], segmentColors[segmentIndex + 1], segmentColors[segmentIndex + 1]
               );
            }
         }
      }
   }

   private double seededOscillation(int seed, double phase) {
      return 0.5
         + 0.5
            * Math.sin(
               phase * (7.0 + 7.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed)) + (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(seed + 1)
            );
   }

   private void drawPhoenixBody(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double bodyScale, double opacity, int primaryColor, int secondaryColor, int accentColor, double[] renderDirection, double renderScale) {
      if (!(opacity < 0.01)) {
         double[][] bodyCenterline = new double[BODY_CENTERLINE_POINT_COUNT][];

         for (int bodyPointIndex = 0; bodyPointIndex < BODY_CENTERLINE_POINT_COUNT; bodyPointIndex++) {
            double bodyProgress = bodyPointIndex / (BODY_CENTERLINE_POINT_COUNT - 1.0);
            bodyCenterline[bodyPointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, bodyScale * (0.02 + 0.03 * Math.sin(Math.PI * bodyProgress)), bodyScale * (-0.32 + 0.62 * bodyProgress));
         }

         DoubleUnaryOperator bodyWidthProfile = lengthProgress -> bodyScale * 0.145 * Math.pow(Math.sin(Math.PI * (0.1 + 0.82 * lengthProgress)), 0.7);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler bodyColorSampler = (angleFraction, lengthProgress) -> {
            double sideHighlight = 0.5 + 0.5 * Math.cos(angleFraction * (Math.PI * 2));
            int bodyColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(accentColor, secondaryColor, need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(lengthProgress * 1.6));
            double highlightBase = 0.25;
            double highlightRange = 0.75;
            double highlightIntensity = sideHighlight;
            double highlight = highlightRange * highlightIntensity * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(lengthProgress * 1.3);
            double highlightPosition = highlightBase + highlight;
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(bodyColor, primaryColor, highlightPosition), opacity * 0.92);
         };
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTubeAlongPath(renderContext, bodyCenterline, bodyWidthProfile, BODY_TUBE_SEGMENT_COUNT, bodyColorSampler, true, true);
         double[][] neckCenterline = new double[NECK_CENTERLINE_POINT_COUNT][];
         double[] neckPoint0 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, bodyScale * 0.03, bodyScale * 0.27);
         neckCenterline[0] = neckPoint0;
         double[] neckPoint1 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, bodyScale * 0.11, bodyScale * 0.36);
         neckCenterline[1] = neckPoint1;
         double[] neckPoint2 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, bodyScale * 0.2, bodyScale * 0.41);
         neckCenterline[2] = neckPoint2;
         double[] neckPoint3 = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, bodyScale * 0.25, bodyScale * 0.47);
         neckCenterline[3] = neckPoint3;
         bodyWidthProfile = lengthProgress -> bodyScale * (0.09 - 0.036 * lengthProgress);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler neckColorSampler = (angleFraction, lengthProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, 0.35 + 0.4 * lengthProgress), opacity * 0.92
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTubeAlongPath(renderContext, neckCenterline, bodyWidthProfile, NECK_TUBE_SEGMENT_COUNT, neckColorSampler, false, false);
         double beakWidth = bodyScale * 0.26;
         double beakLength = bodyScale * 0.52;
         double beakRadiusX = bodyScale * 0.058;
         double beakRadiusY = bodyScale * 0.058;
         double beakRadiusZ = bodyScale * 0.072;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler beakColorSampler = (angleFraction, lengthProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, 0.4 + 0.5 * lengthProgress), opacity
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawEllipsoid(
            renderContext,
            0.0,
            beakWidth,
            beakLength,
            beakRadiusX,
            beakRadiusY,
            beakRadiusZ,
            BEAK_LONGITUDE_SEGMENT_COUNT,
            BEAK_LATITUDE_SEGMENT_COUNT,
            beakColorSampler
         );
         double[] crestBase = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, bodyScale * 0.255, bodyScale * 0.565);
         double[] crestTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, bodyScale * 0.232, bodyScale * 0.675);
         double crestStemLength = bodyScale * 0.028;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler crestColorSampler = (angleFraction, lengthProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, accentColor, 0.25 + 0.5 * lengthProgress), opacity
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(renderContext, crestBase, crestTip, crestStemLength, CREST_TUBE_SEGMENT_COUNT, crestColorSampler);

         for (byte crestIndex = 0; crestIndex < CREST_COUNT; crestIndex += 1) {
            double[] crestDirection = normalizeOr(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(Math.sin((crestIndex - 1) * 0.3) * 0.5, 0.55, -0.8),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, -1.0)
            );
            double crestScale;
            if (crestIndex == 1) {
               crestScale = 0.3;
            } else {
               crestScale = 0.23;
            }

            double crestLength = bodyScale * crestScale * (0.9 + 0.1 * this.seededOscillation(this.settings.seed() * 71 + crestIndex * 5, this.settings.age()));
            double[] crestOrigin = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3((crestIndex - 1) * 0.012 * bodyScale, bodyScale * 0.305, bodyScale * 0.5);
            double crestRibbonLength = crestLength;
            double crestWidth = bodyScale * 0.035;
            double[] worldRight = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(1.0, 0.0, 0.0);
            double[] worldUp = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 1.0, 0.0);
            double crestCurve = 0.1;
            double renderSubdivision = 1.5;
            drawTaperedRibbon(renderContext, crestOrigin, crestDirection, crestRibbonLength, crestWidth, worldRight, worldUp, crestCurve, 2, opacity, renderSubdivision, primaryColor, secondaryColor, accentColor, renderDirection, renderScale);
         }
      }
   }

   private void drawTailFeathers(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext,
      double bodyHeight,
      double featherSpread,
      double ageProgress,
      double opacity,
      double visibleThrough,
      int startColor,
      int middleColor,
      int endColor,
      double[] referencePosition,
      double renderScale
   ) {
      double[] featherOrigin = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, bodyHeight * 0.01, bodyHeight * -0.3);

      for (int featherIndex = 0; featherIndex < TAIL_FEATHER_COUNT; featherIndex++) {
         int randomSeed = this.settings.seed() * 73 + featherIndex * 11;
         double featherOffset = featherIndex - 3.0;
         double featherAngle = featherOffset * 0.13;
         double lengthVariation = this.seededOscillation(randomSeed, ageProgress);
         double widthVariation = this.seededOscillation(randomSeed + 5, ageProgress);
         double featherLength = bodyHeight * featherSpread * (1.3 - 0.22 * Math.abs(featherOffset)) * (0.88 + 0.12 * lengthVariation);
         double[][] featherPath = new double[FEATHER_PATH_POINT_COUNT][];

         for (int pathPointIndex = 0; pathPointIndex < FEATHER_PATH_POINT_COUNT; pathPointIndex++) {
            double pathProgress = pathPointIndex / (double)FEATHER_PATH_SEGMENT_COUNT;
            double horizontalWave = 0.1 * featherLength * pathProgress * Math.sin(8.168140899333462 * pathProgress - ageProgress * 5.0 + featherIndex * 0.9);
            double verticalWave = 0.08 * featherLength * pathProgress * Math.sin((Math.PI * 11.0 / 5.0) * pathProgress - ageProgress * 4.0 + featherIndex * 0.7) - 0.15 * featherLength * pathProgress * pathProgress;
            double pathX = featherOrigin[0] + Math.sin(featherAngle) * featherLength * pathProgress;
            double horizontalOffset = horizontalWave;
            double[] pathPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(pathX + horizontalOffset, featherOrigin[1] + verticalWave, featherOrigin[2] - Math.cos(featherAngle) * featherLength * pathProgress);
            featherPath[pathPointIndex] = pathPoint;
         }

         drawRibbonMesh(renderContext, featherPath, bodyHeight * (0.075 - 0.01 * Math.abs(featherOffset)), opacity * (0.78 + 0.22 * widthVariation), visibleThrough, startColor, middleColor, endColor, referencePosition, renderScale);
      }
   }

   private void drawRibbonMesh(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext,
      double[][] pathPoints,
      double ribbonWidth,
      double opacity,
      double visibleThrough,
      int startColor,
      int middleColor,
      int endColor,
      double[] referencePosition,
      double renderScale
   ) {
      int pointCount = pathPoints.length;
      if (!(opacity < 0.01)) {
         double visibility = opacity * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(referencePosition, pathPoints[pointCount / 2][0], pathPoints[pointCount / 2][1], pathPoints[pointCount / 2][2], renderScale);
         if (!(visibility < 0.01)) {
            double[][] leftEdgePoints = new double[pointCount][];
            double[][] rightEdgePoints = new double[pointCount][];
            int[] colors = new int[pointCount];

            for (int pointIndex = 0; pointIndex < pointCount; pointIndex++) {
               double progress = pointIndex / (pointCount - 1.0);
               double[] tangent = normalizeOr(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(pathPoints[Math.min(pointIndex + 1, pointCount - 1)], pathPoints[Math.max(pointIndex - 1, 0)]),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, -1.0)
               );
               double[] sideNormal = normalizeOr(
                  offsetVector(need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(1.0, 0.0, 0.0), tangent, -tangent[0]), need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(1.0, 0.0, 0.0)
               );
               double halfWidth = 0.5 * ribbonWidth * ribbonWidthFactor(progress);
               leftEdgePoints[pointIndex] = offsetVector(pathPoints[pointIndex], sideNormal, halfWidth);
               rightEdgePoints[pointIndex] = offsetVector(pathPoints[pointIndex], sideNormal, -halfWidth);
               int interpolatedColor;
               if (progress < 0.2) {
                  interpolatedColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(startColor, middleColor, progress / 0.2);
               } else {
                  interpolatedColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(middleColor, endColor, need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((progress - 0.2) / 0.65));
               }

               int pointColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(interpolatedColor, visibility * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((visibleThrough - progress) / 0.3));
               colors[pointIndex] = pointColor;
            }

            for (byte segmentIndex = 0; segmentIndex < pointCount - 1; segmentIndex += 1) {
               renderContext.drawQuad(leftEdgePoints[segmentIndex], rightEdgePoints[segmentIndex], rightEdgePoints[segmentIndex + 1], leftEdgePoints[segmentIndex + 1], colors[segmentIndex], colors[segmentIndex], colors[segmentIndex + 1], colors[segmentIndex + 1]);
            }
         }
      }
   }

   private static double[] normalOffset(double distance, double[] firstAxis, double[] secondAxis) {
      double[] unitNormal = normalizeOr(need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(firstAxis, secondAxis), need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, -1.0));
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-distance * unitNormal[0], -distance * unitNormal[1], -distance * unitNormal[2]);
   }

   private void drawWings(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext,
      double sideSign,
      double bodyScale,
      double riseProgress,
      double bodyAngle,
      double angularVelocity,
      double elapsedAge,
      double opacity,
      double wingSpread,
      int shadowColor,
      int secondaryColor,
      int primaryColor,
      double[] renderDirection,
      double renderScale
   ) {
      if (!(opacity < 0.01)) {
         double bodyPitch = 1.25 * (1.0 - riseProgress) + 0.3 * riseProgress;
         double cosBodyAngle = Math.cos(bodyAngle);
         double sinBodyAngle = Math.sin(bodyAngle);
         double cosPitch = Math.cos(bodyPitch);
         double sinPitch = Math.sin(bodyPitch);
         double forwardX = sideSign * cosPitch * cosBodyAngle;
         double forwardY = cosPitch * sinBodyAngle;
         double forwardZ = -sinPitch;
         double[] wingForward = normalizeOr(need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(forwardX, forwardY, forwardZ), need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sideSign, 0.0, 0.0));
         double[] wingSide = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-sideSign * sinBodyAngle, cosBodyAngle, 0.0);
         double[] wingUp = normalOffset(sideSign, wingForward, wingSide);
         double wingSweep = 0.3 * riseProgress;
         double[] outerWingForward = normalizeOr(weightedVectorSum(wingForward, Math.cos(wingSweep), wingUp, Math.sin(wingSweep)), wingForward);
         double[] outerWingUp = normalOffset(sideSign, outerWingForward, wingSide);
         double innerFeatherLength = 0.3 * bodyScale;
         double wingTipLength = 0.27 * bodyScale;
         double[] wingRoot = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sideSign * 0.09 * bodyScale, 0.03 * bodyScale, 0.1 * bodyScale);
         double[] wingMiddle = offsetVector(wingRoot, wingForward, innerFeatherLength);
         double[] wingTip = offsetVector(wingMiddle, outerWingForward, wingTipLength);
         double wingCurve = (-0.08 + need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp(-0.03 * angularVelocity, -0.3, 0.3)) * (0.3 + 0.7 * riseProgress);
         int wingSeed = this.settings.seed() * 79;
         short sideSeedOffset;
         if (sideSign > 0.0) {
            sideSeedOffset = 0;
         } else {
            sideSeedOffset = 500;
         }

         int featherSeed = wingSeed + sideSeedOffset;
         int baseWingColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(shadowColor, secondaryColor, 0.45);
         double[][] wingCenterline = new double[][]{wingRoot, wingMiddle, wingTip};
         DoubleUnaryOperator wingWidthProfile = featherProgress -> bodyScale * (0.034 - 0.02 * featherProgress);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler wingColorSampler = (angleFraction, featherProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(shadowColor, secondaryColor, 0.5 * featherProgress), opacity * 0.9 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(wingSpread / 0.6)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTubeAlongPath(renderContext, wingCenterline, wingWidthProfile, WING_TUBE_SEGMENT_COUNT, wingColorSampler, false, false);
         double wingProgress = 0.12 + 0.88 * riseProgress;

         for (int featherIndex = 0; featherIndex < INNER_WING_FEATHER_COUNT; featherIndex++) {
            double featherProgress = featherIndex / (INNER_WING_FEATHER_COUNT - 1.0);
            sinPitch = this.seededOscillation(featherSeed + featherIndex * 7 + 100, elapsedAge);
            double featherAngle = (1.32 - 0.22 * featherProgress) * wingProgress;
            double[] featherDirection = weightedVectorSum(wingForward, Math.cos(featherAngle), wingUp, Math.sin(featherAngle));
            double[] featherRoot = offsetVector(wingRoot, wingForward, innerFeatherLength * (0.12 + 0.84 * featherProgress));
            double[] featherSide = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(featherDirection, wingSide);
            double[] featherStart = featherRoot;
            double featherLength = bodyScale * (0.27 + 0.1 * featherProgress);
            double lengthBase = 0.9;
            double lengthVariation = 0.1;
            double lengthPulse = sinPitch;
            double scaledLengthVariation = lengthVariation * lengthPulse;
            double lengthScale = lengthBase + scaledLengthVariation;
            double adjustedFeatherLength = featherLength * lengthScale;
            double featherWidth = bodyScale * 0.105;
            double featherOpacity = opacity * (0.8 + 0.2 * this.seededOscillation(featherSeed + featherIndex * 7 + 101, elapsedAge));
            drawTaperedRibbon(renderContext, featherStart, featherDirection, adjustedFeatherLength, featherWidth, featherSide, wingSide, wingCurve, 3, featherOpacity, wingSpread, baseWingColor, secondaryColor, primaryColor, renderDirection, renderScale);
         }

         for (byte outerFeatherIndex = 0; outerFeatherIndex < 8; outerFeatherIndex += 1) {
            double outerFeatherProgress = outerFeatherIndex / 7.0;
            double outerFeatherPulse = this.seededOscillation(featherSeed + outerFeatherIndex * 7, elapsedAge);
            double outerFeatherAngle = (0.06 + 0.78 * outerFeatherProgress) * wingProgress;
            double[] outerFeatherDirection = weightedVectorSum(outerWingForward, Math.cos(outerFeatherAngle), outerWingUp, Math.sin(outerFeatherAngle));
            double[] outerFeatherStart = offsetVector(wingMiddle, outerWingForward, wingTipLength * (1.0 - 0.85 * outerFeatherProgress));
            double[] outerFeatherSide = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(outerFeatherDirection, wingSide);
            double outerFeatherLength = bodyScale * (0.44 - 0.12 * outerFeatherProgress) * (0.88 + 0.12 * outerFeatherPulse);
            double outerFeatherWidth = bodyScale * 0.088;
            double outerFeatherCurve = wingCurve * 1.3;
            double outerFeatherOpacity = opacity * (0.78 + 0.22 * this.seededOscillation(featherSeed + outerFeatherIndex * 7 + 1, elapsedAge));
            drawTaperedRibbon(renderContext, outerFeatherStart, outerFeatherDirection, outerFeatherLength, outerFeatherWidth, outerFeatherSide, wingSide, outerFeatherCurve, 3, outerFeatherOpacity, wingSpread, shadowColor, secondaryColor, primaryColor, renderDirection, renderScale);
         }

         for (byte accentFeatherIndex = 0; accentFeatherIndex < ACCENT_FEATHER_COUNT; accentFeatherIndex += 1) {
            double accentFeatherProgress = accentFeatherIndex / (ACCENT_FEATHER_COUNT - 1.0);
            double accentFeatherAngle = (1.32 - 0.22 * accentFeatherProgress) * wingProgress;
            double[] accentFeatherDirection = weightedVectorSum(wingForward, Math.cos(accentFeatherAngle), wingUp, Math.sin(accentFeatherAngle));
            double[] accentFeatherStart = offsetVector(offsetVector(wingRoot, wingForward, innerFeatherLength * (0.1 + 0.8 * accentFeatherProgress)), wingSide, 0.012 * bodyScale);
            double accentFeatherLength = bodyScale * 0.17;
            double accentFeatherWidth = bodyScale * 0.09;
            double[] accentFeatherSide = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(accentFeatherDirection, wingSide);
            double accentFeatherOpacity = opacity * 0.95;
            drawTaperedRibbon(renderContext, accentFeatherStart, accentFeatherDirection, accentFeatherLength, accentFeatherWidth, accentFeatherSide, wingSide, wingCurve, 1, accentFeatherOpacity, wingSpread, shadowColor, shadowColor, secondaryColor, renderDirection, renderScale);
         }
      }
   }

   private void drawGroundEffects(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, KillEffectGroundFunction groundFunction, double effectScale, double ageProgress, int primaryColor, int secondaryColor, int shadowColor) {
      double ringOpacity = 0.36 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ageProgress / 0.05) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((ageProgress - 0.35) / 0.5));
      if (ringOpacity > 0.01) {
         int ringColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(shadowColor, 0.9);
         double innerRadius = 0.03;
         double outerRadius = 0.85 * effectScale;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler ringColorSampler = (angle, radialProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            ringColor, ringOpacity * Math.pow(1.0 - radialProgress, 0.8)
         );
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.drawGroundDisk(renderContext, groundFunction, innerRadius, outerRadius, GROUND_RING_SEGMENT_COUNT, ringColorSampler);
      }

      if (ageProgress < 0.1) {
         double initialPulse = ageProgress / 0.1;
         double pulseOpacity = 0.9 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(initialPulse)) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ageProgress / 0.008);
         if (pulseOpacity > 0.01) {
            double pulseRadius = effectScale * (0.5 + 0.9 * initialPulse);
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler pulseColorSampler = (angle, radialProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, shadowColor, radialProgress), pulseOpacity * Math.pow(1.0 - radialProgress, 1.1)
            );
            need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.drawGroundDisk(renderContext, groundFunction, 0.06, pulseRadius, GROUND_PULSE_SEGMENT_COUNT, pulseColorSampler);
         }
      }

      double waveProgress = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp(ageProgress / 0.34, 0.0, 1.0);
      double waveOpacity = 0.95 * Math.pow(1.0 - waveProgress, 1.2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ageProgress / 0.01);
      if (waveOpacity > 0.01) {
         double waveRadius = effectScale * (0.25 + 1.45 * (1.0 - Math.pow(1.0 - waveProgress, 2.2)));
         double waveThickness = effectScale * (0.1 * (1.0 - 0.5 * waveProgress) + 0.03);
         double waveInnerRadius = Math.max(0.0, waveRadius - waveThickness);
         double waveOuterRadius = waveRadius + waveThickness * 0.5;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler waveColorSampler = (angle, radialProgress) -> {
            double waveFade = Math.pow(Math.max(0.0, 1.0 - Math.abs(radialProgress - 0.7) / 0.7), 1.1);
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(shadowColor, secondaryColor, 0.2 + 0.8 * radialProgress), waveOpacity * waveFade);
         };
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.drawGroundAnnulus(renderContext, groundFunction, 0.04, waveInnerRadius, waveOuterRadius, WAVE_RING_SEGMENT_COUNT, waveColorSampler);
      }
   }

   private void drawGroundHalo(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double[] position, double effectScale, double groundLevel, double ageProgress, int startColor, int endColor, double visibility) {
      double opacity = 0.3
         * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(ageProgress / 0.05)
         * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((ageProgress - 0.55) / 0.35))
         * visibility;
      if (!(opacity < 0.01)) {
         double surfaceY = Math.max(position[1] - 0.3 * effectScale, groundLevel + 0.03 + 0.02);
         double glowRadius = 0.85 * effectScale;
         renderContext.pushTransform();
         renderContext.translate(position[0], 0.0, position[2]);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler glowColorSampler = (angle, radialProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(startColor, endColor, Math.pow(radialProgress, 0.7)), opacity * Math.pow(1.0 - radialProgress, 1.3)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalDisk(renderContext, surfaceY, glowRadius, GROUND_GLOW_SEGMENT_COUNT, glowColorSampler);
         renderContext.popTransform();
      }
   }

   private void drawFlameRing(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double[] position, double effectScale, double groundLevel, double[] facingDirection, double ageProgress, double opacity, int innerColor, int outerColor
   ) {
      double ringOpacity = opacity * (0.2 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((ageProgress - 0.6) / 0.35)));
      if (!(ringOpacity < 0.01)) {
         double[] referenceAxis;
         if (Math.abs(facingDirection[1]) > 0.97) {
            referenceAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(1.0, 0.0, 0.0);
         } else {
            referenceAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 1.0, 0.0);
         }

         double[] radialAxis = normalizeOr(need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(referenceAxis, facingDirection), need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(1.0, 0.0, 0.0));
         double[] tangentAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(facingDirection, radialAxis);
         double ringHeight = Math.min(0.95 * effectScale, position[1] - groundLevel - 0.05);
         if (!(ringHeight < 0.05)) {
            double[] ringCenter = offsetVector(position, facingDirection, -0.12 * Math.min(effectScale, ringHeight));
            double[][] ringPoints = new double[FLAME_RING_SEGMENT_COUNT + 1][];

            for (int pointIndex = 0; pointIndex <= FLAME_RING_SEGMENT_COUNT; pointIndex++) {
               double angle = pointIndex % FLAME_RING_SEGMENT_COUNT / (double)FLAME_RING_SEGMENT_COUNT * (Math.PI * 2);
               ringPoints[pointIndex] = offsetVector(offsetVector(ringCenter, radialAxis, Math.cos(angle) * ringHeight), tangentAxis, Math.sin(angle) * ringHeight);
            }

            int ringColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(innerColor, ringOpacity);
            int transparentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(outerColor, 0.0);

            for (int segmentIndex = 0; segmentIndex < FLAME_RING_SEGMENT_COUNT; segmentIndex++) {
               renderContext.drawTriangle(ringCenter, ringPoints[segmentIndex], ringPoints[segmentIndex + 1], ringColor, transparentColor, transparentColor);
            }
         }
      }
   }

   private void drawEmbers(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext,
      double[] referencePosition,
      KillEffectGroundFunction groundFunction,
      double effectScale,
      double groundLevel,
      double ageProgress,
      double opacity,
      int startColor,
      int endColor,
      double visibility
   ) {
      double particleBaseSize = effectScale * 0.024;

      for (int particleIndex = 0; particleIndex < EMBER_COUNT; particleIndex++) {
         int particleSeed = this.settings.seed() * 83 + particleIndex * 13;
         double spawnProgress = 0.03 + 0.62 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleSeed + 1);
         double lifetime = 0.2 + 0.25 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleSeed + 2);
         double particleProgress = (opacity - spawnProgress) / lifetime;
         if (!(particleProgress <= 0.0) && !(particleProgress >= 1.0)) {
            double particleX;
            double particleY;
            double particleZ;
            if (particleIndex % 3 == 0) {
               double particleAngle = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleSeed + 3) * (Math.PI * 2);
               double particleRadius = (0.15 + 0.85 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleSeed + 4)) * effectScale * (0.9 + 0.4 * particleProgress);
               particleX = particleRadius * Math.cos(particleAngle);
               particleZ = particleRadius * Math.sin(particleAngle);
               particleY = groundFunction.at(particleX, particleZ) + 0.15 * effectScale + particleProgress * (0.9 + 1.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleSeed + 5)) * effectScale;
            } else {
               double[] pathPosition = this.positionAtProgress(spawnProgress, effectScale, groundLevel);
               particleX = pathPosition[0] + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleSeed + 3) - 0.5) * 0.9 * effectScale + 0.25 * effectScale * Math.sin(particleProgress * 5.0 + particleIndex);
               particleZ = pathPosition[2]
                  + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleSeed + 4) - 0.5) * 0.9 * effectScale
                  + 0.25 * effectScale * Math.cos(particleProgress * 5.0 + particleIndex * 1.3);
               particleY = Math.max(
                  pathPosition[1]
                     + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleSeed + 6) - 0.5) * 0.5 * effectScale
                     + particleProgress * (0.5 + 1.1 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleSeed + 5)) * effectScale,
                  groundFunction.at(particleX, particleZ) + 0.03 + 1.7 * particleBaseSize * 1.4
               );
            }

            double particleOpacity = 0.95
               * Math.pow(Math.sin(Math.PI * particleProgress), 0.8)
               * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((opacity - 0.85) / 0.15))
               * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(referencePosition, particleX, particleY, particleZ, visibility);
            if (!(particleOpacity < 0.04)) {
               double particleWidth = particleBaseSize * (0.6 + 0.8 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleSeed + 7)) * (1.0 - 0.5 * particleProgress);
               double particleHeight = particleWidth * 1.7;
               int particleColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(startColor, endColor, particleProgress), particleOpacity);
               renderContext.drawQuad(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX - particleWidth, particleY, particleZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY - particleHeight, particleZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX + particleWidth, particleY, particleZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY + particleHeight, particleZ),
                  particleColor
               );
               renderContext.drawQuad(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY, particleZ - particleWidth),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY - particleHeight, particleZ),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY, particleZ + particleWidth),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleX, particleY + particleHeight, particleZ),
                  particleColor
               );
            }
         }
      }

      for (byte sparkIndex = 0; sparkIndex < SPARK_COUNT; sparkIndex += 1) {
         int sparkSeed = this.settings.seed() * 89 + sparkIndex * 19;
         double sparkSpawnProgress = 0.1 + 0.55 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkSeed + 1);
         double sparkLifetime = 0.25 + 0.2 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkSeed + 2);
         double sparkAge = opacity - sparkSpawnProgress;
         double sparkDuration = sparkLifetime;
         double sparkProgress = sparkAge / sparkDuration;
         if (!(sparkProgress <= 0.0) && !(sparkProgress >= 1.0)) {
            double[] sparkPathPosition = this.positionAtProgress(sparkSpawnProgress, effectScale, groundLevel);
            double sparkX = sparkPathPosition[0] + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkSeed + 3) - 0.5) * 1.0 * effectScale + 0.2 * effectScale * Math.sin(sparkProgress * 4.0 + sparkIndex);
            double sparkZ = sparkPathPosition[2] + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkSeed + 4) - 0.5) * 1.0 * effectScale + 0.2 * effectScale * Math.cos(sparkProgress * 4.0 + sparkIndex);
            double sparkY = Math.max(
               sparkPathPosition[1] - sparkProgress * 0.7 * effectScale + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkSeed + 5) - 0.5) * 0.4 * effectScale,
               groundFunction.at(sparkX, sparkZ) + 0.03 + 0.075 * effectScale
            );
            double sparkOpacity = 0.85
               * Math.sin(Math.PI * sparkProgress)
               * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((opacity - 0.85) / 0.15))
               * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(referencePosition, sparkX, sparkY, sparkZ, visibility);
            if (!(sparkOpacity < 0.04)) {
               double sparkAngle = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkSeed + 6) * (Math.PI * 2)
                  + (3.0 + 4.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkSeed + 7)) * sparkProgress;
               double sparkElevation = (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkSeed + 8) - 0.5) * 1.6;
               double[] sparkDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(Math.cos(sparkAngle) * Math.cos(sparkElevation), Math.sin(sparkElevation), Math.sin(sparkAngle) * Math.cos(sparkElevation));
               double[] sparkSide = normalizeOr(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(sparkDirection, need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.3, 1.0, 0.2)),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(1.0, 0.0, 0.0)
               );
               double sparkLength = 0.075 * effectScale;
               double sparkWidth = 0.02 * effectScale;
               int sparkColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(startColor, endColor, 0.3 + 0.6 * sparkProgress), sparkOpacity);
               int sparkAccentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(endColor, sparkOpacity * 0.6);
               double[] sparkVertex1 = offsetVector(need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkY, sparkZ), sparkDirection, -sparkLength);
               double[] sparkVertex2 = offsetVector(need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkY, sparkZ), sparkSide, sparkWidth);
               double[] sparkVertex3 = offsetVector(need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkY, sparkZ), sparkDirection, sparkLength);
               double[] sparkVertex4 = offsetVector(need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkY, sparkZ), sparkSide, -sparkWidth);
               int sparkVertexColor = sparkAccentColor;
               renderContext.drawQuad(sparkVertex1, sparkVertex2, sparkVertex3, sparkVertex4, sparkColor, sparkColor, sparkVertexColor, sparkColor);
            }
         }
      }
   }
}
