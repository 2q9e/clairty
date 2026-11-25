package need.clarity.modules.visual.cosmetics.aura;

/** Immutable quality and budget settings for the orbiting-particle effect. */
public record AuraParticleSettings(int count, double reach, double rate, int budget) {
   public static AuraParticleSettings a() {
      return new AuraParticleSettings(6, 1.2, 20.0, 600);
   }

   public AuraParticleSettings a(int budget) {
      return new AuraParticleSettings(this.count, this.reach, this.rate, budget);
   }

   /** Returns the quality tier supported by this count and budget. */
   public int b() {
      int cappedCount = Math.min(12, this.count);
      int effectiveCount = Math.max(1, cappedCount);

      for (int qualityLevel = 0; qualityLevel < 4; qualityLevel++) {
         if (AuraParticleOrbitRenderer.a(qualityLevel) * effectiveCount <= this.budget) {
            return qualityLevel;
         }
      }

      return 3;
   }

   /** Returns the effective particle count after applying the budget. */
   public int c() {
      int cappedCount = Math.min(12, this.count);
      int budgetLimitedCount = Math.min(Math.max(1, cappedCount), this.budget / AuraParticleOrbitRenderer.a(3));
      return Math.max(1, budgetLimitedCount);
   }

   // Preserve the obfuscated accessor names used by existing source callers.
   public int f() {
      return this.count;
   }

   public double g() {
      return this.reach;
   }

   public double h() {
      return this.rate;
   }

   public int i() {
      return this.budget;
   }

   // Preserve the original obfuscated aliases for the value methods too.
   public final String d() {
      return this.toString();
   }

   public final int e() {
      return this.hashCode();
   }

   public final boolean a(Object other) {
      return this.equals(other);
   }
}
