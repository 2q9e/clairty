package need.clarity.modules.visual.wings;

import need.clarity.modules.visual.cosmetics.CosmeticSink;

public final class WingRenderSink extends need.clarity.modules.visual.cosmetics.CosmeticRenderContext {
   private double k;
   private double l;
   private double m;
   private double n;
   private double o;
   private double p;
   private double q;
   private double r;
   private double s = 1.0;
   private double t = 0.0;
   private double u = 1.0;
   private double v = 0.0;
   public int j;
   private static final double[] w;

   public WingRenderSink(CosmeticSink sink, int primaryColor, int secondaryColor, double opacity, double animationTime, boolean animate) {
      super(sink, primaryColor, secondaryColor, opacity, animationTime, animate);
   }

   public void a(double[] anchorPosition, double backAnchorXAxisX, double backAnchorXAxisZ, double backAnchorZAxisX, double backAnchorZAxisZ, double wingScale, double flapAngle, double foldAngle, int wingIndex) {
      this.k = anchorPosition[0];
      this.l = anchorPosition[1];
      this.m = anchorPosition[2];
      this.n = backAnchorXAxisX;
      this.o = backAnchorXAxisZ;
      this.p = backAnchorZAxisX;
      this.q = backAnchorZAxisZ;
      this.r = wingScale;
      this.j = wingIndex;
      this.s = Math.cos(flapAngle);
      this.t = Math.sin(flapAngle);
      this.u = Math.cos(foldAngle);
      this.v = Math.sin(foldAngle);
   }

   @Override
   public double[] a(double[] localPoint) {
      double localX = localPoint[0];
      double localY = localPoint[1];
      double localZ = localPoint[2];
      double rotatedX = localX * this.s - localY * this.t;
      double rotatedY = localX * this.t + localY * this.s;
      double foldedX = rotatedX * this.u;
      double foldedZ = localZ + rotatedX * this.v;
      double[] worldPoint = new double[3];
      double worldX = this.k + (this.n * foldedX - this.p * foldedZ) * this.r;
      worldPoint[0] = worldX;
      double worldY = this.l + rotatedY * this.r;
      worldPoint[1] = worldY;
      double worldZ = this.m + (this.o * foldedX - this.q * foldedZ) * this.r;
      worldPoint[2] = worldZ;
      return worldPoint;
   }

   public void a(double[] featherRoot, double featherAngle, double featherLength, double featherWidth, double angleOffset, double depthOffset, int rootColor, int middleColor, int tipColor, boolean addHighlights) {
      int sampleCount = w.length - 1;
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
         double halfWidth = featherWidth * w[sampleIndex] * 0.5;
         double[] leftPoint = need.clarity.modules.visual.wings.WingGeometry.a(centerX + perpendicularX * halfWidth, centerY + perpendicularY * halfWidth, sampleZ);
         double[] rightPoint = need.clarity.modules.visual.wings.WingGeometry.a(centerX - perpendicularX * halfWidth, centerY - perpendicularY * halfWidth, sampleZ);
         int sampleColor;
         if (sampleProgress < 0.5) {
            sampleColor = need.clarity.modules.visual.wings.WingGeometry.a(rootColor, middleColor, sampleProgress * 2.0);
         } else {
            sampleColor = need.clarity.modules.visual.wings.WingGeometry.a(middleColor, tipColor, (sampleProgress - 0.5) * 2.0);
         }

         if (sampleIndex > 0) {
            this.a(previousLeftPoint, previousRightPoint, rightPoint, leftPoint, previousColor, previousColor, sampleColor, sampleColor);
         }

         previousLeftPoint = leftPoint;
         previousRightPoint = rightPoint;
         previousColor = sampleColor;
         previousCenterPoint = need.clarity.modules.visual.wings.WingGeometry.a(centerX, centerY, sampleZ);
         centerX += Math.cos(currentAngle) * sampleStep;
         centerY += Math.sin(currentAngle) * sampleStep;
         currentAngle += angleOffset * sampleStep;
      }

      if (addHighlights) {
         double[] featherRootCap = need.clarity.modules.visual.wings.WingGeometry.a(featherRoot[0], featherRoot[1], featherRoot[2] + 0.004);
         double[] featherTipCap = need.clarity.modules.visual.wings.WingGeometry.a(previousCenterPoint[0], previousCenterPoint[1], previousCenterPoint[2] + 0.004);
         double rootDetailWidth = featherWidth * 0.09;
         double tipDetailWidth = featherWidth * 0.02;
         int rootDetailColor = need.clarity.modules.visual.wings.WingGeometry.d(middleColor, 0.6);
         int tipDetailColor = need.clarity.modules.visual.wings.WingGeometry.a(need.clarity.modules.visual.wings.WingGeometry.d(tipColor, 0.5), 0.8);
         this.a(featherRootCap, featherTipCap, rootDetailWidth, tipDetailWidth, rootDetailColor, tipDetailColor);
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
      w = featherWidthFactors;
   }
}
