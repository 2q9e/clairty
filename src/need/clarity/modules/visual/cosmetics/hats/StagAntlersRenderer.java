package need.clarity.modules.visual.cosmetics.hats;

public final class StagAntlersRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public StagAntlersRenderer() {
      this(HatRenderSettings.defaults());
   }

   public StagAntlersRenderer(HatRenderSettings renderSettings) {
      this.settings = renderSettings;
   }

   static need.clarity.modules.visual.cosmetics.CosmeticMeshState createMeshState() {
      need.clarity.modules.visual.cosmetics.CosmeticMeshState meshState = new need.clarity.modules.visual.cosmetics.CosmeticMeshState();
      meshState.maxBranchDepth = 1;
      meshState.branchesPerParent = 3;
      meshState.mainSegmentCount = 8;
      meshState.branchSegmentCount = 4;
      meshState.radialSegmentCount = 6;
      meshState.tipRadiusScale = 0.28;
      meshState.branchStartFraction = 0.26;
      meshState.branchEndFraction = 0.76;
      meshState.branchSpreadAngleRadians = 0.85;
      meshState.branchLengthScale = 0.46;
      meshState.branchRadiusScale = 0.74;
      meshState.bendStrength = 1.15;
      double[] forwardVector = new double[3];
      double forwardX = -0.42;
      forwardVector[0] = forwardX;
      double forwardY = 0.0;
      forwardVector[1] = forwardY;
      double forwardZ = 0.9;
      forwardVector[2] = forwardZ;
      meshState.bendDirection = need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(forwardVector);
      double[] sideAxis = new double[3];
      double sideAxisX = 0.0;
      sideAxis[0] = sideAxisX;
      double sideAxisY = 0.0;
      sideAxis[1] = sideAxisY;
      double sideAxisZ = 1.0;
      sideAxis[2] = sideAxisZ;
      meshState.orientationReferenceUp = sideAxis;
      double[] antlerOffset = new double[3];
      double offsetX = 0.0;
      antlerOffset[0] = offsetX;
      double offsetY = 0.45;
      antlerOffset[1] = offsetY;
      double offsetZ = -0.35;
      antlerOffset[2] = offsetZ;
      meshState.branchAzimuthOffsets = antlerOffset;
      meshState.forkAtBranchTips = true;
      meshState.terminalForkHalfAngleRadians = 0.45;
      meshState.branchAzimuthJitter = 0.3;
      meshState.randomSeed = 7;
      return meshState;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double animationTime;
      if (renderContext.animate) {
         animationTime = renderContext.animationTime;
      } else {
         animationTime = 0.0;
      }

      double animationPulse = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.wrapUnitInterval(animationTime * 0.3) * 1.4 - 0.2;
      int primaryColor = renderContext.primaryColor;
      int secondaryColor = renderContext.secondaryColor;
      double pulseStrength = animationPulse;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler3D antlerColorSampler = (angularProgress, surfaceProgress, heightProgress) -> {
         double antlerProgress = (angularProgress + heightProgress) / 2.0;
         int antlerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.5),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.3),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(antlerProgress * 1.25)
         );
         if (angularProgress >= 1) {
            antlerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(antlerColor, secondaryColor, 0.65 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((heightProgress - 0.55) / 0.45));
         }

         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(antlerColor, 0.45 * need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.gaussianEnvelope(antlerProgress, pulseStrength, 0.12)),
            0.86 + 0.14 * Math.cos(surfaceProgress * (Math.PI * 2))
         );
      };

      for (int antlerSideIndex = 0; antlerSideIndex < 2; antlerSideIndex++) {
         boolean mirroredAntler;
         if (antlerSideIndex == 1) {
            mirroredAntler = true;
         } else {
            mirroredAntler = false;
         }

         renderContext.setMirrorX(mirroredAntler);
         need.clarity.modules.visual.cosmetics.CosmeticMeshState antlerMeshState = createMeshState();
         double[] antlerBasePosition = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.12, -0.02, -0.03);
         double[] antlerTipDirection = new double[3];
         double tipDirectionX = 0.3;
         antlerTipDirection[0] = tipDirectionX;
         double tipDirectionY = 1.0;
         antlerTipDirection[1] = tipDirectionY;
         double tipDirectionZ = -0.22;
         antlerTipDirection[2] = tipDirectionZ;
         double antlerLength = 0.5;
         double antlerWidth = 0.036;
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawBranchingMesh(renderContext, antlerMeshState, antlerBasePosition, antlerTipDirection, antlerLength, antlerWidth, antlerColorSampler);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler antlerHighlightSampler = (highlightProgress, highlightShade) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.45), 0.8 + 0.3 * highlightShade
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawEllipsoid(renderContext, 0.12, -0.005, -0.03, 0.052, 0.036, 0.052, 8, 4, antlerHighlightSampler);
      }

      renderContext.setMirrorX(false);
   }
}
