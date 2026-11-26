package need.clarity.render.worldfx;

final class CorpseFx$Corpse {
   final CorpseFx$Slot slot;
   final double[] origin;
   final double[] horizontalAxis;
   final double[] verticalAxis;
   final double ground;
   final long createdAtNanos;
   final int style;
   final float seed;
   final double[] anchor;
   final double[] box;

   CorpseFx$Corpse(
      CorpseFx$Slot slot,
      double[] origin,
      double[] horizontalAxis,
      double[] verticalAxis,
      double groundHeight,
      long createdAtNanos,
      int style,
      float randomSeed,
      double[] anchor,
      double[] bounds
   ) {
      this.slot = slot;
      this.origin = origin;
      this.horizontalAxis = horizontalAxis;
      this.verticalAxis = verticalAxis;
      this.ground = groundHeight;
      this.createdAtNanos = createdAtNanos;
      this.style = style;
      this.seed = randomSeed;
      this.anchor = anchor;
      this.box = bounds;
   }
}
