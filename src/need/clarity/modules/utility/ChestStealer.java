package need.clarity.modules.utility;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import need.clarity.api.Hooks;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.movement.MoveFix;
import need.clarity.util.ContainerScreenHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ChestStealer extends ModuleBase {
   private static ChestStealer instance;
   private ChestStealerState state = ChestStealerState.IDLE;
   private long nextActionTimeMs = 0L;
   private boolean captureRequested = false;
   private AbstractContainerMenu containerMenu = null;
   private final List<Integer> itemSlots;
   private int nextSlotIndex;
   private long lastActionTimeMs;
   private boolean itemSlotsPrepared;
   private static final Random RANDOM = new Random();

   public ChestStealer() {
      super("Chest Stealer", "utility");
      this.itemSlots = new ArrayList<>();
      this.nextSlotIndex = 0;
      this.lastActionTimeMs = 0L;
      this.itemSlotsPrepared = false;
      instance = this;
      Hooks.bool0("ChestStealer.tryCapture", ChestStealer::requestSilentCapture);
   }

   public static boolean requestSilentCapture() {
      ChestStealer chestStealer = instance;
      if (chestStealer == null || !chestStealer.isEnabled()) {
         return false;
      }
      if (!"Silent".equals(chestStealer.getSetting("Collection Mode", "Normal"))) {
         return false;
      }
      if (chestStealer.state != ChestStealerState.IDLE) {
         return false;
      }

      chestStealer.captureRequested = true;
      return true;
   }

   @Override
   public void onDisable() {
      this.resetState();
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (!this.isEnabled() || minecraft.player == null || minecraft.level == null) {
         return;
      }

      if ("Silent".equals(this.getSetting("Collection Mode", "Normal"))) {
         this.tickSilentMode(minecraft);
      } else {
         this.tickNormalMode(minecraft);
      }
   }

   private void tickNormalMode(Minecraft minecraft) {
      if (!(minecraft.screen instanceof AbstractContainerScreen<?> containerScreen)) {
         this.resetState();
         return;
      }

      AbstractContainerMenu menu = containerScreen.getMenu();
      if (!(menu instanceof ChestMenu)) {
         this.resetState();
         return;
      }

      if (!this.itemSlotsPrepared) {
         this.collectItemSlots(menu, this.readWhitelistedItems());
         this.itemSlotsPrepared = true;
      }

      this.skipEmptySlots(menu);
      if (this.nextSlotIndex >= this.itemSlots.size()) {
         this.resetState();
         return;
      }

      long now = System.currentTimeMillis();
      int itemDelayMs = this.randomItemDelayMs();
      if (now - this.lastActionTimeMs >= itemDelayMs) {
         do {
            this.skipEmptySlots(menu);
            if (this.nextSlotIndex >= this.itemSlots.size()) {
               this.resetState();
               return;
            }

            ContainerScreenHelper.shiftClick(
               minecraft.gameMode,
               menu.containerId,
               this.itemSlots.get(this.nextSlotIndex),
               minecraft.player
            );
            this.nextSlotIndex++;
         } while (itemDelayMs == 0 && this.nextSlotIndex < this.itemSlots.size());

         this.lastActionTimeMs = now;
      }
   }

   private void tickSilentMode(Minecraft minecraft) {
      switch (this.state) {
         case IDLE -> this.beginSilentCollection(minecraft);
         case COLLECTING -> this.collectNextSilentItem(minecraft);
         case WAIT_CLOSE -> this.closeSilentCollectionWhenReady(minecraft);
      }

      MoveFix.setForced(this.getSetting("Bypass", true) && this.state != ChestStealerState.IDLE);
   }

   private void beginSilentCollection(Minecraft minecraft) {
      if (!this.captureRequested) {
         return;
      }

      AbstractContainerMenu menu = minecraft.player.containerMenu;
      if (!(menu instanceof ChestMenu)) {
         this.captureRequested = false;
         return;
      }

      this.containerMenu = menu;
      this.collectItemSlots(menu, this.readWhitelistedItems());
      this.captureRequested = false;
      if (this.itemSlots.isEmpty()) {
         this.closeContainer(minecraft);
         this.resetState();
      } else {
         this.nextActionTimeMs = currentTimeMillis() + this.randomItemDelayMs();
         this.state = ChestStealerState.COLLECTING;
      }
   }

   private void collectNextSilentItem(Minecraft minecraft) {
      if (minecraft.player.containerMenu == minecraft.player.inventoryMenu) {
         this.resetState();
         return;
      }

      if (currentTimeMillis() >= this.nextActionTimeMs) {
         int itemDelayMs = this.randomItemDelayMs();
         int openContainerId = minecraft.player.containerMenu.containerId;

         do {
            this.skipEmptySlots(this.containerMenu);
            if (this.nextSlotIndex >= this.itemSlots.size()) {
               this.nextActionTimeMs = currentTimeMillis() + itemDelayMs;
               this.state = ChestStealerState.WAIT_CLOSE;
               return;
            }

            ContainerScreenHelper.shiftClick(
               minecraft.gameMode,
               openContainerId,
               this.itemSlots.get(this.nextSlotIndex),
               minecraft.player
            );
            this.nextSlotIndex++;
         } while (itemDelayMs == 0);

         this.nextActionTimeMs = currentTimeMillis() + itemDelayMs;
      }
   }

   private void closeSilentCollectionWhenReady(Minecraft minecraft) {
      if (minecraft.player.containerMenu == minecraft.player.inventoryMenu) {
         this.resetState();
      } else if (currentTimeMillis() >= this.nextActionTimeMs) {
         this.closeContainer(minecraft);
         this.resetState();
      }
   }

   private void collectItemSlots(AbstractContainerMenu menu, Set<Item> whitelistedItems) {
      this.itemSlots.clear();
      this.nextSlotIndex = 0;
      boolean useWhitelist = "Whitelist".equals(this.getSetting("Item Mode", "All")) && !whitelistedItems.isEmpty();
      int containerSlotCount = menu.slots.size() - 36;

      for (int slotIndex = 0; slotIndex < containerSlotCount; slotIndex++) {
         ItemStack stack = menu.getSlot(slotIndex).getItem();
         if (!stack.isEmpty() && (!useWhitelist || whitelistedItems.contains(stack.getItem()))) {
            this.itemSlots.add(slotIndex);
         }
      }

      if ("Random".equals(this.getSetting("Slot Order", "Normal"))) {
         Collections.shuffle(this.itemSlots, RANDOM);
      }
   }

   private void skipEmptySlots(AbstractContainerMenu menu) {
      if (menu == null) {
         return;
      }

      while (this.nextSlotIndex < this.itemSlots.size()) {
         int slotIndex = this.itemSlots.get(this.nextSlotIndex);
         if (slotIndex < menu.slots.size() && !menu.getSlot(slotIndex).getItem().isEmpty()) {
            return;
         }

         this.nextSlotIndex++;
      }
   }

   private void closeContainer(Minecraft minecraft) {
      if (minecraft.player != null && this.containerMenu != null) {
         minecraft.player.connection.send(new ServerboundContainerClosePacket(this.containerMenu.containerId));
         minecraft.player.containerMenu = minecraft.player.inventoryMenu;
      }
   }

   private void resetState() {
      MoveFix.setForced(false);
      this.state = ChestStealerState.IDLE;
      this.nextActionTimeMs = 0L;
      this.captureRequested = false;
      this.containerMenu = null;
      this.itemSlots.clear();
      this.nextSlotIndex = 0;
      this.itemSlotsPrepared = false;
      this.lastActionTimeMs = 0L;
   }

   private Set<Item> readWhitelistedItems() {
      if (!"Whitelist".equals(this.getSetting("Item Mode", "All"))) {
         return Collections.emptySet();
      }

      try {
         JsonObject moduleConfig = ClarityConfig.getCurrent().getAsJsonObject("Chest Stealer");
         if (moduleConfig == null) {
            return Collections.emptySet();
         }

         JsonObject values = moduleConfig.getAsJsonObject("values");
         if (values == null) {
            return Collections.emptySet();
         }

         JsonElement itemsElement = values.get("Items");
         if (itemsElement == null || !itemsElement.isJsonArray()) {
            return Collections.emptySet();
         }

         JsonArray itemEntries = itemsElement.getAsJsonArray();
         if (itemEntries.isEmpty()) {
            return Collections.emptySet();
         }

         Set<Item> items = new HashSet<>();
         for (JsonElement itemEntry : itemEntries) {
            if (!itemEntry.isJsonPrimitive()) {
               continue;
            }

            try {
               String itemId = itemEntry.getAsString();
               if (!itemId.contains(":")) {
                  itemId = "minecraft:" + itemId;
               }

               Item item = (Item)BuiltInRegistries.ITEM.getValue(Identifier.parse(itemId));
               if (item != Items.AIR) {
                  items.add(item);
               }
            } catch (Exception ignored) {
            }
         }

         return items;
      } catch (Exception ignored) {
         return Collections.emptySet();
      }
   }

   private int randomItemDelayMs() {
      int minimumDelayMs = this.getSetting("Item Delay_lo", 50);
      int maximumDelayMs = this.getSetting("Item Delay_hi", 100);
      return minimumDelayMs >= maximumDelayMs
         ? Math.max(0, minimumDelayMs)
         : minimumDelayMs + RANDOM.nextInt(maximumDelayMs - minimumDelayMs + 1);
   }

   private static long currentTimeMillis() {
      return System.currentTimeMillis();
   }
}
