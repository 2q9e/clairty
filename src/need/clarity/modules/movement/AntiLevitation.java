package need.clarity.modules.movement;

import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffects;

public class AntiLevitation extends ModuleBase {
   public AntiLevitation() {
      super("Anti Levitation", "Movement");
   }

   @Override
   public void onTick() {
      Minecraft var3 = Minecraft.getInstance();
      if (var3.player != null) {
         var3.player.removeEffect(MobEffects.LEVITATION);
      }
   }
}
