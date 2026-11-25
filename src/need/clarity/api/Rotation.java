package need.clarity.api;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class Rotation {
   private Rotation() {
   }

   private static IRotation r() {
      return Bus.get(IRotation.class);
   }

   public static boolean isActive() {
      IRotation var1 = r();
      boolean var5;
      if (var1 != null && var1.isActive()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean hasSilentRotation() {
      IRotation var1 = r();
      boolean var5;
      if (var1 != null && var1.hasSilentRotation()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean isActivelyTracking() {
      IRotation var1 = r();
      boolean var5;
      if (var1 != null && var1.isActivelyTracking()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static float getSilentServerYaw() {
      IRotation var1 = r();
      float var4;
      if (var1 != null) {
         var4 = var1.getSilentServerYaw();
      } else {
         var4 = 0.0F;
      }

      return var4;
   }

   public static float getSilentServerPitch() {
      IRotation var1 = r();
      float var4;
      if (var1 != null) {
         var4 = var1.getSilentServerPitch();
      } else {
         var4 = 0.0F;
      }

      return var4;
   }

   public static void setSilentRotation(float var0, float var1) {
      IRotation var5 = r();
      if (var5 != null) {
         var5.setSilentRotation(var0, var1);
      }
   }

   public static void clearSilentRotation() {
      IRotation var1 = r();
      if (var1 != null) {
         var1.clearSilentRotation();
      }
   }

   public static void commitSnappedRotation(float var0, float var1) {
      IRotation var5 = r();
      if (var5 != null) {
         var5.commitSnappedRotation(var0, var1);
      }
   }

   public static void commitUseItemRotation(float var0, float var1) {
      IRotation var5 = r();
      if (var5 != null) {
         var5.commitUseItemRotation(var0, var1);
      }
   }

   public static Vec3 getRotationVector(float var0, float var1) {
      IRotation var9 = r();
      if (var9 != null) {
         return var9.getRotationVector(var0, var1);
      } else {
         float var10 = var0 * (float) (Math.PI / 180.0);
         float var11 = var1 * (float) (Math.PI / 180.0);
         float var10000 = Mth.cos(var11);
         float var10001 = Mth.sin(var11);
         float var14 = Mth.cos(var10);
         float var15 = Mth.sin(var10);
         double var44 = var10001 * var14;
         double var46 = var15;
         double var49 = var10000 * var14;
         return new Vec3(var44, var46, var49);
      }
   }
}
