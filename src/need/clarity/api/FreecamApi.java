package need.clarity.api;

import net.minecraft.world.phys.Vec3;

public final class FreecamApi {
   private FreecamApi() {
   }

   private static IFreecam f() {
      return Bus.get(IFreecam.class);
   }

   public static boolean isActive() {
      IFreecam var1 = f();
      boolean var5;
      if (var1 != null && var1.isActive()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean shouldFreezePlayer() {
      IFreecam var1 = f();
      boolean var5;
      if (var1 != null && var1.shouldFreezePlayer()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static Vec3 getCameraPos() {
      IFreecam var1 = f();
      Vec3 var4;
      if (var1 != null) {
         var4 = var1.getCameraPos();
      } else {
         var4 = null;
      }

      return var4;
   }

   public static float getCameraYaw() {
      IFreecam var1 = f();
      float var4;
      if (var1 != null) {
         var4 = var1.getCameraYaw();
      } else {
         var4 = 0.0F;
      }

      return var4;
   }

   public static float getCameraPitch() {
      IFreecam var1 = f();
      float var4;
      if (var1 != null) {
         var4 = var1.getCameraPitch();
      } else {
         var4 = 0.0F;
      }

      return var4;
   }

   public static void setCameraYaw(float var0) {
      IFreecam var3 = f();
      if (var3 != null) {
         var3.setCameraYaw(var0);
      }
   }

   public static void setCameraPitch(float var0) {
      IFreecam var3 = f();
      if (var3 != null) {
         var3.setCameraPitch(var0);
      }
   }
}
