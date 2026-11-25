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

   public CosmeticTransform createTransform(CosmeticEntityPose pose) {
      return switch (OpaqueControlFlow.transformSwitchKey(this.ordinal() ^ 1258878781)) {
         case 23139328 -> createBodyYawTransform(pose, pose.x(), pose.y() + pose.height() * 0.5, pose.z());
         case 23139330 -> createBodyYawTransform(pose, pose.x(), pose.y(), pose.z());
         case 23139340 -> createBackTransform(pose);
         case 23139342 -> createHeadTransform(pose);
         case 23139830 -> createHandTransform(pose);
         default -> {
            Object matchMessage = null;
            Object matchCause = null;
            MatchException matchException = new MatchException((String)matchMessage, (Throwable)matchCause);
            throw matchException;
         }
      };
   }

   private static CosmeticTransform createBodyYawTransform(CosmeticEntityPose pose, double x, double y, double z) {
      double bodyYawRadians = Math.toRadians(pose.bodyYawDeg());
      double negativeSine = -Math.sin(bodyYawRadians);
      double cosine = Math.cos(bodyYawRadians);
      double negativeCosine = -cosine;
      return new CosmeticTransform(x, y, z, negativeCosine, 0.0, negativeSine, 0.0, 1.0, 0.0, negativeSine, 0.0, cosine);
   }

   private static CosmeticTransform createBackTransform(CosmeticEntityPose pose) {
      double bodyYawRadians = Math.toRadians(pose.bodyYawDeg());
      double negativeSine = -Math.sin(bodyYawRadians);
      double cosine = Math.cos(bodyYawRadians);
      double x = pose.x() - negativeSine * 0.14;
      double y = pose.y() + pose.height() * 0.8;
      double z = pose.z() - cosine * 0.14;
      double negativeCosine = -cosine;
      return new CosmeticTransform(x, y, z, negativeCosine, 0.0, negativeSine, 0.0, 1.0, 0.0, negativeSine, 0.0, cosine);
   }

   private static CosmeticTransform createHandTransform(CosmeticEntityPose pose) {
      CosmeticTransform baseTransform = createBodyYawTransform(pose, pose.x(), pose.y(), pose.z());
      double forwardOffset = 0.37;
      double verticalOffset = pose.height() * 0.42;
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

   private static CosmeticTransform createHeadTransform(CosmeticEntityPose pose) {
      double headYawRadians = Math.toRadians(pose.headYawDeg());
      double headPitchRadians = Math.toRadians(Math.max(-89.0, Math.min(89.0, pose.headPitchDeg()))) * pose.followTilt();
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
      double eyeHeightOffset = pose.y() + pose.eyeHeight() - 0.214;
      double x = pose.x() + upAxisX * 0.234;
      double y = eyeHeightOffset + upAxisY * 0.234;
      double z = pose.z() + upAxisZ * 0.234;
      return new CosmeticTransform(x, y, z, rightAxisX, rightAxisY, rightAxisZ, upAxisX, upAxisY, upAxisZ, lookAxisX, lookAxisY, lookAxisZ);
   }
}
