package need.clarity.modules.movement;

import java.lang.reflect.Field;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

public class NoJumpDelay extends ModuleBase {
   private static final Field NO_JUMP_DELAY_FIELD = resolveNoJumpDelayField();

   private static Field resolveNoJumpDelayField() {
      try {
         Field jumpDelayField = LivingEntity.class.getDeclaredField("noJumpDelay");
         jumpDelayField.setAccessible(true);
         return jumpDelayField;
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
      if (minecraft.player != null && minecraft.level != null && NO_JUMP_DELAY_FIELD != null) {
         try {
            NO_JUMP_DELAY_FIELD.setInt(minecraft.player, 0);
         } catch (IllegalAccessException ignored) {
         }
      }
   }
}
