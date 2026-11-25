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
      Minecraft var3 = Minecraft.getInstance();
      if (var3.player != null) {
         var3.player.setSprinting(false);
      }
   }

   @Override
   public void onTick() {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player != null && var4.level != null) {
         LocalPlayer var5 = var4.player;
         if (this.canSprint(var4, var5)) {
            var5.setSprinting(true);
         }
      }
   }

   private boolean canSprint(Minecraft var1, Player var2) {
      MovementEvent var5 = PerMovementEvents.lastEvent;
      boolean var38;
      if (var5 != null) {
         var38 = var5.forward;
      } else {
         var38 = var1.options.keyUp.isDown();
      }

      if (!var38) {
         return false;
      } else if (var2.getFoodData().getFoodLevel() <= 6) {
         return false;
      } else if (var2.isShiftKeyDown()) {
         return false;
      } else if (var2.isBlocking()) {
         return false;
      } else if (var2.isUsingItem()) {
         return false;
      } else {
         return var2.hasEffect(MobEffects.BLINDNESS) ? false : var2.onGround() || var2.isSprinting();
      }
   }
}
