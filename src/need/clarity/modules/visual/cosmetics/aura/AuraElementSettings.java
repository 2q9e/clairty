package need.clarity.modules.visual.cosmetics.aura;

public record AuraElementSettings(double radius, double bodyHeight) {
   public static AuraElementSettings defaults() {
      return new AuraElementSettings(1.0, 1.8);
   }
}
