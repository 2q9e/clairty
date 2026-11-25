package need.clarity.render.worldfx;

final class CorpseFx$Corpse {
   final CorpseFx$Slot slot;
   final double[] o;
   final double[] u;
   final double[] v;
   final double ground;
   final long t;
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
      long createdAtMillis,
      int style,
      float randomSeed,
      double[] anchor,
      double[] bounds
   ) {
      this.slot = slot;
      this.o = origin;
      this.u = horizontalAxis;
      this.v = verticalAxis;
      this.ground = groundHeight;
      this.t = createdAtMillis;
      this.style = style;
      this.seed = randomSeed;
      this.anchor = anchor;
      this.box = bounds;
   }
}
