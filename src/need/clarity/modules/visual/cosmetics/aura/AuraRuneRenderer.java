package need.clarity.modules.visual.cosmetics.aura;

public final class AuraRuneRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int DEFAULT_RUNE_COUNT = 12;
   private static final double RUNE_INNER_RADIUS = 0.15;
   private static final double RUNE_RING_HEIGHT = 0.02;
   private static final double RUNE_CORE_RADIUS = 0.25;
   private static final double[][][] RUNE_STROKE_LAYOUTS;
   private final AuraOrbitSettings settings;

   public AuraRuneRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraOrbitSettings.defaults());
   }

   public AuraRuneRenderer(AuraOrbitSettings settings) {
      this.settings = settings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      int runeCount = this.settings.clampOrbitCount(12);
      int detailLevel = this.settings.qualityTierForCount(runeCount);
      double animationTime;
      if (context.animate) {
         animationTime = context.animationTime;
      } else {
         animationTime = 0.0;
      }

      double effectRadius = this.settings.radius();

      for (int runeIndex = 0; runeIndex < runeCount; runeIndex++) {
         double runeAngle = this.settings.angleForIndex(runeIndex, runeCount);
         double alternatingOffset;
         if (runeIndex % 2 == 0) {
            alternatingOffset = 0.08;
         } else {
            alternatingOffset = -0.08;
         }

         double animationOffset = 0.03 * Math.sin(animationTime * 1.4 + runeIndex * 1.3);
         double verticalOffset = alternatingOffset + animationOffset;
         context.pushTransform();
         double x = effectRadius * Math.sin(runeAngle);
         double y = verticalOffset;
         double z = effectRadius * Math.cos(runeAngle);
         context.translate(x, y, z);
         context.rotateY(runeAngle);
         context.rotateX(-0.1);
         double visibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibilityAtOrigin(context);
         if (visibility > 0.02) {
            drawRune(context, runeIndex, detailLevel, visibility, need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.animationPulse(context, 2.2, runeIndex * 1.3));
         }

         context.popTransform();
      }
   }

   private static void drawRune(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, int runeIndex, int detailLevel, double visibility, double animationPulse) {
      int primaryColor = context.primaryColor;
      int secondaryColor = context.secondaryColor;
      int runeBaseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, secondaryColor, 0.2), 0.45);
      double coreBlend = 0.2 + 0.25 * animationPulse;
      int brightAccentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, -1, coreBlend);
      int darkAccentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.3);
      double edgeBlend = 0.15 + 0.45 * animationPulse;
      int edgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(darkAccentColor, -1, edgeBlend);
      context.pushTransform();
      context.rotateX(Math.PI / 2);
      double ringStartAngle = 0.0;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler innerRingColors = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
         (u, v) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(runeBaseColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(runeBaseColor, 0.2), v), visibility
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVerticalCylinder(context, -0.02, 0.02, 0.15, 6, ringStartAngle, innerRingColors, true);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler outerRingColors = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
         (u, v) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(brightAccentColor, 0.35), brightAccentColor, v), visibility
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, 0.022, 0.12, 0.1425, 6, outerRingColors);
      if (detailLevel >= 1) {
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, -0.022, 0.12, 0.1425, 6, outerRingColors);
      }

      context.popTransform();
      double[][] runeSegments = RUNE_STROKE_LAYOUTS[runeIndex % RUNE_STROKE_LAYOUTS.length];
      int firstStrokeColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, 0.35), visibility);
      int secondStrokeColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(edgeColor, visibility);
      double[][] segments = runeSegments;
      int segmentCount = segments.length;

      for (int segmentIndex = 0; segmentIndex < segmentCount; segmentIndex++) {
         double[] segment = segments[segmentIndex];
         drawRuneStroke(context, segment, 0.024, firstStrokeColor, secondStrokeColor);
         if (detailLevel >= 1) {
            drawRuneStroke(context, segment, -0.024, firstStrokeColor, secondStrokeColor);
         }
      }

      int coreColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.3), 0.26 + 0.18 * animationPulse), visibility
      );
      int coreBaseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(secondaryColor, 0.0);
      drawRuneCoreDisk(context, 0.25, 0.045, coreColor, coreBaseColor);
      if (detailLevel >= 1) {
         drawRuneCoreDisk(context, 0.25, -0.045, coreColor, coreBaseColor);
      }
   }

   private static void drawRuneStroke(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] segment, double depth, int startColor, int endColor) {
      double startX = segment[0] * 0.15;
      double startY = segment[1] * 0.15;
      double endX = segment[2] * 0.15;
      double endY = segment[3] * 0.15;
      double deltaX = endX - startX;
      double deltaY = endY - startY;
      double segmentLength = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
      if (!(segmentLength < 1.0E-9)) {
         double perpendicularX = -deltaY / segmentLength * 0.017;
         double perpendicularY = deltaX / segmentLength * 0.017;
         context.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(startX + perpendicularX, startY + perpendicularY, depth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(startX - perpendicularX, startY - perpendicularY, depth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(endX - perpendicularX, endY - perpendicularY, depth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(endX + perpendicularX, endY + perpendicularY, depth),
            startColor,
            startColor,
            endColor,
            endColor
         );
      }
   }

   private static void drawRuneCoreDisk(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double radius, double depth, int centerColor, int edgeColor) {
      double[] center = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, depth);

      for (int segmentIndex = 0; segmentIndex < 6; segmentIndex++) {
         double startAngle = segmentIndex * Math.PI / 3.0;
         double endAngle = (segmentIndex + 1) * Math.PI / 3.0;
      context.drawTriangle(
            center,
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(radius * Math.cos(startAngle), radius * Math.sin(startAngle), depth),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(radius * Math.cos(endAngle), radius * Math.sin(endAngle), depth),
            centerColor,
            edgeColor,
            edgeColor
         );
      }
   }

   static {
      RUNE_STROKE_LAYOUTS = new double[][][] {
         {
            {0.0, -0.55, 0.0, 0.55},
            {0.0, 0.55, 0.42, 0.22},
            {0.0, 0.2, 0.42, -0.13}
         },
         {
            {0.0, 0.55, -0.42, -0.35},
            {0.0, 0.55, 0.42, -0.35},
            {-0.42, -0.35, 0.42, -0.35}
         },
         {
            {-0.42, -0.5, 0.42, 0.5},
            {-0.42, 0.5, 0.42, -0.5}
         },
         {
            {0.0, 0.55, 0.4, 0.0},
            {0.4, 0.0, 0.0, -0.55},
            {0.0, -0.55, -0.4, 0.0},
            {-0.4, 0.0, 0.0, 0.55}
         },
         {
            {-0.36, 0.52, 0.22, 0.16},
            {0.22, 0.16, -0.22, -0.16},
            {-0.22, -0.16, 0.36, -0.52}
         },
         {
            {0.0, -0.55, 0.0, 0.55},
            {-0.38, 0.18, 0.38, 0.18},
            {-0.26, -0.28, 0.26, -0.28}
         }
      };
   }
}
