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
   public void setSilentRotation(float var1, float var2) {
      AimAssist.setSilentRotation(var1, var2);
   }

   @Override
   public void clearSilentRotation() {
      AimAssist.clearSilentRotation();
   }

   @Override
   public void commitSnappedRotation(float var1, float var2) {
      AimAssist.commitSnappedRotation(var1, var2);
   }

   @Override
   public void commitUseItemRotation(float var1, float var2) {
      AimAssist.setUseItemRotation(var1, var2);
   }

   @Override
   public Vec3 getRotationVector(float var1, float var2) {
      return AimAssist.rotationVector(var1, var2);
   }
}
