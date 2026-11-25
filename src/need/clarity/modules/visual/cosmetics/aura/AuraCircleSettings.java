package need.clarity.modules.visual.cosmetics.aura;

/** Radius and phase parameters for animated cosmetics. */
public record AuraCircleSettings(double radius, double phase) {
   public static AuraCircleSettings a() {
      return new AuraCircleSettings(1.5, 0.0);
   }

   public final String b() {
      return this.toString();
   }

   public final int c() {
      return this.hashCode();
   }

   public final boolean a(Object other) {
      return this.equals(other);
   }

   public double d() {
      return this.radius;
   }

   public double e() {
      return this.phase;
   }
}
