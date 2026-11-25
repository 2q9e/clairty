package need.clarity.modules.visual.cosmetics.aura;

/** Immutable quality and budget settings for the orbiting-particle effect. */
public record AuraParticleSettings(int count, double reach, double rate, int budget) {
   private static final int MAX_PARTICLE_COUNT = 12;

   public static AuraParticleSettings defaults() {
      return new AuraParticleSettings(6, 1.2, 20.0, 600);
   }

   public AuraParticleSettings withBudget(int budget) {
      return new AuraParticleSettings(this.count, this.reach, this.rate, budget);
   }

   /** Returns the quality tier supported by this count and budget. */
   public int qualityTier() {
      int cappedCount = Math.min(MAX_PARTICLE_COUNT, this.count);
      int effectiveCount = Math.max(1, cappedCount);

      for (int qualityLevel = 0; qualityLevel < AuraParticleOrbitRenderer.QUALITY_TIER_COUNT; qualityLevel++) {
         if (AuraParticleOrbitRenderer.vertexCountPerParticle(qualityLevel) * effectiveCount <= this.budget) {
            return qualityLevel;
         }
      }

      return AuraParticleOrbitRenderer.MAX_QUALITY_TIER;
   }

   /** Returns the effective particle count after applying the budget. */
   public int effectiveCount() {
      int cappedCount = Math.min(MAX_PARTICLE_COUNT, this.count);
      int budgetLimitedCount = Math.min(
         Math.max(1, cappedCount), this.budget / AuraParticleOrbitRenderer.vertexCountPerParticle(AuraParticleOrbitRenderer.MAX_QUALITY_TIER)
      );
      return Math.max(1, budgetLimitedCount);
   }
}
