package need.clarity.modules.visual.cosmetics.hats;

import need.clarity.modules.visual.cosmetics.CosmeticColorSampler;
import need.clarity.modules.visual.cosmetics.CosmeticColorUtils;
import need.clarity.modules.visual.cosmetics.CosmeticGeometry;
import need.clarity.modules.visual.cosmetics.CosmeticRenderContext;
import need.clarity.modules.visual.cosmetics.CosmeticRenderer;

public final class RunicHaloRenderer implements CosmeticRenderer {
   static final double HALO_CENTER_HEIGHT = 0.3;
   static final double RING_RADIUS = 0.31;
   static final double RIBBON_WIDTH = 0.07;
   static final double RIBBON_HEIGHT = 0.115;
   static final double RIBBON_LINE_WIDTH = 0.013;
   static final int MOTIF_COUNT = 12;
   private static final double TWO_PI = Math.PI * 2;
   private static final double[][][] MOTIFS = {
      {
         {0.3, 0.0, 0.3, 1.0}, {0.3, 0.72, 0.85, 1.0}, {0.3, 0.42, 0.85, 0.7}
      },
      {
         {0.2, 0.0, 0.2, 1.0}, {0.2, 1.0, 0.78, 0.74}, {0.78, 0.74, 0.78, 0.0}
      },
      {
         {0.25, 0.0, 0.25, 1.0}, {0.25, 0.78, 0.78, 0.52}, {0.78, 0.52, 0.25, 0.26}
      },
      {
         {0.25, 0.0, 0.25, 1.0}, {0.25, 1.0, 0.8, 0.8}, {0.25, 0.66, 0.8, 0.46}
      },
      {
         {0.25, 0.0, 0.25, 1.0},
         {0.25, 1.0, 0.78, 0.76},
         {0.78, 0.76, 0.25, 0.52},
         {0.25, 0.52, 0.82, 0.0}
      },
      {
         {0.72, 0.92, 0.25, 0.5}, {0.25, 0.5, 0.72, 0.08}
      },
      {
         {0.15, 0.0, 0.85, 1.0}, {0.15, 1.0, 0.85, 0.0}
      },
      {
         {0.25, 0.0, 0.25, 1.0}, {0.25, 1.0, 0.78, 0.76}, {0.78, 0.76, 0.25, 0.52}
      },
      {
         {0.2, 0.0, 0.2, 1.0}, {0.8, 0.0, 0.8, 1.0}, {0.2, 0.64, 0.8, 0.36}
      },
      {
         {0.72, 1.0, 0.28, 0.66}, {0.28, 0.66, 0.72, 0.34}, {0.72, 0.34, 0.28, 0.0}
      },
      {
         {0.5, 0.0, 0.5, 1.0}, {0.5, 1.0, 0.15, 0.7}, {0.5, 1.0, 0.85, 0.7}
      },
      {
         {0.25, 0.0, 0.25, 1.0},
         {0.25, 1.0, 0.72, 0.76},
         {0.72, 0.76, 0.25, 0.52},
         {0.25, 0.52, 0.72, 0.26},
         {0.72, 0.26, 0.25, 0.0}
      }
   };
   private final HatRenderSettings settings;

   public RunicHaloRenderer() {
      this(HatRenderSettings.defaults());
   }

   public RunicHaloRenderer(HatRenderSettings settings) {
      this.settings = settings;
   }

   private static void drawRibbonEdge(CosmeticRenderContext context, double[] edge, int topColor, int bottomColor) {
      double startX = (edge[0] - 0.5) * RIBBON_WIDTH;
      double startY = (edge[1] - 0.5) * RIBBON_HEIGHT;
      double endX = (edge[2] - 0.5) * RIBBON_WIDTH;
      double endY = (edge[3] - 0.5) * RIBBON_HEIGHT;
      double edgeX = endX - startX;
      double edgeY = endY - startY;
      double edgeLength = Math.sqrt(edgeX * edgeX + edgeY * edgeY);
      double endpointExtension = 0.0065 / edgeLength;
      context.drawLine(
         CosmeticGeometry.vector3(startX - edgeX * endpointExtension, startY - edgeY * endpointExtension, 0.0),
         CosmeticGeometry.vector3(endX + edgeX * endpointExtension, endY + edgeY * endpointExtension, 0.0),
         RIBBON_LINE_WIDTH,
         RIBBON_LINE_WIDTH,
         CosmeticColorUtils.blendArgb(topColor, bottomColor, edge[1]),
         CosmeticColorUtils.blendArgb(topColor, bottomColor, edge[3])
      );
   }

   @Override
   public void render(CosmeticRenderContext context) {
      double animationTime = context.animate ? context.animationTime : 0.0;
      double verticalPulse = settings.bob() && context.animate ? Math.sin(animationTime * 1.7) * 0.014 : 0.0;
      double haloRotation = context.animate ? animationTime * settings.spin() * TWO_PI : 0.0;
      int firstColor = context.primaryColor;
      int secondColor = context.secondaryColor;
      context.pushTransform();
      context.translate(0.0, 0.3 + verticalPulse, 0.0);
      context.rotateY(haloRotation);

      for (byte ringSide = -1; ringSide <= 1; ringSide += 2) {
         double ringStartX = ringSide * 0.0815 - 0.006;
         double ringEndX = ringStartX + 0.012;
         CosmeticColorSampler ringColorSampler = (progress, ignored) -> {
            double pulse = Math.pow(Math.max(0.0, Math.cos((progress - animationTime * 0.24) * TWO_PI)), 8.0);
            int gradientColor = CosmeticColorUtils.blendArgb(firstColor, secondColor, 1.0 - Math.abs(2.0 * progress - 1.0));
            return CosmeticColorUtils.blendTowardWhite(gradientColor, 0.2 + 0.55 * pulse);
         };
         CosmeticGeometry.drawFrustum(context, ringStartX, ringEndX, 0.31, 0.31, 40, ringColorSampler, false, false);
      }

      for (byte motifIndex = 0; motifIndex < MOTIF_COUNT; motifIndex++) {
         double motifAngle = motifIndex * TWO_PI / MOTIF_COUNT;
         double animationPulse = context.animate
            ? Math.pow(Math.max(0.0, Math.cos(motifAngle - animationTime * 1.5)), 2.0)
            : 0.35;
         int motifBaseColor = CosmeticColorUtils.blendArgb(firstColor, secondColor, 1.0 - Math.abs(2.0 * motifIndex / MOTIF_COUNT - 1.0));
         int motifColor = CosmeticColorUtils.scaleBrightness(motifBaseColor, 0.8 + 0.2 * animationPulse);
         int darkMotifColor = CosmeticColorUtils.blendTowardWhite(motifBaseColor, 0.25 + 0.55 * animationPulse);
         context.pushTransform();
         context.translate(0.31 * Math.cos(motifAngle), 0.0, 0.31 * Math.sin(motifAngle));
         context.rotateY(-Math.PI / 2 - motifAngle);

         for (double[] edge : MOTIFS[motifIndex % MOTIFS.length]) {
            drawRibbonEdge(context, edge, motifColor, darkMotifColor);
         }

         int insetColor = CosmeticColorUtils.blendTowardWhite(motifBaseColor, 0.4);
         double insetHalfWidth = 0.052500000000000005;
         double insetHalfHeight = 0.0736;
         context.drawQuad(
            CosmeticGeometry.vector3(-insetHalfWidth, -insetHalfHeight, 0.012),
            CosmeticGeometry.vector3(insetHalfWidth, -insetHalfHeight, 0.012),
            CosmeticGeometry.vector3(insetHalfWidth, insetHalfHeight, 0.012),
            CosmeticGeometry.vector3(-insetHalfWidth, insetHalfHeight, 0.012),
            CosmeticColorUtils.withAlpha(insetColor, 0.05 + 0.06 * animationPulse),
            CosmeticColorUtils.withAlpha(insetColor, 0.05 + 0.06 * animationPulse),
            CosmeticColorUtils.withAlpha(insetColor, 0.1 + 0.14 * animationPulse),
            CosmeticColorUtils.withAlpha(insetColor, 0.1 + 0.14 * animationPulse)
         );
         context.popTransform();

         double betweenMotifAngle = motifAngle + Math.PI / 12;
         int accentBaseColor = motifIndex % 2 == 0 ? secondColor : firstColor;
         int accentColor = CosmeticColorUtils.blendTowardWhite(accentBaseColor, 0.35);
         context.pushTransform();
         context.translate(0.31 * Math.cos(betweenMotifAngle), 0.0, 0.31 * Math.sin(betweenMotifAngle));
         CosmeticColorSampler accentSampler = (ignored, progress) -> CosmeticColorUtils.blendArgb(
            CosmeticColorUtils.scaleBrightness(accentColor, 0.7),
            CosmeticColorUtils.blendTowardWhite(accentColor, 0.6),
            CosmeticGeometry.smoothStep(progress)
         );
         CosmeticGeometry.drawConeSegment(
            context,
            CosmeticGeometry.vector3(0.0, 0.0, 0.0),
            CosmeticGeometry.vector3(0.0, 0.04, 0.0),
            0.017,
            4,
            accentSampler
         );
         CosmeticGeometry.drawConeSegment(
            context,
            CosmeticGeometry.vector3(0.0, 0.0, 0.0),
            CosmeticGeometry.vector3(0.0, -0.04, 0.0),
            0.017,
            4,
            accentSampler
         );
         context.popTransform();
      }

      CosmeticColorSampler lowerBandSampler = (progress, heightProgress) -> CosmeticColorUtils.withAlpha(
         CosmeticColorUtils.blendTowardWhite(CosmeticColorUtils.blendArgb(firstColor, secondColor, 1.0 - Math.abs(2.0 * progress - 1.0)), 0.4),
         0.3 * (1.0 - heightProgress) * (1.0 - heightProgress)
      );
      CosmeticGeometry.drawHorizontalRing(context, -0.0875, 0.29, 0.43, 36, lowerBandSampler);
      context.popTransform();
   }
}
