package need.clarity.modules.movement;

import need.clarity.PerMovementEvents;
import need.clarity.api.MovementEvent;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;

public class SnapTap extends ModuleBase {
   private boolean wasLeftPressed = false;
   private boolean wasRightPressed = false;
   private boolean wasForwardPressed = false;
   private boolean wasBackPressed = false;
   private boolean preferRight = false;
   private boolean preferForward = false;

   public SnapTap() {
      super("Snap Tap", "Utility");
      PerMovementEvents.register(this::handleMovement);
   }

   @Override
   public void onDisable() {
      this.wasLeftPressed = false;
      this.wasRightPressed = false;
      this.wasForwardPressed = false;
      this.wasBackPressed = false;
   }

   private void handleMovement(MovementEvent event) {
      if (!this.isEnabled() || Minecraft.getInstance().screen != null) {
         return;
      }

      boolean leftPressedThisTick = event.left && !this.wasLeftPressed;
      boolean rightPressedThisTick = event.right && !this.wasRightPressed;
      if (leftPressedThisTick && !rightPressedThisTick) {
         this.preferRight = false;
      }
      if (rightPressedThisTick && !leftPressedThisTick) {
         this.preferRight = true;
      }
      if (event.left && event.right) {
         if (this.preferRight) {
            event.left = false;
         } else {
            event.right = false;
         }
      }

      boolean forwardPressedThisTick = event.forward && !this.wasForwardPressed;
      boolean backPressedThisTick = event.back && !this.wasBackPressed;
      if (forwardPressedThisTick && !backPressedThisTick) {
         this.preferForward = true;
      }
      if (backPressedThisTick && !forwardPressedThisTick) {
         this.preferForward = false;
      }
      if (event.forward && event.back) {
         if (this.preferForward) {
            event.back = false;
         } else {
            event.forward = false;
         }
      }

      this.wasLeftPressed = event.originalLeft;
      this.wasRightPressed = event.originalRight;
      this.wasForwardPressed = event.originalForward;
      this.wasBackPressed = event.originalBack;
   }
}
