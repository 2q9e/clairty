package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class CatEarsRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public CatEarsRenderer() {
      this(HatRenderSettings.defaults());
   }

   public CatEarsRenderer(HatRenderSettings settings) {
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
         animatedEarBend = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.pulseEnvelope(animationTime, 4.3, earIndex * 0.37 + 0.1, 0.09);
      } else {
         animatedEarBend = 0.0;
      }

      double earSway;
      if (renderContext.animate) {
         earSway = 0.03 * Math.sin(animationTime * 1.1 + earIndex * 1.7);
      } else {
         earSway = 0.0;
      }

      renderContext.pushTransform();
      renderContext.translate(0.145, -0.012, 0.005);
      double baseEarTilt = -0.16 + 0.3 * animatedEarBend;
      double earTilt = baseEarTilt + earSway;
      renderContext.rotateZ(earTilt);
      renderContext.rotateX(0.06 * animatedEarBend);
      double[][] earControlPoints = new double[3][];
      earControlPoints[0] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, 0.0);
      earControlPoints[1] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.022, 0.12, 0.005);
      earControlPoints[2] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.055, 0.26, -0.012);
      double[][] earCenterline = need.clarity.modules.visual.cosmetics.CosmeticGeometry.sampleBezierPath(4, earControlPoints);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler outerEarColorSampler = (angularProgress, surfaceProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            primaryColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.55),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(surfaceProgress * 1.1)
         ),
         0.86 + 0.14 * Math.cos(angularProgress * (Math.PI * 2))
      );
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerEarColorSampler = (angularProgress, surfaceProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(secondaryColor, 0.25),
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.3),
         Math.min(1.0, surfaceProgress * 1.2)
      );
      DoubleUnaryOperator outerWidthAt = progress -> 0.108 * Math.pow(1.0 - progress, 0.9);
      DoubleUnaryOperator innerWidthAt = progress -> 0.03 * Math.pow(1.0 - progress, 0.7);
      double outerWidthScale = 0.7;
      double innerWidthScale = 0.5;
      double renderedEarLength = 0.8;
      HatVertex.drawHollowPathMesh(renderContext, earCenterline, outerWidthAt, innerWidthAt, 8, outerEarColorSampler, innerEarColorSampler,
         outerWidthScale, innerWidthScale, renderedEarLength);
      int shadedSecondaryColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.7);

      for (int ridgeIndex = -1; ridgeIndex <= 1; ridgeIndex++) {
         double[] ridgeStart = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.016 * ridgeIndex, 0.012, 0.034);
         double[] ridgeEnd = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(
            ridgeStart, 0.008 * ridgeIndex, 0.05 - 0.008 * Math.abs(ridgeIndex), 0.012
         );
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler ridgeColorSampler = need.clarity.modules.visual.cosmetics.CosmeticGeometry.verticalColorSampler(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(shadedSecondaryColor, 0.8), shadedSecondaryColor
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(renderContext, ridgeStart, ridgeEnd, 0.008, 3, ridgeColorSampler);
      }

      renderContext.popTransform();
   }
}
