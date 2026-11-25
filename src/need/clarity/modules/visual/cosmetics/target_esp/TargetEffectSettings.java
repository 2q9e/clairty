package need.clarity.modules.visual.cosmetics.target_esp;

public record TargetEffectSettings(double width, double height, double phase, double speed, double age) {
   public static final double a = 0.12;
   public static final double b = 0.35;

   public static TargetEffectSettings a() {
      return new TargetEffectSettings(0.6, 1.8, 0.0, 0.25, 10.0);
   }

   public TargetEffectSettings a(double var1) {
      return new TargetEffectSettings(this.width, this.height, this.phase, this.speed, var1);
   }

   public TargetEffectSettings a(double var1, double var3) {
      return new TargetEffectSettings(var1, var3, this.phase, this.speed, this.age);
   }

   public TargetEffectSettings b(double var1) {
      return new TargetEffectSettings(this.width, this.height, var1, this.speed, this.age);
   }

   public double b() {
      return this.width * 0.5 + a;
   }

   public double c() {
      return this.height * 0.5 + a;
   }

   public double d() {
      return this.speed < 0.0 ? -1.0 : 1.0;
   }

   public double e() {
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(this.age / b);
   }

   public double f() {
      return Math.max(1.0, Math.min(3.0, Math.pow(this.height / 1.8, 0.6)));
   }

   public final String g() {
      return this.toString();
   }

   public final int h() {
      return this.hashCode();
   }

   public final boolean a(Object var1) {
      return this.equals(var1);
   }

   public double i() {
      return this.width;
   }

   public double j() {
      return this.height;
   }

   public double k() {
      return this.phase;
   }

   public double l() {
      return this.speed;
   }

   public double m() {
      return this.age;
   }
}
