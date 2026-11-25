package need.clarity.modules.visual.cosmetics.aura;

/** Shared ring parameters used by the cosmetic renderers. */
public record AuraOrbitSettings(int count, double radius, double phase, double speed) {
   public static AuraOrbitSettings defaults() {
      return new AuraOrbitSettings(5, 1.0, 0.0, 0.25);
   }

   public int clampOrbitCount(int requestedCount) {
      return Math.max(1, Math.min(requestedCount, this.count));
   }

   public int qualityTierForCount(int count) {
      if (count <= 5) {
         return 2;
      } else if (count <= 8) {
         return 1;
      }

      return 0;
   }

   public double rotationDirectionSign() {
      return this.speed < 0.0 ? -1.0 : 1.0;
   }

   public double angleForIndex(int index, int count) {
      return (Math.PI * 2) * (this.phase + (double)index / count);
   }
}
