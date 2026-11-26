package need.clarity.modules.visual.cosmetics;

import java.util.function.DoubleUnaryOperator;

public final class CosmeticGeometry {
   private static final double TWO_PI = Math.PI * 2;

   private CosmeticGeometry() {
   }

   public static CosmeticColorSampler constantColorSampler(int color) {
      return (u, v) -> color;
   }

   public static CosmeticColorSampler verticalColorSampler(int startColor, int endColor) {
      return (u, v) -> CosmeticColorUtils.blendArgb(startColor, endColor, v);
   }

   public static CosmeticColorSampler centerWeightedColorSampler(int startColor, int endColor) {
      return (u, v) -> CosmeticColorUtils.blendArgb(startColor, endColor, 1.0 - Math.abs(2.0 * u - 1.0));
   }

   public static double[] vector3(double x, double y, double z) {
      return new double[]{x, y, z};
   }

   public static double[] interpolateVector(double[] start, double[] end, double amount) {
      return new double[]{
         start[0] + (end[0] - start[0]) * amount,
         start[1] + (end[1] - start[1]) * amount,
         start[2] + (end[2] - start[2]) * amount
      };
   }

   public static double[] offsetVector(double[] vector, double x, double y, double z) {
      return new double[]{vector[0] + x, vector[1] + y, vector[2] + z};
   }

   public static double[] quadraticBezierPoint(double[] start, double[] control, double[] end, double amount) {
      double inverseAmount = 1.0 - amount;
      double startWeight = inverseAmount * inverseAmount;
      double controlWeight = 2.0 * inverseAmount * amount;
      double endWeight = amount * amount;
      return new double[]{
         startWeight * start[0] + controlWeight * control[0] + endWeight * end[0],
         startWeight * start[1] + controlWeight * control[1] + endWeight * end[1],
         startWeight * start[2] + controlWeight * control[2] + endWeight * end[2]
      };
   }

   public static double smoothStep(double amount) {
      double clampedAmount = CosmeticColorUtils.clampUnit(amount);
      return clampedAmount * clampedAmount * (3.0 - 2.0 * clampedAmount);
   }

   public static double seededRandom(int seed) {
      long mixedSeed = seed * -7046029254386353131L;
      long hashedValue = (mixedSeed ^ mixedSeed >>> 29) * -4658895280553007687L;
      return ((hashedValue ^ hashedValue >>> 32) & 16777215L) / 1.6777216E7;
   }

   public static double[] subtractVectors(double[] first, double[] second) {
      return new double[]{first[0] - second[0], first[1] - second[1], first[2] - second[2]};
   }

   public static double dotProduct(double[] first, double[] second) {
      return first[0] * second[0] + first[1] * second[1] + first[2] * second[2];
   }

   public static double[] crossProduct(double[] first, double[] second) {
      return new double[]{
         first[1] * second[2] - first[2] * second[1],
         first[2] * second[0] - first[0] * second[2],
         first[0] * second[1] - first[1] * second[0]
      };
   }

   public static double[] normalize(double[] vector) {
      double length = Math.sqrt(dotProduct(vector, vector));
      if (length < 1.0E-12) {
         return new double[]{0.0, 1.0, 0.0};
      }

      return new double[]{vector[0] / length, vector[1] / length, vector[2] / length};
   }

   private static double[] addScaledVectors(double[] origin, double[] firstAxis, double firstScale, double[] secondAxis, double secondScale) {
      return new double[]{
         origin[0] + firstAxis[0] * firstScale + secondAxis[0] * secondScale,
         origin[1] + firstAxis[1] * firstScale + secondAxis[1] * secondScale,
         origin[2] + firstAxis[2] * firstScale + secondAxis[2] * secondScale
      };
   }

   private static double[][] perpendicularBasis(double[] direction) {
      double[] referenceAxis;
      if (Math.abs(direction[1]) < 0.9) {
         referenceAxis = new double[]{0.0, 1.0, 0.0};
      } else {
         referenceAxis = new double[]{1.0, 0.0, 0.0};
      }

      double[] firstPerpendicular = normalize(crossProduct(direction, referenceAxis));
      double[] secondPerpendicular = crossProduct(direction, firstPerpendicular);
      return new double[][]{firstPerpendicular, secondPerpendicular};
   }

   public static void drawHorizontalRing(CosmeticRenderContext context, double y, double innerRadius, double outerRadius, int segmentCount, CosmeticColorSampler colors) {
      for (int segment = 0; segment < segmentCount; segment++) {
         double startU = (double)segment / segmentCount;
         double endU = (double)(segment + 1) / segmentCount;
         double startAngle = startU * (Math.PI * 2);
         double endAngle = endU * (Math.PI * 2);
         double startCos = Math.cos(startAngle);
         double startSin = Math.sin(startAngle);
         double endCos = Math.cos(endAngle);
         double endSin = Math.sin(endAngle);
         context.drawQuad(
            vector3(innerRadius * startCos, y, innerRadius * startSin),
            vector3(outerRadius * startCos, y, outerRadius * startSin),
            vector3(outerRadius * endCos, y, outerRadius * endSin),
            vector3(innerRadius * endCos, y, innerRadius * endSin),
            colors.at(startU, 0.0),
            colors.at(startU, 1.0),
            colors.at(endU, 1.0),
            colors.at(endU, 0.0)
         );
      }
   }

   public static void drawHorizontalDisk(CosmeticRenderContext context, double y, double radius, int segmentCount, CosmeticColorSampler colors) {
      double[] center = vector3(0.0, y, 0.0);

      for (int segment = 0; segment < segmentCount; segment++) {
         double startU = (double)segment / segmentCount;
         double endU = (double)(segment + 1) / segmentCount;
         context.drawTriangle(
            center,
            vector3(radius * Math.cos(startU * (Math.PI * 2)), y, radius * Math.sin(startU * (Math.PI * 2))),
            vector3(radius * Math.cos(endU * (Math.PI * 2)), y, radius * Math.sin(endU * (Math.PI * 2))),
            colors.at(startU, 0.0),
            colors.at(startU, 1.0),
            colors.at(endU, 1.0)
         );
      }
   }

   public static void drawStarburstDisk(CosmeticRenderContext context, double y, int segmentCount, double firstRadius, double secondRadius, double startAngle, CosmeticColorSampler colors) {
      int triangleCount = segmentCount * 2;
      double[] center = vector3(0.0, y, 0.0);

      for (int triangle = 0; triangle < triangleCount; triangle++) {
         double startTheta = startAngle + Math.PI * triangle / segmentCount;
         double endTheta = startAngle + Math.PI * (triangle + 1) / segmentCount;
         double startRadius = triangle % 2 == 0 ? firstRadius : secondRadius;
         double endRadius = (triangle + 1) % 2 == 0 ? firstRadius : secondRadius;
         context.drawTriangle(
            center,
            vector3(startRadius * Math.cos(startTheta), y, startRadius * Math.sin(startTheta)),
            vector3(endRadius * Math.cos(endTheta), y, endRadius * Math.sin(endTheta)),
            colors.at((double)triangle / triangleCount, 0.0),
            colors.at((double)triangle / triangleCount, startRadius / firstRadius),
            colors.at((double)(triangle + 1) / triangleCount, endRadius / firstRadius)
         );
      }
   }

   public static void drawVerticalCone(CosmeticRenderContext context, double baseY, double radius, double height, int segmentCount,
      CosmeticColorSampler colors, boolean closeBase) {
      double[] tip = vector3(0.0, baseY + height, 0.0);
      double[] baseCenter = vector3(0.0, baseY, 0.0);

      for (int segment = 0; segment < segmentCount; segment++) {
         double startU = (double)segment / segmentCount;
         double endU = (double)(segment + 1) / segmentCount;
         double middleU = (startU + endU) * 0.5;
         double[] start = vector3(radius * Math.cos(startU * (Math.PI * 2)), baseY, radius * Math.sin(startU * (Math.PI * 2)));
         double[] end = vector3(radius * Math.cos(endU * (Math.PI * 2)), baseY, radius * Math.sin(endU * (Math.PI * 2)));
         context.drawTriangle(start, end, tip, colors.at(startU, 0.0), colors.at(endU, 0.0), colors.at(middleU, 1.0));
         if (closeBase) {
            context.drawTriangle(baseCenter, end, start, colors.at(middleU, 0.0), colors.at(endU, 0.0), colors.at(startU, 0.0));
         }
      }
   }

   public static void drawFrustum(
      CosmeticRenderContext context,
      double bottomY,
      double topY,
      double bottomRadius,
      double topRadius,
      int segmentCount,
      CosmeticColorSampler colors,
      boolean capBottom,
      boolean capTop
   ) {
      for (int segment = 0; segment < segmentCount; segment++) {
         double startU = (double)segment / segmentCount;
         double endU = (double)(segment + 1) / segmentCount;
         double middleU = (startU + endU) * 0.5;
         double startCos = Math.cos(startU * (Math.PI * 2));
         double startSin = Math.sin(startU * (Math.PI * 2));
         double endCos = Math.cos(endU * (Math.PI * 2));
         double endSin = Math.sin(endU * (Math.PI * 2));
         context.drawQuad(
            vector3(bottomRadius * startCos, bottomY, bottomRadius * startSin),
            vector3(bottomRadius * endCos, bottomY, bottomRadius * endSin),
            vector3(topRadius * endCos, topY, topRadius * endSin),
            vector3(topRadius * startCos, topY, topRadius * startSin),
            colors.at(startU, 0.0),
            colors.at(endU, 0.0),
            colors.at(endU, 1.0),
            colors.at(startU, 1.0)
         );
         if (capBottom && bottomRadius > 1.0E-9) {
            context.drawTriangle(
               vector3(0.0, bottomY, 0.0),
               vector3(bottomRadius * endCos, bottomY, bottomRadius * endSin),
               vector3(bottomRadius * startCos, bottomY, bottomRadius * startSin),
               colors.at(middleU, 0.0),
               colors.at(endU, 0.0),
               colors.at(startU, 0.0)
            );
         }

         if (capTop && topRadius > 1.0E-9) {
            context.drawTriangle(
               vector3(0.0, topY, 0.0),
               vector3(topRadius * startCos, topY, topRadius * startSin),
               vector3(topRadius * endCos, topY, topRadius * endSin),
               colors.at(middleU, 1.0),
               colors.at(startU, 1.0),
               colors.at(endU, 1.0)
            );
         }
      }
   }

   public static void drawTorus(CosmeticRenderContext context, double centerY, double majorRadius, double tubeRadius, int majorSegments, int tubeSegments, CosmeticColorSampler colors) {
      for (int majorSegment = 0; majorSegment < majorSegments; majorSegment++) {
         double startU = (double)majorSegment / majorSegments;
         double endU = (double)(majorSegment + 1) / majorSegments;
         double startCos = Math.cos(startU * (Math.PI * 2));
         double startSin = Math.sin(startU * (Math.PI * 2));
         double endCos = Math.cos(endU * (Math.PI * 2));
         double endSin = Math.sin(endU * (Math.PI * 2));

         for (int tubeSegment = 0; tubeSegment < tubeSegments; tubeSegment++) {
            double startV = (double)tubeSegment / tubeSegments;
            double endV = (double)(tubeSegment + 1) / tubeSegments;
            double startRadius = majorRadius + tubeRadius * Math.cos(startV * (Math.PI * 2));
            double startY = centerY + tubeRadius * Math.sin(startV * (Math.PI * 2));
            double endRadius = majorRadius + tubeRadius * Math.cos(endV * (Math.PI * 2));
            double endY = centerY + tubeRadius * Math.sin(endV * (Math.PI * 2));
            context.drawQuad(
               vector3(startRadius * startCos, startY, startRadius * startSin),
               vector3(startRadius * endCos, startY, startRadius * endSin),
               vector3(endRadius * endCos, endY, endRadius * endSin),
               vector3(endRadius * startCos, endY, endRadius * startSin),
               colors.at(startU, startV),
               colors.at(endU, startV),
               colors.at(endU, endV),
               colors.at(startU, endV)
            );
         }
      }
   }

   public static void drawSphere(CosmeticRenderContext context, double centerX, double centerY, double centerZ,
      double radius, int longitudeSegments, int latitudeSegments, CosmeticColorSampler colors) {
      drawEllipsoid(context, centerX, centerY, centerZ, radius, radius, radius, longitudeSegments, latitudeSegments, colors);
   }

   public static void drawEllipsoid(CosmeticRenderContext context, double centerX, double centerY, double centerZ,
      double radiusX, double radiusY, double radiusZ, int longitudeSegments, int latitudeSegments, CosmeticColorSampler colors) {
      for (int latitudeSegment = 0; latitudeSegment < latitudeSegments; latitudeSegment++) {
         double startV = (double)latitudeSegment / latitudeSegments;
         double endV = (double)(latitudeSegment + 1) / latitudeSegments;
         double startLatitude = (-Math.PI / 2) + Math.PI * startV;
         double endLatitude = (-Math.PI / 2) + Math.PI * endV;
         double startLatitudeCos = Math.cos(startLatitude);
         double startLatitudeSin = Math.sin(startLatitude);
         double endLatitudeCos = Math.cos(endLatitude);
         double endLatitudeSin = Math.sin(endLatitude);

         for (int longitudeSegment = 0; longitudeSegment < longitudeSegments; longitudeSegment++) {
            double startU = (double)longitudeSegment / longitudeSegments;
            double endU = (double)(longitudeSegment + 1) / longitudeSegments;
            double startLongitudeCos = Math.cos(startU * (Math.PI * 2));
            double startLongitudeSin = Math.sin(startU * (Math.PI * 2));
            double endLongitudeCos = Math.cos(endU * (Math.PI * 2));
            double endLongitudeSin = Math.sin(endU * (Math.PI * 2));
            context.drawQuad(
               vector3(centerX + radiusX * startLatitudeCos * startLongitudeCos, centerY + radiusY * startLatitudeSin, centerZ + radiusZ * startLatitudeCos * startLongitudeSin),
               vector3(centerX + radiusX * startLatitudeCos * endLongitudeCos, centerY + radiusY * startLatitudeSin, centerZ + radiusZ * startLatitudeCos * endLongitudeSin),
               vector3(centerX + radiusX * endLatitudeCos * endLongitudeCos, centerY + radiusY * endLatitudeSin, centerZ + radiusZ * endLatitudeCos * endLongitudeSin),
               vector3(centerX + radiusX * endLatitudeCos * startLongitudeCos, centerY + radiusY * endLatitudeSin, centerZ + radiusZ * endLatitudeCos * startLongitudeSin),
               colors.at(startU, startV),
               colors.at(endU, startV),
               colors.at(endU, endV),
               colors.at(startU, endV)
            );
         }
      }
   }

   public static void drawVerticalCylinder(CosmeticRenderContext context, double bottomY, double topY, double radius, int segmentCount,
      double startAngle, CosmeticColorSampler colors, boolean capEnds) {
      for (int segment = 0; segment < segmentCount; segment++) {
         double startU = (double)segment / segmentCount;
         double endU = (double)(segment + 1) / segmentCount;
         double middleU = (startU + endU) * 0.5;
         double startAngleRadians = startAngle + startU * (Math.PI * 2);
         double endAngleRadians = startAngle + endU * (Math.PI * 2);
         double seamShade = waveShading(startAngle + middleU * (Math.PI * 2));
         double startCos = Math.cos(startAngleRadians);
         double startSin = Math.sin(startAngleRadians);
         double endCos = Math.cos(endAngleRadians);
         double endSin = Math.sin(endAngleRadians);
         context.drawQuad(
            vector3(radius * startCos, bottomY, radius * startSin),
            vector3(radius * endCos, bottomY, radius * endSin),
            vector3(radius * endCos, topY, radius * endSin),
            vector3(radius * startCos, topY, radius * startSin),
            CosmeticColorUtils.scaleBrightness(colors.at(middleU, 0.0), seamShade),
            CosmeticColorUtils.scaleBrightness(colors.at(middleU, 0.0), seamShade),
            CosmeticColorUtils.scaleBrightness(colors.at(middleU, 1.0), seamShade),
            CosmeticColorUtils.scaleBrightness(colors.at(middleU, 1.0), seamShade)
         );
         if (capEnds) {
            context.drawTriangle(
               vector3(0.0, bottomY, 0.0),
               vector3(radius * endCos, bottomY, radius * endSin),
               vector3(radius * startCos, bottomY, radius * startSin),
               CosmeticColorUtils.scaleBrightness(colors.at(middleU, 0.0), 0.7),
               CosmeticColorUtils.scaleBrightness(colors.at(middleU, 0.0), 0.7),
               CosmeticColorUtils.scaleBrightness(colors.at(middleU, 0.0), 0.7)
            );
            context.drawTriangle(
               vector3(0.0, topY, 0.0),
               vector3(radius * startCos, topY, radius * startSin),
               vector3(radius * endCos, topY, radius * endSin),
               CosmeticColorUtils.scaleBrightness(colors.at(middleU, 1.0), 1.1),
               CosmeticColorUtils.scaleBrightness(colors.at(middleU, 1.0), 1.1),
               CosmeticColorUtils.scaleBrightness(colors.at(middleU, 1.0), 1.1)
            );
         }
      }
   }

   public static void drawCuboid(CosmeticRenderContext context, double minX, double minY, double minZ,
      double maxX, double maxY, double maxZ, int firstColor, int secondColor) {
      double[][] corners = {
         {minX, minY, minZ}, {maxX, minY, minZ}, {maxX, maxY, minZ}, {minX, maxY, minZ},
         {minX, minY, maxZ}, {maxX, minY, maxZ}, {maxX, maxY, maxZ}, {minX, maxY, maxZ}
      };
      int[][] faceCorners = {{0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7}, {1, 5, 6, 2}};
      double[] faceShade = {0.8, 0.8, 0.9, 0.9};

      for (int face = 0; face < faceCorners.length; face++) {
         int[] cornerIndices = faceCorners[face];
         int firstFaceColor = CosmeticColorUtils.scaleBrightness(firstColor, faceShade[face]);
         int secondFaceColor = CosmeticColorUtils.scaleBrightness(secondColor, faceShade[face]);
         context.drawQuad(
            corners[cornerIndices[0]], corners[cornerIndices[1]], corners[cornerIndices[2]], corners[cornerIndices[3]],
            firstFaceColor, firstFaceColor, secondFaceColor, secondFaceColor
         );
      }

      int topColor = CosmeticColorUtils.scaleBrightness(secondColor, 1.1);
      int bottomColor = CosmeticColorUtils.scaleBrightness(firstColor, 0.6);
      context.drawQuad(corners[3], corners[2], corners[6], corners[7], topColor);
      context.drawQuad(corners[0], corners[4], corners[5], corners[1], bottomColor);
   }

   public static void drawTaperedTube(CosmeticRenderContext context, double[] start, double[] end, double startRadius, double endRadius,
      int segmentCount, CosmeticColorSampler colors, boolean capEnds) {
      double[][] basis = perpendicularBasis(normalize(subtractVectors(end, start)));

      for (int segment = 0; segment < segmentCount; segment++) {
         double startU = (double)segment / segmentCount;
         double endU = (double)(segment + 1) / segmentCount;
         double middleU = (startU + endU) * 0.5;
         double startCos = Math.cos(startU * (Math.PI * 2));
         double startSin = Math.sin(startU * (Math.PI * 2));
         double endCos = Math.cos(endU * (Math.PI * 2));
         double endSin = Math.sin(endU * (Math.PI * 2));
         double[] startFirstEdge = addScaledVectors(start, basis[0], startRadius * startCos, basis[1], startRadius * startSin);
         double[] startSecondEdge = addScaledVectors(start, basis[0], startRadius * endCos, basis[1], startRadius * endSin);
         double[] endFirstEdge = addScaledVectors(end, basis[0], endRadius * startCos, basis[1], endRadius * startSin);
         double[] endSecondEdge = addScaledVectors(end, basis[0], endRadius * endCos, basis[1], endRadius * endSin);
         context.drawQuad(startFirstEdge, startSecondEdge, endSecondEdge, endFirstEdge,
            colors.at(startU, 0.0), colors.at(endU, 0.0), colors.at(endU, 1.0), colors.at(startU, 1.0));
         if (capEnds && startRadius > 1.0E-9) {
            context.drawTriangle(start, startSecondEdge, startFirstEdge, colors.at(middleU, 0.0), colors.at(endU, 0.0), colors.at(startU, 0.0));
         }

         if (capEnds && endRadius > 1.0E-9) {
            context.drawTriangle(end, endFirstEdge, endSecondEdge, colors.at(middleU, 1.0), colors.at(startU, 1.0), colors.at(endU, 1.0));
         }
      }
   }

   public static void drawConeSegment(CosmeticRenderContext context, double[] start, double[] end, double radius, int segmentCount, CosmeticColorSampler colors) {
      double[][] basis = perpendicularBasis(normalize(subtractVectors(end, start)));

      for (int segment = 0; segment < segmentCount; segment++) {
         double startU = (double)segment / segmentCount;
         double endU = (double)(segment + 1) / segmentCount;
         double middleU = (startU + endU) * 0.5;
         double seamShade = waveShading(middleU * (Math.PI * 2));
         double[] firstRingPoint = addScaledVectors(start, basis[0], radius * Math.cos(startU * (Math.PI * 2)), basis[1], radius * Math.sin(startU * (Math.PI * 2)));
         double[] secondRingPoint = addScaledVectors(start, basis[0], radius * Math.cos(endU * (Math.PI * 2)), basis[1], radius * Math.sin(endU * (Math.PI * 2)));
         int firstColor = CosmeticColorUtils.scaleBrightness(colors.at(middleU, 0.0), seamShade);
         int repeatedFirstColor = CosmeticColorUtils.scaleBrightness(colors.at(middleU, 0.0), seamShade);
         int endColor = CosmeticColorUtils.scaleBrightness(colors.at(middleU, 1.0), seamShade);
         context.drawTriangle(firstRingPoint, secondRingPoint, end, firstColor, repeatedFirstColor, endColor);
      }
   }

   public static void drawVariableWidthRibbon(CosmeticRenderContext context, double[][] path, double startWidth, double endWidth, double[] referenceUp, CosmeticColorSampler colors) {
      int pointCount = path.length;
      if (pointCount >= 2) {
         double[][] leftEdges = new double[pointCount][];
         double[][] rightEdges = new double[pointCount][];

         for (int pointIndex = 0; pointIndex < pointCount; pointIndex++) {
            double[] tangent = normalize(subtractVectors(path[Math.min(pointIndex + 1, pointCount - 1)], path[Math.max(pointIndex - 1, 0)]));
            double projection = dotProduct(referenceUp, tangent);
            double[] sideVector = {
               referenceUp[0] - tangent[0] * projection,
               referenceUp[1] - tangent[1] * projection,
               referenceUp[2] - tangent[2] * projection
            };
            double[] projectedUp = crossProduct(referenceUp, sideVector);
            double[] widthDirection;
            if (dotProduct(projectedUp, projectedUp) < 1.0E-10) {
               widthDirection = perpendicularBasis(tangent)[0];
            } else {
               widthDirection = normalize(projectedUp);
            }

            double halfWidth = (startWidth + (endWidth - startWidth) * pointIndex / (pointCount - 1.0)) * 0.5;
            leftEdges[pointIndex] = addScaledVectors(path[pointIndex], widthDirection, halfWidth, widthDirection, 0.0);
            rightEdges[pointIndex] = addScaledVectors(path[pointIndex], widthDirection, -halfWidth, widthDirection, 0.0);
         }

         for (int segment = 0; segment < pointCount - 1; segment++) {
            double startV = segment / (pointCount - 1.0);
            double endV = (segment + 1) / (pointCount - 1.0);
            context.drawQuad(
               leftEdges[segment],
               rightEdges[segment],
               rightEdges[segment + 1],
               leftEdges[segment + 1],
               colors.at(0.0, startV),
               colors.at(1.0, startV),
               colors.at(1.0, endV),
               colors.at(0.0, endV)
            );
         }
      }
   }

   public static double[][] sampleBezierPath(int segmentCount, double[]... controlPoints) {
      if (controlPoints.length != 3 && controlPoints.length != 4) {
         throw new IllegalArgumentException("3 or 4 control points");
      } else {
         double[][] sampledPoints = new double[segmentCount + 1][];

         for (int sampleIndex = 0; sampleIndex <= segmentCount; sampleIndex++) {
            double amount = (double)sampleIndex / segmentCount;
            double inverseAmount = 1.0 - amount;
            double[] point;
            if (controlPoints.length == 3) {
               point = quadraticBezierPoint(controlPoints[0], controlPoints[1], controlPoints[2], amount);
            } else {
               point = new double[3];
               for (int axis = 0; axis < 3; axis++) {
                  point[axis] = inverseAmount * inverseAmount * inverseAmount * controlPoints[0][axis]
                     + 3.0 * inverseAmount * inverseAmount * amount * controlPoints[1][axis]
                     + 3.0 * inverseAmount * amount * amount * controlPoints[2][axis]
                     + amount * amount * amount * controlPoints[3][axis];
               }
            }

            sampledPoints[sampleIndex] = point;
         }

         return sampledPoints;
      }
   }

   public static double[] normalizedTangentAt(double[][] points, int pointIndex) {
      return normalize(subtractVectors(points[Math.min(pointIndex + 1, points.length - 1)], points[Math.max(pointIndex - 1, 0)]));
   }

   public static void drawTubeAlongPath(CosmeticRenderContext context, double[][] path, DoubleUnaryOperator radiusAt, int radialSegments,
      CosmeticColorSampler colors, boolean capStart, boolean capEnd) {
      int pointCount = path.length;
      if (pointCount >= 2) {
         double[][] normals = new double[pointCount][];
         double[][] binormals = new double[pointCount][];
         double[] previousNormal = perpendicularBasis(normalizedTangentAt(path, 0))[0];

         for (int pointIndex = 0; pointIndex < pointCount; pointIndex++) {
            double[] tangent = normalizedTangentAt(path, pointIndex);
            double projection = dotProduct(previousNormal, tangent);
            double[] projectedNormal = {
               previousNormal[0] - tangent[0] * projection,
               previousNormal[1] - tangent[1] * projection,
               previousNormal[2] - tangent[2] * projection
            };
            previousNormal = normalize(projectedNormal);
            normals[pointIndex] = previousNormal;
            binormals[pointIndex] = crossProduct(tangent, previousNormal);
         }

         for (int pathSegment = 0; pathSegment < pointCount - 1; pathSegment++) {
            double startV = pathSegment / (pointCount - 1.0);
            double endV = (pathSegment + 1) / (pointCount - 1.0);
            double startRadius = radiusAt.applyAsDouble(startV);
            double endRadius = radiusAt.applyAsDouble(endV);

            for (int radialSegment = 0; radialSegment < radialSegments; radialSegment++) {
               double startU = (double)radialSegment / radialSegments;
               double endU = (double)(radialSegment + 1) / radialSegments;
               double startCos = Math.cos(startU * (Math.PI * 2));
               double startSin = Math.sin(startU * (Math.PI * 2));
               double endCos = Math.cos(endU * (Math.PI * 2));
               double endSin = Math.sin(endU * (Math.PI * 2));
               context.drawQuad(
                  addScaledVectors(path[pathSegment], normals[pathSegment], startRadius * startCos, binormals[pathSegment], startRadius * startSin),
                  addScaledVectors(path[pathSegment], normals[pathSegment], startRadius * endCos, binormals[pathSegment], startRadius * endSin),
                  addScaledVectors(path[pathSegment + 1], normals[pathSegment + 1], endRadius * endCos, binormals[pathSegment + 1], endRadius * endSin),
                  addScaledVectors(path[pathSegment + 1], normals[pathSegment + 1], endRadius * startCos, binormals[pathSegment + 1], endRadius * startSin),
                  colors.at(startU, startV),
                  colors.at(endU, startV),
                  colors.at(endU, endV),
                  colors.at(startU, endV)
               );
            }
         }

         if (capStart) {
            drawSweepCap(context, path[0], normals[0], binormals[0], radiusAt.applyAsDouble(0.0), radialSegments, colors, 0.0);
         }

         if (capEnd) {
            drawSweepCap(context, path[pointCount - 1], normals[pointCount - 1], binormals[pointCount - 1], radiusAt.applyAsDouble(1.0), radialSegments, colors, 1.0);
         }
      }
   }

   private static void drawSweepCap(
      CosmeticRenderContext context, double[] center, double[] normal, double[] binormal,
      double radius, int segmentCount, CosmeticColorSampler colors, double v
   ) {
      if (!(radius < 1.0E-9)) {
         for (int segment = 0; segment < segmentCount; segment++) {
            double startU = (double)segment / segmentCount;
            double endU = (double)(segment + 1) / segmentCount;
         context.drawTriangle(
               center,
               addScaledVectors(center, normal, radius * Math.cos(startU * (Math.PI * 2)), binormal, radius * Math.sin(startU * (Math.PI * 2))),
               addScaledVectors(center, normal, radius * Math.cos(endU * (Math.PI * 2)), binormal, radius * Math.sin(endU * (Math.PI * 2))),
               colors.at((startU + endU) * 0.5, v),
               colors.at(startU, v),
               colors.at(endU, v)
            );
         }
      }
   }

   public static void drawTubeAlongPath(CosmeticRenderContext context, double[][] path, double startRadius, double endRadius,
      int radialSegments, CosmeticColorSampler colors, boolean capEnds) {
      drawTubeAlongPath(context, path, amount -> startRadius + (endRadius - startRadius) * amount, radialSegments, colors, capEnds, capEnds);
   }

   public static void drawEllipticalTubeAlongPath(CosmeticRenderContext context, double[][] path, double[] referenceUp,
      DoubleUnaryOperator radialRadiusAt, DoubleUnaryOperator secondaryRadiusAt, DoubleUnaryOperator centerOffsetAt,
      int radialSegments, CosmeticColorSampler colors) {
      int pointCount = path.length;
      if (pointCount >= 2) {
         double[][] normals = new double[pointCount][];
         double[][] binormals = new double[pointCount][];

         for (int pointIndex = 0; pointIndex < pointCount; pointIndex++) {
            double[] tangent = normalizedTangentAt(path, pointIndex);
            double projection = dotProduct(referenceUp, tangent);
            double[] projectedUp = {
               referenceUp[0] - tangent[0] * projection,
               referenceUp[1] - tangent[1] * projection,
               referenceUp[2] - tangent[2] * projection
            };
            double[] normal;
            if (dotProduct(projectedUp, projectedUp) < 1.0E-10) {
               normal = perpendicularBasis(tangent)[0];
            } else {
               normal = normalize(projectedUp);
            }

            normals[pointIndex] = normal;
            binormals[pointIndex] = crossProduct(normal, tangent);
         }

         for (int pathSegment = 0; pathSegment < pointCount - 1; pathSegment++) {
            double startV = pathSegment / (pointCount - 1.0);
            double endV = (pathSegment + 1) / (pointCount - 1.0);
            double startRadialRadius = radialRadiusAt.applyAsDouble(startV);
            double startSecondaryRadius = secondaryRadiusAt.applyAsDouble(startV);
            double startCenterOffset = centerOffsetAt.applyAsDouble(startV);
            double endRadialRadius = radialRadiusAt.applyAsDouble(endV);
            double endSecondaryRadius = secondaryRadiusAt.applyAsDouble(endV);
            double endCenterOffset = centerOffsetAt.applyAsDouble(endV);

            for (int radialSegment = 0; radialSegment < radialSegments; radialSegment++) {
               double startU = (double)radialSegment / radialSegments;
               double endU = (double)(radialSegment + 1) / radialSegments;
               double startCos = Math.cos(startU * (Math.PI * 2));
               double startSin = Math.sin(startU * (Math.PI * 2));
               double endCos = Math.cos(endU * (Math.PI * 2));
               double endSin = Math.sin(endU * (Math.PI * 2));
               double[] startCenter = addScaledVectors(path[pathSegment], binormals[pathSegment], startCenterOffset, binormals[pathSegment], 0.0);
               double[] endCenter = addScaledVectors(path[pathSegment + 1], binormals[pathSegment + 1], endCenterOffset, binormals[pathSegment + 1], 0.0);
               context.drawQuad(
                  addScaledVectors(startCenter, normals[pathSegment], startRadialRadius * startCos, binormals[pathSegment], startSecondaryRadius * startSin),
                  addScaledVectors(startCenter, normals[pathSegment], startRadialRadius * endCos, binormals[pathSegment], startSecondaryRadius * endSin),
                  addScaledVectors(endCenter, normals[pathSegment + 1], endRadialRadius * endCos, binormals[pathSegment + 1], endSecondaryRadius * endSin),
                  addScaledVectors(endCenter, normals[pathSegment + 1], endRadialRadius * startCos, binormals[pathSegment + 1], endSecondaryRadius * startSin),
                  colors.at(startU, startV),
                  colors.at(endU, startV),
                  colors.at(endU, endV),
                  colors.at(startU, endV)
               );
            }
         }
      }
   }

   public static void drawEllipticalTubeAlongPath(CosmeticRenderContext context, double[][] path, double[] referenceUp,
      DoubleUnaryOperator radialRadiusAt, DoubleUnaryOperator secondaryRadiusAt, int radialSegments, CosmeticColorSampler colors) {
      drawEllipticalTubeAlongPath(context, path, referenceUp, radialRadiusAt, secondaryRadiusAt, amount -> 0.0, radialSegments, colors);
   }

   public static void drawTwistedCone(CosmeticRenderContext context, double centerY, double baseRadius, double verticalHeight,
      int twistCount, double twistPhase, double waveAmplitude, int radialSegments, int heightSegments, CosmeticColorSampler colors) {
      for (int heightSegment = 0; heightSegment < heightSegments; heightSegment++) {
         double startV = (double)heightSegment / heightSegments;
         double endV = (double)(heightSegment + 1) / heightSegments;

         for (int radialSegment = 0; radialSegment < radialSegments; radialSegment++) {
            double startU = (double)radialSegment / radialSegments;
            double endU = (double)(radialSegment + 1) / radialSegments;
            context.drawQuad(
               spiralPoint(centerY, baseRadius, verticalHeight, twistCount, twistPhase, waveAmplitude, startU, startV),
               spiralPoint(centerY, baseRadius, verticalHeight, twistCount, twistPhase, waveAmplitude, endU, startV),
               spiralPoint(centerY, baseRadius, verticalHeight, twistCount, twistPhase, waveAmplitude, endU, endV),
               spiralPoint(centerY, baseRadius, verticalHeight, twistCount, twistPhase, waveAmplitude, startU, endV),
               colors.at(startU, startV),
               colors.at(endU, startV),
               colors.at(endU, endV),
               colors.at(startU, endV)
            );
         }
      }
   }

   private static double[] spiralPoint(double centerY, double baseRadius, double verticalHeight, int twistCount,
      double twistPhase, double waveAmplitude, double angleFraction, double heightFraction) {
      double radius = baseRadius * (1.0 - heightFraction)
         * (1.0 + waveAmplitude * Math.cos(twistCount * angleFraction * (Math.PI * 2) - twistPhase * (Math.PI * 2) * heightFraction));
      return vector3(radius * Math.cos(angleFraction * (Math.PI * 2)), centerY + verticalHeight * heightFraction, radius * Math.sin(angleFraction * (Math.PI * 2)));
   }

   public static void drawBranchingMesh(CosmeticRenderContext context, CosmeticMeshState state, double[] start,
      double[] direction, double length, double radius, CosmeticColorSampler3D colors) {
      drawBranchingMeshRecursive(context, state, start, normalize(direction), length, radius, 0, 1, colors);
   }

   private static void drawBranchingMeshRecursive(CosmeticRenderContext context, CosmeticMeshState state, double[] start,
      double[] direction, double length, double radius, int branchDepth, int variationIndex, CosmeticColorSampler3D colors) {
      int segmentCount = branchDepth == 0 ? state.mainSegmentCount : state.branchSegmentCount;
      double segmentLength = length / segmentCount;
      double[][] positions = new double[segmentCount + 1][];
      double[][] directions = new double[segmentCount + 1][];
      positions[0] = start;
      directions[0] = direction;
      double[] currentDirection = direction;

      for (int segment = 1; segment <= segmentCount; segment++) {
         double[] nextDirection = vector3(
            currentDirection[0] + state.bendDirection[0] * state.bendStrength * segmentLength,
            currentDirection[1] + state.bendDirection[1] * state.bendStrength * segmentLength,
            currentDirection[2] + state.bendDirection[2] * state.bendStrength * segmentLength
         );
         currentDirection = normalize(nextDirection);
         directions[segment] = currentDirection;
         positions[segment] = addScaledVectors(positions[segment - 1], currentDirection, segmentLength, currentDirection, 0.0);
      }

      double endRadius = radius * state.tipRadiusScale;
      int radialSegmentCount = Math.max(3, state.radialSegmentCount - branchDepth);
      DoubleUnaryOperator radiusAt = amount -> radius + (endRadius - radius) * amount;
      CosmeticColorSampler layerColors = (u, v) -> colors.at(branchDepth, u, v);
      drawTubeAlongPath(context, positions, radiusAt, radialSegmentCount, layerColors, false, true);

      boolean hasBranches = branchDepth < state.maxBranchDepth;
      double[] endDirection = directions[segmentCount];
      if (hasBranches) {
         for (int branchIndex = 0; branchIndex < state.branchesPerParent; branchIndex++) {
            double branchFraction = state.branchesPerParent == 1
               ? (state.branchStartFraction + state.branchEndFraction) * 0.5
               : state.branchStartFraction + (state.branchEndFraction - state.branchStartFraction) * branchIndex / (state.branchesPerParent - 1.0);
            double branchPositionAlongPath = branchFraction * segmentCount;
            int pathSegment = Math.min((int)branchPositionAlongPath, segmentCount - 1);
            double pathSegmentFraction = branchPositionAlongPath - pathSegment;
            double[] branchStart = interpolateVector(positions[pathSegment], positions[pathSegment + 1], pathSegmentFraction);
            double[] branchTangent = normalize(interpolateVector(directions[pathSegment], directions[pathSegment + 1], pathSegmentFraction));
            double[][] orientationBasis = buildOrientationBasis(branchTangent, state.orientationReferenceUp);
            double branchJitter = state.branchAzimuthJitter * (seededRandom(state.randomSeed * 977 + variationIndex * 31 + branchIndex * 7) - 0.5);
            double branchAzimuth = state.branchAzimuthOffsets[(branchIndex + variationIndex) % state.branchAzimuthOffsets.length] + branchJitter * 2.0;
            double sineTilt = Math.sin(state.branchSpreadAngleRadians);
            double[] branchDirection = normalize(addScaledVectors(
               addScaledVectors(new double[3], branchTangent, Math.cos(state.branchSpreadAngleRadians), orientationBasis[0], sineTilt * Math.cos(branchAzimuth)),
               orientationBasis[1], sineTilt * Math.sin(branchAzimuth), orientationBasis[1], 0.0
            ));
            double branchLength = length * state.branchLengthScale * (1.0 + branchJitter * 1.2);
            double branchRadius = (radius + (endRadius - radius) * branchFraction) * state.branchRadiusScale;
            drawBranchingMeshRecursive(context, state, branchStart, branchDirection, branchLength, branchRadius,
               branchDepth + 1, variationIndex * 8 + branchIndex + 1, colors);
         }

         if (state.forkAtBranchTips) {
            double[][] endBasis = buildOrientationBasis(endDirection, state.orientationReferenceUp);
            for (int side = -1; side <= 1; side += 2) {
               double[] forkDirection = normalize(addScaledVectors(
                  new double[3], endDirection, Math.cos(state.terminalForkHalfAngleRadians), endBasis[1], side * Math.sin(state.terminalForkHalfAngleRadians)
               ));
               double forkLength = length * state.branchLengthScale * 0.9;
               double forkRadius = endRadius * 0.95;
               int forkVariation = variationIndex * 8 + 6 + (side + 1) / 2;
               drawBranchingMeshRecursive(context, state, positions[segmentCount], forkDirection, forkLength, forkRadius,
                  branchDepth + 1, forkVariation, colors);
            }
         }
      }

      if ((!hasBranches || !state.forkAtBranchTips) && state.branchEndpointCallback != null) {
         state.branchEndpointCallback.accept(positions[segmentCount], branchDepth);
      }
   }

   private static double[][] buildOrientationBasis(double[] direction, double[] referenceUp) {
      double upProjection = dotProduct(referenceUp, direction);
      double[] projectedUp = {
         referenceUp[0] - direction[0] * upProjection,
         referenceUp[1] - direction[1] * upProjection,
         referenceUp[2] - direction[2] * upProjection
      };
      double[] firstAxis;
      if (dotProduct(projectedUp, projectedUp) < 1.0E-10) {
         firstAxis = perpendicularBasis(direction)[0];
      } else {
         firstAxis = normalize(projectedUp);
      }

      double[] secondAxis = crossProduct(direction, firstAxis);
      return new double[][]{firstAxis, secondAxis};
   }

   private static double waveShading(double angle) {
      return 0.78 + 0.22 * Math.cos(angle - 0.8);
   }
}
