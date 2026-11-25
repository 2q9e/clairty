package need.clarity.modules.visual.wings;

import need.clarity.modules.visual.cosmetics.CosmeticSink;

public final class WingRenderSink extends need.clarity.modules.visual.cosmetics.CosmeticRenderContext {
   private double anchorX;
   private double anchorY;
   private double anchorZ;
   private double wingAxisXWorldX;
   private double wingAxisXWorldZ;
   private double wingAxisZWorldX;
   private double wingAxisZWorldZ;
   private double wingScale;
   private double flapCosine = 1.0;
   private double flapSine = 0.0;
   private double foldCosine = 1.0;
   private double foldSine = 0.0;
   public int wingIndex;
   private static final double[] FEATHER_WIDTH_FACTORS;

   public WingRenderSink(CosmeticSink sink, int primaryColor, int secondaryColor, double opacity, double animationTime, boolean animate) {
      super(sink, primaryColor, secondaryColor, opacity, animationTime, animate);
   }

   public void configureWingTransform(double[] anchorPosition, double wingAxisXWorldX, double wingAxisXWorldZ, double wingAxisZWorldX, double wingAxisZWorldZ, double wingScale, double flapAngle, double foldAngle, int wingIndex) {
      this.anchorX = anchorPosition[0];
      this.anchorY = anchorPosition[1];
      this.anchorZ = anchorPosition[2];
      this.wingAxisXWorldX = wingAxisXWorldX;
      this.wingAxisXWorldZ = wingAxisXWorldZ;
      this.wingAxisZWorldX = wingAxisZWorldX;
      this.wingAxisZWorldZ = wingAxisZWorldZ;
      this.wingScale = wingScale;
      this.wingIndex = wingIndex;
      this.flapCosine = Math.cos(flapAngle);
      this.flapSine = Math.sin(flapAngle);
      this.foldCosine = Math.cos(foldAngle);
      this.foldSine = Math.sin(foldAngle);
   }

   @Override
   public double[] transformPosition(double[] localPoint) {
      double localX = localPoint[0];
      double localY = localPoint[1];
      double localZ = localPoint[2];
      double rotatedX = localX * this.flapCosine - localY * this.flapSine;
      double rotatedY = localX * this.flapSine + localY * this.flapCosine;
      double foldedX = rotatedX * this.foldCosine;
      double foldedZ = localZ + rotatedX * this.foldSine;
      double[] worldPoint = new double[3];
      double worldX = this.anchorX + (this.wingAxisXWorldX * foldedX - this.wingAxisZWorldX * foldedZ) * this.wingScale;
      worldPoint[0] = worldX;
      double worldY = this.anchorY + rotatedY * this.wingScale;
      worldPoint[1] = worldY;
      double worldZ = this.anchorZ + (this.wingAxisXWorldZ * foldedX - this.wingAxisZWorldZ * foldedZ) * this.wingScale;
      worldPoint[2] = worldZ;
      return worldPoint;
   }

   public void drawFeather(double[] featherRoot, double featherAngle, double featherLength, double featherWidth, double angleOffset, double depthOffset, int rootColor, int middleColor, int tipColor, boolean addHighlights) {
      int sampleCount = FEATHER_WIDTH_FACTORS.length - 1;
      double sampleStep = featherLength / sampleCount;
      double centerX = featherRoot[0];
      double centerY = featherRoot[1];
      double currentAngle = featherAngle;
      double[] previousLeftPoint = null;
      double[] previousRightPoint = null;
      int previousColor = rootColor;
      double[] previousCenterPoint = featherRoot;

      for (int sampleIndex = 0; sampleIndex <= sampleCount; sampleIndex++) {
         double sampleProgress = (double)sampleIndex / sampleCount;
         double sampleZ = featherRoot[2] + depthOffset * sampleProgress * sampleProgress;
         double perpendicularX = -Math.sin(currentAngle);
         double perpendicularY = Math.cos(currentAngle);
         double halfWidth = featherWidth * FEATHER_WIDTH_FACTORS[sampleIndex] * 0.5;
         double[] leftPoint = need.clarity.modules.visual.wings.WingGeometry.point(centerX + perpendicularX * halfWidth, centerY + perpendicularY * halfWidth, sampleZ);
         double[] rightPoint = need.clarity.modules.visual.wings.WingGeometry.point(centerX - perpendicularX * halfWidth, centerY - perpendicularY * halfWidth, sampleZ);
         int sampleColor;
         if (sampleProgress < 0.5) {
            sampleColor = need.clarity.modules.visual.wings.WingGeometry.blendArgb(rootColor, middleColor, sampleProgress * 2.0);
         } else {
            sampleColor = need.clarity.modules.visual.wings.WingGeometry.blendArgb(middleColor, tipColor, (sampleProgress - 0.5) * 2.0);
         }

         if (sampleIndex > 0) {
            this.drawQuad(previousLeftPoint, previousRightPoint, rightPoint, leftPoint, previousColor, previousColor, sampleColor, sampleColor);
         }

         previousLeftPoint = leftPoint;
         previousRightPoint = rightPoint;
         previousColor = sampleColor;
         previousCenterPoint = need.clarity.modules.visual.wings.WingGeometry.point(centerX, centerY, sampleZ);
         centerX += Math.cos(currentAngle) * sampleStep;
         centerY += Math.sin(currentAngle) * sampleStep;
         currentAngle += angleOffset * sampleStep;
      }

      if (addHighlights) {
         double[] featherRootCap = need.clarity.modules.visual.wings.WingGeometry.point(featherRoot[0], featherRoot[1], featherRoot[2] + 0.004);
         double[] featherTipCap = need.clarity.modules.visual.wings.WingGeometry.point(previousCenterPoint[0], previousCenterPoint[1], previousCenterPoint[2] + 0.004);
         double rootDetailWidth = featherWidth * 0.09;
         double tipDetailWidth = featherWidth * 0.02;
         int rootDetailColor = need.clarity.modules.visual.wings.WingGeometry.blendTowardWhite(middleColor, 0.6);
         int tipDetailColor = need.clarity.modules.visual.wings.WingGeometry.scaleAlpha(need.clarity.modules.visual.wings.WingGeometry.blendTowardWhite(tipColor, 0.5), 0.8);
         this.drawLine(featherRootCap, featherTipCap, rootDetailWidth, tipDetailWidth, rootDetailColor, tipDetailColor);
      }
   }

   static {
      double[] featherWidthFactors = new double[5];
      double narrowFeatherWidth = 0.55;
      featherWidthFactors[0] = narrowFeatherWidth;
      double midFeatherWidth = 0.92;
      featherWidthFactors[1] = midFeatherWidth;
      double fullFeatherWidth = 1.0;
      featherWidthFactors[2] = fullFeatherWidth;
      double tipFeatherWidth = 0.72;
      featherWidthFactors[3] = tipFeatherWidth;
      double zeroFeatherWidth = 0.0;
      featherWidthFactors[4] = zeroFeatherWidth;
      FEATHER_WIDTH_FACTORS = featherWidthFactors;
   }
}
