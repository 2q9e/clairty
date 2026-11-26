package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class FloatingCrownRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double OUTER_CROWN_BASE_RADIUS = 0.24;
   static final double OUTER_CROWN_TOP_RADIUS = 0.262;
   static final double CROWN_BAND_HEIGHT = 0.05;
   static final double CROWN_CENTER_HEIGHT = 0.2;
   static final double HELMET_VERTICAL_OFFSET = 0.06;
   static final int CROWN_SEGMENT_COUNT = 28;
   static final int CROWN_PEAK_COUNT = 6;
   static final int ORNAMENT_COUNT = 6;
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public FloatingCrownRenderer() {
      this(HatRenderSettings.defaults());
   }

   public FloatingCrownRenderer(HatRenderSettings renderSettings) {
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
      int primaryShade = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.55);
      int secondaryShade = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.6);
      double crownVerticalOffset;
      if (this.settings.helmet()) {
         crownVerticalOffset = 0.06;
      } else {
         crownVerticalOffset = 0.0;
      }

      double crownBob;
      if (context.animate && this.settings.bob()) {
         crownBob = 0.018 * Math.sin(animationTime * 1.7);
      } else {
         crownBob = 0.0;
      }

      double crownBobOffset = crownBob;
      double brightnessPulse = 0.8 + 0.2 * Math.sin(animationTime * 2.2);
      context.pushTransform();
      context.translate(0.0, crownVerticalOffset, 0.0);
      double crownBandHeight = 0.2 + crownBob;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler crownBodyColor = (position, shade) -> {
         double brightnessWave = 0.55 + 0.45 * (0.5 + 0.5 * Math.cos(position * (Math.PI * 2) * 6.0 - animationTime * 0.8));
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryShade, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.85), shade), 0.24 * shade * shade * brightnessWave * brightnessPulse
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(context, 0.01, crownBandHeight, 0.285, 0.235, 24, crownBodyColor, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerBandColor = (position, shade) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.85), secondaryShade, need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(shade)
         ),
         0.3 * Math.pow(1.0 - shade, 1.4) * brightnessPulse
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalDisk(context, 0.008, 0.27, 24, innerBandColor);

      for (int orbitIndex = 0; orbitIndex < 2; orbitIndex++) {
         double orbitProgress = wrapUnitInterval(animationTime * 0.45 + orbitIndex * 0.5);
         double floatingCrownRadius = 0.28200000000000003 + 0.1 * orbitProgress;
         double crownGlowIntensity = (1.0 - orbitProgress) * (1.0 - orbitProgress) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(orbitProgress * 8.0);
         double crownPeakHeight = 0.2 + crownBobOffset - 0.006;
         double crownPeakRadius = floatingCrownRadius + 0.03;
         double peakGlowIntensity = crownGlowIntensity;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler floatingBandColor = (position, shade) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            secondaryShade, 0.55 * peakGlowIntensity * Math.sin(Math.PI * shade)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, crownPeakHeight, floatingCrownRadius, crownPeakRadius, 28, floatingBandColor);
      }

      double animatedScale;
      if (context.animate) {
         animatedScale = 1.0;
      } else {
         animatedScale = 0.0;
      }

      context.pushTransform();
      context.translate(0.0, 0.2 + crownBobOffset, 0.0);
      context.rotateX(0.045 * animatedScale * Math.sin(animationTime * 1.3));
      context.rotateZ(0.045 * animatedScale * Math.cos(animationTime * 1.1));
      context.rotateY(animationTime * this.settings.spin() * (Math.PI * 2));
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler outerCrownBandColor = (position, shade) -> HatMeshPrimitives.waveHighlightColor(primaryColor, position, 0.3 + 0.45 * shade, animationTime, 0.12);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(context, 0.0, 0.05, 0.24, 0.262, 28, outerCrownBandColor, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerCrownBandColor = (position, shade) -> HatMeshPrimitives.waveHighlightColor(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.2), position, 0.85 + 0.15 * shade, animationTime, 0.12
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(context, 0.0, 0.011, 0.243, 0.251, 28, innerCrownBandColor, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(context, 0.03900000000000001, 0.05, 0.254, 0.266, 28, innerCrownBandColor, false, false);

      for (byte crownPeakIndex = 0; crownPeakIndex < 6; crownPeakIndex += 1) {
         double crownPeakAngle = (Math.PI / 2) + crownPeakIndex * (Math.PI * 2) / 6.0;
         double crownPeakSpan;
         if (crownPeakIndex % 2 == 0) {
            crownPeakSpan = 0.235;
         } else {
            crownPeakSpan = 0.155;
         }

         double angleCosine = Math.cos(crownPeakAngle);
         double angleSine = Math.sin(crownPeakAngle);
         double crownBaseHeight = 0.05;
         double[][] crownPeakControlPoints = new double[4][];
         double[] crownPeakBase = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.252 * angleCosine, crownBaseHeight - 0.004, 0.252 * angleSine);
         crownPeakControlPoints[0] = crownPeakBase;
         double[] crownPeakMiddle = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.276 * angleCosine, crownBaseHeight + 0.4 * crownPeakSpan, 0.276 * angleSine);
         crownPeakControlPoints[1] = crownPeakMiddle;
         double[] crownPeakUpper = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.258 * angleCosine, crownBaseHeight + 0.75 * crownPeakSpan, 0.258 * angleSine);
         crownPeakControlPoints[2] = crownPeakUpper;
         double[] crownPeakTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
            (0.262 - 0.07 * crownPeakSpan / 0.235) * angleCosine, crownBaseHeight + crownPeakSpan, (0.262 - 0.07 * crownPeakSpan / 0.235) * angleSine
         );
         crownPeakControlPoints[3] = crownPeakTip;
         double[][] sampledCrownPeak = need.clarity.modules.visual.cosmetics.CosmeticGeometry.sampleBezierPath(6, crownPeakControlPoints);
         double[] crownPeakTangent = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-angleSine, 0.0, angleCosine);
         DoubleUnaryOperator crownPeakRadiusFunction = radiusProgress -> 0.046 * Math.pow(1.0 - radiusProgress, 0.85) * (0.62 + 1.1 * radiusProgress);
         DoubleUnaryOperator crownTipRadiusFunction = radiusProgress -> 0.0085 * Math.pow(1.0 - radiusProgress, 0.6) + 0.001;
         byte crownPeakIndexForColor = crownPeakIndex;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler crownPeakColor = (pathProgress, radiusProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(
            HatMeshPrimitives.waveHighlightColor(primaryColor, (crownPeakIndexForColor + radiusProgress) / 6.0, 0.35 + 0.5 * (0.5 + 0.5 * Math.cos(pathProgress * (Math.PI * 2))), animationTime, 0.12),
            0.25 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((radiusProgress - 0.6) / 0.4)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawEllipticalTubeAlongPath(context, sampledCrownPeak, crownPeakTangent, crownPeakRadiusFunction, crownTipRadiusFunction, 4, crownPeakColor);
         HatMeshPrimitives.pushRadialTransform(context, 0.264, crownPeakAngle, 0.026);
         double crownPeakRotation = crownPeakIndex * 1.9;
         HatMeshPrimitives.drawDoubleCone(context, 0.021, 0.015, 0.008, 4, secondaryColor, primaryShade, crownPeakRotation);
         context.popTransform();
         if (crownPeakIndex % 2 == 0) {
            double[] floatingOrnamentPosition = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(sampledCrownPeak[6], 0.0, 0.006, 0.0);
            double floatingOrnamentSize = 0.07;
            double floatingOrnamentAnimation = HatMeshPrimitives.animationPulse(context, 3.4, crownPeakIndex * 0.17);
            HatMeshPrimitives.drawBillboardSpike(context, floatingOrnamentPosition, floatingOrnamentSize, secondaryShade, floatingOrnamentAnimation);
         }
      }

      for (byte ornamentIndex = 0; ornamentIndex < 6; ornamentIndex += 1) {
         double ornamentAngle = (Math.PI / 2) + (ornamentIndex + 0.5) * (Math.PI * 2) / 6.0;
         double ornamentHeight = 0.175 + 0.018 * Math.sin(animationTime * 1.9 + ornamentIndex * 1.3);
         double[] ornamentPosition = HatMeshPrimitives.pointOnRing(0.31, ornamentAngle, ornamentHeight);
         context.pushTransform();
         context.translate(ornamentPosition[0], ornamentPosition[1], ornamentPosition[2]);
         context.rotateY(animationTime * 1.5 + ornamentIndex);
         double ornamentAnimation = ornamentIndex * 2.3;
         HatMeshPrimitives.drawDoubleCone(context, 0.024, 0.05, 0.04, 4, secondaryColor, primaryShade, ornamentAnimation);
         context.popTransform();
         HatMeshPrimitives.drawBillboardSpike(context, ornamentPosition, 0.055, secondaryShade, HatMeshPrimitives.animationPulse(context, 2.7, ornamentIndex * 0.21 + 0.4));
      }

      double crownCenterHeight = 0.2;
      double bobAmplitude = 0.02;
      double bobSine;
      if (context.animate) {
         bobSine = Math.sin(animationTime * 1.4);
      } else {
         bobSine = 0.0;
      }

      double centerBobOffset = bobAmplitude * bobSine;
      double floatingHeight = crownCenterHeight + centerBobOffset;
      context.pushTransform();
      context.translate(0.0, floatingHeight, 0.0);
      context.rotateY(-animationTime * 0.9);
      double centerpieceRotation = 9.0;
      HatMeshPrimitives.drawDoubleCone(context, 0.052, 0.072, 0.062, 6, secondaryColor, primaryShade, centerpieceRotation);
      context.popTransform();
      HatMeshPrimitives.drawBillboardSpike(
         context,
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.02, floatingHeight + 0.03, 0.03),
         0.11,
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.7),
         HatMeshPrimitives.animationPulse(context, 2.9, 0.05)
      );
      context.pushTransform();
      context.translate(0.0, floatingHeight, 0.0);
      context.rotateX(0.9);
      context.rotateY(animationTime * 0.8);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler centerpieceBandColor = (position, shade) -> HatMeshPrimitives.waveHighlightColor(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.15), position, 0.9, animationTime, 0.12);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, 0.0, 0.088, 0.097, 20, centerpieceBandColor);
      context.popTransform();
      context.popTransform();
      context.popTransform();
   }

   private static double wrapUnitInterval(double progress) {
      return progress - Math.floor(progress);
   }
}
