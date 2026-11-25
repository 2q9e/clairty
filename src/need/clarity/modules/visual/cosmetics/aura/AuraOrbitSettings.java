package need.clarity.modules.visual.cosmetics.aura;

/** Shared ring parameters used by the cosmetic renderers. */
public record AuraOrbitSettings(int count, double radius, double phase, double speed) {
   public static AuraOrbitSettings a() {
      return new AuraOrbitSettings(5, 1.0, 0.0, 0.25);
   }

   public int a(int requestedCount) {
      return Math.max(1, Math.min(requestedCount, this.count));
   }

   public int b(int count) {
      if (count <= 5) {
         return 2;
      } else if (count <= 8) {
         return 1;
      }

      return 0;
   }

   public double b() {
      return this.speed < 0.0 ? -1.0 : 1.0;
   }

   public double a(int index, int count) {
      return (Math.PI * 2) * (this.phase + (double)index / count);
   }

   /** Compatibility wrapper retained for callers using the obfuscated method names. */
   public final String c() {
      return this.toString();
   }

   /** Compatibility wrapper retained for callers using the obfuscated method names. */
   public final int d() {
      return this.hashCode();
   }

   /** Compatibility wrapper retained for callers using the obfuscated method names. */
   public final boolean a(Object other) {
      return this.equals(other);
   }

   public int e() {
      return this.count;
   }

   public double f() {
      return this.radius;
   }

   public double g() {
      return this.phase;
   }

   public double h() {
      return this.speed;
   }
}
