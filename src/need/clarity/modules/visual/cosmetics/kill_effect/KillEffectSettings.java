package need.clarity.modules.visual.cosmetics.kill_effect;

public record KillEffectSettings(double width, double height, double age, double life, double reach, int segs, int seed, KillEffectGroundFunction ground) {
   public static final KillEffectGroundFunction a = (x, z) -> 0.0;

   public KillEffectSettings {
      if (!(width > 0.0)) {
         width = 0.6;
      }

      if (!(height > 0.0)) {
         height = 1.8;
      }

      if (!(life > 0.05)) {
         life = 0.05;
      }

      if (!(reach > 0.2)) {
         reach = 0.2;
      }

      if (Double.isNaN(age)) {
         age = 0.0;
      }

      segs = Math.max(12, Math.min(128, segs));
      if (ground == null) {
         ground = a;
      }
   }

   public static KillEffectSettings a() {
      return new KillEffectSettings(0.6, 1.8, 0.3, 0.625, 5.0, 64, 1, a);
   }

   public KillEffectSettings a(double age) {
      return new KillEffectSettings(this.width, this.height, age, this.life, this.reach, this.segs, this.seed, this.ground);
   }

   public KillEffectSettings a(double width, double height) {
      return new KillEffectSettings(width, height, this.age, this.life, this.reach, this.segs, this.seed, this.ground);
   }

   public KillEffectSettings b(double life) {
      return new KillEffectSettings(this.width, this.height, this.age, life, this.reach, this.segs, this.seed, this.ground);
   }

   public KillEffectSettings c(double reach) {
      return new KillEffectSettings(this.width, this.height, this.age, this.life, reach, this.segs, this.seed, this.ground);
   }

   public KillEffectSettings a(int segmentCount) {
      return new KillEffectSettings(this.width, this.height, this.age, this.life, this.reach, segmentCount, this.seed, this.ground);
   }

   public KillEffectSettings b(int seed) {
      return new KillEffectSettings(this.width, this.height, this.age, this.life, this.reach, this.segs, seed, this.ground);
   }

   public KillEffectSettings a(KillEffectGroundFunction groundFunction) {
      return new KillEffectSettings(this.width, this.height, this.age, this.life, this.reach, this.segs, this.seed, groundFunction);
   }

   public double b() {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.clampUnit(this.age / this.life);
   }

   public double c() {
      return Math.max(1.0, Math.min(3.0, Math.pow(this.height / 1.8, 0.6)));
   }

   public final String d() {
      return this.toString();
   }

   public final int e() {
      return this.hashCode();
   }

   public final boolean a(Object other) {
      return this.equals(other);
   }

   public double f() {
      return this.width;
   }

   public double g() {
      return this.height;
   }

   public double h() {
      return this.age;
   }

   public double i() {
      return this.life;
   }

   public double j() {
      return this.reach;
   }

   public int k() {
      return this.segs;
   }

   public int l() {
      return this.seed;
   }

   public KillEffectGroundFunction m() {
      return this.ground;
   }
}
