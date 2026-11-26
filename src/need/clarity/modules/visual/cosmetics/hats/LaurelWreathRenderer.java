package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class LaurelWreathRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double WREATH_BASE_RADIUS = 0.268;
   static final double HELMET_VERTICAL_OFFSET = 0.05;
   static final int LEAF_COUNT = 15;
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public LaurelWreathRenderer() {
      this(HatRenderSettings.defaults());
   }

   public LaurelWreathRenderer(HatRenderSettings renderSettings) {
      this.settings = renderSettings;
   }

   private static double[] wreathPointAtProgress(double progress) {
      double leafAngle = Math.toRadians(165.0 - 143.0 * progress);
      double verticalOffset = 0.036 + 0.024 * Math.cos(leafAngle) + 0.006 * Math.sin(progress * (Math.PI * 2) * 3.0);
      double wreathRadius = 0.268 + 0.008 * Math.sin(progress * (Math.PI * 2) * 2.5);
      double pointX = wreathRadius * Math.sin(leafAngle);
      double pointY = verticalOffset;
      double pointZ = wreathRadius * Math.cos(leafAngle);
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(pointX, pointY, pointZ);
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double animationTimeForCurrentFrame;
      if (context.animate) {
         animationTimeForCurrentFrame = context.animationTime;
      } else {
         animationTimeForCurrentFrame = 0.0;
      }

      double animationTime = animationTimeForCurrentFrame;
      int primaryColor = context.primaryColor;
      int secondaryColor = context.secondaryColor;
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

      for (int sideIndex = 0; sideIndex < 2; sideIndex++) {
         boolean mirrorX;
         if (sideIndex == 1) {
            mirrorX = true;
         } else {
            mirrorX = false;
         }

         context.setMirrorX(mirrorX);
         this.renderWreathSide(context, animationTime, primaryColor, secondaryColor, sideIndex);
      }

      context.setMirrorX(false);
      double ornamentY = 0.028;
      double ornamentZ = -0.272;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler pendantColor = (unusedPosition, shade) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(secondaryColor, 0.75 + 0.35 * shade);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(context, 0.0, ornamentY, ornamentZ, 0.022, 5, 3, pendantColor);

      for (byte sideSign = -1; sideSign <= 1; sideSign += 2) {
         double[][] branchPoints = new double[3][];
         double[] branchBase = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.006 * sideSign, ornamentY - 0.005, ornamentZ - 0.006);
         branchPoints[0] = branchBase;
         double[] branchMiddle = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.03 * sideSign, ornamentY - 0.08, ornamentZ - 0.012);
         branchPoints[1] = branchMiddle;
         double[] branchTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.022 * sideSign, ornamentY - 0.2, ornamentZ - 0.006);
         branchPoints[2] = branchTip;
         double[][] laurelPoints = need.clarity.modules.visual.cosmetics.CosmeticGeometry.sampleBezierPath(6, branchPoints);
         if (context.animate) {
            for (int pointIndex = 1; pointIndex < laurelPoints.length; pointIndex++) {
               double[] point = laurelPoints[pointIndex];
               double animatedPointX = point[0] + sideSign * 0.01 * (pointIndex / 6.0) * Math.sin(animationTime * 1.7 + pointIndex * 0.6 + sideSign);
               point[0] = animatedPointX;
            }
         }

         double[] ornamentAxis = new double[3];
         double axisX = 1.0;
         ornamentAxis[0] = axisX;
         double axisY = 0.0;
         ornamentAxis[1] = axisY;
         double axisZ = 0.0;
         ornamentAxis[2] = axisZ;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler ornamentColor = (positionAlongOrnament, shade) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.35), shade),
            0.82 + 0.3 * (1.0 - Math.abs(2.0 * positionAlongOrnament - 1.0))
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVariableWidthRibbon(context, laurelPoints, 0.046, 0.034, ornamentAxis, ornamentColor);
      }

      context.popTransform();
   }

   private static double[] rotateAroundYAxis(double[] point, double angleRadians) {
      double[] rotatedPoint = new double[3];
      double rotatedX = point[0] * Math.cos(angleRadians) + point[2] * Math.sin(angleRadians);
      rotatedPoint[0] = rotatedX;
      double rotatedY = point[1];
      rotatedPoint[1] = rotatedY;
      double rotatedZ = -point[0] * Math.sin(angleRadians) + point[2] * Math.cos(angleRadians);
      rotatedPoint[2] = rotatedZ;
      return rotatedPoint;
   }

   private void renderWreathSide(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double phase, int primaryColor, int secondaryColor, int sideIndex) {
      double[][] centerlinePoints = new double[16][];

      for (int pointIndex = 0; pointIndex <= 15; pointIndex++) {
         centerlinePoints[pointIndex] = wreathPointAtProgress(pointIndex / 15.0);
      }

      int baseLeafColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(primaryColor, 0.5);
      DoubleUnaryOperator leafRadius = radiusProgress -> 0.0105 * (1.0 - 0.35 * radiusProgress);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler leafColorSampler = (positionAlongLeaf, unusedColorParameter) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
         baseLeafColor, 0.85 + 0.25 * Math.cos(positionAlongLeaf * (Math.PI * 2))
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTubeAlongPath(context, centerlinePoints, leafRadius, 3, leafColorSampler, false, false);
      double[] leafAxisComponents = new double[3];
      double axisX = 0.0;
      leafAxisComponents[0] = axisX;
      double axisY = 1.0;
      leafAxisComponents[1] = axisY;
      double axisZ = 0.0;
      leafAxisComponents[2] = axisZ;
      double[] leafAxis = leafAxisComponents;

      for (int leafIndex = 0; leafIndex < 15; leafIndex++) {
         double leafFraction = (leafIndex + 0.5) / 15.0;
         double[] leafCenter = wreathPointAtProgress(leafFraction);
         double tangentStep = 0.03333333333333333;
         double[] leafTangent = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(wreathPointAtProgress(Math.min(1.0, leafFraction + tangentStep)), wreathPointAtProgress(Math.max(0.0, leafFraction - tangentStep)))
         );
         double leafAngle = Math.toRadians(165.0 - 143.0 * leafFraction);
         double[] outwardDirection = new double[3];
         double directionX = Math.sin(leafAngle);
         outwardDirection[0] = directionX;
         double directionY = 0.0;
         outwardDirection[1] = directionY;
         double directionZ = Math.cos(leafAngle);
         outwardDirection[2] = directionZ;
         double[] leafDirection = outwardDirection;
         double leafLength = 0.09 + 0.02 * Math.sin(Math.PI * leafFraction);
         double leafWidth = 0.043;
         double leafWobble;
         if (context.animate) {
            leafWobble = 0.07 * Math.sin(phase * 1.5 + leafIndex * 0.9 + sideIndex * 1.3);
         } else {
            leafWobble = 0.0;
         }

         double animationOffset = leafWobble;
         double[] firstLeafSide = rotateAroundYAxis(leafTangent, Math.toRadians(36.0) + leafWobble);
         double[] secondLeafSide = rotateAroundYAxis(leafTangent, Math.toRadians(-36.0) + leafWobble);
         if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.dotProduct(firstLeafSide, outwardDirection) < need.clarity.modules.visual.cosmetics.CosmeticGeometry.dotProduct(secondLeafSide, outwardDirection)) {
            double[] swappedLeafSide = firstLeafSide;
            firstLeafSide = secondLeafSide;
            secondLeafSide = swappedLeafSide;
         }

         for (byte leafPartIndex = 0; leafPartIndex < 3; leafPartIndex += 1) {
            if (leafPartIndex != 2 || leafIndex % 2 != 1) {
               double[] leafNormalCandidate;
               if (leafPartIndex == 0) {
                  leafNormalCandidate = (double[])firstLeafSide.clone();
               } else if (leafPartIndex == 1) {
                  leafNormalCandidate = (double[])secondLeafSide.clone();
               } else {
                  leafNormalCandidate = rotateAroundYAxis(leafTangent, animationOffset * 0.6);
               }

               double normalY = leafNormalCandidate[1];
               double normalLift;
               if (leafPartIndex == 2) {
                  normalLift = 0.95;
               } else {
                  normalLift = 0.55;
               }

               double raisedNormalY = normalY + normalLift;
               leafNormalCandidate[1] = raisedNormalY;
               double[] normalizedLeafNormal = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(leafNormalCandidate);
               double leafScale;
               if (leafPartIndex == 2) {
                  leafScale = 0.78;
               } else {
                  leafScale = 1.0;
               }

               double[] leafWidthDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(normalizedLeafNormal, leafAxis));
               double[] leafNormal = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(leafWidthDirection, normalizedLeafNormal));
               if (leafNormal[1] < 0.0) {
                  double[] flippedNormal = new double[3];
                  double flippedNormalX = -leafNormal[0];
                  flippedNormal[0] = flippedNormalX;
                  double flippedNormalY = -leafNormal[1];
                  flippedNormal[1] = flippedNormalY;
                  double flippedNormalZ = -leafNormal[2];
                  flippedNormal[2] = flippedNormalZ;
                  leafNormal = flippedNormal;
               }

               double sideOffset;
               if (leafPartIndex == 0) {
                  sideOffset = 0.004;
               } else if (leafPartIndex == 1) {
                  sideOffset = -0.004;
               } else {
                  sideOffset = 0.0;
               }

               double[] leafBase = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(leafCenter, leafDirection[0] * sideOffset, 0.002, leafDirection[2] * sideOffset);
               double scaledLeafLength = leafLength * leafScale;
               double leafHalfLength = 0.42 * scaledLeafLength;
               double leafHalfWidth = leafWidth * leafScale * 0.5;
               double leafCrossWidth = 0.26 * leafWidth * leafScale;
               double[] leafCenterVertex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(leafBase, normalizedLeafNormal[0] * leafHalfLength, normalizedLeafNormal[1] * leafHalfLength, normalizedLeafNormal[2] * leafHalfLength);
               double[] frontLeafFace = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(
                  leafCenterVertex, leafWidthDirection[0] * leafHalfWidth + leafNormal[0] * leafCrossWidth, leafWidthDirection[1] * leafHalfWidth + leafNormal[1] * leafCrossWidth, leafWidthDirection[2] * leafHalfWidth + leafNormal[2] * leafCrossWidth
               );
               double[] leafRearVertex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(
                  leafCenterVertex, -leafWidthDirection[0] * leafHalfWidth + leafNormal[0] * leafCrossWidth, -leafWidthDirection[1] * leafHalfWidth + leafNormal[1] * leafCrossWidth, -leafWidthDirection[2] * leafHalfWidth + leafNormal[2] * leafCrossWidth
               );
               double[] leafTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(leafBase, normalizedLeafNormal[0] * scaledLeafLength, normalizedLeafNormal[1] * scaledLeafLength, normalizedLeafNormal[2] * scaledLeafLength);
               double colorProgress = (sideIndex + leafFraction) / 2.0 + leafPartIndex * 0.03;
               int baseColor = HatMeshPrimitives.waveHighlightColor(primaryColor, colorProgress, 0.05, phase, 0.1);
               int middleColor = HatMeshPrimitives.waveHighlightColor(primaryColor, colorProgress, 0.5, phase, 0.1);
               int tipColor = HatMeshPrimitives.waveHighlightColor(primaryColor, colorProgress, 0.95, phase, 0.1);
               double[] frontLeafVertex = frontLeafFace;
               int middleShade = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(middleColor, 0.86);
               int middleHighlight = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(middleColor, 1.12);
               context.drawQuad(leafBase, frontLeafVertex, leafTip, leafRearVertex, baseColor, middleShade, tipColor, middleHighlight);
            }
         }

         if (leafIndex % 4 == 3) {
            double glowIntensity;
            if (context.animate) {
               glowIntensity = 0.9 + 0.1 * Math.sin(phase * 2.0 + leafIndex + sideIndex);
            } else {
               glowIntensity = 1.0;
            }

            double currentGlowIntensity = glowIntensity;
            double leafGlowX = leafCenter[0] - leafDirection[0] * 0.016;
            double leafGlowY = leafCenter[1] + 0.01;
            double leafGlowZ = leafCenter[2] - leafDirection[2] * 0.016;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler glowColorSampler = (unusedColorParameter, shade) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(secondaryColor, currentGlowIntensity * (0.75 + 0.45 * shade));
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(context, leafGlowX, leafGlowY, leafGlowZ, 0.0125, 5, 3, glowColorSampler);
         }
      }
   }
}
