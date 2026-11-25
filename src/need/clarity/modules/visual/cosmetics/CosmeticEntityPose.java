package need.clarity.modules.visual.cosmetics;

public record CosmeticEntityPose(
   double x,
   double y,
   double z,
   double bodyYawDeg,
   double headYawDeg,
   double headPitchDeg,
   double height,
   boolean sneaking,
   boolean swimming,
   boolean fallFlying,
   double followTilt
) {
   private static final double STANDING_EYE_HEIGHT = 1.62;
   private static final double SNEAKING_EYE_HEIGHT = 1.27;
   private static final double SWIMMING_EYE_HEIGHT = 0.4;

   public static CosmeticEntityPose fromBodyPose(double x, double y, double z, double yaw, double height) {
      return new CosmeticEntityPose(x, y, z, yaw, yaw, 0.0, height, false, false, false, 1.0);
   }

   public CosmeticEntityPose withHeadRotation(double headYawDeg, double headPitchDeg) {
      return new CosmeticEntityPose(this.x, this.y, this.z, this.bodyYawDeg, headYawDeg, headPitchDeg, this.height, this.sneaking, this.swimming, this.fallFlying, this.followTilt);
   }

   public CosmeticEntityPose withMovementState(boolean sneaking, boolean swimming, boolean fallFlying) {
      return new CosmeticEntityPose(this.x, this.y, this.z, this.bodyYawDeg, this.headYawDeg, this.headPitchDeg, this.height, sneaking, swimming, fallFlying, this.followTilt);
   }

   public CosmeticEntityPose withFollowTilt(double followTilt) {
      return new CosmeticEntityPose(this.x, this.y, this.z, this.bodyYawDeg, this.headYawDeg, this.headPitchDeg, this.height, this.sneaking, this.swimming, this.fallFlying, followTilt);
   }

   public double eyeHeight() {
      double eyeHeight;
      if (this.swimming || this.fallFlying) {
         eyeHeight = SWIMMING_EYE_HEIGHT;
      } else if (this.sneaking) {
         eyeHeight = SNEAKING_EYE_HEIGHT;
      } else {
         eyeHeight = STANDING_EYE_HEIGHT;
      }

      return eyeHeight;
   }
}
