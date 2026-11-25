package need.clarity.api;

import net.minecraft.world.phys.Vec3;

public interface IRotation extends Capability {
   boolean isActive();

   boolean hasSilentRotation();

   boolean isActivelyTracking();

   float getSilentServerYaw();

   float getSilentServerPitch();

   void setSilentRotation(float yaw, float pitch);

   void clearSilentRotation();

   void commitSnappedRotation(float yaw, float pitch);

   void commitUseItemRotation(float yaw, float pitch);

   Vec3 getRotationVector(float yaw, float pitch);
}
