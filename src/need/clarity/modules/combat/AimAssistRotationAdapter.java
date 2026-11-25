package need.clarity.modules.combat;

import need.clarity.api.IRotation;
import net.minecraft.world.phys.Vec3;

final class AimAssistRotationAdapter implements IRotation {
   AimAssistRotationAdapter() {
   }

   @Override
   public boolean isActive() {
      return AimAssist.isRotationControlActive();
   }

   @Override
   public boolean hasSilentRotation() {
      return AimAssist.hasSilentRotation();
   }

   @Override
   public boolean isActivelyTracking() {
      return AimAssist.isActivelyTracking();
   }

   @Override
   public float getSilentServerYaw() {
      return AimAssist.getSilentServerYaw();
   }

   @Override
   public float getSilentServerPitch() {
      return AimAssist.getSilentServerPitch();
   }

   @Override
   public void setSilentRotation(float yaw, float pitch) {
      AimAssist.setSilentRotation(yaw, pitch);
   }

   @Override
   public void clearSilentRotation() {
      AimAssist.clearSilentRotation();
   }

   @Override
   public void commitSnappedRotation(float yaw, float pitch) {
      AimAssist.commitSnappedRotation(yaw, pitch);
   }

   @Override
   public void commitUseItemRotation(float yaw, float pitch) {
      AimAssist.setUseItemRotation(yaw, pitch);
   }

   @Override
   public Vec3 getRotationVector(float yaw, float pitch) {
      return AimAssist.rotationVector(yaw, pitch);
   }
}
