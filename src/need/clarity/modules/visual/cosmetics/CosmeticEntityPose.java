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

   public static CosmeticEntityPose a(double var0, double var2, double var4, double var6, double var8) {
      double var21 = 0.0;
      double var28 = 1.0;
      return new CosmeticEntityPose(var0, var2, var4, var6, var6, var21, var8, false, false, false, var28);
   }

   public CosmeticEntityPose a(double var1, double var3) {
      return new CosmeticEntityPose(this.x, this.y, this.z, this.bodyYawDeg, var1, var3, this.height, this.sneaking, this.swimming, this.fallFlying, this.followTilt);
   }

   public CosmeticEntityPose a(boolean var1, boolean var2, boolean var3) {
      return new CosmeticEntityPose(this.x, this.y, this.z, this.bodyYawDeg, this.headYawDeg, this.headPitchDeg, this.height, var1, var2, var3, this.followTilt);
   }

   public CosmeticEntityPose a(double var1) {
      return new CosmeticEntityPose(this.x, this.y, this.z, this.bodyYawDeg, this.headYawDeg, this.headPitchDeg, this.height, this.sneaking, this.swimming, this.fallFlying, var1);
   }

   public double a() {
      double var7;
      if (this.swimming || this.fallFlying) {
         var7 = 0.4;
      } else if (this.sneaking) {
         var7 = 1.27;
      } else {
         var7 = 1.62;
      }

      return var7;
   }

   public final String b() {
      return this.toString();
   }

   public final int c() {
      return this.hashCode();
   }

   public final boolean a(Object var1) {
      return this.equals(var1);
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
