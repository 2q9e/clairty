package need.clarity.modules.utility;

import net.minecraft.world.entity.EquipmentSlot;

// Synthetic lookup table used by AutoArmour's EquipmentSlot switch.
final class EquipmentSlotSwitchMap {
   static final int[] BY_EQUIPMENT_SLOT = new int[EquipmentSlot.values().length];

   static {
      try {
         BY_EQUIPMENT_SLOT[EquipmentSlot.HEAD.ordinal()] = 1;
      } catch (NoSuchFieldError ignored) {
      }

      try {
         BY_EQUIPMENT_SLOT[EquipmentSlot.CHEST.ordinal()] = 2;
      } catch (NoSuchFieldError ignored) {
      }

      try {
         BY_EQUIPMENT_SLOT[EquipmentSlot.LEGS.ordinal()] = 3;
      } catch (NoSuchFieldError ignored) {
      }

      try {
         BY_EQUIPMENT_SLOT[EquipmentSlot.FEET.ordinal()] = 4;
      } catch (NoSuchFieldError ignored) {
      }
   }
}
