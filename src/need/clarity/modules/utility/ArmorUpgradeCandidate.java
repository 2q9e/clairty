package need.clarity.modules.utility;

final class ArmorUpgradeCandidate {
   final int armorSlotIndex;
   final int inventorySlotIndex;

   ArmorUpgradeCandidate(int armorSlotIndex, int inventorySlotIndex) {
      this.armorSlotIndex = armorSlotIndex;
      this.inventorySlotIndex = inventorySlotIndex;
   }
}
