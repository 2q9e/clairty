package need.clarity.modules.visual.cosmetics.target_esp;

public final class OrbitingTrianglesRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   private static final int a = 5;
   private static final int b = 6;
   private static final double c = 0.13;
   private static final double d = Math.sqrt(3.0);
   private final TargetEffectSettings e;

   public OrbitingTrianglesRenderer() {
      this(TargetEffectSettings.defaults());
   }

   public OrbitingTrianglesRenderer(TargetEffectSettings settings) {
      this.e = settings;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      double animationClock;
      if (renderContext.animate) {
         animationClock = renderContext.animationTime;
      } else {
         animationClock = 0.0;
      }

      double animationTime = animationClock;
      double ageProgress = this.e.ageProgress();
      double motionScale = this.e.heightScale();
      double fadeProgress = 1.0 - ageProgress;
      double orbitSpeed = this.e.directionSign();
      double orbitPhase = (Math.PI * 2) * this.e.phase() * 0.6 - fadeProgress * 2.4 * orbitSpeed;
      double triangleScale = TargetEffectMath.clamp(0.42 * motionScale, 0.22, 1.4);
      double baseOrbitRadius = this.e.horizontalExtent() + 0.26 * motionScale + fadeProgress * 1.2 * motionScale;
      double verticalSpread = this.e.verticalExtent() * 0.82;
      double[] cameraPosition = renderContext.getCameraPositionInLocalSpace();
      double cameraScale = renderContext.getRenderScale();

      for (int layerIndex = 0; layerIndex < 5; layerIndex++) {
         double layerProgress = (layerIndex + 0.5) / 5.0;
         double layerBaseY = (layerProgress - 0.5) * 2.0 * verticalSpread;
         double verticalBob;
         if (renderContext.animate) {
            verticalBob = 0.05 * motionScale * Math.sin(animationTime * 1.5 + layerIndex * 1.7);
         } else {
            verticalBob = 0.0;
         }

         double layerY = layerBaseY + verticalBob;
         double radiusBob;
         if (renderContext.animate) {
            radiusBob = 0.04 * motionScale * Math.sin(animationTime * 1.1 + layerIndex * 2.3);
         } else {
            radiusBob = 0.0;
         }

         double orbitRadius = baseOrbitRadius + radiusBob;
         double triangleOrbitAngle = orbitPhase + (Math.PI * 2) * layerIndex / 5.0;
         double triangleRotation = (Math.PI * 2) * this.e.phase() * 1.8 + layerIndex * 1.3;
         int layerColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(renderContext.primaryColor, renderContext.secondaryColor, layerProgress);

         for (byte triangleIndex = 6; triangleIndex >= 0; triangleIndex += -1) {
            double triangleAngle = triangleOrbitAngle - triangleIndex * 0.13 * orbitSpeed;
            double centerX = orbitRadius * Math.cos(triangleAngle);
            double centerZ = orbitRadius * Math.sin(triangleAngle);
            double visibility = ageProgress * TargetEffectMath.cameraVisibility(cameraPosition, centerX, layerY, centerZ, cameraScale);
            if (!(visibility < 0.01)) {
               renderContext.pushTransform();
               renderContext.translate(centerX, layerY, centerZ);
               renderContext.rotateY((Math.PI / 2) - triangleAngle + triangleRotation);
               renderContext.rotateX(0.42);
               if (triangleIndex == 0) {
                  this.a(renderContext, triangleScale, layerColor, layerProgress, visibility, layerIndex);
               } else {
                  a(renderContext, triangleScale * (1.0 - 0.09 * triangleIndex), layerColor, 0.3 * (1.0 - triangleIndex / 7.0) * visibility);
               }

               renderContext.popTransform();
            }
         }
      }
   }

   private static double[][] a(double triangleSize, double verticalDirection) {
      double vertexHeight = triangleSize / d;
      double halfVertexHeight = triangleSize / (2.0 * d);
      double[][] vertices = new double[3][];
      double[] topVertex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, verticalDirection * vertexHeight, 0.0);
      vertices[0] = topVertex;
      double[] leftBottomVertex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(-0.5 * triangleSize, -verticalDirection * halfVertexHeight, 0.0);
      vertices[1] = leftBottomVertex;
      double[] rightBottomVertex = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.5 * triangleSize, -verticalDirection * halfVertexHeight, 0.0);
      vertices[2] = rightBottomVertex;
      return vertices;
   }

   private static void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double triangleSize, int baseColor, double opacity) {
      double[][] triangleVertices = a(triangleSize, 1.0);
      double[] center = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0);
      int faceColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(baseColor, opacity);
      int edgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(baseColor, opacity * 0.2);

      for (int edgeIndex = 0; edgeIndex < 3; edgeIndex++) {
         renderContext.drawTriangle(center, triangleVertices[edgeIndex], triangleVertices[(edgeIndex + 1) % 3], edgeColor, faceColor, faceColor);
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double triangleSize, int baseColor, double layerProgress, double opacity, int orbitIndex) {
      double[][] triangleVertices = a(triangleSize, 1.0);
      double[] center = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, 0.0, 0.0);
      double[] surfaceNormal = new double[3];
      double normalX = 0.0;
      surfaceNormal[0] = normalX;
      double normalY = 0.0;
      surfaceNormal[1] = normalY;
      double normalZ = 1.0;
      surfaceNormal[2] = normalZ;
      double surfaceFacing = Math.pow(renderContext.getCameraAlignment(center, surfaceNormal), 3.0);
      double lightIntensity = 0.75 + 0.25 * TargetEffectMath.animatedPulse(renderContext, 2.4, orbitIndex * 1.9) + 0.35 * surfaceFacing;
      int faceColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(baseColor, 0.35 * surfaceFacing), Math.min(1.0, 0.4 * lightIntensity) * opacity);
      int shadowColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(baseColor, 0.04 * opacity);

      for (int faceIndex = 0; faceIndex < 3; faceIndex++) {
         renderContext.drawTriangle(center, triangleVertices[faceIndex], triangleVertices[(faceIndex + 1) % 3], shadowColor, faceColor, faceColor);
      }

      double outlineWidth = 0.0105 * this.e.heightScale();
      int primaryEdgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(baseColor, 0.3 + 0.45 * surfaceFacing), Math.min(1.0, 0.92 * lightIntensity) * opacity
      );
      int secondaryEdgeColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(baseColor, renderContext.secondaryColor, 0.35), Math.min(1.0, 0.78 * lightIntensity) * opacity);

      for (int edgeIndex = 0; edgeIndex < 3; edgeIndex++) {
         int nextEdgeIndex = (edgeIndex + 1) % 3;
         double[] edgeStart = triangleVertices[edgeIndex];
         double[] edgeEnd = triangleVertices[nextEdgeIndex];
         int edgeStartColor;
         if (edgeIndex == 0) {
            edgeStartColor = primaryEdgeColor;
         } else {
            edgeStartColor = secondaryEdgeColor;
         }

         int edgeEndColor;
         if (nextEdgeIndex == 0) {
            edgeEndColor = primaryEdgeColor;
         } else {
            edgeEndColor = secondaryEdgeColor;
         }

         TargetEffectMath.drawPrismSegment(renderContext, edgeStart, edgeEnd, outlineWidth, edgeStartColor, edgeEndColor, false);
      }

      double[][] innerTriangle = a(triangleSize * 0.44, -1.0);
      int innerTriangleColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(baseColor, 0.65), Math.min(1.0, 0.85 * lightIntensity) * opacity);
      renderContext.drawTriangle(
         innerTriangle[0], innerTriangle[1], innerTriangle[2], innerTriangleColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(innerTriangleColor, 0.8), need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleBrightness(innerTriangleColor, 0.8)
      );
   }
}
