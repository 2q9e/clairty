package need.clarity.modules.movement;

import need.clarity.api.IMovement;

final class MoveFixApiAdapter implements IMovement {
   MoveFixApiAdapter() {
   }

   @Override
   public boolean isMovementFrozen() {
      return MoveFix.isForced();
   }

   @Override
   public boolean shouldApplyRotationFix() {
      return MoveFix.isActive();
   }

   @Override
   public boolean shouldCorrectMovementInput() {
      return MoveFix.isSilentModeActive();
   }
}
