package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public class TrueSight extends ModuleBase {
   public static TrueSight instance;

   public TrueSight() {
      super("True Sight", "Visual");
      instance = this;
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.level != null && minecraft.player != null) {
         boolean hideSelf = this.getSetting("Hide Self", true);

         for (Entity entity : minecraft.level.entitiesForRendering()) {
            if ((entity != minecraft.player || !hideSelf) && entity.isInvisible()) {
               entity.setInvisible(false);
            }
         }
      }
   }
}
