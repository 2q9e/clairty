package need.clarity.modules.visual.cosmetics.hats;

public final class ChinaHatRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final double HAT_SCALE = 0.9375;
   static final double CONE_HEIGHT = 0.65;
   static final double CONE_RADIUS = 0.3;
   static final double STANDARD_HAT_HEIGHT = 0.22;
   static final double HELMET_HAT_HEIGHT = 0.28;
   static final int CONE_SEGMENT_COUNT = 40;
   static final double BRIM_RADIUS = 0.012;
   private final HatRenderSettings settings;
   public boolean renderBrim = true;
   public boolean renderUnderside = true;

   public ChinaHatRenderer() {
      this(HatRenderSettings.defaults());
   }

   public ChinaHatRenderer(HatRenderSettings settings) {
      this.settings = settings;
   }

   static int interpolatePaletteColor(double angleDegrees, int[] paletteColors) {
      int paletteSize = paletteColors.length;
      if (paletteSize == 1) {
         return paletteColors[0];
      } else {
         double normalizedAngle = (angleDegrees % 360.0 + 360.0) % 360.0;
         double segmentAngle = 360.0 / paletteSize;
         int colorIndex = (int)(normalizedAngle / segmentAngle) % paletteSize;
         int nextColorIndex = (colorIndex + 1) % paletteSize;
         int startColor = paletteColors[colorIndex];
         int endColor = paletteColors[nextColorIndex];
         double segmentProgress = normalizedAngle % segmentAngle / segmentAngle;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(startColor, endColor, segmentProgress);
      }
   }

   private static double paletteAngleDegreesFromProgress(double progress) {
      return (progress - 0.25) * 360.0;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double hatHeight;
      if (this.settings.helmet()) {
         hatHeight = 0.28;
      } else {
         hatHeight = 0.22;
      }

      double rotationAngle;
      if (renderContext.animate) {
         rotationAngle = Math.toRadians(renderContext.animationTime * this.settings.chinaSpin() * 360.0);
      } else {
         rotationAngle = 0.0;
      }

      int[] paletteColors = this.settings.gradient();
      double primaryColorValue = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.clampUnit(this.settings.edgeAlpha());
      double secondaryColorValue = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.clampUnit(this.settings.centerAlpha());
      renderContext.pushTransform();
      renderContext.scaleTransform(0.9375);
      renderContext.translate(0.0, hatHeight - 0.3, 0.0);
      renderContext.rotateY(rotationAngle);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler topSurfaceColorSampler = (angularProgress, heightProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         interpolatePaletteColor(paletteAngleDegreesFromProgress(angularProgress), paletteColors), primaryColorValue + (secondaryColorValue - primaryColorValue) * heightProgress
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVerticalCone(renderContext, 0.0, 0.65, 0.3, 40, topSurfaceColorSampler, false);
      if (this.renderUnderside) {
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler undersideColorSampler = (angularProgress, heightProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(interpolatePaletteColor(paletteAngleDegreesFromProgress(angularProgress), paletteColors), 1.0 - 0.75 * (1.0 - heightProgress)),
            primaryColorValue + (secondaryColorValue - primaryColorValue) * heightProgress
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVerticalCone(renderContext, -0.0015, 0.6474, 0.3, 40, undersideColorSampler, false);
      }

      if (this.renderBrim) {
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler brimColorSampler = (angularProgress, heightProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(interpolatePaletteColor(paletteAngleDegreesFromProgress(angularProgress), paletteColors), 0.5), 1.0
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTorus(renderContext, 0.0, 0.65, 0.012, 40, 4, brimColorSampler);
      }

      renderContext.popTransform();
   }
}
