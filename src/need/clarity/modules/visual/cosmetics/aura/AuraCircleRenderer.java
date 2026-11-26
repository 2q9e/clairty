package need.clarity.modules.visual.cosmetics.aura;

import need.clarity.modules.visual.cosmetics.CosmeticColorSampler;
import need.clarity.modules.visual.cosmetics.CosmeticColorUtils;
import need.clarity.modules.visual.cosmetics.CosmeticGeometry;
import need.clarity.modules.visual.cosmetics.CosmeticRenderer;
import need.clarity.modules.visual.cosmetics.CosmeticRenderContext;

public final class AuraCircleRenderer implements CosmeticRenderer {
   public static final int TRIANGLE_COUNT = 446;

   private static final double RING_THICKNESS = 0.03;
   private static final double CORE_HEIGHT = 0.003;
   private static final int PETAL_COUNT = 14;
   private static final int RING_SEGMENT_COUNT = 36;
   private static final int SPARK_COUNT = 14;
   private static final double SPARK_PHASE_PERIOD = 3.4;
   private static final double[][][] PETAL_RIBBON_VERTICES = {
      {
         {0.0, -1.0, 0.0, 1.0},
         {0.0, 1.0, 0.7, 0.4},
         {0.0, 0.2, 0.7, -0.2}
      },
      {
         {-0.6, -1.0, 0.0, 1.0},
         {0.0, 1.0, 0.6, -1.0},
         {-0.35, -0.15, 0.35, -0.15}
      },
      {
         {-0.6, 1.0, 0.6, 1.0},
         {0.0, 1.0, 0.0, -1.0},
         {-0.6, -1.0, 0.6, -1.0}
      },
      {
         {-0.6, -1.0, 0.6, 1.0},
         {0.6, -1.0, -0.6, 1.0}
      },
      {
         {0.0, 1.0, 0.6, 0.0},
         {0.6, 0.0, 0.0, -1.0},
         {0.0, -1.0, -0.6, 0.0},
         {-0.6, 0.0, 0.0, 1.0}
      },
      {
         {-0.5, 1.0, -0.5, -1.0},
         {-0.5, 0.0, 0.5, 1.0},
         {-0.5, 0.0, 0.5, -1.0}
      },
      {
         {-0.6, -0.6, 0.6, -0.6},
         {0.0, -0.6, 0.0, 1.0},
         {-0.4, 0.4, 0.4, 0.4}
      },
      {
         {-0.6, 1.0, 0.6, 0.2},
         {0.6, 0.2, -0.6, -0.2},
         {-0.6, -0.2, 0.6, -1.0}
      }
   };

   private final AuraCircleSettings settings;

   public AuraCircleRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraCircleSettings.defaults());
   }

   public AuraCircleRenderer(AuraCircleSettings settings) {
      this.settings = settings;
   }

   @Override
   public void render(CosmeticRenderContext context) {
      double radius = this.settings.radius();
      double animationTime = context.animate ? context.animationTime : 0.0;
      double orbitPhase = this.settings.phase() * 0.35 * (Math.PI * 2);
      double oppositeOrbitPhase = -this.settings.phase() * 0.6 * (Math.PI * 2) + Math.PI / 6.0;
      double pulsePhase = context.animate ? animationTime * 0.3 : 0.15;
      double ringPulse = AuraGeometryUtils.animationPulse(context, 1.6, 0.0);
      int accentColor = CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.25);
      int primaryColor = context.secondaryColor;
      int tintedColor = CosmeticColorUtils.blendTowardWhite(context.secondaryColor, 0.6);

      drawAuraRing(context, radius, ringPulse);
      drawOrbitBands(context, radius, pulsePhase, accentColor, primaryColor, tintedColor);
      drawRingMarkers(context, radius, orbitPhase, primaryColor);
      this.drawRibbonPetals(context, radius, orbitPhase, animationTime, tintedColor);
      this.drawAuraCore(context, radius, oppositeOrbitPhase, accentColor, primaryColor, tintedColor);
      if (context.animate) {
         drawPulseHalo(context, radius, animationTime, accentColor);
      } else {
         drawPulseHalo(context, radius, 0.5, accentColor);
      }

      this.drawOrbitSpikes(context, radius, oppositeOrbitPhase, accentColor, tintedColor);
      this.drawSparkParticles(context, radius, animationTime, tintedColor);
   }

   private static void drawAuraRing(CosmeticRenderContext context, double radius, double ringPulse) {
      double alpha = 0.2 + 0.07 * ringPulse;
      double outerRadius = radius * 1.03;
      CosmeticColorSampler colorSampler = (angle, progress) -> CosmeticColorUtils.withAlpha(
         CosmeticColorUtils.blendArgb(context.secondaryColor, context.primaryColor, progress),
         alpha * Math.pow(1.0 - progress, 1.3)
      );
      CosmeticGeometry.drawHorizontalDisk(context, RING_THICKNESS, outerRadius, RING_SEGMENT_COUNT, colorSampler);
   }

   private static CosmeticColorSampler createDirectionalColorSampler(
      int baseColor,
      int highlightColor,
      double highlightAngle,
      double minimumAlpha,
      double maximumAlpha
   ) {
      return (angle, progress) -> {
         double highlight = Math.pow(
            1.0 - AuraGeometryUtils.wrapUnitInterval(angle - highlightAngle),
            4.0
         );
         int color = CosmeticColorUtils.blendArgb(baseColor, highlightColor, highlight);
         double alpha = minimumAlpha + (maximumAlpha - minimumAlpha) * highlight;
         return CosmeticColorUtils.withAlpha(color, alpha);
      };
   }

   private static void drawOrbitBands(
      CosmeticRenderContext context,
      double radius,
      double phase,
      int accentColor,
      int primaryColor,
      int tintedColor
   ) {
      CosmeticColorSampler outerBand = createDirectionalColorSampler(accentColor, tintedColor, phase, 0.55, 1.0);
      CosmeticGeometry.drawHorizontalRing(context, 0.033, radius * 0.955, radius * 1.0, 48, outerBand);

      CosmeticColorSampler rearBand = createDirectionalColorSampler(primaryColor, tintedColor, -phase * 0.7, 0.45, 0.85);
      CosmeticGeometry.drawHorizontalRing(context, 0.033, radius * 0.87, radius * 0.885, 48, rearBand);

      CosmeticColorSampler innerBand = createDirectionalColorSampler(primaryColor, tintedColor, phase * 0.5, 0.45, 0.85);
      CosmeticGeometry.drawHorizontalRing(context, 0.033, radius * 0.7, radius * 0.715, 40, innerBand);
   }

   private static void drawRingMarkers(CosmeticRenderContext context, double radius, double phase, int color) {
      int dimColor = CosmeticColorUtils.withAlpha(color, 0.55);
      int accentColor = CosmeticColorUtils.withAlpha(CosmeticColorUtils.blendTowardWhite(color, 0.3), 0.85);

      for (int markerIndex = 0; markerIndex < RING_SEGMENT_COUNT; markerIndex++) {
         double angle = phase + (Math.PI * 2) * markerIndex / RING_SEGMENT_COUNT;
         boolean emphasized = markerIndex % 3 == 0;
         double innerRadiusFactor = emphasized ? 0.895 : 0.915;
         double outerRadiusFactor = emphasized ? 0.945 : 0.935;
         double innerRadius = radius * innerRadiusFactor;
         double outerRadius = radius * outerRadiusFactor;
         double cosAngle = Math.cos(angle);
         double sinAngle = Math.sin(angle);
         double innerX = innerRadius * cosAngle;
         double innerZ = innerRadius * sinAngle;
         double outerX = outerRadius * cosAngle;
         double outerZ = outerRadius * sinAngle;
         double markerWidth = radius * (emphasized ? 0.014 : 0.01);
         double markerHeight = 0.036;
         int markerColor = emphasized ? accentColor : dimColor;

         AuraGeometryUtils.drawGradientLineSegment(
            context,
            innerX,
            innerZ,
            outerX,
            outerZ,
            markerWidth,
            markerHeight,
            markerColor,
            markerColor
         );
      }
   }

   private void drawRibbonPetals(
      CosmeticRenderContext context,
      double radius,
      double phase,
      double animationTime,
      int accentColor
   ) {
      double petalBaseRadius = radius * 0.7925;
      double petalLength = radius * 0.052;
      double petalWidth = radius * 0.045;
      double ribbonThickness = radius * 0.012;
      double ribbonHeight = 0.036;

      for (int petalIndex = 0; petalIndex < PETAL_COUNT; petalIndex++) {
         double angle = phase + (Math.PI * 2) * petalIndex / PETAL_COUNT;
         double cosAngle = Math.cos(angle);
         double sinAngle = Math.sin(angle);
         double pulse = context.animate
            ? 0.5 + 0.5 * Math.sin(animationTime * 2.0 + petalIndex * 0.9)
            : 0.5;
         int ribbonColor = CosmeticColorUtils.withAlpha(
            CosmeticColorUtils.blendArgb(context.secondaryColor, context.primaryColor, 0.3),
            0.85
         );
         int petalColor = CosmeticColorUtils.withAlpha(
            CosmeticColorUtils.blendArgb(context.secondaryColor, accentColor, 0.25 + 0.6 * pulse),
            1.0
         );

         for (double[] ribbonVertex : PETAL_RIBBON_VERTICES[petalIndex % PETAL_RIBBON_VERTICES.length]) {
            double startX = petalBaseRadius * cosAngle
               - sinAngle * ribbonVertex[0] * petalWidth
               + cosAngle * ribbonVertex[1] * petalLength;
            double startZ = petalBaseRadius * sinAngle
               + cosAngle * ribbonVertex[0] * petalWidth
               + sinAngle * ribbonVertex[1] * petalLength;
            double endX = petalBaseRadius * cosAngle
               - sinAngle * ribbonVertex[2] * petalWidth
               + cosAngle * ribbonVertex[3] * petalLength;
            double endZ = petalBaseRadius * sinAngle
               + cosAngle * ribbonVertex[2] * petalWidth
               + sinAngle * ribbonVertex[3] * petalLength;
            AuraGeometryUtils.drawGradientLineSegment(
               context,
               startX,
               startZ,
               endX,
               endZ,
               ribbonThickness,
               ribbonHeight,
               ribbonColor,
               petalColor
            );
         }

         double shadowAngle = angle + Math.PI / PETAL_COUNT;
         double cosShadowAngle = Math.cos(shadowAngle);
         double sinShadowAngle = Math.sin(shadowAngle);
         AuraGeometryUtils.drawGradientLineSegment(
            context,
            radius * 0.73 * cosShadowAngle,
            radius * 0.73 * sinShadowAngle,
            radius * 0.855 * cosShadowAngle,
            radius * 0.855 * sinShadowAngle,
            radius * 0.006,
            ribbonHeight,
            CosmeticColorUtils.withAlpha(context.secondaryColor, 0.45),
            CosmeticColorUtils.withAlpha(context.secondaryColor, 0.45)
         );
      }
   }

   private void drawAuraCore(
      CosmeticRenderContext context,
      double radius,
      double phase,
      int accentColor,
      int primaryColor,
      int tintedColor
   ) {
      double hexagonRadius = radius * 0.61;
      double ringHeight = 0.036;
      double rayWidth = radius * 0.013;
      double[][] hexagonVertices = new double[6][];

      for (int vertexIndex = 0; vertexIndex < hexagonVertices.length; vertexIndex++) {
         double angle = phase + vertexIndex * Math.PI / 3.0;
         hexagonVertices[vertexIndex] = new double[] {
            hexagonRadius * Math.cos(angle),
            hexagonRadius * Math.sin(angle)
         };
      }

      int outerColor = CosmeticColorUtils.withAlpha(accentColor, 0.95);
      int innerColor = CosmeticColorUtils.withAlpha(primaryColor, 0.95);

      for (int side = 0; side < 2; side++) {
         for (int edge = 0; edge < 3; edge++) {
            double[] start = hexagonVertices[side + 2 * edge];
            int nextEdge = (edge + 1) % 3;
            double[] end = hexagonVertices[side + 2 * nextEdge];
            AuraGeometryUtils.drawGradientLineSegment(
               context,
               start[0],
               start[1],
               end[0],
               end[1],
               rayWidth,
               ringHeight,
               outerColor,
               innerColor
            );
         }
      }

      double rayPulse = AuraGeometryUtils.animationPulse(context, 2.4, 0.0);
      double rayLength = radius * (0.03 + 0.006 * rayPulse);
      double rayHeight = ringHeight + CORE_HEIGHT;
      int rayStartColor = CosmeticColorUtils.withAlpha(-1, 0.95);
      int rayEndColor = CosmeticColorUtils.withAlpha(tintedColor, 0.85);
      for (double[] vertex : hexagonVertices) {
         AuraGeometryUtils.drawRadialGradientDisk(
            context,
            vertex[0],
            vertex[1],
            rayLength,
            rayHeight,
            6,
            phase,
            rayStartColor,
            rayEndColor
         );
      }

      CosmeticColorSampler outerCoreRing = CosmeticGeometry.centerWeightedColorSampler(
         CosmeticColorUtils.withAlpha(primaryColor, 0.9),
         CosmeticColorUtils.withAlpha(tintedColor, 0.9)
      );
      CosmeticGeometry.drawHorizontalRing(context, ringHeight, radius * 0.338, radius * 0.354, 32, outerCoreRing);

      CosmeticColorSampler innerCoreRing = CosmeticGeometry.constantColorSampler(CosmeticColorUtils.withAlpha(tintedColor, 0.95));
      CosmeticGeometry.drawHorizontalRing(context, ringHeight, radius * 0.09, radius * 0.108, 20, innerCoreRing);

      double centerPulseRadius = radius * (0.045 + 0.012 * rayPulse);
      int centerStartColor = CosmeticColorUtils.withAlpha(-1, 0.95);
      int centerEndColor = CosmeticColorUtils.withAlpha(tintedColor, 0.8);
      AuraGeometryUtils.drawRadialGradientDisk(
         context,
         0.0,
         0.0,
         centerPulseRadius,
         ringHeight + CORE_HEIGHT,
         8,
         0.0,
         centerStartColor,
         centerEndColor
      );
   }

   private static void drawPulseHalo(CosmeticRenderContext context, double radius, double animationTime, int color) {
      double normalizedPhase = AuraGeometryUtils.wrapUnitInterval(animationTime / SPARK_PHASE_PERIOD);
      double pulseRadius = radius * (0.12 + 0.86 * CosmeticGeometry.smoothStep(normalizedPhase));
      double alpha = 0.65 * Math.pow(1.0 - normalizedPhase, 1.5);
      if (alpha < 0.02) {
         return;
      }

      double innerRadius = pulseRadius - radius * 0.012;
      double outerRadius = pulseRadius + radius * 0.012;
      CosmeticColorSampler haloColor = CosmeticGeometry.constantColorSampler(
         CosmeticColorUtils.withAlpha(CosmeticColorUtils.blendTowardWhite(color, 0.4), alpha)
      );
      CosmeticGeometry.drawHorizontalRing(context, 0.039, innerRadius, outerRadius, 40, haloColor);
   }

   private void drawOrbitSpikes(
      CosmeticRenderContext context,
      double radius,
      double phase,
      int primaryColor,
      int accentColor
   ) {
      double spikeRingRadius = radius * 0.61;

      for (int spikeIndex = 0; spikeIndex < 6; spikeIndex++) {
         double angle = phase + spikeIndex * Math.PI / 3.0;
         double pulse = AuraGeometryUtils.animationPulse(
            context,
            2.0,
            spikeIndex * 1.1
         );
         double spikeHeight = 0.32 + 0.26 * pulse;
         double x = spikeRingRadius * Math.cos(angle);
         double z = spikeRingRadius * Math.sin(angle);
         int spikeStartColor = CosmeticColorUtils.withAlpha(
            CosmeticColorUtils.blendArgb(primaryColor, accentColor, 0.5),
            0.55
         );
         int spikeEndColor = CosmeticColorUtils.withAlpha(primaryColor, 0.0);
         AuraGeometryUtils.drawCrossedTaperedPanels(
            context,
            x,
            0.03,
            z,
            spikeHeight,
            0.075,
            spikeStartColor,
            spikeEndColor
         );
      }
   }

   private void drawSparkParticles(CosmeticRenderContext context, double radius, double animationTime, int color) {
      double[] cameraPosition = context.getCameraPositionInLocalSpace();

      for (int particleIndex = 0; particleIndex < SPARK_COUNT; particleIndex++) {
         double angle = (Math.PI * 2) * CosmeticGeometry.seededRandom(particleIndex * 3 + 1);
         double particleRadius = radius * (0.2 + 0.65 * CosmeticGeometry.seededRandom(particleIndex * 3 + 2));
         double phasePeriod = 2.4 + 2.0 * CosmeticGeometry.seededRandom(particleIndex * 3 + 3);
         double progress;
         if (context.animate) {
            progress = AuraGeometryUtils.wrapUnitInterval(
               animationTime / phasePeriod + CosmeticGeometry.seededRandom(particleIndex * 7 + 5)
            );
         } else {
            progress = CosmeticGeometry.seededRandom(particleIndex * 7 + 5);
         }

         double x = particleRadius * Math.cos(angle);
         double z = particleRadius * Math.sin(angle);
         double y = 0.03 + progress * 1.25;
         double visibility = AuraGeometryUtils.cameraDistanceVisibility(
            cameraPosition,
            x,
            y,
            z,
            context.getRenderScale()
         );
         double alpha = 0.85 * Math.sin(Math.PI * progress) * visibility;
         if (alpha < 0.03) {
            continue;
         }

         double particleWidth = 0.16 + 0.12 * CosmeticGeometry.seededRandom(particleIndex * 5 + 9);
         int particleColor = CosmeticColorUtils.withAlpha(CosmeticColorUtils.blendTowardWhite(color, 0.4), alpha);
         int transparentColor = CosmeticColorUtils.withAlpha(context.secondaryColor, 0.0);
         AuraGeometryUtils.drawCrossedTaperedPanels(
            context,
            x,
            y,
            z,
            particleWidth,
            0.024,
            particleColor,
            transparentColor
         );
      }
   }
}
