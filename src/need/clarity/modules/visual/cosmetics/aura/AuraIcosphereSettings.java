package need.clarity.modules.visual.cosmetics.aura;

import java.util.List;

/** Parameters and ripple history for the animated icosphere cosmetic. */
public record AuraIcosphereSettings(double radius, int frequency, List<AuraRippleSample> ripples) {
   public static AuraIcosphereSettings a() {
      return new AuraIcosphereSettings(1.2, 3, List.of());
   }

   public AuraIcosphereSettings a(List<AuraRippleSample> ripples) {
      return new AuraIcosphereSettings(this.radius, this.frequency, ripples);
   }

   public AuraIcosphereSettings a(int frequency) {
      return new AuraIcosphereSettings(this.radius, frequency, this.ripples);
   }

   /** Compatibility wrappers for the method names used by decompiled callers. */
   public final String b() {
      return this.toString();
   }

   public final int c() {
      return this.hashCode();
   }

   public final boolean a(Object other) {
      return this.equals(other);
   }

   /** Compatibility accessors retained for existing callers. */
   public double d() {
      return this.radius;
   }

   public int e() {
      return this.frequency;
   }

   public List<AuraRippleSample> f() {
      return this.ripples;
   }
}
