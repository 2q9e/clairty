package need.clarity.modules.visual.cosmetics.aura;

/** Parameters for the animated cosmetic's movement and size. */
public record AuraMotionParameters(double turn, double clock, double radius, double reach) {
   // Retain the accessor names used by the decompiled callers.
   public double c() {
      return this.turn;
   }

   public double d() {
      return this.clock;
   }

   public double e() {
      return this.radius;
   }

   public double f() {
      return this.reach;
   }
}
