package need.clarity.modules.visual.cosmetics.aura;

public final class AuraIcosphereRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final double a = 1.3;
   private static final double b = 3.2;
   private static final double c = 0.013;
   private final AuraIcosphereSettings d;

   public AuraIcosphereRenderer() {
      this(AuraIcosphereSettings.defaults());
   }

   public AuraIcosphereRenderer(AuraIcosphereSettings settings) {
      this.d = settings;
   }

   public static int a(int subdivisionLevel) {
      return IcosphereTopology.a(subdivisionLevel).a();
   }

   public static int[] b(int subdivisionLevel) {
      IcosphereTopology topology = IcosphereTopology.a(subdivisionLevel);
      int[] faceIncidenceCounts = new int[topology.f.length];
      int minimumFacesPerVertex = 99;
      int maximumFacesPerVertex = 0;

      for (int[] adjacentFaces : topology.d) {
         minimumFacesPerVertex = Math.min(minimumFacesPerVertex, adjacentFaces.length);
         maximumFacesPerVertex = Math.max(maximumFacesPerVertex, adjacentFaces.length);

         for (int adjacentFaceIndex : adjacentFaces) {
            int updatedIncidenceCount = faceIncidenceCounts[adjacentFaceIndex] + 1;
            faceIncidenceCounts[adjacentFaceIndex] = updatedIncidenceCount;
         }
      }

      int nonTriangularFaceCount = 0;
      int[] faceCounts = faceIncidenceCounts;
      int faceCount = faceIncidenceCounts.length;

      for (int index = 0; index < faceCount; index++) {
         if (faceCounts[index] != 3) {
            nonTriangularFaceCount++;
         }
      }

      int[] meshStatistics = new int[7];
      int vertexCount = topology.c.length;
      meshStatistics[0] = vertexCount;
      int triangleCount = topology.f.length;
      meshStatistics[1] = triangleCount;
      int edgeCount = topology.g.length;
      meshStatistics[2] = edgeCount;
      int estimatedDrawCount = topology.b();
      meshStatistics[3] = estimatedDrawCount;
      meshStatistics[4] = minimumFacesPerVertex;
      meshStatistics[5] = maximumFacesPerVertex;
      meshStatistics[6] = nonTriangularFaceCount;
      return meshStatistics;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      IcosphereTopology topology = IcosphereTopology.a(this.d.frequency());
      AuraIcosphereSettings settings = this.d;
      AuraIcosphereState createdState = new AuraIcosphereState(renderContext, settings);
      AuraIcosphereState renderState = createdState;
      AuraIcosphereVertex[] faceCenterVertices = new AuraIcosphereVertex[topology.f.length];

      for (int faceCenterIndex = 0; faceCenterIndex < faceCenterVertices.length; faceCenterIndex++) {
         faceCenterVertices[faceCenterIndex] = renderState.a(topology.f[faceCenterIndex], 1.004);
      }

      for (int[] adjacentFaceIndices : topology.g) {
         AuraIcosphereVertex firstFaceCenter = faceCenterVertices[adjacentFaceIndices[0]];
         AuraIcosphereVertex secondFaceCenter = faceCenterVertices[adjacentFaceIndices[1]];
         double[] directionSum = new double[3];
         double directionSumX = topology.f[adjacentFaceIndices[0]][0] + topology.f[adjacentFaceIndices[1]][0];
         directionSum[0] = directionSumX;
         double directionSumY = topology.f[adjacentFaceIndices[0]][1] + topology.f[adjacentFaceIndices[1]][1];
         directionSum[1] = directionSumY;
         double directionSumZ = topology.f[adjacentFaceIndices[0]][2] + topology.f[adjacentFaceIndices[1]][2];
         directionSum[2] = directionSumZ;
         double[] edgeTangent = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(directionSum), need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(secondFaceCenter.a, firstFaceCenter.a)
         );
         double edgeTangentLength = Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.dotProduct(edgeTangent, edgeTangent));
         if (!(edgeTangentLength < 1.0E-9)) {
            double edgeOffsetScale = 0.013 / edgeTangentLength;
            double[] edgeOffset = new double[3];
            double edgeOffsetX = edgeTangent[0] * edgeOffsetScale;
            edgeOffset[0] = edgeOffsetX;
            double edgeOffsetY = edgeTangent[1] * edgeOffsetScale;
            edgeOffset[1] = edgeOffsetY;
            double edgeOffsetZ = edgeTangent[2] * edgeOffsetScale;
            edgeOffset[2] = edgeOffsetZ;
            int firstFaceColor = renderState.a(firstFaceCenter);
            int secondFaceColor = renderState.a(secondFaceCenter);
            renderContext.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(firstFaceCenter.a, edgeOffset[0], edgeOffset[1], edgeOffset[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(firstFaceCenter.a, -edgeOffset[0], -edgeOffset[1], -edgeOffset[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(secondFaceCenter.a, -edgeOffset[0], -edgeOffset[1], -edgeOffset[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(secondFaceCenter.a, edgeOffset[0], edgeOffset[1], edgeOffset[2]),
               firstFaceColor,
               firstFaceColor,
               secondFaceColor,
               secondFaceColor
            );
         }
      }

      for (byte vertexIndex = 0; vertexIndex < topology.c.length; vertexIndex += 1) {
         int adjacentFaceCount = topology.d[vertexIndex].length;
         boolean isPentagon;
         if (adjacentFaceCount == 5) {
            isPentagon = true;
         } else {
            isPentagon = false;
         }

         boolean usePentagonHighlight = isPentagon;
         double brightness = renderState.a(vertexIndex, isPentagon);
         AuraIcosphereVertex centerVertex = renderState.a(topology.c[vertexIndex], 0.998);
         int centerColor = renderState.a(centerVertex, brightness, isPentagon);
         AuraIcosphereVertex[] ringVertices = new AuraIcosphereVertex[adjacentFaceCount];
         int[] ringColors = new int[adjacentFaceCount];

         for (int ringVertexIndex = 0; ringVertexIndex < adjacentFaceCount; ringVertexIndex++) {
            ringVertices[ringVertexIndex] = renderState.a(topology.e[vertexIndex][ringVertexIndex], 0.998);
            ringColors[ringVertexIndex] = renderState.a(ringVertices[ringVertexIndex], brightness, usePentagonHighlight);
         }

         byte triangleVertexIndex;
         for (triangleVertexIndex = 0; triangleVertexIndex + 2 <= adjacentFaceCount; triangleVertexIndex += 2) {
            int nextVertexIndex = (triangleVertexIndex + 1) % adjacentFaceCount;
            int nextNextVertexIndex = (triangleVertexIndex + 2) % adjacentFaceCount;
            renderContext.drawQuad(centerVertex.a, ringVertices[triangleVertexIndex].a, ringVertices[nextVertexIndex].a, ringVertices[nextNextVertexIndex].a, centerColor, ringColors[triangleVertexIndex], ringColors[nextVertexIndex], ringColors[nextNextVertexIndex]);
         }

         if (triangleVertexIndex < adjacentFaceCount) {
            renderContext.drawTriangle(centerVertex.a, ringVertices[triangleVertexIndex].a, ringVertices[0].a, centerColor, ringColors[triangleVertexIndex], ringColors[0]);
         }
      }
   }
}
