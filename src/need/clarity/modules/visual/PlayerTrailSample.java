package need.clarity.modules.visual;

/** Immutable trail sample used by {@link PlayerTrails}. */
final class PlayerTrailSample {
   // Package access is retained because the decompiled PlayerTrails source
   // reads these components directly.
   final double a;
   final double b;
   final double c;
   final long d;

   PlayerTrailSample(double x, double y, double z, long time) {
      this.a = x;
      this.b = y;
      this.c = z;
      this.d = time;
   }

   double c() {
      return this.a;
   }

   double d() {
      return this.b;
   }

   double e() {
      return this.c;
   }

   long f() {
      return this.d;
   }

   // Keep the decompiled helper names as well as the standard Object methods.
   public final String a() {
      return this.toString();
   }

   public final int b() {
      return this.hashCode();
   }

   public final boolean a(Object other) {
      return this.equals(other);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      }
      if (!(other instanceof PlayerTrailSample sample)) {
         return false;
      }
      return Double.compare(this.a, sample.a) == 0
         && Double.compare(this.b, sample.b) == 0
         && Double.compare(this.c, sample.c) == 0
         && this.d == sample.d;
   }

   @Override
   public int hashCode() {
      int result = Double.hashCode(this.a);
      result = 31 * result + Double.hashCode(this.b);
      result = 31 * result + Double.hashCode(this.c);
      result = 31 * result + Long.hashCode(this.d);
      return result;
   }

   @Override
   public String toString() {
      return "W[x=" + this.a + ", y=" + this.b + ", z=" + this.c + ", t=" + this.d + "]";
   }
}
