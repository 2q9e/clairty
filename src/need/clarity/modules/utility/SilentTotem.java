package need.clarity.modules.utility;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import java.util.Random;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.movement.MoveFix;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.HashedStack;
import net.minecraft.network.HashedPatchMap.HashGenerator;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SilentTotem extends ModuleBase {
   private SilentTotemState swapState;
   private long nextSwapActionAtMillis;
   private static final Random DELAY_RANDOM = new Random();

   public SilentTotem() {
      super("Silent Totem", "utility");
      this.swapState = SilentTotemState.IDLE;
      this.nextSwapActionAtMillis = 0L;
   }

   @Override
   public void onDisable() {
      MoveFix.setForced(false);
      this.swapState = SilentTotemState.IDLE;
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (!this.isEnabled() || minecraft.player == null || minecraft.level == null) {
         return;
      }

      if (minecraft.screen != null && !(minecraft.screen instanceof InventoryScreen)) {
         if (this.swapState != SilentTotemState.IDLE) {
            this.abortSwap(minecraft);
         }
         return;
      }

      switch (this.swapState) {
         case IDLE -> this.beginTotemSwap(minecraft);
         case WAITING_TO_SWAP -> this.completeTotemSwap(minecraft);
         case WAITING_TO_CLOSE -> this.closeInventoryWhenReady(minecraft);
      }

      MoveFix.setForced(this.getSetting("Bypass", true) && this.swapState != SilentTotemState.IDLE);
   }

   private void beginTotemSwap(Minecraft minecraft) {
      if (!this.hasOffhandTotem(minecraft) && this.findTotemSlot(minecraft) != -1) {
         this.nextSwapActionAtMillis = currentTimeMillis() + this.randomDelayBetweenSettings("Open Delay_lo", "Open Delay_hi");
         this.swapState = SilentTotemState.WAITING_TO_SWAP;
      }
   }

   private void completeTotemSwap(Minecraft minecraft) {
      if (currentTimeMillis() >= this.nextSwapActionAtMillis) {
         if (this.hasOffhandTotem(minecraft)) {
            this.abortSwap(minecraft);
            return;
         }

         int inventorySlot = this.findTotemSlot(minecraft);
         if (inventorySlot == -1) {
            this.swapState = SilentTotemState.IDLE;
            return;
         }

         int containerSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
         this.swapOffhandWithInventorySlot(minecraft, containerSlot, inventorySlot);
         this.nextSwapActionAtMillis = currentTimeMillis() + this.randomDelayBetweenSettings("Close Delay_lo", "Close Delay_hi");
         this.swapState = SilentTotemState.WAITING_TO_CLOSE;
      }
   }

   private void closeInventoryWhenReady(Minecraft minecraft) {
      if (currentTimeMillis() >= this.nextSwapActionAtMillis) {
         this.closeInventory(minecraft);
         this.swapState = SilentTotemState.IDLE;
      }
   }

   private void swapOffhandWithInventorySlot(Minecraft minecraft, int containerSlot, int inventorySlot) {
      int containerId = minecraft.player.inventoryMenu.containerId;
      int containerStateId = minecraft.player.inventoryMenu.getStateId();
      HashGenerator hashGenerator = minecraft.player.connection.decoratedHashOpsGenenerator();
      Inventory inventory = minecraft.player.getInventory();
      ItemStack inventoryStack = inventory.getItem(inventorySlot);
      ItemStack offhandStack = minecraft.player.getOffhandItem();

      Int2ObjectArrayMap<HashedStack> changedSlots = new Int2ObjectArrayMap<>();
      ItemStack hashedOffhandStack = offhandStack.isEmpty() ? ItemStack.EMPTY : offhandStack;
      changedSlots.put(containerSlot, HashedStack.create(hashedOffhandStack, hashGenerator));
      changedSlots.put(45, HashedStack.create(inventoryStack, hashGenerator));

      ServerboundContainerClickPacket clickPacket = new ServerboundContainerClickPacket(
         containerId,
         containerStateId,
         (short)containerSlot,
         (byte)40,
         ClickType.SWAP,
         changedSlots,
         HashedStack.EMPTY
      );
      minecraft.player.connection.send(clickPacket);

      inventory.setItem(inventorySlot, offhandStack.isEmpty() ? ItemStack.EMPTY : offhandStack.copy());
      inventory.setItem(40, inventoryStack.copy());
   }

   private void closeInventory(Minecraft minecraft) {
      int containerId = minecraft.player.inventoryMenu.containerId;
      minecraft.player.connection.send(new ServerboundContainerClosePacket(containerId));
   }

   private void abortSwap(Minecraft minecraft) {
      if (this.swapState != SilentTotemState.IDLE) {
         this.closeInventory(minecraft);
      }

      MoveFix.setForced(false);
      this.swapState = SilentTotemState.IDLE;
   }

   private boolean hasOffhandTotem(Minecraft minecraft) {
      return minecraft.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
   }

   private int findTotemSlot(Minecraft minecraft) {
      Inventory inventory = minecraft.player.getInventory();

      for (int inventorySlot = 9; inventorySlot < 36; inventorySlot++) {
         if (inventory.getItem(inventorySlot).is(Items.TOTEM_OF_UNDYING)) {
            return inventorySlot;
         }
      }

      for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
         if (inventory.getItem(hotbarSlot).is(Items.TOTEM_OF_UNDYING)) {
            return hotbarSlot;
         }
      }

      return -1;
   }

   private int randomDelayBetweenSettings(String minimumSetting, String maximumSetting) {
      int minimumDelay = this.getSetting(minimumSetting, 0);
      int maximumDelay = this.getSetting(maximumSetting, 0);
      return minimumDelay >= maximumDelay
         ? Math.max(0, minimumDelay)
         : minimumDelay + DELAY_RANDOM.nextInt(maximumDelay - minimumDelay + 1);
   }

   private static long currentTimeMillis() {
      return System.currentTimeMillis();
   }
}
