package need.clarity.modules.visual.cosmetics.hats;

import java.util.function.DoubleUnaryOperator;

public final class VikingHornsRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final double TWO_PI = Math.PI * 2;
   private final HatRenderSettings settings;

   public VikingHornsRenderer() {
      this(HatRenderSettings.defaults());
   }

   public VikingHornsRenderer(HatRenderSettings settings) {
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

      int primaryColor = context.primaryColor;
      int secondaryColor = context.secondaryColor;
      int secondaryDarkTone = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(secondaryColor, 0.45);
      int secondaryLightTone = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryColor, 0.2);
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler helmetColors = (circumferenceU, surfaceV) -> {
         double shimmerStrength = Math.pow(Math.max(0.0, Math.cos((circumferenceU - animationTime * 0.22) * (Math.PI * 2))), 5.0) * 0.55;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
               secondaryDarkTone, secondaryLightTone, 0.35 + 0.35 * surfaceV
            ),
            shimmerStrength
         );
      };
      double helmetBottomY = -0.105;
      double helmetTopY = -0.025;
      double helmetRadius = 0.345;
      double helmetStartAngle = Math.PI / 4;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVerticalCylinder(
         context, helmetBottomY, helmetTopY, helmetRadius, 4, helmetStartAngle, helmetColors, false
      );
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler helmetBandColors = (circumferenceU, surfaceV) ->
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(secondaryLightTone, 0.25);
      double lowerBandStartAngle = Math.PI / 4;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVerticalCylinder(
         context, -0.113, -0.1, 0.352, 4, lowerBandStartAngle, helmetBandColors, false
      );
      double upperBandStartAngle = Math.PI / 4;
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawVerticalCylinder(
         context, -0.03, -0.017, 0.352, 4, upperBandStartAngle, helmetBandColors, false
      );
      double[][] centerlineControlPoints = new double[3][];
      double[] centerlineStart = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, -0.03, -0.245);
      centerlineControlPoints[0] = centerlineStart;
      double[] centerlinePeak = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, 0.13, 0.0);
      centerlineControlPoints[1] = centerlinePeak;
      double[] centerlineEnd = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.0, -0.03, 0.245);
      centerlineControlPoints[2] = centerlineEnd;
      double[][] centerlinePath = need.clarity.modules.visual.cosmetics.CosmeticGeometry.sampleBezierPath(10, centerlineControlPoints);
      DoubleUnaryOperator centerlineRadius = pathProgress -> 0.018;
      need.clarity.modules.visual.cosmetics.CosmeticColorSampler centerlineColors = (circumferenceU, pathProgress) ->
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
               secondaryDarkTone, secondaryLightTone, 0.5 + 0.5 * Math.cos(circumferenceU * (Math.PI * 2))
            ),
            0.95
         );
      need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTubeAlongPath(
         context, centerlinePath, centerlineRadius, 5, centerlineColors, false, false
      );

      for (int hornSide = 0; hornSide < 2; hornSide++) {
         boolean mirrorX;
         if (hornSide == 1) {
            mirrorX = true;
         } else {
            mirrorX = false;
         }

         context.setMirrorX(mirrorX);
         double[] hornBaseStart = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.236, -0.065, 0.0);
         double[] hornBaseEnd = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.3, -0.065, 0.0);
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler hornBaseColors = (circumferenceU, surfaceV) ->
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
                  secondaryDarkTone, secondaryLightTone, 0.4 + 0.4 * Math.cos(circumferenceU * (Math.PI * 2))
               ),
               0.95
            );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTaperedTube(
            context, hornBaseStart, hornBaseEnd, 0.068, 0.056, 8, hornBaseColors, true
         );
         double[][] hornControlPoints = new double[4][];
         double[] hornPathStart = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.29, -0.065, 0.0);
         hornControlPoints[0] = hornPathStart;
         double[] hornInnerBend = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.54, -0.09, 0.0);
         hornControlPoints[1] = hornInnerBend;
         double[] hornOuterBend = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.66, 0.05, 0.03);
         hornControlPoints[2] = hornOuterBend;
         double[] hornTip = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(0.55, 0.34, 0.08);
         hornControlPoints[3] = hornTip;
         double[][] hornPath = need.clarity.modules.visual.cosmetics.CosmeticGeometry.sampleBezierPath(12, hornControlPoints);
         DoubleUnaryOperator hornRadiusByProgress = pathProgress -> 0.05 * Math.pow(1.0 - pathProgress, 0.75) + 0.005;
         need.clarity.modules.visual.cosmetics.CosmeticColorSampler hornColors = (circumferenceU, pathProgress) ->
            need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(
               need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(
                  need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardBlack(primaryColor, 0.35),
                     need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(primaryColor, 0.15),
                     need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(pathProgress / 0.7)
                  ),
                  0.45 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep((pathProgress - 0.65) / 0.35)
                     + 0.5 * need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.gaussianEnvelope(
                        pathProgress,
                        need.clarity.modules.visual.cosmetics.hats.HatGeometryUtils.wrapUnitInterval(animationTime * 0.3) * 1.5 - 0.25,
                        0.1
                     )
               ),
               (0.9 + 0.1 * Math.cos(pathProgress * (Math.PI * 2) * 6.0))
                  * (0.88 + 0.12 * Math.cos(circumferenceU * (Math.PI * 2)))
         );
         need.clarity.modules.visual.cosmetics.CosmeticGeometry.drawTubeAlongPath(
            context, hornPath, hornRadiusByProgress, 6, hornColors, false, true
         );
      }

      context.setMirrorX(false);
   }
}
