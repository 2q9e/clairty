package need.clarity.modules.visual.cosmetics.hats;

public final class DoubleHaloRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double OUTER_HALO_HEIGHT = 0.2;
   static final double OUTER_HALO_RADIUS = 0.33;
   static final double OUTER_HALO_TUBE_RADIUS = 0.024;
   static final double INNER_HALO_HEIGHT = 0.37;
   static final double INNER_HALO_RADIUS = 0.24;
   static final double INNER_HALO_TUBE_RADIUS = 0.016;
   static final int INNER_HALO_TUBE_SEGMENT_COUNT = 4;
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public DoubleHaloRenderer() {
      this(HatRenderSettings.defaults());
   }

   public DoubleHaloRenderer(HatRenderSettings renderSettings) {
      this.settings = renderSettings;
   }

   private static double wrapUnitInterval(double value) {
      return value - Math.floor(value);
   }

   private static need.clarity.modules.visual.cosmetics.CosmeticColorSampler createHaloColorSampler(int firstColor, int secondColor, double phaseOffset, double highlightOffset, double animationTime) {
      return (ringProgress, verticalProgress) -> {
         double colorPhase = wrapUnitInterval(ringProgress + phaseOffset);
         int gradientColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(firstColor, secondColor, 1.0 - Math.abs(2.0 * colorPhase - 1.0));
         double highlightIntensity = Math.pow(Math.max(0.0, Math.cos((ringProgress - highlightOffset * animationTime * 0.35) * (Math.PI * 2))), 6.0);
         double upperEdge = Math.max(0.0, Math.sin(verticalProgress * (Math.PI * 2)));
         double lowerEdge = Math.max(0.0, -Math.sin(verticalProgress * (Math.PI * 2)));
         double upperAlpha = 0.3 * upperEdge;
         double highlightStrength = 0.55;
         double highlightCopy = highlightIntensity;
         double highlightAlpha = highlightStrength * highlightCopy;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(gradientColor, upperAlpha + highlightAlpha), 1.0 - 0.22 * lowerEdge);
      };
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double animationTime;
      if (renderContext.animate) {
         animationTime = renderContext.animationTime;
      } else {
         animationTime = 0.0;
      }

      double elapsedAnimationTime = animationTime;
      double verticalBob;
      if (this.settings.bob() && renderContext.animate) {
         verticalBob = Math.sin(animationTime * 1.9) * 0.016;
      } else {
         verticalBob = 0.0;
      }

      double scalePulse;
      if (renderContext.animate) {
         scalePulse = 1.0 + 0.02 * Math.sin(animationTime * 1.5);
      } else {
         scalePulse = 1.0;
      }

      double swirlPhase;
      if (renderContext.animate) {
         swirlPhase = animationTime * 0.1;
      } else {
         swirlPhase = 0.0;
      }

      double rotationAngle;
      if (renderContext.animate) {
         rotationAngle = animationTime * this.settings.spin() * (Math.PI * 2);
      } else {
         rotationAngle = 0.0;
      }

      double haloRotation = rotationAngle;
      int primaryColor = renderContext.primaryColor;
      int secondaryColor = renderContext.secondaryColor;
      renderContext.pushTransform();
      renderContext.translate(0.0, verticalBob, 0.0);
      renderContext.scaleTransform(scalePulse);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler outerHaloSampler = createHaloColorSampler(primaryColor, secondaryColor, swirlPhase, 1.0, animationTime);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerHaloSampler = createHaloColorSampler(secondaryColor, primaryColor, -swirlPhase, -1.0, animationTime);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTorus(renderContext, 0.2, 0.33, 0.024, 36, 5, outerHaloSampler);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTorus(renderContext, 0.37, 0.24, 0.016, 32, 4, innerHaloSampler);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler outerGlowSampler = (ringProgress, verticalProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(outerHaloSampler.at(ringProgress, 0.25), 0.45), 0.5 * (1.0 - verticalProgress) * (1.0 - verticalProgress)
      );
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerGlowSampler = (ringProgress, verticalProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(outerHaloSampler.at(ringProgress, 0.25), 0.45), 0.4 * verticalProgress * verticalProgress
      );
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler secondaryGlowSampler = (ringProgress, verticalProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(innerHaloSampler.at(ringProgress, 0.25), 0.45), 0.45 * (1.0 - verticalProgress) * (1.0 - verticalProgress)
      );
      double haloCenterY = 0.2;
      double innerHaloRadius = 0.33;
      double outerHaloRadius = 0.43000000000000005;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler outerGlowSamplerCopy = outerGlowSampler;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(renderContext, haloCenterY, innerHaloRadius, outerHaloRadius, 36, outerGlowSamplerCopy);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(renderContext, 0.2, 0.25, 0.33, 36, innerGlowSampler);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(renderContext, 0.37, 0.24, 0.32, 32, secondaryGlowSampler);

      for (int beamIndex = 0; beamIndex < 4; beamIndex++) {
         double beamAngle = haloRotation + beamIndex * (Math.PI * 2) / 4.0;
         double beamCosine = Math.cos(beamAngle);
         double beamSine = Math.sin(beamAngle);
         double[] innerBeamPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.33 * beamCosine, 0.2, 0.33 * beamSine);
         double[] outerBeamPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.24 * beamCosine, 0.37, 0.24 * beamSine);
         int brightBeamColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(primaryColor, 0.9);
         int shadedBeamColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.25);
         double beamHalfWidth = 0.0065;
         double beamDepth = 0.0055;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler beamSampler = need.clarity.modules.visual.cosmetics.CosmeticGeometry.verticalColorSampler(brightBeamColor, shadedBeamColor);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTaperedTube(renderContext, innerBeamPoint, outerBeamPoint, beamHalfWidth, beamDepth, 4, beamSampler, false);
         double beamPulse;
         if (renderContext.animate) {
            beamPulse = 0.5 + 0.5 * Math.sin(elapsedAnimationTime * 1.6 + beamIndex * 1.57);
         } else {
            beamPulse = 0.5;
         }

         double beamBaseLength = 0.08;
         double beamPulseRange = 0.84;
         double beamPulseOffset = beamPulseRange * beamPulse;
         double beamLength = beamBaseLength + beamPulseOffset;
         double[] beamTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.interpolateVector(innerBeamPoint, outerBeamPoint, beamLength);
         int beamAccentColor;
         if (beamIndex % 2 == 0) {
            beamAccentColor = primaryColor;
         } else {
            beamAccentColor = secondaryColor;
         }

         double beamAccentOpacity = 0.4;
         int softBeamColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(beamAccentColor, beamAccentOpacity);
         double beamTipX = beamTip[0];
         double beamTipY = beamTip[1];
         double beamTipZ = beamTip[2];
         double flareRadius = 0.021;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler flareSampler = (ringProgress, verticalProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(softBeamColor, 0.35), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(softBeamColor, 0.55), verticalProgress
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(renderContext, beamTipX, beamTipY, beamTipZ, flareRadius, 6, 4, flareSampler);
      }

      renderContext.popTransform();
   }
}
