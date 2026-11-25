package need.clarity.modules.visual.player_model;

import java.util.Arrays;

final class PlayerModelMeshBuilder {
   private static final double a = Math.PI * 2;
   private double b = 0.0;
   private int c = -16119286;
   private final double[] d = need.clarity.modules.visual.player_model.AffineMatrix3x4.a();
   private float[] e = new float[12288];
   private int[] f = new int[4096];
   private int g;
   private final double[] h = new double[12];
   private final double[] i = new double[12];
   private final int[] j = new int[4];

   void a() {
      this.g = 0;
      this.b = 0.0;
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(this.d);
   }

   PlayerModelMesh b() {
      if (this.g == 0) {
         this.g = 0;
         return need.clarity.modules.visual.player_model.PlayerModelMesh.a;
      }

      float[] positions = Arrays.copyOf(this.e, this.g * 3);
      int[] colors = Arrays.copyOf(this.f, this.g);
      PlayerModelMesh mesh = new PlayerModelMesh(positions, colors);
      this.g = 0;
      return mesh;
   }

   void a(int color) {
      this.c = color;
   }

   void a(double translateX, double translateY, double translateZ) {
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(this.d, translateX, translateY, translateZ);
   }

   void a(double depthOffset, Runnable geometry) {
      this.b = depthOffset;

      try {
         geometry.run();
      } catch (Throwable error) {
         this.b = 0.0;
         throw error;
      }

      this.b = 0.0;
      geometry.run();
   }

   private void a(int vertexIndex, double x, double y, double z, double normalX, double normalY, double normalZ, int color) {
      int coordinateOffset = vertexIndex * 3;
      this.h[coordinateOffset] = x;
      this.h[coordinateOffset + 1] = y;
      this.h[coordinateOffset + 2] = z;
      this.i[coordinateOffset] = normalX;
      this.i[coordinateOffset + 1] = normalY;
      this.i[coordinateOffset + 2] = normalZ;
      this.j[vertexIndex] = color;
   }

   private void c() {
      double edgeOneX = this.h[6] - this.h[0];
      double edgeOneY = this.h[7] - this.h[1];
      double edgeOneZ = this.h[8] - this.h[2];
      double edgeTwoX = this.h[9] - this.h[3];
      double edgeTwoY = this.h[10] - this.h[4];
      double edgeTwoZ = this.h[11] - this.h[5];
      double faceNormalX = edgeOneY * edgeTwoZ - edgeOneZ * edgeTwoY;
      double faceNormalY = edgeOneZ * edgeTwoX - edgeOneX * edgeTwoZ;
      double faceNormalZ = edgeOneX * edgeTwoY - edgeOneY * edgeTwoX;
      if (!(faceNormalX * faceNormalX + faceNormalY * faceNormalY + faceNormalZ * faceNormalZ < 1.0E-22)) {
         double averageNormalX = this.i[0] + this.i[3] + this.i[6] + this.i[9];
         double averageNormalY = this.i[1] + this.i[4] + this.i[7] + this.i[10];
         double averageNormalZ = this.i[2] + this.i[5] + this.i[8] + this.i[11];
         boolean normalFacesForward = faceNormalX * averageNormalX + faceNormalY * averageNormalY + faceNormalZ * averageNormalZ >= 0.0;
         boolean depthOffsetActive = this.b > 0.0;
         if (normalFacesForward == depthOffsetActive) {
            this.b(0);
            this.b(1);
            this.b(2);
            this.b(3);
         } else {
            this.b(0);
            this.b(3);
            this.b(2);
            this.b(1);
         }
      }
   }

   private void b(int vertexIndex) {
      if (this.g == this.f.length) {
         this.e = Arrays.copyOf(this.e, this.g * 6);
         this.f = Arrays.copyOf(this.f, this.g * 2);
      }

      int coordinateOffset = vertexIndex * 3;
      double x = this.h[coordinateOffset];
      double y = this.h[coordinateOffset + 1];
      double z = this.h[coordinateOffset + 2];
      this.e[this.g * 3] = (float)need.clarity.modules.visual.player_model.AffineMatrix3x4.c(this.d, x, y, z);
      this.e[this.g * 3 + 1] = (float)need.clarity.modules.visual.player_model.AffineMatrix3x4.d(this.d, x, y, z);
      this.e[this.g * 3 + 2] = (float)need.clarity.modules.visual.player_model.AffineMatrix3x4.e(this.d, x, y, z);
      this.f[this.g] = this.b > 0.0 ? this.c : this.j[vertexIndex];
      this.g++;
   }

   void a(double centerX, double centerY, double centerZ, double radius, int longitudeSegments, int latitudeSegments, int color) {
      this.a(centerX, centerY, centerZ, radius, radius, radius, longitudeSegments, latitudeSegments, color);
   }

   void a(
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
      double offset = this.b;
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
            double longitudeStart = longitudeIndex * (Math.PI * 2) / longitudeSegments;
            double longitudeEnd = (longitudeIndex + 1) * (Math.PI * 2) / longitudeSegments;
            double longitudeStartCos = Math.cos(longitudeStart);
            double longitudeStartSin = Math.sin(longitudeStart);
            double longitudeEndCos = Math.cos(longitudeEnd);
            double longitudeEndSin = Math.sin(longitudeEnd);
            this.a(
               0, centerX, centerY, centerZ, expandedRadiusX, expandedRadiusY, expandedRadiusZ,
               latitudeStartCos, latitudeStartSin, longitudeStartCos, longitudeStartSin, color
            );
            this.a(
               1, centerX, centerY, centerZ, expandedRadiusX, expandedRadiusY, expandedRadiusZ,
               latitudeStartCos, latitudeStartSin, longitudeEndCos, longitudeEndSin, color
            );
            this.a(
               2, centerX, centerY, centerZ, expandedRadiusX, expandedRadiusY, expandedRadiusZ,
               latitudeEndCos, latitudeEndSin, longitudeEndCos, longitudeEndSin, color
            );
            this.a(
               3, centerX, centerY, centerZ, expandedRadiusX, expandedRadiusY, expandedRadiusZ,
               latitudeEndCos, latitudeEndSin, longitudeStartCos, longitudeStartSin, color
            );
            this.c();
         }
      }
   }

   private void a(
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
      this.a(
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

   void a(double bottomY, double topY, double radius, int segments, int color) {
      double depthOffset = this.b;
      double offsetBottomY = bottomY - depthOffset;
      double offsetTopY = topY + depthOffset;
      double expandedRadius = radius + depthOffset;

      for (int segmentIndex = 0; segmentIndex < segments; segmentIndex++) {
         double startAngle = segmentIndex * (Math.PI * 2) / segments;
         double endAngle = (segmentIndex + 1) * (Math.PI * 2) / segments;
         double startCos = Math.cos(startAngle);
         double startSin = Math.sin(startAngle);
         double endCos = Math.cos(endAngle);
         double endSin = Math.sin(endAngle);
         this.a(0, expandedRadius * startCos, offsetBottomY, expandedRadius * startSin, startCos, 0.0, startSin, color);
         this.a(1, expandedRadius * endCos, offsetBottomY, expandedRadius * endSin, endCos, 0.0, endSin, color);
         this.a(2, expandedRadius * endCos, offsetTopY, expandedRadius * endSin, endCos, 0.0, endSin, color);
         this.a(3, expandedRadius * startCos, offsetTopY, expandedRadius * startSin, startCos, 0.0, startSin, color);
         this.c();
         this.a(0, 0.0, offsetBottomY, 0.0, 0.0, -1.0, 0.0, color);
         this.a(1, expandedRadius * endCos, offsetBottomY, expandedRadius * endSin, 0.0, -1.0, 0.0, color);
         this.a(2, expandedRadius * startCos, offsetBottomY, expandedRadius * startSin, 0.0, -1.0, 0.0, color);
         this.a(3, expandedRadius * startCos, offsetBottomY, expandedRadius * startSin, 0.0, -1.0, 0.0, color);
         this.c();
         this.a(0, 0.0, offsetTopY, 0.0, 0.0, 1.0, 0.0, color);
         this.a(1, expandedRadius * startCos, offsetTopY, expandedRadius * startSin, 0.0, 1.0, 0.0, color);
         this.a(2, expandedRadius * endCos, offsetTopY, expandedRadius * endSin, 0.0, 1.0, 0.0, color);
         this.a(3, expandedRadius * endCos, offsetTopY, expandedRadius * endSin, 0.0, 1.0, 0.0, color);
         this.c();
      }
   }

   void a(double[][] pathPoints, double ribbonWidth, int color) {
      for (int segmentIndex = 0; segmentIndex + 1 < pathPoints.length; segmentIndex++) {
         double[] start = pathPoints[segmentIndex];
         double[] end = pathPoints[segmentIndex + 1];
         this.a(0, start[0] - ribbonWidth / 2.0, start[1], start[2], 0.0, 0.0, 1.0, color);
         this.a(1, start[0] + ribbonWidth / 2.0, start[1], start[2], 0.0, 0.0, 1.0, color);
         this.a(2, end[0] + ribbonWidth / 2.0, end[1], end[2], 0.0, 0.0, 1.0, color);
         this.a(3, end[0] - ribbonWidth / 2.0, end[1], end[2], 0.0, 0.0, 1.0, color);
         this.c();
      }
   }
}
