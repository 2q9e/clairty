package need.clarity.modules.movement;

import java.lang.reflect.Field;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

public class NoJumpDelay extends ModuleBase {
   private static final Field JUMP_DELAY_FIELD = resolveJumpDelayField();

   private static Field resolveJumpDelayField() {
      try {
         Field var2 = LivingEntity.class.getDeclaredField("noJumpDelay");
         var2.setAccessible(true);
         return var2;
      } catch (NoSuchFieldException var6) {
         return null;
      }
   }

   public NoJumpDelay() {
      super("No Jump Delay", "Utility");
   }

   @Override
   public void onTick() {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player != null && var4.level != null) {
         if (JUMP_DELAY_FIELD != null) {
            try {
               JUMP_DELAY_FIELD.setInt(var4.player, 0);
            } catch (IllegalAccessException var5) {
            }
         }
      }
   }
}
