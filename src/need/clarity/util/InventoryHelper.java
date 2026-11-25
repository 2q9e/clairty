package need.clarity.util;

import java.lang.reflect.Field;
import need.clarity.mixin.InventoryAccessor;
import net.minecraft.world.entity.player.Inventory;

public final class InventoryHelper {
   private static Field selectedSlotField;
   private static boolean reflectionFailed;

   private InventoryHelper() {
   }

   public static int getSelected(Inventory inventory) {
      try {
         return ((InventoryAccessor)inventory).getSelected();
      } catch (ClassCastException ignored) {
         return getSelectedReflection(inventory);
      }
   }

   public static void setSelected(Inventory inventory, int slot) {
      try {
         ((InventoryAccessor)inventory).setSelected(slot);
      } catch (ClassCastException ignored) {
         setSelectedReflection(inventory, slot);
      }
   }

   private static Field resolveSelectedSlotField(Inventory inventory) {
      if (selectedSlotField != null) {
         return selectedSlotField;
      }
      if (reflectionFailed) {
         return null;
      }

      for (String fieldName : new String[] {"selected", "f_35978_", "field_7545"}) {
         try {
            Field field = Inventory.class.getDeclaredField(fieldName);
            if (field.getType() == int.class) {
               field.setAccessible(true);
               selectedSlotField = field;
               return field;
            }
         } catch (NoSuchFieldException ignored) {
         } catch (RuntimeException ignored) {
            reflectionFailed = true;
            return null;
         }
      }

      for (Field field : Inventory.class.getDeclaredFields()) {
         if (field.getType() != int.class) {
            continue;
         }

         try {
            field.setAccessible(true);
            int value = field.getInt(inventory);
            if (value >= 0 && value <= 8) {
               selectedSlotField = field;
               return field;
            }
         } catch (IllegalAccessException | RuntimeException ignored) {
         }
      }

      reflectionFailed = true;
      return null;
   }

   private static int getSelectedReflection(Inventory inventory) {
      Field field = resolveSelectedSlotField(inventory);
      if (field == null) {
         return 0;
      }

      try {
         return field.getInt(inventory);
      } catch (IllegalAccessException | RuntimeException ignored) {
         return 0;
      }
   }

   private static void setSelectedReflection(Inventory inventory, int slot) {
      Field field = resolveSelectedSlotField(inventory);
      if (field == null) {
         return;
      }

      try {
         field.setInt(inventory, slot);
      } catch (IllegalAccessException | RuntimeException ignored) {
      }
   }
}
