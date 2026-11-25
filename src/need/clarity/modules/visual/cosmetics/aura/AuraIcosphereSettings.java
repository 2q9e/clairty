package need.clarity.modules.visual.cosmetics.aura;

import java.util.List;

/** Parameters and ripple history for the animated icosphere cosmetic. */
public record AuraIcosphereSettings(double radius, int frequency, List<AuraRippleSample> ripples) {
   public static AuraIcosphereSettings defaults() {
      return new AuraIcosphereSettings(1.2, 3, List.of());
   }

   public AuraIcosphereSettings withRipples(List<AuraRippleSample> ripples) {
      return new AuraIcosphereSettings(this.radius, this.frequency, ripples);
   }

   public AuraIcosphereSettings withFrequency(int frequency) {
      return new AuraIcosphereSettings(this.radius, frequency, this.ripples);
   }
}
