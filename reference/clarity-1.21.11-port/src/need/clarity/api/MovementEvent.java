package need.clarity.api;

public class MovementEvent {
   public boolean forward;
   public boolean back;
   public boolean left;
   public boolean right;
   public boolean jump;
   public boolean sneak;
   public boolean sprint;
   public float forwardAmount;
   public float sidewaysAmount;
   public final boolean originalForward;
   public final boolean originalBack;
   public final boolean originalLeft;
   public final boolean originalRight;
   public final boolean originalJump;
   public final boolean originalSneak;
   public final boolean originalSprint;

   public MovementEvent(boolean forward, boolean back, boolean left, boolean right, boolean jump, boolean sneak, boolean sprint) {
      this.forward = forward;
      this.back = back;
      this.left = left;
      this.right = right;
      this.jump = jump;
      this.sneak = sneak;
      this.sprint = sprint;
      this.originalForward = forward;
      this.originalBack = back;
      this.originalLeft = left;
      this.originalRight = right;
      this.originalJump = jump;
      this.originalSneak = sneak;
      this.originalSprint = sprint;
      this.syncFloatsFromBooleans();
   }

   public void syncFloatsFromBooleans() {
      this.forwardAmount = this.forward ? 1.0F : this.back ? -1.0F : 0.0F;
      this.sidewaysAmount = this.left ? 1.0F : this.right ? -1.0F : 0.0F;
   }

   public void syncBooleansFromFloats() {
      this.forward = this.forwardAmount > 0.0F;
      this.back = this.forwardAmount < 0.0F;
      this.left = this.sidewaysAmount > 0.0F;
      this.right = this.sidewaysAmount < 0.0F;
   }
}
