package need.clarity.modules.visual.cosmetics.kill_effect;

public record KillEffectSettings(double width, double height, double age, double life, double reach, int segmentCount, int seed, KillEffectGroundFunction ground) {
   public static final KillEffectGroundFunction FLAT_GROUND = (x, z) -> 0.0;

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

      segmentCount = Math.max(12, Math.min(128, segmentCount));
      if (ground == null) {
         ground = FLAT_GROUND;
      }
   }

   public static KillEffectSettings defaults() {
      return new KillEffectSettings(0.6, 1.8, 0.3, 0.625, 5.0, 64, 1, FLAT_GROUND);
   }

   public KillEffectSettings withAge(double age) {
      return new KillEffectSettings(this.width, this.height, age, this.life, this.reach, this.segmentCount, this.seed, this.ground);
   }

   public KillEffectSettings withDimensions(double width, double height) {
      return new KillEffectSettings(width, height, this.age, this.life, this.reach, this.segmentCount, this.seed, this.ground);
   }

   public KillEffectSettings withLife(double life) {
      return new KillEffectSettings(this.width, this.height, this.age, life, this.reach, this.segmentCount, this.seed, this.ground);
   }

   public KillEffectSettings withReach(double reach) {
      return new KillEffectSettings(this.width, this.height, this.age, this.life, reach, this.segmentCount, this.seed, this.ground);
   }

   public KillEffectSettings withSegmentCount(int segmentCount) {
      return new KillEffectSettings(this.width, this.height, this.age, this.life, this.reach, segmentCount, this.seed, this.ground);
   }

   public KillEffectSettings withSeed(int seed) {
      return new KillEffectSettings(this.width, this.height, this.age, this.life, this.reach, this.segmentCount, seed, this.ground);
   }

   public KillEffectSettings withGroundFunction(KillEffectGroundFunction groundFunction) {
      return new KillEffectSettings(this.width, this.height, this.age, this.life, this.reach, this.segmentCount, this.seed, groundFunction);
   }

   public double ageProgress() {
      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.clampUnit(this.age / this.life);
   }

   public double heightScale() {
      return Math.max(1.0, Math.min(3.0, Math.pow(this.height / 1.8, 0.6)));
   }
}
