package need.clarity.modules.movement;

import need.clarity.LocalPlayerRotationState;
import need.clarity.PerMovementEvents;
import need.clarity.api.Bus;
import need.clarity.api.IMovement;
import need.clarity.api.MovementEvent;
import need.clarity.api.Rotation;
import need.clarity.modules.ModuleBase;
import net.minecraft.util.Mth;

public class MoveFix extends ModuleBase {
   private static MoveFix instance;
   private static volatile boolean forced = false;

   public MoveFix() {
      super("MoveFix", "Movement");
      instance = this;
      MoveFixApiAdapter movementApi = new MoveFixApiAdapter();
      Bus.register(IMovement.class, movementApi);
      PerMovementEvents.register(this::onMovement);
   }

   public static void setForced(boolean forced) {
      MoveFix.forced = forced;
   }

   public static boolean isForced() {
      return forced;
   }

   public static boolean isActive() {
      if (instance == null || !instance.isEnabled()) {
         return false;
      } else if (!Rotation.hasSilentRotation()) {
         return false;
      } else {
         String var10000 = instance.getSetting("Mode", "Silent");
         String var11 = "None";
         String var15 = var10000;
         boolean var14;
         if (!var11.equals(var15)) {
            var14 = true;
         } else {
            var14 = false;
         }

         return var14;
      }
   }

   public static boolean isSilentModeActive() {
      if (!isActive()) {
         return false;
      } else {
         return instance == null ? false : "Silent".equals(instance.getSetting("Mode", "Silent"));
      }
   }

   private void onMovement(MovementEvent var1) {
      if (isSilentModeActive()) {
         if (LocalPlayerRotationState.silentActive) {
            var1.syncFloatsFromBooleans();
            float var5 = var1.forwardAmount;
            float var6 = var1.sidewaysAmount;
            if (var5 != 0.0F || var6 != 0.0F) {
               float var8 = LocalPlayerRotationState.tickServerYaw;
               float var9 = (float)Math.toDegrees(directionRadians(LocalPlayerRotationState.realYaw, var5, var6));
               float var10 = 0.0F;
               float var11 = 0.0F;
               float var12 = Float.MAX_VALUE;

               for (float var13 = -1.0F; var13 <= 1.0F; var13++) {
                  for (float var14 = -1.0F; var14 <= 1.0F; var14++) {
                     if (var13 != 0.0F || var14 != 0.0F) {
                     float var79 = (float)Math.toDegrees(directionRadians(var8, var13, var14));
                        float var16 = Math.abs(Mth.wrapDegrees(var9 - var79));
                        if (!(var16 >= var12)) {
                           var12 = var16;
                           var10 = var13;
                           var11 = var14;
                        }
                     }
                  }
               }

               var1.forwardAmount = var10;
               var1.sidewaysAmount = var11;
               var1.syncBooleansFromFloats();
            }
         }
      }
   }

   private static double directionRadians(float var0, float var1, float var2) {
      if (var1 < 0.0F) {
         var0 += 180.0F;
      }

      float var6 = 1.0F;
      if (var1 < 0.0F) {
         var6 = -0.5F;
      } else if (var1 > 0.0F) {
         var6 = 0.5F;
      }

      if (var2 > 0.0F) {
         var0 -= 90.0F * var6;
      }

      if (var2 < 0.0F) {
         var0 += 90.0F * var6;
      }

      return Math.toRadians(var0);
   }
}
