package need.clarity.modules.visual.cosmetics.kill_effect;

public record KillEffectInstance(
   KillEffectStyle style,
   double x,
   double y,
   double z,
   double width,
   double height,
   double startTimeSeconds,
   double lifetimeSeconds,
   double reach,
   int segmentCount,
   int seed
) {
   public double elapsedSinceStart(double currentTimeSeconds) {
      return currentTimeSeconds - this.startTimeSeconds;
   }

   public boolean isExpiredAt(double currentTimeSeconds) {
      return this.elapsedSinceStart(currentTimeSeconds) >= this.lifetimeSeconds;
   }

   public KillEffectSettings toSettingsAt(double currentTimeSeconds, KillEffectGroundFunction groundFunction) {
      double age = Math.max(0.0, this.elapsedSinceStart(currentTimeSeconds));
      return new KillEffectSettings(this.width, this.height, age, this.lifetimeSeconds, this.reach, this.segmentCount, this.seed, groundFunction);
   }
}
