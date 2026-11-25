package need.clarity.modules.visual.wings;

import java.util.function.DoubleUnaryOperator;

final class WingMeshBuilder {
   private WingMeshBuilder() {
   }

   private static double animationPhase(WingRenderSink sink) {
      return sink.d ? sink.c : 0.0;
   }

   static void a(WingRenderSink sink) {
      int primaryColor = sink.a;
      int secondaryColor = sink.b;
      double[] root = WingGeometry.a(0.03, 0.02, 0.0);
      double[] middle = WingGeometry.a(0.3, 1.0, 0.0);
      double[] tip = WingGeometry.a(1.04, 0.5, 0.0);
      double animationPhase = animationPhase(sink);
      double leftStart = 0.04;
      double leftEnd = 1.0;
      double leftLength = 0.98;
      double leftDepth = 0.0;
      double leftWidth = 0.17;
      double leftAngle = -0.2;
      int leftRootColor = WingGeometry.d(primaryColor, 0.55);
      int leftMiddleColor = WingGeometry.a(WingGeometry.d(primaryColor, 0.45), secondaryColor, 0.45);
      int leftTipColor = WingGeometry.b(secondaryColor, 0.85);
      addAngelFeathers(sink, root, middle, tip, 11, leftStart, leftEnd, leftLength, leftDepth, leftWidth, leftAngle, leftRootColor, leftMiddleColor, leftTipColor, animationPhase, 0);
      double centerStart = 0.08;
      double centerEnd = 0.95;
      double centerLength = 0.68;
      double centerDepth = 0.035;
      double centerWidth = 0.15;
      double centerAngle = -0.16;
      int centerRootColor = WingGeometry.d(primaryColor, 0.7);
      int centerMiddleColor = WingGeometry.d(primaryColor, 0.5);
      int centerTipColor = WingGeometry.b(WingGeometry.d(secondaryColor, 0.35), 0.92);
      addAngelFeathers(sink, root, middle, tip, 10, centerStart, centerEnd, centerLength, centerDepth, centerWidth, centerAngle, centerRootColor, centerMiddleColor, centerTipColor, animationPhase, 1);
      double outerStart = 0.02;
      double outerEnd = 0.96;
      double outerLength = 0.36;
      double outerDepth = 0.07;
      double outerWidth = 0.11;
      double outerAngle = -0.1;
      int outerRootColor = WingGeometry.d(primaryColor, 0.9);
      int outerMiddleColor = WingGeometry.d(primaryColor, 0.72);
      int outerTipColor = WingGeometry.d(primaryColor, 0.55);
      addAngelFeathers(sink, root, middle, tip, 12, outerStart, outerEnd, outerLength, outerDepth, outerWidth, outerAngle, outerRootColor, outerMiddleColor, outerTipColor, animationPhase, 2);
      double[] previousSpinePoint = interpolateSpine(root, middle, tip, 0.0);

      for (int segment = 1; segment <= 12; segment++) {
         double[] spinePoint = interpolateSpine(root, middle, tip, segment / 12.0);
         double previousWidth = 0.075 * (1.0 - (segment - 1) / 12.0 * 0.55);
         double currentWidth = 0.075 * (1.0 - segment / 12.0 * 0.55);
         int previousRibColor = WingGeometry.d(primaryColor, 0.85);
         int currentRibColor = WingGeometry.d(primaryColor, 0.85);
         sink.a(previousSpinePoint, spinePoint, previousWidth, currentWidth, previousRibColor, currentRibColor);
         previousSpinePoint = spinePoint;
      }

      double[] emblemCenter = interpolateSpine(root, middle, tip, 0.45);
      sink.a(WingGeometry.a(emblemCenter, -0.05, 0.0, 0.03), WingGeometry.a(emblemCenter, 0.0, 0.05, 0.03), WingGeometry.a(emblemCenter, 0.05, 0.0, 0.03), WingGeometry.a(emblemCenter, 0.0, -0.05, 0.03), -1);
   }

   private static double[] interpolateSpine(double[] root, double[] middle, double[] tip, double amount) {
      double[] point = WingGeometry.a(root, middle, tip, amount);
      point[2] = 0.11 * point[0] * point[0] + 0.012;
      return point;
   }

   private static void addAngelFeathers(
      WingRenderSink sink,
      double[] root,
      double[] middle,
      double[] tip,
      int featherCount,
      double start,
      double end,
      double lengthScale,
      double depthOffset,
      double widthScale,
      double angleOffset,
      int rootColor,
      int middleColor,
      int tipColor,
      double animationPhase,
      int featherGroup
   ) {
      for (int featherIndex = 0; featherIndex < featherCount; featherIndex++) {
         double alongSpine = start + (end - start) * (featherCount == 1 ? 0.0 : (double)featherIndex / (featherCount - 1));
         double[] featherRoot = interpolateSpine(root, middle, tip, alongSpine);
         featherRoot[2] += depthOffset;
         double featherAngle = -1.68 + 0.84 * Math.pow(alongSpine, 0.9) + Math.sin(animationPhase * 1.7 + featherIndex * 0.45 + featherGroup + sink.j * 0.7) * 0.03;
         double featherLength = lengthScale * (0.42 + 0.78 * Math.pow(alongSpine, 1.15));
         double featherWidth = widthScale * (0.75 + 0.5 * alongSpine);
         double featherThickness = 0.1 + 0.12 * alongSpine;
         boolean highlight = featherGroup < 2;

         sink.a(featherRoot, featherAngle, featherLength, featherWidth, angleOffset, featherThickness, rootColor, middleColor, tipColor, highlight);
      }
   }

   static void b(WingRenderSink sink) {
      int primaryColor = sink.a;
      int secondaryColor = sink.b;
      double animationPhase = animationPhase(sink);
      double[] root = WingGeometry.a(0.04, 0.0, 0.0);
      double[] innerWingPoint = WingGeometry.a(0.36, 0.62, 0.06);
      double[] outerWingPoint = WingGeometry.a(0.74, 0.86, 0.14);
      double[] outerTipPoint = WingGeometry.a(0.05, -0.74, 0.02);
      double[][] controlPoints = new double[4][];
      double[] firstControlPoint = WingGeometry.a(1.45, 0.68, 0.36);
      controlPoints[0] = firstControlPoint;
      double[] secondControlPoint = WingGeometry.a(1.32, 0.12, 0.34);
      controlPoints[1] = secondControlPoint;
      double[] thirdControlPoint = WingGeometry.a(1.06, -0.42, 0.3);
      controlPoints[2] = thirdControlPoint;
      double[] fourthControlPoint = WingGeometry.a(0.72, -0.84, 0.24);
      controlPoints[3] = fourthControlPoint;
      for (int controlPointIndex = 0; controlPointIndex < controlPoints.length; controlPointIndex++) {
         controlPoints[controlPointIndex][0] += Math.sin(animationPhase * 1.5 + controlPointIndex * 1.1) * 0.02;
         controlPoints[controlPointIndex][1] += Math.sin(animationPhase * 1.9 + controlPointIndex * 0.8) * 0.025;
      }

      double[][] surfaceControlPoints = new double[5][];
      double[] surfaceControlPoint0 = controlPoints[0];
      surfaceControlPoints[0] = surfaceControlPoint0;
      double[] surfaceControlPoint1 = controlPoints[1];
      surfaceControlPoints[1] = surfaceControlPoint1;
      double[] surfaceControlPoint2 = controlPoints[2];
      surfaceControlPoints[2] = surfaceControlPoint2;
      double[] surfaceControlPoint3 = controlPoints[3];
      surfaceControlPoints[3] = surfaceControlPoint3;
      surfaceControlPoints[4] = outerTipPoint;
      double[] featherDepthOffsets = new double[5];
      double depthOffset0 = 0.09;
      featherDepthOffsets[0] = depthOffset0;
      double depthOffset1 = 0.08;
      featherDepthOffsets[1] = depthOffset1;
      double depthOffset2 = 0.07;
      featherDepthOffsets[2] = depthOffset2;
      double depthOffset3 = 0.05;
      featherDepthOffsets[3] = depthOffset3;
      double depthOffset4 = 0.0;
      featherDepthOffsets[4] = depthOffset4;
      int bodyColor = WingGeometry.c(primaryColor, 0.32);
      int highlightColor = WingGeometry.b(primaryColor, 0.86);
      int featherColor = WingGeometry.b(WingGeometry.d(secondaryColor, 0.25), 0.9);

      for (int panelIndex = 0; panelIndex < 4; panelIndex++) {

         for (byte verticalCell = 0; verticalCell < 8; verticalCell += 1) {
            for (byte horizontalCell = 0; horizontalCell < 4; horizontalCell += 1) {
               double uStart = verticalCell / 8.0;
               double uEnd = (verticalCell + 1) / 8.0;
               double vStart = horizontalCell / 4.0;
               double vEnd = (horizontalCell + 1) / 4.0;
               double[] topLeftPoint = surfacePoint(outerWingPoint, surfaceControlPoints, featherDepthOffsets, panelIndex, uStart, vStart, animationPhase);
               double[] topRightPoint = surfacePoint(outerWingPoint, surfaceControlPoints, featherDepthOffsets, panelIndex, uEnd, vStart, animationPhase);
               double[] bottomRightPoint = surfacePoint(outerWingPoint, surfaceControlPoints, featherDepthOffsets, panelIndex, uEnd, vEnd, animationPhase);
               double[] bottomLeftPoint = surfacePoint(outerWingPoint, surfaceControlPoints, featherDepthOffsets, panelIndex, uStart, vEnd, animationPhase);
               int topLeftStartColor = colorAcrossGradient(bodyColor, highlightColor, featherColor, vStart);
               int topRightStartColor = colorAcrossGradient(bodyColor, highlightColor, featherColor, vStart);
               int bottomRightEndColor = colorAcrossGradient(bodyColor, highlightColor, featherColor, vEnd);
               int bottomLeftEndColor = colorAcrossGradient(bodyColor, highlightColor, featherColor, vEnd);
               sink.a(topLeftPoint, topRightPoint, bottomRightPoint, bottomLeftPoint, topLeftStartColor, topRightStartColor, bottomRightEndColor, bottomLeftEndColor);
            }
         }

         double[] previousFeatherPoint = surfacePoint(outerWingPoint, surfaceControlPoints, featherDepthOffsets, panelIndex, 0.0, 1.0, animationPhase);

         for (byte featherSegment = 1; featherSegment <= 16; featherSegment += 1) {
            double[] nextFeatherPoint = surfacePoint(outerWingPoint, surfaceControlPoints, featherDepthOffsets, panelIndex, featherSegment / 16.0, 1.0, animationPhase);
            sink.a(previousFeatherPoint, nextFeatherPoint, 0.028, 0.028, featherColor, featherColor);
            previousFeatherPoint = nextFeatherPoint;
         }

         double[] centralFeatherPoint = surfacePoint(outerWingPoint, surfaceControlPoints, featherDepthOffsets, panelIndex, 0.5, 1.0, animationPhase);
         sink.a(surfacePoint(outerWingPoint, surfaceControlPoints, featherDepthOffsets, panelIndex, 0.5, 0.12, animationPhase), centralFeatherPoint, 0.022, 0.008, WingGeometry.b(WingGeometry.d(primaryColor, 0.3), 0.55), WingGeometry.b(WingGeometry.d(secondaryColor, 0.3), 0.55));
         double[] barPositions = new double[2];
         double firstBarPosition = 0.25;
         barPositions[0] = firstBarPosition;
         double secondBarPosition = 0.75;
         barPositions[1] = secondBarPosition;
         int barPositionCount = barPositions.length;

         for (byte barPositionIndex = 0; barPositionIndex < barPositionCount; barPositionIndex += 1) {
            double barPosition = barPositions[barPositionIndex];
            sink.a(
               surfacePoint(outerWingPoint, surfaceControlPoints, featherDepthOffsets, panelIndex, barPosition, 0.35, animationPhase),
               surfacePoint(outerWingPoint, surfaceControlPoints, featherDepthOffsets, panelIndex, barPosition, 0.95, animationPhase),
               0.014,
               0.006,
               WingGeometry.b(WingGeometry.d(primaryColor, 0.25), 0.4),
               WingGeometry.b(WingGeometry.d(secondaryColor, 0.25), 0.4)
            );
         }
      }

      sink.a(root, innerWingPoint, outerWingPoint, bodyColor, bodyColor, highlightColor);
      sink.a(root, outerWingPoint, outerTipPoint, bodyColor, highlightColor, bodyColor);
      sink.a(root, outerTipPoint, 0.03, 0.03, featherColor, featherColor);
      sink.e = 0.035;
      int rimColor = WingGeometry.d(secondaryColor, 0.45);
      int glowColor = WingGeometry.d(secondaryColor, 0.75);
      sink.a(root, innerWingPoint, 0.11, 0.085, rimColor, rimColor);
      sink.a(innerWingPoint, outerWingPoint, 0.085, 0.06, rimColor, rimColor);

      for (int featherIndex = 0; featherIndex < 4; featherIndex++) {
         double[] previousRibPoint = pointAlongArch(outerWingPoint, surfaceControlPoints[featherIndex], featherDepthOffsets[featherIndex], 0.0);

         for (byte ribSegment = 1; ribSegment <= 8; ribSegment += 1) {
            double[] currentRibPoint = pointAlongArch(outerWingPoint, surfaceControlPoints[featherIndex], featherDepthOffsets[featherIndex], ribSegment / 8.0);
            sink.a(
               previousRibPoint,
               currentRibPoint,
               0.06 * (1.0 - (ribSegment - 1) / 8.0 * 0.8) + 0.012,
               0.06 * (1.0 - ribSegment / 8.0 * 0.8) + 0.012,
               WingGeometry.a(rimColor, glowColor, (ribSegment - 1) / 8.0),
               WingGeometry.a(rimColor, glowColor, ribSegment / 8.0)
            );
            previousRibPoint = currentRibPoint;
         }

         double[] featherTip = pointAlongArch(outerWingPoint, surfaceControlPoints[featherIndex], featherDepthOffsets[featherIndex], 1.0);
         double[] innerFeatherTip = pointAlongArch(outerWingPoint, surfaceControlPoints[featherIndex], featherDepthOffsets[featherIndex], 0.92);
         double tangentX = featherTip[0] - innerFeatherTip[0];
         double tangentY = featherTip[1] - innerFeatherTip[1];
         double tangentLength = Math.hypot(tangentX, tangentY);
         double normalX = tangentX / tangentLength;
         double normalY = tangentY / tangentLength;
         double[] firstBarbPoint = WingGeometry.a(featherTip, -normalY * 0.028, normalX * 0.028, 0.0);
         double[] secondBarbPoint = WingGeometry.a(featherTip, normalY * 0.028, -normalX * 0.028, 0.0);
         double[] barbTip = WingGeometry.a(featherTip, normalX * 0.17 - normalY * 0.04, normalY * 0.17 + normalX * 0.04, 0.0);
         double tipOpacity = 0.95;
         sink.a(firstBarbPoint, secondBarbPoint, barbTip, glowColor, glowColor, WingGeometry.b(-1, tipOpacity));
      }

      sink.a(WingGeometry.a(outerWingPoint, -0.03, -0.03, 0.0), WingGeometry.a(outerWingPoint, 0.04, 0.03, 0.0), WingGeometry.a(outerWingPoint, 0.13, 0.26, 0.0), glowColor, glowColor, -1);
      double[][] emblemCenters = new double[][]{innerWingPoint, outerWingPoint};

      for (double[] emblemCenter : emblemCenters) {
         sink.a(WingGeometry.a(emblemCenter, -0.05, 0.0, 0.045), WingGeometry.a(emblemCenter, 0.0, 0.05, 0.045), WingGeometry.a(emblemCenter, 0.05, 0.0, 0.045), WingGeometry.a(emblemCenter, 0.0, -0.05, 0.045), glowColor);
      }

      sink.e = 0.0;
   }

   private static double[] pointAlongArch(double[] start, double[] end, double bulge, double progress) {
      double deltaX = end[0] - start[0];
      double deltaY = end[1] - start[1];
      double segmentLength = Math.hypot(deltaX, deltaY);
      double archOffset = bulge * Math.sin(Math.PI * progress);
      return WingGeometry.a(
         start[0] + deltaX * progress - deltaY / segmentLength * archOffset,
         start[1] + deltaY * progress + deltaX / segmentLength * archOffset,
         start[2] + (end[2] - start[2]) * progress
      );
   }

   private static double[] surfacePoint(double[] outerEdge, double[][] controlPoints, double[] depthOffsets, int panelIndex, double progress, double widthPosition, double animationPhase) {
      double widthScale = 1.0 - 0.21 * Math.sin(Math.PI * progress);
      double controlPointProgress = widthPosition * widthScale;
      double[] point = WingGeometry.a(
         pointAlongArch(outerEdge, controlPoints[panelIndex], depthOffsets[panelIndex], controlPointProgress),
         pointAlongArch(outerEdge, controlPoints[panelIndex + 1], depthOffsets[panelIndex + 1], controlPointProgress),
         progress
      );
      point[2] += Math.sin(animationPhase * 2.0 + controlPointProgress * 4.0 + progress * 3.0 + panelIndex) * 0.022 * controlPointProgress;
      return point;
   }

   private static int colorAcrossGradient(int startColor, int middleColor, int endColor, double progress) {
      if (progress < 0.85) {
         return WingGeometry.a(startColor, middleColor, progress / 0.85);
      }

      return WingGeometry.a(middleColor, endColor, (progress - 0.85) / 0.15 * 0.8);
   }

   static void c(WingRenderSink sink) {
      int primaryColor = sink.a;
      int secondaryColor = sink.b;
      double animationPhase = animationPhase(sink);
      double[] bodyAnchor = WingGeometry.a(0.04, 0.05, 0.0);
      int bodyLineColor = WingGeometry.c(primaryColor, 0.1);
      DoubleUnaryOperator upperWingProfile = angle -> (0.72 + 0.36 * Math.exp(-square((angle - 0.62) / 0.5))) * (1.0 - 0.035 * (0.5 + 0.5 * Math.cos(angle * 18.0)));
      DoubleUnaryOperator lowerWingProfile = angle -> (0.52 + 0.26 * Math.exp(-square((angle + 0.72) / 0.45)) + 0.42 * Math.exp(-square((angle + 1.28) / 0.1)))
         * (1.0 - 0.035 * (0.5 + 0.5 * Math.cos(angle * 20.0)));
      double upperWingDepth = 0.0;
      addSurfaceBand(sink, bodyAnchor, 0.03, 1.62, upperWingProfile, 30, bodyLineColor, animationPhase, upperWingDepth);
      double lowerWingDepth = 0.012;
      addSurfaceBand(sink, bodyAnchor, -1.5, -0.02, lowerWingProfile, 30, bodyLineColor, animationPhase, lowerWingDepth);

      for (int upperVeinIndex = 0; upperVeinIndex < 6; upperVeinIndex++) {
         double upperVeinAngle = 0.12 + upperVeinIndex * 0.27;
         sink.a(WingGeometry.a(bodyAnchor[0], bodyAnchor[1], 0.02), radialPoint(bodyAnchor, upperVeinAngle, upperWingProfile.applyAsDouble(upperVeinAngle) * 0.93, 0.02), 0.016, 0.008, WingGeometry.b(bodyLineColor, 0.55), WingGeometry.b(bodyLineColor, 0.4));
      }

      for (byte lowerVeinIndex = 0; lowerVeinIndex < 5; lowerVeinIndex += 1) {
         double lowerVeinAngle = -1.38 + lowerVeinIndex * 0.28;
         sink.a(WingGeometry.a(bodyAnchor[0], bodyAnchor[1], 0.03), radialPoint(bodyAnchor, lowerVeinAngle, lowerWingProfile.applyAsDouble(lowerVeinAngle) * 0.9, 0.03), 0.014, 0.007, WingGeometry.b(bodyLineColor, 0.5), WingGeometry.b(bodyLineColor, 0.35));
      }

      addRing(sink, radialPoint(bodyAnchor, 0.78, 0.55, 0.04), 0.13, primaryColor, secondaryColor);
      addRing(sink, radialPoint(bodyAnchor, 0.3, 0.78, 0.04), 0.07, primaryColor, secondaryColor);
      addRing(sink, radialPoint(bodyAnchor, -0.68, 0.38, 0.04), 0.095, primaryColor, secondaryColor);
      addRing(sink, radialPoint(bodyAnchor, -0.4, 0.54, 0.04), 0.055, primaryColor, secondaryColor);

      for (byte markingIndex = 0; markingIndex < 5; markingIndex += 1) {
         double markingAngle = -1.1 + markingIndex * 0.5;
         sink.a(
            WingGeometry.a(bodyAnchor, -0.02, -0.02, 0.015),
            radialPoint(bodyAnchor, markingAngle - 0.1, 0.11, 0.015),
            radialPoint(bodyAnchor, markingAngle + 0.1, 0.11, 0.015),
            WingGeometry.b(WingGeometry.c(primaryColor, 0.25), 0.9),
            WingGeometry.b(WingGeometry.c(primaryColor, 0.25), 0.0),
            WingGeometry.b(WingGeometry.c(primaryColor, 0.25), 0.0)
         );
      }
   }

   private static double square(double value) {
      return value * value;
   }

   private static double[] radialPoint(double[] anchor, double angle, double radius, double depth) {
      return WingGeometry.a(anchor[0] + Math.cos(angle) * radius, anchor[1] + Math.sin(angle) * radius, depth + 0.12 * (radius * radius) * 0.6 + 0.04 * Math.abs(angle) * 0.0);
   }

   private static void addSurfaceBand(
      WingRenderSink sink,
      double[] anchor,
      double startAngle,
      double endAngle,
      DoubleUnaryOperator radiusProfile,
      int segmentCount,
      int edgeColor,
      double animationPhase,
      double depthOffset
   ) {
      double[] radialLevels = {0.0, 0.12, 0.3, 0.5, 0.68, 0.76, 0.88, 0.95, 1.0};
      int[] radialColors = new int[radialLevels.length];
      int innerColor = WingGeometry.c(sink.a, 0.28);
      radialColors[0] = innerColor;
      radialColors[1] = innerColor;
      radialColors[2] = WingGeometry.a(sink.a, sink.b, 0.1);
      radialColors[3] = WingGeometry.a(sink.a, sink.b, 0.4);
      radialColors[4] = WingGeometry.d(WingGeometry.a(sink.a, sink.b, 0.8), 0.12);
      radialColors[5] = WingGeometry.c(WingGeometry.a(sink.a, sink.b, 0.85), 0.45);
      radialColors[6] = edgeColor;
      radialColors[7] = edgeColor;
      radialColors[8] = edgeColor;

      for (int angleSegment = 0; angleSegment < segmentCount; angleSegment++) {
         double angleStart = startAngle + (endAngle - startAngle) * angleSegment / segmentCount;
         double angleEnd = startAngle + (endAngle - startAngle) * (angleSegment + 1) / segmentCount;
         double radiusStart = radiusProfile.applyAsDouble(angleStart);
         double radiusEnd = radiusProfile.applyAsDouble(angleEnd);
         double waveStart = Math.sin(animationPhase * 2.2 + angleStart * 3.0) * 0.012;
         double waveEnd = Math.sin(animationPhase * 2.2 + angleEnd * 3.0) * 0.012;

         for (int radialSegment = 0; radialSegment < radialLevels.length - 1; radialSegment++) {
            double[] innerStart = radialPoint(anchor, angleStart, radiusStart * radialLevels[radialSegment], depthOffset + waveStart * radialLevels[radialSegment]);
            double[] innerEnd = radialPoint(anchor, angleEnd, radiusEnd * radialLevels[radialSegment], depthOffset + waveEnd * radialLevels[radialSegment]);
            double[] outerEnd = radialPoint(anchor, angleEnd, radiusEnd * radialLevels[radialSegment + 1], depthOffset + waveEnd * radialLevels[radialSegment + 1]);
            double[] outerStart = radialPoint(anchor, angleStart, radiusStart * radialLevels[radialSegment + 1], depthOffset + waveStart * radialLevels[radialSegment + 1]);
            int innerColorAtSegment = radialColors[radialSegment];
            int outerColorAtSegment = radialColors[radialSegment + 1];
            if (radialSegment == 7) {
               int sparkleColor = angleSegment % 2 == 0 ? WingGeometry.b(WingGeometry.d(sink.a, 0.95), 0.97) : edgeColor;
               sink.a(innerStart, innerEnd, outerEnd, outerStart, sparkleColor);
            } else {
               sink.a(innerStart, innerEnd, outerEnd, outerStart, innerColorAtSegment, innerColorAtSegment, outerColorAtSegment, outerColorAtSegment);
            }
         }
      }
   }

   private static void addRing(WingRenderSink sink, double[] center, double radius, int primaryColor, int secondaryColor) {
      double[] ringRadii = {0.0, 0.28, 0.55, 0.8, 1.0};
      int[] ringColors = {
         WingGeometry.c(primaryColor, 0.12),
         WingGeometry.d(secondaryColor, 0.35),
         -1,
         WingGeometry.c(primaryColor, 0.12)
      };

      for (int ringBand = 0; ringBand < 4; ringBand++) {
         for (int arcSegment = 0; arcSegment < 14; arcSegment++) {
            double angleStart = arcSegment * 2 * Math.PI / 14;
            double angleEnd = (arcSegment + 1) * 2 * Math.PI / 14;
            sink.a(
               WingGeometry.a(center, Math.cos(angleStart) * radius * ringRadii[ringBand], Math.sin(angleStart) * radius * ringRadii[ringBand], 0.0),
               WingGeometry.a(center, Math.cos(angleEnd) * radius * ringRadii[ringBand], Math.sin(angleEnd) * radius * ringRadii[ringBand], 0.0),
               WingGeometry.a(center, Math.cos(angleEnd) * radius * ringRadii[ringBand + 1], Math.sin(angleEnd) * radius * ringRadii[ringBand + 1], 0.0),
               WingGeometry.a(center, Math.cos(angleStart) * radius * ringRadii[ringBand + 1], Math.sin(angleStart) * radius * ringRadii[ringBand + 1], 0.0),
               ringColors[ringBand]
            );
         }
      }
   }

   static void d(WingRenderSink sink) {
      int primaryColor = sink.a;
      int secondaryColor = sink.b;
      double animationPhase = animationPhase(sink);
      double[] root = WingGeometry.a(0.05, 0.04, 0.0);
      double[] middle = WingGeometry.a(0.34, 0.78, 0.0);
      double[] tip = WingGeometry.a(0.95, 0.62, 0.0);

      for (int featherIndex = 0; featherIndex < 11; featherIndex++) {
         double spineFraction = (double)featherIndex / 10;
         double[] featherRoot = WingGeometry.a(root, middle, tip, 0.04 + 0.92 * spineFraction);
         double rootDepth = 0.12 * featherRoot[0] * featherRoot[0];
         featherRoot[2] = rootDepth;
         double featherAngleDegrees = 104.0 - 96.0 * Math.pow(spineFraction, 0.9);
         double featherLength = 0.95 + 0.7 * spineFraction + 0.15 * Math.sin(spineFraction * 3.14);
         double featherAngle = Math.toRadians(featherAngleDegrees);
         double featherWidth = 0.22;
         double featherCurvature = -0.14;
         double featherLift = 0.1 + 0.1 * spineFraction;
         int baseFeatherColor = WingGeometry.d(primaryColor, 0.35);
         addPhoenixFeather(sink, featherRoot, featherAngle, featherLength, featherWidth, featherCurvature, featherLift, featherIndex, animationPhase, baseFeatherColor, primaryColor, secondaryColor);
      }

      for (byte innerFeatherIndex = 0; innerFeatherIndex < 6; innerFeatherIndex += 1) {
         double innerFeatherFraction = innerFeatherIndex / 5.0;
         double[] innerFeatherRoot = WingGeometry.a(0.07 + 0.05 * innerFeatherFraction, 0.02 - 0.04 * innerFeatherFraction, 0.03);
         double innerFeatherAngle = Math.toRadians(-6.0 - 62.0 * innerFeatherFraction);
         double innerFeatherLength = 1.05 - 0.48 * innerFeatherFraction;
         double innerFeatherWidth = 0.19;
         double innerFeatherCurvature = 0.12;
         double innerFeatherLift = 0.06;
         int innerSeed = innerFeatherIndex + 40;
         int innerFeatherColor = WingGeometry.d(primaryColor, 0.3);
         addPhoenixFeather(sink, innerFeatherRoot, innerFeatherAngle, innerFeatherLength, innerFeatherWidth, innerFeatherCurvature, innerFeatherLift, innerSeed, animationPhase, innerFeatherColor, primaryColor, secondaryColor);
      }

      for (byte secondaryFeatherIndex = 0; secondaryFeatherIndex < 9; secondaryFeatherIndex += 1) {
         double secondaryFraction = secondaryFeatherIndex / 8.0;
         double[] secondaryFeatherRoot = WingGeometry.a(root, middle, tip, 0.1 + 0.78 * secondaryFraction);
         double secondaryRootDepth = 0.12 * secondaryFeatherRoot[0] * secondaryFeatherRoot[0] + 0.05;
         secondaryFeatherRoot[2] = secondaryRootDepth;
         double secondaryFeatherAngle = Math.toRadians(96.0 - 84.0 * Math.pow(secondaryFraction, 0.9));
         double secondaryFeatherLength = 0.5 + 0.28 * secondaryFraction;
         double secondaryFeatherWidth = 0.13;
         double secondaryFeatherCurvature = -0.08;
         double secondaryFeatherLift = 0.05;
         int secondarySeed = secondaryFeatherIndex + 20;
         int secondaryBaseColor = WingGeometry.d(primaryColor, 0.85);
         int secondaryMiddleColor = WingGeometry.d(primaryColor, 0.5);
         int secondaryTipColor = WingGeometry.a(primaryColor, secondaryColor, 0.5);
         addPhoenixFeather(sink, secondaryFeatherRoot, secondaryFeatherAngle, secondaryFeatherLength, secondaryFeatherWidth, secondaryFeatherCurvature, secondaryFeatherLift, secondarySeed, animationPhase, secondaryBaseColor, secondaryMiddleColor, secondaryTipColor);
      }

      for (byte particleIndex = 0; particleIndex < 16; particleIndex += 1) {
         double particleFraction = WingGeometry.f(particleIndex * 7 + 1);
         double[] particleRoot = WingGeometry.a(root, middle, tip, 0.1 + 0.9 * particleFraction);
         double particleProgress;
         if (sink.d) {
            particleProgress = (animationPhase * (0.26 + 0.16 * WingGeometry.f(particleIndex * 7 + 3)) + WingGeometry.f(particleIndex * 7 + 4)) % 1.0;
         } else {
            particleProgress = WingGeometry.f(particleIndex * 7 + 5);
         }

         double particleX = particleRoot[0] + 0.35 * (1.0 - particleFraction) * 0.0 + Math.sin(animationPhase * 2.0 + particleIndex) * 0.05 + (WingGeometry.f(particleIndex * 7 + 2) - 0.3) * 0.5;
         double particleY = particleRoot[1] + 0.15 + particleProgress * 0.65;
         double particleRadius = 0.05 * (1.0 - particleProgress) + 0.008;
         int particleColor = WingGeometry.b(WingGeometry.a(WingGeometry.d(primaryColor, 0.7), secondaryColor, particleProgress), (1.0 - particleProgress) * WingGeometry.b(particleProgress * 8.0) * 0.95);
         double[] particleCenter = WingGeometry.a(particleX, particleY, 0.12 + WingGeometry.f(particleIndex * 7 + 6) * 0.2);
         sink.a(WingGeometry.a(particleCenter, -particleRadius, 0.0, 0.0), WingGeometry.a(particleCenter, 0.0, particleRadius * 1.5, 0.0), WingGeometry.a(particleCenter, particleRadius, 0.0, 0.0), WingGeometry.a(particleCenter, 0.0, -particleRadius * 1.5, 0.0), particleColor);
      }
   }

   private static void addPhoenixFeather(
      WingRenderSink sink, double[] featherRoot, double heading, double length, double width, double curvature, double lift, int seed, double animationPhase, int rootColor, int middleColor, int tipColor
   ) {
      double headingCosine = Math.cos(heading);
      double headingSine = Math.sin(heading);
      double normalX = -headingSine;
      double normalY = headingCosine;
      double[] previousLeftPoint = null;
      double[] previousRightPoint = null;
      int previousColor = 0;
      double[] previousCenterPoint = null;

      for (int sampleIndex = 0; sampleIndex <= 9; sampleIndex++) {
         double progress = sampleIndex / 9.0;
         double sway = Math.sin(animationPhase * 3.0 + seed * 0.8 + progress * 5.0) * 0.045 * progress * progress;
         double curvedOffset = curvature * length * Math.sin(Math.PI * progress);
         double sideOffset = curvedOffset + sway;
         double pointX = featherRoot[0] + headingCosine * length * progress + normalX * sideOffset;
         double pointY = featherRoot[1] + headingSine * length * progress + normalY * sideOffset + lift * progress * progress * progress;
         double pointDepth = featherRoot[2] + 0.28 * progress * progress * length + Math.sin(animationPhase * 2.4 + seed + progress * 3.0) * 0.02 * progress;
         double crossSectionShape;
         if (sampleIndex == 9) {
            crossSectionShape = 0.0;
         } else {
            crossSectionShape = Math.max(0.22, Math.sin(Math.PI * Math.pow(progress, 0.65)));
         }

         double halfWidth = width * crossSectionShape * 0.5;
         double tangentX = headingCosine;
         double tangentY = headingSine;
         if (sampleIndex > 0) {
            double tangentDeltaX = pointX - previousCenterPoint[0];
            double tangentDeltaY = pointY - previousCenterPoint[1];
            double tangentLength = Math.hypot(tangentDeltaX, tangentDeltaY);
            tangentX = tangentDeltaX / tangentLength;
            tangentY = tangentDeltaY / tangentLength;
         }

         double normalOffsetX = -tangentY * halfWidth;
         double normalOffsetY = tangentX * halfWidth;
         double[] leftPoint = WingGeometry.a(pointX + normalOffsetX, pointY + normalOffsetY, pointDepth);
         double[] rightPoint = WingGeometry.a(pointX - normalOffsetX, pointY - normalOffsetY, pointDepth);
         int baseColor;
         if (progress < 0.35) {
            baseColor = WingGeometry.a(rootColor, middleColor, progress / 0.35);
         } else {
            baseColor = WingGeometry.a(middleColor, tipColor, (progress - 0.35) / 0.65);
         }

         int sampleColor = WingGeometry.b(baseColor, 0.98 - 0.78 * progress * progress);
         if (sampleIndex > 0) {
            sink.a(previousLeftPoint, previousRightPoint, rightPoint, leftPoint, previousColor, previousColor, sampleColor, sampleColor);
         }

         previousLeftPoint = leftPoint;
         previousRightPoint = rightPoint;
         previousColor = sampleColor;
         previousCenterPoint = WingGeometry.a(pointX, pointY, pointDepth);
      }
   }

   static void e(WingRenderSink sink) {
      int primaryColor = sink.a;
      int secondaryColor = sink.b;
      double animationPhase = animationPhase(sink);
      double[] bladeLengths = new double[7];
      double bladeLength0 = 0.78;
      bladeLengths[0] = bladeLength0;
      double bladeLength1 = 1.02;
      bladeLengths[1] = bladeLength1;
      double bladeLength2 = 1.28;
      bladeLengths[2] = bladeLength2;
      double bladeLength3 = 1.34;
      bladeLengths[3] = bladeLength3;
      double bladeLength4 = 1.16;
      bladeLengths[4] = bladeLength4;
      double bladeLength5 = 0.94;
      bladeLengths[5] = bladeLength5;
      double bladeLength6 = 0.72;
      bladeLengths[6] = bladeLength6;

      for (int bladeIndex = 0; bladeIndex < 7; bladeIndex++) {
         double bladeAngle = Math.toRadians(78.0 - bladeIndex * 17.5);
         double[] bladeRoot = WingGeometry.a(0.05 + 0.06 * Math.cos(bladeAngle), 0.06 + 0.06 * Math.sin(bladeAngle), 0.0 + bladeIndex * 0.004);
         double bladeFraction = bladeIndex / 6.0;
         double bladeLength = bladeLengths[bladeIndex];
         double bladeWidth = 0.17;
         double bladeCurve = 0.075;
         int bladeColor = WingGeometry.a(primaryColor, secondaryColor, bladeFraction * 0.7);
         double bladeOpacity = 0.92;
         addCrystalFeather(sink, bladeRoot, bladeAngle, bladeLength, bladeWidth, bladeCurve, bladeColor, bladeOpacity);
      }

      for (byte innerBladeIndex = 0; innerBladeIndex < 6; innerBladeIndex += 1) {
         double innerBladeAngle = Math.toRadians(70.0 - innerBladeIndex * 17.5);
         double[] innerBladeRoot = WingGeometry.a(0.06, 0.05, -0.045);
         addCrystalFeather(sink, innerBladeRoot, innerBladeAngle, 0.55 + 0.12 * Math.sin(innerBladeIndex * 1.7), 0.12, 0.05, WingGeometry.a(secondaryColor, primaryColor, innerBladeIndex / 5.0 * 0.5), 0.8);
      }

      for (byte sparkIndex = 0; sparkIndex < 8; sparkIndex += 1) {
         int sparkSeed = sparkIndex * 16;
         double sparkAngleDegrees = 80 - sparkSeed + (WingGeometry.f(sparkIndex + 30) - 0.5) * 8.0;
         double sparkAngle = Math.toRadians(sparkAngleDegrees);
         double sparkRadius = 1.05 + WingGeometry.f(sparkIndex + 50) * 0.22 + 0.3 * Math.exp(-square((sparkAngleDegrees - 20.0) / 40.0));
         double sparkWave = Math.sin(animationPhase * 1.4 + sparkIndex * 1.3) * 0.045;
         double sparkX = 0.05 + Math.cos(sparkAngle) * sparkRadius;
         double sparkY = 0.06 + Math.sin(sparkAngle) * sparkRadius;
         double sparkDepth = 0.05 + WingGeometry.f(sparkIndex + 70) * 0.12;
         double[] sparkRoot = WingGeometry.a(sparkX, sparkY + sparkWave, sparkDepth);
         double sparkSize = 0.13 + WingGeometry.f(sparkIndex + 90) * 0.12;
                  double sparkOrientation = sparkAngle + (WingGeometry.f(sparkIndex + 110) - 0.5) * 0.6 + animationPhase * 0.0;
         double sparkWidth = sparkSize * 0.38;
         double sparkCurve = sparkSize * 0.22;
         int sparkColor = WingGeometry.a(primaryColor, secondaryColor, WingGeometry.f(sparkIndex + 130));
         double sparkOpacity = 0.9;
         addCrystalFeather(sink, sparkRoot, sparkOrientation, sparkSize, sparkWidth, sparkCurve, sparkColor, sparkOpacity);
      }
   }

   private static void addCrystalFeather(WingRenderSink sink, double[] featherRoot, double heading, double length, double width, double curve, int baseColor, double opacity) {
      double headingCosine = Math.cos(heading);
      double headingSine = Math.sin(heading);
      double normalX = -headingSine;
      double[] leftRoot = WingGeometry.a(featherRoot[0] + headingCosine * length * 0.38 + normalX * width, featherRoot[1] + headingSine * length * 0.38 + headingCosine * width, featherRoot[2] + curve * 0.3);
      double[] rightRoot = WingGeometry.a(featherRoot[0] + headingCosine * length * 0.38 - normalX * width, featherRoot[1] + headingSine * length * 0.38 - headingCosine * width, featherRoot[2] + curve * 0.3);
      double[] upperPoint = WingGeometry.a(featherRoot[0] + headingCosine * length * 0.48, featherRoot[1] + headingSine * length * 0.48, featherRoot[2] + curve);
      double[] featherTip = WingGeometry.a(featherRoot[0] + headingCosine * length, featherRoot[1] + headingSine * length, featherRoot[2] + curve * 0.25);
      int baseEdgeColor = WingGeometry.b(WingGeometry.c(WingGeometry.d(baseColor, 0.25), 1.15), opacity);
      int middleEdgeColor = WingGeometry.b(WingGeometry.c(baseColor, 0.62), opacity);
      int tipEdgeColor = WingGeometry.b(WingGeometry.c(baseColor, 0.95), opacity);
      int innerEdgeColor = WingGeometry.b(WingGeometry.c(baseColor, 0.45), opacity);
      sink.a(featherRoot, leftRoot, upperPoint, baseEdgeColor);
      sink.a(featherRoot, upperPoint, rightRoot, middleEdgeColor);
      sink.a(leftRoot, featherTip, upperPoint, tipEdgeColor);
      sink.a(upperPoint, featherTip, rightRoot, innerEdgeColor);
      int spineColor = WingGeometry.b(WingGeometry.d(baseColor, 0.8), 0.75);
      sink.a(WingGeometry.a(featherRoot[0], featherRoot[1], featherRoot[2] + 0.01), WingGeometry.a(featherTip[0], featherTip[1], featherTip[2] + 0.01), length * 0.018, length * 0.006, spineColor, spineColor);
   }

   static void f(WingRenderSink sink) {
      int primaryColor = sink.a;
      int secondaryColor = sink.b;
      double animationPhase = animationPhase(sink);
      double[] featherLengths = new double[6];
      double featherLength0 = 1.38;
      featherLengths[0] = featherLength0;
      double featherLength1 = 1.26;
      featherLengths[1] = featherLength1;
      double featherLength2 = 1.12;
      featherLengths[2] = featherLength2;
      double featherLength3 = 0.98;
      featherLengths[3] = featherLength3;
      double featherLength4 = 0.84;
      featherLengths[4] = featherLength4;
      double featherLength5 = 0.7;
      featherLengths[5] = featherLength5;
      double[] featherAngles = new double[6];
      double featherAngle0 = 20.0;
      featherAngles[0] = featherAngle0;
      double featherAngle1 = 10.0;
      featherAngles[1] = featherAngle1;
      double featherAngle2 = 0.0;
      featherAngles[2] = featherAngle2;
      double featherAngle3 = -10.0;
      featherAngles[3] = featherAngle3;
      double featherAngle4 = -20.0;
      featherAngles[4] = featherAngle4;
      double featherAngle5 = -32.0;
      featherAngles[5] = featherAngle5;
      double[][] wingRoots = new double[6][];
      double[][] unusedWingRootArray = new double[6][];
      int accentColor = WingGeometry.b(WingGeometry.c(primaryColor, 0.55), 0.6);
      int bodyColor = WingGeometry.b(primaryColor, 0.84);
      double[] bodyRoot = WingGeometry.a(0.06, 0.04, 0.02);

      for (int rootIndex = 0; rootIndex < 6; rootIndex++) {
         double rootFraction = (5 - rootIndex) / 5.0;
         wingRoots[rootIndex] = WingGeometry.a(bodyRoot[0] + 0.62 * rootFraction, bodyRoot[1] + 0.06 + 0.66 * rootFraction, 0.02 + 0.004 * rootIndex + radialDepth(0.62 * rootFraction) * 0.5);
      }

      for (byte featherLinkIndex = 0; featherLinkIndex < 5; featherLinkIndex += 1) {
         double[] currentFeatherTip = featherSurfacePoint(wingRoots[featherLinkIndex], featherAngles[featherLinkIndex], featherLengths[featherLinkIndex] * 0.72);
         double[] nextFeatherTip = featherSurfacePoint(wingRoots[featherLinkIndex + 1], featherAngles[featherLinkIndex + 1], featherLengths[featherLinkIndex + 1] * 0.72);
         double[] currentFeatherRoot = wingRoots[featherLinkIndex];
         double[] nextFeatherRoot = wingRoots[featherLinkIndex + 1];
         int currentBodyColor = WingGeometry.b(secondaryColor, 0.34);
         int currentTipColor = WingGeometry.b(secondaryColor, 0.04);
         int nextTipColor = WingGeometry.b(secondaryColor, 0.04);
         int nextBodyColor = WingGeometry.b(secondaryColor, 0.34);
         sink.a(currentFeatherRoot, currentFeatherTip, nextFeatherTip, nextFeatherRoot, currentBodyColor, currentTipColor, nextTipColor, nextBodyColor);
      }

      for (byte wingIndex = 0; wingIndex < 6; wingIndex += 1) {
         double wingAngle = Math.toRadians(featherAngles[wingIndex]);
         double wingLength = featherLengths[wingIndex];
         double wingAngleCosine = Math.cos(wingAngle);
         double wingAngleSine = Math.sin(wingAngle);
         double wingNormalX = -wingAngleSine;
         double wingNormalY = wingAngleCosine;
         double[] wingRoot = wingRoots[wingIndex];
         double[][] wingOutlineOffsets = new double[6][];
         double[] outlineOffset0 = new double[2];
         double outlineX0 = 0.0;
         outlineOffset0[0] = outlineX0;
         double outlineY0 = 0.06;
         outlineOffset0[1] = outlineY0;
         wingOutlineOffsets[0] = outlineOffset0;
         double[] outlineOffset1 = new double[2];
         double outlineX1 = 0.26 * wingLength;
         outlineOffset1[0] = outlineX1;
         double outlineY1 = 0.115;
         outlineOffset1[1] = outlineY1;
         wingOutlineOffsets[1] = outlineOffset1;
         double[] outlineOffset2 = new double[]{wingLength, 0.0};
         double outlineY2 = 0.02;
         outlineOffset2[1] = outlineY2;
         wingOutlineOffsets[2] = outlineOffset2;
         double[] outlineOffset3 = new double[2];
         double outlineX3 = 0.86 * wingLength;
         outlineOffset3[0] = outlineX3;
         double outlineY3 = -0.125;
         outlineOffset3[1] = outlineY3;
         wingOutlineOffsets[3] = outlineOffset3;
         double[] outlineOffset4 = new double[2];
         double outlineX4 = 0.26 * wingLength;
         outlineOffset4[0] = outlineX4;
         double outlineY4 = -0.105;
         outlineOffset4[1] = outlineY4;
         wingOutlineOffsets[4] = outlineOffset4;
         double[] outlineOffset5 = new double[2];
         double outlineX5 = 0.0;
         outlineOffset5[0] = outlineX5;
         double outlineY5 = -0.06;
         outlineOffset5[1] = outlineY5;
         wingOutlineOffsets[5] = outlineOffset5;
         double[][] wingVertices = new double[6][];

         for (int outlinePointIndex = 0; outlinePointIndex < 6; outlinePointIndex++) {
            double forwardOffset = wingOutlineOffsets[outlinePointIndex][0];
            double sideOffset = wingOutlineOffsets[outlinePointIndex][1];
            wingVertices[outlinePointIndex] = WingGeometry.a(wingRoot[0] + wingAngleCosine * forwardOffset + wingNormalX * sideOffset, wingRoot[1] + wingAngleSine * forwardOffset + wingNormalY * sideOffset, wingRoot[2] + radialDepth(forwardOffset));
         }

         sink.a(wingVertices[0], wingVertices[1], wingVertices[4], wingVertices[5], accentColor, accentColor, bodyColor, accentColor);
         sink.a(wingVertices[1], wingVertices[2], wingVertices[3], wingVertices[4], bodyColor, WingGeometry.b(secondaryColor, 0.92), WingGeometry.b(secondaryColor, 0.72), bodyColor);

         for (byte veinSegment = 0; veinSegment < 5; veinSegment += 1) {
            double veinProgress = veinSegment / 5.0;
            double veinOpacity;
            if (sink.d) {
               veinOpacity = 0.35 + 0.65 * Math.pow(Math.max(0.0, Math.sin(6.283 * (animationPhase * 0.55 - veinProgress * 0.8 + wingIndex * 0.17))), 3.0);
            } else {
               veinOpacity = 0.7;
            }

            int veinBaseColor = WingGeometry.b(secondaryColor, 0.9);
            double veinAlpha = veinOpacity * 0.85;
            int veinColor = WingGeometry.a(veinBaseColor, -1, veinAlpha);
            sink.a(
               WingGeometry.a(wingVertices[veinSegment][0], wingVertices[veinSegment][1], wingVertices[veinSegment][2] + 0.006),
               WingGeometry.a(wingVertices[veinSegment + 1][0], wingVertices[veinSegment + 1][1], wingVertices[veinSegment + 1][2] + 0.006),
               0.02 + 0.014 * veinOpacity,
               0.02 + 0.014 * veinOpacity,
               veinColor,
               veinColor
            );
         }

         double[] centerVeinRoot = WingGeometry.a(wingRoot[0] + wingAngleCosine * 0.16 * wingLength, wingRoot[1] + wingAngleSine * 0.16 * wingLength, wingRoot[2] + radialDepth(0.16 * wingLength) + 0.008);
         double[] centerVeinTip = WingGeometry.a(wingRoot[0] + wingAngleCosine * 0.9 * wingLength, wingRoot[1] + wingAngleSine * 0.9 * wingLength, wingRoot[2] + radialDepth(0.9 * wingLength) + 0.008);
         int centerVeinColor = WingGeometry.b(WingGeometry.d(secondaryColor, 0.7), 0.85);
         double centerVeinOpacity = 0.95;
         sink.a(centerVeinRoot, centerVeinTip, 0.024, 0.008, centerVeinColor, WingGeometry.b(-1, centerVeinOpacity));

         for (byte innerVeinIndex = 1; innerVeinIndex <= 2; innerVeinIndex += 1) {
            double innerVeinDistance = wingLength * (0.3 + 0.22 * innerVeinIndex);
            double[] innerVeinRoot = WingGeometry.a(wingRoot[0] + wingAngleCosine * innerVeinDistance, wingRoot[1] + wingAngleSine * innerVeinDistance, wingRoot[2] + radialDepth(innerVeinDistance) + 0.01);
            sink.a(WingGeometry.a(innerVeinRoot, -0.024, 0.0, 0.0), WingGeometry.a(innerVeinRoot, 0.0, 0.024, 0.0), WingGeometry.a(innerVeinRoot, 0.024, 0.0, 0.0), WingGeometry.a(innerVeinRoot, 0.0, -0.024, 0.0), -1);
         }
      }

      sink.e = 0.02;

      for (byte ribSegment = 0; ribSegment < 5; ribSegment += 1) {
         sink.a(wingRoots[ribSegment], wingRoots[ribSegment + 1], 0.05, 0.05, WingGeometry.b(WingGeometry.d(secondaryColor, 0.55), 0.95), WingGeometry.b(WingGeometry.d(secondaryColor, 0.55), 0.95));
      }

      sink.a(bodyRoot, wingRoots[5], 0.05, 0.05, WingGeometry.b(WingGeometry.d(secondaryColor, 0.55), 0.95), WingGeometry.b(WingGeometry.d(secondaryColor, 0.55), 0.95));

      for (byte rootEmblemIndex = 0; rootEmblemIndex < 6; rootEmblemIndex += 1) {
         double[] rootEmblemCenter = WingGeometry.a(wingRoots[rootEmblemIndex], 0.0, 0.0, 0.03);
         sink.a(WingGeometry.a(rootEmblemCenter, -0.045, 0.0, 0.0), WingGeometry.a(rootEmblemCenter, 0.0, 0.045, 0.0), WingGeometry.a(rootEmblemCenter, 0.045, 0.0, 0.0), WingGeometry.a(rootEmblemCenter, 0.0, -0.045, 0.0), -1);
      }

      sink.e = 0.0;

      for (byte emblemSpokeIndex = 0; emblemSpokeIndex < 6; emblemSpokeIndex += 1) {
         double spokeAngleStart = emblemSpokeIndex * Math.PI / 3.0;
         double spokeAngleEnd = (emblemSpokeIndex + 1) * Math.PI / 3.0;
         double[] emblemCenter = WingGeometry.a(bodyRoot, 0.0, 0.0, 0.03);
         sink.a(
            emblemCenter,
            WingGeometry.a(emblemCenter, Math.cos(spokeAngleStart) * 0.15, Math.sin(spokeAngleStart) * 0.15, 0.0),
            WingGeometry.a(emblemCenter, Math.cos(spokeAngleEnd) * 0.15, Math.sin(spokeAngleEnd) * 0.15, 0.0),
            WingGeometry.b(WingGeometry.c(primaryColor, 0.3), 0.95),
            WingGeometry.b(secondaryColor, 0.95),
            WingGeometry.b(secondaryColor, 0.95)
         );
         double[] innerSpokePoint = WingGeometry.a(emblemCenter, Math.cos(spokeAngleStart) * 0.075, Math.sin(spokeAngleStart) * 0.075, 0.012);
         double[] outerSpokePoint = WingGeometry.a(emblemCenter, Math.cos(spokeAngleEnd) * 0.075, Math.sin(spokeAngleEnd) * 0.075, 0.012);
         double spokeOpacity = 0.9;
         sink.a(emblemCenter, innerSpokePoint, outerSpokePoint, WingGeometry.b(-1, spokeOpacity), WingGeometry.b(WingGeometry.d(secondaryColor, 0.5), 0.9), WingGeometry.b(WingGeometry.d(secondaryColor, 0.5), 0.9));
      }
   }

   private static double[] featherSurfacePoint(double[] anchor, double angleDegrees, double radius) {
      double angleRadians = Math.toRadians(angleDegrees);
      return WingGeometry.a(anchor[0] + Math.cos(angleRadians) * radius, anchor[1] + Math.sin(angleRadians) * radius, anchor[2] + radialDepth(radius));
   }

   private static double radialDepth(double radius) {
      return 0.3 * radius * radius;
   }

   static void g(WingRenderSink sink) {
      int primaryColor = sink.a;
      int secondaryColor = sink.b;
      double animationPhase = animationPhase(sink);
      addFairyPanel(sink, WingGeometry.a(0.05, 0.06, 0.0), 1.02, 1.45, 0.32, 0.0, 0.0, animationPhase);
      addFairyPanel(sink, WingGeometry.a(0.05, 0.05, 0.03), 0.42, 1.3, 0.27, 0.03, 1.7, animationPhase);
      addFairyPanel(sink, WingGeometry.a(0.05, 0.04, 0.06), -0.28, 1.08, 0.24, 0.06, 3.1, animationPhase);
      addFairyPanel(sink, WingGeometry.a(0.05, 0.03, 0.09), -0.8, 0.82, 0.17, 0.09, 4.4, animationPhase);

      for (int sparkIndex = 0; sparkIndex < 12; sparkIndex++) {
         double sparkAngle = 1.0 - WingGeometry.f(sparkIndex * 3 + 1) * 1.8;
         double sparkDistance = 0.5 + WingGeometry.f(sparkIndex * 3 + 2) * 1.05;
         double sparkPulse;
         if (sink.d) {
            sparkPulse = 0.5 + 0.5 * Math.sin(animationPhase * 3.0 + sparkIndex * 2.1);
         } else {
            sparkPulse = 0.7;
         }

         double sparkRadius = 0.012 + 0.016 * sparkPulse;
         double[] sparkCenter = WingGeometry.a(
            0.05 + Math.cos(sparkAngle) * sparkDistance, 0.05 + Math.sin(sparkAngle) * sparkDistance + Math.sin(animationPhase * 0.8 + sparkIndex) * 0.03, 0.04 + WingGeometry.f(sparkIndex * 3) * 0.12
         );
         int sparkColor = WingGeometry.b(WingGeometry.d(WingGeometry.a(primaryColor, secondaryColor, WingGeometry.f(sparkIndex + 5)), 0.8), 0.35 + 0.6 * sparkPulse);
         sink.a(WingGeometry.a(sparkCenter, -sparkRadius, 0.0, 0.0), WingGeometry.a(sparkCenter, 0.0, sparkRadius * 2.2, 0.0), WingGeometry.a(sparkCenter, sparkRadius, 0.0, 0.0), WingGeometry.a(sparkCenter, 0.0, -sparkRadius * 2.2, 0.0), sparkColor);
         sink.a(WingGeometry.a(sparkCenter, -sparkRadius * 2.2, 0.0, 0.0), WingGeometry.a(sparkCenter, 0.0, sparkRadius, 0.0), WingGeometry.a(sparkCenter, sparkRadius * 2.2, 0.0, 0.0), WingGeometry.a(sparkCenter, 0.0, -sparkRadius, 0.0), sparkColor);
      }
   }

   private static void addFairyPanel(WingRenderSink sink, double[] anchor, double heading, double length, double width, double depth, double colorPhase, double animationPhase) {
      double headingCosine = Math.cos(heading);
      double headingSine = Math.sin(heading);
      double normalX = -headingSine;
      double normalY = headingCosine;
      double[] sideCoordinates = new double[7];
      double sideCoordinate0 = -1.0;
      sideCoordinates[0] = sideCoordinate0;
      double sideCoordinate1 = -0.9;
      sideCoordinates[1] = sideCoordinate1;
      double sideCoordinate2 = -0.45;
      sideCoordinates[2] = sideCoordinate2;
      double sideCoordinate3 = 0.0;
      sideCoordinates[3] = sideCoordinate3;
      double sideCoordinate4 = 0.45;
      sideCoordinates[4] = sideCoordinate4;
      double sideCoordinate5 = 0.9;
      sideCoordinates[5] = sideCoordinate5;
      double sideCoordinate6 = 1.0;
      sideCoordinates[6] = sideCoordinate6;

      for (int lengthSegment = 0; lengthSegment < 9; lengthSegment++) {
         double startProgress = lengthSegment / 9.0;
         double endProgress = (lengthSegment + 1) / 9.0;

         for (int sideSegment = 0; sideSegment < sideCoordinates.length - 1; sideSegment++) {
            double[] topLeft = fairyPanelPoint(anchor, headingCosine, headingSine, normalX, normalY, length, width, startProgress, sideCoordinates[sideSegment], depth);
            double[] topRight = fairyPanelPoint(anchor, headingCosine, headingSine, normalX, normalY, length, width, startProgress, sideCoordinates[sideSegment + 1], depth);
            double[] bottomRight = fairyPanelPoint(anchor, headingCosine, headingSine, normalX, normalY, length, width, endProgress, sideCoordinates[sideSegment + 1], depth);
            double[] bottomLeft = fairyPanelPoint(anchor, headingCosine, headingSine, normalX, normalY, length, width, endProgress, sideCoordinates[sideSegment], depth);
            int topLeftColor = fairyPanelColor(sink, startProgress, sideCoordinates[sideSegment], colorPhase, animationPhase);
            int topRightColor = fairyPanelColor(sink, startProgress, sideCoordinates[sideSegment + 1], colorPhase, animationPhase);
            int bottomRightColor = fairyPanelColor(sink, endProgress, sideCoordinates[sideSegment + 1], colorPhase, animationPhase);
            int bottomLeftColor = fairyPanelColor(sink, endProgress, sideCoordinates[sideSegment], colorPhase, animationPhase);
            sink.a(topLeft, topRight, bottomRight, bottomLeft, topLeftColor, topRightColor, bottomRightColor, bottomLeftColor);
         }
      }

      int centerlineColor = WingGeometry.b(WingGeometry.d(WingGeometry.a(sink.a, sink.b, 0.5), 0.75), 0.6);
      double[] centerlineStart = fairyPanelPoint(anchor, headingCosine, headingSine, normalX, normalY, length, width, 0.0, 0.0, depth + 0.006);
      double[] centerlineEnd = fairyPanelPoint(anchor, headingCosine, headingSine, normalX, normalY, length, width, 0.96, 0.0, depth + 0.006);
      double centerlineWidth = 0.02;
      double centerlineCoreWidth = 0.007;
      sink.a(centerlineStart, centerlineEnd, centerlineWidth, centerlineCoreWidth, centerlineColor, centerlineColor);

      for (int ribIndex = 1; ribIndex <= 6; ribIndex++) {
         double ribProgress = ribIndex / 7.0 * 0.92;

         for (byte ribSide = -1; ribSide <= 1; ribSide += 2) {
            centerlineStart = fairyPanelPoint(anchor, headingCosine, headingSine, normalX, normalY, length, width, ribProgress, 0.0, depth + 0.006);
            double[] ribEnd = fairyPanelPoint(anchor, headingCosine, headingSine, normalX, normalY, length, width, Math.min(0.97, ribProgress + 0.1), ribSide * 0.93, depth + 0.006);
            sink.a(centerlineStart, ribEnd, 0.011, 0.006, centerlineColor, WingGeometry.b(centerlineColor, 0.35));
         }
      }

      double[] accentStart = fairyPanelPoint(anchor, headingCosine, headingSine, normalX, normalY, length, width, 0.74, 0.85, depth + 0.008);
      double[] accentEnd = fairyPanelPoint(anchor, headingCosine, headingSine, normalX, normalY, length, width, 0.8, 0.85, depth + 0.008);
      sink.a(accentStart, accentEnd, 0.03, 0.03, WingGeometry.b(WingGeometry.c(sink.a, 0.3), 0.85), WingGeometry.b(WingGeometry.c(sink.a, 0.3), 0.85));
   }

   private static double[] fairyPanelPoint(
      double[] anchor, double headingCosine, double headingSine, double normalX, double normalY, double length, double width, double progress, double side, double depth
   ) {
      double panelProfile = Math.pow(Math.sin(Math.PI * Math.pow(Math.min(1.0, Math.max(0.0, progress)), 0.72)), 0.85);
      double distanceAlongPanel = length * progress;
      double distanceAcrossPanel = width * panelProfile * side;
      return WingGeometry.a(
         anchor[0] + headingCosine * distanceAlongPanel + normalX * distanceAcrossPanel,
         anchor[1] + headingSine * distanceAlongPanel + normalY * distanceAcrossPanel,
         anchor[2] + depth + 0.1 * progress * progress * length
      );
   }

   private static int fairyPanelColor(WingRenderSink sink, double progress, double side, double colorPhase, double animationPhase) {
      double blend = 0.5 + 0.5 * Math.sin(progress * 4.2 + side * 1.3 + animationPhase * 1.3 + colorPhase);
      int blendedColor = WingGeometry.a(sink.a, sink.b, blend);
      double brightness = 0.26 + 0.62 * WingGeometry.b((Math.abs(side) - 0.72) / 0.28) + 0.1 * (1.0 - progress);
      return WingGeometry.b(WingGeometry.d(blendedColor, 0.18 + 0.12 * blend), brightness);
   }

   static void h(WingRenderSink sink) {
      int upperColor = WingGeometry.b(sink.a, 0.85);
      int lowerColor = WingGeometry.b(sink.b, 0.6);
      double[] leftRoot = WingGeometry.a(0.05, 0.12, 0.0);
      double[] leftTip = WingGeometry.a(0.9, 0.34, 0.55);
      double[] rightTip = WingGeometry.a(0.6, -0.6, 0.4);
      double[] rightRoot = WingGeometry.a(0.05, -0.4, 0.0);
            sink.a(leftRoot, leftTip, rightTip, rightRoot, upperColor);
      sink.a(WingGeometry.a(0.05, 0.05, 0.0), WingGeometry.a(0.55, 0.16, 0.34), WingGeometry.a(0.4, -0.42, 0.28), WingGeometry.a(0.05, -0.28, 0.0), lowerColor);
   }
}
