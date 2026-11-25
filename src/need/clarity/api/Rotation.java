package need.clarity.api;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class Rotation {
   private Rotation() {
   }

   private static IRotation getRotationService() {
      return Bus.get(IRotation.class);
   }

   public static boolean isActive() {
      IRotation rotationService = getRotationService();
      boolean active;
      if (rotationService != null && rotationService.isActive()) {
         active = true;
      } else {
         active = false;
      }

      return active;
   }

   public static boolean hasSilentRotation() {
      IRotation rotationService = getRotationService();
      boolean hasSilentRotation;
      if (rotationService != null && rotationService.hasSilentRotation()) {
         hasSilentRotation = true;
      } else {
         hasSilentRotation = false;
      }

      return hasSilentRotation;
   }

   public static boolean isActivelyTracking() {
      IRotation rotationService = getRotationService();
      boolean activelyTracking;
      if (rotationService != null && rotationService.isActivelyTracking()) {
         activelyTracking = true;
      } else {
         activelyTracking = false;
      }

      return activelyTracking;
   }

   public static float getSilentServerYaw() {
      IRotation rotationService = getRotationService();
      float serverYaw;
      if (rotationService != null) {
         serverYaw = rotationService.getSilentServerYaw();
      } else {
         serverYaw = 0.0F;
      }

      return serverYaw;
   }

   public static float getSilentServerPitch() {
      IRotation rotationService = getRotationService();
      float serverPitch;
      if (rotationService != null) {
         serverPitch = rotationService.getSilentServerPitch();
      } else {
         serverPitch = 0.0F;
      }

      return serverPitch;
   }

   public static void setSilentRotation(float yaw, float pitch) {
      IRotation rotationService = getRotationService();
      if (rotationService != null) {
         rotationService.setSilentRotation(yaw, pitch);
      }
   }

   public static void clearSilentRotation() {
      IRotation rotationService = getRotationService();
      if (rotationService != null) {
         rotationService.clearSilentRotation();
      }
   }

   public static void commitSnappedRotation(float yaw, float pitch) {
      IRotation rotationService = getRotationService();
      if (rotationService != null) {
         rotationService.commitSnappedRotation(yaw, pitch);
      }
   }

   public static void commitUseItemRotation(float yaw, float pitch) {
      IRotation rotationService = getRotationService();
      if (rotationService != null) {
         rotationService.commitUseItemRotation(yaw, pitch);
      }
   }

   public static Vec3 getRotationVector(float yaw, float pitch) {
      IRotation rotationService = getRotationService();
      if (rotationService != null) {
         return rotationService.getRotationVector(yaw, pitch);
      } else {
         float yawRadians = yaw * (float) (Math.PI / 180.0);
         float pitchRadians = pitch * (float) (Math.PI / 180.0);
         float cosPitch = Mth.cos(pitchRadians);
         float sinPitch = Mth.sin(pitchRadians);
         float cosYaw = Mth.cos(yawRadians);
         float sinYaw = Mth.sin(yawRadians);
         double directionX = sinPitch * cosYaw;
         double directionY = sinYaw;
         double directionZ = cosPitch * cosYaw;
         return new Vec3(directionX, directionY, directionZ);
      }
   }
}
