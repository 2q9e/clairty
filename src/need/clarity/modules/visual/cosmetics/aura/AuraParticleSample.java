package need.clarity.modules.visual.cosmetics.aura;

record AuraParticleSample(int id, double flash, double gx, double gz) {
   public final String a() {
      return this.toString();
   }

   public final int b() {
      return this.hashCode();
   }

   public final boolean a(Object var1) {
      return this.equals(var1);
   }

   public int c() {
      return this.id;
   }

   public double d() {
      return this.flash;
   }

   public double e() {
      return this.gx;
   }

   public double f() {
      return this.gz;
   }
}
