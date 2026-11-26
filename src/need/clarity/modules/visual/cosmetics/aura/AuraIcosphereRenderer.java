package need.clarity.modules.visual.cosmetics.aura;

public final class AuraIcosphereRenderer implements need.clarity.modules.visual.cosmetics.CosmeticRenderer {
   public static final double MAX_RIPPLE_AGE_SECONDS = 1.3;
   private static final double RIPPLE_FRONT_ANGLE_SCALE = 3.2;
   private static final double EDGE_RIBBON_HALF_WIDTH = 0.013;
   private final AuraIcosphereSettings settings;

   public AuraIcosphereRenderer() {
      this(AuraIcosphereSettings.defaults());
   }

   public AuraIcosphereRenderer(AuraIcosphereSettings settings) {
      this.settings = settings;
   }

   public static int estimatedDrawCountForSubdivision(int subdivisionLevel) {
      return IcosphereTopology.cachedForSubdivision(subdivisionLevel).estimatedDrawCount();
   }

   public static int[] topologyStatistics(int subdivisionLevel) {
      IcosphereTopology topology = IcosphereTopology.cachedForSubdivision(subdivisionLevel);
      int[] faceIncidenceCounts = new int[topology.triangleCenters.length];
      int minimumFacesPerVertex = 99;
      int maximumFacesPerVertex = 0;

      for (int[] adjacentFaces : topology.adjacentTrianglesByVertex) {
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
      int vertexCount = topology.unitVertices.length;
      meshStatistics[0] = vertexCount;
      int triangleCount = topology.triangleCenters.length;
      meshStatistics[1] = triangleCount;
      int edgeCount = topology.sharedEdges.length;
      meshStatistics[2] = edgeCount;
      int estimatedDrawCount = topology.pentagonVertexCount();
      meshStatistics[3] = estimatedDrawCount;
      meshStatistics[4] = minimumFacesPerVertex;
      meshStatistics[5] = maximumFacesPerVertex;
      meshStatistics[6] = nonTriangularFaceCount;
      return meshStatistics;
   }

   @Override
   public void render(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext) {
      IcosphereTopology topology = IcosphereTopology.cachedForSubdivision(this.settings.frequency());
      AuraIcosphereSettings settings = this.settings;
      AuraIcosphereState createdState = new AuraIcosphereState(renderContext, settings);
      AuraIcosphereState renderState = createdState;
      AuraIcosphereVertex[] faceCenterVertices = new AuraIcosphereVertex[topology.triangleCenters.length];

      for (int faceCenterIndex = 0; faceCenterIndex < faceCenterVertices.length; faceCenterIndex++) {
         faceCenterVertices[faceCenterIndex] = renderState.createVertex(topology.triangleCenters[faceCenterIndex], 1.004);
      }

      for (int[] adjacentFaceIndices : topology.sharedEdges) {
         AuraIcosphereVertex firstFaceCenter = faceCenterVertices[adjacentFaceIndices[0]];
         AuraIcosphereVertex secondFaceCenter = faceCenterVertices[adjacentFaceIndices[1]];
         double[] directionSum = new double[3];
         double directionSumX = topology.triangleCenters[adjacentFaceIndices[0]][0] + topology.triangleCenters[adjacentFaceIndices[1]][0];
         directionSum[0] = directionSumX;
         double directionSumY = topology.triangleCenters[adjacentFaceIndices[0]][1] + topology.triangleCenters[adjacentFaceIndices[1]][1];
         directionSum[1] = directionSumY;
         double directionSumZ = topology.triangleCenters[adjacentFaceIndices[0]][2] + topology.triangleCenters[adjacentFaceIndices[1]][2];
         directionSum[2] = directionSumZ;
         double[] edgeTangent = need.clarity.modules.visual.cosmetics.CosmeticGeometry.crossProduct(
            need.clarity.modules.visual.cosmetics.CosmeticGeometry.normalize(directionSum), need.clarity.modules.visual.cosmetics.CosmeticGeometry.subtractVectors(secondFaceCenter.position, firstFaceCenter.position)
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
            int firstFaceColor = renderState.faceCenterColor(firstFaceCenter);
            int secondFaceColor = renderState.faceCenterColor(secondFaceCenter);
            renderContext.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(firstFaceCenter.position, edgeOffset[0], edgeOffset[1], edgeOffset[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(firstFaceCenter.position, -edgeOffset[0], -edgeOffset[1], -edgeOffset[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(secondFaceCenter.position, -edgeOffset[0], -edgeOffset[1], -edgeOffset[2]),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.offsetVector(secondFaceCenter.position, edgeOffset[0], edgeOffset[1], edgeOffset[2]),
               firstFaceColor,
               firstFaceColor,
               secondFaceColor,
               secondFaceColor
            );
         }
      }

      for (byte vertexIndex = 0; vertexIndex < topology.unitVertices.length; vertexIndex += 1) {
         int adjacentFaceCount = topology.adjacentTrianglesByVertex[vertexIndex].length;
         boolean isPentagon;
         if (adjacentFaceCount == 5) {
            isPentagon = true;
         } else {
            isPentagon = false;
         }

         boolean usePentagonHighlight = isPentagon;
         double brightness = renderState.vertexBrightness(vertexIndex, isPentagon);
         AuraIcosphereVertex centerVertex = renderState.createVertex(topology.unitVertices[vertexIndex], 0.998);
         int centerColor = renderState.surfaceVertexColor(centerVertex, brightness, isPentagon);
         AuraIcosphereVertex[] ringVertices = new AuraIcosphereVertex[adjacentFaceCount];
         int[] ringColors = new int[adjacentFaceCount];

         for (int ringVertexIndex = 0; ringVertexIndex < adjacentFaceCount; ringVertexIndex++) {
            ringVertices[ringVertexIndex] = renderState.createVertex(topology.ringDirectionsByVertex[vertexIndex][ringVertexIndex], 0.998);
            ringColors[ringVertexIndex] = renderState.surfaceVertexColor(ringVertices[ringVertexIndex], brightness, usePentagonHighlight);
         }

         byte triangleVertexIndex;
         for (triangleVertexIndex = 0; triangleVertexIndex + 2 <= adjacentFaceCount; triangleVertexIndex += 2) {
            int nextVertexIndex = (triangleVertexIndex + 1) % adjacentFaceCount;
            int nextNextVertexIndex = (triangleVertexIndex + 2) % adjacentFaceCount;
            renderContext.drawQuad(centerVertex.position, ringVertices[triangleVertexIndex].position, ringVertices[nextVertexIndex].position, ringVertices[nextNextVertexIndex].position, centerColor, ringColors[triangleVertexIndex], ringColors[nextVertexIndex], ringColors[nextNextVertexIndex]);
         }

         if (triangleVertexIndex < adjacentFaceCount) {
            renderContext.drawTriangle(centerVertex.position, ringVertices[triangleVertexIndex].position, ringVertices[0].position, centerColor, ringColors[triangleVertexIndex], ringColors[0]);
         }
      }
   }
}
