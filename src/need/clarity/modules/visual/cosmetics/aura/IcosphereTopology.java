package need.clarity.modules.visual.cosmetics.aura;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

final class IcosphereTopology {
   private static final double FULL_ROTATION_RADIANS = Math.PI * 2;
   static final double FACE_INSET_WEIGHT = 0.13;
   final int subdivisionLevel;
   final double[][] unitVertices;
   final int[][] adjacentTrianglesByVertex;
   final double[][][] ringDirectionsByVertex;
   final double[][] triangleCenters;
   final int[][] sharedEdges;
   private static final IcosphereTopology[] topologyCache = new IcosphereTopology[6];

   static synchronized IcosphereTopology cachedForSubdivision(int subdivisionLevel) {
      int boundedSubdivisionLevel = Math.min(5, subdivisionLevel);
      int cacheIndex = Math.max(1, boundedSubdivisionLevel);
      if (topologyCache[cacheIndex] == null) {
         IcosphereTopology[] cachedTopologies = topologyCache;
         IcosphereTopology topology = new IcosphereTopology(cacheIndex);
         cachedTopologies[cacheIndex] = topology;
      }

      return topologyCache[cacheIndex];
   }

   int estimatedDrawCount() {
      return this.unitVertices.length * 3 + this.sharedEdges.length;
   }

   private IcosphereTopology(int subdivisionLevel) {
      this.subdivisionLevel = subdivisionLevel;
      double goldenRatio = (1.0 + Math.sqrt(5.0)) / 2.0;
      double[][] baseVertices = {
         {-1.0, goldenRatio, 0.0},
         {1.0, goldenRatio, 0.0},
         {-1.0, -goldenRatio, 0.0},
         {1.0, -goldenRatio, 0.0},
         {0.0, -1.0, goldenRatio},
         {0.0, 1.0, goldenRatio},
         {0.0, -1.0, -goldenRatio},
         {0.0, 1.0, -goldenRatio},
         {goldenRatio, 0.0, -1.0},
         {goldenRatio, 0.0, 1.0},
         {-goldenRatio, 0.0, -1.0},
         {-goldenRatio, 0.0, 1.0}
      };
      int[][] baseFaces = {
         {0, 11, 5},
         {0, 5, 1},
         {0, 1, 7},
         {0, 7, 10},
         {0, 10, 11},
         {1, 5, 9},
         {5, 11, 4},
         {11, 10, 2},
         {10, 7, 6},
         {7, 1, 8},
         {3, 9, 4},
         {3, 4, 2},
         {3, 2, 6},
         {3, 6, 8},
         {3, 8, 9},
         {4, 9, 5},
         {2, 4, 11},
         {6, 2, 10},
         {8, 6, 7},
         {9, 8, 1}
      };

      for (int vertexIndex = 0; vertexIndex < baseVertices.length; vertexIndex++) {
         baseVertices[vertexIndex] = normalize(baseVertices[vertexIndex]);
      }

      double[] referenceVertex = baseVertices[0];
      double[] horizontalAxis = normalize(crossProduct(referenceVertex, baseVertices[5]));
      double[] verticalAxis = crossProduct(horizontalAxis, referenceVertex);

      for (int vertexIndex = 0; vertexIndex < baseVertices.length; vertexIndex++) {
         double[] vertex = baseVertices[vertexIndex];
         baseVertices[vertexIndex] = new double[] {
            dotProduct(vertex, horizontalAxis),
            dotProduct(vertex, referenceVertex),
            dotProduct(vertex, verticalAxis)
         };
      }

      HashMap<String, Integer> vertexIndexByKey = new HashMap<>();
      ArrayList<double[]> vertices = new ArrayList<>();
      ArrayList<int[]> triangles = new ArrayList<>();

      for (int[] baseFace : baseFaces) {
         int[][] subdivisionGrid = new int[subdivisionLevel + 1][];

         for (int row = 0; row <= subdivisionLevel; row++) {
            subdivisionGrid[row] = new int[subdivisionLevel + 1 - row];

            for (int column = 0; column <= subdivisionLevel - row; column++) {
               double firstVertexWeight = (double)(subdivisionLevel - row - column) / subdivisionLevel;
               double secondVertexWeight = (double)row / subdivisionLevel;
               double thirdVertexWeight = (double)column / subdivisionLevel;
               double[] interpolatedVertex = new double[] {
                  baseVertices[baseFace[0]][0] * firstVertexWeight
                     + baseVertices[baseFace[1]][0] * secondVertexWeight
                     + baseVertices[baseFace[2]][0] * thirdVertexWeight,
                  baseVertices[baseFace[0]][1] * firstVertexWeight
                     + baseVertices[baseFace[1]][1] * secondVertexWeight
                     + baseVertices[baseFace[2]][1] * thirdVertexWeight,
                  baseVertices[baseFace[0]][2] * firstVertexWeight
                     + baseVertices[baseFace[1]][2] * secondVertexWeight
                     + baseVertices[baseFace[2]][2] * thirdVertexWeight
               };
               double[] normalizedVertex = normalize(interpolatedVertex);
               String vertexKey = Math.round(normalizedVertex[0] * 100000.0)
                  + "," + Math.round(normalizedVertex[1] * 100000.0)
                  + "," + Math.round(normalizedVertex[2] * 100000.0);
               Integer vertexIndex = vertexIndexByKey.get(vertexKey);
               if (vertexIndex == null) {
                  vertexIndex = vertices.size();
                  vertices.add(normalizedVertex);
                  vertexIndexByKey.put(vertexKey, vertexIndex);
               }

               subdivisionGrid[row][column] = vertexIndex;
            }
         }

         for (int row = 0; row < subdivisionLevel; row++) {
            for (int column = 0; column < subdivisionLevel - row; column++) {
               int[] firstTriangle = {
                  subdivisionGrid[row][column],
                  subdivisionGrid[row + 1][column],
                  subdivisionGrid[row][column + 1]
               };
               triangles.add(firstTriangle);
               if (row + column < subdivisionLevel - 1) {
                  int[] secondTriangle = {
                     subdivisionGrid[row + 1][column],
                     subdivisionGrid[row + 1][column + 1],
                     subdivisionGrid[row][column + 1]
                  };
                  triangles.add(secondTriangle);
               }
            }
         }
      }

      int triangleCount = triangles.size();
      int vertexCount = vertices.size();
      this.triangleCenters = new double[triangleCount][];
      ArrayList<List<Integer>> trianglesByVertex = new ArrayList<>();

      for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
         ArrayList<Integer> adjacentTriangles = new ArrayList<>();
         trianglesByVertex.add(adjacentTriangles);
      }

      HashMap<Long, int[]> adjacentFacesByEdge = new HashMap<>();

      for (int triangleIndex = 0; triangleIndex < triangleCount; triangleIndex++) {
         int[] triangle = triangles.get(triangleIndex);
         double[] triangleCenterSum = new double[3];

         for (int vertexIndex : triangle) {
            triangleCenterSum[0] = triangleCenterSum[0] + vertices.get(vertexIndex)[0];
            triangleCenterSum[1] = triangleCenterSum[1] + vertices.get(vertexIndex)[1];
            triangleCenterSum[2] = triangleCenterSum[2] + vertices.get(vertexIndex)[2];
            trianglesByVertex.get(vertexIndex).add(triangleIndex);
         }

         this.triangleCenters[triangleIndex] = normalize(triangleCenterSum);

         for (int edgeIndex = 0; edgeIndex < 3; edgeIndex++) {
            int firstVertexIndex = triangle[edgeIndex];
            int secondVertexIndex = triangle[(edgeIndex + 1) % 3];
            long edgeKey = (long)Math.min(firstVertexIndex, secondVertexIndex) << 32
               | Math.max(firstVertexIndex, secondVertexIndex);
            int[] adjacentFaces = adjacentFacesByEdge.get(edgeKey);
            if (adjacentFaces == null) {
               adjacentFacesByEdge.put(edgeKey, new int[]{triangleIndex, -1});
            } else {
               adjacentFaces[1] = triangleIndex;
            }
         }
      }

      ArrayList<int[]> sharedEdges = new ArrayList<>();

      for (int[] adjacentFaces : adjacentFacesByEdge.values()) {
         if (adjacentFaces[1] >= 0) {
            sharedEdges.add(adjacentFaces);
         }
      }

      sharedEdges.sort((firstEdge, secondEdge) -> {
         if (firstEdge[0] != secondEdge[0]) {
            return Integer.compare(firstEdge[0], secondEdge[0]);
         }

         return Integer.compare(firstEdge[1], secondEdge[1]);
      });
      this.sharedEdges = sharedEdges.toArray(new int[0][]);
      this.unitVertices = new double[vertexCount][];
      this.adjacentTrianglesByVertex = new int[vertexCount][];
      this.ringDirectionsByVertex = new double[vertexCount][][];

      for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
         double[] vertex = vertices.get(vertexIndex);
         this.unitVertices[vertexIndex] = vertex;
         double[] referenceDirection;
         if (Math.abs(vertex[1]) < 0.9) {
            referenceDirection = new double[]{0.0, 1.0, 0.0};
         } else {
            referenceDirection = new double[]{1.0, 0.0, 0.0};
         }

         double[] tangentAxis = normalize(crossProduct(vertex, referenceDirection));
         double[] bitangentAxis = crossProduct(vertex, tangentAxis);
         Collection<Integer> adjacentTriangleCollection = trianglesByVertex.get(vertexIndex);
         ArrayList<Integer> adjacentTriangles = new ArrayList<>(adjacentTriangleCollection);
         Comparator<Integer> angularOrder = (firstTriangle, secondTriangle) -> Double.compare(
            faceAngleAroundVertex(this.triangleCenters[firstTriangle], vertex, tangentAxis, bitangentAxis),
            faceAngleAroundVertex(this.triangleCenters[secondTriangle], vertex, tangentAxis, bitangentAxis)
         );
         adjacentTriangles.sort(angularOrder);
         this.adjacentTrianglesByVertex[vertexIndex] = adjacentTriangles.stream().mapToInt(Integer::intValue).toArray();
         this.ringDirectionsByVertex[vertexIndex] = new double[this.adjacentTrianglesByVertex[vertexIndex].length][];

         for (int adjacentTriangleIndex = 0; adjacentTriangleIndex < this.adjacentTrianglesByVertex[vertexIndex].length; adjacentTriangleIndex++) {
            double[] triangleCenter = this.triangleCenters[this.adjacentTrianglesByVertex[vertexIndex][adjacentTriangleIndex]];
            this.ringDirectionsByVertex[vertexIndex][adjacentTriangleIndex] = normalize(new double[] {
               triangleCenter[0] * 0.87 + vertex[0] * 0.13,
               triangleCenter[1] * 0.87 + vertex[1] * 0.13,
               triangleCenter[2] * 0.87 + vertex[2] * 0.13
            });
         }
      }
   }

   private static double faceAngleAroundVertex(double[] faceCenter, double[] vertex, double[] tangentAxis, double[] bitangentAxis) {
      double angle = Math.atan2(dotProduct(faceCenter, bitangentAxis), dotProduct(faceCenter, tangentAxis));
      if (angle < 0.0) {
         angle += Math.PI * 2;
      }

      return angle;
   }

   private static double dotProduct(double[] firstVector, double[] secondVector) {
      return firstVector[0] * secondVector[0]
         + firstVector[1] * secondVector[1]
         + firstVector[2] * secondVector[2];
   }

   private static double[] crossProduct(double[] firstVector, double[] secondVector) {
      return new double[] {
         firstVector[1] * secondVector[2] - firstVector[2] * secondVector[1],
         firstVector[2] * secondVector[0] - firstVector[0] * secondVector[2],
         firstVector[0] * secondVector[1] - firstVector[1] * secondVector[0]
      };
   }

   private static double[] normalize(double[] vector) {
      double vectorLength = Math.sqrt(dotProduct(vector, vector));
      if (vectorLength < 1.0E-12) {
         return new double[]{0.0, 1.0, 0.0};
      }

      return new double[] {
         vector[0] / vectorLength,
         vector[1] / vectorLength,
         vector[2] / vectorLength
      };
   }

   int pentagonVertexCount() {
      return (int)Arrays.stream(this.adjacentTrianglesByVertex).filter(adjacentTriangles -> adjacentTriangles.length == 5).count();
   }
}
