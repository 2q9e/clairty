package need.clarity.modules.visual.cosmetics.target_esp;

public final class CornerBracketsRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double ACTIVATION_FADE_DURATION = 2.4;
   private static final double SHORT_STROKE_WIDTH_SCALE = 0.026;
   private static final double LONG_STROKE_WIDTH_SCALE = 0.062;
   private static final double CENTER_HALO_RADIUS_SCALE = 0.052;
   private final TargetEffectSettings effectSettings;

   public CornerBracketsRenderer() {
      this(TargetEffectSettings.defaults());
   }

   public CornerBracketsRenderer(TargetEffectSettings effectSettings) {
      this.effectSettings = effectSettings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double elapsedAnimationTime;
      if (renderContext.animate) {
         elapsedAnimationTime = renderContext.animationTime;
      } else {
         elapsedAnimationTime = 0.0;
      }

      double ageProgress = this.effectSettings.ageProgress();
      double heightScale = this.effectSettings.heightScale();
      double activationFade;
      if (renderContext.animate) {
         activationFade = Math.exp(-7.0 * TargetEffectMath.wrapUnitInterval(elapsedAnimationTime / ACTIVATION_FADE_DURATION));
      } else {
         activationFade = 0.0;
      }

      double activationPulse = activationFade;
      double verticalBob;
      if (renderContext.animate) {
         verticalBob = 0.01 * Math.sin(elapsedAnimationTime * 1.9);
      } else {
         verticalBob = 0.0;
      }

      double expansionOffset = verticalBob + 0.075 * activationFade + (1.0 - ageProgress) * 0.55;
      double outerXRadius = this.effectSettings.horizontalExtent() + expansionOffset;
      double outerYRadius = this.effectSettings.verticalExtent() + expansionOffset;
      double outerZRadius = this.effectSettings.horizontalExtent() + expansionOffset;
      double horizontalBracketLength = clamp(0.72 * outerXRadius, 0.14, 0.7 * heightScale);
      double depthBracketLength = clamp(0.72 * outerZRadius, 0.14, 0.7 * heightScale);
      double verticalBracketLength = clamp(0.6 * outerYRadius, 0.16, 0.7 * heightScale);
      double shortStrokeWidth = SHORT_STROKE_WIDTH_SCALE * heightScale;
      double longStrokeWidth = LONG_STROKE_WIDTH_SCALE * heightScale;
      double centerHaloRadius = CENTER_HALO_RADIUS_SCALE * heightScale;
      double[] cameraPosition = renderContext.getCameraPositionInLocalSpace();
      double cameraScale = renderContext.getRenderScale();
      int cornerIndex = 0;

      for (byte xSign = -1; xSign <= 1; xSign += 2) {
         for (byte ySign = -1; ySign <= 1; ySign += 2) {
            for (byte zSign = -1; zSign <= 1; zSign += 2) {
               double[] cornerPosition = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(xSign * outerXRadius, ySign * outerYRadius, zSign * outerZRadius);
               double cornerPulse = 0.8 + 0.2 * TargetEffectMath.animatedPulse(renderContext, 2.3, cornerIndex * 0.9) + 0.3 * activationPulse;
               double cornerOpacity = ageProgress * TargetEffectMath.cameraVisibility(cameraPosition, cornerPosition[0], cornerPosition[1], cornerPosition[2], cameraScale);
               cornerIndex++;
               if (!(cornerOpacity < 0.01)) {
                  int cornerColorBase = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(renderContext.primaryColor, Math.min(1.0, 0.3 + 0.45 * activationPulse));
                  int primaryColor = renderContext.primaryColor;
                  int blendedColor = cornerColorBase;
                  double blendAmount = 0.5;
                  int cornerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, blendedColor, blendAmount), Math.min(1.0, 0.95 * cornerPulse) * cornerOpacity
                  );
                  int secondaryStrokeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(renderContext.secondaryColor, 0.6 * cornerOpacity);
                  int centerHighlightColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(renderContext.primaryColor, 0.3 * cornerPulse * cornerOpacity);
                  int edgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(renderContext.secondaryColor, 0.05 * cornerOpacity);
                  double[][] bracketEndpoints = new double[3][];
                  double[] xEndpoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(cornerPosition[0] - xSign * horizontalBracketLength, cornerPosition[1], cornerPosition[2]);
                  bracketEndpoints[0] = xEndpoint;
                  double[] yEndpoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(cornerPosition[0], cornerPosition[1] - ySign * verticalBracketLength, cornerPosition[2]);
                  bracketEndpoints[1] = yEndpoint;
                  double[] zEndpoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(cornerPosition[0], cornerPosition[1], cornerPosition[2] - zSign * depthBracketLength);
                  bracketEndpoints[2] = zEndpoint;

                  for (double[] bracketEndpoint : bracketEndpoints) {
                     TargetEffectMath.drawPrismSegment(renderContext, cornerPosition, bracketEndpoint, shortStrokeWidth, cornerColor, secondaryStrokeColor, true);
                     TargetEffectMath.drawPrismSegment(renderContext, cornerPosition, bracketEndpoint, longStrokeWidth, centerHighlightColor, edgeColor, true);
                  }

                  int centerGlowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(renderContext.primaryColor, 0.6 + 0.3 * activationPulse), Math.min(1.0, 0.95 * cornerPulse) * cornerOpacity
                  );
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawCuboid(
                     renderContext,
                     cornerPosition[0] - centerHaloRadius,
                     cornerPosition[1] - centerHaloRadius,
                     cornerPosition[2] - centerHaloRadius,
                     cornerPosition[0] + centerHaloRadius,
                     cornerPosition[1] + centerHaloRadius,
                     cornerPosition[2] + centerHaloRadius,
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(centerGlowColor, 0.85),
                     centerGlowColor
                  );
                  int outerGlowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(renderContext.primaryColor, 0.3), (0.18 + 0.25 * activationPulse) * cornerOpacity);
                  double outerGlowRadius = centerHaloRadius * 1.9;
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawCuboid(
                     renderContext, cornerPosition[0] - outerGlowRadius, cornerPosition[1] - outerGlowRadius, cornerPosition[2] - outerGlowRadius, cornerPosition[0] + outerGlowRadius, cornerPosition[1] + outerGlowRadius, cornerPosition[2] + outerGlowRadius, outerGlowColor, outerGlowColor
                  );
               }
            }
         }
      }
   }

   private static double clamp(double value, double minimum, double maximum) {
      double clampedValue;
      if (value < minimum) {
         clampedValue = minimum;
      } else if (value > maximum) {
         clampedValue = maximum;
      } else {
         clampedValue = value;
      }

      return clampedValue;
   }
}
