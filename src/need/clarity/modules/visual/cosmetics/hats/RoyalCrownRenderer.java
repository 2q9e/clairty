package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class RoyalCrownRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double CROWN_BASE_RADIUS = 0.255;
   static final double CROWN_TOP_RADIUS = 0.298;
   static final double CROWN_HEIGHT = 0.125;
   static final double CROWN_PEAK_HEIGHT = 0.285;
   static final double HELMET_VERTICAL_OFFSET = 0.06;
   static final int CROWN_FRUSTUM_SEGMENT_COUNT = 24;
   static final int CROWN_DETAIL_SEGMENT_COUNT = 6;
   static final int CROWN_TUBE_SEGMENT_COUNT = 5;
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public RoyalCrownRenderer() {
      this(HatRenderSettings.defaults());
   }

   public RoyalCrownRenderer(HatRenderSettings renderSettings) {
      this.settings = renderSettings;
   }

   private static double crownRadiusAtHeight(double progress) {
      return 0.255 + 0.04299999999999998 * progress / 0.125;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double frameTime;
      if (renderContext.animate) {
         frameTime = renderContext.animationTime;
      } else {
         frameTime = 0.0;
      }

      double animationTime = frameTime;
      int primaryColor = renderContext.primaryColor;
      int secondaryColor = renderContext.secondaryColor;
      int secondaryHighlight = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(secondaryColor, 0.5);
      int primaryShade = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.55);
      renderContext.pushTransform();
      double translateX = 0.0;
      double translateY;
      if (this.settings.helmet()) {
         translateY = 0.06;
      } else {
         translateY = 0.0;
      }

      double translateZ = 0.0;
      renderContext.translate(translateX, translateY, translateZ);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler crownBodyColor = (colorPosition, shade) -> HatMeshPrimitives.waveHighlightColor(primaryColor, colorPosition, 0.3 + 0.45 * shade, animationTime, 0.12);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(renderContext, 0.0, 0.125, 0.255, 0.298, 24, crownBodyColor, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler accentRingColor = (colorPosition, shade) -> HatMeshPrimitives.waveHighlightColor(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.18), colorPosition, 0.75 + 0.25 * shade, animationTime, 0.12
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(renderContext, 0.0, 0.026, 0.259, crownRadiusAtHeight(0.026) + 0.004, 24, accentRingColor, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(renderContext, 0.099, 0.125, crownRadiusAtHeight(0.099) + 0.004, 0.302, 24, accentRingColor, false, false);

      for (int ornamentIndex = 0; ornamentIndex < 4; ornamentIndex++) {
         double crownAngle = (Math.PI / 2) + ornamentIndex * Math.PI / 2.0;
         boolean isPrimaryOrnament;
         if (ornamentIndex == 0) {
            isPrimaryOrnament = true;
         } else {
            isPrimaryOrnament = false;
         }

         double crownBaseRadius = 0.064;
         double crownBaseArcRadius = crownRadiusAtHeight(crownBaseRadius) + 0.002;
         HatMeshPrimitives.pushRadialTransform(renderContext, crownBaseArcRadius, crownAngle, crownBaseRadius);
         double decorationHeight = 0.004;
         double outerOrnamentWidth;
         if (isPrimaryOrnament) {
            outerOrnamentWidth = 0.044;
         } else {
            outerOrnamentWidth = 0.034;
         }

         double ornamentWidthScale = 0.98;
         double ornamentWidth = outerOrnamentWidth * ornamentWidthScale;
         double outerOrnamentDepth;
         if (isPrimaryOrnament) {
            outerOrnamentDepth = 0.044;
         } else {
            outerOrnamentDepth = 0.034;
         }

         double ornamentDepthScale = 1.32;
         double ornamentDepth = outerOrnamentDepth * ornamentDepthScale;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler ornamentBandColor = (colorPosition, shade) -> HatMeshPrimitives.waveHighlightColor(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.25), colorPosition, 0.9, animationTime, 0.12);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(renderContext, decorationHeight, ornamentWidth, ornamentDepth, 8, ornamentBandColor);
         double crownOrnamentWidth;
         if (isPrimaryOrnament) {
            crownOrnamentWidth = 0.044;
         } else {
            crownOrnamentWidth = 0.034;
         }

         double ornamentHeight;
         if (isPrimaryOrnament) {
            ornamentHeight = 0.03;
         } else {
            ornamentHeight = 0.022;
         }

         double ornamentRadius;
         if (isPrimaryOrnament) {
            ornamentRadius = 0.014;
         } else {
            ornamentRadius = 0.01;
         }

         double ornamentRotation = ornamentIndex * 1.7;
         HatMeshPrimitives.drawDoubleCone(renderContext, crownOrnamentWidth, ornamentHeight, ornamentRadius, 6, secondaryColor, primaryShade, ornamentRotation);
         double ornamentX = 0.0;
         double ornamentY;
         if (isPrimaryOrnament) {
            ornamentY = 0.03;
         } else {
            ornamentY = 0.022;
         }

         double ornamentZ = 0.0;
         double[] ornamentCenter = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(ornamentX, ornamentY, ornamentZ);
         double ornamentSize;
         if (isPrimaryOrnament) {
            ornamentSize = 0.075;
         } else {
            ornamentSize = 0.055;
         }

         int ornamentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.6);
         double ornamentTime = HatMeshPrimitives.animationPulse(renderContext, 2.9, ornamentIndex * 0.27);
         HatMeshPrimitives.drawBillboardSpike(renderContext, ornamentCenter, ornamentSize, ornamentColor, ornamentTime);
         renderContext.popTransform();
         double orbCenterRadius = 0.29;
         double[] orbStart = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(orbCenterRadius * Math.cos(crownAngle), 0.121, orbCenterRadius * Math.sin(crownAngle));
         double[] orbEnd = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(orbStart, 0.02 * Math.cos(crownAngle), 0.078, 0.02 * Math.sin(crownAngle));
         double crownQuarterProgress = ornamentIndex / 4.0;
         double orbTubeRadius = 0.03;
         double orbProgress = crownQuarterProgress;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler orbColor = (position, shade) -> HatMeshPrimitives.waveHighlightColor(primaryColor, orbProgress + position * 0.1, 0.4 + 0.55 * shade, animationTime, 0.12);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(renderContext, orbStart, orbEnd, orbTubeRadius, 4, orbColor);
         HatMeshPrimitives.drawFacetedOrb(renderContext, orbEnd[0], orbEnd[1] + 0.008, orbEnd[2], 0.015, secondaryColor);
      }

      need.clarity.modules.visual.cosmetics.CosmeticColorSampler crownBandColor = (crownBandPosition, bandProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(secondaryHighlight, 0.45), secondaryHighlight, need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(bandProgress * 1.2)
         ),
         0.9 + 0.1 * Math.cos(crownBandPosition * (Math.PI * 2) * 2.0) + 0.18 * bandProgress * bandProgress
      );
      drawCrownBand(renderContext, 0.12, 0.278, 0.135, 16, 4, crownBandColor);

      for (byte crownIndex = 0; crownIndex < 4; crownIndex += 1) {
         double crownAngle = (Math.PI / 4) + crownIndex * Math.PI / 2.0;
         double angleCosine = Math.cos(crownAngle);
         double angleSine = Math.sin(crownAngle);
         double[][] crownControlPoints = new double[4][];
         double[] crownBase = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.286 * angleCosine, 0.119, 0.286 * angleSine);
         crownControlPoints[0] = crownBase;
         double[] crownPeakBase = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.292 * angleCosine, 0.215, 0.292 * angleSine);
         crownControlPoints[1] = crownPeakBase;
         double[] crownPeakTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.15 * angleCosine, 0.285, 0.15 * angleSine);
         crownControlPoints[2] = crownPeakTip;
         double[] crownCenterTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.285, 0.0);
         crownControlPoints[3] = crownCenterTip;
         double[][] crownPath = need.clarity.modules.visual.cosmetics.CosmeticGeometry.sampleBezierPath(6, crownControlPoints);
         byte crownSectionIndex = crownIndex;
         double[][] sampledCrownPath = crownPath;
         DoubleUnaryOperator crownRadius = radiusProgress -> 0.0135 * (1.0 + 0.28 * Math.cos(radiusProgress * (Math.PI * 2) * 4.0));
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler crownColor = (aroundFraction, segmentProgress) -> HatMeshPrimitives.waveHighlightColor(
            primaryColor, (crownSectionIndex + segmentProgress) / 4.0, 0.55 + 0.4 * Math.cos(aroundFraction * (Math.PI * 2)), animationTime, 0.12
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTubeAlongPath(renderContext, sampledCrownPath, crownRadius, 5, crownColor, false, false);
      }

      double crownTopHeight = 0.31499999999999995;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler baseColorSampler = (colorPosition, shade) -> HatMeshPrimitives.waveHighlightColor(primaryColor, colorPosition, 0.4 + 0.6 * shade, animationTime, 0.12);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(renderContext, 0.0, crownTopHeight, 0.0, 0.036, 8, 4, baseColorSampler);
      HatMeshPrimitives.drawBillboardSpike(
         renderContext,
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.012, crownTopHeight + 0.022, 0.028),
         0.07,
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.7),
         HatMeshPrimitives.animationPulse(renderContext, 3.3, 0.5)
      );
      double baseHeight = crownTopHeight + 0.032;
      int bandColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.15);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawCuboid(renderContext, -0.008, baseHeight, -0.008, 0.008, baseHeight + 0.085, 0.008, primaryColor, bandColor);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawCuboid(renderContext, -0.034, baseHeight + 0.048, -0.008, 0.034, baseHeight + 0.064, 0.008, primaryColor, bandColor);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawCuboid(renderContext, -0.008, baseHeight + 0.048, -0.034, 0.008, baseHeight + 0.064, 0.034, primaryColor, bandColor);
      renderContext.popTransform();
   }

   private static void drawCrownBand(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double baseHeight, double ringRadius, double ringHeight, int angularSegmentCount, int heightSegmentCount, need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler
   ) {
      for (int heightStepIndex = 0; heightStepIndex < heightSegmentCount; heightStepIndex++) {
         double lowerHeightProgress = (double)heightStepIndex / heightSegmentCount;
         double upperHeightProgress = (double)(heightStepIndex + 1) / heightSegmentCount;
         double lowerAngle = lowerHeightProgress * Math.PI / 2.0;
         double upperAngle = upperHeightProgress * Math.PI / 2.0;
         double lowerRadius = ringRadius * Math.cos(lowerAngle);
         double upperRadius = ringRadius * Math.cos(upperAngle);
         double lowerY = baseHeight + ringHeight * Math.sin(lowerAngle);
         double upperY = baseHeight + ringHeight * Math.sin(upperAngle);

         for (int angleStepIndex = 0; angleStepIndex < angularSegmentCount; angleStepIndex++) {
            double lowerAngleProgress = (double)angleStepIndex / angularSegmentCount;
            double upperAngleProgress = (double)(angleStepIndex + 1) / angularSegmentCount;
            double lowerAngleCosine = Math.cos(lowerAngleProgress * (Math.PI * 2));
            double lowerAngleSine = Math.sin(lowerAngleProgress * (Math.PI * 2));
            double upperAngleCosine = Math.cos(upperAngleProgress * (Math.PI * 2));
            double upperAngleSine = Math.sin(upperAngleProgress * (Math.PI * 2));
            context.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(lowerRadius * lowerAngleCosine, lowerY, lowerRadius * lowerAngleSine),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(lowerRadius * upperAngleCosine, lowerY, lowerRadius * upperAngleSine),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(upperRadius * upperAngleCosine, upperY, upperRadius * upperAngleSine),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(upperRadius * lowerAngleCosine, upperY, upperRadius * lowerAngleSine),
               colorSampler.at(lowerAngleProgress, lowerHeightProgress),
               colorSampler.at(upperAngleProgress, lowerHeightProgress),
               colorSampler.at(upperAngleProgress, upperHeightProgress),
               colorSampler.at(lowerAngleProgress, upperHeightProgress)
            );
         }
      }
   }
}
