package need.clarity.modules.visual.cosmetics.target_esp;

public final class HexShieldRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   static final int a = 92;
   private static final double b = Math.sqrt(3.0);
   private static final double c = 0.12;
   private static final double d = 0.3;
   private static final double e = 0.011;
   private static final int f = 12;
   private final TargetEffectSettings g;

   public HexShieldRenderer() {
      this(TargetEffectSettings.defaults());
   }

   public HexShieldRenderer(TargetEffectSettings effectSettings) {
      this.g = effectSettings;
   }

   static TargetEffectGrid createGrid(double outerRadius, double shieldHeight) {
      double circumference = (Math.PI * 2) * outerRadius;
      double candidateArcLength = Math.max(0.26, Math.sqrt(circumference * shieldHeight / 79.672));

      for (int iteration = 0; iteration < 60; iteration++) {
         int halfSegmentCount = (int)Math.round(circumference / candidateArcLength / 2.0);
         int segmentCount = 2 * halfSegmentCount;
         int columnCount = Math.max(8, segmentCount);
         double angularStep = circumference / columnCount;
         double hexRadius = angularStep / b;
         double rowSpacingMultiplier = 1.5;
         double hexRadiusForRows = hexRadius;
         double rowStep = rowSpacingMultiplier * hexRadiusForRows;
         int calculatedRowCount = (int)Math.ceil(shieldHeight / rowStep);
         int rowCount = Math.max(3, calculatedRowCount);
         if (columnCount * rowCount <= 96) {
            return new TargetEffectGrid(columnCount, rowCount, angularStep);
         }

         candidateArcLength *= 1.06;
      }

      double fallbackAngularStep = circumference / 8.0;
      return new TargetEffectGrid(8, 3, fallbackAngularStep);
   }

   private static double a(double value) {
      double absoluteValue = Math.min(1.0, Math.abs(value));
      return 1.0 - 0.3 * absoluteValue * absoluteValue * absoluteValue;
   }

   @Override
   public void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext context) {
      if (!context.animate) {
         double unusedAnimationValue = 0.0;
      }

      double ageProgress = this.g.ageProgress();
      double outerRadius = this.g.horizontalExtent() + 0.3;
      double shieldHalfHeight = this.g.verticalExtent() + 0.15;
      TargetEffectGrid grid = createGrid(outerRadius, shieldHalfHeight * 2.0);
      int columnCount = grid.columns();
      int rowCount = grid.rows();
      double angularStep = grid.cell();
      double hexRadius = angularStep / b;
      double rowStep = 2.0 * shieldHalfHeight / rowCount;
      double rowStaggerScale = rowStep / (1.5 * hexRadius);
      TargetEffectContext effectContext = new TargetEffectContext(context, outerRadius, shieldHalfHeight, ageProgress);
      TargetEffectContext gridContext = effectContext;
      context.pushTransform();
      context.scaleTransform(0.78 + 0.22 * ageProgress);
      context.rotateY((Math.PI * 2) * this.g.phase() * 0.35);
      double[] hexVertexOffsetX = new double[6];
      double[] hexVertexOffsetZ = new double[6];

      for (int vertexIndex = 0; vertexIndex < 6; vertexIndex++) {
         double vertexAngle = (Math.PI / 2) + vertexIndex * Math.PI / 3.0;
         hexVertexOffsetX[vertexIndex] = hexRadius * Math.cos(vertexAngle);
         hexVertexOffsetZ[vertexIndex] = hexRadius * Math.sin(vertexAngle) * rowStaggerScale;
      }

      for (byte rowIndex = 0; rowIndex < rowCount; rowIndex += 1) {
         double rowCenterY = -shieldHalfHeight + (rowIndex + 0.5) * rowStep;

         for (int columnIndex = 0; columnIndex < columnCount; columnIndex++) {
            double columnCenterX = (columnIndex + 0.5 * (rowIndex & 1)) * angularStep;
            int tileIndex = rowIndex * columnCount + columnIndex;
            double[][] outerHexVertices = new double[6][];
            double[][] innerHexVertices = new double[6][];

            for (int vertexIndex = 0; vertexIndex < 6; vertexIndex++) {
               outerHexVertices[vertexIndex] = a(gridContext, columnCenterX + hexVertexOffsetX[vertexIndex], rowCenterY + hexVertexOffsetZ[vertexIndex], outerRadius, shieldHalfHeight, 1.004);
               innerHexVertices[vertexIndex] = a(gridContext, columnCenterX + hexVertexOffsetX[vertexIndex] * 0.88, rowCenterY + hexVertexOffsetZ[vertexIndex] * 0.88, outerRadius, shieldHalfHeight, 1.0);
            }

            double[] tileCenter = a(gridContext, columnCenterX, rowCenterY, outerRadius, shieldHalfHeight, 1.0);
            TargetEffectVertex centerVertex = gridContext.createVertex(tileCenter, tileIndex);
            int[] vertexIndices = new int[6];

            for (int vertexIndex = 0; vertexIndex < 6; vertexIndex++) {
               vertexIndices[vertexIndex] = gridContext.colorForGridFace(gridContext.createVertex(innerHexVertices[vertexIndex], tileIndex), centerVertex);
            }

            context.drawQuad(innerHexVertices[0], innerHexVertices[1], innerHexVertices[2], innerHexVertices[3], vertexIndices[0], vertexIndices[1], vertexIndices[2], vertexIndices[3]);
            context.drawQuad(innerHexVertices[3], innerHexVertices[4], innerHexVertices[5], innerHexVertices[0], vertexIndices[3], vertexIndices[4], vertexIndices[5], vertexIndices[0]);
            this.a(context, gridContext, outerHexVertices[0], outerHexVertices[1]);
            this.a(context, gridContext, outerHexVertices[5], outerHexVertices[0]);
            this.a(context, gridContext, outerHexVertices[4], outerHexVertices[5]);
            if (rowIndex == 0) {
               this.a(context, gridContext, outerHexVertices[2], outerHexVertices[3]);
               this.a(context, gridContext, outerHexVertices[3], outerHexVertices[4]);
            }
         }
      }

      this.a(context, gridContext, shieldHalfHeight, outerRadius);
      this.a(context, gridContext, -shieldHalfHeight, outerRadius);
      context.popTransform();
   }

   private static double[] a(TargetEffectContext effectContext, double angleDistance, double height, double radius, double heightLimit, double radiusScale) {
      double clampedHeight = Math.max(-heightLimit, Math.min(heightLimit, height));
      double angle = angleDistance / radius;
      double scaledRadius = radius * a(clampedHeight / heightLimit) * radiusScale;
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(scaledRadius * Math.cos(angle), clampedHeight, scaledRadius * Math.sin(angle));
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, TargetEffectContext effectContext, double[] outerPoint, double[] innerPoint) {
      double[] edgeMidpoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a((outerPoint[0] + innerPoint[0]) * 0.5, 0.0, (outerPoint[2] + innerPoint[2]) * 0.5);
      double[] edgeVector = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(innerPoint, outerPoint);
      double[] edgeNormal = need.clarity.modules.visual.cosmetics.CosmeticGeometry.c(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(edgeMidpoint), edgeVector);
      double normalLength = Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(edgeNormal, edgeNormal));
      if (!(normalLength < 1.0E-9)) {
         double normalOffsetScale = 0.011 / normalLength;
         double[] normalOffset = new double[3];
         double offsetX = edgeNormal[0] * normalOffsetScale;
         normalOffset[0] = offsetX;
         double offsetY = edgeNormal[1] * normalOffsetScale;
         normalOffset[1] = offsetY;
         double offsetZ = edgeNormal[2] * normalOffsetScale;
         normalOffset[2] = offsetZ;
         TargetEffectVertex outerVertex = effectContext.createVertex(outerPoint, -1);
         TargetEffectVertex innerVertex = effectContext.createVertex(innerPoint, -1);
         TargetEffectVertex outerVertexForIndex = outerVertex;
         int outerVertexIndex = effectContext.colorForSurfaceVertex(outerVertexForIndex);
         int innerVertexIndex = effectContext.colorForSurfaceVertex(innerVertex);
         renderContext.drawQuad(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(outerPoint, normalOffset[0], normalOffset[1], normalOffset[2]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(outerPoint, -normalOffset[0], -normalOffset[1], -normalOffset[2]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(innerPoint, -normalOffset[0], -normalOffset[1], -normalOffset[2]),
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(innerPoint, normalOffset[0], normalOffset[1], normalOffset[2]),
            outerVertexIndex,
            outerVertexIndex,
            innerVertexIndex,
            innerVertexIndex
         );
      }
   }

   private void a(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, TargetEffectContext effectContext, double height, double radius) {
      double outerRadius = radius * a(1.0) * 1.004;
      double[] previousPoint = null;
      TargetEffectVertex centerVertex = effectContext.createVertex(need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, height, 0.0), -1);
      int centerVertexIndex = effectContext.colorForWavePass(centerVertex, true);

      for (int segmentIndex = 0; segmentIndex <= 12; segmentIndex++) {
         double angle = (Math.PI * 2) * segmentIndex / 12.0;
         double[] currentPoint = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(outerRadius * Math.cos(angle), height, outerRadius * Math.sin(angle));
         if (previousPoint != null) {
            TargetEffectVertex currentPointVertex = effectContext.createVertex(currentPoint, -1);
            TargetEffectVertex previousPointVertex = effectContext.createVertex(previousPoint, -1);
            double[] triangleCenter = need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(0.0, height, 0.0);
            int previousVertexIndex = effectContext.colorForWavePass(previousPointVertex, false);
            TargetEffectVertex currentPointVertexForIndex = currentPointVertex;
            int currentVertexIndex = effectContext.colorForWavePass(currentPointVertexForIndex, false);
            renderContext.drawTriangle(triangleCenter, previousPoint, currentPoint, centerVertexIndex, previousVertexIndex, currentVertexIndex);
            this.a(renderContext, effectContext, previousPoint, currentPoint);
         }

         previousPoint = currentPoint;
      }
   }
}
