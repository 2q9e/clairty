package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public class TrueSight extends ModuleBase {
   public static TrueSight a;

   public TrueSight() {
      super("True Sight", "Visual");
      a = this;
   }

   @Override
   public void onTick() {
      Minecraft var4 = Minecraft.getInstance();
      if (var4 != null && var4.level != null && var4.player != null) {
         boolean var5 = this.getSetting("Hide Self", true);

         for (Entity var7 : var4.level.entitiesForRendering()) {
            if ((var7 != var4.player || !var5) && var7.isInvisible()) {
               var7.setInvisible(false);
            }
         }
      }
   }
}
