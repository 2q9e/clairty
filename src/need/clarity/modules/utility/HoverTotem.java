package need.clarity.modules.utility;

import java.util.List;
import java.util.Random;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ContainerScreenHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;

public class HoverTotem extends ModuleBase {
   private boolean offhandSwapPending = false;
   private long offhandSwapReadyAtMs = -1L;
   private boolean hotbarActionPending = false;
   private long hotbarActionReadyAtMs = -1L;
   private int hoveredTotemSlot = -1;
   private final Random delayRandom;

   public HoverTotem() {
      super("Hover Totem", "Utility");
      this.delayRandom = new Random();
   }

   @Override
   public void onDisable() {
      this.resetPendingActions();
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null || minecraft.gameMode == null) {
         return;
      }

      if (minecraft.screen instanceof AbstractContainerScreen<?> containerScreen) {
         this.handleContainerScreen(minecraft, containerScreen);
      } else {
         this.resetPendingActions();
      }
   }

   private void handleContainerScreen(Minecraft minecraft, AbstractContainerScreen<?> screen) {
      Slot hoveredSlot = ContainerScreenHelper.getHoveredSlot(screen);
      boolean hoveringTotem = hoveredSlot != null && hoveredSlot.hasItem() && hoveredSlot.getItem().is(Items.TOTEM_OF_UNDYING);
      if (!hoveringTotem) {
         this.resetPendingActions();
         return;
      }

      int menuSlotIndex = findMenuSlotIndex(screen, hoveredSlot);
      if (hoveredSlot.container instanceof Inventory && hoveredSlot.getContainerSlot() == 40) {
         this.resetPendingActions();
         return;
      }

      if (this.hoveredTotemSlot != -1 && menuSlotIndex != this.hoveredTotemSlot) {
         this.resetPendingActions();
      }

      long now = System.currentTimeMillis();
      if (!minecraft.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING) && !this.offhandSwapPending) {
         this.offhandSwapPending = true;
         this.offhandSwapReadyAtMs = now + this.randomHoverDelayMs();
         this.hoveredTotemSlot = menuSlotIndex;
      }

      if (this.offhandSwapPending && now >= this.offhandSwapReadyAtMs) {
         if (!minecraft.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
            ContainerScreenHelper.swapToOffhand(minecraft.gameMode, screen.getMenu().containerId, menuSlotIndex, minecraft.player);
         }

         this.offhandSwapPending = false;
         this.offhandSwapReadyAtMs = -1L;
      }

      if (!this.getSetting("Fill Hotbar", false)) {
         this.hotbarActionPending = false;
         this.hotbarActionReadyAtMs = -1L;
      } else if ("Empty".equals(this.getSetting("Fill Hotbar Mode", "Slot"))) {
         this.fillEmptyHotbarSlot(minecraft, screen, menuSlotIndex, now);
      } else {
         this.fillConfiguredHotbarSlot(minecraft, screen, menuSlotIndex, now);
      }
   }

   private void fillConfiguredHotbarSlot(Minecraft minecraft, AbstractContainerScreen<?> screen, int menuSlotIndex, long now) {
      if (!minecraft.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
         this.hotbarActionPending = false;
         this.hotbarActionReadyAtMs = -1L;
         return;
      }

      int hotbarSlot = this.getSetting("Slot", 1) - 1;
      if (minecraft.player.getInventory().getItem(hotbarSlot).is(Items.TOTEM_OF_UNDYING)) {
         this.hotbarActionPending = false;
         this.hotbarActionReadyAtMs = -1L;
         return;
      }

      if (!this.hotbarActionPending) {
         this.hotbarActionPending = true;
         this.hotbarActionReadyAtMs = now + this.randomHoverDelayMs();
      }

      if (now >= this.hotbarActionReadyAtMs) {
         ContainerScreenHelper.swapToHotbar(
            minecraft.gameMode,
            screen.getMenu().containerId,
            menuSlotIndex,
            hotbarSlot,
            minecraft.player
         );
         this.hotbarActionPending = false;
         this.hotbarActionReadyAtMs = -1L;
      }
   }

   private void fillEmptyHotbarSlot(Minecraft minecraft, AbstractContainerScreen<?> screen, int menuSlotIndex, long now) {
      if (!this.hotbarActionPending) {
         this.hotbarActionPending = true;
         this.hotbarActionReadyAtMs = now + this.randomHoverDelayMs();
      }

      if (now >= this.hotbarActionReadyAtMs) {
         ContainerScreenHelper.shiftClick(minecraft.gameMode, screen.getMenu().containerId, menuSlotIndex, minecraft.player);
         this.hotbarActionPending = false;
         this.hotbarActionReadyAtMs = -1L;
      }
   }

   private static int findMenuSlotIndex(AbstractContainerScreen<?> screen, Slot slot) {
      return screen.getMenu().slots.indexOf(slot);
   }

   private void resetPendingActions() {
      this.offhandSwapPending = false;
      this.offhandSwapReadyAtMs = -1L;
      this.hotbarActionPending = false;
      this.hotbarActionReadyAtMs = -1L;
      this.hoveredTotemSlot = -1;
   }

   private long randomHoverDelayMs() {
      Object delaySetting = this.getSetting("Hover Delay", null);
      long minimumDelayMs;
      long maximumDelayMs;
      if (delaySetting instanceof List<?> delayRange && delayRange.size() >= 2) {
         minimumDelayMs = toLong(delayRange.get(0));
         maximumDelayMs = toLong(delayRange.get(1));
      } else {
         minimumDelayMs = toLong(delaySetting);
         maximumDelayMs = minimumDelayMs;
      }

      if (maximumDelayMs < minimumDelayMs) {
         maximumDelayMs = minimumDelayMs;
      }
      if (minimumDelayMs == maximumDelayMs) {
         return minimumDelayMs;
      }

      return minimumDelayMs + (long)(this.delayRandom.nextDouble() * (maximumDelayMs - minimumDelayMs + 1L));
   }

   private static long toLong(Object value) {
      if (value == null) {
         return 0L;
      }
      if (value instanceof Number number) {
         return number.longValue();
      }

      try {
         return Long.parseLong(value.toString());
      } catch (NumberFormatException ignored) {
         return 0L;
      }
   }
}
