package need.clarity.modules.utility;

import java.lang.reflect.Field;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

public class NoJumpDelay extends ModuleBase {
   private static final Field NO_JUMP_DELAY_FIELD = findNoJumpDelayField();

   private static Field findNoJumpDelayField() {
      try {
         Field field = LivingEntity.class.getDeclaredField("noJumpDelay");
         field.setAccessible(true);
         return field;
      } catch (NoSuchFieldException ignored) {
         return null;
      }
   }

   public NoJumpDelay() {
      super("No Jump Delay", "Utility");
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         if (NO_JUMP_DELAY_FIELD != null) {
            try {
               NO_JUMP_DELAY_FIELD.setInt(minecraft.player, 0);
            } catch (IllegalAccessException ignored) {
            }
         }
      }
   }
}
