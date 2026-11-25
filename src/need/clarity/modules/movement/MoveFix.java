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
         String configuredMode = instance.getSetting("Mode", "Silent");
         return !"None".equals(configuredMode);
      }
   }

   public static boolean isSilentModeActive() {
      if (!isActive()) {
         return false;
      } else {
         return instance == null ? false : "Silent".equals(instance.getSetting("Mode", "Silent"));
      }
   }

   private void onMovement(MovementEvent movementEvent) {
      if (isSilentModeActive()) {
         if (LocalPlayerRotationState.silentActive) {
            movementEvent.syncFloatsFromBooleans();
            float forwardInput = movementEvent.forwardAmount;
            float sidewaysInput = movementEvent.sidewaysAmount;
            if (forwardInput != 0.0F || sidewaysInput != 0.0F) {
               float silentServerYaw = LocalPlayerRotationState.tickServerYaw;
               float realMovementDirection = (float)Math.toDegrees(directionRadians(LocalPlayerRotationState.realYaw, forwardInput, sidewaysInput));
               float correctedForwardInput = 0.0F;
               float correctedSidewaysInput = 0.0F;
               float smallestYawDifference = Float.MAX_VALUE;

               for (float candidateForwardInput = -1.0F; candidateForwardInput <= 1.0F; candidateForwardInput++) {
                  for (float candidateSidewaysInput = -1.0F; candidateSidewaysInput <= 1.0F; candidateSidewaysInput++) {
                     if (candidateForwardInput != 0.0F || candidateSidewaysInput != 0.0F) {
                        float candidateDirection = (float)Math.toDegrees(
                           directionRadians(silentServerYaw, candidateForwardInput, candidateSidewaysInput)
                        );
                        float yawDifference = Math.abs(Mth.wrapDegrees(realMovementDirection - candidateDirection));
                        if (!(yawDifference >= smallestYawDifference)) {
                           smallestYawDifference = yawDifference;
                           correctedForwardInput = candidateForwardInput;
                           correctedSidewaysInput = candidateSidewaysInput;
                        }
                     }
                  }
               }

               movementEvent.forwardAmount = correctedForwardInput;
               movementEvent.sidewaysAmount = correctedSidewaysInput;
               movementEvent.syncBooleansFromFloats();
            }
         }
      }
   }

   private static double directionRadians(float yaw, float forwardInput, float sidewaysInput) {
      if (forwardInput < 0.0F) {
         yaw += 180.0F;
      }

      float sidewaysYawScale = 1.0F;
      if (forwardInput < 0.0F) {
         sidewaysYawScale = -0.5F;
      } else if (forwardInput > 0.0F) {
         sidewaysYawScale = 0.5F;
      }

      if (sidewaysInput > 0.0F) {
         yaw -= 90.0F * sidewaysYawScale;
      }

      if (sidewaysInput < 0.0F) {
         yaw += 90.0F * sidewaysYawScale;
      }

      return Math.toRadians(yaw);
   }
}
