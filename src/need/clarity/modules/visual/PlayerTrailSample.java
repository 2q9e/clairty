package need.clarity.modules.visual;

/** Immutable position and timestamp captured for a player trail. */
final class PlayerTrailSample {
   final double x;
   final double y;
   final double z;
   final long timestampNanos;

   PlayerTrailSample(double x, double y, double z, long timestampNanos) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.timestampNanos = timestampNanos;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      }
      if (!(other instanceof PlayerTrailSample sample)) {
         return false;
      }
      return Double.compare(this.x, sample.x) == 0
         && Double.compare(this.y, sample.y) == 0
         && Double.compare(this.z, sample.z) == 0
         && this.timestampNanos == sample.timestampNanos;
   }

   @Override
   public int hashCode() {
      int result = Double.hashCode(this.x);
      result = 31 * result + Double.hashCode(this.y);
      result = 31 * result + Double.hashCode(this.z);
      result = 31 * result + Long.hashCode(this.timestampNanos);
      return result;
   }

   @Override
   public String toString() {
      return "PlayerTrailSample[x=" + this.x + ", y=" + this.y + ", z=" + this.z + ", timestampNanos=" + this.timestampNanos + "]";
   }
}
