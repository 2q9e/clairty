package need.clarity.modules.visual.cosmetics.aura;

public record AuraRippleSample(double dx, double dy, double dz, double age) {
   /** Compatibility accessor retained for existing deobfuscated callers. */
   public double c() {
      return this.dx;
   }

   /** Compatibility accessor retained for existing deobfuscated callers. */
   public double d() {
      return this.dy;
   }

   /** Compatibility accessor retained for existing deobfuscated callers. */
   public double e() {
      return this.dz;
   }

   /** Compatibility accessor retained for existing deobfuscated callers. */
   public double f() {
      return this.age;
   }

   public final String a() {
      return this.toString();
   }

   public final int b() {
      return this.hashCode();
   }

   public final boolean a(Object other) {
      return this.equals(other);
   }
}
