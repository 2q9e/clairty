package need.clarity.modules.movement;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;

public class AntiHunger extends ModuleBase {
   public static AntiHunger instance;

   public AntiHunger() {
      super("Anti Hunger", "Movement");
      instance = this;
      Hooks.bool0("AntiHunger.spoof", AntiHunger::shouldSpoofGroundState);
   }

   private static boolean shouldSpoofGroundState() {
      AntiHunger antiHunger = instance;
      return antiHunger != null && antiHunger.isEnabled() && antiHunger.canSuppressHunger();
   }

   public boolean canSuppressHunger() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || !minecraft.player.onGround() || minecraft.player.fallDistance > 0.5F) {
         return false;
      }

      return minecraft.gameMode == null || !minecraft.gameMode.isDestroying();
   }
}
