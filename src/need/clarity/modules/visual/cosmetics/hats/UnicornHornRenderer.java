package need.clarity.modules.visual.cosmetics.hats;

public final class UnicornHornRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private final HatRenderSettings renderSettings;

   public UnicornHornRenderer() {
      this(HatRenderSettings.defaults());
   }

   public UnicornHornRenderer(HatRenderSettings renderSettings) {
      this.renderSettings = renderSettings;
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
      int primaryColor = renderContext.primaryColor;
      int secondaryColor = renderContext.secondaryColor;
      double animationPulse = 0.5 + 0.5 * Math.sin(animationTime * 2.0);
      renderContext.pushTransform();
      renderContext.translate(0.0, -0.03, 0.17);
      renderContext.rotateX(0.32);
      double hornLength = 2.2;
      double hornWidth = 0.16;
      int accentColor = -1592772;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler hornColorSampler = (sampleAngle, sampleHeight) -> {
         double stripeIntensity = 0.5 + 0.5 * Math.cos(3.0 * sampleAngle * (Math.PI * 2) - 13.823007675795091 * sampleHeight);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.35), stripeIntensity),
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.7),
                  0.15
               ),
               0.55 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((sampleHeight - 0.55) / 0.45) + 0.12 * animationPulse * sampleHeight
            ),
            0.72 + 0.28 * stripeIntensity
         );
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTwistedCone(renderContext, 0.0, 0.062, 0.56, 3, hornLength, hornWidth, 9, 12, hornColorSampler);
      double[] lowerTailPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, -0.02, 0.0);
      double[] upperTailPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.05, 0.0);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler lowerAccentSampler = (sampleAngle, sampleHeight) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
         accentColor, 0.8 + 0.25 * Math.cos(sampleAngle * (Math.PI * 2)) + 0.1 * sampleHeight
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTaperedTube(renderContext, lowerTailPoint, upperTailPoint, 0.072, 0.066, 8, lowerAccentSampler, true);
      lowerTailPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.05, 0.0);
      upperTailPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.062, 0.0);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler upperAccentSampler = (sampleAngle, sampleHeight) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(accentColor, 0.25), 0.9
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTaperedTube(renderContext, lowerTailPoint, upperTailPoint, 0.074, 0.074, 8, upperAccentSampler, true);
      double glowRadius = 0.017 * (1.0 + 0.2 * animationPulse);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler glowSampler = (sampleAngle, sampleHeight) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.6), 0.35 + 0.25 * animationPulse
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(renderContext, 0.0, 0.56, 0.0, glowRadius, 8, 4, glowSampler);
      double sparkleRotation = animationTime * this.renderSettings.spin() * 4.0;

      for (int sparkleIndex = 0; sparkleIndex < 3; sparkleIndex++) {
         double sparkleProgress = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.wrapUnitInterval(elapsedAnimationTime * 0.33 + sparkleIndex / 3.0);
         double sparkleHeight = 0.06 + sparkleProgress * 0.4600000000000001;
         double sparkleRadius = 0.1 + 0.03 * Math.sin(sparkleProgress * (Math.PI * 2) * 2.0 + sparkleIndex);
         double sparkleAngle = sparkleRotation * (Math.PI * 2) + sparkleIndex * 2.1 + sparkleProgress * 3.0;
         double sparkleWidth = 0.052 * Math.sin(Math.PI * sparkleProgress);
         if (!(sparkleWidth < 0.004)) {
            int sparkleBaseColor;
            if (sparkleIndex == 1) {
               sparkleBaseColor = secondaryColor;
            } else {
               sparkleBaseColor = primaryColor;
            }

            double sparkleAlpha = 0.75;
            int sparkleColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(sparkleBaseColor, sparkleAlpha), 0.95 * Math.sin(Math.PI * sparkleProgress));
            double sparklePhase = elapsedAnimationTime * 1.4 + sparkleIndex;

            for (int sparkleLayer = 0; sparkleLayer < 2; sparkleLayer++) {
               renderContext.pushTransform().translate(sparkleRadius * Math.cos(sparkleAngle), sparkleHeight, sparkleRadius * Math.sin(sparkleAngle)).rotateY(sparklePhase + sparkleLayer * Math.PI / 2.0).rotateX(Math.PI / 2);
               double sparkleTubeRadius = sparkleWidth * 0.22;
               double sparkleTubeAngle = Math.PI / 4;
               need.clarity.modules.visual.cosmetics.CosmeticColorSampler sparkleSampler = need.clarity.modules.visual.cosmetics.CosmeticGeometry.constantColorSampler(sparkleColor);
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawStarburstDisk(renderContext, 0.0, 4, sparkleWidth, sparkleTubeRadius, sparkleTubeAngle, sparkleSampler);
               renderContext.popTransform();
            }
         }
      }

      renderContext.popTransform();
   }
}
