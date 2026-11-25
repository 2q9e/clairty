package need.clarity.modules.visual.cosmetics;

public final class CosmeticTransform {
   public final double a;
   public final double b;
   public final double c;
   public final double d;
   public final double e;
   public final double f;
   public final double g;
   public final double h;
   public final double i;
   public final double j;
   public final double k;
   public final double l;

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
      this.a = translationX;
      this.b = translationY;
      this.c = translationZ;
      this.d = xAxisX;
      this.e = xAxisY;
      this.f = xAxisZ;
      this.g = yAxisX;
      this.h = yAxisY;
      this.i = yAxisZ;
      this.j = zAxisX;
      this.k = zAxisY;
      this.l = zAxisZ;
   }

   public static CosmeticTransform a() {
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

   public double[] a(double x, double y, double z) {
      double[] transformedPosition = new double[3];
      double transformedX = this.a + this.d * x + this.g * y + this.j * z;
      transformedPosition[0] = transformedX;
      double transformedY = this.b + this.e * x + this.h * y + this.k * z;
      transformedPosition[1] = transformedY;
      double transformedZ = this.c + this.f * x + this.i * y + this.l * z;
      transformedPosition[2] = transformedZ;
      return transformedPosition;
   }

   public double[] a(double[] position) {
      return this.a(position[0], position[1], position[2]);
   }

   public CosmeticTransform b(double x, double y, double z) {
      double[] transformedPosition = this.a(x, y, z);
      double translationX = transformedPosition[0];
      double translationY = transformedPosition[1];
      double translationZ = transformedPosition[2];
      double xAxisX = this.d;
      double xAxisY = this.e;
      double xAxisZ = this.f;
      double yAxisX = this.g;
      double yAxisY = this.h;
      double yAxisZ = this.i;
      double zAxisX = this.j;
      double zAxisY = this.k;
      double zAxisZ = this.l;
      return new CosmeticTransform(translationX, translationY, translationZ, xAxisX, xAxisY, xAxisZ, yAxisX, yAxisY, yAxisZ, zAxisX, zAxisY, zAxisZ);
   }
}
