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
import need.clarity.util.OpaqueControlFlow;

public class InventoryCleaner extends ModuleBase {
   private InventoryCleanerState state;
   private long nextActionAtMillis;
   private final List<Integer> selectedInventorySlots;
   private int nextSlotIndex;
   private long lastOpenInventoryCleanAtMillis;
   private static final Random delayRandom;

   public InventoryCleaner() {
      super("Inventory Cleaner", "utility");
      this.state = InventoryCleanerState.IDLE;
      this.nextActionAtMillis = 0L;
      ArrayList var12 = new ArrayList();
      this.selectedInventorySlots = var12;
      this.nextSlotIndex = 0;
      this.lastOpenInventoryCleanAtMillis = 0L;
   }

   @Override
   public void onDisable() {
      MoveFix.setForced(false);
      this.resetState();
   }

   @Override
   public void onTick() {
      Minecraft var4 = Minecraft.getInstance();
      if (this.isEnabled()) {
         if (var4.player != null && var4.level != null) {
            Set var5 = this.configuredItems();
            if (!var5.isEmpty()) {
               if (this.getSetting("Silent", false)) {
                  this.tickSilentMode(var4, var5);
               } else {
                  this.cleanWhileInventoryOpen(var4, var5);
               }
            }
         }
      }
   }

   private void cleanWhileInventoryOpen(Minecraft var1, Set<Item> var2) {
      if (var1.screen instanceof InventoryScreen) {
         long var6 = System.currentTimeMillis();
         int var10000 = this.randomizedDelay("Item Delay_lo", "Item Delay_hi");
         long var23 = var6 - this.lastOpenInventoryCleanAtMillis;
         long var57 = var10000;
         if (var23 >= var57) {
            Inventory var9 = var1.player.getInventory();

            for (int var10 = 0; var10 < 2; var10++) {
               byte var32;
               if (var10 == 0) {
                  var32 = 9;
               } else {
                  var32 = 0;
               }

               byte var44;
               if (var10 == 0) {
                  var44 = 36;
               } else {
                  var44 = 9;
               }

               byte var12 = var44;

               for (int var13 = var32; var13 < var12; var13++) {
                  ItemStack var14 = var9.getItem(var13);
                  if (!var14.isEmpty() && var2.contains(var14.getItem())) {
                     this.throwInventoryItem(var1, var13);
                     this.lastOpenInventoryCleanAtMillis = var6;
                     return;
                  }
               }
            }
         }
      }
   }

   private void tickSilentMode(Minecraft var1, Set<Item> var2) {
      if (var1.screen != null && !(var1.screen instanceof InventoryScreen)) {
         if (this.state != InventoryCleanerState.IDLE) {
            this.abortSilentCleanup(var1);
         }

         MoveFix.setForced(false);
      } else {
         switch (OpaqueControlFlow.transformSwitchKey(this.state.ordinal() ^ 1226355322)) {
            case 228561104:
               this.processNextItemDelay(var1, var2);
               break;
            case 228561106:
               this.finishSilentCleanup(var1);
               break;
            case 228561108:
               this.startSilentCleanup(var1, var2);
               break;
            case 228561110:
               this.processFirstItemDelay(var1, var2);
         }

         boolean var26;
         if (this.getSetting("Bypass", true) && this.state != InventoryCleanerState.IDLE) {
            var26 = true;
         } else {
            var26 = false;
         }

         MoveFix.setForced(var26);
      }
   }

   private void startSilentCleanup(Minecraft var1, Set<Item> var2) {
      this.selectedInventorySlots.clear();
      this.nextSlotIndex = 0;
      Inventory var8 = var1.player.getInventory();

      for (int var9 = 0; var9 < 2; var9++) {
         byte var40;
         if (var9 == 0) {
            var40 = 9;
         } else {
            var40 = 0;
         }

         byte var39;
         if (var9 == 0) {
            var39 = 36;
         } else {
            var39 = 9;
         }

         byte var11 = var39;

         for (int var12 = var40; var12 < var11; var12++) {
            ItemStack var13 = var8.getItem(var12);
            if (!var13.isEmpty() && var2.contains(var13.getItem())) {
               this.selectedInventorySlots.add(var12);
            }
         }
      }

      if (!this.selectedInventorySlots.isEmpty()) {
         this.nextActionAtMillis = nowMillis() + this.randomizedDelay("Open Delay_lo", "Open Delay_hi");
         this.state = InventoryCleanerState.FIRST_ITEM_DELAY;
      }
   }

   private void processFirstItemDelay(Minecraft var1, Set<Item> var2) {
      if (nowMillis() >= this.nextActionAtMillis) {
         this.advancePastInvalidSlots(var1, var2);
         if (this.nextSlotIndex >= this.selectedInventorySlots.size()) {
            this.nextActionAtMillis = nowMillis() + this.randomizedDelay("Close Delay_lo", "Close Delay_hi");
            this.state = InventoryCleanerState.CLOSE_DELAY;
         } else {
            this.throwInventoryItem(var1, this.selectedInventorySlots.get(this.nextSlotIndex));
            int var29 = this.nextSlotIndex + 1;
            this.nextSlotIndex = var29;
            if (this.nextSlotIndex < this.selectedInventorySlots.size()) {
               this.nextActionAtMillis = nowMillis() + this.randomizedDelay("Silent Item Delay_lo", "Silent Item Delay_hi");
               this.state = InventoryCleanerState.NEXT_ITEM_DELAY;
            } else {
               this.nextActionAtMillis = nowMillis() + this.randomizedDelay("Close Delay_lo", "Close Delay_hi");
               this.state = InventoryCleanerState.CLOSE_DELAY;
            }
         }
      }
   }

   private void processNextItemDelay(Minecraft var1, Set<Item> var2) {
      if (nowMillis() >= this.nextActionAtMillis) {
         this.advancePastInvalidSlots(var1, var2);
         if (this.nextSlotIndex >= this.selectedInventorySlots.size()) {
            this.nextActionAtMillis = nowMillis() + this.randomizedDelay("Close Delay_lo", "Close Delay_hi");
            this.state = InventoryCleanerState.CLOSE_DELAY;
         } else {
            this.throwInventoryItem(var1, this.selectedInventorySlots.get(this.nextSlotIndex));
            int var33 = this.nextSlotIndex + 1;
            this.nextSlotIndex = var33;
            if (this.nextSlotIndex < this.selectedInventorySlots.size()) {
               this.nextActionAtMillis = nowMillis() + this.randomizedDelay("Silent Item Delay_lo", "Silent Item Delay_hi");
            } else {
               this.nextActionAtMillis = nowMillis() + this.randomizedDelay("Close Delay_lo", "Close Delay_hi");
               this.state = InventoryCleanerState.CLOSE_DELAY;
            }
         }
      }
   }

   private void advancePastInvalidSlots(Minecraft var1, Set<Item> var2) {
      while (this.nextSlotIndex < this.selectedInventorySlots.size()) {
         int var10000 = this.selectedInventorySlots.get(this.nextSlotIndex);
         Inventory var16 = var1.player.getInventory();
         int var27 = var10000;
         ItemStack var7 = var16.getItem(var27);
         if (var7.isEmpty() || !var2.contains(var7.getItem())) {
            int var31 = this.nextSlotIndex + 1;
            this.nextSlotIndex = var31;
            continue;
         }
         break;
      }
   }

   private void finishSilentCleanup(Minecraft var1) {
      if (nowMillis() >= this.nextActionAtMillis) {
         this.sendContainerClose(var1);
         this.resetState();
      }
   }

   private void throwInventoryItem(Minecraft var1, int var2) {
      int var13 = menuSlot(var2);
      if (!var1.player.getInventory().getItem(var2).isEmpty()) {
         int var15 = var1.player.inventoryMenu.containerId;
         int var16 = var1.player.inventoryMenu.getStateId();
         HashGenerator var17 = var1.player.connection.decoratedHashOpsGenenerator();
         Int2ObjectArrayMap var38 = new Int2ObjectArrayMap();
         var38.put(var13, HashedStack.create(ItemStack.EMPTY, var17));
         ClientPacketListener var10000 = var1.player.connection;
         short var53 = (short)var13;
         ClickType var10 = ClickType.THROW;
         HashedStack var12 = HashedStack.EMPTY;
         ServerboundContainerClickPacket var48 = new ServerboundContainerClickPacket(var15, var16, var53, (byte)1, var10, var38, var12);
         var10000.send(var48);
         var1.player.getInventory().setItem(var2, ItemStack.EMPTY);
      }
   }

   private void sendContainerClose(Minecraft var1) {
      ClientPacketListener var10000 = var1.player.connection;
      int var9 = var1.player.inventoryMenu.containerId;
      ServerboundContainerClosePacket var3 = new ServerboundContainerClosePacket(var9);
      var10000.send(var3);
   }

   private void abortSilentCleanup(Minecraft var1) {
      if (this.state != InventoryCleanerState.IDLE) {
         this.sendContainerClose(var1);
      }

      MoveFix.setForced(false);
      this.resetState();
   }

   private void resetState() {
      this.state = InventoryCleanerState.IDLE;
      this.nextActionAtMillis = 0L;
      this.nextSlotIndex = 0;
      this.selectedInventorySlots.clear();
   }

   private Set<Item> configuredItems() {
      try {
         JsonObject var3 = ClarityConfig.getCurrent().getAsJsonObject("Inventory Cleaner");
         if (var3 == null) {
            return Collections.emptySet();
         } else {
            JsonObject var4 = var3.getAsJsonObject("values");
            if (var4 == null) {
               return Collections.emptySet();
            } else {
               JsonElement var5 = var4.get("Items");
               if (var5 != null && var5.isJsonArray()) {
                  JsonArray var6 = var5.getAsJsonArray();
                  if (var6.size() == 0) {
                     return Collections.emptySet();
                  } else {
                     HashSet var29 = new HashSet();
                     HashSet var7 = var29;

                     for (JsonElement var9 : var6) {
                        if (var9.isJsonPrimitive()) {
                           try {
                              String var10 = var9.getAsString();
                              if (!var10.contains(":")) {
                                 var10 = "minecraft:" + var10;
                              }

                              Item var11 = (Item)BuiltInRegistries.ITEM.getValue(Identifier.parse(var10));
                              if (var11 != Items.AIR) {
                                 var7.add(var11);
                              }
                           } catch (Exception var56) {
                           }
                        }
                     }

                     return var7;
                  }
               } else {
                  return Collections.emptySet();
               }
            }
         }
      } catch (Exception var57) {
         return Collections.emptySet();
      }
   }

   private static int menuSlot(int var0) {
      int var4;
      if (var0 < 9) {
         var4 = var0 + 36;
      } else {
         var4 = var0;
      }

      return var4;
   }

   private int randomizedDelay(String var1, String var2) {
      int var7 = this.getSetting(var1, 0);
      int var8 = this.getSetting(var2, 0);
      return var7 >= var8 ? Math.max(0, var7) : var7 + delayRandom.nextInt(var8 - var7 + 1);
   }

   private static long nowMillis() {
      return System.currentTimeMillis();
   }

   static {
      Random var0 = new Random();
      delayRandom = var0;
   }
}
