package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class BunnyEarsRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public BunnyEarsRenderer() {
      this(HatRenderSettings.defaults());
   }

   public BunnyEarsRenderer(HatRenderSettings settings) {
      this.settings = settings;
   }

   private static double widthProfile(double progress) {
      return (0.7 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(progress / 0.5))
         * Math.sqrt(Math.max(0.0, 1.0 - Math.pow(progress, 4.5)));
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
         animatedEarBend = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.pulseEnvelope(animationTime, 6.1, earIndex * 0.5 + 0.2, 0.2);
      } else {
         animatedEarBend = 0.0;
      }

      double earSway;
      if (renderContext.animate) {
         earSway = Math.sin(animationTime * 1.2 + earIndex * 1.9) * 0.012;
      } else {
         earSway = 0.0;
      }

      renderContext.pushTransform();
      renderContext.translate(0.075, -0.012, -0.01);
      renderContext.rotateZ(-0.1);
      double[][] earControlPoints = new double[4][];
      earControlPoints[0] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, 0.0);
      earControlPoints[1] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.012 + earSway, 0.2, -0.03);
      earControlPoints[2] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
         0.055 + earSway + 0.05 * animatedEarBend, 0.42, -0.05 - 0.02 * animatedEarBend
      );
      earControlPoints[3] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
         0.115 + 0.03 * animatedEarBend, 0.5 - 0.05 * animatedEarBend, 0.0
      );
      double[][] earCenterline = need.clarity.modules.visual.cosmetics.CosmeticGeometry.sampleBezierPath(9, earControlPoints);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler outerEarColorSampler = (angularProgress, surfaceProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            primaryColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.25), surfaceProgress
         ),
         0.86 + 0.14 * Math.cos(angularProgress * (Math.PI * 2))
      );
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerEarColorSampler = (angularProgress, surfaceProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(secondaryColor, 0.2),
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.35),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(surfaceProgress * 1.2)
      );
      DoubleUnaryOperator outerWidthAt = progress -> 0.07 * widthProfile(progress);
      DoubleUnaryOperator innerWidthAt = progress -> 0.018 * widthProfile(progress) + 0.004 * (1.0 - progress);
      double outerWidthScale = 0.7;
      double innerWidthScale = 0.5;
      double renderedEarLength = 0.86;
      HatVertex.drawHollowPathMesh(renderContext, earCenterline, outerWidthAt, innerWidthAt, 8, outerEarColorSampler, innerEarColorSampler,
         outerWidthScale, innerWidthScale, renderedEarLength);
      renderContext.popTransform();
   }
}
