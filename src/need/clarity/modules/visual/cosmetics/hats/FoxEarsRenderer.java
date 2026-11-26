package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class FoxEarsRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double TWO_PI = Math.PI * 2;
   private static final int INNER_EAR_PATCH_COLOR = -15331057;
   private final HatRenderSettings settings;

   public FoxEarsRenderer() {
      this(HatRenderSettings.defaults());
   }

   public FoxEarsRenderer(HatRenderSettings settings) {
      this.settings = settings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double animationTime;
      if (renderContext.animate) {
         animationTime = renderContext.animationTime;
      } else {
         animationTime = 0.0;
      }

      double activeAnimationTime = animationTime;

      for (int earIndex = 0; earIndex < 2; earIndex++) {
         boolean mirrorEar = earIndex == 1;

         renderContext.setMirrorX(mirrorEar);
         this.renderEar(renderContext, activeAnimationTime, earIndex);
      }

      renderContext.setMirrorX(false);
   }

   private void renderEar(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double animationTime, int earIndex) {
      int primaryColor = renderContext.primaryColor;
      int secondaryColor = renderContext.secondaryColor;
      double animatedEarBend;
      if (renderContext.animate) {
         animatedEarBend = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.pulseEnvelope(animationTime, 5.3 + earIndex * 1.1, earIndex * 0.55, 0.14);
      } else {
         animatedEarBend = 0.0;
      }

      double earSway;
      if (renderContext.animate) {
         earSway = 0.04 * Math.sin(animationTime * 0.9 + earIndex * 2.3);
      } else {
         earSway = 0.0;
      }

      renderContext.pushTransform();
      renderContext.translate(0.135, -0.012, -0.01);
      double baseEarTilt = -0.14 + 0.34 * animatedEarBend;
      double earTilt = baseEarTilt + earSway;
      renderContext.rotateZ(earTilt);
      renderContext.rotateX(-0.1 * animatedEarBend);
      double[][] earControlPoints = new double[3][];
      earControlPoints[0] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, 0.0);
      earControlPoints[1] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.03, 0.19, -0.02);
      earControlPoints[2] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.085, 0.38, -0.055);
      double[][] earCenterline = need.clarity.modules.visual.cosmetics.CosmeticGeometry.sampleBezierPath(6, earControlPoints);
      int shadedSecondaryColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.55);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler outerEarColorSampler = (angularProgress, surfaceProgress) -> {
         double innerPatchBlend = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((surfaceProgress - 0.58) / 0.22);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, INNER_EAR_PATCH_COLOR, innerPatchBlend),
            0.86 + 0.14 * Math.cos(angularProgress * (Math.PI * 2))
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerEarColorSampler = (angularProgress, surfaceProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(shadedSecondaryColor, 0.85),
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(shadedSecondaryColor, 0.4),
         Math.min(1.0, surfaceProgress * 1.3)
      );
      DoubleUnaryOperator outerWidthAt = progress -> 0.088 * Math.pow(1.0 - progress, 0.85);
      DoubleUnaryOperator innerWidthAt = progress -> 0.024 * Math.pow(1.0 - progress, 0.7);
      double outerWidthScale = 0.68;
      double innerWidthScale = 0.5;
      double renderedEarLength = 0.66;
      HatVertex.drawHollowPathMesh(renderContext, earCenterline, outerWidthAt, innerWidthAt, 8, outerEarColorSampler, innerEarColorSampler,
         outerWidthScale, innerWidthScale, renderedEarLength);

      for (int detailSegment = 0; detailSegment < 3; detailSegment++) {
         int centerlineIndex = 1 + detailSegment;
         double centerlineProgress = centerlineIndex / 6.0;
         double[] centerlinePoint = earCenterline[centerlineIndex];

         for (byte sideSign = -1; sideSign <= 1; sideSign += 2) {
            double sideOffset = 0.088 * Math.pow(1.0 - centerlineProgress, 0.85) * 0.42;
            double sideOffsetX = sideSign * sideOffset;
            double[] earRidgePoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(centerlinePoint, sideOffsetX, 0.0, 0.018000000000000002);
            double[] earRidgeEnd = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(earRidgePoint, -sideSign * 0.006, 0.034, 0.008);
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler ridgeColorSampler = need.clarity.modules.visual.cosmetics.CosmeticGeometry.verticalColorSampler(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(shadedSecondaryColor, 0.9),
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(shadedSecondaryColor, 0.6)
            );
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(renderContext, earRidgePoint, earRidgeEnd, 0.009, 3, ridgeColorSampler);
         }
      }

      renderContext.popTransform();
   }
}
