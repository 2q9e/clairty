package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class DemonHornsRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int HORN_PATH_SEGMENT_COUNT = 10;
   static final int HORN_TUBE_SEGMENT_COUNT = 6;
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public DemonHornsRenderer() {
      this(HatRenderSettings.defaults());
   }

   public DemonHornsRenderer(HatRenderSettings renderSettings) {
      this.settings = renderSettings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double animationTime;
      if (renderContext.animate) {
         animationTime = renderContext.animationTime;
      } else {
         animationTime = 0.0;
      }

      double elapsedAnimationTime = animationTime;
      double pulseStrength = 0.5 + 0.5 * Math.sin(animationTime * 2.2);

      for (int hornSideIndex = 0; hornSideIndex < 2; hornSideIndex++) {
         boolean mirrorSide;
         if (hornSideIndex == 1) {
            mirrorSide = true;
         } else {
            mirrorSide = false;
         }

         renderContext.setMirrorX(mirrorSide);
         this.renderHorn(renderContext, elapsedAnimationTime, pulseStrength, hornSideIndex);
      }

      renderContext.setMirrorX(false);
   }

   private void renderHorn(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double animationTime, double pulseStrength, int hornSideIndex) {
      int primaryColor = renderContext.primaryColor;
      int secondaryColor = renderContext.secondaryColor;
      double[][] hornPathPoints = new double[4][];
      double[] lowerHornPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.13, -0.03, 0.03);
      hornPathPoints[0] = lowerHornPoint;
      double[] middleHornPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.2, 0.13, 0.02);
      hornPathPoints[1] = middleHornPoint;
      double[] upperHornPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.37, 0.27, 0.05);
      hornPathPoints[2] = upperHornPoint;
      double[] hornTipPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.22, 0.45, 0.13);
      hornPathPoints[3] = hornTipPoint;
      double[][] hornPath = need.clarity.modules.visual.cosmetics.CosmeticGeometry.sampleBezierPath(10, hornPathPoints);
      double[] tipPosition = hornPath[10];
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler hornSurfaceSampler = (angularProgress, lengthProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.55), primaryColor, need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(lengthProgress / 0.55)
            ),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.15 + 0.25 * pulseStrength),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((lengthProgress - 0.55) / 0.45)
         ),
         (0.84 + 0.16 * Math.cos(lengthProgress * (Math.PI * 2) * 5.0)) * (0.88 + 0.12 * Math.cos(angularProgress * (Math.PI * 2)))
      );
      DoubleUnaryOperator hornRadiusProfile = normalizedLength -> 0.056 * Math.pow(1.0 - normalizedLength, 0.85) + 0.004;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler hornColorSampler = hornSurfaceSampler;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTubeAlongPath(renderContext, hornPath, hornRadiusProfile, 6, hornColorSampler, false, true);
      double[] baseTangent = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalizedTangentAt(hornPath, 0);
      double[] innerRootPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(hornPath[0], -baseTangent[0] * 0.05, -baseTangent[1] * 0.05, -baseTangent[2] * 0.05);
      double[] outerRootPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(hornPath[0], baseTangent[0] * 0.045, baseTangent[1] * 0.045, baseTangent[2] * 0.045);
      int innerHornColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.6);
      double[] innerRootPointCopy = innerRootPoint;
      double rootStartRadius = 0.076;
      double rootEndRadius = 0.062;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler rootConnectorSampler = (angularProgress, surfaceProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
         innerHornColor, 0.82 + 0.18 * Math.cos(angularProgress * (Math.PI * 2))
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTaperedTube(renderContext, innerRootPointCopy, outerRootPoint, rootStartRadius, rootEndRadius, 8, rootConnectorSampler, true);
      double hornScale = 1.0 + 0.2 * pulseStrength;
      double featureOriginX = tipPosition[0];
      double featureOriginY = tipPosition[1] + 0.006;
      double featureOriginZ = tipPosition[2];
      double featureRadius = 0.026 * hornScale;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler hornTipSampler = (surfaceProgress, surfaceAngle) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.45), 0.5 + 0.3 * pulseStrength
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(renderContext, featureOriginX, featureOriginY, featureOriginZ, featureRadius, 8, 4, hornTipSampler);

      for (int thornIndex = 0; thornIndex < 3; thornIndex++) {
         double thornProgress = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.wrapUnitInterval(animationTime * 0.55 + thornIndex / 3.0 + hornSideIndex * 0.17);
         double thornAngle = thornProgress * 5.0 + thornIndex * 2.0;
         double thornOpacity = (1.0 - thornProgress) * Math.min(1.0, thornProgress * 6.0) * 0.9;
         featureOriginX = tipPosition[0] + 0.02 * Math.sin(thornAngle);
         featureOriginY = tipPosition[1] + 0.03 + thornProgress * 0.2;
         featureOriginZ = tipPosition[2] + 0.02 * Math.cos(thornAngle);
         featureRadius = 0.011 * (1.0 - 0.5 * thornProgress);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler thornSampler = (surfaceProgress, surfaceAngle) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.55), thornOpacity
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(renderContext, featureOriginX, featureOriginY, featureOriginZ, featureRadius, 4, 2, thornSampler);
      }
   }
}
