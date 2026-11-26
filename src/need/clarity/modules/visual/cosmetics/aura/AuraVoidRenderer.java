package need.clarity.modules.visual.cosmetics.aura;

import need.clarity.modules.visual.cosmetics.CosmeticColorSampler;
import need.clarity.modules.visual.cosmetics.CosmeticColorUtils;
import need.clarity.modules.visual.cosmetics.CosmeticGeometry;
import need.clarity.modules.visual.cosmetics.CosmeticRenderContext;

public final class AuraVoidRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int DEFAULT_PRIMARY_COLOR = 13073919;
   public static final int DEFAULT_SECONDARY_COLOR = 3805050;
   public static final int TRIANGLE_COUNT = 360;
   private static final int CORE_SPIRAL_COUNT = 4;
   private static final int CORE_SPIRAL_SEGMENT_COUNT = 8;
   private static final int VOID_STRAND_COUNT = 6;
   private static final int VOID_SHARD_COUNT = 8;
   private static final int VOID_PARTICLE_COUNT = 22;
   private static final double CORE_RING_THICKNESS = 0.012;
   private static final double STRAND_THICKNESS = 0.02;
   private static final double WISP_RING_HEIGHT = 0.028;
   private final AuraElementSettings settings;

   public AuraVoidRenderer() {
      this(AuraElementSettings.defaults());
   }

   public AuraVoidRenderer(AuraElementSettings settings) {
      this.settings = settings;
   }

   @Override
   public void render(CosmeticRenderContext context) {
      double animationPhase = context.animate ? context.animationTime : 0.0;
      double radius = 0.35 + 0.75 * this.settings.radius();
      double bodyHeight = this.settings.bodyHeight();
      double[] ringPoints = context.getCameraPositionInLocalSpace();
      this.drawCore(context, ringPoints, radius, animationPhase);

      for (int strandIndex = 0; strandIndex < 6; strandIndex++) {
         this.drawVoidStrand(context, ringPoints, radius, bodyHeight, strandIndex, animationPhase);
      }

      for (int shardIndex = 0; shardIndex < 8; shardIndex++) {
         this.drawVoidShard(context, ringPoints, radius, bodyHeight, shardIndex, animationPhase);
      }

      this.drawEventHorizon(context, radius, bodyHeight, animationPhase);
      this.drawVoidParticles(context, ringPoints, radius, bodyHeight, animationPhase);
   }

   private void drawCore(CosmeticRenderContext context, double[] ringPoints, double radius, double animationPhase) {
      double breathingScale = 1.0;
      if (context.animate) {
         breathingScale += 0.025 * Math.sin(animationPhase * 1.7);
      }

      double coreRadius = radius * breathingScale;
      int dimCoreColor = CosmeticColorUtils.scaleBrightness(context.secondaryColor, 0.16);
      int brightCoreColor = CosmeticColorUtils.scaleBrightness(context.secondaryColor, 0.55);
      int accentColor = CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.2);
      double coreRingThickness = 0.012;
      double outerRingRadius = coreRadius * 1.15;
      CosmeticColorSampler coreSampler = (angle, radialProgress) -> CosmeticColorUtils.withAlpha(
         CosmeticColorUtils.blendArgb(dimCoreColor, brightCoreColor, radialProgress * radialProgress),
         0.88 * (1.0 - CosmeticGeometry.smoothStep((radialProgress - 0.72) / 0.28))
      );
      CosmeticGeometry.drawHorizontalDisk(context, coreRingThickness, outerRingRadius, 24, coreSampler);

      double firstWispInnerRadius = coreRadius * 0.8;
      double firstWispOuterRadius = coreRadius * 0.9;
      CosmeticColorSampler firstWispSampler = (angle, radialProgress) -> CosmeticColorUtils.withAlpha(
         CosmeticColorUtils.blendArgb(context.secondaryColor, accentColor, radialProgress),
         rippleFactor(angle, animationPhase) * radialProgress
      );
      CosmeticGeometry.drawHorizontalRing(context, 0.028, firstWispInnerRadius, firstWispOuterRadius, 20, firstWispSampler);

      double secondWispInnerRadius = coreRadius * 0.9;
      double secondWispOuterRadius = coreRadius;
      CosmeticColorSampler secondWispSampler = (angle, radialProgress) -> CosmeticColorUtils.withAlpha(
         CosmeticColorUtils.blendArgb(accentColor, context.primaryColor, radialProgress),
         rippleFactor(angle, animationPhase) * (1.0 - radialProgress)
      );
      CosmeticGeometry.drawHorizontalRing(context, 0.028, secondWispInnerRadius, secondWispOuterRadius, 20, secondWispSampler);

      double strandRotation = context.animate ? animationPhase * 0.7 : 0.0;
      for (int strandIndex = 0; strandIndex < 4; strandIndex++) {
         double initialAngle = (Math.PI * 2) * strandIndex / 4.0 + strandRotation;
         double previousX = 0.0;
         double previousZ = 0.0;

         for (int segmentIndex = 0; segmentIndex <= 8; segmentIndex++) {
            double segmentProgress = segmentIndex / 8.0;
            double strandRadius = coreRadius * (0.88 - 0.76 * segmentProgress);
            double strandAngle = initialAngle + 2.0 * segmentProgress;
            double currentX = strandRadius * Math.cos(strandAngle);
            double currentZ = strandRadius * Math.sin(strandAngle);
            if (segmentIndex > 0) {
               double previousProgress = (segmentIndex - 1) / 8.0;
               int startColor = strandColor(context, accentColor, previousProgress);
               int endColor = strandColor(context, accentColor, segmentProgress);
               double strandWidth = 0.11 * (1.0 - 0.55 * previousProgress);
               CosmeticGeometry.drawCuboid(context, previousX, previousZ, currentX, currentZ, strandWidth, 0.02, startColor, endColor);
            }

            previousX = currentX;
            previousZ = currentZ;
         }
      }

      double horizonRadius = 0.055;
      if (context.animate) {
         horizonRadius += 0.012 * Math.sin(animationPhase * 4.0);
      }

      int horizonColor = CosmeticColorUtils.withAlpha(-1, 0.9);
      int transparentAccent = CosmeticColorUtils.withAlpha(context.primaryColor, 0.0);
      AuraGeometryUtils.drawRadialGradientDisk(context, 0.0, 0.0, horizonRadius, 0.028, 8, 0.0, horizonColor, transparentAccent);
   }

   private static double rippleFactor(double angle, double animationPhase) {
      double wave = 0.5 + 0.5 * Math.cos((Math.PI * 2) * (angle * 2.0 - animationPhase * 0.35));
      return 0.3 + 0.6 * wave;
   }

   private static int strandColor(CosmeticRenderContext context, int accentColor, double progress) {
      return CosmeticColorUtils.withAlpha(
         CosmeticColorUtils.blendArgb(accentColor, context.primaryColor, progress),
         0.65 * Math.pow(1.0 - progress, 0.8)
      );
   }

   private void drawVoidStrand(
      CosmeticRenderContext context,
      double[] ringPoints,
      double radius,
      double bodyHeight,
      int strandIndex,
      double animationPhase
   ) {
      double strandAngle = (Math.PI * 2)
         * (strandIndex + 0.3 * (CosmeticGeometry.seededRandom(strandIndex * 31 + 1) - 0.5)) / 6.0;
      double animatedRotation = context.animate ? animationPhase * 0.18 : 0.0;
      strandAngle += animatedRotation;
      double strandRadius = radius * (0.8 + 0.12 * CosmeticGeometry.seededRandom(strandIndex * 31 + 2));
      double strandHeight = bodyHeight * (0.5 + 0.42 * CosmeticGeometry.seededRandom(strandIndex * 31 + 3));
      double cosAngle = Math.cos(strandAngle);
      double sinAngle = Math.sin(strandAngle);
      double tangentX = -sinAngle;
      double wavingOffset = context.animate ? 0.1 * Math.sin(animationPhase * 1.3 + strandIndex * 2.2) : 0.0;
      double[] strandStart = CosmeticGeometry.vector3(strandRadius * cosAngle, 0.02, strandRadius * sinAngle);
      double[] strandUpper = CosmeticGeometry.vector3(
         (strandRadius + 0.05) * cosAngle + tangentX * 0.25,
         strandHeight * 0.35,
         (strandRadius + 0.05) * sinAngle + cosAngle * 0.25
      );
      double[] strandTip = CosmeticGeometry.vector3(
         strandRadius * 0.65 * cosAngle + tangentX * (0.35 + wavingOffset),
         strandHeight * 0.72,
         strandRadius * 0.65 * sinAngle + cosAngle * (0.35 + wavingOffset)
      );
      double[] strandEnd = CosmeticGeometry.vector3(
         strandRadius * 0.28 * cosAngle + tangentX * 0.42,
         strandHeight,
         strandRadius * 0.28 * sinAngle + cosAngle * 0.42
      );
      double[][] controlPoints = {strandStart, strandUpper, strandTip, strandEnd};
      double[][] strandPath = CosmeticGeometry.sampleBezierPath(5, controlPoints);
      double[] midpoint = strandPath[2];
      double visibility = AuraGeometryUtils.cameraDistanceVisibility(ringPoints, midpoint[0], midpoint[1], midpoint[2], context.getRenderScale());
      if (visibility <= 0.03) {
         return;
      }

      double[] ribbonWidths = new double[6];
      for (int widthIndex = 0; widthIndex <= 5; widthIndex++) {
         double progress = (double)widthIndex / 5;
         double taper = Math.pow(progress, 0.9);
         ribbonWidths[widthIndex] = 0.22 * (1.0 - taper) + 0.01;
      }

      this.drawRibbonRails(context, strandPath, ribbonWidths, CosmeticGeometry.vector3(tangentX, 0.0, cosAngle), visibility);
      this.drawRibbonRails(context, strandPath, ribbonWidths, CosmeticGeometry.vector3(cosAngle, 0.0, sinAngle), visibility);
   }

   private void drawRibbonRails(
      CosmeticRenderContext context, double[][] path, double[] halfWidths, double[] direction, double visibility
   ) {
      int pointCount = path.length;
      double[][] positiveEdge = new double[pointCount][];
      double[][] negativeEdge = new double[pointCount][];

      for (int pointIndex = 0; pointIndex < pointCount; pointIndex++) {
         double[] point = CosmeticGeometry.normalizedTangentAt(path, pointIndex);
         double projection = CosmeticGeometry.dotProduct(direction, point);
         double[] offset = {
            direction[0] - point[0] * projection,
            direction[1] - point[1] * projection,
            direction[2] - point[2] * projection
         };
         double[] offsetDirection = CosmeticGeometry.normalize(offset);
         double halfWidth = halfWidths[pointIndex] * 0.5;
         positiveEdge[pointIndex] = CosmeticGeometry.vector3(
            path[pointIndex][0] + offsetDirection[0] * halfWidth,
            path[pointIndex][1] + offsetDirection[1] * halfWidth,
            path[pointIndex][2] + offsetDirection[2] * halfWidth
         );
         negativeEdge[pointIndex] = CosmeticGeometry.vector3(
            path[pointIndex][0] - offsetDirection[0] * halfWidth,
            path[pointIndex][1] - offsetDirection[1] * halfWidth,
            path[pointIndex][2] - offsetDirection[2] * halfWidth
         );
      }

      int ribbonColor = CosmeticColorUtils.scaleBrightness(context.secondaryColor, 0.22);
      int highlightColor = CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.1);
      for (int segmentIndex = 0; segmentIndex < pointCount - 1; segmentIndex++) {
         double startProgress = segmentIndex / (pointCount - 1.0);
         double endProgress = (segmentIndex + 1) / (pointCount - 1.0);
         double startTaper = 1.0 - Math.pow(startProgress, 2.6);
         double endTaper = 1.0 - Math.pow(endProgress, 2.6);
         int startCoreColor = AuraGeometryUtils.scaleAlpha(CosmeticColorUtils.withAlpha(ribbonColor, 0.86 * startTaper), visibility);
         int endCoreColor = AuraGeometryUtils.scaleAlpha(CosmeticColorUtils.withAlpha(ribbonColor, 0.86 * endTaper), visibility);
         int startHighlight = AuraGeometryUtils.scaleAlpha(CosmeticColorUtils.withAlpha(highlightColor, 0.5 * startTaper), visibility);
         int endHighlight = AuraGeometryUtils.scaleAlpha(CosmeticColorUtils.withAlpha(highlightColor, 0.5 * endTaper), visibility);
         context.drawQuad(
            positiveEdge[segmentIndex],
            path[segmentIndex],
            path[segmentIndex + 1],
            positiveEdge[segmentIndex + 1],
            startHighlight,
            startCoreColor,
            endCoreColor,
            endHighlight
         );
         context.drawQuad(
            path[segmentIndex],
            negativeEdge[segmentIndex],
            negativeEdge[segmentIndex + 1],
            path[segmentIndex + 1],
            startCoreColor,
            startHighlight,
            endHighlight,
            endCoreColor
         );
      }
   }

   private void drawVoidShard(
      CosmeticRenderContext context,
      double[] ringPoints,
      double radius,
      double bodyHeight,
      int shardIndex,
      double animationPhase
   ) {
      double side = shardIndex % 2 == 0 ? 1.0 : -1.0;
      double sideOffset = 0.16 * side * (0.7 + 0.6 * CosmeticGeometry.seededRandom(shardIndex * 37 + 1));
      double shardAngle = (Math.PI * 2)
         * (shardIndex + 0.3 * (CosmeticGeometry.seededRandom(shardIndex * 37 + 2) - 0.5)) / 8.0;
      if (context.animate) {
         shardAngle += animationPhase * sideOffset;
      }

      double shardRadius = radius * (0.72 + 0.34 * CosmeticGeometry.seededRandom(shardIndex * 37 + 3));
      double shardHeight = bodyHeight * (0.16 + 0.7 * CosmeticGeometry.seededRandom(shardIndex * 37 + 4));
      double verticalWobble = context.animate ? 0.07 * Math.sin(animationPhase * 1.1 + shardIndex * 1.9) : 0.0;
      double shardY = shardHeight + verticalWobble;
      double shardWidth = 0.22 + 0.16 * CosmeticGeometry.seededRandom(shardIndex * 37 + 5);
      double shardThickness = shardWidth * 0.34;
      double shardX = shardRadius * Math.cos(shardAngle);
      double shardZ = shardRadius * Math.sin(shardAngle);
      double visibility = AuraGeometryUtils.cameraDistanceVisibility(ringPoints, shardX, shardY, shardZ, context.getRenderScale());
      if (visibility <= 0.03) {
         return;
      }

      int coreColor = CosmeticColorUtils.withAlpha(CosmeticColorUtils.scaleBrightness(context.secondaryColor, 0.35), 0.92);
      int accentColor = CosmeticColorUtils.withAlpha(CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.15), 0.96);
      CosmeticColorSampler shardColor = AuraGeometryUtils.scaleAlpha(
         (u, v) -> CosmeticColorUtils.blendArgb(coreColor, accentColor, Math.pow(v, 1.6)), visibility
      );
      context.pushTransform();
      context.translate(shardX, shardY, shardZ);
      double shardRotation = context.animate ? animationPhase * 0.9 * side + shardIndex : shardIndex;
      context.rotateY(shardRotation);
      double tilt = (shardIndex % 3 - 1) * 0.35;
      if (context.animate) {
         tilt += 0.25 * Math.sin(animationPhase * 0.8 + shardIndex);
      }

      context.rotateZ(tilt);
      CosmeticGeometry.drawConeSegment(
         context,
         CosmeticGeometry.vector3(0.0, 0.0, 0.0),
         CosmeticGeometry.vector3(0.0, shardWidth, 0.0),
         shardThickness,
         4,
         shardColor
      );
      CosmeticGeometry.drawConeSegment(
         context,
         CosmeticGeometry.vector3(0.0, 0.0, 0.0),
         CosmeticGeometry.vector3(0.0, -shardWidth * 0.75, 0.0),
         shardThickness,
         4,
         shardColor
      );
      context.popTransform();
   }

   private void drawEventHorizon(CosmeticRenderContext context, double radius, double bodyHeight, double animationPhase) {
      double horizonRadius = radius * 0.92;
      context.pushTransform();
      context.translate(0.0, bodyHeight * 0.5, 0.0);
      double spin = context.animate ? animationPhase * 0.35 : 0.6;
      context.rotateY(spin);
      double wobble = context.animate ? 0.08 * Math.sin(animationPhase * 0.6) : 0.0;
      context.rotateZ(1.05 + wobble);
      double[] center = context.getCameraPositionInLocalSpace();
      double visibilityScale = context.getRenderScale();
      int darkAccent = CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.35);
      int foregroundColor = context.primaryColor;
      double outerRadius = horizonRadius + 0.1;
      CosmeticColorSampler horizonSampler = (angleProgress, radialProgress) -> {
         double angle = (Math.PI * 2) * angleProgress;
         double animatedWave = Math.pow(0.5 + 0.5 * Math.cos((Math.PI * 2) * (angleProgress - animationPhase * 0.22)), 3.0);
         double visibility = (0.3 + 0.62 * animatedWave)
            * AuraGeometryUtils.cameraDistanceVisibility(
               center,
               horizonRadius * Math.cos(angle),
               0.0,
               horizonRadius * Math.sin(angle),
               visibilityScale
            );
         int color = CosmeticColorUtils.blendArgb(foregroundColor, darkAccent, animatedWave);
         return CosmeticColorUtils.withAlpha(color, visibility);
      };
      CosmeticGeometry.drawHorizontalRing(context, 0.0, horizonRadius, outerRadius, 28, horizonSampler);
      context.popTransform();
   }

   private void drawVoidParticles(
      CosmeticRenderContext context, double[] ringPoints, double radius, double bodyHeight, double animationPhase
   ) {
      for (int particleIndex = 0; particleIndex < 22; particleIndex++) {
         double particleSpeed = 2.5 + 2.0 * CosmeticGeometry.seededRandom(particleIndex * 41 + 1);
         double progressSeed = CosmeticGeometry.seededRandom(particleIndex * 41 + 2);
         double particleProgress;
         if (context.animate) {
            particleProgress = AuraGeometryUtils.wrapUnitInterval(animationPhase / particleSpeed + progressSeed);
         } else {
            particleProgress = progressSeed;
         }

         double angle = (Math.PI * 2) * CosmeticGeometry.seededRandom(particleIndex * 41 + 3) + particleProgress * 3.4;
         double particleRadius = radius * 1.5 * Math.pow(1.0 - particleProgress, 1.3) + 0.05;
         double x = particleRadius * Math.cos(angle);
         double z = particleRadius * Math.sin(angle);
         double y = 0.03 + particleProgress * particleProgress * bodyHeight * 0.6;
         double visibility = 0.9 * Math.sin(Math.PI * Math.pow(particleProgress, 0.6))
            * AuraGeometryUtils.cameraDistanceVisibility(ringPoints, x, y, z, context.getRenderScale());
         if (visibility < 0.04) {
            continue;
         }

         double particleSize = 0.026 * (0.8 + 0.5 * CosmeticGeometry.seededRandom(particleIndex * 41 + 4));
         int highlight = CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.2);
         double colorBlend = particleProgress * particleProgress;
         int particleColor = CosmeticColorUtils.withAlpha(CosmeticColorUtils.blendArgb(highlight, -1, colorBlend), visibility);
         context.drawQuad(
            CosmeticGeometry.vector3(x - particleSize, y, z),
            CosmeticGeometry.vector3(x, y - particleSize * 1.6, z),
            CosmeticGeometry.vector3(x + particleSize, y, z),
            CosmeticGeometry.vector3(x, y + particleSize * 1.6, z),
            particleColor
         );
         context.drawQuad(
            CosmeticGeometry.vector3(x, y, z - particleSize),
            CosmeticGeometry.vector3(x, y - particleSize * 1.6, z),
            CosmeticGeometry.vector3(x, y, z + particleSize),
            CosmeticGeometry.vector3(x, y + particleSize * 1.6, z),
            particleColor
         );
      }
   }
}
