package need.clarity.modules.visual.cosmetics;

public enum CosmeticAnchor {
   HEAD,
   BACK,
   FEET,
   CENTER,
   HAND;

   public static final double HEAD_POSITION_OFFSET = 0.234;
   public static final double HEAD_EYE_OFFSET = 0.214;
   public static final double BACK_OFFSET = 0.14;
   public static final double BACK_HEIGHT_FRACTION = 0.8;

   public CosmeticTransform createTransform(CosmeticEntityPose pose) {
      return switch (this) {
         case HEAD -> createHeadTransform(pose);
         case BACK -> createBackTransform(pose);
         case FEET -> createBodyYawTransform(pose, pose.x(), pose.y(), pose.z());
         case CENTER -> createBodyYawTransform(pose, pose.x(), pose.y() + pose.height() * 0.5, pose.z());
         case HAND -> createHandTransform(pose);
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
      double x = pose.x() - negativeSine * BACK_OFFSET;
      double y = pose.y() + pose.height() * BACK_HEIGHT_FRACTION;
      double z = pose.z() - cosine * BACK_OFFSET;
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
      double eyeHeightOffset = pose.y() + pose.eyeHeight() - HEAD_EYE_OFFSET;
      double x = pose.x() + upAxisX * HEAD_POSITION_OFFSET;
      double y = eyeHeightOffset + upAxisY * HEAD_POSITION_OFFSET;
      double z = pose.z() + upAxisZ * HEAD_POSITION_OFFSET;
      return new CosmeticTransform(x, y, z, rightAxisX, rightAxisY, rightAxisZ, upAxisX, upAxisY, upAxisZ, lookAxisX, lookAxisY, lookAxisZ);
   }
}
