package need.clarity.modules.visual.cosmetics.target_esp;

public final class ChevronLockOnRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final int ARM_COUNT = 4;
   private static final int LAYER_COUNT = 3;
   private static final double CHEVRON_ANGLE_RADIANS = 0.62;
   private static final double ACTIVATION_PULSE_DURATION = 0.7;
   private final TargetEffectSettings effectSettings;

   public ChevronLockOnRenderer() {
      this(TargetEffectSettings.defaults());
   }

   public ChevronLockOnRenderer(TargetEffectSettings effectSettings) {
      this.effectSettings = effectSettings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double animationTime;
      if (context.animate) {
         animationTime = context.animationTime;
      } else {
         animationTime = 0.0;
      }

      double ageProgress = this.effectSettings.ageProgress();
      double heightScale = this.effectSettings.heightScale();
      double fadeProgress = 1.0 - ageProgress;
      double rotationPhase = (Math.PI * 2) * this.effectSettings.phase() * 0.25 - fadeProgress * 1.4 * this.effectSettings.directionSign();
      double verticalBob;
      if (context.animate) {
         verticalBob = 0.03 * heightScale * Math.sin(animationTime * 1.6);
      } else {
         verticalBob = 0.0;
      }

      double verticalOffset = verticalBob;
      double chevronRadius = 0.2 * heightScale + 0.17 * Math.min(this.effectSettings.width(), 1.0);
      double chevronThickness = TargetEffectMath.clamp(0.24 * this.effectSettings.height(), 0.14, 0.7) * heightScale;
      double layerSpacing = 0.15 * heightScale;
      double baseRadius = this.effectSettings.horizontalExtent() + 0.16 * heightScale;
      double outlineWidth = 0.017 * heightScale;
      double highlightWidth = 0.03 * heightScale;
      double chevronSin = Math.sin(CHEVRON_ANGLE_RADIANS);
      double chevronCos = Math.cos(CHEVRON_ANGLE_RADIANS);
      double[] cameraPosition = context.getCameraPositionInLocalSpace();
      double cameraScale = context.getRenderScale();
      double activationProgress;
      if (context.animate) {
         activationProgress = TargetEffectMath.wrapUnitInterval(animationTime / ACTIVATION_PULSE_DURATION);
      } else {
         activationProgress = 0.0;
      }

      double activationPulse = activationProgress;

      for (int armIndex = 0; armIndex < ARM_COUNT; armIndex++) {
         double armAngle = rotationPhase + (Math.PI * 2) * armIndex / ARM_COUNT;
         double[] radialDirection = new double[3];
         double directionX = Math.cos(armAngle);
         radialDirection[0] = directionX;
         double directionY = 0.0;
         radialDirection[1] = directionY;
         double directionZ = Math.sin(armAngle);
         radialDirection[2] = directionZ;
         double[] direction = radialDirection;
         double[] tangentComponents = new double[3];
         double tangentX = -Math.sin(armAngle);
         tangentComponents[0] = tangentX;
         double tangentY = 0.0;
         tangentComponents[1] = tangentY;
         double tangentZ = Math.cos(armAngle);
         tangentComponents[2] = tangentZ;
         double[] tangent = tangentComponents;

         for (int layerIndex = 0; layerIndex < LAYER_COUNT; layerIndex++) {
            double layerProgress = (LAYER_COUNT - 1 - layerIndex) / (double)LAYER_COUNT;
            double layerActivation = TargetEffectMath.wrapUnitInterval(activationPulse - layerProgress);
            double layerIntensity;
            if (context.animate) {
               layerIntensity = Math.exp(-5.0 * layerActivation);
            } else if (layerIndex == 0) {
               layerIntensity = 1.0;
            } else {
               layerIntensity = 0.3;
            }

            double layerRadius = baseRadius + layerIndex * layerSpacing - 0.05 * heightScale * layerIntensity + fadeProgress * 1.6 * heightScale;
            double tangentOffset = chevronRadius * chevronSin;
            double radialOffset = chevronRadius * chevronCos;
            double[] layerCenter = new double[3];
            double centerX = direction[0] * layerRadius;
            layerCenter[0] = centerX;
            layerCenter[1] = verticalOffset;
            double centerZ = direction[2] * layerRadius;
            layerCenter[2] = centerZ;
            double[] layerCenterPoint = layerCenter;
            double[] firstChevronTip = new double[3];
            double firstTipX = direction[0] * (layerRadius + tangentOffset) + tangent[0] * radialOffset;
            firstChevronTip[0] = firstTipX;
            firstChevronTip[1] = verticalOffset;
            double firstTipZ = direction[2] * (layerRadius + tangentOffset) + tangent[2] * radialOffset;
            firstChevronTip[2] = firstTipZ;
            double[] secondChevronTip = new double[3];
            double secondTipX = direction[0] * (layerRadius + tangentOffset) - tangent[0] * radialOffset;
            secondChevronTip[0] = secondTipX;
            secondChevronTip[1] = verticalOffset;
            double secondTipZ = direction[2] * (layerRadius + tangentOffset) - tangent[2] * radialOffset;
            secondChevronTip[2] = secondTipZ;
            double cameraFade = ageProgress * TargetEffectMath.cameraVisibility(cameraPosition, layerCenter[0], layerCenter[1], layerCenter[2], cameraScale) * (1.0 - 0.14 * layerIndex);
            if (!(cameraFade < 0.01)) {
               double colorProgress = layerIndex / (double)(LAYER_COUNT - 1);
               int primaryColor = context.primaryColor;
               int secondaryColor = context.secondaryColor;
               double colorStrength = 0.85;
               double accentStrength = colorStrength * colorProgress;
               int baseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, secondaryColor, accentStrength);
               int edgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(baseColor, 0.25 + 0.55 * layerIntensity), Math.min(1.0, 0.7 + 0.3 * layerIntensity) * cameraFade
               );
               int highlightColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(baseColor, context.secondaryColor, 0.5), (0.62 + 0.25 * layerIntensity) * cameraFade
               );
               int faceColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(baseColor, (0.42 + 0.36 * layerIntensity) * cameraFade);
               int outlineColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(baseColor, 0.16 * cameraFade);
               double halfThickness = chevronThickness * 0.5;
               double[][] chevronTips = new double[][]{firstChevronTip, secondChevronTip};

               for (double[] tip : chevronTips) {
                  double[] centerNearVertex = new double[3];
                  double centerNearX = layerCenterPoint[0];
                  centerNearVertex[0] = centerNearX;
                  double centerNearY = layerCenterPoint[1] - halfThickness;
                  centerNearVertex[1] = centerNearY;
                  double centerNearZ = layerCenterPoint[2];
                  centerNearVertex[2] = centerNearZ;
                  double[] centerFarVertex = new double[3];
                  double centerFarX = layerCenterPoint[0];
                  centerFarVertex[0] = centerFarX;
                  double centerFarY = layerCenterPoint[1] + halfThickness;
                  centerFarVertex[1] = centerFarY;
                  double centerFarZ = layerCenterPoint[2];
                  centerFarVertex[2] = centerFarZ;
                  double[] tipNearVertex = new double[3];
                  double tipNearX = tip[0];
                  tipNearVertex[0] = tipNearX;
                  double tipNearY = tip[1] - halfThickness;
                  tipNearVertex[1] = tipNearY;
                  double tipNearZ = tip[2];
                  tipNearVertex[2] = tipNearZ;
                  double[] tipFarVertex = new double[3];
                  double tipFarX = tip[0];
                  tipFarVertex[0] = tipFarX;
                  double tipFarY = tip[1] + halfThickness;
                  tipFarVertex[1] = tipFarY;
                  double tipFarZ = tip[2];
                  tipFarVertex[2] = tipFarZ;
                  context.drawQuad(centerNearVertex, tipNearVertex, tipFarVertex, centerFarVertex, faceColor, outlineColor, outlineColor, faceColor);
                  TargetEffectMath.drawPrismSegment(context, centerNearVertex, tipNearVertex, outlineWidth, edgeColor, highlightColor, false);
                  TargetEffectMath.drawPrismSegment(context, centerFarVertex, tipFarVertex, outlineWidth, edgeColor, highlightColor, false);
               }

               TargetEffectMath.drawPrismSegment(
                  context,
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(layerCenterPoint[0], layerCenterPoint[1] - halfThickness, layerCenterPoint[2]),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(layerCenterPoint[0], layerCenterPoint[1] + halfThickness, layerCenterPoint[2]),
                  highlightWidth,
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(edgeColor, 0.9),
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(edgeColor, 0.25),
                  true
               );
            }
         }
      }
   }
}
