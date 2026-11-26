package need.clarity.modules.visual.cosmetics.target_esp;

import java.util.function.DoubleUnaryOperator;

public final class SpinningRingRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double FIRST_RING_BASE_HEIGHT = 0.42;
   private static final double SECOND_RING_BASE_HEIGHT = 0.78;
   private static final double INNER_RADIUS_ANGLE = 0.83;
   private static final int SPOKE_COUNT = 12;
   private final TargetEffectSettings effectSettings;

   public SpinningRingRenderer() {
      this(TargetEffectSettings.defaults());
   }

   public SpinningRingRenderer(TargetEffectSettings settings) {
      this.effectSettings = settings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double animationTime;
      if (context.animate) {
         animationTime = context.animationTime;
      } else {
         animationTime = 0.0;
      }

      double effectProgress = this.effectSettings.ageProgress();
      double heightScale = this.effectSettings.heightScale();
      double remainingProgress = 1.0 - effectProgress;
      double phaseAngle = (Math.PI * 2) * this.effectSettings.phase();
      double rotationDirection = this.effectSettings.directionSign();
      double firstRingVerticalOffset;
      if (context.animate) {
         firstRingVerticalOffset = 0.1 * this.effectSettings.verticalExtent() * Math.sin(animationTime * 0.8);
      } else {
         firstRingVerticalOffset = 0.0;
      }

      double innerRadius = Math.max(this.effectSettings.horizontalExtent() * 1.1 / Math.cos(INNER_RADIUS_ANGLE), this.effectSettings.horizontalExtent() + 0.12 * heightScale);
      double outerRadius = Math.max(this.effectSettings.horizontalExtent() + 0.3 * heightScale, innerRadius + 0.16 * heightScale);
      double radiusScale = 1.0 + remainingProgress * 0.8;
      double outerRingRadius = outerRadius * radiusScale;
      double outerRingWidth = 0.026 * heightScale;
      double firstRingBaseHeight = FIRST_RING_BASE_HEIGHT;
      double firstRingPulseAmplitude = 0.06;
      double firstRingPulse;
      if (context.animate) {
         firstRingPulse = Math.sin(animationTime * 0.9);
      } else {
         firstRingPulse = 0.0;
      }

      double firstRingPulseOffset = firstRingPulseAmplitude * firstRingPulse;
      double firstRingHeight = firstRingBaseHeight + firstRingPulseOffset + remainingProgress * 1.1;
      double firstRingPhaseOffset = phaseAngle * 0.12;
      int firstRingSecondaryColor = context.secondaryColor;
      int firstRingPrimaryColor = context.primaryColor;
      this.drawRingLayer(context, firstRingVerticalOffset, outerRingRadius, outerRingWidth, firstRingHeight, firstRingPhaseOffset, phaseAngle, rotationDirection, firstRingSecondaryColor, firstRingPrimaryColor, true, 32, 4, effectProgress);
      double secondRingVerticalOffset = -firstRingVerticalOffset;
      double innerRingRadius = innerRadius * radiusScale;
      double innerRingWidth = 0.023 * heightScale;
      double secondRingBaseHeight = SECOND_RING_BASE_HEIGHT;
      double secondRingPulseAmplitude = 0.05;
      double secondRingPulse;
      if (context.animate) {
         secondRingPulse = Math.sin(animationTime * 1.3 + 1.0);
      } else {
         secondRingPulse = 0.0;
      }

      double secondRingPulseOffset = secondRingPulseAmplitude * secondRingPulse;
      double secondRingHeight = secondRingBaseHeight + secondRingPulseOffset + remainingProgress * 1.1;
      double secondRingRotation = 1.2 - phaseAngle * 0.2;
      double secondRingCounterRotation = -phaseAngle * 1.35;
      double secondRingDirection = -rotationDirection;
      int secondRingPrimaryColor = context.primaryColor;
      int secondRingSecondaryColor = context.secondaryColor;
      this.drawRingLayer(context, secondRingVerticalOffset, innerRingRadius, innerRingWidth, secondRingHeight, secondRingRotation, secondRingCounterRotation, secondRingDirection, secondRingPrimaryColor, secondRingSecondaryColor, false, 0, 3, effectProgress);
   }

   private void drawRingLayer(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double verticalOffset,
      double ringRadius,
      double ringWidth,
      double rotationX,
      double rotationY,
      double spinAngle,
      double phaseDirection,
      int primaryColor,
      int secondaryColor,
      boolean drawAccents,
      int accentSegments,
      int radialSegments,
      double fadeAmount
   ) {
      context.pushTransform();
      context.translate(0.0, verticalOffset, 0.0);
      context.rotateY(rotationY);
      context.rotateX(rotationX);
      context.rotateY(spinAngle);
      double[] direction = context.getCameraPositionInLocalSpace();
      double renderScale = context.getRenderScale();
      double heightScale = this.effectSettings.heightScale();
      DoubleUnaryOperator edgeFadeOperator = progress -> {
         double normalizedProgress;
         if (phaseDirection > 0.0) {
            normalizedProgress = progress;
         } else {
            normalizedProgress = 1.0 - progress;
         }

         double edgeFade = Math.exp(-4.5 * normalizedProgress) + 0.55 * Math.exp(-4.5 * TargetEffectMath.wrapUnitInterval(normalizedProgress + 0.5));
         double maximumFade = 1.0;
         double boundedEdgeFade = edgeFade;
         return Math.min(maximumFade, boundedEdgeFade);
      };
      double scale = renderScale;
      DoubleUnaryOperator positionOpacityOperator = ringProgress -> {
         double ringAngle = (Math.PI * 2) * ringProgress;
         return TargetEffectMath.cameraVisibility(direction, ringRadius * Math.cos(ringAngle), 0.0, ringRadius * Math.sin(ringAngle), scale);
      };
      double ringStartAngle = 0.0;
      byte ringSegments;
      if (drawAccents) {
         ringSegments = 40;
      } else {
         ringSegments = 32;
      }

      need.clarity.modules.visual.cosmetics.CosmeticColorSampler ringColorSampler = (progress, angularProgress) -> {
         double edgeFade = edgeFadeOperator.applyAsDouble(progress);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.45), edgeFade),
               0.72 + 0.28 * Math.cos((angularProgress - 0.25) * (Math.PI * 2))
            ),
            (0.34 + 0.62 * edgeFade) * positionOpacityOperator.applyAsDouble(progress) * fadeAmount
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTorus(context, ringStartAngle, ringRadius, ringWidth, ringSegments, radialSegments, ringColorSampler);
      if (drawAccents) {
         double accentWidth = ringWidth * 3.0;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler accentColorSampler = (progress, angularProgress) -> {
            double progressFade = edgeFadeOperator.applyAsDouble(progress);
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, secondaryColor, progressFade), (0.05 + 0.13 * progressFade) * positionOpacityOperator.applyAsDouble(progress) * fadeAmount
            );
         };
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTorus(context, 0.0, ringRadius, accentWidth, accentSegments, 3, accentColorSampler);
         double spokeLength = 0.075 * heightScale;
         double spokeWidth = ringWidth * 0.95;

         for (int spokeIndex = 0; spokeIndex < SPOKE_COUNT; spokeIndex++) {
            double spokeProgress = spokeIndex / (double)SPOKE_COUNT;
            double spokeAngle = (Math.PI * 2) * spokeProgress;
            double spokeEdgeFade = edgeFadeOperator.applyAsDouble(spokeProgress);
            double spokeOpacity = positionOpacityOperator.applyAsDouble(spokeProgress);
            double[] innerSpokePoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3((ringRadius + ringWidth * 0.8) * Math.cos(spokeAngle), 0.0, (ringRadius + ringWidth * 0.8) * Math.sin(spokeAngle));
            double[] outerSpokePoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3((ringRadius + ringWidth + spokeLength) * Math.cos(spokeAngle), 0.0, (ringRadius + ringWidth + spokeLength) * Math.sin(spokeAngle));
            int spokeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.5), 0.4 + 0.6 * spokeEdgeFade);
            double[] innerPoint = innerSpokePoint;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler spokeColorSampler = (ringProgress, shade) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               spokeColor, (0.75 - 0.35 * shade) * spokeOpacity * fadeAmount
            );
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(context, innerPoint, outerSpokePoint, spokeWidth, 3, spokeColorSampler);
         }
      }

      context.popTransform();
   }
}
