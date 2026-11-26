package need.clarity.modules.visual.cosmetics.hats;

public final class SpikedCrownRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double CROWN_BASE_RADIUS = 0.262;
   static final double CROWN_TOP_RADIUS = 0.288;
   static final double CROWN_TOP_HEIGHT = 0.095;
   static final double HELMET_VERTICAL_OFFSET = 0.06;
   static final int CROWN_FRUSTUM_SEGMENT_COUNT = 24;
   static final int SPIKE_COUNT = 9;
   static final double[] SPIKE_HEIGHTS;
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public SpikedCrownRenderer() {
      this(HatRenderSettings.defaults());
   }

   public SpikedCrownRenderer(HatRenderSettings renderSettings) {
      this.settings = renderSettings;
   }

   private static double crownRadiusAtHeight(double height) {
      return 0.262 + 0.025999999999999968 * height / 0.095;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double animationTime;
      if (context.animate) {
         animationTime = context.animationTime;
      } else {
         animationTime = 0.0;
      }

      double frameTime = animationTime;
      int primaryColor = context.primaryColor;
      int secondaryColor = context.secondaryColor;
      int primaryHighlight = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.22);
      int primaryShade = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.5);
      context.pushTransform();
      double translateX = 0.0;
      double translateY;
      if (this.settings.helmet()) {
         translateY = 0.06;
      } else {
         translateY = 0.0;
      }

      double translateZ = 0.0;
      context.translate(translateX, translateY, translateZ);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler highlightBandColorSampler = (position, shade) -> HatMeshPrimitives.waveHighlightColor(primaryHighlight, position, 0.25 + 0.6 * shade, frameTime, 0.1);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(context, 0.0, 0.095, 0.262, 0.288, 24, highlightBandColorSampler, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler crownColorSampler = (position, shade) -> HatMeshPrimitives.waveHighlightColor(primaryColor, position, 0.7 + 0.3 * shade, frameTime, 0.1);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(context, 0.0, 0.018, 0.266, crownRadiusAtHeight(0.018) + 0.004, 24, crownColorSampler, false, false);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawFrustum(context, 0.077, 0.095, crownRadiusAtHeight(0.077) + 0.004, 0.292, 24, crownColorSampler, false, false);

      for (int spikeIndex = 0; spikeIndex < 18; spikeIndex++) {
         double spikeAngle = spikeIndex * (Math.PI * 2) / 18.0;
         if (!isNearOrnamentAngle(spikeAngle)) {
            double spikeBaseRadius = 0.048;
            double spikeRingRadius = crownRadiusAtHeight(spikeBaseRadius) + 0.002;
            double[] spikeBase = HatMeshPrimitives.pointOnRing(spikeRingRadius, spikeAngle, spikeBaseRadius);
            double[] spikeEnd = HatMeshPrimitives.pointOnRing(spikeRingRadius + 0.012, spikeAngle, spikeBaseRadius);
            double spikeProgress = spikeIndex / 18.0;
            double[] spikeEndPoint = spikeEnd;
            double spikeRadius = 0.0105;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler spikeColorSampler = (unusedPosition, shade) -> HatMeshPrimitives.waveHighlightColor(primaryColor, spikeProgress, 0.55 + 0.4 * shade, frameTime, 0.1);
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(context, spikeBase, spikeEndPoint, spikeRadius, 4, spikeColorSampler);
         }
      }

      double[] primaryOrnamentAngles = new double[3];
      double centerAngle = Math.PI / 2;
      primaryOrnamentAngles[0] = centerAngle;
      double firstOrnamentAngle = (Math.PI / 2) + Math.toRadians(40.0);
      primaryOrnamentAngles[1] = firstOrnamentAngle;
      double secondOrnamentAngle = (Math.PI / 2) - Math.toRadians(40.0);
      primaryOrnamentAngles[2] = secondOrnamentAngle;
      double[] ornamentAngles = primaryOrnamentAngles;

      for (int ornamentIndex = 0; ornamentIndex < 3; ornamentIndex++) {
         boolean primaryOrnament;
         if (ornamentIndex == 0) {
            primaryOrnament = true;
         } else {
            primaryOrnament = false;
         }

         double ornamentRadius;
         if (primaryOrnament) {
            ornamentRadius = 0.038;
         } else {
            ornamentRadius = 0.024;
         }

         HatMeshPrimitives.pushRadialTransform(context, crownRadiusAtHeight(0.048) + 0.002, ornamentAngles[ornamentIndex], 0.048);
         double ornamentWidth = ornamentRadius * 0.98;
         double ornamentDepth = ornamentRadius * 1.34;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler ornamentColorSampler = (position, shade) -> HatMeshPrimitives.waveHighlightColor(primaryColor, position, 0.85, frameTime, 0.1);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, 0.004, ornamentWidth, ornamentDepth, 8, ornamentColorSampler);
         double ornamentHeight;
         if (primaryOrnament) {
            ornamentHeight = 0.026;
         } else {
            ornamentHeight = 0.017;
         }

         double ornamentTipRadius;
         if (primaryOrnament) {
            ornamentTipRadius = 0.012;
         } else {
            ornamentTipRadius = 0.008;
         }

         double ornamentRotation = ornamentIndex * 2.3;
         HatMeshPrimitives.drawDoubleCone(context, ornamentRadius, ornamentHeight, ornamentTipRadius, 6, secondaryColor, primaryShade, ornamentRotation);
         double ornamentCenterX = 0.0;
         double ornamentCenterY;
         if (primaryOrnament) {
            ornamentCenterY = 0.026;
         } else {
            ornamentCenterY = 0.017;
         }

         double ornamentCenterZ = 0.0;
         double[] ornamentCenter = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(ornamentCenterX, ornamentCenterY, ornamentCenterZ);
         double ornamentSize;
         if (primaryOrnament) {
            ornamentSize = 0.07;
         } else {
            ornamentSize = 0.05;
         }

         int ornamentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.6);
         double ornamentMotion = HatMeshPrimitives.animationPulse(context, 3.1, ornamentIndex * 0.31);
         HatMeshPrimitives.drawBillboardSpike(context, ornamentCenter, ornamentSize, ornamentColor, ornamentMotion);
         context.popTransform();
      }

      for (byte spikeTipIndex = 0; spikeTipIndex < 9; spikeTipIndex += 1) {
         double spikeTipAngle = (Math.PI / 2) + spikeTipIndex * (Math.PI * 2) / 9.0;
         double spikeHeight = SPIKE_HEIGHTS[spikeTipIndex];
         double spikePulse = 0.5 + 0.5 * Math.sin(frameTime * 2.4 + spikeTipIndex * 0.8);
         double baseIntensity = 0.15;
         double pulseAmplitude = 0.3;
         double pulseValue = spikePulse;
         double animatedIntensity = pulseAmplitude * pulseValue;
         double spikeIntensity = baseIntensity + animatedIntensity;
         int spikeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, spikeIntensity);
         double[] spikeBasePoint = HatMeshPrimitives.pointOnRing(0.27799999999999997, spikeTipAngle, 0.089);
         double spikeLength = 0.03 + 0.04 * spikeHeight;
         double[] spikeTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(spikeBasePoint, spikeLength * Math.cos(spikeTipAngle), spikeHeight, spikeLength * Math.sin(spikeTipAngle));
         double spikeThickness = 0.026 + 0.05 * spikeHeight;
         byte spikeSectionIndex = spikeTipIndex;
         int spikeSectionColor = spikeColor;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler spikeBodyColorSampler = (unusedPosition, shade) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            HatMeshPrimitives.waveHighlightColor(primaryColor, spikeSectionIndex / 9.0, 0.35 + 0.4 * (1.0 - shade), frameTime, 0.1), spikeSectionColor, need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((shade - 0.55) / 0.45)
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(context, spikeBasePoint, spikeTip, spikeThickness, 4, spikeBodyColorSampler);
         if (spikeHeight > 0.2) {
            HatMeshPrimitives.drawBillboardSpike(
               context,
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(spikeTip, 0.0, 0.008, 0.0),
               0.07,
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.7),
               HatMeshPrimitives.animationPulse(context, 3.7, spikeTipIndex * 0.19)
            );
         }
      }

      for (byte crownPointIndex = 0; crownPointIndex < 9; crownPointIndex += 1) {
         double crownPointAngle = (Math.PI / 2) + (crownPointIndex + 0.5) * (Math.PI * 2) / 9.0;
         double[] crownPointBase = HatMeshPrimitives.pointOnRing(0.27999999999999997, crownPointAngle, 0.089);
         double[] crownPointTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(crownPointBase, 0.012 * Math.cos(crownPointAngle), 0.062, 0.012 * Math.sin(crownPointAngle));
         double crownPointRadius = 0.022;
         byte crownPointSectionIndex = crownPointIndex;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler crownPointColorSampler = (unusedPosition, shade) -> HatMeshPrimitives.waveHighlightColor(primaryColor, (crownPointSectionIndex + 0.5) / 9.0, 0.4 + 0.5 * (1.0 - shade), frameTime, 0.1);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(context, crownPointBase, crownPointTip, crownPointRadius, 4, crownPointColorSampler);
      }

      context.popTransform();
   }

   private static boolean isNearOrnamentAngle(double angle) {
      double exclusionAngle = Math.toRadians(12.0);
      double[] ornamentAngles = new double[3];
      double centerAngle = Math.PI / 2;
      ornamentAngles[0] = centerAngle;
      double firstOrnamentAngle = (Math.PI / 2) + Math.toRadians(40.0);
      ornamentAngles[1] = firstOrnamentAngle;
      double secondOrnamentAngle = (Math.PI / 2) - Math.toRadians(40.0);
      ornamentAngles[2] = secondOrnamentAngle;

      for (double ornamentAngle : ornamentAngles) {
         if (Math.abs(((angle - ornamentAngle) % (Math.PI * 2) + (Math.PI * 2) + Math.PI) % (Math.PI * 2) - Math.PI) < exclusionAngle) {
            return true;
         }
      }

      return false;
   }

   static {
      double[] spikeHeights = new double[9];
      double firstSpikeHeight = 0.27;
      spikeHeights[0] = firstSpikeHeight;
      double secondSpikeHeight = 0.17;
      spikeHeights[1] = secondSpikeHeight;
      double thirdSpikeHeight = 0.21;
      spikeHeights[2] = thirdSpikeHeight;
      double fourthSpikeHeight = 0.15;
      spikeHeights[3] = fourthSpikeHeight;
      double fifthSpikeHeight = 0.19;
      spikeHeights[4] = fifthSpikeHeight;
      double sixthSpikeHeight = 0.19;
      spikeHeights[5] = sixthSpikeHeight;
      double seventhSpikeHeight = 0.15;
      spikeHeights[6] = seventhSpikeHeight;
      double eighthSpikeHeight = 0.21;
      spikeHeights[7] = eighthSpikeHeight;
      double ninthSpikeHeight = 0.17;
      spikeHeights[8] = ninthSpikeHeight;
      SPIKE_HEIGHTS = spikeHeights;
   }
}
