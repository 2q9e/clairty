package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class TiaraRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double BASE_RING_RADIUS = 0.262;
   static final double ARC_HALF_ANGLE = Math.toRadians(112.0);
   static final double HELMET_VERTICAL_OFFSET = 0.05;
   static final int BAND_SEGMENT_COUNT = 34;
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public TiaraRenderer() {
      this(HatRenderSettings.defaults());
   }

   public TiaraRenderer(HatRenderSettings renderSettings) {
      this.settings = renderSettings;
   }

   private static double crownHeightAtArcProgress(double arcProgress) {
      return 0.03 + 0.056 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(1.0 - Math.abs(arcProgress) / 1.5);
   }

   private static double[] pointOnTiaraBand(double angleRadians, double verticalPosition, double radialOffset) {
      double radius = 0.262 + radialOffset;
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(radius * Math.sin(angleRadians), verticalPosition, radius * Math.cos(angleRadians));
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double animationTimeValue;
      if (context.animate) {
         animationTimeValue = context.animationTime;
      } else {
         animationTimeValue = 0.0;
      }

      double animationTime = animationTimeValue;
      int primaryColor = context.primaryColor;
      int secondaryColor = context.secondaryColor;
      int accentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.55);
      context.pushTransform();
      double translateX = 0.0;
      double translateY;
      if (this.settings.helmet()) {
         translateY = 0.05;
      } else {
         translateY = 0.0;
      }

      double translateZ = 0.0;
      context.translate(translateX, translateY, translateZ);

      for (int bandSegmentIndex = 0; bandSegmentIndex < 34; bandSegmentIndex++) {
         double segmentStart = bandSegmentIndex / 34.0;
         double segmentEnd = (bandSegmentIndex + 1) / 34.0;
         double segmentStartAngle = -ARC_HALF_ANGLE + 2.0 * ARC_HALF_ANGLE * segmentStart;
         double segmentEndAngle = -ARC_HALF_ANGLE + 2.0 * ARC_HALF_ANGLE * segmentEnd;
         double segmentStartHeight = crownHeightAtArcProgress(segmentStartAngle);
         double segmentEndHeight = crownHeightAtArcProgress(segmentEndAngle);
         context.drawQuad(
            pointOnTiaraBand(segmentStartAngle, 0.0, 0.0),
            pointOnTiaraBand(segmentEndAngle, 0.0, 0.0),
            pointOnTiaraBand(segmentEndAngle, segmentEndHeight, 0.0),
            pointOnTiaraBand(segmentStartAngle, segmentStartHeight, 0.0),
            HatMeshPrimitives.waveHighlightColor(primaryColor, segmentStart, 0.25, animationTime, 0.1),
            HatMeshPrimitives.waveHighlightColor(primaryColor, segmentEnd, 0.25, animationTime, 0.1),
            HatMeshPrimitives.waveHighlightColor(primaryColor, segmentEnd, 0.85, animationTime, 0.1),
            HatMeshPrimitives.waveHighlightColor(primaryColor, segmentStart, 0.85, animationTime, 0.1)
         );
         context.drawQuad(
            pointOnTiaraBand(segmentStartAngle, 0.0, 0.003),
            pointOnTiaraBand(segmentEndAngle, 0.0, 0.003),
            pointOnTiaraBand(segmentEndAngle, 0.013, 0.003),
            pointOnTiaraBand(segmentStartAngle, 0.013, 0.003),
            HatMeshPrimitives.waveHighlightColor(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.2), segmentStart, 0.8, animationTime, 0.1),
            HatMeshPrimitives.waveHighlightColor(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.2), segmentEnd, 0.8, animationTime, 0.1),
            HatMeshPrimitives.waveHighlightColor(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.2), segmentEnd, 1.0, animationTime, 0.1),
            HatMeshPrimitives.waveHighlightColor(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.2), segmentStart, 1.0, animationTime, 0.1)
         );
      }

      double centerlineHeight = crownHeightAtArcProgress(0.0);
      double[][] crownProfilePoints = new double[9][];
      double[] profilePoint0 = new double[2];
      double profilePoint0X = -0.068;
      profilePoint0[0] = profilePoint0X;
      double profilePoint0Y = 0.0;
      profilePoint0[1] = profilePoint0Y;
      crownProfilePoints[0] = profilePoint0;
      double[] profilePoint1 = new double[2];
      double profilePoint1X = -0.06;
      profilePoint1[0] = profilePoint1X;
      double profilePoint1Y = 0.05;
      profilePoint1[1] = profilePoint1Y;
      crownProfilePoints[1] = profilePoint1;
      double[] profilePoint2 = new double[2];
      double profilePoint2X = -0.04;
      profilePoint2[0] = profilePoint2X;
      double profilePoint2Y = 0.102;
      profilePoint2[1] = profilePoint2Y;
      crownProfilePoints[2] = profilePoint2;
      double[] profilePoint3 = new double[2];
      double profilePoint3X = -0.016;
      profilePoint3[0] = profilePoint3X;
      double profilePoint3Y = 0.152;
      profilePoint3[1] = profilePoint3Y;
      crownProfilePoints[3] = profilePoint3;
      double[] profilePoint4 = new double[2];
      double profilePoint4X = 0.0;
      profilePoint4[0] = profilePoint4X;
      double profilePoint4Y = 0.186;
      profilePoint4[1] = profilePoint4Y;
      crownProfilePoints[4] = profilePoint4;
      double[] profilePoint5 = new double[2];
      double profilePoint5X = 0.016;
      profilePoint5[0] = profilePoint5X;
      double profilePoint5Y = 0.152;
      profilePoint5[1] = profilePoint5Y;
      crownProfilePoints[5] = profilePoint5;
      double[] profilePoint6 = new double[2];
      double profilePoint6X = 0.04;
      profilePoint6[0] = profilePoint6X;
      double profilePoint6Y = 0.102;
      profilePoint6[1] = profilePoint6Y;
      crownProfilePoints[6] = profilePoint6;
      double[] profilePoint7 = new double[2];
      double profilePoint7X = 0.06;
      profilePoint7[0] = profilePoint7X;
      double profilePoint7Y = 0.05;
      profilePoint7[1] = profilePoint7Y;
      crownProfilePoints[7] = profilePoint7;
      double[] profilePoint8 = new double[2];
      double profilePoint8X = 0.068;
      profilePoint8[0] = profilePoint8X;
      double profilePoint8Y = 0.0;
      profilePoint8[1] = profilePoint8Y;
      crownProfilePoints[8] = profilePoint8;
      double[][] profilePoints = crownProfilePoints;
      double[] rimPoint = pointOnTiaraBand(0.0, centerlineHeight - 0.012, 0.004);

      for (int profileSegmentIndex = 0; profileSegmentIndex < profilePoints.length - 1; profileSegmentIndex++) {
         double[] firstProfileVertex = pointOnTiaraBand(profilePoints[profileSegmentIndex][0] / 0.262, centerlineHeight + profilePoints[profileSegmentIndex][1], 0.004);
         double[] secondProfileVertex = pointOnTiaraBand(profilePoints[profileSegmentIndex + 1][0] / 0.262, centerlineHeight + profilePoints[profileSegmentIndex + 1][1], 0.004);
         double segmentStartProgress = (double)profileSegmentIndex / (profilePoints.length - 1);
         double segmentEndProgress = (double)(profileSegmentIndex + 1) / (profilePoints.length - 1);
         double[] nextProfileVertex = secondProfileVertex;
         int centerRimColor = HatMeshPrimitives.waveHighlightColor(primaryColor, 0.5, 0.35, animationTime, 0.1);
         int firstProfileColor = HatMeshPrimitives.waveHighlightColor(primaryColor, segmentStartProgress, 0.4 + 0.5 * profilePoints[profileSegmentIndex][1] / 0.186, animationTime, 0.1);
         int secondProfileColor = HatMeshPrimitives.waveHighlightColor(primaryColor, segmentEndProgress, 0.4 + 0.5 * profilePoints[profileSegmentIndex + 1][1] / 0.186, animationTime, 0.1);
         context.drawTriangle(rimPoint, firstProfileVertex, nextProfileVertex, centerRimColor, firstProfileColor, secondProfileColor);
      }

      renderTiaraOrnament(context, 0.0, centerlineHeight + 0.066, 0.026, 0.05, 0.028, 0.01, 0.0, secondaryColor, accentColor, primaryColor, animationTime, true);

      for (byte sideSign = -1; sideSign <= 1; sideSign += 2) {
         double sideAngle = 0.55 * sideSign;
         double sideBandWidth = 0.038;
         double sideBandHeight = 0.019;
         double sideBandDepth = 0.019;
         double sideJewelRadius = 0.013;
         double sideJewelHeight = 0.006;
         double sideDecorationScale;
         if (sideSign > 0) {
            sideDecorationScale = 1.4;
         } else {
            sideDecorationScale = 0.6;
         }

         renderTiaraOrnament(context, sideAngle, sideBandWidth, sideBandHeight, sideBandDepth, sideJewelRadius, sideJewelHeight, sideDecorationScale, secondaryColor, accentColor, primaryColor, animationTime, false);
      }

      double[] gemArcPositions = new double[3];
      double gemPosition0 = 0.62;
      gemArcPositions[0] = gemPosition0;
      double gemPosition1 = 1.0;
      gemArcPositions[1] = gemPosition1;
      double gemPosition2 = 1.38;
      gemArcPositions[2] = gemPosition2;
      double[] gemPositions = gemArcPositions;
      double[] gemSizes = new double[3];
      double gemSize0 = 0.052;
      gemSizes[0] = gemSize0;
      double gemSize1 = 0.042;
      gemSizes[1] = gemSize1;
      double gemSize2 = 0.032;
      gemSizes[2] = gemSize2;
      double[] gemSizeValues = gemSizes;

      for (int gemIndex = 0; gemIndex < gemPositions.length; gemIndex++) {
         for (byte gemSideSign = -1; gemSideSign <= 1; gemSideSign += 2) {
            double gemArcPosition = gemPositions[gemIndex] * gemSideSign;
            double[] gemBasePosition = pointOnTiaraBand(gemArcPosition, crownHeightAtArcProgress(gemArcPosition) - 0.004, 0.0);
            double[] gemOffsetPosition = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(gemBasePosition, 0.006 * Math.sin(gemArcPosition), gemSizeValues[gemIndex], 0.006 * Math.cos(gemArcPosition));
            double gemGradientPosition = 0.5 + 0.5 * gemArcPosition / ARC_HALF_ANGLE;
            double gemRadius = 0.0135;
            double gemColorPosition = gemGradientPosition;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler gemColorSampler = (unusedPosition, shade) -> HatMeshPrimitives.waveHighlightColor(primaryColor, gemColorPosition, 0.4 + 0.5 * shade, animationTime, 0.1);
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(context, gemBasePosition, gemOffsetPosition, gemRadius, 4, gemColorSampler);
            HatMeshPrimitives.drawFacetedOrb(context, gemOffsetPosition[0], gemOffsetPosition[1] + 0.007, gemOffsetPosition[2], 0.0125, secondaryColor);
         }
      }

      for (byte curlSideSign = -1; curlSideSign <= 1; curlSideSign += 2) {
         byte curlColorSide = curlSideSign;
         double[][] curlPoints = new double[15][];

         for (byte curlPointIndex = 0; curlPointIndex <= 14; curlPointIndex += 1) {
            double curlProgress = (double)curlPointIndex / 14;
            double curlRadius = 0.026 * (1.0 - 0.8 * curlProgress);
            double curlAngle = Math.PI - curlProgress * (Math.PI * 2) * 1.9;
            curlPoints[curlPointIndex] = pointOnTiaraBand(curlSideSign * (0.088 + curlRadius * Math.cos(curlAngle)) / 0.262, 0.046 + curlRadius * Math.sin(curlAngle), 0.005);
         }

         DoubleUnaryOperator curlRadiusFunction = ignoredProgress -> 0.0048;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler curlColorSampler = (pointAlongCurl, unusedColorArgument) -> HatMeshPrimitives.waveHighlightColor(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.1), 0.5 + 0.1 * curlColorSide, 0.6 + 0.3 * Math.cos(pointAlongCurl * (Math.PI * 2)), animationTime, 0.1
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTubeAlongPath(context, curlPoints, curlRadiusFunction, 3, curlColorSampler, false, false);
      }
   }

   private static void renderTiaraOrnament(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double rotationAngle,
      double verticalOffset,
      double ornamentRadius,
      double ornamentWidth,
      double ornamentCenterY,
      double ornamentHeight,
      double decorationPhase,
      int shadowColor,
      int highlightColor,
      int primaryColor,
      double animationTime,
      boolean centerOrnament
   ) {
      HatMeshPrimitives.pushRadialTransform(context, 0.267, (Math.PI / 2) - rotationAngle, verticalOffset);
      if (!centerOrnament) {
         double outerRadius = ornamentRadius * 0.98;
         double outerHeight = ornamentRadius * 1.36;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler decorationColorSampler = (positionAlongDecoration, unusedColorArgument) -> HatMeshPrimitives.waveHighlightColor(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.25), positionAlongDecoration, 0.9, animationTime, 0.1);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, 0.004, outerRadius, outerHeight, 8, decorationColorSampler);
      }

      HatMeshPrimitives.drawEllipticalDoubleCone(context, ornamentRadius, ornamentWidth, ornamentCenterY, ornamentHeight, 6, shadowColor, highlightColor, decorationPhase);
      double[] ornamentPosition = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, ornamentCenterY, 0.0);
      double ornamentScale;
      if (centerOrnament) {
         ornamentScale = 0.1;
      } else {
         ornamentScale = 0.055;
      }

      int ornamentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(shadowColor, 0.6);
      double geometryScale;
      if (centerOrnament) {
         geometryScale = 2.6;
      } else {
         geometryScale = 3.4;
      }

      double ornamentAnimationPhase = decorationPhase * 0.3;
      double derivedScale = HatMeshPrimitives.animationPulse(context, geometryScale, ornamentAnimationPhase);
      HatMeshPrimitives.drawBillboardSpike(context, ornamentPosition, ornamentScale, ornamentColor, derivedScale);
      context.popTransform();
   }
}
