package need.clarity.modules.visual.cosmetics.aura;

public final class AuraShardRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int DEFAULT_SHARD_COUNT = 12;
   private final AuraOrbitSettings settings;

   public AuraShardRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraOrbitSettings.defaults());
   }

   public AuraShardRenderer(AuraOrbitSettings settings) {
      this.settings = settings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      int shardCount = this.settings.clampOrbitCount(12);
      int detailLevel = this.settings.qualityTierForCount(shardCount);
      byte segmentCount;
      if (detailLevel == 2) {
         segmentCount = 6;
      } else if (detailLevel == 1) {
         segmentCount = 5;
      } else {
         segmentCount = 4;
      }

      byte shardSegmentCount = segmentCount;
      double animationTime;
      if (renderContext.animate) {
         animationTime = renderContext.animationTime;
      } else {
         animationTime = 0.0;
      }

      double elapsedTime = animationTime;
      double orbitRadius = this.settings.radius();

      for (int shardIndex = 0; shardIndex < shardCount; shardIndex++) {
         double orbitAngle = this.settings.angleForIndex(shardIndex, shardCount);
         double shardScale = 0.85 + 0.35 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(shardIndex * 5 + 3);
         double verticalOffset = 0.11 * Math.sin(elapsedTime * 1.3 + shardIndex * 1.9) + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(shardIndex * 7 + 11) - 0.5) * 0.26;
         double shardRotation = elapsedTime * (1.2 + 0.4 * (shardIndex % 3)) + shardIndex;
         double pulseScale = 1.0 + 0.22 * Math.sin(elapsedTime * 3.1 + shardIndex * 1.7);
         renderContext.pushTransform();
         double orbitX = orbitRadius * Math.sin(orbitAngle);
         double shardY = verticalOffset;
         double orbitZ = orbitRadius * Math.cos(orbitAngle);
         renderContext.translate(orbitX, shardY, orbitZ);
         renderContext.rotateY(orbitAngle);
         renderContext.rotateX(0.22);
         renderContext.rotateY(shardRotation);
         double cameraVisibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibilityAtOrigin(renderContext);
         if (cameraVisibility > 0.02) {
            drawShard(renderContext, shardScale, pulseScale, shardSegmentCount, cameraVisibility);
         }

         renderContext.popTransform();
      }
   }

   private static void drawShard(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double shardScale, double pulseScale, int segmentCount, double cameraVisibility) {
      double upperShardLength = 0.4 * shardScale;
      double lowerShardLength = 0.22 * shardScale;
      double shardWidth = 0.068 * shardScale;
      int primaryColor = renderContext.primaryColor;
      int secondaryColor = renderContext.secondaryColor;
      int shardColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, secondaryColor, 0.3), 0.12), pulseScale
      );
      int lightAccentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.3);
      int darkAccentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.45);
      double[] shardBase = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, 0.0);
      double[] upperTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, upperShardLength, 0.0);
      int lightAccentCopy = lightAccentColor;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler upperShardSampler = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
         (angularProgress, shardProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(shardColor, lightAccentCopy, shardProgress), cameraVisibility
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(renderContext, shardBase, upperTip, shardWidth, segmentCount, upperShardSampler);
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(
         renderContext,
         shardBase,
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, -lowerShardLength, 0.0),
         shardWidth,
         segmentCount,
         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha((angularProgress, shardProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(shardColor, darkAccentColor, shardProgress), cameraVisibility)
      );
      int edgeAccentColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.3);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler edgeColorSampler = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
         (angularProgress, shardProgress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.3), edgeAccentColor, 1.0 - shardProgress), 0.14
         ),
         cameraVisibility
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(
         renderContext,
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, -0.01, 0.0),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, upperShardLength * 1.18, 0.0),
         shardWidth * 1.6,
         segmentCount,
         edgeColorSampler
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(
         renderContext,
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, -0.01, 0.0),
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, -lowerShardLength * 1.18, 0.0),
         shardWidth * 1.6,
         segmentCount,
         edgeColorSampler
      );
   }
}
