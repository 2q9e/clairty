package need.clarity.modules.visual.cosmetics.target_esp;

public final class LightPillarRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final int PILLAR_SEGMENT_COUNT = 28;
   private static final int INNER_PILLAR_SEGMENT_COUNT = 18;
   private static final int CORE_SEGMENT_COUNT = 24;
   private static final int RIBBON_COUNT = 6;
   private static final int SPARK_COUNT = 18;
   private static final double BEAM_TRAVEL_DURATION = 1.7;
   private final TargetEffectSettings effectSettings;

   public LightPillarRenderer() {
      this(TargetEffectSettings.defaults());
   }

   public LightPillarRenderer(TargetEffectSettings settings) {
      this.effectSettings = settings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double rawAnimationTime;
      if (context.animate) {
         rawAnimationTime = context.animationTime;
      } else {
         rawAnimationTime = 0.0;
      }

      double animationTime = rawAnimationTime;
      double effectAge = this.effectSettings.ageProgress();
      double heightScale = this.effectSettings.heightScale();
      double safeScale;
      if (context.getRenderScale() > 1.0E-6) {
         safeScale = context.getRenderScale();
      } else {
         safeScale = 1.0;
      }

      double contextScale = safeScale;
      double phaseOffset = (Math.PI * 2) * this.effectSettings.phase();
      double pillarRadius = this.effectSettings.horizontalExtent() + 0.16 * heightScale;
      double bottomY = -0.5 * this.effectSettings.height() / safeScale;
      double calculatedEffectValue = this.effectSettings.height() / safeScale + 2.6 * heightScale;
      double effectCurveValue = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(effectAge);
      double ageBaseline = 0.12;
      double agePulseBlend = 0.88;
      double scaledAgePulse = effectCurveValue;
      double agePulseContribution = agePulseBlend * scaledAgePulse;
      double pillarRise = calculatedEffectValue * (ageBaseline + agePulseContribution);
      double topY = bottomY + pillarRise;
      double effectIntensity = 0.35 + 0.65 * effectAge;
      double[] cameraPosition = context.getCameraPositionInLocalSpace();
      boolean cameraInsidePillar;
      if (cameraPosition != null && Math.hypot(cameraPosition[0], cameraPosition[2]) < pillarRadius * 1.05 && cameraPosition[1] > bottomY - 0.2 && cameraPosition[1] < topY) {
         cameraInsidePillar = true;
      } else {
         cameraInsidePillar = false;
      }

      double cameraInsideVisibility;
      if (cameraInsidePillar) {
         cameraInsideVisibility = 0.3;
      } else {
         cameraInsideVisibility = 1.0;
      }

      double visibilityFactor = cameraInsideVisibility;
      int primaryColor = context.primaryColor;
      int secondaryColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(context.secondaryColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.secondaryColor, 0.4), 0.5);
      double currentPillarRadius = pillarRadius * 0.86;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler outerPillarColorSampler = (angularProgress, verticalProgress) -> {
         double angularPulse = 0.68 + 0.32 * Math.sin((angularProgress * 7.0 + phaseOffset * 0.6) * (Math.PI * 2));
         double heightPulse = 0.86 + 0.14 * Math.sin(verticalProgress * 16.0 - animationTime * 3.0);
         double heightFade = 0.36 * Math.pow(1.0 - verticalProgress, 1.5);
         double angularPulseCopy = angularPulse;
         angularPulse = heightFade * angularPulseCopy * heightPulse + 0.04 * (1.0 - verticalProgress);
         int effectColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, secondaryColor, Math.pow(verticalProgress, 0.8));
         double sampleAlpha = angularPulse * effectIntensity * visibilityFactor;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(effectColor, sampleAlpha);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(context, bottomY, topY, pillarRadius, currentPillarRadius, PILLAR_SEGMENT_COUNT, outerPillarColorSampler, false, false);
      double coreTopY = topY * 0.94 + bottomY * 0.06;
      double innerRadius = pillarRadius * 0.52;
      currentPillarRadius = pillarRadius * 0.4;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerPillarColorSampler = (angularProgress, verticalProgress) -> {
         double angularPulse = 0.72 + 0.28 * Math.sin((angularProgress * 5.0 - phaseOffset * 0.9) * (Math.PI * 2));
         double heightFade = 0.5 * Math.pow(1.0 - verticalProgress, 1.2);
         double angularPulseCopy = angularPulse;
         angularPulse = heightFade * angularPulseCopy;
         int shadeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, secondaryColor, verticalProgress), 0.25);
         double pillarAlpha = angularPulse * effectIntensity * visibilityFactor;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(shadeColor, pillarAlpha);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(context, bottomY, coreTopY, innerRadius, currentPillarRadius, INNER_PILLAR_SEGMENT_COUNT, innerPillarColorSampler, false, false);
      calculatedEffectValue = 0.028 * heightScale;
      double[] pillarBase = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, bottomY, 0.0);
      double[] pillarTop = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, topY * 0.93 + bottomY * 0.07, 0.0);
      double centerCoreRadius = calculatedEffectValue;
      int coreBaseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.7);
      double coreIntensity = 0.85 * effectIntensity;
      double coreCameraVisibility;
      if (cameraInsidePillar) {
         coreCameraVisibility = 0.4;
      } else {
         coreCameraVisibility = 1.0;
      }

      double coreAlpha = coreIntensity * coreCameraVisibility;
      int coreColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(coreBaseColor, coreAlpha);
      int outlineColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.5), 0.0);
      TargetEffectMath.drawPrismSegment(context, pillarBase, pillarTop, centerCoreRadius, coreColor, outlineColor, false);
      double rotationSpeed = 0.9 * this.effectSettings.directionSign();

      for (int rotationIndex = 0; rotationIndex < RIBBON_COUNT; rotationIndex++) {
         double baseAngle = phaseOffset * 0.45 + (Math.PI * 2) * rotationIndex / RIBBON_COUNT;
         double twistedAngle = baseAngle + rotationSpeed;
         double ribbonHalfWidth = 0.05 * heightScale / Math.max(pillarRadius, 0.2);
         double upperRadius = pillarRadius * 0.8;
         double upperY = bottomY + pillarRise * 0.82;
         int ribbonColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.35), 0.3 * effectIntensity * visibilityFactor);
         int secondaryColorShade = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(secondaryColor, 0.0);
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(pillarRadius * 0.98 * Math.cos(baseAngle - ribbonHalfWidth), bottomY, pillarRadius * 0.98 * Math.sin(baseAngle - ribbonHalfWidth)),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(pillarRadius * 0.98 * Math.cos(baseAngle + ribbonHalfWidth), bottomY, pillarRadius * 0.98 * Math.sin(baseAngle + ribbonHalfWidth)),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(upperRadius * Math.cos(twistedAngle + ribbonHalfWidth), upperY, upperRadius * Math.sin(twistedAngle + ribbonHalfWidth)),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(upperRadius * Math.cos(twistedAngle - ribbonHalfWidth), upperY, upperRadius * Math.sin(twistedAngle - ribbonHalfWidth)),
            ribbonColor,
            ribbonColor,
            secondaryColorShade,
            secondaryColorShade
         );
      }

      double verticalOffset = 0.02 / safeScale;
      double animationIntensity;
      if (context.animate) {
         animationIntensity = 0.85 + 0.15 * Math.sin(animationTime * 2.6);
      } else {
         animationIntensity = 1.0;
      }

      double coreBottomY = bottomY + verticalOffset;
      double outerCoreRadius = pillarRadius * 1.05;
      double coreAnimationIntensity = animationIntensity;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler coreColorSampler = (angularProgress, verticalProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.25 * (1.0 - verticalProgress)), 0.62 * Math.pow(1.0 - verticalProgress, 1.1) * coreAnimationIntensity * effectIntensity
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalDisk(context, coreBottomY, outerCoreRadius, CORE_SEGMENT_COUNT, coreColorSampler);

      for (int beamIndex = 0; beamIndex < 2; beamIndex++) {
         double beamProgress;
         if (context.animate) {
            beamProgress = TargetEffectMath.wrapUnitInterval(animationTime / BEAM_TRAVEL_DURATION + 0.5 * beamIndex);
         } else {
            beamProgress = 0.25 + 0.5 * beamIndex;
         }

         double beamRadius = pillarRadius * (0.7 + 1.5 * beamProgress);
         double beamWidth = 0.07 * heightScale * (1.0 - 0.5 * beamProgress);
         calculatedEffectValue = 0.6 * Math.pow(1.0 - beamProgress, 1.6) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(beamProgress * 8.0) * effectIntensity;
         int beamBaseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.3);
         double beamIntensity = calculatedEffectValue;
         int beamColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(beamBaseColor, beamIntensity);
         double beamBottomY = bottomY + verticalOffset * 1.5;
         double beamLowerRadius = beamRadius - beamWidth;
         double beamUpperRadius = beamRadius + beamWidth;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler beamColorSampler = (angularProgress, verticalProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            beamColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.alpha(beamColor) / 255.0 * (1.0 - Math.abs(2.0 * verticalProgress - 1.0) * 0.7)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, beamBottomY, beamLowerRadius, beamUpperRadius, PILLAR_SEGMENT_COUNT, beamColorSampler);
      }

      for (byte beamIndex = 0; beamIndex < 2; beamIndex += 1) {
         double beamProgress;
         if (context.animate) {
            beamProgress = TargetEffectMath.wrapUnitInterval(animationTime / 3.4 + 0.5 * beamIndex);
         } else {
            beamProgress = 0.3 + 0.4 * beamIndex;
         }

         calculatedEffectValue = bottomY + pillarRise * beamProgress;
         effectCurveValue = 0.55 * Math.sin(beamProgress * Math.PI) * (1.0 - beamProgress) * effectIntensity * visibilityFactor;
         int sparkBaseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, secondaryColor, beamProgress), 0.45);
         double beamAlpha = effectCurveValue;
         int sparkColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(sparkBaseColor, beamAlpha);
         double beamY = calculatedEffectValue;
         double beamLowerRadius = pillarRadius * 1.01 - 0.04 * heightScale;
         double beamUpperRadius = pillarRadius * 1.01;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler pillarColorSampler = (angularProgress, verticalProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            sparkColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.alpha(sparkColor) / 255.0 * (0.25 + 0.75 * verticalProgress)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, beamY, beamLowerRadius, beamUpperRadius, PILLAR_SEGMENT_COUNT, pillarColorSampler);
      }

      for (byte sparkIndex = 0; sparkIndex < SPARK_COUNT; sparkIndex += 1) {
         double sparkProgress;
         if (context.animate) {
            sparkProgress = TargetEffectMath.wrapUnitInterval(
               animationTime * (0.2 + 0.28 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkIndex + 40)) + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkIndex + 80)
            );
         } else {
            sparkProgress = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkIndex + 80);
         }

         double sparkAngle = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkIndex) + phaseOffset * 0.3 + sparkProgress * 1.5;
         double sparkOrbitRadius = pillarRadius * (0.2 + 0.7 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkIndex + 20));
         double sparkX = sparkOrbitRadius * Math.cos(sparkAngle);
         double sparkZ = sparkOrbitRadius * Math.sin(sparkAngle);
         double sparkY = bottomY + 0.05 + sparkProgress * pillarRise * 0.92;
         double sparkSize = 0.028 * heightScale * (1.0 - 0.45 * sparkProgress) * (0.7 + 0.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(sparkIndex + 60));
         double sparkIntensity = Math.sin(sparkProgress * Math.PI) * 0.85 * effectIntensity * TargetEffectMath.cameraVisibility(cameraPosition, sparkX, sparkY, sparkZ, contextScale);
         if (!(sparkIntensity < 0.02)) {
            int sparkColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, secondaryColor, sparkProgress), 0.55), sparkIntensity
            );
            context.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX - sparkSize, sparkY, sparkZ),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkY + sparkSize * 1.6, sparkZ),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX + sparkSize, sparkY, sparkZ),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkY - sparkSize * 1.6, sparkZ),
               sparkColor
            );
            context.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkY, sparkZ - sparkSize),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkY + sparkSize * 1.6, sparkZ),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkY, sparkZ + sparkSize),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkX, sparkY - sparkSize * 1.6, sparkZ),
               sparkColor
            );
         }
      }
   }
}
