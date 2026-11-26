package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class SmoothCamera extends ModuleBase {
   private static SmoothCamera INSTANCE;
   private static boolean rotInit = false;
   private static boolean posInit = false;
   private static float yaw;
   private static float pitch;
   private static double smoothedPositionX;
   private static double smoothedPositionY;
   private static double smoothedPositionZ;
   private static long lastRot = 0L;
   private static long lastPos = 0L;

   public SmoothCamera() {
      super("Smooth Camera", "Visual");
      INSTANCE = this;
   }

   @Override
   public void onDisable() {
      rotInit = false;
      posInit = false;
   }

   private static boolean on() {
      SmoothCamera smoothCamera = INSTANCE;
      return smoothCamera != null && smoothCamera.isEnabled() && !Freecam.isActive();
   }

   public static float[] smooth(float targetYaw, float targetPitch) {
      if (!on()) {
         rotInit = false;
         return null;
      } else {
         long currentTimeNanos = System.nanoTime();
         double elapsedSeconds = (currentTimeNanos - lastRot) / 1.0E9;
         lastRot = currentTimeNanos;
         if (rotInit && !(elapsedSeconds > 0.25) && !(elapsedSeconds <= 0.0)) {
            float followSpeed = clamp(INSTANCE.getSetting("Follow Speed", 5.0F), 0.5F, 30.0F);
            float interpolationAmount = (float)(1.0 - Math.exp(-followSpeed * elapsedSeconds));
            yaw = wrap(yaw + wrap(targetYaw - yaw) * interpolationAmount);
            pitch = INSTANCE.getSetting("Smooth Pitch", true) ? pitch + (targetPitch - pitch) * interpolationAmount : targetPitch;
            return new float[]{yaw, pitch};
         } else {
            yaw = targetYaw;
            pitch = targetPitch;
            rotInit = true;
            return null;
         }
      }
   }

   public static Vec3 smoothPosition(Vec3 targetPosition, Entity entity, float partialTick) {
      if (on() && targetPosition != null && entity != null) {
         if (!INSTANCE.getSetting("Lag Behind", true)) {
            posInit = false;
            return null;
         } else {
            long currentTimeNanos = System.nanoTime();
            double elapsedSeconds = (currentTimeNanos - lastPos) / 1.0E9;
            lastPos = currentTimeNanos;
            double deltaX = targetPosition.x - smoothedPositionX;
            double deltaY = targetPosition.y - smoothedPositionY;
            double deltaZ = targetPosition.z - smoothedPositionZ;
            if (posInit && !(elapsedSeconds > 0.25) && !(elapsedSeconds <= 0.0) && !(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ > 400.0)) {
               float positionFollowSpeed = clamp(INSTANCE.getSetting("Position Speed", 4.0F), 0.5F, 30.0F);
               double interpolationAmount = 1.0 - Math.exp(-positionFollowSpeed * elapsedSeconds);
               smoothedPositionX += deltaX * interpolationAmount;
               smoothedPositionY += deltaY * interpolationAmount;
               smoothedPositionZ += deltaZ * interpolationAmount;
               Vec3 smoothedPosition = new Vec3(smoothedPositionX, smoothedPositionY, smoothedPositionZ);
               Minecraft minecraft = Minecraft.getInstance();
               if (minecraft != null && minecraft.level != null) {
                  Vec3 eyePosition = entity.getEyePosition(partialTick);
                  BlockHitResult blockHit = minecraft.level.clip(new ClipContext(eyePosition, smoothedPosition, Block.VISUAL, Fluid.NONE, entity));
                  if (blockHit != null && blockHit.getType() != Type.MISS) {
                     Vec3 hitLocation = blockHit.getLocation();
                     Vec3 hitToEye = eyePosition.subtract(hitLocation);
                     double hitToEyeDistance = hitToEye.length();
                     smoothedPosition = hitToEyeDistance > 1.0E-4
                        ? hitLocation.add(hitToEye.scale(Math.min(0.2, hitToEyeDistance) / hitToEyeDistance))
                        : hitLocation;
                  }
               }

               return smoothedPosition;
            } else {
               smoothedPositionX = targetPosition.x;
               smoothedPositionY = targetPosition.y;
               smoothedPositionZ = targetPosition.z;
               posInit = true;
               return null;
            }
         }
      } else {
         posInit = false;
         rotInit = targetPosition == null ? false : rotInit;
         return null;
      }
   }

   private static float clamp(float value, float minimum, float maximum) {
      return Float.isNaN(value) ? minimum : Math.max(minimum, Math.min(maximum, value));
   }

   private static float wrap(float angle) {
      angle %= 360.0F;
      if (angle >= 180.0F) {
         angle -= 360.0F;
      }

      if (angle < -180.0F) {
         angle += 360.0F;
      }

      return angle;
   }

   static {
      Hooks.obj2("SmoothCamera.smooth", (yawArgument, pitchArgument) -> smooth(((Number)yawArgument).floatValue(), ((Number)pitchArgument).floatValue()));
      Hooks.obj1("SmoothCamera.position", positionArguments -> {
         Object[] arguments = (Object[])positionArguments;
         return smoothPosition((Vec3)arguments[0], (Entity)arguments[1], ((Number)arguments[2]).floatValue());
      });
   }
}
