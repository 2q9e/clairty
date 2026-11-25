package need.clarity.api;

public final class Movement {
   private Movement() {
   }

   private static IMovement getMovementService() {
      return Bus.get(IMovement.class);
   }

   public static boolean isMovementFrozen() {
      IMovement movement = getMovementService();
      return movement != null && movement.isMovementFrozen();
   }

   public static boolean shouldApplyRotationFix() {
      IMovement movement = getMovementService();
      return movement != null && movement.shouldApplyRotationFix();
   }

   public static boolean shouldCorrectMovementInput() {
      IMovement movement = getMovementService();
      return movement != null && movement.shouldCorrectMovementInput();
   }
}
