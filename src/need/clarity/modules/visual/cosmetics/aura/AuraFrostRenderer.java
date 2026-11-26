package need.clarity.modules.visual.cosmetics.aura;

public final class AuraFrostRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int DEFAULT_PRIMARY_COLOR = 12907007;
   public static final int DEFAULT_SECONDARY_COLOR = 4033791;
   public static final int TRIANGLE_COUNT = 432;
   private static final int CRYSTAL_COUNT = 9;
   private static final int FLOATING_SHARD_COUNT = 7;
   private static final int FROST_MOTE_COUNT = 20;
   private final AuraElementSettings settings;

   public AuraFrostRenderer() {
      this(need.clarity.modules.visual.cosmetics.aura.AuraElementSettings.defaults());
   }

   public AuraFrostRenderer(AuraElementSettings settings) {
      this.settings = settings;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      double animationTime;
      if (context.animate) {
         animationTime = context.animationTime;
      } else {
         animationTime = 0.0;
      }

      double effectTime = animationTime;
      double radius = 0.35 + 0.6 * this.settings.radius();
      double bodyHeight = this.settings.bodyHeight();
      double[] cameraPosition = context.getCameraPositionInLocalSpace();
      this.drawFrostBaseRing(context, radius);

      for (int crystalIndex = 0; crystalIndex < 9; crystalIndex++) {
         this.drawIceCrystal(context, cameraPosition, radius, bodyHeight, crystalIndex, effectTime);
      }

      for (int shardIndex = 0; shardIndex < 7; shardIndex++) {
         this.drawFloatingIceShard(context, cameraPosition, radius, bodyHeight, shardIndex, effectTime);
      }

      this.drawFrostMotes(context, cameraPosition, radius, bodyHeight, effectTime);
   }

   private void drawFrostBaseRing(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double radius) {
      int secondaryColor = context.secondaryColor;
      int primaryColor = context.primaryColor;
      double innerRadius = 0.02;
      double ringHeight = 0.1;
      double outerRadius = radius * 1.2;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler = (x, progress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryColor, primaryColor, progress), 0.3 * Math.pow(1.0 - progress, 1.3)
      );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawHorizontalRing(context, innerRadius, ringHeight, outerRadius, 28, colorSampler);
   }

   private void drawIceCrystal(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] cameraPosition, double radius, double bodyHeight, int crystalIndex, double animationTime) {
      double angle = (Math.PI * 2) * (crystalIndex + 0.4 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(crystalIndex * 19 + 1) - 0.5)) / 9.0;
      double radialDistance = radius * (0.9 + 0.2 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(crystalIndex * 19 + 2));
      double crystalHeight = bodyHeight * (0.24 + 0.36 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(crystalIndex * 19 + 3));
      double crystalScale = 0.1 + 0.32 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(crystalIndex * 19 + 4);
      double crystalRadius = 0.075 + 0.045 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(crystalIndex * 19 + 5);
      double visibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(cameraPosition, radialDistance * Math.sin(angle), crystalHeight * 0.5, radialDistance * Math.cos(angle), context.getRenderScale());
      if (!(visibility <= 0.03)) {
         int secondaryGlowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(context.secondaryColor, 0.85), 0.78);
         int shadowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.35), 0.86);
         int brightColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.85), 0.94);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler upperColorSampler = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
            (x, progress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryGlowColor, shadowColor, Math.pow(progress, 0.8)), visibility
         );
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler sideColorSampler = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
            (x, progress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(shadowColor, brightColor, progress), visibility
         );
         context.pushTransform();
         context.translate(radialDistance * Math.sin(angle), 0.0, radialDistance * Math.cos(angle));
         context.rotateY(angle);
         context.rotateX(crystalScale);
         double crystalHalfHeight = crystalHeight * 0.72;
         double baseHeight = 0.0;
         double rotationOffset = Math.PI / 6;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler topColorSampler = upperColorSampler;
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVerticalCylinder(context, baseHeight, crystalHalfHeight, crystalRadius, 6, rotationOffset, topColorSampler, false);
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(
            context, need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, crystalHalfHeight, 0.0), need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, crystalHeight, 0.0), crystalRadius, 6, sideColorSampler
         );
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler tipColorSampler = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
            (x, progress) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(secondaryGlowColor, brightColor, progress), visibility
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(
            context,
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(crystalRadius * 1.7, 0.0, crystalRadius * 0.4),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(crystalRadius * 3.0, crystalHeight * 0.36, crystalRadius * 1.5),
            crystalRadius * 0.75,
            5,
            tipColorSampler
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawConeSegment(
            context,
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-crystalRadius * 1.6, 0.0, -crystalRadius * 0.5),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-crystalRadius * 2.6, crystalHeight * 0.28, -crystalRadius * 1.9),
            crystalRadius * 0.65,
            5,
            tipColorSampler
         );
         double sparkleIntensity;
         if (context.animate) {
            sparkleIntensity = Math.pow(Math.max(0.0, Math.sin(animationTime * 2.3 + crystalIndex * 2.1)), 10.0);
         } else {
            byte staticSparkleVisible;
            if (crystalIndex % 3 == 0) {
               staticSparkleVisible = 1;
            } else {
               staticSparkleVisible = 0;
            }

            sparkleIntensity = staticSparkleVisible;
         }

         if (sparkleIntensity > 0.05) {
            double sparkleHalfWidth = 0.05 + 0.07 * sparkleIntensity;
            double sparkleHeight = crystalHeight + 0.03;
            double sparkleOpacity = 0.9 * sparkleIntensity;
            int sparkleColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(-1, sparkleOpacity), visibility);
            int sparkleBaseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(context.primaryColor, 0.0);
            context.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, sparkleHeight - sparkleHalfWidth * 1.9, 0.0),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(sparkleHalfWidth * 0.5, sparkleHeight, 0.0),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, sparkleHeight + sparkleHalfWidth * 1.9, 0.0),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-sparkleHalfWidth * 0.5, sparkleHeight, 0.0),
               sparkleBaseColor,
               sparkleColor,
               sparkleBaseColor,
               sparkleColor
            );
            context.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, sparkleHeight - sparkleHalfWidth * 1.9, 0.0),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, sparkleHeight, sparkleHalfWidth * 0.5),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, sparkleHeight + sparkleHalfWidth * 1.9, 0.0),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, sparkleHeight, -sparkleHalfWidth * 0.5),
               sparkleBaseColor,
               sparkleColor,
               sparkleBaseColor,
               sparkleColor
            );
         }

         context.popTransform();
      }
   }

   private void drawFloatingIceShard(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] cameraPosition, double radius, double bodyHeight, int shardIndex, double animationTime) {
      double phaseSpeed = 0.1 * (0.7 + 0.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(shardIndex * 23 + 1));
      double verticalProgress;
      if (context.animate) {
         verticalProgress = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.wrapUnitInterval(animationTime * phaseSpeed + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(shardIndex * 23 + 2));
      } else {
         verticalProgress = (shardIndex + 0.5) / 7.0;
      }

      double verticalPosition = (bodyHeight + 0.3) * (1.0 - verticalProgress) - 0.05;
      double spinDirection;
      if (shardIndex % 2 == 0) {
         spinDirection = 1.0;
      } else {
         spinDirection = -1.0;
      }

      double baseAngle = (Math.PI * 2) * (shardIndex / 7.0 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(shardIndex * 23 + 3) * 0.3);
      double rotationOffset;
      if (context.animate) {
         rotationOffset = animationTime * 0.12 * spinDirection * (0.6 + 0.8 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(shardIndex * 23 + 4));
      } else {
         rotationOffset = 0.0;
      }

      double angle = baseAngle + rotationOffset;
      double orbitRadius = radius * (0.75 + 0.5 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(shardIndex * 23 + 5));
      double positionX = orbitRadius * Math.sin(angle);
      double positionZ = orbitRadius * Math.cos(angle);
      double verticalFade = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(verticalProgress / 0.12) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((1.0 - verticalProgress) / 0.15);
      double cameraFade = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(cameraPosition, positionX, verticalPosition, positionZ, context.getRenderScale());
      double verticalFadeFactor = verticalFade;
      double opacity = cameraFade * verticalFadeFactor;
      if (!(opacity <= 0.03)) {
         double shardRadius = 0.17 + 0.09 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(shardIndex * 23 + 6);
         int shardColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(context.primaryColor, 0.65), 0.92), opacity
         );
         double highlightAlpha = 0.95;
         int highlightColor = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.scaleAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(-1, highlightAlpha), opacity);
         context.pushTransform();
         context.translate(positionX, verticalPosition, positionZ);
         double rotationAngle;
         if (context.animate) {
            rotationAngle = animationTime * 1.3 * spinDirection + shardIndex;
         } else {
            rotationAngle = shardIndex;
         }

         context.rotateY(rotationAngle);
         double scale;
         if (context.animate) {
            scale = 0.55 * Math.sin(animationTime * 0.9 + shardIndex * 1.7) + 0.4;
         } else {
            scale = 0.5;
         }

         context.rotateX(scale);
         double lineWidth = 0.026;

         for (int faceIndex = 0; faceIndex < 6; faceIndex++) {
            double faceAngle = faceIndex * Math.PI / 3.0;
            double cosAngle = Math.cos(faceAngle);
            double sinAngle = Math.sin(faceAngle);
            need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.drawGradientLineSegment(
               context, cosAngle * shardRadius * 0.12, sinAngle * shardRadius * 0.12, cosAngle * shardRadius, sinAngle * shardRadius, lineWidth, 0.0, shardColor, highlightColor
            );
            double innerX = cosAngle * shardRadius * 0.58;
            double innerZ = sinAngle * shardRadius * 0.58;
            double branchLength = shardRadius * 0.32;

            for (byte branchSide = -1; branchSide <= 1; branchSide += 2) {
               double branchAngle = faceAngle + branchSide * 0.6;
               need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.drawGradientLineSegment(
                  context, innerX, innerZ, innerX + Math.cos(branchAngle) * branchLength, innerZ + Math.sin(branchAngle) * branchLength, lineWidth * 0.8, 0.0, shardColor, highlightColor
               );
            }
         }

         double centerRadius = shardRadius * 0.17;
         double startAngle = 0.0;
         need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.drawRadialGradientDisk(context, 0.0, 0.0, centerRadius, 0.002, 6, startAngle, highlightColor, shardColor);
         context.popTransform();
      }
   }

   private void drawFrostMotes(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context, double[] cameraPosition, double radius, double bodyHeight, double animationTime) {
      for (int particleIndex = 0; particleIndex < 20; particleIndex++) {
         double particleSize = 0.06 + 0.06 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 29 + 1);
         double heightProgress;
         if (context.animate) {
            heightProgress = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.wrapUnitInterval(animationTime * particleSize + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 29 + 2));
         } else {
            heightProgress = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 29 + 2);
         }

         double baseAngle = (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 29 + 3);
         double rotationOffset;
         if (context.animate) {
            rotationOffset = animationTime * 0.08;
         } else {
            rotationOffset = 0.0;
         }

         double angle = baseAngle + rotationOffset;
         double orbitRadius = radius * (0.35 + 0.95 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 29 + 4));
         double unadjustedX = orbitRadius * Math.cos(angle);
         double horizontalWobble;
         if (context.animate) {
            horizontalWobble = 0.05 * Math.sin(animationTime * 0.8 + particleIndex);
         } else {
            horizontalWobble = 0.0;
         }

         double positionX = unadjustedX + horizontalWobble;
         double positionZ = orbitRadius * Math.sin(angle);
         double positionY = (bodyHeight + 0.3) * (1.0 - heightProgress);
         double heightFade = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(heightProgress / 0.1) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((1.0 - heightProgress) / 0.12);
         double baseOpacity = 0.9;
         double heightFadeFactor = heightFade;
         double opacity = baseOpacity * heightFadeFactor * need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(cameraPosition, positionX, positionY, positionZ, context.getRenderScale());
         double rotationAngle;
         if (context.animate) {
            rotationAngle = animationTime * (1.5 + need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 29 + 5) * 2.0) + particleIndex;
         } else {
            rotationAngle = particleIndex;
         }

         double particleAlpha = opacity * (0.25 + 0.75 * Math.abs(Math.sin(rotationAngle)));
         if (!(particleAlpha < 0.04)) {
            double particleRadius = 0.018 + 0.014 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(particleIndex * 29 + 6);
            context.pushTransform();
            context.translate(positionX, positionY, positionZ);
            context.rotateY(rotationAngle);
            context.rotateX(rotationAngle * 0.7 + particleIndex);
            int primaryColor = context.primaryColor;
            double colorMixAmount = 0.4;
            int particleColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(-1, primaryColor, colorMixAmount), particleAlpha);
            double[] topVertex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(particleRadius, 0.0, 0.0);
            double[] frontVertex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, particleRadius * 0.6);
            double[] bottomVertex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-particleRadius, 0.0, 0.0);
            double[] backVertex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.0, -particleRadius * 0.6);
            int particleVertexColor = particleColor;
            context.drawQuad(topVertex, frontVertex, bottomVertex, backVertex, particleVertexColor);
            context.popTransform();
         }
      }
   }
}
