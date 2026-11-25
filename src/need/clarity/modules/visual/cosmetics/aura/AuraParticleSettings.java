package need.clarity.modules.visual.cosmetics.aura;

/** Immutable quality and budget settings for the orbiting-particle effect. */
public record AuraParticleSettings(int count, double reach, double rate, int budget) {
   public static AuraParticleSettings a() {
      return new AuraParticleSettings(6, 1.2, 20.0, 600);
   }

   public AuraParticleSettings a(int var1) {
      return new AuraParticleSettings(this.count, this.reach, this.rate, var1);
   }

   /** Returns the quality tier supported by this count and budget. */
   public int b() {
      int var14 = Math.min(12, this.count);
      int var4 = Math.max(1, var14);

      for (int var5 = 0; var5 < 4; var5++) {
         if (AuraParticleOrbitRenderer.a(var5) * var4 <= this.budget) {
            return var5;
         }
      }

      return 3;
   }

   /** Returns the effective particle count after applying the budget. */
   public int c() {
      int var12 = Math.min(12, this.count);
      int var16 = Math.min(Math.max(1, var12), this.budget / AuraParticleOrbitRenderer.a(3));
      return Math.max(1, var16);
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

   public final boolean a(Object var1) {
      return this.equals(var1);
   }
}
