package need.clarity.render.worldfx;

final class GpuFx$Burst {
   final double x;
   final double y;
   final double z;
   final long createdAtNanos;
   final float seed;
   final float scale;
   final float life;

   GpuFx$Burst(double x, double y, double z, long createdAtNanos, float seed, float scale, float lifetime) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.createdAtNanos = createdAtNanos;
      this.seed = seed;
      this.scale = scale;
      this.life = lifetime;
   }
}
