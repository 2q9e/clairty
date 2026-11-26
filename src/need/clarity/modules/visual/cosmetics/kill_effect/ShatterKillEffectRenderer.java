package need.clarity.modules.visual.cosmetics.kill_effect;

public final class ShatterKillEffectRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final int MAX_BLOCK_COUNT = 72;
   public static final int SPARK_COUNT = 30;
   public static final int GROUND_STREAK_COUNT = 7;
   public static final int MAX_BOUNCE_COUNT = 4;
   public static final int GROUND_HALO_SEGMENT_COUNT = 20;
   public static final int FLASH_SPHERE_LONGITUDE_SEGMENT_COUNT = 8;
   public static final int FLASH_SPHERE_LATITUDE_SEGMENT_COUNT = 4;
   public static final int TRIANGLE_COUNT = 542;
   static final double EXPLOSION_SPEED_BASE = 2.2;
   private static final double EFFECT_START_DELAY = 0.1;
   private static final double BOUNCE_DAMPING_FACTOR = 0.36;
   private static final double HORIZONTAL_DECAY_RATE = 1.8;
   private static final double SPARK_HORIZONTAL_DECAY_RATE = 1.2;
   private final KillEffectSettings settings;

   public ShatterKillEffectRenderer() {
      this(need.clarity.modules.visual.cosmetics.kill_effect.KillEffectSettings.defaults());
   }

   public ShatterKillEffectRenderer(KillEffectSettings settings) {
      this.settings = settings;
   }

   public static int[] blockGridDimensions(double width, double height) {
      double cellSize = Math.cbrt(width * width * height / 64.0);

      for (int iteration = 0; iteration < 60; iteration++) {
         int roundedWidth = (int)Math.round(width / cellSize);
         int columnCount = Math.max(2, roundedWidth);
         int roundedHeight = (int)Math.round(height / cellSize);
         int rowCount = Math.max(2, roundedHeight);
         if (columnCount * columnCount * rowCount <= MAX_BLOCK_COUNT) {
            return new int[]{columnCount, rowCount};
         }

         cellSize *= 1.07;
      }

      return new int[]{2, 2};
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double progress = this.settings.ageProgress();
      double age = this.settings.age();
      double lifetime = this.settings.life();
      double width = this.settings.width();
      double height = this.settings.height();
      if (!(progress >= 1.0)) {
         double effectAlpha = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(age / 0.03) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((progress - 0.58) / 0.42));
         if (!(effectAlpha < 0.004)) {
            double explosionSpeed = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp(EXPLOSION_SPEED_BASE / lifetime, 0.5, 2.5);
            double scaledAge = age * explosionSpeed;
            double delayedAge = Math.max(0.0, scaledAge - EFFECT_START_DELAY);
            double widthScale = need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.clamp(Math.pow(height / 1.8, 0.45), 0.6, 2.2);
            double gravity = 13.0 * widthScale;
            KillEffectGroundFunction groundFunction = this.settings.ground();
            double renderScale;
            if (renderContext.getRenderScale() > 1.0E-6) {
               renderScale = renderContext.getRenderScale();
            } else {
               renderScale = 1.0;
            }

            double[] transform = renderContext.getCameraPositionInLocalSpace();
            double baseAngle = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(this.settings.seed() * 41 + 7) * (Math.PI * 2);
            double flashAlpha;
            if (scaledAge < EFFECT_START_DELAY) {
               flashAlpha = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(scaledAge / EFFECT_START_DELAY);
            } else {
               flashAlpha = 1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((scaledAge - EFFECT_START_DELAY) / 0.35);
            }

            this.drawGroundHalo(renderContext, groundFunction, widthScale, delayedAge, effectAlpha);
            this.drawGroundStreaks(renderContext, groundFunction, widthScale, progress, delayedAge, baseAngle);
            this.drawShatteredBlocks(renderContext, transform, groundFunction, width, height, widthScale, gravity, renderScale, age, scaledAge, delayedAge, progress, effectAlpha, flashAlpha);
            this.drawSparks(renderContext, groundFunction, widthScale, gravity, delayedAge, effectAlpha);
            this.drawExplosionFlash(renderContext, width, height, delayedAge);
         }
      }
   }

   private void drawGroundHalo(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, KillEffectGroundFunction groundFunction, double widthScale, double age, double effectAlpha) {
      double ringAlpha = 0.45 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(age / 0.02) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(age / 0.7)) * effectAlpha;
      if (!(age <= 0.0) && !(ringAlpha < 0.01)) {
         int shadowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(renderContext.secondaryColor, 0.6);
         int baseColor = renderContext.primaryColor;
         double ringRadius = 0.55 + 0.8 * widthScale;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler = (radialPosition, samplePosition) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(shadowColor, baseColor, samplePosition), ringAlpha * Math.pow(1.0 - samplePosition, 1.3)
         );
         need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.drawGroundDisk(renderContext, groundFunction, 0.03, ringRadius, GROUND_HALO_SEGMENT_COUNT, colorSampler);
      }
   }

   private void drawGroundStreaks(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, KillEffectGroundFunction groundFunction, double widthScale, double progress, double age, double baseAngle) {
      if (!(age <= 0.0)) {
         double expansion = 1.0 - Math.pow(1.0 - Math.min(1.0, age / 0.28), 3.0);
         double streakAlpha = 0.9 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(age / 0.02) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((progress - 0.5) / 0.5));
         if (!(streakAlpha < 0.01)) {
            int shadowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(renderContext.secondaryColor, 0.6);
            int baseColor = renderContext.primaryColor;
            double colorMix = need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(progress / 0.5);

            for (int streakIndex = 0; streakIndex < GROUND_STREAK_COUNT; streakIndex++) {
               int randomSeed = this.settings.seed() * 89 + streakIndex * 23;
               double angle = baseAngle + (Math.PI * 2) * (streakIndex + 0.35 * (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 1) - 0.5)) / 7.0;
               double streakLength = (0.9 + 1.4 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 2)) * widthScale * expansion;
               double cosine = Math.cos(angle);
               double sine = Math.sin(angle);
               double[] offsetsX = new double[5];
               double[] offsetsZ = new double[5];
               double[] lineWidths = new double[5];

               for (int pointIndex = 0; pointIndex <= 4; pointIndex++) {
                  double distance = streakLength * pointIndex / 4.0;
                  double jitter;
                  if (pointIndex == 0) {
                     jitter = 0.0;
                  } else {
                     jitter = (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 10 + pointIndex) - 1.0) * 0.16 * streakLength;
                  }

                  offsetsX[pointIndex] = distance * cosine - jitter * sine;
                  offsetsZ[pointIndex] = distance * sine + jitter * cosine;
                  lineWidths[pointIndex] = 0.11 * widthScale * (1.0 - 0.8 * pointIndex / 4.0) * (0.6 + 0.4 * (1.0 - progress));
               }

               need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.drawGroundRibbon(
                  renderContext,
                  groundFunction,
                  0.04,
                  offsetsX,
                  offsetsZ,
                  lineWidths,
                  (samplePosition, samplePositionMix) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
                        need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(shadowColor, baseColor, colorMix),
                        need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(baseColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(baseColor, 0.3), colorMix),
                        samplePositionMix
                     ),
                     streakAlpha * (1.0 - 0.75 * samplePositionMix)
                  )
               );
            }
         }
      }
   }

   private static double timeToApex(double height, double initialVelocity, double gravity) {
      return (initialVelocity + Math.sqrt(initialVelocity * initialVelocity + 2.0 * gravity * Math.max(0.0, height))) / gravity;
   }

   private static double bouncingHeightAt(double elapsedTime, double initialHeight, double initialVelocity, double gravity) {
      double apexTime = timeToApex(initialHeight, initialVelocity, gravity);
      if (elapsedTime <= apexTime) {
         return Math.max(0.0, initialHeight + initialVelocity * elapsedTime - 0.5 * gravity * elapsedTime * elapsedTime);
      } else {
         double reboundVelocity = -(initialVelocity - gravity * apexTime) * BOUNCE_DAMPING_FACTOR;
         double timeSinceBounce = elapsedTime - apexTime;

         for (int bounceIndex = 0; bounceIndex < MAX_BOUNCE_COUNT; bounceIndex++) {
            if (reboundVelocity < 0.5) {
               return 0.0;
            }

            double bounceDuration = 2.0 * reboundVelocity / gravity;
            if (timeSinceBounce < bounceDuration) {
               return Math.max(0.0, reboundVelocity * timeSinceBounce - 0.5 * gravity * timeSinceBounce * timeSinceBounce);
            }

            timeSinceBounce -= bounceDuration;
            reboundVelocity *= BOUNCE_DAMPING_FACTOR;
         }

         return 0.0;
      }
   }

   private void drawShatteredBlocks(
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext,
      double[] transform,
      KillEffectGroundFunction groundFunction,
      double width,
      double height,
      double widthScale,
      double gravity,
      double renderScale,
      double age,
      double scaledAge,
      double timeSinceExplosion,
      double progress,
      double effectAlpha,
      double flashAlpha
   ) {
      int[] grid = blockGridDimensions(width, height);
      int columns = grid[0];
      int rows = grid[1];
      double cellWidth = width / columns;
      double cellHeight = height / rows;
      double baseCubeSize = 0.47 * Math.min(cellWidth, cellHeight);
      double cubeSize = baseCubeSize * (1.0 - 0.55 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((progress - 0.7) / 0.3));
      double initialOffset;
      if (timeSinceExplosion <= 0.0) {
         initialOffset = 0.06 * baseCubeSize * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(scaledAge / 0.1);
      } else {
         initialOffset = 0.0;
      }

      double verticalOffset = initialOffset;

      for (int row = 0; row < rows; row++) {
         for (int column = 0; column < columns; column++) {
            for (int depth = 0; depth < columns; depth++) {
               int blockIndex = (row * columns + column) * columns + depth;
               int randomSeed = this.settings.seed() * 131 + blockIndex * 17;
               double initialX = -0.5 * width + (depth + 0.5) * cellWidth;
               double initialY = (row + 0.5) * cellHeight;
               double initialZ = -0.5 * width + (column + 0.5) * cellWidth;
               double radialDistance = Math.hypot(initialX, initialZ);
               double heightOffset = initialY - 0.5 * height;
               double directionAngle;
               if (radialDistance > 1.0E-4) {
                  directionAngle = Math.atan2(initialZ, initialX) + (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 1) - 0.5) * 0.9;
               } else {
                  directionAngle = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 1) * (Math.PI * 2);
               }

               double horizontalSpeed = (1.3 + 2.4 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 2))
                  * widthScale
                  * (0.55 + 0.45 * Math.min(1.0, radialDistance / (0.5 * width + 1.0E-6)));
               double verticalSpeed = (2.6 + 3.4 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 3) + 2.0 * heightOffset / height) * widthScale;
               double velocityX = horizontalSpeed * Math.cos(directionAngle);
               double velocityZ = horizontalSpeed * Math.sin(directionAngle);
               double travelTime = (1.0 - Math.exp(-HORIZONTAL_DECAY_RATE * timeSinceExplosion)) / HORIZONTAL_DECAY_RATE;
               double currentX = initialX + velocityX * travelTime;
               double currentZ = initialZ + velocityZ * travelTime;
               double relativeHeight = initialY - baseCubeSize;
               double apexTime = timeToApex(relativeHeight, verticalSpeed, gravity);
               double decayFactor = Math.exp(-HORIZONTAL_DECAY_RATE * apexTime);
               double travelToApex = (1.0 - decayFactor) / HORIZONTAL_DECAY_RATE;
               double initialGroundHeight = groundFunction.at(initialX + velocityX * travelToApex, initialZ + velocityZ * travelToApex);
               double launchHeight = Math.max(0.0, relativeHeight - initialGroundHeight);
               double currentY;
               if (timeSinceExplosion <= 0.0) {
                  currentY = relativeHeight;
               } else {
                  currentY = Math.max(initialGroundHeight + bouncingHeightAt(timeSinceExplosion, launchHeight, verticalSpeed, gravity), groundFunction.at(currentX, currentZ));
               }

               double bounceDuration = timeToApex(launchHeight, verticalSpeed, gravity) + 0.5;
               double bounceProgressRaw = timeSinceExplosion / bounceDuration;
               double bounceProgress = Math.min(1.0, bounceProgressRaw);
               double bounceCurve = Math.pow(1.0 - bounceProgress, 3.0);
               double rotationProgress = 1.0 - bounceCurve;
               double rotationDirection;
               if (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 7) < 0.5) {
                  rotationDirection = -1.0;
               } else {
                  rotationDirection = 1.0;
               }

               int xRotationTurns = (int)(need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 4) * 4.0);
               double rotationX = rotationDirection * (2 + xRotationTurns) * (Math.PI / 2) * rotationProgress;
               double inverseRotationDirection = -rotationDirection;
               int yRotationTurns = (int)(need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 5) * 4.0);
               double rotationY = inverseRotationDirection * (1 + yRotationTurns) * (Math.PI / 2) * rotationProgress;
               double rotationZ = (2.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 6) - 1.0) * Math.PI * 1.5 * rotationProgress;
               double rotatedExtentFactor = Math.abs(Math.cos(rotationX) * Math.sin(rotationY)) + Math.abs(Math.cos(rotationX) * Math.cos(rotationY)) + Math.abs(Math.sin(rotationX));
               double cubeExtent = cubeSize * rotatedExtentFactor;
               double cubeCenterY = currentY + cubeExtent;
               double bobX = verticalOffset * Math.sin(age * 71.0 + blockIndex * 1.7);
               double bobZ = verticalOffset * Math.cos(age * 63.0 + blockIndex * 2.3);
               double drawAlpha = 0.85 * effectAlpha * need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGeometry.distanceVisibility(transform, currentX, cubeCenterY, currentZ, renderScale);
               if (!(drawAlpha < 0.01)) {
                  double heightColorMix = (row + 0.5) / rows;
                  int primaryColor = renderContext.primaryColor;
                  int secondaryColor = renderContext.secondaryColor;
                  int blockColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(primaryColor, secondaryColor, heightColorMix);
                  double flickerWave = Math.pow(
                     Math.max(
                        0.0,
                        Math.sin(
                           age * (5.0 + 5.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 9))
                              + (Math.PI * 2) * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 10)
                        )
                     ),
                     12.0
                  );
                  double flashContribution = flashAlpha * 0.55;
                  double flickerContribution = flickerWave * 0.5;
                  double flickerAmount = flashContribution + flickerContribution;
                  int topColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(blockColor, 0.82), flickerAmount * 0.6), drawAlpha
                  );
                  int sideColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(blockColor, 0.3 + flickerAmount), drawAlpha);
                  renderContext.pushTransform();
                  renderContext.translate(currentX + bobX, cubeCenterY, currentZ + bobZ).rotateY(rotationZ).rotateX(rotationX).rotateZ(rotationY);
                  double negativeCubeSizeX = -cubeSize;
                  double negativeCubeSizeY = -cubeSize;
                  double negativeCubeSizeZ = -cubeSize;
                  int topColorAlias = topColor;
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawCuboid(renderContext, negativeCubeSizeX, negativeCubeSizeY, negativeCubeSizeZ, cubeSize, cubeSize, cubeSize, topColorAlias, sideColor);
                  renderContext.popTransform();
               }
            }
         }
      }
   }

   private void drawSparks(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, KillEffectGroundFunction groundFunction, double widthScale, double gravity, double age, double effectAlpha) {
      if (!(age <= 0.0)) {
         double sparkAlpha = effectAlpha * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(age / 0.02) * (1.0 - need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(age / 1.2));
         if (!(sparkAlpha < 0.01)) {
            double width = this.settings.width();
            double height = this.settings.height();
            int primaryColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(renderContext.secondaryColor, 0.7), 0.95 * sparkAlpha);
            int secondaryColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(renderContext.primaryColor, 0.55 * sparkAlpha);

            for (int sparkIndex = 0; sparkIndex < SPARK_COUNT; sparkIndex++) {
               int randomSeed = this.settings.seed() * 337 + sparkIndex * 29;
               double initialX = (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 1) - 0.5) * width * 0.8;
               double initialHeight = height * (0.2 + 0.7 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 2));
               double horizontalOffsetZ = (need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 3) - 0.5) * width * 0.8;
               double azimuth = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 4) * (Math.PI * 2);
               double elevation = 0.15 + 0.75 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 5);
               double speed = (2.5 + 3.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 6)) * widthScale;
               double velocityX = speed * Math.cos(elevation) * Math.cos(azimuth);
               double velocityZ = speed * Math.cos(elevation) * Math.sin(azimuth);
               double verticalSpeed = speed * Math.sin(elevation) + 1.0 * widthScale;
               double travelTime = (1.0 - Math.exp(-SPARK_HORIZONTAL_DECAY_RATE * age)) / SPARK_HORIZONTAL_DECAY_RATE;
               double currentX = initialX + velocityX * travelTime;
               double currentZ = horizontalOffsetZ + velocityZ * travelTime;
               double currentY = Math.max(initialHeight + verticalSpeed * age - 0.5 * gravity * age * age, groundFunction.at(currentX, currentZ) + 0.03);
               double sparkSize = (0.16 + 0.22 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 7)) * widthScale;
               double tipSize = 0.4 * sparkSize;
               double rotationX = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 8) * (Math.PI * 2)
                  + (4.0 + 6.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 9)) * age;
               double rotationY = need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 11) * (Math.PI * 2)
                  + (3.0 + 5.0 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(randomSeed + 12)) * age;
               renderContext.pushTransform();
               renderContext.translate(currentX, currentY, currentZ).rotateY(rotationX).rotateX(rotationY);
               renderContext.drawTriangle(
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, sparkSize, 0.0),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(-tipSize, -0.4 * sparkSize, 0.0),
                  need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(tipSize, -0.4 * sparkSize, 0.0),
                  primaryColor,
                  secondaryColor,
                  secondaryColor
               );
               renderContext.popTransform();
            }
         }
      }
   }

   private void drawExplosionFlash(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double width, double height, double age) {
      if (!(age <= 0.0) && !(age >= 0.24)) {
         double ageFraction = age / 0.24;
         double radius = 0.4 * Math.max(0.55 * height, width) * (0.35 + 1.5 * (1.0 - Math.pow(1.0 - ageFraction, 2.0)));
         double sphereAlpha = 0.55 * Math.pow(1.0 - ageFraction, 1.5);
         double sphereCenterY = Math.max(0.5 * height, radius + 0.03);
         int shadowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(renderContext.secondaryColor, 0.8);
         int baseColor = renderContext.primaryColor;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler colorSampler = (angularPosition, verticalPosition) -> {
            double latitude = (-Math.PI / 2) + Math.PI * verticalPosition;
            double longitude = angularPosition * (Math.PI * 2);
            double[] direction = new double[3];
            double directionX = Math.cos(latitude) * Math.cos(longitude);
            direction[0] = directionX;
            double directionY = Math.sin(latitude);
            direction[1] = directionY;
            double directionZ = Math.cos(latitude) * Math.sin(longitude);
            direction[2] = directionZ;
            double colorMix = renderContext.getCameraAlignment(need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(radius * direction[0], sphereCenterY + radius * direction[1], radius * direction[2]), direction);
            return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(baseColor, shadowColor, colorMix), sphereAlpha * (0.25 + 0.75 * Math.pow(colorMix, 1.5))
            );
         };
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawSphere(
            renderContext,
            0.0,
            sphereCenterY,
            0.0,
            radius,
            FLASH_SPHERE_LONGITUDE_SEGMENT_COUNT,
            FLASH_SPHERE_LATITUDE_SEGMENT_COUNT,
            colorSampler
         );
      }
   }
}
