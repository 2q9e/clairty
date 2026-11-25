package need.clarity.modules.visual.cosmetics.target_esp;

final class TargetEffectContext {
   final int primaryColor;
   final int secondaryColor;
   final double animationTime;
   final double renderScale;
   final double shieldHalfHeight;
   final double cameraEdgeVisibility;
   final double ageProgress;
   final boolean animate;
   final double[] cameraPosition;
   TargetEffectContext(need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext, double outerRadius, double shieldHalfHeight, double ageProgress) {
      this.primaryColor = renderContext.primaryColor;
      this.secondaryColor = renderContext.secondaryColor;
      this.animate = renderContext.animate;
      double wavePhase;
      if (this.animate) {
         wavePhase = renderContext.animationTime;
      } else {
         wavePhase = 0.0;
      }

      this.animationTime = wavePhase;
      this.renderScale = renderContext.getRenderScale();
      this.shieldHalfHeight = shieldHalfHeight;
      this.ageProgress = ageProgress;
      this.cameraPosition = renderContext.getCameraPositionInLocalSpace();
      double cameraEdgeFactor;
      if (this.cameraPosition != null && Math.hypot(this.cameraPosition[0], this.cameraPosition[2]) < outerRadius * 0.98) {
         cameraEdgeFactor = 0.55;
      } else {
         cameraEdgeFactor = 1.0;
      }

      this.cameraEdgeVisibility = cameraEdgeFactor;
   }

   TargetEffectVertex createVertex(double[] point, int noiseSeed) {
      TargetEffectVertex vertex = new TargetEffectVertex();
      vertex.noiseSeed = noiseSeed;
      vertex.normalizedHeight = point[1] / this.shieldHalfHeight;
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

      if (this.cameraPosition == null) {
         vertex.viewFacingFactor = 0.5;
         vertex.backFacing = false;
         vertex.cameraVisibility = 1.0;
      } else {
         double viewDeltaX = this.cameraPosition[0] - point[0];
         double viewDeltaY = this.cameraPosition[1] - point[1];
         double viewDeltaZ = this.cameraPosition[2] - point[2];
         double viewDistance = Math.sqrt(viewDeltaX * viewDeltaX + viewDeltaY * viewDeltaY + viewDeltaZ * viewDeltaZ);
         double viewAlignment;
         if (viewDistance < 1.0E-9) {
            viewAlignment = 0.5;
         } else {
            viewAlignment = (viewDeltaX * radialDirectionX + viewDeltaZ * radialDirectionZ) / viewDistance;
         }

         vertex.viewFacingFactor = 1.0 - Math.abs(viewAlignment);
         boolean backFacing;
         if (viewAlignment < 0.0) {
            backFacing = true;
         } else {
            backFacing = false;
         }

         vertex.backFacing = backFacing;
         vertex.cameraVisibility = TargetEffectMath.cameraVisibility(this.cameraPosition, point[0], point[1], point[2], this.renderScale);
      }

      if (this.animate) {
         double waveCenterY = -this.shieldHalfHeight + 2.0 * this.shieldHalfHeight * (this.animationTime * 0.32 % 1.0);
         double vertexY = point[1];
         double waveCenterCopy = waveCenterY;
         double verticalWaveDistance = (vertexY - waveCenterCopy) / (0.16 * this.shieldHalfHeight + 0.08);
         vertex.waveHighlight = Math.exp(-verticalWaveDistance * verticalWaveDistance);
         double vertexAngle = Math.atan2(point[2], point[0]);
         double orbitalPhase = this.animationTime * 0.28;
         double normalizedAngle = vertexAngle / (Math.PI * 2);
         double orbitalHighlight = Math.exp(-TargetEffectMath.wrapUnitInterval(orbitalPhase - normalizedAngle) / 0.12);
         vertex.orbitalHighlight = orbitalHighlight;
         if (noiseSeed >= 0) {
            double pulseHighlight = Math.pow(
               0.5
                  + 0.5
                     * Math.sin(
                        this.animationTime * (0.9 + 1.6 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(noiseSeed * 7 + 2))
                           + 6.283 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(noiseSeed * 7 + 3)
                     ),
               9.0
            );
            vertex.pulseHighlight = pulseHighlight;
         }
      }

      return vertex;
   }

   private int blendBaseColor(TargetEffectVertex vertex, double alpha) {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(this.secondaryColor, this.primaryColor, 0.5 + 0.5 * vertex.normalizedHeight), alpha);
   }

   int colorForGridFace(TargetEffectVertex vertex, TargetEffectVertex modulationVertex) {
      int baseColor = this.blendBaseColor(vertex, 0.1 + 0.3 * vertex.viewFacingFactor);
      double sparkleFactor = 0.85 + 0.3 * need.clarity.modules.visual.cosmetics.CosmeticGeometry.seededRandom(modulationVertex.noiseSeed * 7 + 1);
      double highlightIntensity = 0.05 + 0.2 * vertex.viewFacingFactor * vertex.viewFacingFactor + 0.22 * vertex.waveHighlight + 0.24 * vertex.orbitalHighlight + 0.4 * modulationVertex.pulseHighlight;
      double sparkleFactorCopy = sparkleFactor;
      double shimmerIntensity = highlightIntensity * sparkleFactorCopy;
      double facingAlpha;
      if (vertex.backFacing) {
         facingAlpha = 0.6;
      } else {
         facingAlpha = 1.0;
      }

      double cameraEdgeFactor = this.cameraEdgeVisibility;
      double combinedVisibility = facingAlpha * cameraEdgeFactor * vertex.cameraVisibility * this.ageProgress;
      double finalOpacity = shimmerIntensity * combinedVisibility;
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(
         need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(baseColor, need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendTowardWhite(this.primaryColor, 0.6), Math.min(1.0, vertex.orbitalHighlight * 0.5 + vertex.waveHighlight * 0.4)),
         Math.min(0.8, finalOpacity)
      );
   }

   int colorForSurfaceVertex(TargetEffectVertex vertex) {
      int baseColor = this.blendBaseColor(vertex, 0.35 + 0.3 * vertex.viewFacingFactor);
      double colorIntensity = 0.34 + 0.4 * Math.pow(vertex.viewFacingFactor, 1.5) + 0.4 * vertex.waveHighlight + 0.35 * vertex.orbitalHighlight;
      double facingAlpha;
      if (vertex.backFacing) {
         facingAlpha = 0.65;
      } else {
         facingAlpha = 1.0;
      }

      double cameraEdgeFactor = this.cameraEdgeVisibility;
      double combinedVisibility = facingAlpha * cameraEdgeFactor * vertex.cameraVisibility * this.ageProgress;
      double computedOpacity = colorIntensity * combinedVisibility;
      double maximumOpacity = 0.95;
      double boundedOpacity = computedOpacity;
      double finalOpacity = Math.min(maximumOpacity, boundedOpacity);
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(baseColor, finalOpacity);
   }

   int colorForWavePass(TargetEffectVertex vertex, boolean highlightPass) {
      double baseAlpha;
      if (highlightPass) {
         baseAlpha = 0.35;
      } else {
         baseAlpha = 0.15;
      }

      int baseColor = this.blendBaseColor(vertex, baseAlpha);
      double effectAlpha;
      if (highlightPass) {
         effectAlpha = 0.05;
      } else {
         effectAlpha = 0.2;
      }

      double waveAlpha = 0.25 * vertex.waveHighlight;
      double verticalVisibility;
      if (Math.abs(vertex.normalizedHeight) > 0.9) {
         verticalVisibility = 0.0;
      } else {
         verticalVisibility = 1.0;
      }

      double visibleWaveAlpha = waveAlpha * verticalVisibility;
      double finalOpacity = (effectAlpha + visibleWaveAlpha) * (this.cameraEdgeVisibility * vertex.cameraVisibility * this.ageProgress);
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.withAlpha(baseColor, Math.min(0.5, finalOpacity));
   }
}
