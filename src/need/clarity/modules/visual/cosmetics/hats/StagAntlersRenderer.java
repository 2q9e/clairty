package need.clarity.modules.visual.cosmetics.hats;

public final class StagAntlersRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double a = Math.PI * 2;
   private final HatRenderSettings b;

   public StagAntlersRenderer() {
      this(HatRenderSettings.a());
   }

   public StagAntlersRenderer(HatRenderSettings renderSettings) {
      this.b = renderSettings;
   }

   static need.clarity.modules.visual.cosmetics.CosmeticMeshState a() {
      need.clarity.modules.visual.cosmetics.CosmeticMeshState meshState = new need.clarity.modules.visual.cosmetics.CosmeticMeshState();
      meshState.a = 1;
      meshState.b = 3;
      meshState.c = 8;
      meshState.d = 4;
      meshState.e = 6;
      meshState.l = 0.28;
      meshState.g = 0.26;
      meshState.h = 0.76;
      meshState.i = 0.85;
      meshState.j = 0.46;
      meshState.k = 0.74;
      meshState.m = 1.15;
      double[] forwardVector = new double[3];
      double forwardX = -0.42;
      forwardVector[0] = forwardX;
      double forwardY = 0.0;
      forwardVector[1] = forwardY;
      double forwardZ = 0.9;
      forwardVector[2] = forwardZ;
      meshState.p = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(forwardVector);
      double[] sideAxis = new double[3];
      double sideAxisX = 0.0;
      sideAxis[0] = sideAxisX;
      double sideAxisY = 0.0;
      sideAxis[1] = sideAxisY;
      double sideAxisZ = 1.0;
      sideAxis[2] = sideAxisZ;
      meshState.q = sideAxis;
      double[] antlerOffset = new double[3];
      double offsetX = 0.0;
      antlerOffset[0] = offsetX;
      double offsetY = 0.45;
      antlerOffset[1] = offsetY;
      double offsetZ = -0.35;
      antlerOffset[2] = offsetZ;
      meshState.r = antlerOffset;
      meshState.s = true;
      meshState.n = 0.45;
      meshState.o = 0.3;
      meshState.f = 7;
      return meshState;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double animationTime;
      if (renderContext.animate) {
         animationTime = renderContext.animationTime;
      } else {
         animationTime = 0.0;
      }

      double animationPulse = need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(animationTime * 0.3) * 1.4 - 0.2;
      int primaryColor = renderContext.primaryColor;
      int secondaryColor = renderContext.secondaryColor;
      double pulseStrength = animationPulse;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler3D antlerColorSampler = (angularProgress, surfaceProgress, heightProgress) -> {
         double antlerProgress = (angularProgress + heightProgress) / 2.0;
         int antlerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.5),
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.3),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(antlerProgress * 1.25)
         );
         if (angularProgress >= 1) {
            antlerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(antlerColor, secondaryColor, 0.65 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((heightProgress - 0.55) / 0.45));
         }

         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(antlerColor, 0.45 * need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.a(antlerProgress, pulseStrength, 0.12)),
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
         need.clarity.modules.visual.cosmetics.CosmeticMeshState antlerMeshState = a();
         double[] antlerBasePosition = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.12, -0.02, -0.03);
         double[] antlerTipDirection = new double[3];
         double tipDirectionX = 0.3;
         antlerTipDirection[0] = tipDirectionX;
         double tipDirectionY = 1.0;
         antlerTipDirection[1] = tipDirectionY;
         double tipDirectionZ = -0.22;
         antlerTipDirection[2] = tipDirectionZ;
         double antlerLength = 0.5;
         double antlerWidth = 0.036;
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(renderContext, antlerMeshState, antlerBasePosition, antlerTipDirection, antlerLength, antlerWidth, antlerColorSampler);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler antlerHighlightSampler = (highlightProgress, highlightShade) -> need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.45), 0.8 + 0.3 * highlightShade
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(renderContext, 0.12, -0.005, -0.03, 0.052, 0.036, 0.052, 8, 4, antlerHighlightSampler);
      }

      renderContext.setMirrorX(false);
   }
}
