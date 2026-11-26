package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class FlameCrownRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double CROWN_BASE_RADIUS = 0.262;
   static final double CROWN_TOP_RADIUS = 0.285;
   static final double CROWN_HEIGHT = 0.075;
   static final double HELMET_VERTICAL_OFFSET = 0.06;
   static final int CROWN_SEGMENT_COUNT = 28;
   static final int FLAME_COUNT = 7;
   static final int FLAME_PATH_SEGMENT_COUNT = 5;
   static final int SPARK_COUNT = 12;
   static final double[] FLAME_HEIGHT_SCALES;
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public FlameCrownRenderer() {
      this(HatRenderSettings.defaults());
   }

   public FlameCrownRenderer(HatRenderSettings renderSettings) {
      this.settings = renderSettings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double frameTime;
      if (context.animate) {
         frameTime = context.animationTime;
      } else {
         frameTime = 0.0;
      }

      double animationTime = frameTime;
      int primaryColor = context.primaryColor;
      int secondaryColor = context.secondaryColor;
      int flameAccentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(secondaryColor, 0.78);
      context.pushTransform();
      double translateX = 0.0;
      double translateY;
      if (this.settings.helmet()) {
         translateY = 0.06;
      } else {
         translateY = 0.0;
      }

      double translateZ = 0.0;
      context.translate(translateX, translateY, translateZ);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler flameColorSampler = (positionProgress, shadeProgress) -> {
         double flameWave = 0.5 + 0.5 * Math.sin(positionProgress * (Math.PI * 2) * 7.0 + animationTime * 1.6 + 1.7 * Math.sin(positionProgress * (Math.PI * 2) * 3.0));
         double flameStrength = (0.1 + 0.75 * shadeProgress * shadeProgress) * (0.45 + 0.55 * flameWave);
         int shadowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.1);
         double flameColorStrength = flameStrength;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(flameAccentColor, shadowColor, flameColorStrength);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(context, 0.0, 0.075, 0.262, 0.285, 28, flameColorSampler, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler crownRingColorSampler = (positionProgress, shadeProgress) -> {
         double ringWave = 0.5 + 0.5 * Math.sin(animationTime * 5.0 + positionProgress * (Math.PI * 2) * 4.0);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, 0.35 + 0.5 * ringWave);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(context, 0.062, 0.079, 0.283, 0.29, 28, crownRingColorSampler, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler accentRingColorSampler = (unusedPosition, unusedProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(secondaryColor, 0.68);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(context, 0.0, 0.014, 0.265, 0.272, 28, accentRingColorSampler, false, false);

      for (int crownFlameIndex = 0; crownFlameIndex < 7; crownFlameIndex++) {
         this.renderFlame(context, crownFlameIndex, (Math.PI / 2) + crownFlameIndex * (Math.PI * 2) / 7.0, FLAME_HEIGHT_SCALES[crownFlameIndex], animationTime, primaryColor, secondaryColor);
      }

      for (byte spikeIndex = 0; spikeIndex < 7; spikeIndex += 1) {
         double spikeAngle = (Math.PI / 2) + (spikeIndex + 0.5) * (Math.PI * 2) / 7.0;
         double spikePulse = 0.85 + 0.15 * Math.sin(animationTime * 7.3 + spikeIndex * 2.3);
         double[] spikeBase = HatMeshPrimitives.pointOnRing(0.27299999999999996, spikeAngle, 0.071);
         double spikeWobble = 0.014 * Math.sin(animationTime * 3.1 + spikeIndex * 1.7);
         double[] spikeTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(
            spikeBase, 0.028 * Math.cos(spikeAngle) - spikeWobble * Math.sin(spikeAngle), 0.095 * spikePulse, 0.028 * Math.sin(spikeAngle) + spikeWobble * Math.cos(spikeAngle)
         );
         double spikeRadius = 0.03;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler spikeColorSampler = (unusedPosition, positionProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, positionProgress * 0.7), 0.9 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((positionProgress - 0.3) / 0.7))
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(context, spikeBase, spikeTip, spikeRadius, 3, spikeColorSampler);
      }

      for (byte sparkIndex = 0; sparkIndex < 12; sparkIndex += 1) {
         double randomPhase = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkIndex * 7 + 3);
         double sparkFlicker = wrapUnitInterval(animationTime * (0.2 + 0.1 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkIndex + 41)) + randomPhase);
         double sparkAzimuth = (Math.PI / 2) + sparkIndex * (Math.PI * 2) / 12.0;
         double rotationTime = animationTime * 0.7;
         byte rotationSign;
         if (sparkIndex % 2 == 0) {
            rotationSign = 1;
         } else {
            rotationSign = -1;
         }

         double rotationDirection = rotationSign;
         double rotationOffset = rotationTime * rotationDirection;
         double sparkAngle = sparkAzimuth + rotationOffset + sparkFlicker * 1.4;
         double sparkLength = 0.07 + 0.19 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkIndex * 5 + 11) + 0.03 * sparkFlicker;
         double sparkRadius = 0.14500000000000002 + sparkFlicker * (0.3 + 0.24 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkIndex * 3 + 17));
         double sparkBrightness = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(sparkFlicker * 7.0) * (1.0 - sparkFlicker * sparkFlicker);
         int sparkBaseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.55), secondaryColor, sparkFlicker);
         double sparkVisibility = sparkBrightness;
         int sparkColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(sparkBaseColor, sparkVisibility);
         double sparkRadiusForMesh = sparkRadius;
         double[] sparkPosition = HatMeshPrimitives.pointOnRing(sparkLength, sparkAngle, sparkRadiusForMesh);
         double sparkMarkerRadius = 0.011 * (1.0 - 0.55 * sparkFlicker);
         HatMeshPrimitives.drawBead(context, sparkPosition, sparkMarkerRadius, sparkColor);
      }

      context.popTransform();
   }

   private static double wrapUnitInterval(double progress) {
      return progress - Math.floor(progress);
   }

   private void renderFlame(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, int flameIndex, double flameAngle, double flameHeightScale, double animationTime, int primaryColor, int secondaryColor) {
      double waveScale = 0.86 + 0.14 * Math.sin(animationTime * 6.3 + flameIndex * 1.9) * Math.sin(animationTime * 3.7 + flameIndex * 0.7) + 0.05 * Math.sin(animationTime * 11.0 + flameIndex * 2.7);
      double minimumScale = 0.55;
      double flamePulse = waveScale;
      double flameScale = Math.max(minimumScale, flamePulse);
      double flameHeight = flameHeightScale * flameScale;
      double flameWidth = 0.035 + 0.05 * flameHeightScale;
      double windOffset = 0.03 * Math.sin(animationTime * 2.1 + flameIndex * 1.3) + 0.02 * Math.sin(animationTime * 3.6 + flameIndex * 0.9);
      double angleCosine = Math.cos(flameAngle);
      double angleSine = Math.sin(flameAngle);
      double negativeSine = -angleSine;
      double[] flameBase = HatMeshPrimitives.pointOnRing(0.26499999999999996, flameAngle, 0.071);
      double[][] controlPoints = new double[4][];
      controlPoints[0] = flameBase;
      double[] lowerControlPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(
         flameBase, angleCosine * flameWidth * 0.15 + negativeSine * windOffset * 0.2, flameHeight * 0.35, angleSine * flameWidth * 0.15 + angleCosine * windOffset * 0.2
      );
      controlPoints[1] = lowerControlPoint;
      double[] middleControlPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(
         flameBase, angleCosine * flameWidth * 0.6 + negativeSine * windOffset * 0.7, flameHeight * 0.72, angleSine * flameWidth * 0.6 + angleCosine * windOffset * 0.7
      );
      controlPoints[2] = middleControlPoint;
      double[] tipControlPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(flameBase, angleCosine * flameWidth + negativeSine * windOffset, flameHeight, angleSine * flameWidth + angleCosine * windOffset);
      controlPoints[3] = tipControlPoint;
      double[][] flamePath = need.clarity.modules.visual.cosmetics.CosmeticGeometry.sampleBezierPath(5, controlPoints);
      double[] flameSideAxis;
      if (flameIndex % 2 == 0) {
         flameSideAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(negativeSine, 0.0, angleCosine);
      } else {
         flameSideAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(angleCosine, 0.0, angleSine);
      }

      double flameRadius = 0.058 + 0.05 * flameHeightScale;
      DoubleUnaryOperator radiusProfile = profileProgress -> flameRadius * Math.pow(1.0 - profileProgress, 1.15) * (0.75 + 0.55 * Math.sin(Math.PI * Math.pow(profileProgress, 0.8)));
      DoubleUnaryOperator thicknessProfile = profileProgress -> 0.3 * flameRadius * Math.pow(1.0 - profileProgress, 1.15) * (0.75 + 0.55 * Math.sin(Math.PI * Math.pow(profileProgress, 0.8)));
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler flameColorSampler = (circumferenceProgress, heightProgress) -> {
         int blendedColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(secondaryColor, 0.8), secondaryColor, need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(heightProgress / 0.35)
            ),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, 0.6),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((heightProgress - 0.45) / 0.4)
         );
         double flameCosine = Math.abs(Math.cos(circumferenceProgress * (Math.PI * 2)));
         double flameOpacity = 0.9 * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((heightProgress - 0.55) / 0.45)) * (1.0 - 0.5 * flameCosine * flameCosine);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(blendedColor, 1.0 + 0.14 * Math.sin(animationTime * 9.0 + heightProgress * 6.0 + flameIndex)), flameOpacity
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawEllipticalTubeAlongPath(context, flamePath, flameSideAxis, radiusProfile, thicknessProfile, 5, flameColorSampler);
      double[][] innerFlamePath = new double[flamePath.length][];

      for (int pathPointIndex = 0; pathPointIndex < flamePath.length; pathPointIndex++) {
         innerFlamePath[pathPointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(
            flameBase, (flamePath[pathPointIndex][0] - flameBase[0]) * 0.6, (flamePath[pathPointIndex][1] - flameBase[1]) * 0.6, (flamePath[pathPointIndex][2] - flameBase[2]) * 0.6
         );
      }

      radiusProfile = profileProgress -> 0.5 * flameRadius * (1.0 - profileProgress) * (0.8 + 0.4 * Math.sin(Math.PI * profileProgress));
      thicknessProfile = profileProgress -> 0.36 * flameRadius * (1.0 - 0.5 * profileProgress) * (1.0 - Math.pow(profileProgress, 4.0));
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerFlameColorSampler = (circumferenceProgress, heightProgress) -> {
         int blendedColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.3),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.85),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(heightProgress)
         );
         double innerFlameCosine = Math.abs(Math.cos(circumferenceProgress * (Math.PI * 2)));
         double innerFlameOpacity = (0.98 - 0.55 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((heightProgress - 0.5) / 0.5)) * (1.0 - 0.35 * innerFlameCosine * innerFlameCosine);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(blendedColor, 1.0 + 0.12 * Math.sin(animationTime * 12.0 + flameIndex * 1.3)), innerFlameOpacity
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawEllipticalTubeAlongPath(context, innerFlamePath, flameSideAxis, radiusProfile, thicknessProfile, 4, innerFlameColorSampler);
   }

   static {
      double[] flameHeightScales = new double[7];
      double firstCrownFlameScale = 0.34;
      flameHeightScales[0] = firstCrownFlameScale;
      double secondCrownFlameScale = 0.22;
      flameHeightScales[1] = secondCrownFlameScale;
      double thirdCrownFlameScale = 0.29;
      flameHeightScales[2] = thirdCrownFlameScale;
      double fourthCrownFlameScale = 0.2;
      flameHeightScales[3] = fourthCrownFlameScale;
      double fifthCrownFlameScale = 0.2;
      flameHeightScales[4] = fifthCrownFlameScale;
      double sixthCrownFlameScale = 0.29;
      flameHeightScales[5] = sixthCrownFlameScale;
      double seventhCrownFlameScale = 0.22;
      flameHeightScales[6] = seventhCrownFlameScale;
      FLAME_HEIGHT_SCALES = flameHeightScales;
   }
}
