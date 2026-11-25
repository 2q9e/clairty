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

   public MovementEvent(boolean var1, boolean var2, boolean var3, boolean var4, boolean var5, boolean var6, boolean var7) {
      this.forward = var1;
      this.back = var2;
      this.left = var3;
      this.right = var4;
      this.jump = var5;
      this.sneak = var6;
      this.sprint = var7;
      this.originalForward = var1;
      this.originalBack = var2;
      this.originalLeft = var3;
      this.originalRight = var4;
      this.originalJump = var5;
      this.originalSneak = var6;
      this.originalSprint = var7;
      this.syncFloatsFromBooleans();
   }

   public void syncFloatsFromBooleans() {
      float var11;
      if (this.forward) {
         var11 = 1.0F;
      } else if (this.back) {
         var11 = -1.0F;
      } else {
         var11 = 0.0F;
      }

      this.forwardAmount = var11;
      float var12;
      if (this.left) {
         var12 = 1.0F;
      } else if (this.right) {
         var12 = -1.0F;
      } else {
         var12 = 0.0F;
      }

      this.sidewaysAmount = var12;
   }

   public void syncBooleansFromFloats() {
      boolean var20;
      if (this.forwardAmount > 0.0F) {
         var20 = true;
      } else {
         var20 = false;
      }

      this.forward = var20;
      boolean var12;
      if (this.forwardAmount < 0.0F) {
         var12 = true;
      } else {
         var12 = false;
      }

      this.back = var12;
      boolean var19;
      if (this.sidewaysAmount > 0.0F) {
         var19 = true;
      } else {
         var19 = false;
      }

      this.left = var19;
      boolean var21;
      if (this.sidewaysAmount < 0.0F) {
         var21 = true;
      } else {
         var21 = false;
      }

      this.right = var21;
   }
}
