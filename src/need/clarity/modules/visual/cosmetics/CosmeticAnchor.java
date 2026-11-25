package need.clarity.modules.visual.cosmetics;

import need.clarity.util.OpaqueControlFlow;

public enum CosmeticAnchor {
   HEAD,
   BACK,
   FEET,
   CENTER,
   HAND;

   // The original obfuscated bytecode used short field names while retaining
   // the descriptive Enum.name() values. Keep those field names as aliases.
   public static final CosmeticAnchor a = HEAD;
   public static final CosmeticAnchor b = BACK;
   public static final CosmeticAnchor c = FEET;
   public static final CosmeticAnchor d = CENTER;
   public static final CosmeticAnchor e = HAND;

   public static final double f = 0.234;
   public static final double g = 0.214;
   public static final double h = 0.234;
   public static final double i = 1.62;
   public static final double j = 1.27;
   public static final double k = 0.4;
   public static final double l = 0.14;
   public static final double m = 0.8;

   public CosmeticTransform a(CosmeticEntityPose pose) {
      return switch (OpaqueControlFlow.transformSwitchKey(this.ordinal() ^ 1258878781)) {
         case 23139328 -> a(pose, pose.d(), pose.e() + pose.j() * 0.5, pose.f());
         case 23139330 -> a(pose, pose.d(), pose.e(), pose.f());
         case 23139340 -> b(pose);
         case 23139342 -> d(pose);
         case 23139830 -> c(pose);
         default -> {
            Object matchMessage = null;
            Object matchCause = null;
            MatchException matchException = new MatchException((String)matchMessage, (Throwable)matchCause);
            throw matchException;
         }
      };
   }

   private static CosmeticTransform a(CosmeticEntityPose pose, double x, double y, double z) {
      double bodyYawRadians = Math.toRadians(pose.g());
      double negativeSine = -Math.sin(bodyYawRadians);
      double cosine = Math.cos(bodyYawRadians);
      double negativeCosine = -cosine;
      return new CosmeticTransform(x, y, z, negativeCosine, 0.0, negativeSine, 0.0, 1.0, 0.0, negativeSine, 0.0, cosine);
   }

   private static CosmeticTransform b(CosmeticEntityPose pose) {
      double bodyYawRadians = Math.toRadians(pose.g());
      double negativeSine = -Math.sin(bodyYawRadians);
      double cosine = Math.cos(bodyYawRadians);
      double x = pose.d() - negativeSine * 0.14;
      double y = pose.e() + pose.j() * 0.8;
      double z = pose.f() - cosine * 0.14;
      double negativeCosine = -cosine;
      return new CosmeticTransform(x, y, z, negativeCosine, 0.0, negativeSine, 0.0, 1.0, 0.0, negativeSine, 0.0, cosine);
   }

   private static CosmeticTransform c(CosmeticEntityPose pose) {
      CosmeticTransform baseTransform = a(pose, pose.d(), pose.e(), pose.f());
      double forwardOffset = 0.37;
      double verticalOffset = pose.j() * 0.42;
      double x = baseTransform.translationX + baseTransform.xAxisX * forwardOffset;
      double y = baseTransform.translationY + verticalOffset;
      double z = baseTransform.translationZ + baseTransform.xAxisZ * forwardOffset;
      double xAxisX = baseTransform.xAxisX;
      double xAxisY = baseTransform.xAxisY;
      double xAxisZ = baseTransform.xAxisZ;
      double yAxisX = baseTransform.yAxisX;
      double yAxisY = baseTransform.yAxisY;
      double yAxisZ = baseTransform.yAxisZ;
      double zAxisX = baseTransform.zAxisX;
      double zAxisY = baseTransform.zAxisY;
      double zAxisZ = baseTransform.zAxisZ;
      return new CosmeticTransform(x, y, z, xAxisX, xAxisY, xAxisZ, yAxisX, yAxisY, yAxisZ, zAxisX, zAxisY, zAxisZ);
   }

   private static CosmeticTransform d(CosmeticEntityPose pose) {
      double headYawRadians = Math.toRadians(pose.h());
      double headPitchRadians = Math.toRadians(Math.max(-89.0, Math.min(89.0, pose.i()))) * pose.n();
      double pitchCosine = Math.cos(headPitchRadians);
      double pitchSine = Math.sin(headPitchRadians);
      double lookAxisX = -Math.sin(headYawRadians) * pitchCosine;
      double lookAxisY = -pitchSine;
      double lookAxisZ = Math.cos(headYawRadians) * pitchCosine;
      double rightAxisX = -Math.cos(headYawRadians);
      double rightAxisY = 0.0;
      double rightAxisZ = -Math.sin(headYawRadians);
      double upAxisX = rightAxisY * lookAxisZ - rightAxisZ * lookAxisY;
      double upAxisY = rightAxisZ * lookAxisX - rightAxisX * lookAxisZ;
      double upAxisZ = rightAxisX * lookAxisY - rightAxisY * lookAxisX;
      double eyeHeightOffset = pose.e() + pose.a() - 0.214;
      double x = pose.d() + upAxisX * 0.234;
      double y = eyeHeightOffset + upAxisY * 0.234;
      double z = pose.f() + upAxisZ * 0.234;
      return new CosmeticTransform(x, y, z, rightAxisX, rightAxisY, rightAxisZ, upAxisX, upAxisY, upAxisZ, lookAxisX, lookAxisY, lookAxisZ);
   }
}
