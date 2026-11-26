package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleFunction;

public final class ThornHaloRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double HALO_CENTER_HEIGHT = 0.27;
   static final double HALO_RADIUS = 0.3;
   static final double SPIKE_BASE_RADIUS = 0.02;
   static final int RING_SAMPLE_COUNT = 48;
   static final int RING_TUBE_SEGMENT_COUNT = 5;
   static final int SPIKE_COUNT = 16;
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public ThornHaloRenderer() {
      this(HatRenderSettings.defaults());
   }

   public ThornHaloRenderer(HatRenderSettings renderSettings) {
      this.settings = renderSettings;
   }

   private static double[] ringPointAtSample(int sampleIndex, double animationPhase) {
      double sampleAngle = sampleIndex / 48.0 * (Math.PI * 2);
      double ringRadius = 0.3 + 0.014 * Math.sin(5.0 * sampleAngle + animationPhase);
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(ringRadius * Math.cos(sampleAngle), 0.022 * Math.sin(3.0 * sampleAngle + animationPhase * 0.7), ringRadius * Math.sin(sampleAngle));
   }

   private static double spikeRadiusAtSample(int sampleIndex) {
      return 0.02 * (1.0 + 0.18 * Math.sin(7.0 * (sampleIndex / 48.0) * (Math.PI * 2)));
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
         verticalBob = Math.sin(animationTime * 1.8) * 0.016;
      } else {
         verticalBob = 0.0;
      }

      double spikePhase;
      if (renderContext.animate) {
         spikePhase = animationTime * 0.9;
      } else {
         spikePhase = 0.0;
      }

      double animatedPhase = spikePhase;
      double ringRotation;
      if (renderContext.animate) {
         ringRotation = animationTime * this.settings.spin() * (Math.PI * 2);
      } else {
         ringRotation = 0.0;
      }

      int primaryColor = renderContext.primaryColor;
      int secondaryColor = renderContext.secondaryColor;
      renderContext.pushTransform();
      renderContext.translate(0.0, 0.27 + verticalBob, 0.0);
      renderContext.rotateY(ringRotation);
      DoubleFunction colorAtProgress = angularProgress -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, secondaryColor, 0.5 + 0.5 * Math.sin(angularProgress * (Math.PI * 2) * 2.0));

      for (int loopCounter = 0; loopCounter < 48; loopCounter++) {
         int segmentIndex = loopCounter;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler segmentColorSampler = (angularProgress, verticalProgress) -> {
            double segmentProgress = (segmentIndex + verticalProgress) / 48.0;
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness((Integer)colorAtProgress.apply(segmentProgress), 0.85 + 0.15 * Math.cos(angularProgress * (Math.PI * 2)));
         };
         double[] segmentStart = ringPointAtSample(segmentIndex, animatedPhase);
         double[] segmentEnd = ringPointAtSample(segmentIndex + 1, animatedPhase);
         double startThickness = spikeRadiusAtSample(segmentIndex);
         double endThickness = spikeRadiusAtSample(segmentIndex + 1);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler ringSegmentSampler = segmentColorSampler;
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTaperedTube(renderContext, segmentStart, segmentEnd, startThickness, endThickness, 5, ringSegmentSampler, false);
      }

      for (byte spikeIndex = 0; spikeIndex < 16; spikeIndex += 1) {
         int ringSampleIndex = spikeIndex * 48 / 16;
         double spikeAngle = ringSampleIndex / 48.0 * (Math.PI * 2);
         boolean longSpike;
         if (spikeIndex % 2 == 0) {
            longSpike = true;
         } else {
            longSpike = false;
         }

         double spikeAngleDegrees;
         if (longSpike) {
            spikeAngleDegrees = 42.0;
         } else {
            spikeAngleDegrees = 12.0;
         }

         double spikeTilt = Math.toRadians(spikeAngleDegrees);
         double baseSpikeLength;
         if (longSpike) {
            baseSpikeLength = 0.135;
         } else {
            baseSpikeLength = 0.085;
         }

         double spikePulse;
         if (renderContext.animate) {
            spikePulse = 1.0 + 0.1 * Math.sin(elapsedAnimationTime * 2.4 + spikeIndex * 0.9);
         } else {
            spikePulse = 1.0;
         }

         double spikeLength = baseSpikeLength * spikePulse;
         double[] spikeBase = ringPointAtSample(ringSampleIndex, animatedPhase);
         double[] spikeDirection = new double[3];
         double directionX = Math.cos(spikeAngle) * Math.cos(spikeTilt);
         spikeDirection[0] = directionX;
         double directionY = Math.sin(spikeTilt);
         spikeDirection[1] = directionY;
         double directionZ = Math.sin(spikeAngle) * Math.cos(spikeTilt);
         spikeDirection[2] = directionZ;
         double[] spikeTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(spikeBase, spikeDirection[0] * spikeLength, spikeDirection[1] * spikeLength, spikeDirection[2] * spikeLength);
         int spikeColor = (Integer)colorAtProgress.apply(ringSampleIndex / 48.0);
         double spikeShade;
         if (longSpike) {
            spikeShade = 0.65;
         } else {
            spikeShade = 0.5;
         }

         int spikeSecondaryColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, spikeShade);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler spikeColorSampler = (angularProgress, verticalProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            spikeColor, spikeSecondaryColor, need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(verticalProgress)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(renderContext, spikeBase, spikeTip, 0.021, 4, spikeColorSampler);
      }

      need.clarity.modules.visual.cosmetics.CosmeticColorSampler haloColorSampler = (haloProgress, haloShade) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite((Integer)colorAtProgress.apply(haloProgress), 0.45), 0.34 * (1.0 - haloShade) * (1.0 - haloShade)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(renderContext, -0.012, 0.27999999999999997, 0.44, 36, haloColorSampler);
      renderContext.popTransform();
   }
}
