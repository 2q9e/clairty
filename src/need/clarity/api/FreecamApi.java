package need.clarity.api;

import net.minecraft.world.phys.Vec3;

public final class FreecamApi {
   private FreecamApi() {
   }

   private static IFreecam getFreecamService() {
      return Bus.get(IFreecam.class);
   }

   public static boolean isActive() {
      IFreecam freecam = getFreecamService();
      boolean active;
      if (freecam != null && freecam.isActive()) {
         active = true;
      } else {
         active = false;
      }

      return active;
   }

   public static boolean shouldFreezePlayer() {
      IFreecam freecam = getFreecamService();
      boolean shouldFreeze;
      if (freecam != null && freecam.shouldFreezePlayer()) {
         shouldFreeze = true;
      } else {
         shouldFreeze = false;
      }

      return shouldFreeze;
   }

   public static Vec3 getCameraPos() {
      IFreecam freecam = getFreecamService();
      Vec3 cameraPosition;
      if (freecam != null) {
         cameraPosition = freecam.getCameraPos();
      } else {
         cameraPosition = null;
      }

      return cameraPosition;
   }

   public static float getCameraYaw() {
      IFreecam freecam = getFreecamService();
      float cameraYaw;
      if (freecam != null) {
         cameraYaw = freecam.getCameraYaw();
      } else {
         cameraYaw = 0.0F;
      }

      return cameraYaw;
   }

   public static float getCameraPitch() {
      IFreecam freecam = getFreecamService();
      float cameraPitch;
      if (freecam != null) {
         cameraPitch = freecam.getCameraPitch();
      } else {
         cameraPitch = 0.0F;
      }

      return cameraPitch;
   }

   public static void setCameraYaw(float cameraYaw) {
      IFreecam freecam = getFreecamService();
      if (freecam != null) {
         freecam.setCameraYaw(cameraYaw);
      }
   }

   public static void setCameraPitch(float cameraPitch) {
      IFreecam freecam = getFreecamService();
      if (freecam != null) {
         freecam.setCameraPitch(cameraPitch);
      }
   }
}
