package need.clarity.render.worldfx;

final class KillFx$Kill {
   final int style;
   final double x;
   final double y;
   final double z;
   final float w;
   final float h;
   final long t;
   final float seed;

   KillFx$Kill(
      int style,
      double x,
      double y,
      double z,
      float width,
      float height,
      long createdAtMillis,
      float seed
   ) {
      this.style = style;
      this.x = x;
      this.y = y;
      this.z = z;
      this.w = width;
      this.h = height;
      this.t = createdAtMillis;
      this.seed = seed;
   }
}
