package need.clarity.modules.combat.sprintreset;

import need.clarity.EventStartAttack;
import need.clarity.api.MovementEvent;

public class WTapBehavior extends SprintResetBehavior {
   @Override
   protected boolean shouldStartForAttack(EventStartAttack var1) {
      boolean var9;
      if (minecraft.player != null && minecraft.player.zza > 0.0F) {
         var9 = true;
      } else {
         var9 = false;
      }

      return var9;
   }

   @Override
   protected void applyTap(MovementEvent var1) {
      int var43;
      if (SprintResetContext.sprintReset != null) {
         var43 = SprintResetContext.sprintReset.getSetting("W-Tap Duration", 3);
      } else {
         var43 = 3;
      }

      byte var5 = (byte)var43;
      int var42;
      if (SprintResetContext.sprintReset != null) {
         var42 = SprintResetContext.sprintReset.getSetting("W-Tap Reaction", 0);
      } else {
         var42 = 0;
      }

      boolean var44;
      if (SprintResetContext.sprintReset != null && SprintResetContext.sprintReset.getSetting("W-Tap Ground Only", false)) {
         var44 = true;
      } else {
         var44 = false;
      }

      int var8 = minecraft.player.tickCount - this.attackTick;
      int var49 = var42 + var5;
      if (var8 > var49) {
         this.attackTick = -1;
      } else if (var8 > var42) {
         if (!var44 || minecraft.player.onGround()) {
            var1.forward = false;
            var1.sprint = false;
            if (minecraft.player.isSprinting()) {
               minecraft.player.setSprinting(false);
            }
         }
      }
   }
}
