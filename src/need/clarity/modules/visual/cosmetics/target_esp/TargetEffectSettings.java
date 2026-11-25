package need.clarity.modules.visual.cosmetics.target_esp;

public record TargetEffectSettings(double width, double height, double phase, double speed, double age) {
   private static final double DIMENSION_PADDING = 0.12;
   private static final double AGE_PROGRESS_DURATION = 0.35;

   public static TargetEffectSettings defaults() {
      return new TargetEffectSettings(0.6, 1.8, 0.0, 0.25, 10.0);
   }

   public TargetEffectSettings withAge(double age) {
      return new TargetEffectSettings(this.width, this.height, this.phase, this.speed, age);
   }

   public TargetEffectSettings withDimensions(double width, double height) {
      return new TargetEffectSettings(width, height, this.phase, this.speed, this.age);
   }

   public TargetEffectSettings withPhase(double phase) {
      return new TargetEffectSettings(this.width, this.height, phase, this.speed, this.age);
   }

   public double horizontalExtent() {
      return this.width * 0.5 + DIMENSION_PADDING;
   }

   public double verticalExtent() {
      return this.height * 0.5 + DIMENSION_PADDING;
   }

   public double directionSign() {
      return this.speed < 0.0 ? -1.0 : 1.0;
   }

   public double ageProgress() {
      return need.clarity.modules.visual.cosmetics.CosmeticGeometry.smoothStep(this.age / AGE_PROGRESS_DURATION);
   }

   public double heightScale() {
      return Math.max(1.0, Math.min(3.0, Math.pow(this.height / 1.8, 0.6)));
   }

}
