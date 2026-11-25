package need.clarity.modules.utility;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import java.util.Random;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.movement.MoveFix;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.HashedStack;
import net.minecraft.network.HashedPatchMap.HashGenerator;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import need.clarity.util.OpaqueControlFlow;

public class SilentTotem extends ModuleBase {
   private SilentTotemState stage;
   private long b;
   private static final Random c;

   public SilentTotem() {
      super("Silent Totem", "utility");
      this.stage = SilentTotemState.IDLE;
      this.b = 0L;
   }

   @Override
   public void onDisable() {
      MoveFix.setForced(false);
      this.stage = SilentTotemState.IDLE;
   }

   @Override
   public void onTick() {
      Minecraft var4 = Minecraft.getInstance();
      if (this.isEnabled()) {
         if (var4.player != null && var4.level != null) {
            if (var4.screen != null && !(var4.screen instanceof InventoryScreen)) {
               if (this.stage != SilentTotemState.IDLE) {
                  this.e(var4);
               }
            } else {
               switch (OpaqueControlFlow.transformSwitchKey(this.stage.ordinal() ^ 1781164083)) {
                  case 229786568:
                     this.a(var4);
                     break;
                  case 229786570:
                     this.b(var4);
                     break;
                  case 229786612:
                     this.c(var4);
               }

               boolean var33;
               if (this.getSetting("Bypass", true) && this.stage != SilentTotemState.IDLE) {
                  var33 = true;
               } else {
                  var33 = false;
               }

               MoveFix.setForced(var33);
            }
         }
      }
   }

   private void a(Minecraft var1) {
      if (!this.f(var1)) {
         if (this.g(var1) != -1) {
            this.b = a() + this.a("Open Delay_lo", "Open Delay_hi");
            this.stage = SilentTotemState.WAITING_TO_SWAP;
         }
      }
   }

   private void b(Minecraft var1) {
      if (a() >= this.b) {
         if (this.f(var1)) {
            this.e(var1);
         } else {
            int var9 = this.g(var1);
            if (var9 == -1) {
               this.stage = SilentTotemState.IDLE;
            } else {
               int var24;
               if (var9 < 9) {
                  var24 = var9 + 36;
               } else {
                  var24 = var9;
               }

               this.a(var1, var24, var9);
               this.b = a() + this.a("Close Delay_lo", "Close Delay_hi");
               this.stage = SilentTotemState.WAITING_TO_CLOSE;
            }
         }
      }
   }

   private void c(Minecraft var1) {
      if (a() >= this.b) {
         this.d(var1);
         this.stage = SilentTotemState.IDLE;
      }
   }

   private void a(Minecraft var1, int var2, int var3) {
      int var14 = var1.player.inventoryMenu.containerId;
      int var15 = var1.player.inventoryMenu.getStateId();
      HashGenerator var16 = var1.player.connection.decoratedHashOpsGenenerator();
      ItemStack var17 = var1.player.getInventory().getItem(var3);
      ItemStack var18 = var1.player.getOffhandItem();
      Int2ObjectArrayMap var38 = new Int2ObjectArrayMap();
      ItemStack var58;
      if (var18.isEmpty()) {
         var58 = ItemStack.EMPTY;
      } else {
         var58 = var18;
      }

      HashedStack var59 = HashedStack.create(var58, var16);
      var38.put(var2, var59);
      HashedStack var61 = HashedStack.create(var17, var16);
      var38.put(45, var61);
      ClientPacketListener var10000 = var1.player.connection;
      short var70 = (short)var2;
      ClickType var11 = ClickType.SWAP;
      HashedStack var13 = HashedStack.EMPTY;
      ServerboundContainerClickPacket var54 = new ServerboundContainerClickPacket(var14, var15, var70, (byte)40, var11, var38, var13);
      var10000.send(var54);
      Inventory var48 = var1.player.getInventory();
      ItemStack var67;
      if (var18.isEmpty()) {
         var67 = ItemStack.EMPTY;
      } else {
         var67 = var18.copy();
      }

      var48.setItem(var3, var67);
      Inventory var71 = var1.player.getInventory();
      ItemStack var65 = var17.copy();
      var71.setItem(40, var65);
   }

   private void d(Minecraft var1) {
      ClientPacketListener var10000 = var1.player.connection;
      int var9 = var1.player.inventoryMenu.containerId;
      ServerboundContainerClosePacket var3 = new ServerboundContainerClosePacket(var9);
      var10000.send(var3);
   }

   private void e(Minecraft var1) {
      if (this.stage != SilentTotemState.IDLE) {
         this.d(var1);
      }

      MoveFix.setForced(false);
      this.stage = SilentTotemState.IDLE;
   }

   private boolean f(Minecraft var1) {
      return var1.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
   }

   private int g(Minecraft var1) {
      Inventory var4 = var1.player.getInventory();

      for (int var5 = 9; var5 < 36; var5++) {
         if (var4.getItem(var5).is(Items.TOTEM_OF_UNDYING)) {
            return var5;
         }
      }

      for (int var26 = 0; var26 < 9; var26++) {
         if (var4.getItem(var26).is(Items.TOTEM_OF_UNDYING)) {
            return var26;
         }
      }

      return -1;
   }

   private int a(String var1, String var2) {
      int var7 = this.getSetting(var1, 0);
      int var8 = this.getSetting(var2, 0);
      return var7 >= var8 ? Math.max(0, var7) : var7 + c.nextInt(var8 - var7 + 1);
   }

   private static long a() {
      return System.currentTimeMillis();
   }

   static {
      Random var0 = new Random();
      c = var0;
   }
}
