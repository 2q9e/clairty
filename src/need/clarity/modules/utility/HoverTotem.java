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
   private boolean a = false;
   private long b = -1L;
   private boolean c = false;
   private long d = -1L;
   private int e = -1;
   private final Random f;

   public HoverTotem() {
      super("Hover Totem", "Utility");
      Random var17 = new Random();
      this.f = var17;
   }

   @Override
   public void onDisable() {
      this.a();
   }

   @Override
   public void onTick() {
      Minecraft var4 = Minecraft.getInstance();
      if (var4.player != null && var4.gameMode != null) {
         if (var4.screen instanceof AbstractContainerScreen var5) {
            this.a(var4, var5);
         } else {
            this.a();
         }
      }
   }

   private void a(Minecraft var1, AbstractContainerScreen<?> var2) {
      Slot var9 = ContainerScreenHelper.getHoveredSlot(var2);
      boolean var21;
      if (var9 != null && var9.hasItem() && var9.getItem().is(Items.TOTEM_OF_UNDYING)) {
         var21 = true;
      } else {
         var21 = false;
      }

      if (var21) {
         int var11 = a(var2, var9);
         if (var9.container instanceof Inventory && var9.getContainerSlot() == 40) {
            this.a();
            return;
         }

         if (this.e != -1 && var11 != this.e) {
            this.a();
         }

         long var12 = System.currentTimeMillis();
         if (!var1.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING) && !this.a) {
            this.a = true;
            this.b = var12 + this.b();
            this.e = var11;
         }

         if (this.a && var12 >= this.b) {
            if (!var1.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
               ContainerScreenHelper.swapToOffhand(var1.gameMode, var2.getMenu().containerId, var11, var1.player);
            }

            this.a = false;
            this.b = -1L;
         }

         if (!this.getSetting("Fill Hotbar", false)) {
            this.c = false;
            this.d = -1L;
         } else if ("Empty".equals(this.getSetting("Fill Hotbar Mode", "Slot"))) {
            this.b(var1, var2, var11, var12);
         } else {
            this.a(var1, var2, var11, var12);
         }
      } else {
         this.a();
      }
   }

   private void a(Minecraft var1, AbstractContainerScreen<?> var2, int var3, long var4) {
      if (!var1.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
         this.c = false;
         this.d = -1L;
      } else {
         int var11 = this.getSetting("Slot", 1) - 1;
         if (var1.player.getInventory().getItem(var11).is(Items.TOTEM_OF_UNDYING)) {
            this.c = false;
            this.d = -1L;
         } else {
            if (!this.c) {
               this.c = true;
               this.d = var4 + this.b();
            }

            if (var4 >= this.d) {
               ContainerScreenHelper.swapToHotbar(var1.gameMode, var2.getMenu().containerId, var3, var11, var1.player);
               this.c = false;
               this.d = -1L;
            }
         }
      }
   }

   private void b(Minecraft var1, AbstractContainerScreen<?> var2, int var3, long var4) {
      if (!this.c) {
         this.c = true;
         this.d = var4 + this.b();
      }

      if (var4 >= this.d) {
         ContainerScreenHelper.shiftClick(var1.gameMode, var2.getMenu().containerId, var3, var1.player);
         this.c = false;
         this.d = -1L;
      }
   }

   private static int a(AbstractContainerScreen<?> var0, Slot var1) {
      return var0.getMenu().slots.indexOf(var1);
   }

   private void a() {
      this.a = false;
      this.b = -1L;
      this.c = false;
      this.d = -1L;
      this.e = -1;
   }

   private long b() {
      Object var8 = this.getSetting("Hover Delay", null);
      long var73;
      long var75;
      if (var8 instanceof List var13 && var13.size() >= 2) {
         var73 = a(var13.get(0));
         var75 = a(var13.get(1));
      } else {
         var73 = a(var8);
         var75 = var73;
      }

      if (var75 < var73) {
         var75 = var73;
      }

      long var40;
      if (var73 == var75) {
         var40 = var73;
      } else {
         var40 = var73 + (long)(this.f.nextDouble() * (var75 - var73 + 1L));
      }

      return var40;
   }

   private static long a(Object var0) {
      if (var0 == null) {
         return 0L;
      } else if (var0 instanceof Number) {
         return ((Number)var0).longValue();
      } else {
         try {
            return Long.parseLong(var0.toString());
         } catch (NumberFormatException var14) {
            return 0L;
         }
      }
   }
}
