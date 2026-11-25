package need.clarity.modules.visual.player_model;

import java.util.Arrays;

final class PlayerModelMeshBuilder {
   private static final double TWO_PI = Math.PI * 2;
   private double depthOffset = 0.0;
   private int depthOffsetColor = -16119286;
   private final double[] transform = AffineMatrix3x4.identity();
   private float[] vertexPositions = new float[12288];
   private int[] vertexColors = new int[4096];
   private int vertexCount;
   private final double[] quadPositions = new double[12];
   private final double[] quadNormals = new double[12];
   private final int[] quadColors = new int[4];

   void reset() {
      this.vertexCount = 0;
      this.depthOffset = 0.0;
      AffineMatrix3x4.setIdentity(this.transform);
   }

   PlayerModelMesh buildMesh() {
      if (this.vertexCount == 0) {
         this.vertexCount = 0;
         return PlayerModelMesh.EMPTY;
      }

      float[] positions = Arrays.copyOf(this.vertexPositions, this.vertexCount * 3);
      int[] colors = Arrays.copyOf(this.vertexColors, this.vertexCount);
      PlayerModelMesh mesh = new PlayerModelMesh(positions, colors);
      this.vertexCount = 0;
      return mesh;
   }

   void setDepthOffsetColor(int color) {
      this.depthOffsetColor = color;
   }

   void translate(double translateX, double translateY, double translateZ) {
      AffineMatrix3x4.translate(this.transform, translateX, translateY, translateZ);
   }

   void addExpandedAndBaseGeometry(double depthOffset, Runnable geometry) {
      this.depthOffset = depthOffset;

      try {
         geometry.run();
      } catch (Throwable error) {
         this.depthOffset = 0.0;
         throw error;
      }

      this.depthOffset = 0.0;
      geometry.run();
   }

   private void setQuadVertex(int vertexIndex, double positionX, double positionY, double positionZ, double normalX, double normalY, double normalZ, int color) {
      int coordinateOffset = vertexIndex * 3;
      this.quadPositions[coordinateOffset] = positionX;
      this.quadPositions[coordinateOffset + 1] = positionY;
      this.quadPositions[coordinateOffset + 2] = positionZ;
      this.quadNormals[coordinateOffset] = normalX;
      this.quadNormals[coordinateOffset + 1] = normalY;
      this.quadNormals[coordinateOffset + 2] = normalZ;
      this.quadColors[vertexIndex] = color;
   }

   private void emitQuad() {
      double edgeOneX = this.quadPositions[6] - this.quadPositions[0];
      double edgeOneY = this.quadPositions[7] - this.quadPositions[1];
      double edgeOneZ = this.quadPositions[8] - this.quadPositions[2];
      double edgeTwoX = this.quadPositions[9] - this.quadPositions[3];
      double edgeTwoY = this.quadPositions[10] - this.quadPositions[4];
      double edgeTwoZ = this.quadPositions[11] - this.quadPositions[5];
      double faceNormalX = edgeOneY * edgeTwoZ - edgeOneZ * edgeTwoY;
      double faceNormalY = edgeOneZ * edgeTwoX - edgeOneX * edgeTwoZ;
      double faceNormalZ = edgeOneX * edgeTwoY - edgeOneY * edgeTwoX;
      if (!(faceNormalX * faceNormalX + faceNormalY * faceNormalY + faceNormalZ * faceNormalZ < 1.0E-22)) {
         double averageNormalX = this.quadNormals[0] + this.quadNormals[3] + this.quadNormals[6] + this.quadNormals[9];
         double averageNormalY = this.quadNormals[1] + this.quadNormals[4] + this.quadNormals[7] + this.quadNormals[10];
         double averageNormalZ = this.quadNormals[2] + this.quadNormals[5] + this.quadNormals[8] + this.quadNormals[11];
         boolean normalFacesForward = faceNormalX * averageNormalX + faceNormalY * averageNormalY + faceNormalZ * averageNormalZ >= 0.0;
         boolean depthOffsetActive = this.depthOffset > 0.0;
         if (normalFacesForward == depthOffsetActive) {
            this.appendTransformedVertex(0);
            this.appendTransformedVertex(1);
            this.appendTransformedVertex(2);
            this.appendTransformedVertex(3);
         } else {
            this.appendTransformedVertex(0);
            this.appendTransformedVertex(3);
            this.appendTransformedVertex(2);
            this.appendTransformedVertex(1);
         }
      }
   }

   private void appendTransformedVertex(int vertexIndex) {
      if (this.vertexCount == this.vertexColors.length) {
         this.vertexPositions = Arrays.copyOf(this.vertexPositions, this.vertexCount * 6);
         this.vertexColors = Arrays.copyOf(this.vertexColors, this.vertexCount * 2);
      }

      int coordinateOffset = vertexIndex * 3;
      double coordinateX = this.quadPositions[coordinateOffset];
      double coordinateY = this.quadPositions[coordinateOffset + 1];
      double coordinateZ = this.quadPositions[coordinateOffset + 2];
      this.vertexPositions[this.vertexCount * 3] = (float)AffineMatrix3x4.transformX(this.transform, coordinateX, coordinateY, coordinateZ);
      this.vertexPositions[this.vertexCount * 3 + 1] = (float)AffineMatrix3x4.transformY(this.transform, coordinateX, coordinateY, coordinateZ);
      this.vertexPositions[this.vertexCount * 3 + 2] = (float)AffineMatrix3x4.transformZ(this.transform, coordinateX, coordinateY, coordinateZ);
      this.vertexColors[this.vertexCount] = this.depthOffset > 0.0 ? this.depthOffsetColor : this.quadColors[vertexIndex];
      this.vertexCount++;
   }

   void addSphere(double centerX, double centerY, double centerZ, double radius, int longitudeSegments, int latitudeSegments, int color) {
      this.addEllipsoid(centerX, centerY, centerZ, radius, radius, radius, longitudeSegments, latitudeSegments, color);
   }

   void addEllipsoid(
      double centerX,
      double centerY,
      double centerZ,
      double radiusX,
      double radiusY,
      double radiusZ,
      int longitudeSegments,
      int latitudeSegments,
      int color
   ) {
      double offset = this.depthOffset;
      double expandedRadiusX = radiusX + offset;
      double expandedRadiusY = radiusY + offset;
      double expandedRadiusZ = radiusZ + offset;

      for (int latitudeIndex = 0; latitudeIndex < latitudeSegments; latitudeIndex++) {
         double latitudeStart = (-Math.PI / 2) + Math.PI * latitudeIndex / latitudeSegments;
         double latitudeEnd = (-Math.PI / 2) + Math.PI * (latitudeIndex + 1) / latitudeSegments;
         double latitudeStartCos = Math.cos(latitudeStart);
         double latitudeStartSin = Math.sin(latitudeStart);
         double latitudeEndCos = Math.cos(latitudeEnd);
         double latitudeEndSin = Math.sin(latitudeEnd);

         for (int longitudeIndex = 0; longitudeIndex < longitudeSegments; longitudeIndex++) {
            double longitudeStart = longitudeIndex * TWO_PI / longitudeSegments;
            double longitudeEnd = (longitudeIndex + 1) * TWO_PI / longitudeSegments;
            double longitudeStartCos = Math.cos(longitudeStart);
            double longitudeStartSin = Math.sin(longitudeStart);
            double longitudeEndCos = Math.cos(longitudeEnd);
            double longitudeEndSin = Math.sin(longitudeEnd);
            this.setEllipsoidVertex(
               0, centerX, centerY, centerZ, expandedRadiusX, expandedRadiusY, expandedRadiusZ,
               latitudeStartCos, latitudeStartSin, longitudeStartCos, longitudeStartSin, color
            );
            this.setEllipsoidVertex(
               1, centerX, centerY, centerZ, expandedRadiusX, expandedRadiusY, expandedRadiusZ,
               latitudeStartCos, latitudeStartSin, longitudeEndCos, longitudeEndSin, color
            );
            this.setEllipsoidVertex(
               2, centerX, centerY, centerZ, expandedRadiusX, expandedRadiusY, expandedRadiusZ,
               latitudeEndCos, latitudeEndSin, longitudeEndCos, longitudeEndSin, color
            );
            this.setEllipsoidVertex(
               3, centerX, centerY, centerZ, expandedRadiusX, expandedRadiusY, expandedRadiusZ,
               latitudeEndCos, latitudeEndSin, longitudeStartCos, longitudeStartSin, color
            );
            this.emitQuad();
         }
      }
   }

   private void setEllipsoidVertex(
      int vertexIndex,
      double centerX,
      double centerY,
      double centerZ,
      double radiusX,
      double radiusY,
      double radiusZ,
      double latitudeCos,
      double latitudeSin,
      double longitudeCos,
      double longitudeSin,
      int color
   ) {
      double normalX = latitudeCos * longitudeCos;
      double normalZ = latitudeCos * longitudeSin;
      this.setQuadVertex(
         vertexIndex,
         centerX + radiusX * normalX,
         centerY + radiusY * latitudeSin,
         centerZ + radiusZ * normalZ,
         normalX / radiusX,
         latitudeSin / radiusY,
         normalZ / radiusZ,
         color
      );
   }

   void addCylinder(double bottomY, double topY, double radius, int segments, int color) {
      double depthOffset = this.depthOffset;
      double offsetBottomY = bottomY - depthOffset;
      double offsetTopY = topY + depthOffset;
      double expandedRadius = radius + depthOffset;

      for (int segmentIndex = 0; segmentIndex < segments; segmentIndex++) {
         double startAngle = segmentIndex * TWO_PI / segments;
         double endAngle = (segmentIndex + 1) * TWO_PI / segments;
         double startCos = Math.cos(startAngle);
         double startSin = Math.sin(startAngle);
         double endCos = Math.cos(endAngle);
         double endSin = Math.sin(endAngle);
         this.setQuadVertex(0, expandedRadius * startCos, offsetBottomY, expandedRadius * startSin, startCos, 0.0, startSin, color);
         this.setQuadVertex(1, expandedRadius * endCos, offsetBottomY, expandedRadius * endSin, endCos, 0.0, endSin, color);
         this.setQuadVertex(2, expandedRadius * endCos, offsetTopY, expandedRadius * endSin, endCos, 0.0, endSin, color);
         this.setQuadVertex(3, expandedRadius * startCos, offsetTopY, expandedRadius * startSin, startCos, 0.0, startSin, color);
         this.emitQuad();
         this.setQuadVertex(0, 0.0, offsetBottomY, 0.0, 0.0, -1.0, 0.0, color);
         this.setQuadVertex(1, expandedRadius * endCos, offsetBottomY, expandedRadius * endSin, 0.0, -1.0, 0.0, color);
         this.setQuadVertex(2, expandedRadius * startCos, offsetBottomY, expandedRadius * startSin, 0.0, -1.0, 0.0, color);
         this.setQuadVertex(3, expandedRadius * startCos, offsetBottomY, expandedRadius * startSin, 0.0, -1.0, 0.0, color);
         this.emitQuad();
         this.setQuadVertex(0, 0.0, offsetTopY, 0.0, 0.0, 1.0, 0.0, color);
         this.setQuadVertex(1, expandedRadius * startCos, offsetTopY, expandedRadius * startSin, 0.0, 1.0, 0.0, color);
         this.setQuadVertex(2, expandedRadius * endCos, offsetTopY, expandedRadius * endSin, 0.0, 1.0, 0.0, color);
         this.setQuadVertex(3, expandedRadius * endCos, offsetTopY, expandedRadius * endSin, 0.0, 1.0, 0.0, color);
         this.emitQuad();
      }
   }

   void addRibbon(double[][] pathPoints, double ribbonWidth, int color) {
      for (int segmentIndex = 0; segmentIndex + 1 < pathPoints.length; segmentIndex++) {
         double[] start = pathPoints[segmentIndex];
         double[] end = pathPoints[segmentIndex + 1];
         this.setQuadVertex(0, start[0] - ribbonWidth / 2.0, start[1], start[2], 0.0, 0.0, 1.0, color);
         this.setQuadVertex(1, start[0] + ribbonWidth / 2.0, start[1], start[2], 0.0, 0.0, 1.0, color);
         this.setQuadVertex(2, end[0] + ribbonWidth / 2.0, end[1], end[2], 0.0, 0.0, 1.0, color);
         this.setQuadVertex(3, end[0] - ribbonWidth / 2.0, end[1], end[2], 0.0, 0.0, 1.0, color);
         this.emitQuad();
      }
   }
}
