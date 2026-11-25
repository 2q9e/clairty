package need.clarity.modules.utility;

import need.clarity.mixin.MultiPlayerGameModeAccessor;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;

public class NoBreakDelay extends ModuleBase {
   private final Minecraft minecraft = Minecraft.getInstance();

   public NoBreakDelay() {
      super("No Break Delay", "Utility");
   }

   @Override
   public void onTick() {
      if (this.minecraft.gameMode != null) {
         ((MultiPlayerGameModeAccessor)this.minecraft.gameMode).setDestroyDelay(0);
      }
   }
}
