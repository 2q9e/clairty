package need.clarity.modules.movement;

import need.clarity.PerMovementEvents;
import need.clarity.api.MovementEvent;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

public class Sprint extends ModuleBase {
   public Sprint() {
      super("Sprint", "Movement");
   }

   @Override
   public void onDisable() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         minecraft.player.setSprinting(false);
      }
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         LocalPlayer player = minecraft.player;
         if (this.canSprint(minecraft, player)) {
            player.setSprinting(true);
         }
      }
   }

   private boolean canSprint(Minecraft minecraft, Player player) {
      MovementEvent movementEvent = PerMovementEvents.lastEvent;
      boolean movingForward = movementEvent != null ? movementEvent.forward : minecraft.options.keyUp.isDown();

      if (!movingForward) {
         return false;
      } else if (player.getFoodData().getFoodLevel() <= 6) {
         return false;
      } else if (player.isShiftKeyDown()) {
         return false;
      } else if (player.isBlocking()) {
         return false;
      } else if (player.isUsingItem()) {
         return false;
      } else {
         return player.hasEffect(MobEffects.BLINDNESS) ? false : player.onGround() || player.isSprinting();
      }
   }
}
