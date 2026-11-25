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

   public static CosmeticEntityPose a(double x, double y, double z, double yaw, double height) {
      return new CosmeticEntityPose(x, y, z, yaw, yaw, 0.0, height, false, false, false, 1.0);
   }

   public CosmeticEntityPose a(double headYawDeg, double headPitchDeg) {
      return new CosmeticEntityPose(this.x, this.y, this.z, this.bodyYawDeg, headYawDeg, headPitchDeg, this.height, this.sneaking, this.swimming, this.fallFlying, this.followTilt);
   }

   public CosmeticEntityPose a(boolean sneaking, boolean swimming, boolean fallFlying) {
      return new CosmeticEntityPose(this.x, this.y, this.z, this.bodyYawDeg, this.headYawDeg, this.headPitchDeg, this.height, sneaking, swimming, fallFlying, this.followTilt);
   }

   public CosmeticEntityPose a(double followTilt) {
      return new CosmeticEntityPose(this.x, this.y, this.z, this.bodyYawDeg, this.headYawDeg, this.headPitchDeg, this.height, this.sneaking, this.swimming, this.fallFlying, followTilt);
   }

   public double a() {
      double eyeHeight;
      if (this.swimming || this.fallFlying) {
         eyeHeight = 0.4;
      } else if (this.sneaking) {
         eyeHeight = 1.27;
      } else {
         eyeHeight = 1.62;
      }

      return eyeHeight;
   }

   public final String b() {
      return this.toString();
   }

   public final int c() {
      return this.hashCode();
   }

   public final boolean a(Object other) {
      return this.equals(other);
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
      return this.bodyYawDeg;
   }

   public double h() {
      return this.headYawDeg;
   }

   public double i() {
      return this.headPitchDeg;
   }

   public double j() {
      return this.height;
   }

   public boolean k() {
      return this.sneaking;
   }

   public boolean l() {
      return this.swimming;
   }

   public boolean m() {
      return this.fallFlying;
   }

   public double n() {
      return this.followTilt;
   }
}
