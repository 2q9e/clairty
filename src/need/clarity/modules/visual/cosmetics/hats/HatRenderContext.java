package need.clarity.modules.visual.cosmetics.hats;

public final class HatRenderContext implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double a = Math.PI * 2;
   private final HatRenderSettings b;

   public HatRenderContext() {
      this(HatRenderSettings.a());
   }

   public HatRenderContext(HatRenderSettings settings) {
      this.b = settings;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double animationTime;
      if (renderContext.d) {
         animationTime = renderContext.c;
      } else {
         animationTime = 0.0;
      }

      double activeAnimationTime = animationTime;

      for (int sideIndex = 0; sideIndex < 2; sideIndex++) {
         boolean mirrorSide = sideIndex == 1;

         renderContext.a(mirrorSide);
         this.a(renderContext, activeAnimationTime, sideIndex);
      }

      renderContext.a(false);
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double animationTime, int sideIndex) {
      int primaryColor = renderContext.a;
      int secondaryColor = renderContext.b;
      double animatedCrownTilt;
      if (renderContext.d) {
         animatedCrownTilt = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(animationTime, 4.7, sideIndex * 0.45, 0.1);
      } else {
         animatedCrownTilt = 0.0;
      }

      renderContext.b();
      renderContext.a(0.18, -0.01, -0.005);
      renderContext.d(-0.35 + 0.22 * animatedCrownTilt);
      renderContext.a(1.0 + 0.06 * animatedCrownTilt);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler crownColorSampler = (angularProgress, verticalProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.c(
         primaryColor, 0.72 + 0.32 * verticalProgress + 0.06 * Math.cos(angularProgress * (Math.PI * 2))
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(renderContext, 0.0, 0.024, 0.0, 0.125, 0.125, 0.06, 10, 5, crownColorSampler);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler bandColorSampler = (angularProgress, verticalProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.e(secondaryColor, 0.25),
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.d(secondaryColor, 0.3), verticalProgress
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(renderContext, 0.0, 0.02, 0.032, 0.076, 0.076, 0.046, 8, 4, bandColorSampler);
      renderContext.c();
   }
}
