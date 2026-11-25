package need.clarity.modules.visual;

import need.clarity.api.IFreecam;
import net.minecraft.world.phys.Vec3;

final class FreecamApiAdapter implements IFreecam {
   FreecamApiAdapter() {
   }

   @Override
   public boolean isActive() {
      return Freecam.h;
   }

   @Override
   public boolean shouldFreezePlayer() {
      return Freecam.f();
   }

   @Override
   public Vec3 getCameraPos() {
      return Freecam.a;
   }

   @Override
   public float getCameraYaw() {
      return Freecam.b;
   }

   @Override
   public float getCameraPitch() {
      return Freecam.c;
   }

   @Override
   public void setCameraYaw(float var1) {
      Freecam.b = var1;
   }

   @Override
   public void setCameraPitch(float var1) {
      Freecam.c = var1;
   }
}
