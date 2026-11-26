package need.clarity.modules.combat.sprintreset;

import need.clarity.EventStartAttack;
import need.clarity.api.MovementEvent;

public class WTapBehavior extends SprintResetBehavior {
   @Override
   protected boolean shouldStartForAttack(EventStartAttack attackEvent) {
      return minecraft.player != null && minecraft.player.zza > 0.0F;
   }

   @Override
   protected void applyTap(MovementEvent movementEvent) {
      int tapDuration;
      if (SprintResetContext.sprintReset != null) {
         tapDuration = SprintResetContext.sprintReset.getSetting("W-Tap Duration", 3);
      } else {
         tapDuration = 3;
      }

      byte durationTicks = (byte)tapDuration;
      int reactionDelayTicks;
      if (SprintResetContext.sprintReset != null) {
         reactionDelayTicks = SprintResetContext.sprintReset.getSetting("W-Tap Reaction", 0);
      } else {
         reactionDelayTicks = 0;
      }

      boolean groundOnly = SprintResetContext.sprintReset != null
         && SprintResetContext.sprintReset.getSetting("W-Tap Ground Only", false);

      int elapsedTicks = minecraft.player.tickCount - this.attackTick;
      int totalTapTicks = reactionDelayTicks + durationTicks;
      if (elapsedTicks > totalTapTicks) {
         this.attackTick = -1;
      } else if (elapsedTicks > reactionDelayTicks) {
         if (!groundOnly || minecraft.player.onGround()) {
            movementEvent.forward = false;
            movementEvent.sprint = false;
            if (minecraft.player.isSprinting()) {
               minecraft.player.setSprinting(false);
            }
         }
      }
   }
}
