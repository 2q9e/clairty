package need.clarity.modules.visual.cosmetics.aura;

/** Radius and phase parameters for animated cosmetics. */
public record AuraCircleSettings(double radius, double phase) {
   public static AuraCircleSettings defaults() {
      return new AuraCircleSettings(1.5, 0.0);
   }
}
