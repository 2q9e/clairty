package need.clarity.modules.visual.cosmetics.aura;

public final class AuraSwordRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int DEFAULT_SWORD_COUNT = 12;
   private static final double SWORD_BLADE_HEIGHT = 0.58;
   private static final double BLADE_HALF_WIDTH = 0.042;
   private static final double BLADE_HALF_THICKNESS = 0.011;
   private static final double SWORD_VERTICAL_OFFSET = 0.21;
   private final AuraOrbitSettings settings;

   public AuraSwordRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraOrbitSettings.defaults());
   }

   public AuraSwordRenderer(AuraOrbitSettings orbitSettings) {
      this.settings = orbitSettings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      int orbitCount = this.settings.clampOrbitCount(12);
      int orbitDetailLevel = this.settings.qualityTierForCount(orbitCount);
      double animationTime;
      if (context.animate) {
         animationTime = context.animationTime;
      } else {
         animationTime = 0.0;
      }

      double renderTime = animationTime;
      double orbitRadius = this.settings.radius();
      double orbitDirection = this.settings.rotationDirectionSign();
      double swordScale = Math.max(0.7, Math.min(1.0, (Math.PI * 2) * orbitRadius / orbitCount / 0.75));

      for (int orbitIndex = 0; orbitIndex < orbitCount; orbitIndex++) {
         double orbitAngle = this.settings.angleForIndex(orbitIndex, orbitCount);
         double verticalOscillation = 0.05 * Math.sin(renderTime * 1.6 + orbitIndex * 1.1);
         double swordWobbleAngle = 0.12 * Math.sin(renderTime * 1.7 + orbitIndex * 2.3);
         this.drawSwordOrbitTrail(context, orbitAngle, verticalOscillation, orbitRadius, orbitDirection, orbitDetailLevel, orbitIndex);
         context.pushTransform();
         context.translate(orbitRadius * Math.sin(orbitAngle), verticalOscillation, orbitRadius * Math.cos(orbitAngle));
         context.rotateY(orbitAngle);
         context.rotateZ(-orbitDirection * Math.PI / 2.0 + swordWobbleAngle);
         context.scaleTransform(swordScale);
         context.translate(0.0, -0.21, 0.0);
         context.rotateY(0.8);
         double cameraFade = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibilityAtOrigin(context);
         if (cameraFade > 0.02) {
            drawSwordModel(context, cameraFade, need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.animationPulse(context, 2.6, orbitIndex * 1.4));
         }

         context.popTransform();
      }
   }

   private void drawSwordOrbitTrail(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double orbitAngle, double verticalOffset, double orbitRadius, double orbitDirection, int orbitDetailLevel, int orbitIndex) {
      byte segmentCount;
      if (orbitDetailLevel == 2) {
         segmentCount = 4;
      } else if (orbitDetailLevel == 1) {
         segmentCount = 3;
      } else {
         segmentCount = 3;
      }

      byte pointCount = segmentCount;
      double minimumOrbitRadius = Math.max(orbitRadius, 0.3);
      double directedTrailLength = orbitDirection * 0.24;
      double radiusForSpacing = minimumOrbitRadius;
      double segmentAngleStep = directedTrailLength / radiusForSpacing;
      double startingAngle = orbitAngle - segmentAngleStep;
      double trailArcFraction = 0.6;
      double[][] trailPoints = new double[segmentCount + 1][];

      for (int pointIndex = 0; pointIndex <= pointCount; pointIndex++) {
         double pointAngle = startingAngle - orbitDirection * trailArcFraction * pointIndex / pointCount;
         trailPoints[pointIndex] = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(orbitRadius * Math.sin(pointAngle), verticalOffset, orbitRadius * Math.cos(pointAngle));
      }

      int secondaryColor = context.secondaryColor;
      int primaryColor = context.primaryColor;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler trailColor = (unusedPosition, shadeProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, shadeProgress), 0.34 * Math.pow(1.0 - shadeProgress, 1.5)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVariableWidthRibbon(context, trailPoints, 0.08, 0.0, need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 1.0, 0.0), trailColor);
      if (orbitDetailLevel >= 1) {
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVariableWidthRibbon(
            context, trailPoints, 0.06, 0.0, need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(Math.sin(orbitAngle), 0.0, Math.cos(orbitAngle)), trailColor
         );
      }
   }

   private static void drawSwordModel(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double opacity, double animationPhase) {
      int primaryColor = context.primaryColor;
      int secondaryColor = context.secondaryColor;
      int bladeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.35), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.55), 0.45
      );
      double handleShade = 0.15;
      int handleColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, -1, handleShade);
      double[] bladeHeightValues = new double[3];
      double baseBladeHeight = 0.0;
      bladeHeightValues[0] = baseBladeHeight;
      double middleBladeHeight = 0.22039999999999998;
      bladeHeightValues[1] = middleBladeHeight;
      double tipBladeHeight = 0.45239999999999997;
      bladeHeightValues[2] = tipBladeHeight;
      double[] bladeHeights = bladeHeightValues;
      double[] bladeWidthValues = new double[3];
      double baseBladeHalfWidth = 0.042;
      bladeWidthValues[0] = baseBladeHalfWidth;
      double middleBladeHalfWidth = 0.04074;
      bladeWidthValues[1] = middleBladeHalfWidth;
      double tipBladeHalfWidth = 0.033600000000000005;
      bladeWidthValues[2] = tipBladeHalfWidth;
      double[] bladeHalfWidths = bladeWidthValues;
      double[] bladeThicknessValues = new double[3];
      double baseBladeHalfThickness = 0.011;
      bladeThicknessValues[0] = baseBladeHalfThickness;
      double middleBladeHalfThickness = 0.011;
      bladeThicknessValues[1] = middleBladeHalfThickness;
      double tipBladeHalfThickness = 0.0088;
      bladeThicknessValues[2] = tipBladeHalfThickness;
      double[] bladeHalfThicknesses = bladeThicknessValues;
      double[][][] bladeVertices = new double[3][4][];
      int[][] bladeSectionColors = new int[3][4];

      for (int sectionIndex = 0; sectionIndex < 3; sectionIndex++) {
         double[][] sectionVertices = bladeVertices[sectionIndex];
         double[] firstSectionCorner = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(bladeHalfWidths[sectionIndex], bladeHeights[sectionIndex], 0.0);
         sectionVertices[0] = firstSectionCorner;
         sectionVertices = bladeVertices[sectionIndex];
         double[] secondSectionCorner = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, bladeHeights[sectionIndex], bladeHalfThicknesses[sectionIndex]);
         sectionVertices[1] = secondSectionCorner;
         sectionVertices = bladeVertices[sectionIndex];
         double[] thirdSectionCorner = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-bladeHalfWidths[sectionIndex], bladeHeights[sectionIndex], 0.0);
         sectionVertices[2] = thirdSectionCorner;
         sectionVertices = bladeVertices[sectionIndex];
         double[] fourthSectionCorner = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, bladeHeights[sectionIndex], -bladeHalfThicknesses[sectionIndex]);
         sectionVertices[3] = fourthSectionCorner;
         double heightFraction = bladeHeights[sectionIndex] / 0.58;
         int sectionHighlightColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(bladeColor, 0.3), bladeColor, 0.4 + 0.6 * heightFraction);
         int sectionBaseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(bladeColor, secondaryColor, 0.5 * heightFraction), 0.55);
         int[] frontSectionColors = bladeSectionColors[sectionIndex];
         int baseSectionColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(sectionBaseColor, opacity);
         frontSectionColors[0] = baseSectionColor;
         int[] outerSectionColors = bladeSectionColors[sectionIndex];
         int sideSectionColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(sectionHighlightColor, opacity);
         outerSectionColors[1] = sideSectionColor;
         int[] innerSectionColors = bladeSectionColors[sectionIndex];
         int backSectionColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(sectionBaseColor, opacity);
         innerSectionColors[2] = backSectionColor;
         int[] tipSectionColors = bladeSectionColors[sectionIndex];
         int bladeTipSectionColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(sectionHighlightColor, 0.86), opacity);
         tipSectionColors[3] = bladeTipSectionColor;
      }

      for (byte sectionStripIndex = 0; sectionStripIndex < 2; sectionStripIndex += 1) {
         for (int cornerIndex = 0; cornerIndex < 4; cornerIndex++) {
            int nextCornerIndex = cornerIndex + 1 & 3;
            context.drawQuad(
               bladeVertices[sectionStripIndex][cornerIndex],
               bladeVertices[sectionStripIndex][nextCornerIndex],
               bladeVertices[sectionStripIndex + 1][nextCornerIndex],
               bladeVertices[sectionStripIndex + 1][cornerIndex],
               bladeSectionColors[sectionStripIndex][cornerIndex],
               bladeSectionColors[sectionStripIndex][nextCornerIndex],
               bladeSectionColors[sectionStripIndex + 1][nextCornerIndex],
               bladeSectionColors[sectionStripIndex + 1][cornerIndex]
            );
         }
      }

      double[] pommelCenter = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.58, 0.0);
      int pommelColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.85), opacity);

      for (byte pommelCornerIndex = 0; pommelCornerIndex < 4; pommelCornerIndex += 1) {
         int nextPommelCorner = pommelCornerIndex + 1 & 3;
         context.drawTriangle(bladeVertices[2][pommelCornerIndex], bladeVertices[2][nextPommelCorner], pommelCenter, bladeSectionColors[2][pommelCornerIndex], bladeSectionColors[2][nextPommelCorner], pommelColor);
      }

      double handleHighlight = 0.25 + 0.5 * animationPhase;
      int handleBandColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, -1, handleHighlight), opacity);
      int guardColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, secondaryColor, 0.5 + 0.4 * animationPhase), opacity);

      for (byte guardSide = -1; guardSide <= 1; guardSide += 2) {
         double guardSideOffset = guardSide * 0.0135;
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-0.008, 0.028999999999999998, guardSideOffset),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.008, 0.028999999999999998, guardSideOffset),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.005, 0.41759999999999997, guardSideOffset),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-0.005, 0.41759999999999997, guardSideOffset),
            guardColor,
            guardColor,
            handleBandColor,
            handleBandColor
         );
      }

      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawCuboid(
         context,
         -0.095,
         -0.018,
         -0.014,
         0.095,
         0.005,
         0.014,
         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(handleColor, 0.25), opacity),
         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(handleColor, opacity)
      );
      int hiltAccentBaseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.55);
      double[] hiltAccentStart = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, -0.018, 0.0);
      double[] hiltAccentEnd = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, -0.11, 0.0);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler hiltAccentSampler = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
         (unusedPosition, colorProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(hiltAccentBaseColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(hiltAccentBaseColor, 0.4), (int)(colorProgress * 6.0) % 2),
         opacity
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTaperedTube(context, hiltAccentStart, hiltAccentEnd, 0.013, 0.013, 4, hiltAccentSampler, false);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler hiltColorSampler = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
         (unusedPosition, colorProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(handleColor, 0.3), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(handleColor, 0.4), colorProgress
         ),
         opacity
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(context, 0.0, -0.128, 0.0, 0.022, 5, 3, hiltColorSampler);
   }
}
