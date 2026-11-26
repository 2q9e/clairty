package need.clarity.modules.visual.cosmetics.hats;

import java.util.ArrayList;
import java.util.function.DoubleUnaryOperator;

public final class ReindeerAntlersRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public ReindeerAntlersRenderer() {
      this(HatRenderSettings.defaults());
   }

   public ReindeerAntlersRenderer(HatRenderSettings renderSettings) {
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

      int primaryColor = renderContext.primaryColor;
      int secondaryColor = renderContext.secondaryColor;
      need.clarity.modules.visual.cosmetics.CosmeticMeshState meshState = new need.clarity.modules.visual.cosmetics.CosmeticMeshState();
      meshState.maxBranchDepth = 1;
      meshState.branchesPerParent = 3;
      meshState.mainSegmentCount = 9;
      meshState.branchSegmentCount = 4;
      meshState.radialSegmentCount = 5;
      meshState.tipRadiusScale = 0.32;
      meshState.branchStartFraction = 0.38;
      meshState.branchEndFraction = 0.88;
      meshState.branchSpreadAngleRadians = 0.7;
      meshState.branchLengthScale = 0.36;
      meshState.branchRadiusScale = 0.8;
      meshState.bendStrength = 1.7;
      double[] firstDirection = new double[3];
      double zeroCoordinate = 0.0;
      firstDirection[0] = zeroCoordinate;
      double upDirectionY = 0.1;
      firstDirection[1] = upDirectionY;
      double upDirectionZ = 1.0;
      firstDirection[2] = upDirectionZ;
      meshState.bendDirection = firstDirection;
      double[] secondDirection = new double[3];
      double zeroDirectionX = 0.0;
      secondDirection[0] = zeroDirectionX;
      double zeroDirectionY = 0.0;
      secondDirection[1] = zeroDirectionY;
      double forwardDirectionZ = 1.0;
      secondDirection[2] = forwardDirectionZ;
      meshState.orientationReferenceUp = secondDirection;
      double[] thirdDirection = new double[3];
      double zeroThirdX = 0.0;
      thirdDirection[0] = zeroThirdX;
      double thirdDirectionY = 0.35;
      thirdDirection[1] = thirdDirectionY;
      double thirdDirectionZ = -0.35;
      thirdDirection[2] = thirdDirectionZ;
      meshState.branchAzimuthOffsets = thirdDirection;
      meshState.branchAzimuthJitter = 0.2;
      meshState.randomSeed = 3;
      ArrayList<double[]> generatedAntlerPoints = new ArrayList<>();
      meshState.branchEndpointCallback = (firstCoordinate, secondCoordinate) -> generatedAntlerPoints.add(firstCoordinate);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler3D bodyColorSampler = (firstCoordinate, secondCoordinate, thirdCoordinate) -> {
         double averageCoordinate = (firstCoordinate + thirdCoordinate) / 2.0;
         int baseShadeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.55);
         int darkShadeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.15);
         double bandGradient = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(averageCoordinate * 1.3);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(baseShadeColor, darkShadeColor, bandGradient), 0.86 + 0.14 * Math.cos(secondCoordinate * (Math.PI * 2))
         );
      };

      for (int antlerSideIndex = 0; antlerSideIndex < 2; antlerSideIndex++) {
         boolean rightAntler;
         if (antlerSideIndex == 1) {
            rightAntler = true;
         } else {
            rightAntler = false;
         }

         renderContext.setMirrorX(rightAntler);
         generatedAntlerPoints.clear();
         double[] antlerBase = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.12, -0.02, -0.03);
         double[] antlerDirection = new double[3];
         double directionX = 0.4;
         antlerDirection[0] = directionX;
         double directionY = 0.85;
         antlerDirection[1] = directionY;
         double directionZ = -0.5;
         antlerDirection[2] = directionZ;
         double antlerLength = 0.62;
         double antlerRadius = 0.036;
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawBranchingMesh(renderContext, meshState, antlerBase, antlerDirection, antlerLength, antlerRadius, bodyColorSampler);
         double[][] antlerControlPoints = new double[3][];
         double[] firstControlPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.115, -0.01, 0.05);
         antlerControlPoints[0] = firstControlPoint;
         double[] secondControlPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.13, 0.04, 0.16);
         antlerControlPoints[1] = secondControlPoint;
         double[] thirdControlPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.13, 0.1, 0.24);
         antlerControlPoints[2] = thirdControlPoint;
         double[][] antlerCurvePoints = need.clarity.modules.visual.cosmetics.CosmeticGeometry.sampleBezierPath(6, antlerControlPoints);
         double[] tubeNormal = new double[3];
         double normalX = 0.0;
         tubeNormal[0] = normalX;
         double normalY = 1.0;
         tubeNormal[1] = normalY;
         double normalZ = 0.0;
         tubeNormal[2] = normalZ;
         DoubleUnaryOperator antlerRadiusFunction = curveProgress -> 0.017 + 0.032 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(curveProgress * 1.5);
         DoubleUnaryOperator antlerTipRadiusFunction = curveProgress -> 0.009;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler antlerColorSampler = (firstCoordinate, colorProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.45),
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.1),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(colorProgress * 1.2)
            ),
            0.85 + 0.15 * Math.cos(firstCoordinate * (Math.PI * 2))
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawEllipticalTubeAlongPath(renderContext, antlerCurvePoints, tubeNormal, antlerRadiusFunction, antlerTipRadiusFunction, 6, antlerColorSampler);
         double[] antlerTip = antlerCurvePoints[6];

         for (int branchSide = -1; branchSide <= 1; branchSide++) {
            double[] branchBase = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(antlerTip, 0.0, branchSide * 0.032, -0.01);
            double branchVerticalOffset = 0.006 * branchSide;
            double baseBranchLength = 0.04;
            double centerBranchExtension;
            if (branchSide == 0) {
               centerBranchExtension = 0.016;
            } else {
               centerBranchExtension = 0.0;
            }

            double branchLength = baseBranchLength + centerBranchExtension;
            double branchRadius = 0.052;
            double[] branchTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(branchBase, branchVerticalOffset, branchLength, branchRadius);
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler branchColorSampler = (firstCoordinate, colorProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.45), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.35), colorProgress
            );
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(renderContext, branchBase, branchTip, 0.011, 4, branchColorSampler);
         }

         for (byte antlerPointIndex = 0; antlerPointIndex < generatedAntlerPoints.size(); antlerPointIndex += 1) {
            double[] antlerPoint = generatedAntlerPoints.get(antlerPointIndex);
            double antlerPulse;
            if (renderContext.animate) {
               antlerPulse = 0.5 + 0.5 * Math.sin(animationTime * 3.0 + antlerPointIndex * 1.7 + antlerSideIndex * 0.9);
            } else {
               antlerPulse = 1.0;
            }

            double pulseIntensity = antlerPulse;
            int pointColor;
            if (antlerPointIndex % 2 == 0) {
               pointColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.25);
            } else {
               double alternatePointOpacity = 0.2;
               pointColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(-7512, alternatePointOpacity);
            }

            double pointRadius = 0.02 * (0.85 + 0.3 * pulseIntensity);
            double pointX = antlerPoint[0];
            double pointY = antlerPoint[1];
            double pointZ = antlerPoint[2];
            double pointTubeRadius = pointRadius;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler pointColorSampler = (colorProgress, radialProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(pointColor, 0.35 * pulseIntensity), 0.65 + 0.35 * pulseIntensity
            );
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(renderContext, pointX, pointY, pointZ, pointTubeRadius, 5, 3, pointColorSampler);
         }

         need.clarity.modules.visual.cosmetics.CosmeticColorSampler earColorSampler = (firstCoordinate, colorProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.45), 0.8 + 0.3 * colorProgress
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawEllipsoid(renderContext, 0.12, -0.005, -0.03, 0.05, 0.034, 0.05, 6, 3, earColorSampler);
      }

      renderContext.setMirrorX(false);
   }
}
