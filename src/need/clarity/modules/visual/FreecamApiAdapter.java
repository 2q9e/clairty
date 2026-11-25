package need.clarity.modules.visual;

import need.clarity.api.IFreecam;
import net.minecraft.world.phys.Vec3;

final class FreecamApiAdapter implements IFreecam {
   FreecamApiAdapter() {
   }

   @Override
   public boolean isActive() {
      return Freecam.active;
   }

   @Override
   public boolean shouldFreezePlayer() {
      return Freecam.shouldFreezePlayer();
   }

   @Override
   public Vec3 getCameraPos() {
      return Freecam.cameraPosition;
   }

   @Override
   public float getCameraYaw() {
      return Freecam.cameraYaw;
   }

   @Override
   public float getCameraPitch() {
      return Freecam.cameraPitch;
   }

   @Override
   public void setCameraYaw(float yaw) {
      Freecam.cameraYaw = yaw;
   }

   @Override
   public void setCameraPitch(float pitch) {
      Freecam.cameraPitch = pitch;
   }
}
