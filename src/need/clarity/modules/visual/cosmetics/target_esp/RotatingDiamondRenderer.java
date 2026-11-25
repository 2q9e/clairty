package need.clarity.modules.visual.cosmetics.target_esp;

public final class RotatingDiamondRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final int DIAMOND_FACE_COUNT = 6;
   private static final int FACE_COLOR_PALETTE_SIZE = 6;
   private final TargetEffectSettings effectSettings;

   public RotatingDiamondRenderer() {
      this(TargetEffectSettings.defaults());
   }

   public RotatingDiamondRenderer(TargetEffectSettings effectSettings) {
      this.effectSettings = effectSettings;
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
      double sizeScale = this.effectSettings.heightScale();
      double upperTipHeight = 0.16 * sizeScale;
      double diamondRadius = 0.3 * sizeScale;
      double lowerTipDepth = 0.4 * sizeScale;
      double verticalBob;
      if (context.animate) {
         verticalBob = 0.045 * sizeScale * Math.sin(animationTime * 2.1);
      } else {
         verticalBob = 0.0;
      }

      double targetBaseHeight = this.effectSettings.verticalExtent() + 0.12 * sizeScale + lowerTipDepth;
      double renderCenterY = targetBaseHeight + verticalBob + (1.0 - ageProgress) * 0.9 * sizeScale;
      double rotationAngle = (Math.PI * 2) * this.effectSettings.phase();
      context.pushTransform();
      context.translate(0.0, renderCenterY, 0.0);
      double tiltAngle;
      if (context.animate) {
         tiltAngle = 0.1 * Math.sin(animationTime * 1.4);
      } else {
         tiltAngle = 0.0;
      }

      context.rotateZ(tiltAngle);
      this.drawGroundShadow(context, lowerTipDepth, upperTipHeight, renderCenterY, ageProgress);
      context.pushTransform();
      context.rotateY(rotationAngle);
      this.drawDiamond(context, upperTipHeight, diamondRadius, lowerTipDepth, ageProgress);
      context.popTransform();
      context.pushTransform();
      context.rotateY(-rotationAngle * 1.7 + 0.5);
      this.drawSquareBipyramidAccent(context, upperTipHeight * 0.46, diamondRadius * 0.5, lowerTipDepth * 0.5, ageProgress);
      context.popTransform();
      this.drawOrbitingRibbons(context, animationTime, sizeScale, upperTipHeight, diamondRadius, lowerTipDepth, ageProgress);
      context.popTransform();
   }

   private static double[][] createRingVertices(double radius, double startAngle) {
      double[][] vertices = new double[DIAMOND_FACE_COUNT][];

      for (int vertexIndex = 0; vertexIndex < DIAMOND_FACE_COUNT; vertexIndex++) {
         double vertexAngle = startAngle + (Math.PI * 2) * vertexIndex / DIAMOND_FACE_COUNT;
         vertices[vertexIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(radius * Math.cos(vertexAngle), 0.0, radius * Math.sin(vertexAngle));
      }

      return vertices;
   }

   private void drawDiamond(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double radius, double upperTipHeight, double lowerTipDepth, double opacity) {
      double[][] ringVertices = createRingVertices(radius, 0.0);
      double[] upperApex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, upperTipHeight, 0.0);
      double[] lowerApex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, -lowerTipDepth, 0.0);
      int upperColor = context.primaryColor;
      int lowerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(context.secondaryColor, context.primaryColor, 0.3);

      for (int faceIndex = 0; faceIndex < DIAMOND_FACE_COUNT; faceIndex++) {
         int nextFaceIndex = (faceIndex + 1) % DIAMOND_FACE_COUNT;
         this.drawPyramidFace(context, ringVertices[faceIndex], ringVertices[nextFaceIndex], upperApex, upperColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(upperColor, 0.55), faceIndex, opacity, false);
         this.drawPyramidFace(context, ringVertices[nextFaceIndex], ringVertices[faceIndex], lowerApex, lowerColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(lowerColor, 0.5), faceIndex, opacity, true);
      }

      int upperEdgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.75), 0.92 * opacity);
      int lowerEdgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(lowerColor, 0.65), 0.85 * opacity);
      double edgeThickness = 0.0065 * this.effectSettings.heightScale();

      for (int edgeIndex = 0; edgeIndex < DIAMOND_FACE_COUNT; edgeIndex++) {
         int nextEdgeIndex = (edgeIndex + 1) % DIAMOND_FACE_COUNT;
         TargetEffectMath.drawPrismSegment(context, ringVertices[edgeIndex], upperApex, edgeThickness, upperEdgeColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(upperEdgeColor, 0.98 * opacity), false);
         TargetEffectMath.drawPrismSegment(context, ringVertices[edgeIndex], lowerApex, edgeThickness, lowerEdgeColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(lowerEdgeColor, 0.98 * opacity), false);
         TargetEffectMath.drawPrismSegment(context, ringVertices[edgeIndex], ringVertices[nextEdgeIndex], edgeThickness * 1.2, upperEdgeColor, upperEdgeColor, false);
      }
   }

   private void drawPyramidFace(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] pointA, double[] pointB, double[] apex, int baseColor, int sideColor, int faceIndex, double opacity, boolean isLowerFace
   ) {
      double[] faceCentroid = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
         (pointA[0] + pointB[0] + apex[0]) / 3.0, (pointA[1] + pointB[1] + apex[1]) / 3.0, (pointA[2] + pointB[2] + apex[2]) / 3.0
      );
      double[] faceNormal = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(pointB, pointA), need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(apex, pointA)
      );
      double[] centroidForLighting = faceCentroid;
      double faceLighting = Math.pow(context.getCameraAlignment(centroidForLighting, faceNormal), 6.0);
      double baseBrightness = 0.68;
      double paletteRange = 0.3;
      int faceColorIndex = faceIndex * (FACE_COLOR_PALETTE_SIZE - 1);
      byte lowerFaceColorOffset;
      if (isLowerFace) {
         lowerFaceColorOffset = 2;
      } else {
         lowerFaceColorOffset = 0;
      }

      double paletteSlot = (faceColorIndex + lowerFaceColorOffset) % FACE_COLOR_PALETTE_SIZE;
      double paletteBrightnessOffset = paletteRange * paletteSlot / (FACE_COLOR_PALETTE_SIZE - 1);
      double faceBrightness = baseBrightness + paletteBrightnessOffset;
      int blendedBaseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(baseColor, sideColor, 0.15);
      double colorBrightness = faceBrightness;
      int shadedFaceColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(blendedBaseColor, colorBrightness), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(baseColor, 0.85), 0.55 * faceLighting
      );
      double faceOpacity = (0.7 + 0.22 * faceLighting) * opacity;
      int faceColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(shadedFaceColor, faceOpacity);
      int faceHighlightColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(shadedFaceColor, sideColor, 0.65), Math.min(1.0, faceOpacity + 0.12));
      context.drawTriangle(pointA, pointB, apex, faceColor, faceColor, faceHighlightColor);
   }

   private void drawSquareBipyramidAccent(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double baseRadius, double upperTipHeight, double lowerTipDepth, double opacity) {
      double[][] ringVertices = new double[4][];

      for (int cornerIndex = 0; cornerIndex < 4; cornerIndex++) {
         double cornerAngle = (Math.PI * 2) * cornerIndex / 4.0;
         ringVertices[cornerIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(baseRadius * Math.cos(cornerAngle), 0.0, baseRadius * Math.sin(cornerAngle));
      }

      double[] upperApex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, upperTipHeight, 0.0);
      double[] lowerApex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, -lowerTipDepth, 0.0);
      int upperColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.85), 0.95 * opacity);
      int lowerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.secondaryColor, 0.75), 0.9 * opacity);

      for (int faceIndex = 0; faceIndex < 4; faceIndex++) {
         int nextFaceIndex = faceIndex + 1 & 3;
         double baseBrightness = 0.75;
         double brightnessRange = 0.25;
         double parityBrightness;
         if ((faceIndex & 1) == 0) {
            parityBrightness = 1.0;
         } else {
            parityBrightness = 0.6;
         }

         double brightnessOffset = brightnessRange * parityBrightness;
         double faceBrightness = baseBrightness + brightnessOffset;
         context.drawTriangle(
            ringVertices[faceIndex],
            ringVertices[nextFaceIndex],
            upperApex,
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(upperColor, faceBrightness),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(upperColor, faceBrightness),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(upperColor, 0.4)
         );
         context.drawTriangle(
            ringVertices[nextFaceIndex],
            ringVertices[faceIndex],
            lowerApex,
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(lowerColor, faceBrightness),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(lowerColor, faceBrightness),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(lowerColor, 0.4)
         );
      }
   }

   private void drawGroundShadow(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double lowerTipDepth, double upperTipHeight, double renderCenterY, double ageProgress) {
      double shadowUpperY = -lowerTipDepth;
      double shadowLowerY = -(renderCenterY - this.effectSettings.verticalExtent()) + 0.02;
      if (!(shadowLowerY > shadowUpperY - 0.05)) {
         int shadowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.4), 0.3 * ageProgress);
         int shadowAccentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(context.secondaryColor, 0.0);
         double shadowInnerHalfWidth = upperTipHeight * 0.1;
         double shadowOuterHalfWidth = upperTipHeight * 0.95;
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-shadowInnerHalfWidth, shadowUpperY, 0.0),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(shadowInnerHalfWidth, shadowUpperY, 0.0),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(shadowOuterHalfWidth, shadowLowerY, 0.0),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-shadowOuterHalfWidth, shadowLowerY, 0.0),
            shadowColor,
            shadowColor,
            shadowAccentColor,
            shadowAccentColor
         );
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, shadowUpperY, -shadowInnerHalfWidth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, shadowUpperY, shadowInnerHalfWidth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, shadowLowerY, shadowOuterHalfWidth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, shadowLowerY, -shadowOuterHalfWidth),
            shadowColor,
            shadowColor,
            shadowAccentColor,
            shadowAccentColor
         );
      }
   }

   private void drawOrbitingRibbons(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double animationTime, double sizeScale, double upperTipHeight, double diamondRadius, double lowerTipDepth, double ageProgress) {
      for (int ribbonIndex = 0; ribbonIndex < 4; ribbonIndex++) {
         double fullRotation = Math.PI * 2;
         double baseRotationFraction = ribbonIndex / 4.0;
         double rotationSpeedFactor = 0.11;
         double animationPhase;
         if (context.animate) {
            animationPhase = animationTime;
         } else {
            animationPhase = 0.0;
         }

         double phaseOffset = rotationSpeedFactor * animationPhase * this.effectSettings.directionSign();
         double rotatedFraction = baseRotationFraction + phaseOffset;
         double ribbonAngle = fullRotation * rotatedFraction + ribbonIndex * 0.7;
         double ribbonRadius = upperTipHeight * 2.15;
         double verticalDirection;
         if (ribbonIndex % 2 == 0) {
            verticalDirection = 0.55;
         } else {
            verticalDirection = -0.45;
         }

         double edgeHeight;
         if (ribbonIndex % 2 == 0) {
            edgeHeight = diamondRadius;
         } else {
            edgeHeight = lowerTipDepth;
         }

         double baseVerticalOffset = verticalDirection * edgeHeight;
         double verticalBob;
         if (context.animate) {
            verticalBob = 0.05 * sizeScale * Math.sin(animationTime * 1.7 + ribbonIndex * 1.9);
         } else {
            verticalBob = 0.0;
         }

         double ribbonY = baseVerticalOffset + verticalBob;
         double ribbonHalfWidth = 0.032 * sizeScale * (0.7 + 0.5 * TargetEffectMath.animatedPulse(context, 3.1, ribbonIndex * 1.7));
         double ribbonX = ribbonRadius * Math.cos(ribbonAngle);
         double ribbonZ = ribbonRadius * Math.sin(ribbonAngle);
         int ribbonBaseColor;
         if (ribbonIndex % 2 == 0) {
            ribbonBaseColor = context.primaryColor;
         } else {
            ribbonBaseColor = context.secondaryColor;
         }

         double ribbonBrightness = 0.7;
         int ribbonColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(ribbonBaseColor, ribbonBrightness), (0.55 + 0.4 * TargetEffectMath.animatedPulse(context, 3.1, ribbonIndex * 1.7)) * ageProgress
         );
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(ribbonX - ribbonHalfWidth, ribbonY, ribbonZ),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(ribbonX, ribbonY + ribbonHalfWidth * 1.5, ribbonZ),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(ribbonX + ribbonHalfWidth, ribbonY, ribbonZ),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(ribbonX, ribbonY - ribbonHalfWidth * 1.5, ribbonZ),
            ribbonColor
         );
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(ribbonX, ribbonY, ribbonZ - ribbonHalfWidth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(ribbonX, ribbonY + ribbonHalfWidth * 1.5, ribbonZ),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(ribbonX, ribbonY, ribbonZ + ribbonHalfWidth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(ribbonX, ribbonY - ribbonHalfWidth * 1.5, ribbonZ),
            ribbonColor
         );
      }
   }
}
