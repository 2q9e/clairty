package need.clarity.modules.combat.sprintreset;

import need.clarity.EventStartAttack;
import need.clarity.api.MovementEvent;

public class STapBehavior extends SprintResetBehavior {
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
      int var45;
      if (SprintResetContext.sprintReset != null) {
         var45 = SprintResetContext.sprintReset.getSetting("S-Tap Duration", 3);
      } else {
         var45 = 3;
      }

      byte var5 = (byte)var45;
      int var44;
      if (SprintResetContext.sprintReset != null) {
         var44 = SprintResetContext.sprintReset.getSetting("S-Tap Reaction", 0);
      } else {
         var44 = 0;
      }

      boolean var19;
      if (SprintResetContext.sprintReset != null && SprintResetContext.sprintReset.getSetting("S-Tap Ground Only", false)) {
         var19 = true;
      } else {
         var19 = false;
      }

      int var8 = minecraft.player.tickCount - this.attackTick;
      int var50 = var44 + var5;
      if (var8 > var50) {
         this.attackTick = -1;
      } else if (var8 > var44) {
         if (!var19 || minecraft.player.onGround()) {
            var1.forward = false;
            var1.sprint = false;
            var1.back = true;
            if (minecraft.player.isSprinting()) {
               minecraft.player.setSprinting(false);
            }
         }
      }
   }
}
