package need.clarity.modules.visual.cosmetics.aura;

import java.util.ArrayList;

final class AuraIcosphereState {
   final int primaryColor;
   final int secondaryColor;
   final int highlightColor;
   final double sphereRadius;
   final double animationTime;
   final double renderScale;
   final double edgeVisibility;
   final boolean animated;
   final double[] cameraPosition;
   final double[][] rippleDirections;
   final double[] rippleAges;

   AuraIcosphereState(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, AuraIcosphereSettings settings) {
      this.primaryColor = renderContext.primaryColor;
      this.secondaryColor = renderContext.secondaryColor;
      this.highlightColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(renderContext.primaryColor, renderContext.secondaryColor, 0.5), 0.82);
      this.animated = renderContext.animate;
      double animationTime;
      if (this.animated) {
         animationTime = renderContext.animationTime;
      } else {
         animationTime = 0.0;
      }

      this.animationTime = animationTime;
      this.renderScale = renderContext.getRenderScale();
      double configuredRadius = settings.radius();
      double breathingScale;
      if (this.animated) {
         breathingScale = 1.0 + 0.012 * Math.sin(this.animationTime * 1.6);
      } else {
         breathingScale = 1.0;
      }

      double animatedRadius = configuredRadius * breathingScale;
      this.sphereRadius = animatedRadius;
      this.cameraPosition = renderContext.getCameraPositionInLocalSpace();
      double edgeVisibility;
      if (this.cameraPosition != null && Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.dotProduct(this.cameraPosition, this.cameraPosition)) < settings.radius() * 0.98) {
         edgeVisibility = 0.55;
      } else {
         edgeVisibility = 1.0;
      }

      this.edgeVisibility = edgeVisibility;
      ArrayList<double[]> rippleDirections = new ArrayList<>();
      ArrayList<Double> rippleProgressValues = new ArrayList<>();

      for (AuraRippleSample rippleSample : settings.ripples()) {
         double rippleDistance = Math.sqrt(rippleSample.dx() * rippleSample.dx() + rippleSample.dy() * rippleSample.dy() + rippleSample.dz() * rippleSample.dz());
         if (!(rippleDistance < 1.0E-9) && !(rippleSample.age() < 0.0) && !(rippleSample.age() > AuraIcosphereRenderer.MAX_RIPPLE_AGE_SECONDS)) {
            double[] normalizedDirection = new double[3];
            double normalizedX = rippleSample.dx() / rippleDistance;
            normalizedDirection[0] = normalizedX;
            double normalizedY = rippleSample.dy() / rippleDistance;
            normalizedDirection[1] = normalizedY;
            double normalizedZ = rippleSample.dz() / rippleDistance;
            normalizedDirection[2] = normalizedZ;
            rippleDirections.add(normalizedDirection);
            rippleProgressValues.add(rippleSample.age());
         }
      }

      this.rippleDirections = rippleDirections.toArray(new double[0][]);
      this.rippleAges = rippleProgressValues.stream().mapToDouble(Double::doubleValue).toArray();
   }

   double rippleDisplacementAt(double[] direction) {
      double totalRippleIntensity = 0.0;

      for (int rippleIndex = 0; rippleIndex < this.rippleDirections.length; rippleIndex++) {
         double angularDistance = Math.acos(Math.max(-1.0, Math.min(1.0, need.clarity.modules.visual.cosmetics.CosmeticGeometry.dotProduct(direction, this.rippleDirections[rippleIndex]))));
         double rippleProgress = this.rippleAges[rippleIndex];
         double ageProgress = rippleProgress / AuraIcosphereRenderer.MAX_RIPPLE_AGE_SECONDS;
         double wavefrontAngle = 3.2 * rippleProgress;
         double waveWidth = 0.4 + 0.25 * ageProgress;
         double frontDistance = (angularDistance - wavefrontAngle) / waveWidth;
         double trailingFrontDistance = (angularDistance - wavefrontAngle * 0.62) / waveWidth;
         double ageFade = Math.pow(1.0 - ageProgress, 1.0);
         double waveContribution = Math.exp(-frontDistance * frontDistance) + 0.45 * Math.exp(-trailingFrontDistance * trailingFrontDistance);
         double centerGlow = Math.exp(-angularDistance * angularDistance / 0.3) * Math.max(0.0, 1.0 - rippleProgress / 0.3);
         double waveContributionCopy = waveContribution;
         double ageFadeCopy = ageFade;
         double rippleContribution = waveContributionCopy * ageFadeCopy * 1.2 + centerGlow;
         totalRippleIntensity += rippleContribution;
      }

      return Math.min(1.3, totalRippleIntensity);
   }

   AuraIcosphereVertex createVertex(double[] direction, double radiusScale) {
      AuraIcosphereVertex vertex = new AuraIcosphereVertex();
      vertex.directionY = direction[1];
      double rippleDisplacement;
      if (this.rippleDirections.length == 0) {
         rippleDisplacement = 0.0;
      } else {
         rippleDisplacement = this.rippleDisplacementAt(direction);
      }

      vertex.rippleDisplacement = rippleDisplacement;
      double vertexRadius = this.sphereRadius * (radiusScale + 0.035 * vertex.rippleDisplacement);
      vertex.position = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(direction[0] * vertexRadius, direction[1] * vertexRadius, direction[2] * vertexRadius);
      if (this.cameraPosition == null) {
         vertex.viewEdgeFactor = 0.5;
         vertex.backFacing = false;
         vertex.cameraVisibility = 1.0;
      } else {
         double displacementX = this.cameraPosition[0] - vertex.position[0];
         double displacementY = this.cameraPosition[1] - vertex.position[1];
         double displacementZ = this.cameraPosition[2] - vertex.position[2];
         double displacementDistance = Math.sqrt(displacementX * displacementX + displacementY * displacementY + displacementZ * displacementZ);
         double displacementAlignment;
         if (displacementDistance < 1.0E-9) {
            displacementAlignment = 0.5;
         } else {
            displacementAlignment = (displacementX * direction[0] + displacementY * direction[1] + displacementZ * direction[2]) / displacementDistance;
         }

         vertex.viewEdgeFactor = 1.0 - Math.abs(displacementAlignment);
         boolean backFacing;
         if (displacementAlignment < 0.0) {
            backFacing = true;
         } else {
            backFacing = false;
         }

         vertex.backFacing = backFacing;
         vertex.cameraVisibility = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(this.cameraPosition, vertex.position[0], vertex.position[1], vertex.position[2], this.renderScale);
      }

      vertex.travelingBandIntensity = 0.0;
      if (this.animated) {
         double travelingBandCenter = -1.05 + 2.1 * (this.animationTime * 0.22 % 1.0);
         double directionY = direction[1];
         double bandCenterY = travelingBandCenter;
         double distanceFromBand = (directionY - bandCenterY) / 0.16;
         vertex.travelingBandIntensity = Math.exp(-distanceFromBand * distanceFromBand);
      }

      return vertex;
   }

   double vertexBrightness(int noiseIndex, boolean boostCenter) {
      double brightness = 0.85 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(noiseIndex * 7 + 1);
      if (this.animated) {
         double pulse = 0.5
            + 0.5
               * Math.sin(
                  this.animationTime * (0.9 + 1.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(noiseIndex * 7 + 2))
                     + 6.283 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(noiseIndex * 7 + 3)
               );
         double pulseStrength = 0.55;
         double pulseCurve = Math.pow(pulse, 9.0);
         double pulseBrightness = pulseStrength * pulseCurve;
         brightness += pulseBrightness;
      }

      double resultBrightness;
      if (boostCenter) {
         resultBrightness = brightness * 1.45;
      } else {
         resultBrightness = brightness;
      }

      return resultBrightness;
   }

   private int baseVertexColor(AuraIcosphereVertex vertex, double alpha) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(this.secondaryColor, this.primaryColor, 0.5 + 0.5 * vertex.directionY), alpha);
   }

   int surfaceVertexColor(AuraIcosphereVertex vertex, double opacityScale, boolean highlightPass) {
      int baseColor = this.baseVertexColor(vertex, 0.1 + 0.3 * vertex.viewEdgeFactor);
      if (highlightPass) {
         baseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            baseColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(this.primaryColor, this.secondaryColor, 0.5 - 0.5 * vertex.directionY), 0.35), 0.5
         );
      }

      int litColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(baseColor, this.highlightColor, Math.min(1.0, vertex.rippleDisplacement * 0.8));
      double vertexOpacity = (0.055 + 0.22 * vertex.viewEdgeFactor * vertex.viewEdgeFactor + 0.16 * vertex.travelingBandIntensity + 0.7 * vertex.rippleDisplacement) * opacityScale;
      double faceVisibility;
      if (vertex.backFacing) {
         faceVisibility = 0.6;
      } else {
         faceVisibility = 1.0;
      }

      double edgeVisibility = this.edgeVisibility;
      double combinedVisibility = faceVisibility * edgeVisibility * vertex.cameraVisibility;
      double finalOpacity = vertexOpacity * combinedVisibility;
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(litColor, Math.min(0.85, finalOpacity));
   }

   int faceCenterColor(AuraIcosphereVertex vertex) {
      int baseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(this.baseVertexColor(vertex, 0.35 + 0.3 * vertex.viewEdgeFactor), this.highlightColor, Math.min(1.0, vertex.rippleDisplacement * 0.9));
      double vertexOpacity = 0.32 + 0.42 * Math.pow(vertex.viewEdgeFactor, 1.5) + 0.45 * vertex.travelingBandIntensity + 0.6 * vertex.rippleDisplacement;
      double faceVisibility;
      if (vertex.backFacing) {
         faceVisibility = 0.65;
      } else {
         faceVisibility = 1.0;
      }

      double edgeVisibility = this.edgeVisibility;
      double combinedVisibility = faceVisibility * edgeVisibility * vertex.cameraVisibility;
      double finalOpacity = vertexOpacity * combinedVisibility;
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(baseColor, Math.min(0.95, finalOpacity));
   }
}
