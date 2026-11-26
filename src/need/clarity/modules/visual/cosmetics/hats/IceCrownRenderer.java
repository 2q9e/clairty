package need.clarity.modules.visual.cosmetics.hats;

public final class IceCrownRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double CROWN_BASE_RADIUS = 0.262;
   static final double CROWN_OUTER_RADIUS = 0.286;
   static final double HELMET_VERTICAL_OFFSET = 0.06;
   static final double CROWN_HEIGHT = 0.06;
   static final int SPIKE_COUNT = 6;
   static final int BEAD_COUNT = 12;
   static final int PARTICLE_COUNT = 8;
   static final double[] SPIKE_LENGTHS;
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public IceCrownRenderer() {
      this(HatRenderSettings.defaults());
   }

   public IceCrownRenderer(HatRenderSettings renderSettings) {
      this.settings = renderSettings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double animationTime;
      if (context.animate) {
         animationTime = context.animationTime;
      } else {
         animationTime = 0.0;
      }

      double time = animationTime;
      int highlightColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(context.primaryColor, context.secondaryColor, 0.6), 0.72);
      int accentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.55);
      int baseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.82);
      context.pushTransform();
      double translationX = 0.0;
      double translationY;
      if (this.settings.helmet()) {
         translationY = 0.06;
      } else {
         translationY = 0.0;
      }

      double translationZ = 0.0;
      context.translate(translationX, translationY, translationZ);
      double crownBaseHeight = 0.0;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler crownColorSampler = (sampleX, sampleZ) -> {
         double pulseStrength = spikeGlowPulseStrength(sampleX, time, 0.0);
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(highlightColor, accentColor, 0.25 + 0.6 * sampleZ), 0.45 * pulseStrength);
      };
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVerticalCylinder(context, 0.0, 0.06, 0.286, 14, crownBaseHeight, crownColorSampler, false);
      double innerBandHeight = 0.0;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerBandColorSampler = (sampleX, sampleZ) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(baseColor, 0.4 * spikeGlowPulseStrength(sampleX, time, 0.0));
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVerticalCylinder(context, 0.046, 0.066, 0.29, 14, innerBandHeight, innerBandColorSampler, false);

      for (int beadIndex = 0; beadIndex < 12; beadIndex++) {
         double beadAngle = (Math.PI / 2) + (beadIndex + 0.5) * (Math.PI * 2) / 12.0;
         double beadRadius = 0.289;
         double beadCenterAngle = beadAngle;
         double beadHeight = 0.064;
         double[] beadPosition = HatMeshPrimitives.pointOnRing(beadRadius, beadCenterAngle, beadHeight);
         HatMeshPrimitives.drawFacetedOrb(context, beadPosition[0], beadPosition[1], beadPosition[2], 0.013 + 0.004 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(beadIndex + 5), baseColor);
      }

      for (byte spikeIndex = 0; spikeIndex < 6; spikeIndex += 1) {
         double spikeAngle = (Math.PI / 2) + spikeIndex * (Math.PI * 2) / 6.0;
         double spikeLength = SPIKE_LENGTHS[spikeIndex];
         double cosSpikeAngle = Math.cos(spikeAngle);
         double sinSpikeAngle = Math.sin(spikeAngle);
         double negativeSinSpikeAngle = -sinSpikeAngle;
         double animationScale = 1.0 + 0.025 * Math.sin(time * 1.3 + spikeIndex * 1.1);
         double spikeTiltAngle;
         if (spikeIndex == 0) {
            spikeTiltAngle = 0.1;
         } else {
            spikeTiltAngle = 0.16 + 0.34 * (1.0 - spikeLength / 0.3);
         }

         double[] spikeBase = HatMeshPrimitives.pointOnRing(0.27199999999999996, spikeAngle, 0.054);
         double[] spikeDirection = new double[3];
         double directionX = cosSpikeAngle * Math.sin(spikeTiltAngle);
         spikeDirection[0] = directionX;
         double directionY = Math.cos(spikeTiltAngle);
         spikeDirection[1] = directionY;
         double directionZ = sinSpikeAngle * Math.sin(spikeTiltAngle);
         spikeDirection[2] = directionZ;
         renderFacetedSpike(context, spikeBase, spikeDirection, spikeLength * animationScale, 0.034 + 0.05 * spikeLength, highlightColor, accentColor, spikeIndex / 6.0, time, spikeIndex);
         double branchAngle = spikeAngle + 0.27;
         double[] branchBase = HatMeshPrimitives.pointOnRing(0.27399999999999997, branchAngle, 0.054);
         double[] branchDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(Math.cos(branchAngle) * 0.55 + negativeSinSpikeAngle * 0.3, 0.82, Math.sin(branchAngle) * 0.55 + cosSpikeAngle * 0.3)
         );
         double branchLength = (0.42 * spikeLength + 0.03) * animationScale;
         double branchRadius = 0.02 + 0.03 * spikeLength;
         double branchPhase = (spikeIndex + 0.4) / 6.0;
         int branchIndex = spikeIndex + 7;
         renderFacetedSpike(context, branchBase, branchDirection, branchLength, branchRadius, highlightColor, accentColor, branchPhase, time, branchIndex);
         double[] spikeTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(
            spikeBase, spikeDirection[0] * spikeLength * animationScale, spikeDirection[1] * spikeLength * animationScale + 0.01, spikeDirection[2] * spikeLength * animationScale
         );
         double gemRadius;
         if (spikeIndex == 0) {
            gemRadius = 0.1;
         } else {
            gemRadius = 0.075;
         }

         int gemColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.85);
         double gemPulse = HatMeshPrimitives.animationPulse(context, 3.3, spikeIndex * 0.23);
         HatMeshPrimitives.drawBillboardSpike(context, spikeTip, gemRadius, gemColor, gemPulse);
      }

      for (byte particleIndex = 0; particleIndex < 8; particleIndex += 1) {
         double particleProgress = wrapUnitInterval(
            time * (0.1 + 0.06 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex + 71)) + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 3 + 1)
         );
         double particleBaseAngle = particleIndex * (Math.PI * 2) / 8.0;
         double particleTimeOffset = time * 0.4;
         byte alternatingDirection;
         if (particleIndex % 2 == 0) {
            alternatingDirection = 1;
         } else {
            alternatingDirection = -1;
         }

         double directionSign = alternatingDirection;
         double signedTimeOffset = particleTimeOffset * directionSign;
         double particleAngle = particleBaseAngle + signedTimeOffset + 2.0 * particleProgress;
         double particleRadius = 0.3 + 0.09 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 5 + 9) + 0.02 * Math.sin(particleProgress * (Math.PI * 2) * 2.0);
         double particleHeight = 0.36 - particleProgress * 0.4;
         double particleFade = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(particleProgress * 6.0) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((1.0 - particleProgress) * 6.0);
         double particleCenterHeight = particleHeight;
         double[] particlePosition = HatMeshPrimitives.pointOnRing(particleRadius, particleAngle, particleCenterHeight);
         double particleThickness = 0.01;
         int particleColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.9), 0.85 * particleFade);
         HatMeshPrimitives.drawBead(context, particlePosition, particleThickness, particleColor);
      }

      context.popTransform();
   }

   private static double wrapUnitInterval(double phase) {
      return phase - Math.floor(phase);
   }

   private static double spikeGlowPulseStrength(double time, double phaseOffset, double cycleOffset) {
      double wrappedDistance = wrapUnitInterval(time - phaseOffset * 0.16 - cycleOffset + 0.5) - 0.5;
      return Math.exp(-(wrappedDistance / 0.07) * (wrappedDistance / 0.07));
   }

   private static void renderFacetedSpike(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context,
      double[] spikeBase,
      double[] spikeDirection,
      double spikeLength,
      double spikeRadius,
      int highlightColor,
      int accentColor,
      double spikePhase,
      double animationTime,
      int spikeIndex
   ) {
      double[] spikeAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(spikeDirection);
      double[] referenceAxis;
      if (Math.abs(spikeAxis[1]) < 0.9) {
         referenceAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 1.0, 0.0);
      } else {
         referenceAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(1.0, 0.0, 0.0);
      }

      double[] radialAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(spikeAxis, referenceAxis));
      double[] tangentAxis = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(spikeAxis, radialAxis);
      double facetRotation = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(spikeIndex * 13 + 2) * (Math.PI * 2) / 6.0;
      double[] innerTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(spikeBase, spikeAxis[0] * spikeLength * 0.62, spikeAxis[1] * spikeLength * 0.62, spikeAxis[2] * spikeLength * 0.62);
      double[] spikeTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(spikeBase, spikeAxis[0] * spikeLength, spikeAxis[1] * spikeLength, spikeAxis[2] * spikeLength);
      double innerRadius = spikeRadius * 0.96;

      for (int facetIndex = 0; facetIndex < 6; facetIndex++) {
         double facetStartAngle = facetRotation + facetIndex * (Math.PI * 2) / 6.0;
         double facetEndAngle = facetRotation + (facetIndex + 1) * (Math.PI * 2) / 6.0;
         double facetMidAngle = (facetStartAngle + facetEndAngle) * 0.5;
         double[] outerStart = pointOnSpikeRing(spikeBase, radialAxis, tangentAxis, spikeRadius, facetStartAngle);
         double[] outerEnd = pointOnSpikeRing(spikeBase, radialAxis, tangentAxis, spikeRadius, facetEndAngle);
         double[] innerStart = pointOnSpikeRing(innerTip, radialAxis, tangentAxis, innerRadius, facetStartAngle);
         double[] innerEnd = pointOnSpikeRing(innerTip, radialAxis, tangentAxis, innerRadius, facetEndAngle);
         double[] facetNormal = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, 0.0),
            radialAxis[0] * Math.cos(facetMidAngle) + tangentAxis[0] * Math.sin(facetMidAngle),
            radialAxis[1] * Math.cos(facetMidAngle) + tangentAxis[1] * Math.sin(facetMidAngle),
            radialAxis[2] * Math.cos(facetMidAngle) + tangentAxis[2] * Math.sin(facetMidAngle)
         );
         double[] facetCenter = new double[3];
         double centerX = (outerStart[0] + innerEnd[0]) / 2.0;
         facetCenter[0] = centerX;
         double centerY = (outerStart[1] + innerEnd[1]) / 2.0;
         facetCenter[1] = centerY;
         double centerZ = (outerStart[2] + innerEnd[2]) / 2.0;
         facetCenter[2] = centerZ;
         double baseBrightness = 0.55;
         double directionalBrightnessScale = 0.6;
         double[] facetLightDirection = facetNormal;
         double directionalBrightness = context.getCameraAlignment(facetCenter, facetLightDirection);
         double directionalBrightnessContribution = directionalBrightnessScale * directionalBrightness;
         double facetBrightness = baseBrightness + directionalBrightnessContribution;
         double glowStrength = spikeGlowPulseStrength(spikePhase + facetIndex * 0.012, animationTime, 0.0);
         int highlightFaceColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(highlightColor, facetBrightness), 0.3 * glowStrength);
         int accentFaceColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(accentColor, facetBrightness), 0.55 * glowStrength);
         double[] outerEndVertex = outerEnd;
         int highlightFirstColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(highlightFaceColor, 0.9);
         int highlightSecondColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(highlightFaceColor, 0.9);
         int accentFirstColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(accentFaceColor, 0.8);
         int accentSecondColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(accentFaceColor, 0.8);
         context.drawQuad(outerStart, outerEndVertex, innerEnd, innerStart, highlightFirstColor, highlightSecondColor, accentFirstColor, accentSecondColor);
         double[] undersideNormal = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(innerEnd, innerStart), need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(spikeTip, innerStart)
         );
         double[] undersideCenter = new double[3];
         double undersideCenterX = (innerStart[0] + innerEnd[0] + spikeTip[0]) / 3.0;
         undersideCenter[0] = undersideCenterX;
         double undersideCenterY = (innerStart[1] + innerEnd[1] + spikeTip[1]) / 3.0;
         undersideCenter[1] = undersideCenterY;
         double undersideCenterZ = (innerStart[2] + innerEnd[2] + spikeTip[2]) / 3.0;
         undersideCenter[2] = undersideCenterZ;
         double undersideBrightness = 0.55 + 0.65 * context.getCameraAlignment(undersideCenter, undersideNormal);
         double specularStrength = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.clampUnit(
            0.75 * spikeGlowPulseStrength(spikePhase + facetIndex * 0.012, animationTime, 0.0)
               + 0.5
                  * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((context.getCameraAlignment(undersideCenter, undersideNormal) - 0.7) / 0.3)
                  * (0.5 + 0.5 * Math.sin(animationTime * 2.7 + spikeIndex * 2.1 + facetIndex * 1.9))
         );
         int undersideColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(accentColor, undersideBrightness);
         double specularBaseStrength = 0.2;
         double specularHighlightScale = 0.65;
         double specularHighlightAmount = specularStrength;
         double specularHighlightContribution = specularHighlightScale * specularHighlightAmount;
         double specularMultiplier = specularBaseStrength + specularHighlightContribution;
         int shadedUndersideColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(undersideColor, specularMultiplier);
         context.drawTriangle(
            innerStart,
            innerEnd,
            spikeTip,
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(shadedUndersideColor, 0.78),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(shadedUndersideColor, 0.78),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(shadedUndersideColor, 0.5), 0.5)
         );
      }
   }

   private static double[] pointOnSpikeRing(double[] origin, double[] radialAxis, double[] tangentAxis, double radius, double angle) {
      double radialOffset = Math.cos(angle) * radius;
      double tangentOffset = Math.sin(angle) * radius;
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
         origin[0] + radialAxis[0] * radialOffset + tangentAxis[0] * tangentOffset, origin[1] + radialAxis[1] * radialOffset + tangentAxis[1] * tangentOffset, origin[2] + radialAxis[2] * radialOffset + tangentAxis[2] * tangentOffset
      );
   }

   static {
      double[] spikeLengths = new double[6];
      double longestSpikeLength = 0.3;
      spikeLengths[0] = longestSpikeLength;
      double shortSpikeLength = 0.2;
      spikeLengths[1] = shortSpikeLength;
      double mediumSpikeLength = 0.26;
      spikeLengths[2] = mediumSpikeLength;
      double shortestSpikeLength = 0.17;
      spikeLengths[3] = shortestSpikeLength;
      double mediumSpikeLengthAgain = 0.26;
      spikeLengths[4] = mediumSpikeLengthAgain;
      double shortSpikeLengthAgain = 0.2;
      spikeLengths[5] = shortSpikeLengthAgain;
      SPIKE_LENGTHS = spikeLengths;
   }
}
