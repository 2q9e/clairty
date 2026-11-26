package need.clarity.modules.utility;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.movement.MoveFix;
import need.clarity.util.ContainerScreenHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.HashedStack;
import net.minecraft.network.HashedPatchMap.HashGenerator;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;

public class AutoArmour extends ModuleBase {
   private static final int[] ARMOR_MENU_SLOT_BY_INDEX;
   private static final EquipmentSlot[] EQUIPMENT_SLOT_BY_INDEX;
   private AutoArmourState silentEquipState = AutoArmourState.READY;
   private long nextSilentActionAtMillis = 0L;
   private final List<ArmorUpgradeCandidate> pendingArmorUpgrades;
   private long lastInventoryEquipAtMillis;
   private static final Random randomDelayGenerator;

   public AutoArmour() {
      super("Auto Armour", "utility");
      this.pendingArmorUpgrades = new ArrayList<>();
      this.lastInventoryEquipAtMillis = 0L;
   }

   @Override
   public void onDisable() {
      MoveFix.setForced(false);
      this.resetState();
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (!this.isEnabled() || minecraft.player == null || minecraft.level == null) {
         return;
      }

      if (this.getSetting("Silent", false)) {
         this.tickSilentMode(minecraft);
      } else {
         this.equipFromOpenInventory(minecraft);
      }
   }

   private void equipFromOpenInventory(Minecraft minecraft) {
      if (minecraft.screen instanceof InventoryScreen) {
         long currentTimeMillis = nowMillis();
         int delayMillis = this.randomizedSettingDelay("Delay_lo", "Delay_hi");
         if (currentTimeMillis - this.lastInventoryEquipAtMillis >= delayMillis) {
            for (int armorSlotIndex = 0; armorSlotIndex < ARMOR_MENU_SLOT_BY_INDEX.length; armorSlotIndex++) {
               int inventorySlotIndex = this.findBestArmorInventorySlot(minecraft, armorSlotIndex);
               if (inventorySlotIndex != -1 && minecraft.gameMode != null) {
                  ContainerScreenHelper.shiftClick(
                     minecraft.gameMode,
                     minecraft.player.inventoryMenu.containerId,
                     this.inventoryMenuSlot(inventorySlotIndex),
                     minecraft.player
                  );
                  this.lastInventoryEquipAtMillis = currentTimeMillis;
                  return;
               }
            }
         }
      }
   }

   private void tickSilentMode(Minecraft minecraft) {
      if (minecraft.screen != null && !(minecraft.screen instanceof InventoryScreen)) {
         if (this.silentEquipState != AutoArmourState.READY) {
            this.abortSilentEquip(minecraft);
         }

         MoveFix.setForced(false);
      } else {
         switch (this.silentEquipState) {
            case READY -> this.prepareSilentEquip(minecraft);
            case WAITING_TO_EQUIP -> this.equipSilentCandidates(minecraft);
            case WAITING_TO_CLOSE -> this.closeSilentInventoryWhenReady(minecraft);
         }

         MoveFix.setForced(this.getSetting("Bypass", true) && this.silentEquipState != AutoArmourState.READY);
      }
   }

   private void prepareSilentEquip(Minecraft minecraft) {
      this.pendingArmorUpgrades.clear();

      for (int armorSlotIndex = 0; armorSlotIndex < ARMOR_MENU_SLOT_BY_INDEX.length; armorSlotIndex++) {
         int inventorySlotIndex = this.findBestArmorInventorySlot(minecraft, armorSlotIndex);
         if (inventorySlotIndex != -1) {
            this.pendingArmorUpgrades.add(new ArmorUpgradeCandidate(armorSlotIndex, inventorySlotIndex));
         }
      }

      if (!this.pendingArmorUpgrades.isEmpty()) {
         this.nextSilentActionAtMillis = nowMillis() + this.randomizedSettingDelay("Open Delay_lo", "Open Delay_hi");
         this.silentEquipState = AutoArmourState.WAITING_TO_EQUIP;
      }
   }

   private void equipSilentCandidates(Minecraft minecraft) {
      if (nowMillis() >= this.nextSilentActionAtMillis) {
         for (ArmorUpgradeCandidate upgrade : this.pendingArmorUpgrades) {
            ItemStack candidateStack = minecraft.player.getInventory().getItem(upgrade.inventorySlotIndex);
            if (!candidateStack.isEmpty() && this.isArmorForSlot(candidateStack, EQUIPMENT_SLOT_BY_INDEX[upgrade.armorSlotIndex])) {
               EquipmentSlot equipmentSlot = EQUIPMENT_SLOT_BY_INDEX[upgrade.armorSlotIndex];
               LocalPlayer player = minecraft.player;
               if (!player.getItemBySlot(equipmentSlot).isEmpty()) {
                  this.unequipCurrentArmor(minecraft, upgrade.armorSlotIndex);
               }

               this.equipCandidateArmor(minecraft, upgrade.inventorySlotIndex, upgrade.armorSlotIndex);
            }
         }

         this.pendingArmorUpgrades.clear();
         this.nextSilentActionAtMillis = nowMillis() + this.randomizedSettingDelay("Close Delay_lo", "Close Delay_hi");
         this.silentEquipState = AutoArmourState.WAITING_TO_CLOSE;
      }
   }

   private void closeSilentInventoryWhenReady(Minecraft minecraft) {
      if (nowMillis() >= this.nextSilentActionAtMillis) {
         this.sendInventoryClose(minecraft);
         this.resetState();
      }
   }

   private int findBestArmorInventorySlot(Minecraft minecraft, int armorSlotIndex) {
      EquipmentSlot equipmentSlot = EQUIPMENT_SLOT_BY_INDEX[armorSlotIndex];
      int bestInventorySlot = -1;
      int bestArmorRating = this.overallArmorRating(minecraft.player.getItemBySlot(equipmentSlot));
      Inventory inventory = minecraft.player.getInventory();

      for (int inventoryRange = 0; inventoryRange < 2; inventoryRange++) {
         int firstInventorySlot = inventoryRange == 0 ? 9 : 0;
         int inventorySlotLimit = inventoryRange == 0 ? 36 : 9;
         for (int inventorySlotIndex = firstInventorySlot; inventorySlotIndex < inventorySlotLimit; inventorySlotIndex++) {
            ItemStack candidateStack = inventory.getItem(inventorySlotIndex);
            if (!candidateStack.isEmpty() && this.isArmorForSlot(candidateStack, equipmentSlot)) {
               int candidateArmorRating = this.armorRatingForSlot(candidateStack, equipmentSlot);
               if (candidateArmorRating > bestArmorRating) {
                  bestArmorRating = candidateArmorRating;
                  bestInventorySlot = inventorySlotIndex;
               }
            }
         }
      }

      return bestInventorySlot;
   }

   private boolean isArmorForSlot(ItemStack itemStack, EquipmentSlot equipmentSlot) {
      if (itemStack.isEmpty()) {
         return false;
      }

      return switch (equipmentSlot) {
         case HEAD -> itemStack.is(ItemTags.HEAD_ARMOR);
         case CHEST -> itemStack.is(ItemTags.CHEST_ARMOR);
         case LEGS -> itemStack.is(ItemTags.LEG_ARMOR);
         case FEET -> itemStack.is(ItemTags.FOOT_ARMOR);
         default -> false;
      };
   }

   // Preserve the original byte-cast fallback results for caught attribute failures.
   private int overallArmorRating(ItemStack itemStack) {
      if (itemStack.isEmpty()) {
         return 0;
      }

      ItemAttributeModifiers attributeModifiers;
      try {
         attributeModifiers = (ItemAttributeModifiers)itemStack.get(DataComponents.ATTRIBUTE_MODIFIERS);
      } catch (Throwable ignoredAttributeLookupFailure) {
         return 0;
      }

      if (attributeModifiers == null) {
         return 0;
      }

      double armorBonus = 0.0;
      double armorToughnessBonus = 0.0;
      double knockbackResistanceBonus = 0.0;
      Iterator<Entry> modifierIterator;
      try {
         modifierIterator = attributeModifiers.modifiers().iterator();
      } catch (Throwable ignoredIteratorCreationFailure) {
         return (byte)48;
      }

      while (true) {
         boolean hasNext;
         try {
            hasNext = modifierIterator.hasNext();
         } catch (Throwable ignoredIteratorFailure) {
            return (byte)-19;
         }

         if (!hasNext) {
            break;
         }

         Holder<Attribute> attribute;
         double modifierAmount;
         try {
            Entry modifierEntry = modifierIterator.next();
            attribute = modifierEntry.attribute();
            modifierAmount = modifierEntry.modifier().amount();
            if (attribute.is(Attributes.ARMOR)) {
               armorBonus += modifierAmount;
               continue;
            }
         } catch (Throwable ignoredModifierReadFailure) {
            return (byte)112;
         }

         try {
            if (attribute.is(Attributes.ARMOR_TOUGHNESS)) {
               armorToughnessBonus += modifierAmount;
               continue;
            }
         } catch (Throwable ignoredArmorToughnessCheckFailure) {
            return (byte)-19;
         }

         try {
            if (attribute.is(Attributes.KNOCKBACK_RESISTANCE)) {
               knockbackResistanceBonus += modifierAmount;
            }
         } catch (Throwable ignoredKnockbackResistanceCheckFailure) {
            return (byte)74;
         }
      }

      return (int)(armorBonus * 1000.0 + armorToughnessBonus * 100.0 + knockbackResistanceBonus * 10.0);
   }

   // Preserve the original byte-cast fallback results for caught attribute failures.
   private int armorRatingForSlot(ItemStack itemStack, EquipmentSlot equipmentSlot) {
      if (itemStack.isEmpty()) {
         return 0;
      }

      ItemAttributeModifiers attributeModifiers;
      try {
         attributeModifiers = (ItemAttributeModifiers)itemStack.get(DataComponents.ATTRIBUTE_MODIFIERS);
      } catch (Throwable ignoredAttributeLookupFailure) {
         return 0;
      }

      if (attributeModifiers == null) {
         return 0;
      }

      double armorBonus = 0.0;
      double armorToughnessBonus = 0.0;
      double knockbackResistanceBonus = 0.0;
      Iterator<Entry> modifierIterator;
      try {
         modifierIterator = attributeModifiers.modifiers().iterator();
      } catch (Throwable ignoredIteratorCreationFailure) {
         return 0;
      }

      while (true) {
         boolean hasNext;
         try {
            hasNext = modifierIterator.hasNext();
         } catch (Throwable ignoredIteratorFailure) {
            return 0;
         }

         if (!hasNext) {
            break;
         }

         Entry modifierEntry;
         try {
            modifierEntry = modifierIterator.next();
            if (!modifierEntry.slot().test(equipmentSlot)) {
               continue;
            }
         } catch (Throwable ignoredModifierSlotCheckFailure) {
            return 0;
         }

         Holder<Attribute> attribute;
         double modifierAmount;
         try {
            attribute = modifierEntry.attribute();
            modifierAmount = modifierEntry.modifier().amount();
            if (attribute.is(Attributes.ARMOR)) {
               armorBonus += modifierAmount;
               continue;
            }
         } catch (Throwable ignoredModifierReadFailure) {
            return (byte)-24;
         }

         try {
            if (attribute.is(Attributes.ARMOR_TOUGHNESS)) {
               armorToughnessBonus += modifierAmount;
               continue;
            }
         } catch (Throwable ignoredArmorToughnessCheckFailure) {
            return (byte)-121;
         }

         try {
            if (attribute.is(Attributes.KNOCKBACK_RESISTANCE)) {
               knockbackResistanceBonus += modifierAmount;
            }
         } catch (Throwable ignoredKnockbackResistanceCheckFailure) {
            return (byte)81;
         }
      }

      return (int)(armorBonus * 1000.0 + armorToughnessBonus * 100.0 + knockbackResistanceBonus * 10.0);
   }

   private void unequipCurrentArmor(Minecraft minecraft, int armorSlotIndex) {
      EquipmentSlot equipmentSlot = EQUIPMENT_SLOT_BY_INDEX[armorSlotIndex];
      int menuArmorSlot = ARMOR_MENU_SLOT_BY_INDEX[armorSlotIndex];
      int containerId = minecraft.player.inventoryMenu.containerId;
      int containerStateId = minecraft.player.inventoryMenu.getStateId();
      HashGenerator hashGenerator = minecraft.player.connection.decoratedHashOpsGenenerator();
      Int2ObjectArrayMap<HashedStack> changedSlots = new Int2ObjectArrayMap<>();
      changedSlots.put(menuArmorSlot, HashedStack.create(ItemStack.EMPTY, hashGenerator));
      ClientPacketListener connection = minecraft.player.connection;
      short clickedSlot = (short)menuArmorSlot;
      ClickType clickType = ClickType.QUICK_MOVE;
      HashedStack carriedItem = HashedStack.EMPTY;
      ServerboundContainerClickPacket clickPacket = new ServerboundContainerClickPacket(
         containerId, containerStateId, clickedSlot, (byte)0, clickType, changedSlots, carriedItem
      );
      connection.send(clickPacket);
      minecraft.player.setItemSlot(equipmentSlot, ItemStack.EMPTY);
   }

   private void equipCandidateArmor(Minecraft minecraft, int inventorySlotIndex, int armorSlotIndex) {
      EquipmentSlot equipmentSlot = EQUIPMENT_SLOT_BY_INDEX[armorSlotIndex];
      int menuArmorSlot = ARMOR_MENU_SLOT_BY_INDEX[armorSlotIndex];
      int menuInventorySlot = this.inventoryMenuSlot(inventorySlotIndex);
      ItemStack candidateStack = minecraft.player.getInventory().getItem(inventorySlotIndex);
      int containerId = minecraft.player.inventoryMenu.containerId;
      int containerStateId = minecraft.player.inventoryMenu.getStateId();
      HashGenerator hashGenerator = minecraft.player.connection.decoratedHashOpsGenenerator();
      Int2ObjectArrayMap<HashedStack> changedSlots = new Int2ObjectArrayMap<>();
      changedSlots.put(menuInventorySlot, HashedStack.create(ItemStack.EMPTY, hashGenerator));
      changedSlots.put(menuArmorSlot, HashedStack.create(candidateStack, hashGenerator));
      ClientPacketListener connection = minecraft.player.connection;
      short clickedSlot = (short)menuInventorySlot;
      ClickType clickType = ClickType.QUICK_MOVE;
      HashedStack carriedItem = HashedStack.EMPTY;
      ServerboundContainerClickPacket clickPacket = new ServerboundContainerClickPacket(
         containerId, containerStateId, clickedSlot, (byte)0, clickType, changedSlots, carriedItem
      );
      connection.send(clickPacket);
      minecraft.player.getInventory().setItem(inventorySlotIndex, ItemStack.EMPTY);
      minecraft.player.setItemSlot(equipmentSlot, candidateStack.copy());
   }

   private void sendInventoryClose(Minecraft minecraft) {
      int containerId = minecraft.player.inventoryMenu.containerId;
      ServerboundContainerClosePacket closePacket = new ServerboundContainerClosePacket(containerId);
      minecraft.player.connection.send(closePacket);
   }

   private void abortSilentEquip(Minecraft minecraft) {
      if (this.silentEquipState != AutoArmourState.READY) {
         this.sendInventoryClose(minecraft);
      }

      MoveFix.setForced(false);
      this.resetState();
   }

   private void resetState() {
      this.silentEquipState = AutoArmourState.READY;
      this.nextSilentActionAtMillis = 0L;
      this.pendingArmorUpgrades.clear();
   }

   private int inventoryMenuSlot(int inventorySlotIndex) {
      return inventorySlotIndex < 9 ? inventorySlotIndex + 36 : inventorySlotIndex;
   }

   private int randomizedSettingDelay(String minimumDelaySetting, String maximumDelaySetting) {
      int minimumDelay = this.getSetting(minimumDelaySetting, 0);
      int maximumDelay = this.getSetting(maximumDelaySetting, 0);
      return minimumDelay >= maximumDelay
         ? Math.max(0, minimumDelay)
         : minimumDelay + randomDelayGenerator.nextInt(maximumDelay - minimumDelay + 1);
   }

   private static long nowMillis() {
      return System.currentTimeMillis();
   }

   static {
      ARMOR_MENU_SLOT_BY_INDEX = new int[]{5, 6, 7, 8};
      EQUIPMENT_SLOT_BY_INDEX = new EquipmentSlot[] {
         EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
      };
      randomDelayGenerator = new Random();
   }

}
