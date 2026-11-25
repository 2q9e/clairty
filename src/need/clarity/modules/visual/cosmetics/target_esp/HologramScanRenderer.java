package need.clarity.modules.visual.cosmetics.target_esp;

public final class HologramScanRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double SCAN_CYCLE_SCALE = 0.6;
   private final TargetEffectSettings effectSettings;

   public HologramScanRenderer() {
      this(TargetEffectSettings.defaults());
   }

   public HologramScanRenderer(TargetEffectSettings effectSettings) {
      this.effectSettings = effectSettings;
   }

   static double calculateScanProgress(double progress) {
      double scanProgress = TargetEffectMath.wrapUnitInterval(progress * SCAN_CYCLE_SCALE);
      double unitValue = 1.0;
      double doubleCycle = 2.0;
      double wavePhase = scanProgress;
      double triangleWave = Math.abs(doubleCycle * wavePhase - 1.0);
      double easedWave = unitValue - triangleWave;
      return 0.5 - 0.5 * Math.cos(Math.PI * easedWave);
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double animationTime;
      if (context.animate) {
         animationTime = context.animationTime;
      } else {
         animationTime = 0.0;
      }

      double ageProgress = this.effectSettings.ageProgress();
      double heightScale = this.effectSettings.heightScale();
      double cameraScale;
      if (context.getRenderScale() > 1.0E-6) {
         cameraScale = context.getRenderScale();
      } else {
         cameraScale = 1.0;
      }

      double halfHeight = this.effectSettings.verticalExtent();
      double effectHeight = 2.0 * halfHeight;
      double horizontalRadius = this.effectSettings.horizontalExtent() * (0.55 + 0.45 * ageProgress);
      double opacity = 0.3 + 0.7 * ageProgress;
      if (context.animate) {
         opacity *= 0.94 + 0.06 * Math.sin(animationTime * 31.0);
         if (TargetEffectMath.wrapUnitInterval(animationTime * 0.29 + 0.13) < 0.025) {
            opacity *= 0.55;
         }
      }

      double scanProgress = calculateScanProgress(this.effectSettings.phase());
      double directionSign = -halfHeight;
      double scanOffset = effectHeight * scanProgress;
      double scanHeight = directionSign + scanOffset;
      double phaseDirection;
      if (TargetEffectMath.wrapUnitInterval(this.effectSettings.phase() * SCAN_CYCLE_SCALE) < 0.5) {
         phaseDirection = 1.0;
      } else {
         phaseDirection = -1.0;
      }

      double speed = this.effectSettings.directionSign();
      double directedSpeed = phaseDirection * speed;
      int accentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.secondaryColor, 0.55);
      double[] cameraPosition = context.getCameraPositionInLocalSpace();
      double footprintMargin = 0.006;
      double footprintRadius = horizontalRadius + footprintMargin;
      double[][] cornerDefinitions = new double[4][];
      double[] firstCorner = new double[]{footprintRadius, footprintRadius};
      cornerDefinitions[0] = firstCorner;
      double[] secondCorner = new double[2];
      double secondCornerX = -footprintRadius;
      secondCorner[0] = secondCornerX;
      secondCorner[1] = footprintRadius;
      cornerDefinitions[1] = secondCorner;
      double[] thirdCorner = new double[2];
      double thirdCornerX = -footprintRadius;
      thirdCorner[0] = thirdCornerX;
      double thirdCornerZ = -footprintRadius;
      thirdCorner[1] = thirdCornerZ;
      cornerDefinitions[2] = thirdCorner;
      double[] fourthCorner = new double[]{footprintRadius, 0.0};
      double fourthCornerZ = -footprintRadius;
      fourthCorner[1] = fourthCornerZ;
      cornerDefinitions[3] = fourthCorner;
      double[][] footprintCorners = cornerDefinitions;
      double wallHalfHeight = 0.02 * heightScale;
      double wallTopOffset = 0.085 * heightScale;
      double scanTravel = 0.3 * effectHeight;
      double scanDirection = -directedSpeed;

      for (int cornerIndex = 0; cornerIndex < 4; cornerIndex++) {
         double[] currentCorner = footprintCorners[cornerIndex];
         double[] nextCorner = footprintCorners[cornerIndex + 1 & 3];
         double cameraFade = TargetEffectMath.cameraVisibility(cameraPosition, (currentCorner[0] + nextCorner[0]) * 0.5, scanHeight, (currentCorner[1] + nextCorner[1]) * 0.5, cameraScale);
         int faceColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.5), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(accentColor, 0.35), 0.8
            ),
            0.95 * opacity * cameraFade
         );
         double[] lowerCurrentCorner = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(currentCorner[0], scanHeight - wallHalfHeight, currentCorner[1]);
         double[] lowerNextCorner = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(nextCorner[0], scanHeight - wallHalfHeight, nextCorner[1]);
         double[] upperNextCorner = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(nextCorner[0], scanHeight + wallHalfHeight, nextCorner[1]);
         double[] upperCurrentCorner = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(currentCorner[0], scanHeight + wallHalfHeight, currentCorner[1]);
         context.drawQuad(lowerCurrentCorner, lowerNextCorner, upperNextCorner, upperCurrentCorner, faceColor);
         int transparentAccent = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(accentColor, 0.0);
         int bandColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(accentColor, 0.45 * opacity * cameraFade);
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(currentCorner[0], scanHeight + wallHalfHeight, currentCorner[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(nextCorner[0], scanHeight + wallHalfHeight, nextCorner[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(nextCorner[0], scanHeight + wallTopOffset, nextCorner[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(currentCorner[0], scanHeight + wallTopOffset, currentCorner[1]),
            bandColor,
            bandColor,
            transparentAccent,
            transparentAccent
         );
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(currentCorner[0], scanHeight - wallHalfHeight, currentCorner[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(nextCorner[0], scanHeight - wallHalfHeight, nextCorner[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(nextCorner[0], scanHeight - wallTopOffset, nextCorner[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(currentCorner[0], scanHeight - wallTopOffset, currentCorner[1]),
            bandColor,
            bandColor,
            transparentAccent,
            transparentAccent
         );
         double scanPlaneHeight = clampHeight(scanHeight + scanDirection * scanTravel, halfHeight);
         double innerBandHeight = scanHeight + scanDirection * wallHalfHeight;
         if (Math.abs(scanPlaneHeight - innerBandHeight) > 1.0E-4) {
            double scanCoverageRatio = Math.min(1.0, Math.abs(scanPlaneHeight - innerBandHeight) / scanTravel);
            int outerBandColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(accentColor, 0.26 * opacity * cameraFade);
            double bandOpacity = 0.26;
            double fullOpacity = 1.0;
            double remainingOpacity = fullOpacity - scanCoverageRatio;
            double innerBandOpacity = bandOpacity * remainingOpacity * opacity * cameraFade;
            int innerBandColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(accentColor, innerBandOpacity);
            context.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(currentCorner[0], innerBandHeight, currentCorner[1]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(nextCorner[0], innerBandHeight, nextCorner[1]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(nextCorner[0], scanPlaneHeight, nextCorner[1]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(currentCorner[0], scanPlaneHeight, currentCorner[1]),
               outerBandColor,
               outerBandColor,
               innerBandColor,
               innerBandColor
            );
         }
      }

      int centerFillColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(accentColor, 0.05 * opacity);
      int centerHighlightColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(accentColor, 0.17 * opacity);
      double[] scanCenter = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, scanHeight, 0.0);

      for (byte cornerIndex = 0; cornerIndex < 4; cornerIndex += 1) {
         double[] currentCorner = footprintCorners[cornerIndex];
         double[] nextCorner = footprintCorners[cornerIndex + 1 & 3];
         context.drawTriangle(
            scanCenter,
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(currentCorner[0], scanHeight, currentCorner[1]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(nextCorner[0], scanHeight, nextCorner[1]),
            centerFillColor,
            centerHighlightColor,
            centerHighlightColor
         );
      }

      int gridLineColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(accentColor, 0.2), 0.34 * opacity);
      double gridLineHalfWidth = 0.006 * heightScale;

      for (byte gridLineIndex = 0; gridLineIndex < 5; gridLineIndex += 1) {
         double gridLinePosition = -horizontalRadius + 2.0 * horizontalRadius * gridLineIndex / 4.0;
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(gridLinePosition - gridLineHalfWidth, scanHeight, -horizontalRadius),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(gridLinePosition + gridLineHalfWidth, scanHeight, -horizontalRadius),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(gridLinePosition + gridLineHalfWidth, scanHeight, horizontalRadius),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(gridLinePosition - gridLineHalfWidth, scanHeight, horizontalRadius),
            gridLineColor
         );
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-horizontalRadius, scanHeight, gridLinePosition - gridLineHalfWidth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(horizontalRadius, scanHeight, gridLinePosition - gridLineHalfWidth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(horizontalRadius, scanHeight, gridLinePosition + gridLineHalfWidth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-horizontalRadius, scanHeight, gridLinePosition + gridLineHalfWidth),
            gridLineColor
         );
      }

      double gridCellSize = 0.1 * heightScale;
      int cornerHighlightColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(accentColor, 0.3), 0.9 * opacity);

      for (int cornerIndex = 0; cornerIndex < 4; cornerIndex++) {
         double cornerXSign;
         if (footprintCorners[cornerIndex][0] > 0.0) {
            cornerXSign = 1.0;
         } else {
            cornerXSign = -1.0;
         }

         double cornerZSign;
         if (footprintCorners[cornerIndex][1] > 0.0) {
            cornerZSign = 1.0;
         } else {
            cornerZSign = -1.0;
         }

         double cornerX = cornerXSign * footprintRadius;
         double cornerZ = cornerZSign * footprintRadius;
         double cornerDepth = 0.012 * heightScale;
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(cornerX, scanHeight, cornerZ),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(cornerX + cornerXSign * gridCellSize, scanHeight, cornerZ),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(cornerX + cornerXSign * gridCellSize, scanHeight, cornerZ + cornerZSign * cornerDepth * 2.0),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(cornerX, scanHeight, cornerZ + cornerZSign * cornerDepth * 2.0),
            cornerHighlightColor
         );
      }
   }

   private static double clampHeight(double height, double heightLimit) {
      double clampedHeight;
      if (height < -heightLimit) {
         clampedHeight = -heightLimit;
      } else if (height > heightLimit) {
         clampedHeight = heightLimit;
      } else {
         clampedHeight = height;
      }

      return clampedHeight;
   }
}
