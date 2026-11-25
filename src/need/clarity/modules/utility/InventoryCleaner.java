package need.clarity.modules.utility;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.movement.MoveFix;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.HashedStack;
import net.minecraft.network.HashedPatchMap.HashGenerator;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class InventoryCleaner extends ModuleBase {
   private InventoryCleanerState cleanupState;
   private long nextCleanupActionAtMillis;
   private final List<Integer> selectedInventorySlots;
   private int nextSelectedSlotIndex;
   private long lastOpenInventoryCleanAtMillis;
   private static final Random randomDelayGenerator;

   public InventoryCleaner() {
      super("Inventory Cleaner", "utility");
      this.cleanupState = InventoryCleanerState.IDLE;
      this.nextCleanupActionAtMillis = 0L;
      this.selectedInventorySlots = new ArrayList<>();
      this.nextSelectedSlotIndex = 0;
      this.lastOpenInventoryCleanAtMillis = 0L;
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

      Set<Item> itemsToRemove = this.configuredRemovalItems();
      if (itemsToRemove.isEmpty()) {
         return;
      }

      if (this.getSetting("Silent", false)) {
         this.tickSilentMode(minecraft, itemsToRemove);
      } else {
         this.cleanWhileInventoryOpen(minecraft, itemsToRemove);
      }
   }

   private void cleanWhileInventoryOpen(Minecraft minecraft, Set<Item> itemsToRemove) {
      if (minecraft.screen instanceof InventoryScreen) {
         long currentTimeMillis = nowMillis();
         int delayMillis = this.randomizedSettingDelay("Item Delay_lo", "Item Delay_hi");
         if (currentTimeMillis - this.lastOpenInventoryCleanAtMillis >= delayMillis) {
            Inventory inventory = minecraft.player.getInventory();

            for (int inventoryRange = 0; inventoryRange < 2; inventoryRange++) {
               int firstInventorySlot = inventoryRange == 0 ? 9 : 0;
               int inventorySlotLimit = inventoryRange == 0 ? 36 : 9;
               for (int inventorySlot = firstInventorySlot; inventorySlot < inventorySlotLimit; inventorySlot++) {
                  ItemStack stack = inventory.getItem(inventorySlot);
                  if (!stack.isEmpty() && itemsToRemove.contains(stack.getItem())) {
                     this.throwInventoryItem(minecraft, inventorySlot);
                     this.lastOpenInventoryCleanAtMillis = currentTimeMillis;
                     return;
                  }
               }
            }
         }
      }
   }

   private void tickSilentMode(Minecraft minecraft, Set<Item> itemsToRemove) {
      if (minecraft.screen != null && !(minecraft.screen instanceof InventoryScreen)) {
         if (this.cleanupState != InventoryCleanerState.IDLE) {
            this.abortSilentCleanup(minecraft);
         }

         MoveFix.setForced(false);
      } else {
         switch (this.cleanupState) {
            case IDLE -> this.startSilentCleanup(minecraft, itemsToRemove);
            case FIRST_ITEM_DELAY -> this.processFirstItemDelay(minecraft, itemsToRemove);
            case NEXT_ITEM_DELAY -> this.processNextItemDelay(minecraft, itemsToRemove);
            case CLOSE_DELAY -> this.finishSilentCleanup(minecraft);
         }

         MoveFix.setForced(this.getSetting("Bypass", true) && this.cleanupState != InventoryCleanerState.IDLE);
      }
   }

   private void startSilentCleanup(Minecraft minecraft, Set<Item> itemsToRemove) {
      this.selectedInventorySlots.clear();
      this.nextSelectedSlotIndex = 0;
      Inventory inventory = minecraft.player.getInventory();

      for (int inventoryRange = 0; inventoryRange < 2; inventoryRange++) {
         int firstInventorySlot = inventoryRange == 0 ? 9 : 0;
         int inventorySlotLimit = inventoryRange == 0 ? 36 : 9;
         for (int inventorySlot = firstInventorySlot; inventorySlot < inventorySlotLimit; inventorySlot++) {
            ItemStack stack = inventory.getItem(inventorySlot);
            if (!stack.isEmpty() && itemsToRemove.contains(stack.getItem())) {
               this.selectedInventorySlots.add(inventorySlot);
            }
         }
      }

      if (!this.selectedInventorySlots.isEmpty()) {
         this.nextCleanupActionAtMillis = nowMillis() + this.randomizedSettingDelay("Open Delay_lo", "Open Delay_hi");
         this.cleanupState = InventoryCleanerState.FIRST_ITEM_DELAY;
      }
   }

   private void processFirstItemDelay(Minecraft minecraft, Set<Item> itemsToRemove) {
      if (nowMillis() >= this.nextCleanupActionAtMillis) {
         this.advancePastInvalidSlots(minecraft, itemsToRemove);
         if (this.nextSelectedSlotIndex >= this.selectedInventorySlots.size()) {
            this.nextCleanupActionAtMillis = nowMillis() + this.randomizedSettingDelay("Close Delay_lo", "Close Delay_hi");
            this.cleanupState = InventoryCleanerState.CLOSE_DELAY;
         } else {
            this.throwInventoryItem(minecraft, this.selectedInventorySlots.get(this.nextSelectedSlotIndex));
            this.nextSelectedSlotIndex++;
            if (this.nextSelectedSlotIndex < this.selectedInventorySlots.size()) {
               this.nextCleanupActionAtMillis = nowMillis() + this.randomizedSettingDelay("Silent Item Delay_lo", "Silent Item Delay_hi");
               this.cleanupState = InventoryCleanerState.NEXT_ITEM_DELAY;
            } else {
               this.nextCleanupActionAtMillis = nowMillis() + this.randomizedSettingDelay("Close Delay_lo", "Close Delay_hi");
               this.cleanupState = InventoryCleanerState.CLOSE_DELAY;
            }
         }
      }
   }

   private void processNextItemDelay(Minecraft minecraft, Set<Item> itemsToRemove) {
      if (nowMillis() >= this.nextCleanupActionAtMillis) {
         this.advancePastInvalidSlots(minecraft, itemsToRemove);
         if (this.nextSelectedSlotIndex >= this.selectedInventorySlots.size()) {
            this.nextCleanupActionAtMillis = nowMillis() + this.randomizedSettingDelay("Close Delay_lo", "Close Delay_hi");
            this.cleanupState = InventoryCleanerState.CLOSE_DELAY;
         } else {
            this.throwInventoryItem(minecraft, this.selectedInventorySlots.get(this.nextSelectedSlotIndex));
            this.nextSelectedSlotIndex++;
            if (this.nextSelectedSlotIndex < this.selectedInventorySlots.size()) {
               this.nextCleanupActionAtMillis = nowMillis() + this.randomizedSettingDelay("Silent Item Delay_lo", "Silent Item Delay_hi");
            } else {
               this.nextCleanupActionAtMillis = nowMillis() + this.randomizedSettingDelay("Close Delay_lo", "Close Delay_hi");
               this.cleanupState = InventoryCleanerState.CLOSE_DELAY;
            }
         }
      }
   }

   private void advancePastInvalidSlots(Minecraft minecraft, Set<Item> itemsToRemove) {
      Inventory inventory = minecraft.player.getInventory();
      while (this.nextSelectedSlotIndex < this.selectedInventorySlots.size()) {
         int inventorySlot = this.selectedInventorySlots.get(this.nextSelectedSlotIndex);
         ItemStack stack = inventory.getItem(inventorySlot);
         if (stack.isEmpty() || !itemsToRemove.contains(stack.getItem())) {
            this.nextSelectedSlotIndex++;
            continue;
         }
         break;
      }
   }

   private void finishSilentCleanup(Minecraft minecraft) {
      if (nowMillis() >= this.nextCleanupActionAtMillis) {
         this.sendContainerClose(minecraft);
         this.resetState();
      }
   }

   private void throwInventoryItem(Minecraft minecraft, int inventorySlot) {
      int menuSlot = menuSlot(inventorySlot);
      if (!minecraft.player.getInventory().getItem(inventorySlot).isEmpty()) {
         int containerId = minecraft.player.inventoryMenu.containerId;
         int containerStateId = minecraft.player.inventoryMenu.getStateId();
         HashGenerator hashGenerator = minecraft.player.connection.decoratedHashOpsGenenerator();
         Int2ObjectArrayMap<HashedStack> changedSlots = new Int2ObjectArrayMap<>();
         changedSlots.put(menuSlot, HashedStack.create(ItemStack.EMPTY, hashGenerator));
         ClientPacketListener connection = minecraft.player.connection;
         short clickedMenuSlot = (short)menuSlot;
         ClickType clickType = ClickType.THROW;
         HashedStack carriedItem = HashedStack.EMPTY;
         ServerboundContainerClickPacket clickPacket = new ServerboundContainerClickPacket(
            containerId, containerStateId, clickedMenuSlot, (byte)1, clickType, changedSlots, carriedItem
         );
         connection.send(clickPacket);
         minecraft.player.getInventory().setItem(inventorySlot, ItemStack.EMPTY);
      }
   }

   private void sendContainerClose(Minecraft minecraft) {
      int containerId = minecraft.player.inventoryMenu.containerId;
      ServerboundContainerClosePacket closePacket = new ServerboundContainerClosePacket(containerId);
      minecraft.player.connection.send(closePacket);
   }

   private void abortSilentCleanup(Minecraft minecraft) {
      if (this.cleanupState != InventoryCleanerState.IDLE) {
         this.sendContainerClose(minecraft);
      }

      MoveFix.setForced(false);
      this.resetState();
   }

   private void resetState() {
      this.cleanupState = InventoryCleanerState.IDLE;
      this.nextCleanupActionAtMillis = 0L;
      this.nextSelectedSlotIndex = 0;
      this.selectedInventorySlots.clear();
   }

   private Set<Item> configuredRemovalItems() {
      try {
         JsonObject moduleConfig = ClarityConfig.getCurrent().getAsJsonObject("Inventory Cleaner");
         if (moduleConfig == null) {
            return Collections.emptySet();
         } else {
            JsonObject settingValues = moduleConfig.getAsJsonObject("values");
            if (settingValues == null) {
               return Collections.emptySet();
            } else {
               JsonElement itemsSetting = settingValues.get("Items");
               if (itemsSetting != null && itemsSetting.isJsonArray()) {
                  JsonArray itemIds = itemsSetting.getAsJsonArray();
                  if (itemIds.size() == 0) {
                     return Collections.emptySet();
                  } else {
                     Set<Item> removalItems = new HashSet<>();

                     for (JsonElement itemIdElement : itemIds) {
                        if (itemIdElement.isJsonPrimitive()) {
                           try {
                              String itemId = itemIdElement.getAsString();
                              if (!itemId.contains(":")) {
                                 itemId = "minecraft:" + itemId;
                              }

                              Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(itemId));
                              if (item != Items.AIR) {
                                 removalItems.add(item);
                              }
                           } catch (Exception ignored) {
                           }
                        }
                     }

                     return removalItems;
                  }
               } else {
                  return Collections.emptySet();
               }
            }
         }
      } catch (Exception ignored) {
         return Collections.emptySet();
      }
   }

   private static int menuSlot(int inventorySlot) {
      return inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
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
      randomDelayGenerator = new Random();
   }
}
