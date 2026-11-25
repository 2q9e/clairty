package need.clarity.modules.utility;

import java.lang.reflect.Field;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;

public class FastPlace extends ModuleBase {
   private static final Field RIGHT_CLICK_DELAY_FIELD = findRightClickDelayField();

   private static Field findRightClickDelayField() {
      try {
         Field field = Minecraft.class.getDeclaredField("rightClickDelay");
         field.setAccessible(true);
         return field;
      } catch (NoSuchFieldException ignored) {
         return null;
      }
   }

   public FastPlace() {
      super("Fast Place", "Utility");
   }

   @Override
   public void onTick() {
      if (RIGHT_CLICK_DELAY_FIELD != null) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.player != null && minecraft.level != null) {
            int configuredDelay = this.getSetting("Delay", 0);
            int delay = Math.clamp(configuredDelay, 0, 4);
            try {
               if (RIGHT_CLICK_DELAY_FIELD.getInt(minecraft) > delay) {
                  RIGHT_CLICK_DELAY_FIELD.setInt(minecraft, delay);
               }
            } catch (IllegalAccessException ignored) {
            }
         }
      }
   }
}
