package need.clarity.modules.visual.cosmetics.hats;

public final class ClassicHaloRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double HALO_HEIGHT = 0.3;
   static final double HALO_RADIUS = 0.3;
   static final double HALO_TUBE_RADIUS = 0.022;
   static final int HALO_SEGMENT_COUNT = 36;
   static final int HALO_TUBE_SEGMENT_COUNT = 6;
   private final HatRenderSettings settings;

   public ClassicHaloRenderer() {
      this(HatRenderSettings.defaults());
   }

   public ClassicHaloRenderer(HatRenderSettings settings) {
      this.settings = settings;
   }

   private static double wrapUnitInterval(double value) {
      return value - Math.floor(value);
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double animationTime;
      if (context.animate) {
         animationTime = context.animationTime;
      } else {
         animationTime = 0.0;
      }

      double bobOffset;
      if (this.settings.bob() && context.animate) {
         bobOffset = Math.sin(animationTime * 2.0) * 0.018;
      } else {
         bobOffset = 0.0;
      }

      double haloScale;
      if (context.animate) {
         haloScale = 1.0 + 0.02 * Math.sin(animationTime * 1.6);
      } else {
         haloScale = 1.0;
      }

      double gradientPhase;
      if (context.animate) {
         gradientPhase = animationTime * 0.1;
      } else {
         gradientPhase = 0.0;
      }

      double rotationAngle;
      if (context.animate) {
         rotationAngle = animationTime * this.settings.spin() * Math.PI * 2.0;
      } else {
         rotationAngle = 0.0;
      }

      int primaryColor = context.primaryColor;
      int secondaryColor = context.secondaryColor;
      context.pushTransform();
      context.translate(0.0, 0.3 + bobOffset, 0.0);
      context.rotateY(rotationAngle);
      context.scaleTransform(haloScale);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler haloColors = (circumferenceU, tubeV) -> {
         double gradientPosition = wrapUnitInterval(circumferenceU + gradientPhase);
         int gradientColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            primaryColor, secondaryColor, 1.0 - Math.abs(2.0 * gradientPosition - 1.0)
         );
         double animatedHighlight = Math.pow(
            Math.max(0.0, Math.cos((circumferenceU - animationTime * 0.35) * Math.PI * 2.0)), 6.0
         );
         double upperTubeLight = Math.max(0.0, Math.sin(tubeV * Math.PI * 2.0));
         double lowerTubeShadow = Math.max(0.0, -Math.sin(tubeV * Math.PI * 2.0));
         double tubeHighlightStrength = 0.3 * upperTubeLight;
         double animatedHighlightStrength = 0.55 * animatedHighlight;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(
               gradientColor, tubeHighlightStrength + animatedHighlightStrength
            ),
            1.0 - 0.22 * lowerTubeShadow
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTorus(context, 0.0, 0.3, 0.022, 36, 6, haloColors);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler upperGlowColors = (circumferenceU, surfaceV) ->
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(haloColors.at(circumferenceU, 0.25), 0.45),
            0.55 * surfaceV * surfaceV
         );
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler lowerGlowColors = (circumferenceU, surfaceV) ->
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(haloColors.at(circumferenceU, 0.25), 0.45),
            0.55 * (1.0 - surfaceV) * (1.0 - surfaceV)
         );
      double glowBottomY = 0.0;
      double glowTopY = 0.18;
      double glowRadius = 0.3;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(
         context, glowBottomY, glowTopY, glowRadius, 36, upperGlowColors
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(
         context, 0.0, 0.3, 0.42, 36, lowerGlowColors
      );
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerHaloColors = (circumferenceU, tubeV) ->
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(haloColors.at(circumferenceU, 0.25), 0.15);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTorus(context, 0.0, 0.3, 0.0572, 28, 6, innerHaloColors);
      context.popTransform();
   }
}
