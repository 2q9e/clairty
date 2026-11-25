package need.clarity.api;

public final class Movement {
   private Movement() {
   }

   private static IMovement m() {
      return Bus.get(IMovement.class);
   }

   public static boolean isMovementFrozen() {
      IMovement var1 = m();
      boolean var5;
      if (var1 != null && var1.isMovementFrozen()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean shouldApplyRotationFix() {
      IMovement var1 = m();
      boolean var5;
      if (var1 != null && var1.shouldApplyRotationFix()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean shouldCorrectMovementInput() {
      IMovement var1 = m();
      boolean var5;
      if (var1 != null && var1.shouldCorrectMovementInput()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }
}
