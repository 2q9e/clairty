package need.clarity.modules.visual.cosmetics.kill_effect;

public record KillEffectSettings(double width, double height, double age, double life, double reach, int segs, int seed, KillEffectGroundFunction ground) {
   public static final KillEffectGroundFunction a = (var0, var2) -> 0.0;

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
      double var1 = 0.6;
      double var3 = 1.8;
      double var5 = 0.3;
      double var7 = 0.625;
      double var9 = 5.0;
      KillEffectGroundFunction var13 = a;
      return new KillEffectSettings(var1, var3, var5, var7, var9, 64, 1, var13);
   }

   public KillEffectSettings a(double var1) {
      return new KillEffectSettings(this.width, this.height, var1, this.life, this.reach, this.segs, this.seed, this.ground);
   }

   public KillEffectSettings a(double var1, double var3) {
      return new KillEffectSettings(var1, var3, this.age, this.life, this.reach, this.segs, this.seed, this.ground);
   }

   public KillEffectSettings b(double var1) {
      return new KillEffectSettings(this.width, this.height, this.age, var1, this.reach, this.segs, this.seed, this.ground);
   }

   public KillEffectSettings c(double var1) {
      return new KillEffectSettings(this.width, this.height, this.age, this.life, var1, this.segs, this.seed, this.ground);
   }

   public KillEffectSettings a(int var1) {
      return new KillEffectSettings(this.width, this.height, this.age, this.life, this.reach, var1, this.seed, this.ground);
   }

   public KillEffectSettings b(int var1) {
      return new KillEffectSettings(this.width, this.height, this.age, this.life, this.reach, this.segs, var1, this.ground);
   }

   public KillEffectSettings a(KillEffectGroundFunction var1) {
      return new KillEffectSettings(this.width, this.height, this.age, this.life, this.reach, this.segs, this.seed, var1);
   }

   public double b() {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(this.age / this.life);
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
