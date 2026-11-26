package need.clarity.modules.visual.cosmetics.aura;

import need.clarity.modules.visual.cosmetics.CosmeticColorUtils;
import need.clarity.modules.visual.cosmetics.CosmeticGeometry;
import need.clarity.modules.visual.cosmetics.CosmeticRenderContext;
import need.clarity.modules.visual.cosmetics.CosmeticRenderer;

public final class AuraParticleOrbitRenderer implements CosmeticRenderer {
   static final int QUALITY_TIER_COUNT = 4;
   static final int MAX_QUALITY_TIER = QUALITY_TIER_COUNT - 1;
   private static final int[] PATH_POINT_COUNTS = {16, 13, 10, 7};
   private static final int[] BRANCH_COUNTS = {3, 2, 2, 1};
   private static final int[] BRANCH_POINT_COUNTS = {6, 6, 5, 4};
   private static final double STRAND_WIDTH = 0.095;
   private static final double INNER_GLOW_WIDTH = 0.022;
   private static final double CAMERA_OFFSET = 0.006;
   private static final double BRANCH_ALPHA = 0.85;
   private final AuraParticleSettings settings;

   public AuraParticleOrbitRenderer() {
      this(AuraParticleSettings.defaults());
   }

   public AuraParticleOrbitRenderer(AuraParticleSettings settings) {
      this.settings = settings;
   }

   public static int vertexCountPerParticle(int qualityTier) {
      int branchVertexCount = PATH_POINT_COUNTS[qualityTier] + BRANCH_COUNTS[qualityTier] * BRANCH_POINT_COUNTS[qualityTier];
      return 2 * branchVertexCount + 4;
   }

   public static int estimatedTotalVertexCount(AuraParticleSettings settings) {
      return settings.effectiveCount() * vertexCountPerParticle(settings.qualityTier());
   }

   @Override
   public void render(CosmeticRenderContext context) {
      int particleCount = this.settings.effectiveCount();
      int qualityTier = this.settings.qualityTier();
      double[] cameraPosition = context.getCameraPositionInLocalSpace();
      double animationRate = Math.max(2.0, Math.min(60.0, this.settings.rate()));

      for (int particleIndex = 0; particleIndex < particleCount; particleIndex++) {
         int particleSeed;
         double phase;
         if (context.animate) {
            double cyclePosition = context.animationTime * animationRate + particleIndex * 0.377;
            double completedCycles = Math.floor(cyclePosition);
            particleSeed = (int)(completedCycles % 1.0E9);
            phase = cyclePosition - completedCycles;
         } else {
            particleSeed = particleIndex;
            phase = 0.16;
         }

         int renderSeed = particleSeed * 7919 + particleIndex * 104729 + 17;
         double opacity = particleOpacity(phase, renderSeed, context.animate);
         if (opacity >= 0.04) {
            this.renderParticle(context, cameraPosition, qualityTier, renderSeed, opacity);
         }
      }
   }

   private static double particleOpacity(double phase, int seed, boolean animated) {
      if (!animated) {
         return 1.0;
      }

      if (seededRandom(seed, 7) > 0.85) {
         return 0.0;
      }

      double phaseOpacity;
      if (phase < 0.15) {
         phaseOpacity = CosmeticGeometry.smoothStep(phase / 0.15);
      } else {
         phaseOpacity = Math.pow(1.0 - (phase - 0.15) / 0.85, 1.2);
      }

      if (seededRandom(seed, 6) < 0.35 && phase > 0.5 && phase < 0.72) {
         phaseOpacity = Math.max(phaseOpacity, 0.75 * Math.sin(Math.PI * (phase - 0.5) / 0.22));
      }

      return CosmeticColorUtils.clampUnit(phaseOpacity);
   }

   private static double seededRandom(int seed, int channel) {
      return CosmeticGeometry.seededRandom(seed * 16 + channel);
   }

   private void renderParticle(
      CosmeticRenderContext context,
      double[] cameraPosition,
      int qualityTier,
      int seed,
      double particleOpacity
   ) {
      int pathPointCount = PATH_POINT_COUNTS[qualityTier];
      boolean flowerArc = seededRandom(seed, 0) < 0.5;
      double reach = this.settings.reach();
      double directionAzimuth = Math.PI * 2 * seededRandom(seed, 1);
      double directionElevation = Math.asin((2.0 * seededRandom(seed, 2) - 1.0) * 0.9);
      double cosElevation = Math.cos(directionElevation);
      double[] direction = {
         cosElevation * Math.sin(directionAzimuth),
         Math.sin(directionElevation),
         cosElevation * Math.cos(directionAzimuth)
      };
      double[][] pathPoints = new double[pathPointCount + 1][];
      double pathLength;

      if (flowerArc) {
         double arcRadius = reach * (0.86 + 0.12 * seededRandom(seed, 4));
         double sweepAngle = Math.toRadians(55.0 + 55.0 * seededRandom(seed, 5));
         double basisRotation = Math.PI * 2 * seededRandom(seed, 3);
         double[] referenceUp = CosmeticGeometry.vector3(0.0, 1.0, 0.0);
         double[] perpendicularAxis = CosmeticGeometry.normalize(CosmeticGeometry.crossProduct(referenceUp, direction));
         double[] secondaryAxis = CosmeticGeometry.crossProduct(direction, perpendicularAxis);
         double cosBasisRotation = Math.cos(basisRotation);
         double sinBasisRotation = Math.sin(basisRotation);
         double[] rotatedAxis = {
            cosBasisRotation * perpendicularAxis[0] + sinBasisRotation * secondaryAxis[0],
            cosBasisRotation * perpendicularAxis[1] + sinBasisRotation * secondaryAxis[1],
            cosBasisRotation * perpendicularAxis[2] + sinBasisRotation * secondaryAxis[2]
         };
         double cosSweepAngle = Math.cos(sweepAngle);
         double sinSweepAngle = Math.sin(sweepAngle);
         double[] arcEndDirection = {
            cosSweepAngle * direction[0] + sinSweepAngle * rotatedAxis[0],
            cosSweepAngle * direction[1] + sinSweepAngle * rotatedAxis[1],
            cosSweepAngle * direction[2] + sinSweepAngle * rotatedAxis[2]
         };

         for (int pointIndex = 0; pointIndex <= pathPointCount; pointIndex++) {
            double progress = (double)pointIndex / pathPointCount;
            double startWeight = Math.sin((1.0 - progress) * sweepAngle) / sinSweepAngle;
            double endWeight = Math.sin(progress * sweepAngle) / sinSweepAngle;
            double bulgedRadius = arcRadius * (1.0 + 0.05 * Math.sin(Math.PI * progress));
            pathPoints[pointIndex] = CosmeticGeometry.vector3(
               (direction[0] * startWeight + arcEndDirection[0] * endWeight) * bulgedRadius,
               (direction[1] * startWeight + arcEndDirection[1] * endWeight) * bulgedRadius,
               (direction[2] * startWeight + arcEndDirection[2] * endWeight) * bulgedRadius
            );
         }

         pathLength = sweepAngle * arcRadius;
      } else {
         double widthScale = 0.75 + 0.25 * seededRandom(seed, 3);
         double[] startPoint = CosmeticGeometry.vector3(
            direction[0] * 0.32 * widthScale,
            direction[1] * 0.85 * widthScale,
            direction[2] * 0.2 * widthScale
         );
         double perturbationScale = 0.35;
         double[] endDirection = CosmeticGeometry.vector3(
            direction[0] + perturbationScale * (2.0 * seededRandom(seed, 4) - 1.0),
            direction[1] + perturbationScale * (2.0 * seededRandom(seed, 5) - 1.0),
            direction[2] + perturbationScale * (2.0 * seededRandom(seed, 8) - 1.0)
         );
         endDirection = CosmeticGeometry.normalize(endDirection);
         double endDistance = reach * (0.95 + 0.3 * seededRandom(seed, 9));
         double[] endPoint = CosmeticGeometry.vector3(
            endDirection[0] * endDistance,
            endDirection[1] * endDistance,
            endDirection[2] * endDistance
         );

         for (int pointIndex = 0; pointIndex <= pathPointCount; pointIndex++) {
            pathPoints[pointIndex] = CosmeticGeometry.interpolateVector(startPoint, endPoint, (double)pointIndex / pathPointCount);
         }

         double[] pathDisplacement = CosmeticGeometry.subtractVectors(endPoint, startPoint);
         pathLength = Math.sqrt(CosmeticGeometry.dotProduct(pathDisplacement, pathDisplacement));
      }

      double[][] disturbedPath = disturbPath(pathPoints, 0.13 * pathLength, seed * 31 + 1);
      double[] endpoint = disturbedPath[pathPointCount];
      AuraMeshScratch primaryMesh = buildMeshScratch(disturbedPath, cameraPosition);
      double[] pathProgress = new double[pathPointCount + 1];
      double[] strandOpacity = new double[pathPointCount + 1];
      double[] strandWidthScale = new double[pathPointCount + 1];

      for (int pointIndex = 0; pointIndex <= pathPointCount; pointIndex++) {
         double progress = (double)pointIndex / pathPointCount;
         pathProgress[pointIndex] = progress;
         strandOpacity[pointIndex] = flowerArc
            ? 0.45 + 0.55 * Math.sin(Math.PI * progress)
            : 1.0 - 0.45 * progress;
         strandWidthScale[pointIndex] = flowerArc
            ? 0.35 + 0.65 * Math.sin(Math.PI * progress)
            : 1.0 - 0.2 * progress;
      }

      this.drawRibbon(context, cameraPosition, primaryMesh, pathProgress, strandOpacity, strandWidthScale, particleOpacity);
      int branchCount = BRANCH_COUNTS[qualityTier];
      int branchPointCount = BRANCH_POINT_COUNTS[qualityTier];

      for (int branchIndex = 0; branchIndex < branchCount; branchIndex++) {
         int branchSeed = seed * 31 + 100 + branchIndex;
         int roundedAttachIndex = (int)Math.round(pathPointCount * (0.25 + 0.5 * (branchIndex + seededRandom(branchSeed, 0)) / branchCount));
         int attachIndex = Math.max(1, Math.min(pathPointCount - 1, roundedAttachIndex));
         double[] branchOrigin = disturbedPath[attachIndex];
         double[] pathTangent = CosmeticGeometry.subtractVectors(disturbedPath[attachIndex + 1], disturbedPath[attachIndex - 1]);
         pathTangent = CosmeticGeometry.normalize(pathTangent);
         double[][] tangentBasis = perpendicularBasis(pathTangent);
         double branchRotation = Math.PI * 2 * seededRandom(branchSeed, 1);
         double branchAngle = 0.45 + 0.45 * seededRandom(branchSeed, 2);
         double cosBranchRotation = Math.cos(branchRotation);
         double sinBranchRotation = Math.sin(branchRotation);
         double[] lateralDirection = {
            cosBranchRotation * tangentBasis[0][0] + sinBranchRotation * tangentBasis[1][0],
            cosBranchRotation * tangentBasis[0][1] + sinBranchRotation * tangentBasis[1][1],
            cosBranchRotation * tangentBasis[0][2] + sinBranchRotation * tangentBasis[1][2]
         };
         double[] normalizedOrigin = CosmeticGeometry.normalize(branchOrigin);
         double[] branchDirection = CosmeticGeometry.vector3(
            pathTangent[0] * Math.cos(branchAngle) + lateralDirection[0] * Math.sin(branchAngle) + normalizedOrigin[0] * 0.35,
            pathTangent[1] * Math.cos(branchAngle) + lateralDirection[1] * Math.sin(branchAngle) + normalizedOrigin[1] * 0.35,
            pathTangent[2] * Math.cos(branchAngle) + lateralDirection[2] * Math.sin(branchAngle) + normalizedOrigin[2] * 0.35
         );
         branchDirection = CosmeticGeometry.normalize(branchDirection);
         double branchLength = reach * (0.22 + 0.22 * seededRandom(branchSeed, 3));
         double[][] branchPoints = new double[branchPointCount + 1][];

         for (int pointIndex = 0; pointIndex <= branchPointCount; pointIndex++) {
            double progress = (double)pointIndex / branchPointCount;
            branchPoints[pointIndex] = CosmeticGeometry.vector3(
               branchOrigin[0] + branchDirection[0] * branchLength * progress,
               branchOrigin[1] + branchDirection[1] * branchLength * progress,
               branchOrigin[2] + branchDirection[2] * branchLength * progress
            );
         }

         AuraMeshScratch branchMesh = buildMeshScratch(disturbPath(branchPoints, 0.18 * branchLength, branchSeed), cameraPosition);
         double attachProgress = pathProgress[attachIndex];
         double[] branchProgress = new double[branchPointCount + 1];
         double[] branchOpacity = new double[branchPointCount + 1];
         double[] branchWidthScale = new double[branchPointCount + 1];

         for (int pointIndex = 0; pointIndex <= branchPointCount; pointIndex++) {
            double progress = (double)pointIndex / branchPointCount;
            branchProgress[pointIndex] = attachProgress + (1.0 - attachProgress) * progress * 0.5;
            branchOpacity[pointIndex] = BRANCH_ALPHA * (1.0 - progress);
            branchWidthScale[pointIndex] = strandOpacity[attachIndex] * 0.55 * (1.0 - 0.8 * progress);
         }

         this.drawRibbon(context, cameraPosition, branchMesh, branchProgress, branchOpacity, branchWidthScale, particleOpacity * 0.8);
      }

      this.drawSpark(context, cameraPosition, endpoint, particleOpacity, CosmeticColorUtils.blendArgb(context.primaryColor, context.secondaryColor, 1.0));
   }

   private static double[][] disturbPath(double[][] path, double amplitude, int seed) {
      int pointCount = path.length;
      double[][] disturbedPath = new double[pointCount][];
      disturbedPath[0] = path[0];
      disturbedPath[pointCount - 1] = path[pointCount - 1];

      for (int pointIndex = 1; pointIndex < pointCount - 1; pointIndex++) {
         double progress = pointIndex / (pointCount - 1.0);
         double curveWeight = Math.pow(Math.sin(Math.PI * progress), 0.6);
         double[] tangent = CosmeticGeometry.subtractVectors(path[pointIndex + 1], path[pointIndex - 1]);
         tangent = CosmeticGeometry.normalize(tangent);
         double[][] tangentBasis = perpendicularBasis(tangent);
         double alternatingSign = pointIndex % 2 == 0 ? 1.0 : -1.0;
         double weightedAmplitude = amplitude * curveWeight;
         double lateralOffset = 0.55 * alternatingSign * (0.4 + 0.6 * seededRandom(seed, 20 + pointIndex))
            + 0.45 * (2.0 * seededRandom(seed, 40 + pointIndex) - 1.0);
         double lateralDisplacement = weightedAmplitude * lateralOffset;
         double verticalDisplacement = amplitude * curveWeight * 0.7 * (2.0 * seededRandom(seed, 60 + pointIndex) - 1.0);
         disturbedPath[pointIndex] = CosmeticGeometry.vector3(
            path[pointIndex][0] + tangentBasis[0][0] * lateralDisplacement + tangentBasis[1][0] * verticalDisplacement,
            path[pointIndex][1] + tangentBasis[0][1] * lateralDisplacement + tangentBasis[1][1] * verticalDisplacement,
            path[pointIndex][2] + tangentBasis[0][2] * lateralDisplacement + tangentBasis[1][2] * verticalDisplacement
         );
      }

      return disturbedPath;
   }

   private static double[][] perpendicularBasis(double[] direction) {
      double[] referenceAxis = Math.abs(direction[1]) < 0.9
         ? CosmeticGeometry.vector3(0.0, 1.0, 0.0)
         : CosmeticGeometry.vector3(1.0, 0.0, 0.0);
      double[] firstPerpendicular = CosmeticGeometry.normalize(CosmeticGeometry.crossProduct(direction, referenceAxis));
      double[] secondPerpendicular = CosmeticGeometry.crossProduct(direction, firstPerpendicular);
      return new double[][]{firstPerpendicular, secondPerpendicular};
   }

   private static AuraMeshScratch buildMeshScratch(double[][] path, double[] cameraPosition) {
      int pointCount = path.length;
      AuraMeshScratch mesh = new AuraMeshScratch();
      mesh.pathPoints = path;
      mesh.sideVectors = new double[pointCount][];
      mesh.cameraOffsets = new double[pointCount][];
      double[] previousSideVector = null;

      for (int pointIndex = 0; pointIndex < pointCount; pointIndex++) {
         int nextIndex = Math.min(pointIndex + 1, pointCount - 1);
         int previousIndex = Math.max(pointIndex - 1, 0);
         double[] tangent = CosmeticGeometry.subtractVectors(path[nextIndex], path[previousIndex]);
         tangent = CosmeticGeometry.normalize(tangent);
         double[] viewDirection = cameraPosition == null
            ? CosmeticGeometry.vector3(0.0, 0.0, 1.0)
            : CosmeticGeometry.normalize(CosmeticGeometry.subtractVectors(cameraPosition, path[pointIndex]));
         double[] sideVector = CosmeticGeometry.crossProduct(tangent, viewDirection);

         if (Math.sqrt(CosmeticGeometry.dotProduct(sideVector, sideVector)) < 1.0E-4) {
            sideVector = previousSideVector != null
               ? previousSideVector
               : CosmeticGeometry.crossProduct(tangent, CosmeticGeometry.vector3(1.0, 0.0, 0.0));
         }

         sideVector = CosmeticGeometry.normalize(sideVector);
         previousSideVector = sideVector;
         mesh.sideVectors[pointIndex] = sideVector;
         mesh.cameraOffsets[pointIndex] = CosmeticGeometry.vector3(
            viewDirection[0] * CAMERA_OFFSET,
            viewDirection[1] * CAMERA_OFFSET,
            viewDirection[2] * CAMERA_OFFSET
         );
      }

      return mesh;
   }

   private void drawRibbon(
      CosmeticRenderContext context,
      double[] cameraPosition,
      AuraMeshScratch mesh,
      double[] progress,
      double[] opacityByPoint,
      double[] widthScaleByPoint,
      double opacity
   ) {
      int pointCount = mesh.pathPoints.length;
      double outerHalfWidth = STRAND_WIDTH * (0.45 + 0.55 * opacity);
      double innerHalfWidth = INNER_GLOW_WIDTH * (0.6 + 0.4 * opacity);
      double[][] outerPositiveEdge = new double[pointCount][];
      double[][] outerNegativeEdge = new double[pointCount][];
      double[][] innerPositiveEdge = new double[pointCount][];
      double[][] innerNegativeEdge = new double[pointCount][];
      int[] outerColors = new int[pointCount];
      int[] innerColors = new int[pointCount];
      double cameraDistanceScale = context.getRenderScale();

      for (int pointIndex = 0; pointIndex < pointCount; pointIndex++) {
         double[] pathPoint = mesh.pathPoints[pointIndex];
         double[] sideVector = mesh.sideVectors[pointIndex];
         double[] viewOffset = mesh.cameraOffsets[pointIndex];
         double outerWidth = outerHalfWidth * widthScaleByPoint[pointIndex] * 0.5;
         double innerWidth = innerHalfWidth * widthScaleByPoint[pointIndex] * 0.5;
         outerPositiveEdge[pointIndex] = CosmeticGeometry.vector3(
            pathPoint[0] + sideVector[0] * outerWidth,
            pathPoint[1] + sideVector[1] * outerWidth,
            pathPoint[2] + sideVector[2] * outerWidth
         );
         outerNegativeEdge[pointIndex] = CosmeticGeometry.vector3(
            pathPoint[0] - sideVector[0] * outerWidth,
            pathPoint[1] - sideVector[1] * outerWidth,
            pathPoint[2] - sideVector[2] * outerWidth
         );
         innerPositiveEdge[pointIndex] = CosmeticGeometry.vector3(
            pathPoint[0] + viewOffset[0] + sideVector[0] * innerWidth,
            pathPoint[1] + viewOffset[1] + sideVector[1] * innerWidth,
            pathPoint[2] + viewOffset[2] + sideVector[2] * innerWidth
         );
         innerNegativeEdge[pointIndex] = CosmeticGeometry.vector3(
            pathPoint[0] + viewOffset[0] - sideVector[0] * innerWidth,
            pathPoint[1] + viewOffset[1] - sideVector[1] * innerWidth,
            pathPoint[2] + viewOffset[2] - sideVector[2] * innerWidth
         );
         double distanceFade = AuraGeometryUtils.cameraDistanceVisibility(cameraPosition, pathPoint[0], pathPoint[1], pathPoint[2], cameraDistanceScale);
         int pointColor = CosmeticColorUtils.blendArgb(context.primaryColor, context.secondaryColor, progress[pointIndex]);
         outerColors[pointIndex] = CosmeticColorUtils.withAlpha(
            CosmeticColorUtils.blendTowardWhite(pointColor, 0.05), Math.min(0.9, 0.55 * opacity * opacityByPoint[pointIndex] * distanceFade)
         );
         innerColors[pointIndex] = CosmeticColorUtils.withAlpha(
            CosmeticColorUtils.blendTowardWhite(pointColor, 0.72), Math.min(1.0, opacity * opacityByPoint[pointIndex] * distanceFade)
         );
      }

      for (int pointIndex = 0; pointIndex < pointCount - 1; pointIndex++) {
         context.drawQuad(
            outerPositiveEdge[pointIndex], outerNegativeEdge[pointIndex], outerNegativeEdge[pointIndex + 1], outerPositiveEdge[pointIndex + 1],
            outerColors[pointIndex], outerColors[pointIndex], outerColors[pointIndex + 1], outerColors[pointIndex + 1]
         );
         context.drawQuad(
            innerPositiveEdge[pointIndex], innerNegativeEdge[pointIndex], innerNegativeEdge[pointIndex + 1], innerPositiveEdge[pointIndex + 1],
            innerColors[pointIndex], innerColors[pointIndex], innerColors[pointIndex + 1], innerColors[pointIndex + 1]
         );
      }
   }

   private void drawSpark(CosmeticRenderContext context, double[] cameraPosition, double[] point, double opacity, int edgeColor) {
      double[] viewDirection = cameraPosition == null
         ? CosmeticGeometry.vector3(0.0, 0.0, 1.0)
         : CosmeticGeometry.normalize(CosmeticGeometry.subtractVectors(cameraPosition, point));
      double[] horizontalAxis = CosmeticGeometry.crossProduct(CosmeticGeometry.vector3(0.0, 1.0, 0.0), viewDirection);
      if (Math.sqrt(CosmeticGeometry.dotProduct(horizontalAxis, horizontalAxis)) < 1.0E-4) {
         horizontalAxis = CosmeticGeometry.vector3(1.0, 0.0, 0.0);
      } else {
         horizontalAxis = CosmeticGeometry.normalize(horizontalAxis);
      }

      double[] verticalAxis = CosmeticGeometry.crossProduct(viewDirection, horizontalAxis);
      double cameraDistanceFade = AuraGeometryUtils.cameraDistanceVisibility(cameraPosition, point[0], point[1], point[2], context.getRenderScale());
      double outerSize = 0.11 * (0.5 + 0.5 * opacity);
      double innerSize = outerSize * 0.22;
      double[] sparkCenter = CosmeticGeometry.vector3(
         point[0] + viewDirection[0] * CAMERA_OFFSET * 2.0,
         point[1] + viewDirection[1] * CAMERA_OFFSET * 2.0,
         point[2] + viewDirection[2] * CAMERA_OFFSET * 2.0
      );
      int coreColor = CosmeticColorUtils.blendTowardWhite(CosmeticColorUtils.blendArgb(context.primaryColor, context.secondaryColor, 0.6), 0.9);
      double coreOpacity = Math.min(1.0, 0.95 * opacity * cameraDistanceFade);
      int visibleCoreColor = CosmeticColorUtils.withAlpha(coreColor, coreOpacity);
      int transparentEdgeColor = CosmeticColorUtils.withAlpha(CosmeticColorUtils.blendTowardWhite(edgeColor, 0.3), 0.0);
      double[][][] crossAxes = {
         {horizontalAxis, verticalAxis},
         {verticalAxis, horizontalAxis}
      };

      for (double[][] axes : crossAxes) {
         double[] firstAxis = axes[0];
         double[] secondAxis = axes[1];
         double[] left = CosmeticGeometry.vector3(
            sparkCenter[0] - firstAxis[0] * outerSize,
            sparkCenter[1] - firstAxis[1] * outerSize,
            sparkCenter[2] - firstAxis[2] * outerSize
         );
         double[] right = CosmeticGeometry.vector3(
            sparkCenter[0] + firstAxis[0] * outerSize,
            sparkCenter[1] + firstAxis[1] * outerSize,
            sparkCenter[2] + firstAxis[2] * outerSize
         );
         double[] upper = CosmeticGeometry.vector3(
            sparkCenter[0] + secondAxis[0] * innerSize,
            sparkCenter[1] + secondAxis[1] * innerSize,
            sparkCenter[2] + secondAxis[2] * innerSize
         );
         double[] lower = CosmeticGeometry.vector3(
            sparkCenter[0] - secondAxis[0] * innerSize,
            sparkCenter[1] - secondAxis[1] * innerSize,
            sparkCenter[2] - secondAxis[2] * innerSize
         );
         context.drawTriangle(left, upper, lower, transparentEdgeColor, visibleCoreColor, visibleCoreColor);
         context.drawTriangle(right, upper, lower, transparentEdgeColor, visibleCoreColor, visibleCoreColor);
      }
   }
}
