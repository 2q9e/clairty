package need.clarity.render.worldfx;

import need.clarity.modules.visual.wings.WingRenderSink;
import need.clarity.util.ClarityRenderUtils;
import net.minecraft.world.phys.Vec3;

public final class CosmeticFx {
   public static final String[] WING_STYLES = new String[]{"Seraph", "Void", "Circuit", "Inferno", "Prism"};
   public static final String[] HAT_STYLES = new String[]{"Divine Halo", "Orbit Rings", "Nebula Crown", "Neon Ears"};
   private static final double WING_U0 = -0.1;
   private static final double WING_U1 = 1.25;
   private static final double WING_V0 = -0.45;
   private static final double WING_V1 = 1.28;
   private static final int WING_U_SEGMENTS = 12;
   private static final int WING_V_SEGMENTS = 12;
   private static final double HAT_PAD = 1.35;
   private static final float[] cameraRelativeVertexX = new float[169];
   private static final float[] cameraRelativeVertexY = new float[cameraRelativeVertexX.length];
   private static final float[] cameraRelativeVertexZ = new float[cameraRelativeVertexX.length];
   private static final WingRenderSink MAPPER = new WingRenderSink((firstVertex, secondVertex, thirdVertex, fourthVertex, firstColor, secondColor, thirdColor, fourthColor) -> {}, 0, 0, 1.0, 0.0, false);

   private CosmeticFx() {
   }

   public static int wingStyle(String styleName) {
      return indexOf(WING_STYLES, styleName);
   }

   public static int hatStyle(String styleName) {
      return indexOf(HAT_STYLES, styleName);
   }

   public static void wings(
      int styleIndex,
      double[] wingAnchor,
      double horizontalAxisX,
      double horizontalAxisZ,
      double forwardAxisX,
      double forwardAxisZ,
      double wingScale,
      double flapAngle,
      double foldAngle,
      float[] primaryColor,
      float[] secondaryColor,
      float opacity,
      boolean throughWalls,
      float animationTime
   ) {
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      WorldFx.begin();

      for (int sideIndex = 0; sideIndex < 2; sideIndex++) {
         double sideAxisX = sideIndex == 0 ? horizontalAxisX : -horizontalAxisX;
         double sideAxisZ = sideIndex == 0 ? horizontalAxisZ : -horizontalAxisZ;
         MAPPER.configureWingTransform(wingAnchor, sideAxisX, sideAxisZ, forwardAxisX, forwardAxisZ, 1.0, flapAngle, foldAngle, sideIndex);

         for (int gridRow = 0; gridRow <= WING_V_SEGMENTS; gridRow++) {
            for (int gridColumn = 0; gridColumn <= WING_U_SEGMENTS; gridColumn++) {
               double u = -0.1 + 1.35 * gridColumn / WING_U_SEGMENTS;
               double v = -0.45 + 1.73 * gridRow / WING_V_SEGMENTS;
               double localX = u * wingScale;
               double localY = (v - 0.62) * wingScale;
               double localZ = wingScale * (0.22 * u * u + 0.04 * u * (v - 0.62));
               double[] worldPosition = MAPPER.transformPosition(new double[]{localX, localY, localZ});
               int vertexIndex = gridRow * (WING_U_SEGMENTS + 1) + gridColumn;
               cameraRelativeVertexX[vertexIndex] = (float)(worldPosition[0] - cameraPosition.x);
               cameraRelativeVertexY[vertexIndex] = (float)(worldPosition[1] - cameraPosition.y);
               cameraRelativeVertexZ[vertexIndex] = (float)(worldPosition[2] - cameraPosition.z);
            }
         }

         for (int cellRow = 0; cellRow < WING_V_SEGMENTS; cellRow++) {
            for (int cellColumn = 0; cellColumn < WING_U_SEGMENTS; cellColumn++) {
               int topLeftIndex = cellRow * (WING_U_SEGMENTS + 1) + cellColumn;
               int topRightIndex = topLeftIndex + 1;
               int bottomLeftIndex = topLeftIndex + WING_U_SEGMENTS + 1;
               int bottomRightIndex = bottomLeftIndex + 1;
               float topLeftU = (float)(-0.1 + 1.35 * cellColumn / WING_U_SEGMENTS);
               float topRightU = (float)(-0.1 + 1.35 * (cellColumn + 1) / WING_U_SEGMENTS);
               float topV = (float)(-0.45 + 1.73 * cellRow / WING_V_SEGMENTS);
               float bottomV = (float)(-0.45 + 1.73 * (cellRow + 1) / WING_V_SEGMENTS);
               emitWingVertex(topLeftIndex, topLeftU, topV, primaryColor, opacity, sideIndex);
               emitWingVertex(topRightIndex, topRightU, topV, primaryColor, opacity, sideIndex);
               emitWingVertex(bottomRightIndex, topRightU, bottomV, primaryColor, opacity, sideIndex);
               emitWingVertex(topLeftIndex, topLeftU, topV, primaryColor, opacity, sideIndex);
               emitWingVertex(bottomRightIndex, topRightU, bottomV, primaryColor, opacity, sideIndex);
               emitWingVertex(bottomLeftIndex, topLeftU, bottomV, primaryColor, opacity, sideIndex);
            }
         }
      }

      flush("wings", throughWalls, styleIndex, secondaryColor, animationTime, 0.0F);
   }

   private static void emitWingVertex(int vertexIndex, float u, float v, float[] color, float opacity, int wingSide) {
      WorldFx.vertex(cameraRelativeVertexX[vertexIndex], cameraRelativeVertexY[vertexIndex], cameraRelativeVertexZ[vertexIndex], u, v, color[0], color[1], color[2], opacity, wingSide, 0.37F);
   }

   public static void hat(
      int styleIndex,
      need.clarity.modules.visual.cosmetics.CosmeticTransform transform,
      double scale,
      float[] primaryColor,
      float[] secondaryColor,
      float opacity,
      boolean throughWalls,
      float animationTime,
      float spin,
      boolean animate
   ) {
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      double[] rightAxis = new double[]{transform.xAxisX, transform.xAxisY, transform.xAxisZ};
      double[] upAxis = new double[]{transform.yAxisX, transform.yAxisY, transform.yAxisZ};
      double[] forwardAxis = new double[]{transform.zAxisX, transform.zAxisY, transform.zAxisZ};
      double bobOffset = animate ? 0.03 * Math.sin(animationTime * 2.0) * scale : 0.0;
      WorldFx.begin();
      switch (styleIndex) {
         case 0:
            double[] haloCenter = transform.transformPosition(0.0, 0.3 * scale + bobOffset, 0.0);
            double haloRadius = 0.36 * scale;
            quad(cameraPosition, haloCenter, rightAxis, forwardAxis, haloRadius, haloRadius, 0.0F, 0.0F, primaryColor, opacity);
            break;
         case 1:
            double[] orbitCenter = transform.transformPosition(0.0, -0.234, 0.0);
            double ringRadius = 0.52 * scale;

            for (int ringIndex = 0; ringIndex < 2; ringIndex++) {
               double ringAngle = animationTime * 0.35 + ringIndex * Math.PI * 0.5;
               double ringTilt = ringIndex == 0 ? 0.55 : -0.55;
               double[] ringRadialAxis = add(mul(rightAxis, Math.cos(ringAngle)), mul(forwardAxis, Math.sin(ringAngle)));
               double[] ringTangentAxis = add(mul(rightAxis, -Math.sin(ringAngle)), mul(forwardAxis, Math.cos(ringAngle)));
               double[] ringNormal = add(mul(ringRadialAxis, Math.cos(ringTilt)), mul(upAxis, Math.sin(ringTilt)));
               quad(cameraPosition, orbitCenter, ringNormal, ringTangentAxis, ringRadius, ringRadius, ringIndex, ringIndex == 0 ? 1.0F : -1.0F, primaryColor, opacity);
            }
            break;
         case 2:
            double[] crownBaseCenter = transform.transformPosition(0.0, -0.05 * scale, 0.0);
            double crownRadius = 0.25 * scale;
            byte unusedSegmentCount = 24;

            for (int segmentIndex = 0; segmentIndex < 24; segmentIndex++) {
               double segmentAngle = (Math.PI * 2) * segmentIndex / 24;
               double nextSegmentAngle = (Math.PI * 2) * (segmentIndex + 1) / 24;
               double[] segmentDirection = add(mul(rightAxis, Math.cos(segmentAngle)), mul(forwardAxis, Math.sin(segmentAngle)));
               double[] nextSegmentDirection = add(mul(rightAxis, Math.cos(nextSegmentAngle)), mul(forwardAxis, Math.sin(nextSegmentAngle)));
               double[] baseSegmentPoint = add(crownBaseCenter, mul(segmentDirection, crownRadius));
               double[] nextBaseSegmentPoint = add(crownBaseCenter, mul(nextSegmentDirection, crownRadius));
               double crownLiftScale = 1.15;
               double[] raisedSegmentPoint = add(add(crownBaseCenter, mul(segmentDirection, crownRadius * 1.138)), mul(upAxis, 0.24 * scale * 1.15));
               double[] nextRaisedSegmentPoint = add(add(crownBaseCenter, mul(nextSegmentDirection, crownRadius * 1.138)), mul(upAxis, 0.24 * scale * 1.15));
               float segmentStartU = (float)segmentIndex / 24;
               float segmentEndU = (float)(segmentIndex + 1) / 24;
               tri(cameraPosition, baseSegmentPoint, segmentStartU, 0.0F, nextBaseSegmentPoint, segmentEndU, 0.0F, nextRaisedSegmentPoint, segmentEndU, 1.15F, primaryColor, opacity, 0.0F);
               tri(cameraPosition, baseSegmentPoint, segmentStartU, 0.0F, nextRaisedSegmentPoint, segmentEndU, 1.15F, raisedSegmentPoint, segmentStartU, 1.15F, primaryColor, opacity, 0.0F);
            }
            break;
         case 3:
            for (byte earSide = -1; earSide <= 1; earSide += 2) {
               double earAngle = 0.28 * earSide;
               double[] earNormal = add(mul(upAxis, Math.cos(earAngle)), mul(rightAxis, Math.sin(earAngle)));
               double[] secondaryAxis = add(mul(rightAxis, Math.cos(earAngle)), mul(upAxis, -Math.sin(earAngle)));
               double[] earCenter = add(transform.transformPosition(earSide * 0.15 * scale, 0.0, -0.02 * scale), mul(earNormal, 0.12 * scale));
               double[] earWidthAxis = mul(secondaryAxis, earSide);
               quad(cameraPosition, earCenter, earWidthAxis, earNormal, 0.12 * scale, 0.13 * scale, 0.0F, 0.0F, primaryColor, opacity);
            }
      }

      flush("hats", throughWalls, styleIndex, secondaryColor, animationTime, spin);
   }

   private static void flush(String effectName, boolean throughWalls, int styleIndex, float[] secondaryColor, float animationTime, float spin) {
      WorldFx.flush(effectName, throughWalls, shader -> {
         shader.setUniform1f("uTime", animationTime);
         shader.setUniform1i("uStyle", styleIndex);
         shader.setUniform3f("uColor2", secondaryColor[0], secondaryColor[1], secondaryColor[2]);
         shader.setUniform1f("uSpin", spin);
      });
   }

   private static void quad(
      Vec3 cameraPosition, double[] center, double[] horizontalAxis, double[] verticalAxis, double halfWidth, double halfHeight, float firstEffectAttribute, float secondEffectAttribute, float[] color, float opacity
   ) {
      double expansionScale = 1.35;
      halfWidth *= expansionScale;
      halfHeight *= expansionScale;
      float vertexScale = (float)expansionScale;
      double[] topLeft = add(add(center, mul(horizontalAxis, -halfWidth)), mul(verticalAxis, -halfHeight));
      double[] topRight = add(add(center, mul(horizontalAxis, halfWidth)), mul(verticalAxis, -halfHeight));
      double[] bottomRight = add(add(center, mul(horizontalAxis, halfWidth)), mul(verticalAxis, halfHeight));
      double[] bottomLeft = add(add(center, mul(horizontalAxis, -halfWidth)), mul(verticalAxis, halfHeight));
      tri(cameraPosition, topLeft, -vertexScale, -vertexScale, topRight, vertexScale, -vertexScale, bottomRight, vertexScale, vertexScale, color, opacity, firstEffectAttribute, secondEffectAttribute);
      tri(cameraPosition, topLeft, -vertexScale, -vertexScale, bottomRight, vertexScale, vertexScale, bottomLeft, -vertexScale, vertexScale, color, opacity, firstEffectAttribute, secondEffectAttribute);
   }

   private static void tri(
      Vec3 cameraPosition,
      double[] firstPosition,
      float firstU,
      float firstV,
      double[] secondPosition,
      float secondU,
      float secondV,
      double[] thirdPosition,
      float thirdU,
      float thirdV,
      float[] color,
      float opacity,
      float firstEffectAttribute
   ) {
      tri(cameraPosition, firstPosition, firstU, firstV, secondPosition, secondU, secondV, thirdPosition, thirdU, thirdV, color, opacity, firstEffectAttribute, 0.0F);
   }

   private static void tri(
      Vec3 cameraPosition,
      double[] firstPosition,
      float firstU,
      float firstV,
      double[] secondPosition,
      float secondU,
      float secondV,
      double[] thirdPosition,
      float thirdU,
      float thirdV,
      float[] color,
      float opacity,
      float firstEffectAttribute,
      float secondEffectAttribute
   ) {
      vert(cameraPosition, firstPosition, firstU, firstV, color, opacity, firstEffectAttribute, secondEffectAttribute);
      vert(cameraPosition, secondPosition, secondU, secondV, color, opacity, firstEffectAttribute, secondEffectAttribute);
      vert(cameraPosition, thirdPosition, thirdU, thirdV, color, opacity, firstEffectAttribute, secondEffectAttribute);
   }

   private static void vert(Vec3 cameraPosition, double[] worldPosition, float u, float v, float[] color, float opacity, float firstEffectAttribute, float secondEffectAttribute) {
      WorldFx.vertex((float)(worldPosition[0] - cameraPosition.x), (float)(worldPosition[1] - cameraPosition.y), (float)(worldPosition[2] - cameraPosition.z), u, v, color[0], color[1], color[2], opacity, firstEffectAttribute, secondEffectAttribute);
   }

   private static double[] add(double[] first, double[] second) {
      return new double[]{first[0] + second[0], first[1] + second[1], first[2] + second[2]};
   }

   private static double[] mul(double[] vector, double scale) {
      return new double[]{vector[0] * scale, vector[1] * scale, vector[2] * scale};
   }

   private static int indexOf(String[] styles, String styleName) {
      if (styleName != null) {
         for (int styleIndex = 0; styleIndex < styles.length; styleIndex++) {
            if (styles[styleIndex].equalsIgnoreCase(styleName)) {
               return styleIndex;
            }
         }
      }

      return -1;
   }

   public static float[] rgb(int rgb) {
      return new float[]{(rgb >> 16 & 0xFF) / 255.0F, (rgb >> 8 & 0xFF) / 255.0F, (rgb & 0xFF) / 255.0F};
   }
}
