package need.clarity.modules.visual.cosmetics.hats;

public final class HatRenderContext implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public HatRenderContext() {
      this(HatRenderSettings.defaults());
   }

   public HatRenderContext(HatRenderSettings settings) {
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

      for (int sideIndex = 0; sideIndex < 2; sideIndex++) {
         boolean mirrorSide = sideIndex == 1;

         renderContext.setMirrorX(mirrorSide);
         this.renderCrownSide(renderContext, activeAnimationTime, sideIndex);
      }

      renderContext.setMirrorX(false);
   }

   private void renderCrownSide(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double animationTime, int sideIndex) {
      int primaryColor = renderContext.primaryColor;
      int secondaryColor = renderContext.secondaryColor;
      double animatedCrownTilt;
      if (renderContext.animate) {
         animatedCrownTilt = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.pulseEnvelope(animationTime, 4.7, sideIndex * 0.45, 0.1);
      } else {
         animatedCrownTilt = 0.0;
      }

      renderContext.pushTransform();
      renderContext.translate(0.18, -0.01, -0.005);
      renderContext.rotateZ(-0.35 + 0.22 * animatedCrownTilt);
      renderContext.scaleTransform(1.0 + 0.06 * animatedCrownTilt);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler crownColorSampler = (angularProgress, verticalProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
         primaryColor, 0.72 + 0.32 * verticalProgress + 0.06 * Math.cos(angularProgress * (Math.PI * 2))
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawEllipsoid(renderContext, 0.0, 0.024, 0.0, 0.125, 0.125, 0.06, 10, 5, crownColorSampler);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler bandColorSampler = (angularProgress, verticalProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(secondaryColor, 0.25),
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.3), verticalProgress
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawEllipsoid(renderContext, 0.0, 0.02, 0.032, 0.076, 0.076, 0.046, 8, 4, bandColorSampler);
      renderContext.popTransform();
   }
}
