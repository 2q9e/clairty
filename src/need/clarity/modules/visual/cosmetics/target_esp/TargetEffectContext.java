package need.clarity.modules.visual.cosmetics.target_esp;

final class TargetEffectContext {
   final int a;
   final int b;
   final double c;
   final double d;
   final double e;
   final double f;
   final double g;
   final boolean h;
   final double[] i;

   TargetEffectContext(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double outerRadius, double shieldHalfHeight, double ageProgress) {
      this.a = renderContext.primaryColor;
      this.b = renderContext.secondaryColor;
      this.h = renderContext.animate;
      double wavePhase;
      if (this.h) {
         wavePhase = renderContext.animationTime;
      } else {
         wavePhase = 0.0;
      }

      this.c = wavePhase;
      this.d = renderContext.getRenderScale();
      this.e = shieldHalfHeight;
      this.g = ageProgress;
      this.i = renderContext.getCameraPositionInLocalSpace();
      double cameraEdgeFactor;
      if (this.i != null && Math.hypot(this.i[0], this.i[2]) < outerRadius * 0.98) {
         cameraEdgeFactor = 0.55;
      } else {
         cameraEdgeFactor = 1.0;
      }

      this.f = cameraEdgeFactor;
   }

   TargetEffectVertex a(double[] point, int noiseSeed) {
      TargetEffectVertex vertex = new TargetEffectVertex();
      vertex.a = noiseSeed;
      vertex.b = point[1] / this.e;
      double radialDistance = Math.hypot(point[0], point[2]);
      double radialDirectionX;
      if (radialDistance < 1.0E-9) {
         radialDirectionX = 1.0;
      } else {
         radialDirectionX = point[0] / radialDistance;
      }

      double radialDirectionZ;
      if (radialDistance < 1.0E-9) {
         radialDirectionZ = 0.0;
      } else {
         radialDirectionZ = point[2] / radialDistance;
      }

      if (this.i == null) {
         vertex.c = 0.5;
         vertex.d = false;
         vertex.h = 1.0;
      } else {
         double viewDeltaX = this.i[0] - point[0];
         double viewDeltaY = this.i[1] - point[1];
         double viewDeltaZ = this.i[2] - point[2];
         double viewDistance = Math.sqrt(viewDeltaX * viewDeltaX + viewDeltaY * viewDeltaY + viewDeltaZ * viewDeltaZ);
         double viewAlignment;
         if (viewDistance < 1.0E-9) {
            viewAlignment = 0.5;
         } else {
            viewAlignment = (viewDeltaX * radialDirectionX + viewDeltaZ * radialDirectionZ) / viewDistance;
         }

         vertex.c = 1.0 - Math.abs(viewAlignment);
         boolean backFacing;
         if (viewAlignment < 0.0) {
            backFacing = true;
         } else {
            backFacing = false;
         }

         vertex.d = backFacing;
         vertex.h = TargetEffectMath.cameraVisibility(this.i, point[0], point[1], point[2], this.d);
      }

      if (this.h) {
         double waveCenterY = -this.e + 2.0 * this.e * (this.c * 0.32 % 1.0);
         double vertexY = point[1];
         double waveCenterCopy = waveCenterY;
         double verticalWaveDistance = (vertexY - waveCenterCopy) / (0.16 * this.e + 0.08);
         vertex.e = Math.exp(-verticalWaveDistance * verticalWaveDistance);
         double vertexAngle = Math.atan2(point[2], point[0]);
         double orbitalPhase = this.c * 0.28;
         double normalizedAngle = vertexAngle / (Math.PI * 2);
         double orbitalHighlight = Math.exp(-TargetEffectMath.wrapUnitInterval(orbitalPhase - normalizedAngle) / 0.12);
         vertex.f = orbitalHighlight;
         if (noiseSeed >= 0) {
            double pulseHighlight = Math.pow(
               0.5
                  + 0.5
                     * Math.sin(
                        this.c * (0.9 + 1.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(noiseSeed * 7 + 2))
                           + 6.283 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(noiseSeed * 7 + 3)
                     ),
               9.0
            );
            vertex.g = pulseHighlight;
         }
      }

      return vertex;
   }

   private int a(TargetEffectVertex vertex, double alpha) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(this.b, this.a, 0.5 + 0.5 * vertex.b), alpha);
   }

   int a(TargetEffectVertex vertex, TargetEffectVertex modulationVertex) {
      int baseColor = this.a(vertex, 0.1 + 0.3 * vertex.c);
      double sparkleFactor = 0.85 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.b(modulationVertex.a * 7 + 1);
      double highlightIntensity = 0.05 + 0.2 * vertex.c * vertex.c + 0.22 * vertex.e + 0.24 * vertex.f + 0.4 * modulationVertex.g;
      double sparkleFactorCopy = sparkleFactor;
      double shimmerIntensity = highlightIntensity * sparkleFactorCopy;
      double facingAlpha;
      if (vertex.d) {
         facingAlpha = 0.6;
      } else {
         facingAlpha = 1.0;
      }

      double cameraEdgeFactor = this.f;
      double combinedVisibility = facingAlpha * cameraEdgeFactor * vertex.h * this.g;
      double finalOpacity = shimmerIntensity * combinedVisibility;
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(baseColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(this.a, 0.6), Math.min(1.0, vertex.f * 0.5 + vertex.e * 0.4)),
         Math.min(0.8, finalOpacity)
      );
   }

   int a(TargetEffectVertex vertex) {
      int baseColor = this.a(vertex, 0.35 + 0.3 * vertex.c);
      double colorIntensity = 0.34 + 0.4 * Math.pow(vertex.c, 1.5) + 0.4 * vertex.e + 0.35 * vertex.f;
      double facingAlpha;
      if (vertex.d) {
         facingAlpha = 0.65;
      } else {
         facingAlpha = 1.0;
      }

      double cameraEdgeFactor = this.f;
      double combinedVisibility = facingAlpha * cameraEdgeFactor * vertex.h * this.g;
      double computedOpacity = colorIntensity * combinedVisibility;
      double maximumOpacity = 0.95;
      double boundedOpacity = computedOpacity;
      double finalOpacity = Math.min(maximumOpacity, boundedOpacity);
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(baseColor, finalOpacity);
   }

   int a(TargetEffectVertex vertex, boolean highlightPass) {
      double baseAlpha;
      if (highlightPass) {
         baseAlpha = 0.35;
      } else {
         baseAlpha = 0.15;
      }

      int baseColor = this.a(vertex, baseAlpha);
      double effectAlpha;
      if (highlightPass) {
         effectAlpha = 0.05;
      } else {
         effectAlpha = 0.2;
      }

      double waveAlpha = 0.25 * vertex.e;
      double verticalVisibility;
      if (Math.abs(vertex.b) > 0.9) {
         verticalVisibility = 0.0;
      } else {
         verticalVisibility = 1.0;
      }

      double visibleWaveAlpha = waveAlpha * verticalVisibility;
      double finalOpacity = (effectAlpha + visibleWaveAlpha) * (this.f * vertex.h * this.g);
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(baseColor, Math.min(0.5, finalOpacity));
   }
}
