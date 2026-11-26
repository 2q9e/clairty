package need.clarity.render.worldfx;

final class ScanFx$Scan {
   final double x;
   final double y;
   final double z;
   final float range;
   final float speed;
   final long createdAtNanos;
   final float[] packedBoundsAndFaces;
   final float[] blockDistances;
   final int blockCount;

   ScanFx$Scan(
      double originX,
      double originY,
      double originZ,
      float range,
      float speed,
      long createdAtNanos,
      float[] packedBoundsAndFaces,
      float[] blockDistances,
      int blockCount
   ) {
      this.x = originX;
      this.y = originY;
      this.z = originZ;
      this.range = range;
      this.speed = speed;
      this.createdAtNanos = createdAtNanos;
      this.packedBoundsAndFaces = packedBoundsAndFaces;
      this.blockDistances = blockDistances;
      this.blockCount = blockCount;
   }
}
