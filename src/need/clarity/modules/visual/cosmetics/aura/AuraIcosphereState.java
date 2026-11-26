package need.clarity.modules.visual.cosmetics.aura;

import java.util.ArrayList;

final class AuraIcosphereState {
   final int a;
   final int b;
   final int c;
   final double d;
   final double e;
   final double f;
   final double g;
   final boolean h;
   final double[] i;
   final double[][] j;
   final double[] k;

   AuraIcosphereState(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, AuraIcosphereSettings settings) {
      this.a = renderContext.primaryColor;
      this.b = renderContext.secondaryColor;
      this.c = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(renderContext.primaryColor, renderContext.secondaryColor, 0.5), 0.82);
      this.h = renderContext.animate;
      double animationTime;
      if (this.h) {
         animationTime = renderContext.animationTime;
      } else {
         animationTime = 0.0;
      }

      this.e = animationTime;
      this.f = renderContext.getRenderScale();
      double configuredRadius = settings.radius();
      double breathingScale;
      if (this.h) {
         breathingScale = 1.0 + 0.012 * Math.sin(this.e * 1.6);
      } else {
         breathingScale = 1.0;
      }

      double animatedRadius = configuredRadius * breathingScale;
      this.d = animatedRadius;
      this.i = renderContext.getCameraPositionInLocalSpace();
      double edgeVisibility;
      if (this.i != null && Math.sqrt(need.clarity.modules.visual.cosmetics.CosmeticGeometry.dotProduct(this.i, this.i)) < settings.radius() * 0.98) {
         edgeVisibility = 0.55;
      } else {
         edgeVisibility = 1.0;
      }

      this.g = edgeVisibility;
      ArrayList<double[]> rippleDirections = new ArrayList<>();
      ArrayList<Double> rippleProgressValues = new ArrayList<>();

      for (AuraRippleSample rippleSample : settings.ripples()) {
         double rippleDistance = Math.sqrt(rippleSample.dx() * rippleSample.dx() + rippleSample.dy() * rippleSample.dy() + rippleSample.dz() * rippleSample.dz());
         if (!(rippleDistance < 1.0E-9) && !(rippleSample.age() < 0.0) && !(rippleSample.age() > 1.3)) {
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

      this.j = rippleDirections.toArray(new double[0][]);
      this.k = rippleProgressValues.stream().mapToDouble(Double::doubleValue).toArray();
   }

   double a(double[] direction) {
      double totalRippleIntensity = 0.0;

      for (int rippleIndex = 0; rippleIndex < this.j.length; rippleIndex++) {
         double angularDistance = Math.acos(Math.max(-1.0, Math.min(1.0, need.clarity.modules.visual.cosmetics.CosmeticGeometry.dotProduct(direction, this.j[rippleIndex]))));
         double rippleProgress = this.k[rippleIndex];
         double ageProgress = rippleProgress / 1.3;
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

   AuraIcosphereVertex a(double[] direction, double radiusScale) {
      AuraIcosphereVertex vertex = new AuraIcosphereVertex();
      vertex.b = direction[1];
      double rippleDisplacement;
      if (this.j.length == 0) {
         rippleDisplacement = 0.0;
      } else {
         rippleDisplacement = this.a(direction);
      }

      vertex.f = rippleDisplacement;
      double vertexRadius = this.d * (radiusScale + 0.035 * vertex.f);
      vertex.a = need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(direction[0] * vertexRadius, direction[1] * vertexRadius, direction[2] * vertexRadius);
      if (this.i == null) {
         vertex.c = 0.5;
         vertex.d = false;
         vertex.g = 1.0;
      } else {
         double displacementX = this.i[0] - vertex.a[0];
         double displacementY = this.i[1] - vertex.a[1];
         double displacementZ = this.i[2] - vertex.a[2];
         double displacementDistance = Math.sqrt(displacementX * displacementX + displacementY * displacementY + displacementZ * displacementZ);
         double displacementAlignment;
         if (displacementDistance < 1.0E-9) {
            displacementAlignment = 0.5;
         } else {
            displacementAlignment = (displacementX * direction[0] + displacementY * direction[1] + displacementZ * direction[2]) / displacementDistance;
         }

         vertex.c = 1.0 - Math.abs(displacementAlignment);
         boolean backFacing;
         if (displacementAlignment < 0.0) {
            backFacing = true;
         } else {
            backFacing = false;
         }

         vertex.d = backFacing;
         vertex.g = need.clarity.modules.visual.cosmetics.aura.AuraGeometryUtils.cameraDistanceVisibility(this.i, vertex.a[0], vertex.a[1], vertex.a[2], this.f);
      }

      vertex.e = 0.0;
      if (this.h) {
         double travelingBandCenter = -1.05 + 2.1 * (this.e * 0.22 % 1.0);
         double directionY = direction[1];
         double bandCenterY = travelingBandCenter;
         double distanceFromBand = (directionY - bandCenterY) / 0.16;
         vertex.e = Math.exp(-distanceFromBand * distanceFromBand);
      }

      return vertex;
   }

   double a(int noiseIndex, boolean boostCenter) {
      double brightness = 0.85 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(noiseIndex * 7 + 1);
      if (this.h) {
         double pulse = 0.5
            + 0.5
               * Math.sin(
                  this.e * (0.9 + 1.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(noiseIndex * 7 + 2))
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

   private int a(AuraIcosphereVertex vertex, double alpha) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(this.b, this.a, 0.5 + 0.5 * vertex.b), alpha);
   }

   int a(AuraIcosphereVertex vertex, double opacityScale, boolean highlightPass) {
      int baseColor = this.a(vertex, 0.1 + 0.3 * vertex.c);
      if (highlightPass) {
         baseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(
            baseColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(this.a, this.b, 0.5 - 0.5 * vertex.b), 0.35), 0.5
         );
      }

      int litColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(baseColor, this.c, Math.min(1.0, vertex.f * 0.8));
      double vertexOpacity = (0.055 + 0.22 * vertex.c * vertex.c + 0.16 * vertex.e + 0.7 * vertex.f) * opacityScale;
      double faceVisibility;
      if (vertex.d) {
         faceVisibility = 0.6;
      } else {
         faceVisibility = 1.0;
      }

      double edgeVisibility = this.g;
      double combinedVisibility = faceVisibility * edgeVisibility * vertex.g;
      double finalOpacity = vertexOpacity * combinedVisibility;
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(litColor, Math.min(0.85, finalOpacity));
   }

   int a(AuraIcosphereVertex vertex) {
      int baseColor = need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(this.a(vertex, 0.35 + 0.3 * vertex.c), this.c, Math.min(1.0, vertex.f * 0.9));
      double vertexOpacity = 0.32 + 0.42 * Math.pow(vertex.c, 1.5) + 0.45 * vertex.e + 0.6 * vertex.f;
      double faceVisibility;
      if (vertex.d) {
         faceVisibility = 0.65;
      } else {
         faceVisibility = 1.0;
      }

      double edgeVisibility = this.g;
      double combinedVisibility = faceVisibility * edgeVisibility * vertex.g;
      double finalOpacity = vertexOpacity * combinedVisibility;
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(baseColor, Math.min(0.95, finalOpacity));
   }
}
