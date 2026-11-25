package need.clarity.modules.movement;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;

public class AntiHunger extends ModuleBase {
   public static AntiHunger instance;

   public AntiHunger() {
      super("Anti Hunger", "Movement");
      instance = this;
      Hooks.bool0("AntiHunger.spoof", () -> {
         boolean var5;
         if (instance != null && instance.isEnabled() && instance.canSuppressHunger()) {
            var5 = true;
         } else {
            var5 = false;
         }

         return var5;
      });
   }

   public boolean canSuppressHunger() {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player == null) {
         return false;
      } else if (!var4.player.onGround()) {
         return false;
      } else {
         return var4.player.fallDistance > 0.5 ? false : var4.gameMode == null || !var4.gameMode.isDestroying();
      }
   }
}
