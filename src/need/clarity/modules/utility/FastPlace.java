package need.clarity.modules.utility;

import java.lang.reflect.Field;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;

public class FastPlace extends ModuleBase {
   private static final Field a = a();

   private static Field a() {
      try {
         Field var2 = Minecraft.class.getDeclaredField("rightClickDelay");
         var2.setAccessible(true);
         return var2;
      } catch (NoSuchFieldException var6) {
         return null;
      }
   }

   public FastPlace() {
      super("Fast Place", "Utility");
   }

   @Override
   public void onTick() {
      if (a != null) {
         Minecraft var4 = Minecraft.getInstance();
         if (var4.player != null && var4.level != null) {
            int var5 = this.getSetting("Delay", 0);
            if (var5 < 0) {
               var5 = 0;
            }

            if (var5 > 4) {
               var5 = 4;
            }

            try {
               if (a.getInt(var4) > var5) {
                  a.setInt(var4, var5);
               }
            } catch (IllegalAccessException var6) {
            }
         }
      }
   }
}
