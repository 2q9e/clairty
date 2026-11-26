package need.clarity.modules.visual.cosmetics.aura;

public final class AuraSakuraRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int DEFAULT_PRIMARY_COLOR = 16763103;
   public static final int DEFAULT_SECONDARY_COLOR = 16735902;
   public static final int TRIANGLE_COUNT = 284;
   private static final int FLOWER_COUNT = 2;
   private static final int PETAL_COUNT = 22;
   private static final int BLOSSOM_COUNT = 4;
   private static final int FALLING_PETAL_COUNT = 14;
   private static final int SPARKLE_COUNT = 28;
   private static final int FLOWER_RIBBON_SEGMENT_COUNT = 15;
   private static final int BLOSSOM_CENTER_COLOR = 16771238;
   private final AuraElementSettings settings;

   public AuraSakuraRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraElementSettings.defaults());
   }

   public AuraSakuraRenderer(AuraElementSettings settings) {
      this.settings = settings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double animationTime;
      if (context.animate) {
         animationTime = context.animationTime;
      } else {
         animationTime = 0.0;
      }

      double effectTime = animationTime;
      double effectRadius = 0.45 + 0.5 * this.settings.radius();
      double effectHeight = this.settings.bodyHeight();
      double[] cameraPosition = context.getCameraPositionInLocalSpace();
      this.drawSakuraBaseRing(context, effectRadius);

      for (int sparkleIndex = 0; sparkleIndex < 28; sparkleIndex++) {
         this.drawSparkle(context, effectRadius, sparkleIndex, effectTime);
      }

      for (int flowerIndex = 0; flowerIndex < 2; flowerIndex++) {
         this.drawFlowerRibbon(context, effectRadius, effectHeight, flowerIndex, effectTime);

         for (int petalIndex = 0; petalIndex < 22; petalIndex++) {
            this.drawFlowerPetal(context, cameraPosition, effectRadius, effectHeight, flowerIndex, petalIndex, effectTime);
         }
      }

      for (int fallingPetalIndex = 0; fallingPetalIndex < 14; fallingPetalIndex++) {
         this.drawFallingPetal(context, cameraPosition, effectRadius, effectHeight, fallingPetalIndex, effectTime);
      }

      for (int blossomIndex = 0; blossomIndex < 4; blossomIndex++) {
         this.drawBlossomCluster(context, cameraPosition, effectRadius, effectHeight, blossomIndex, effectTime);
      }
   }

   private void drawSakuraBaseRing(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double effectRadius) {
      int secondaryColor = context.secondaryColor;
      int primaryColor = context.primaryColor;
      double ringHeight = 0.014;
      double innerRadius = 0.1;
      double outerRadius = effectRadius * 1.2;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler ringColorSampler = (angleFraction, radialFraction) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, radialFraction), 0.26 * Math.pow(1.0 - radialFraction, 1.3)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, ringHeight, innerRadius, outerRadius, 24, ringColorSampler);
   }

   private void drawPetal(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double petalSize, double facingScale, double visibility) {
      int basePetalColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(context.secondaryColor, context.primaryColor, 0.15), facingScale), 0.95
         ),
         visibility
      );
      int middlePetalColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(context.secondaryColor, context.primaryColor, 0.55), facingScale), 0.95
         ),
         visibility
      );
      int centerPetalColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.45), facingScale), 0.93
         ),
         visibility
      );
      int highlightPetalColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.25), facingScale), 0.9
         ),
         visibility
      );
      double halfPetalSize = 0.5 * petalSize;
      double[] flowerCenter = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, 0.0);
      double[] leftPetalBase = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-halfPetalSize, 0.1 * petalSize, 0.5 * petalSize);
      double[] rightPetalBase = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(halfPetalSize, 0.1 * petalSize, 0.5 * petalSize);
      double[] leftPetalTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-0.55 * halfPetalSize, 0.18 * petalSize, petalSize);
      double[] rightPetalTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.55 * halfPetalSize, 0.18 * petalSize, petalSize);
      double[] upperPetalTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.1 * petalSize, 0.86 * petalSize);
      double[] leftPetalBaseAlias = leftPetalBase;
      context.drawQuad(flowerCenter, leftPetalBaseAlias, leftPetalTip, upperPetalTip, basePetalColor, middlePetalColor, centerPetalColor, highlightPetalColor);
      context.drawQuad(flowerCenter, upperPetalTip, rightPetalTip, rightPetalBase, basePetalColor, highlightPetalColor, centerPetalColor, middlePetalColor);
   }

   private double petalFacingScale(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      return 0.78 + 0.34 * context.getCameraAlignment(need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, 0.0), need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 1.0, 0.0));
   }

   private double petalProgress(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, int flowerIndex, int petalIndex, double animationTime) {
      double petalProgress = (petalIndex + 0.5 * flowerIndex) / 22.0;
      double wrappedProgress;
      if (context.animate) {
         wrappedProgress = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.wrapUnitInterval(petalProgress + animationTime * 0.075);
      } else {
         wrappedProgress = petalProgress % 1.0;
      }

      return wrappedProgress;
   }

   private double[] petalPosition(int flowerIndex, double petalProgress, double animationTime, double effectRadius, double effectHeight, boolean animated) {
      double baseAngle = Math.PI * flowerIndex + petalProgress * (Math.PI * 2) * 1.6;
      double animationAngleOffset;
      if (animated) {
         animationAngleOffset = animationTime * 0.5;
      } else {
         animationAngleOffset = 0.0;
      }

      double angle = baseAngle + animationAngleOffset;
      double baseRadius = effectRadius * (0.62 + 0.55 * petalProgress);
      double baseRadiusScale = 1.0;
      double radiusPulse;
      if (animated) {
         radiusPulse = 0.06 * Math.sin(petalProgress * 9.0 + animationTime);
      } else {
         radiusPulse = 0.0;
      }

      double radiusScale = baseRadiusScale + radiusPulse;
      double radialDistance = baseRadius * radiusScale;
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(radialDistance * Math.cos(angle), 0.03 + petalProgress * (effectHeight + 0.25), radialDistance * Math.sin(angle));
   }

   private void drawFlowerPetal(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] cameraPosition, double effectRadius, double effectHeight, int flowerIndex, int petalIndex, double animationTime) {
      double petalProgress = this.petalProgress(context, flowerIndex, petalIndex, animationTime);
      double[] petalPosition = this.petalPosition(flowerIndex, petalProgress, animationTime, effectRadius, effectHeight, context.animate);
      double lifetimeFade = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(petalProgress / 0.08) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((1.0 - petalProgress) / 0.15);
      double visibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(cameraPosition, petalPosition[0], petalPosition[1], petalPosition[2], context.getRenderScale()) * lifetimeFade;
      if (!(visibility <= 0.03)) {
         int petalSeed = flowerIndex * 50 + petalIndex;
         double petalSize = 0.13 + 0.05 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(petalSeed * 17 + 1);
         double bearingAngle = Math.atan2(petalPosition[2], petalPosition[0]);
         context.pushTransform();
         context.translate(petalPosition[0], petalPosition[1], petalPosition[2]);
         double baseRotation = -bearingAngle + (Math.PI / 2);
         double animationRotation;
         if (context.animate) {
            animationRotation = animationTime * 1.4;
         } else {
            animationRotation = 0.0;
         }

         double petalRotation = baseRotation + animationRotation + petalSeed;
         context.rotateY(petalRotation);
         double rotationBase = 0.6;
         double rotationPulse;
         if (context.animate) {
            rotationPulse = 0.9 * Math.sin(animationTime * 2.0 + petalSeed * 1.3);
         } else {
            rotationPulse = 0.3;
         }

         double rotationX = rotationBase + rotationPulse;
         context.rotateX(rotationX);
         double rotationZ;
         if (context.animate) {
            rotationZ = 0.6 * Math.sin(animationTime * 1.5 + petalSeed * 0.7);
         } else {
            rotationZ = 0.2;
         }

         context.rotateZ(rotationZ);
         context.translate(0.0, 0.0, -0.5 * petalSize);
         this.drawPetal(context, petalSize, this.petalFacingScale(context), visibility);
         context.popTransform();
      }
   }

   private void drawFlowerRibbon(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double effectRadius, double effectHeight, int flowerIndex, double animationTime) {
      double[][] ribbonPoints = new double[16][];

      for (int pointIndex = 0; pointIndex <= 15; pointIndex++) {
         ribbonPoints[pointIndex] = this.petalPosition(flowerIndex, 0.03 + 0.94 * pointIndex / 15, animationTime, effectRadius, effectHeight, context.animate);
      }

      double ribbonHalfWidth = 0.07;
      int ribbonShadowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.2);
      int ribbonBaseColor = context.secondaryColor;

      for (int segmentIndex = 0; segmentIndex < 15; segmentIndex++) {
         double segmentStart = (double)segmentIndex / 15;
         double segmentEnd = (double)(segmentIndex + 1) / 15;
         int segmentStartColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(ribbonBaseColor, ribbonShadowColor, segmentStart), 0.28 * Math.sin(Math.PI * segmentStart));
         int segmentEndColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(ribbonBaseColor, ribbonShadowColor, segmentEnd), 0.28 * Math.sin(Math.PI * segmentEnd));
         double[] startPoint = ribbonPoints[segmentIndex];
         double[] endPoint = ribbonPoints[segmentIndex + 1];
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(startPoint[0], startPoint[1] + ribbonHalfWidth, startPoint[2]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(startPoint[0], startPoint[1] - ribbonHalfWidth, startPoint[2]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(endPoint[0], endPoint[1] - ribbonHalfWidth, endPoint[2]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(endPoint[0], endPoint[1] + ribbonHalfWidth, endPoint[2]),
            segmentStartColor,
            segmentStartColor,
            segmentEndColor,
            segmentEndColor
         );
      }
   }

   private void drawFallingPetal(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] cameraPosition, double effectRadius, double effectHeight, int fallingPetalIndex, double animationTime) {
      double fallSpeed = 0.1 + 0.06 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(fallingPetalIndex * 43 + 1);
      double fallProgress;
      if (context.animate) {
         fallProgress = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.wrapUnitInterval(animationTime * fallSpeed + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(fallingPetalIndex * 43 + 2));
      } else {
         fallProgress = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(fallingPetalIndex * 43 + 2);
      }

      double initialAngle = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(fallingPetalIndex * 43 + 3);
      double travelRadius = Math.max(0.36, effectRadius * 1.25 * Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(fallingPetalIndex * 43 + 4)));
      double radialSway;
      if (context.animate) {
         radialSway = 0.1 * Math.sin(animationTime * 1.1 + fallingPetalIndex * 1.7);
      } else {
         radialSway = 0.0;
      }

      double baseX = travelRadius * Math.cos(initialAngle);
      double x = baseX + radialSway;
      double baseZ = travelRadius * Math.sin(initialAngle);
      double depthSway;
      if (context.animate) {
         depthSway = 0.08 * Math.cos(animationTime * 0.9 + fallingPetalIndex);
      } else {
         depthSway = 0.0;
      }

      double z = baseZ + depthSway;
      double y = (effectHeight + 0.6) * (1.0 - fallProgress) + 0.03;
      double lifetimeFade = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(fallProgress / 0.1) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((1.0 - fallProgress) / 0.12);
      double visibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(cameraPosition, x, y, z, context.getRenderScale()) * lifetimeFade;
      if (!(visibility <= 0.03)) {
         double petalSize = 0.09 + 0.05 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(fallingPetalIndex * 43 + 5);
         context.pushTransform();
         context.translate(x, y, z);
         double animationRotation;
         if (context.animate) {
            animationRotation = animationTime * 1.1;
         } else {
            animationRotation = 0.0;
         }

         double petalRotation = initialAngle + animationRotation + fallingPetalIndex;
         context.rotateY(petalRotation);
         double rotationBase = 0.8;
         double rotationPulse;
         if (context.animate) {
            rotationPulse = 1.0 * Math.sin(animationTime * 1.8 + fallingPetalIndex * 2.1);
         } else {
            rotationPulse = 0.2;
         }

         double rotationX = rotationBase + rotationPulse;
         context.rotateX(rotationX);
         double rotationZ;
         if (context.animate) {
            rotationZ = 0.7 * Math.sin(animationTime * 1.3 + fallingPetalIndex);
         } else {
            rotationZ = 0.1;
         }

         context.rotateZ(rotationZ);
         context.translate(0.0, 0.0, -0.5 * petalSize);
         this.drawPetal(context, petalSize, this.petalFacingScale(context), visibility);
         context.popTransform();
      }
   }

   private void drawSparkle(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double effectRadius, int sparkleIndex, double animationTime) {
      double sparkleRadius = effectRadius * 1.3 * Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkleIndex * 41 + 1));
      if (sparkleRadius < 0.32) {
         sparkleRadius += 0.32;
      }

      double sparkleAngle = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkleIndex * 41 + 2);
      double sparkleSize = 0.08 + 0.05 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkleIndex * 41 + 3);
      double verticalBob;
      if (context.animate) {
         verticalBob = 0.05 * Math.sin(animationTime * 0.7 + sparkleIndex * 1.3);
      } else {
         verticalBob = 0.0;
      }

      context.pushTransform();
      context.translate(sparkleRadius * Math.cos(sparkleAngle), 0.016 + 0.004 * (sparkleIndex % 3), sparkleRadius * Math.sin(sparkleAngle));
      context.rotateY((Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkleIndex * 41 + 4) + verticalBob);
      context.translate(0.0, 0.0, -0.5 * sparkleSize);
      this.drawPetal(context, sparkleSize, 0.9, 1.0);
      context.popTransform();
   }

   private void drawBlossomCluster(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] cameraPosition, double effectRadius, double effectHeight, int blossomIndex, double animationTime) {
      double baseAngle = (Math.PI * 2) * blossomIndex / 4.0;
      double animationAngleOffset;
      if (context.animate) {
         animationAngleOffset = animationTime * 0.22;
      } else {
         animationAngleOffset = 0.0;
      }

      double angle = baseAngle + animationAngleOffset;
      double blossomRadius = effectRadius * 1.05;
      double baseHeight = effectHeight * (0.24 + 0.52 * (blossomIndex * 3 % 4) / 3.0);
      double verticalBob;
      if (context.animate) {
         verticalBob = 0.06 * Math.sin(animationTime * 1.2 + blossomIndex * 1.9);
      } else {
         verticalBob = 0.0;
      }

      double y = baseHeight + verticalBob;
      double x = blossomRadius * Math.cos(angle);
      double z = blossomRadius * Math.sin(angle);
      double visibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(cameraPosition, x, y, z, context.getRenderScale());
      if (!(visibility <= 0.03)) {
         double petalSize = 0.17 + 0.03 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(blossomIndex * 47 + 1);
         context.pushTransform();
         context.translate(x, y, z);
         double baseRotation = -angle;
         double rotationPulse;
         if (context.animate) {
            rotationPulse = 0.6 * Math.sin(animationTime * 0.8 + blossomIndex);
         } else {
            rotationPulse = 0.0;
         }

         double blossomRotation = baseRotation + rotationPulse + blossomIndex;
         context.rotateY(blossomRotation);
         double tiltBase = -0.9;
         double tiltPulse;
         if (context.animate) {
            tiltPulse = 0.25 * Math.sin(animationTime * 1.1 + blossomIndex * 2.3);
         } else {
            tiltPulse = 0.0;
         }

         double tilt = tiltBase + tiltPulse;
         context.rotateX(tilt);
         double facingScale = this.petalFacingScale(context);

         for (int petalIndex = 0; petalIndex < 5; petalIndex++) {
            context.pushTransform();
            context.rotateY((Math.PI * 2) * petalIndex / 5.0);
            context.rotateX(-0.35);
            this.drawPetal(context, petalSize, facingScale, visibility);
            context.popTransform();
         }

         double centerOpacity = 0.95;
         int centerColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(16771238, centerOpacity), visibility);
         int secondaryColor = context.secondaryColor;
         double centerColorMix = 0.4;
         int centerEdgeColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(16771238, secondaryColor, centerColorMix), 0.9), visibility
         );
         double centerX = 0.0;
         double centerZ = 0.0;
         double centerRadius = petalSize * 0.22;
         double centerY = 0.006;
         double centerStartAngle = 0.0;
         int centerColorAlias = centerColor;
         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.drawRadialGradientDisk(context, centerX, centerZ, centerRadius, centerY, 5, centerStartAngle, centerColorAlias, centerEdgeColor);
         context.popTransform();
      }
   }
}
