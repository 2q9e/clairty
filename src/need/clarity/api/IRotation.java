package need.clarity.api;

import net.minecraft.world.phys.Vec3;

public interface IRotation extends Capability {
   boolean isActive();

   boolean hasSilentRotation();

   boolean isActivelyTracking();

   float getSilentServerYaw();

   float getSilentServerPitch();

   void setSilentRotation(float var1, float var2);

   void clearSilentRotation();

   void commitSnappedRotation(float var1, float var2);

   void commitUseItemRotation(float var1, float var2);

   Vec3 getRotationVector(float var1, float var2);
}
