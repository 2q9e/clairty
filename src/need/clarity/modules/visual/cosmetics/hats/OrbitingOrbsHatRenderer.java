package need.clarity.modules.visual.cosmetics.hats;

public final class OrbitingOrbsHatRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int ORBIT_COUNT = 5;
   static final double ORBIT_RADIUS = 0.33;
   static final double ORBIT_CENTER_HEIGHT = 0.3;
   static final double BASE_ORB_RADIUS = 0.04;
   static final int ORBIT_PATH_SEGMENT_COUNT = 8;
   static final double ORBIT_SWEEP_ANGLE = 0.85;
   static final double ORBIT_SPEED_MULTIPLIER = 2.5;
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public OrbitingOrbsHatRenderer() {
      this(HatRenderSettings.defaults());
   }

   public OrbitingOrbsHatRenderer(HatRenderSettings renderSettings) {
      this.settings = renderSettings;
   }

   private static double orbVerticalBobOffset(int orbitIndex, double animationTime) {
      return 0.045 * Math.sin(animationTime * 1.7 + orbitIndex * 1.26);
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double animationTime;
      if (renderContext.animate) {
         animationTime = renderContext.animationTime;
      } else {
         animationTime = 0.0;
      }

      double elapsedTime = animationTime;
      double verticalBob;
      if (this.settings.bob() && renderContext.animate) {
         verticalBob = Math.sin(animationTime * 1.8) * 0.014;
      } else {
         verticalBob = 0.0;
      }

      double orbitAngularSpeed = (Math.PI * 2) * this.settings.spin() * 2.5;
      double orbitDirectionSign;
      if (this.settings.spin() < 0.0) {
         orbitDirectionSign = -1.0;
      } else {
         orbitDirectionSign = 1.0;
      }

      double directionSign = orbitDirectionSign;
      int primaryColor = renderContext.primaryColor;
      int secondaryColor = renderContext.secondaryColor;
      renderContext.pushTransform();
      renderContext.translate(0.0, 0.3 + verticalBob, 0.0);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler haloColorSampler = (angleProgress, widthProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, secondaryColor, 1.0 - Math.abs(2.0 * angleProgress - 1.0)), 0.2 * (1.0 - Math.abs(2.0 * widthProgress - 1.0))
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(renderContext, 0.0, 0.322, 0.338, 36, haloColorSampler);

      for (int orbitIndex = 0; orbitIndex < 5; orbitIndex++) {
         int orbitColor;
         if (orbitIndex % 2 == 0) {
            orbitColor = primaryColor;
         } else {
            orbitColor = secondaryColor;
         }

         int firstOrbColor = orbitColor;
         int alternateOrbColor;
         if (orbitIndex % 2 == 0) {
            alternateOrbColor = secondaryColor;
         } else {
            alternateOrbColor = primaryColor;
         }

         int secondOrbColor = alternateOrbColor;
         double baseOrbitAngle = orbitIndex * (Math.PI * 2) / 5.0;
         double animatedOrbitOffset;
         if (renderContext.animate) {
            animatedOrbitOffset = elapsedTime * orbitAngularSpeed;
         } else {
            animatedOrbitOffset = 0.0;
         }

         double orbitAngle = baseOrbitAngle + animatedOrbitOffset;
         double[][] orbitPath = new double[9][];

         for (int pathSampleIndex = 0; pathSampleIndex <= 8; pathSampleIndex++) {
            double pathProgress = pathSampleIndex / 8.0;
            double pathAngle = orbitAngle - directionSign * 0.85 * pathProgress;
            orbitPath[pathSampleIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.33 * Math.cos(pathAngle), orbVerticalBobOffset(orbitIndex, elapsedTime - 0.5 * pathProgress), 0.33 * Math.sin(pathAngle));
         }

         for (byte segmentIndex = 0; segmentIndex < 8; segmentIndex += 1) {
            byte capturedSegmentIndex = segmentIndex;
            double segmentStartRadius = 0.022000000000000002 * (1.0 - segmentIndex / 8.0) + 0.003;
            double segmentEndRadius = 0.022000000000000002 * (1.0 - (segmentIndex + 1) / 8.0) + 0.003;
            need.clarity.modules.visual.cosmetics.CosmeticColorSampler segmentColorSampler = (angleProgress, widthProgress) -> {
               double segmentProgress = (capturedSegmentIndex + widthProgress) / 8.0;
               return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(firstOrbColor, secondOrbColor, segmentProgress), 0.25),
                  0.75 * Math.pow(1.0 - segmentProgress, 1.4)
               );
            };
            double[] segmentStartPoint = orbitPath[segmentIndex];
            double[] segmentEndPoint = orbitPath[segmentIndex + 1];
            double capturedSegmentStartRadius = segmentStartRadius;
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTaperedTube(renderContext, segmentStartPoint, segmentEndPoint, capturedSegmentStartRadius, segmentEndRadius, 4, segmentColorSampler, false);
         }

         double[] firstOrbitPoint = orbitPath[0];
         double baseOrbRadius = 0.04;
         double orbPulseScale;
         if (renderContext.animate) {
            orbPulseScale = 1.0 + 0.1 * Math.sin(elapsedTime * 3.0 + orbitIndex * 1.3);
         } else {
            orbPulseScale = 1.0;
         }

         double orbRadius = baseOrbRadius * orbPulseScale;
         int orbColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(firstOrbColor, 0.35);
         double orbX = firstOrbitPoint[0];
         double orbY = firstOrbitPoint[1];
         double orbZ = firstOrbitPoint[2];
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler orbColorSampler = (angleProgress, widthProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(orbColor, 0.35), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(orbColor, 0.65), widthProgress
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(renderContext, orbX, orbY, orbZ, orbRadius, 8, 4, orbColorSampler);
         double haloX = firstOrbitPoint[0];
         double haloY = firstOrbitPoint[1];
         double haloZ = firstOrbitPoint[2];
         double haloRadius = orbRadius * 2.0;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler orbHaloSampler = (angleProgress, widthProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(firstOrbColor, 0.3), 0.2
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(renderContext, haloX, haloY, haloZ, haloRadius, 8, 4, orbHaloSampler);
      }

      renderContext.popTransform();
   }
}
