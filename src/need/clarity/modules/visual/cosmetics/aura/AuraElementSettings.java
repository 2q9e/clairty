package need.clarity.modules.visual.cosmetics.aura;

public record AuraElementSettings(double radius, double bodyHeight) {
   public static AuraElementSettings a() {
      return new AuraElementSettings(1.0, 1.8);
   }

   // Preserve the obfuscated helper methods emitted in the class file.
   public final String b() {
      return this.toString();
   }

   public final int c() {
      return this.hashCode();
   }

   public final boolean a(Object other) {
      return this.equals(other);
   }

   // These are the accessor names used by existing cosmetics callers.
   public double d() {
      return this.radius;
   }

   public double e() {
      return this.bodyHeight;
   }
}
