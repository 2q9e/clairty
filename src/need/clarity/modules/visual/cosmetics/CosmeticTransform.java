package need.clarity.modules.visual.cosmetics;

public final class CosmeticTransform {
   public final double translationX;
   public final double translationY;
   public final double translationZ;
   public final double xAxisX;
   public final double xAxisY;
   public final double xAxisZ;
   public final double yAxisX;
   public final double yAxisY;
   public final double yAxisZ;
   public final double zAxisX;
   public final double zAxisY;
   public final double zAxisZ;

   public CosmeticTransform(
      double translationX,
      double translationY,
      double translationZ,
      double xAxisX,
      double xAxisY,
      double xAxisZ,
      double yAxisX,
      double yAxisY,
      double yAxisZ,
      double zAxisX,
      double zAxisY,
      double zAxisZ
   ) {
      this.translationX = translationX;
      this.translationY = translationY;
      this.translationZ = translationZ;
      this.xAxisX = xAxisX;
      this.xAxisY = xAxisY;
      this.xAxisZ = xAxisZ;
      this.yAxisX = yAxisX;
      this.yAxisY = yAxisY;
      this.yAxisZ = yAxisZ;
      this.zAxisX = zAxisX;
      this.zAxisY = zAxisY;
      this.zAxisZ = zAxisZ;
   }

   public static CosmeticTransform identity() {
      double translationX = 0.0;
      double translationY = 0.0;
      double translationZ = 0.0;
      double xAxisX = 1.0;
      double xAxisY = 0.0;
      double xAxisZ = 0.0;
      double yAxisX = 0.0;
      double yAxisY = 1.0;
      double yAxisZ = 0.0;
      double zAxisX = 0.0;
      double zAxisY = 0.0;
      double zAxisZ = 1.0;
      return new CosmeticTransform(translationX, translationY, translationZ, xAxisX, xAxisY, xAxisZ, yAxisX, yAxisY, yAxisZ, zAxisX, zAxisY, zAxisZ);
   }

   public double[] transformPosition(double x, double y, double z) {
      double[] transformedPosition = new double[3];
      double transformedX = this.translationX + this.xAxisX * x + this.yAxisX * y + this.zAxisX * z;
      transformedPosition[0] = transformedX;
      double transformedY = this.translationY + this.xAxisY * x + this.yAxisY * y + this.zAxisY * z;
      transformedPosition[1] = transformedY;
      double transformedZ = this.translationZ + this.xAxisZ * x + this.yAxisZ * y + this.zAxisZ * z;
      transformedPosition[2] = transformedZ;
      return transformedPosition;
   }

   public double[] transformPosition(double[] position) {
      return this.transformPosition(position[0], position[1], position[2]);
   }

   public CosmeticTransform withOffsetTranslation(double x, double y, double z) {
      double[] transformedPosition = this.transformPosition(x, y, z);
      double translationX = transformedPosition[0];
      double translationY = transformedPosition[1];
      double translationZ = transformedPosition[2];
      double xAxisX = this.xAxisX;
      double xAxisY = this.xAxisY;
      double xAxisZ = this.xAxisZ;
      double yAxisX = this.yAxisX;
      double yAxisY = this.yAxisY;
      double yAxisZ = this.yAxisZ;
      double zAxisX = this.zAxisX;
      double zAxisY = this.zAxisY;
      double zAxisZ = this.zAxisZ;
      return new CosmeticTransform(translationX, translationY, translationZ, xAxisX, xAxisY, xAxisZ, yAxisX, yAxisY, yAxisZ, zAxisX, zAxisY, zAxisZ);
   }
}
