package need.clarity.modules.visual.cosmetics.kill_effect;

public record KillEffectInstance(
   KillEffectStyle style,
   double x,
   double y,
   double z,
   double width,
   double height,
   double start,
   double life,
   double reach,
   int segs,
   int seed
) {
   public double a(double elapsed) {
      return elapsed - this.start;
   }

   public boolean b(double elapsed) {
      return elapsed - this.start >= this.life;
   }

   public KillEffectSettings a(double elapsed, KillEffectGroundFunction renderer) {
      double age = Math.max(0.0, this.a(elapsed));
      return new KillEffectSettings(this.width, this.height, age, this.life, this.reach, this.segs, this.seed, renderer);
   }

   // Preserve the names used by the decompiled callers alongside the record's
   // semantic component accessors.
   public KillEffectStyle c() {
      return this.style;
   }

   public double d() {
      return this.x;
   }

   public double e() {
      return this.y;
   }

   public double f() {
      return this.z;
   }

   public double g() {
      return this.width;
   }

   public double h() {
      return this.height;
   }

   public double i() {
      return this.start;
   }

   public double j() {
      return this.life;
   }

   public double k() {
      return this.reach;
   }

   public int l() {
      return this.segs;
   }

   public int m() {
      return this.seed;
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
