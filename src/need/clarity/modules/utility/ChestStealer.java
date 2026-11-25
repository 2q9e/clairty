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
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import need.clarity.util.OpaqueControlFlow;

public class ChestStealer extends ModuleBase {
   private static ChestStealer a;
   private ChestStealerState state = ChestStealerState.IDLE;
   private long c = 0L;
   private boolean d = false;
   private AbstractContainerMenu e = null;
   private final List<Integer> f;
   private int g;
   private long h;
   private boolean i;
   private static final Random j;

   public ChestStealer() {
      super("Chest Stealer", "utility");
      ArrayList var19 = new ArrayList();
      this.f = var19;
      this.g = 0;
      this.h = 0L;
      this.i = false;
      a = this;
      Hooks.bool0("ChestStealer.tryCapture", ChestStealer::a);
   }

   public static boolean a() {
      ChestStealer var4 = a;
      if (var4 == null || !var4.isEnabled()) {
         return false;
      } else if (!"Silent".equals(var4.getSetting("Collection Mode", "Normal"))) {
         return false;
      } else if (var4.state != ChestStealerState.IDLE) {
         return false;
      } else {
         var4.d = true;
         return true;
      }
   }

   @Override
   public void onDisable() {
      this.b();
   }

   @Override
   public void onTick() {
      Minecraft var5 = Minecraft.getInstance();
      if (this.isEnabled()) {
         if (var5.player != null && var5.level != null) {
            if ("Silent".equals(this.getSetting("Collection Mode", "Normal"))) {
               this.b(var5);
            } else {
               this.a(var5);
            }
         }
      }
   }

   private void a(Minecraft var1) {
      if (!(var1.screen instanceof AbstractContainerScreen var6)) {
         this.b();
      } else {
         AbstractContainerMenu var84 = var6.getMenu();
         if (!(var84 instanceof ChestMenu)) {
            this.b();
         } else {
            if (!this.i) {
               this.a(var84, this.c());
               this.i = true;
            }

            this.a(var84);
            if (this.g >= this.f.size()) {
               this.b();
            } else {
               long var8 = System.currentTimeMillis();
               int var10 = this.d();
               if (var8 - this.h >= var10) {
                  do {
                     this.a(var84);
                     if (this.g >= this.f.size()) {
                        this.b();
                        return;
                     }

                     ContainerScreenHelper.shiftClick(var1.gameMode, var84.containerId, this.f.get(this.g), var1.player);
                     int var62 = this.g + 1;
                     this.g = var62;
                  } while (var10 == 0 && this.g < this.f.size());

                  this.h = var8;
               }
            }
         }
      }
   }

   private void b(Minecraft var1) {
      switch (OpaqueControlFlow.transformSwitchKey(this.state.ordinal() ^ 1834817940)) {
         case 65277133:
            this.d(var1);
            break;
         case 65277135:
            this.e(var1);
            break;
         case 65277139:
            this.c(var1);
      }

      boolean var18;
      if (this.getSetting("Bypass", true) && this.state != ChestStealerState.IDLE) {
         var18 = true;
      } else {
         var18 = false;
      }

      MoveFix.setForced(var18);
   }

   private void c(Minecraft var1) {
      if (this.d) {
         AbstractContainerMenu var6 = var1.player.containerMenu;
         if (!(var6 instanceof ChestMenu)) {
            this.d = false;
         } else {
            this.e = var6;
            this.a(var6, this.c());
            this.d = false;
            if (this.f.isEmpty()) {
               this.f(var1);
               this.b();
            } else {
               this.c = e() + this.d();
               this.state = ChestStealerState.COLLECTING;
            }
         }
      }
   }

   private void d(Minecraft var1) {
      if (var1.player.containerMenu == var1.player.inventoryMenu) {
         this.b();
      } else if (e() >= this.c) {
         int var6 = this.d();
         int var7 = var1.player.containerMenu.containerId;

         do {
            this.a(this.e);
            if (this.g >= this.f.size()) {
               this.c = e() + var6;
               this.state = ChestStealerState.WAIT_CLOSE;
               return;
            }

            ContainerScreenHelper.shiftClick(var1.gameMode, var7, this.f.get(this.g), var1.player);
            int var39 = this.g + 1;
            this.g = var39;
         } while (var6 == 0);

         this.c = e() + var6;
      }
   }

   private void e(Minecraft var1) {
      if (var1.player.containerMenu == var1.player.inventoryMenu) {
         this.b();
      } else if (e() >= this.c) {
         this.f(var1);
         this.b();
      }
   }

   private void a(AbstractContainerMenu var1, Set<Item> var2) {
      this.f.clear();
      this.g = 0;
      boolean var38;
      if ("Whitelist".equals(this.getSetting("Item Mode", "All")) && !var2.isEmpty()) {
         var38 = true;
      } else {
         var38 = false;
      }

      boolean var7 = var38;
      int var8 = var1.slots.size() - 36;

      for (int var9 = 0; var9 < var8; var9++) {
         ItemStack var10 = var1.getSlot(var9).getItem();
         if (!var10.isEmpty() && (!var7 || var2.contains(var10.getItem()))) {
            this.f.add(var9);
         }
      }

      if ("Random".equals(this.getSetting("Slot Order", "Normal"))) {
         Collections.shuffle(this.f, j);
      }
   }

   private void a(AbstractContainerMenu var1) {
      if (var1 != null) {
         while (this.g < this.f.size()) {
            int var5 = this.f.get(this.g);
            if (var5 < var1.slots.size() && !var1.getSlot(var5).getItem().isEmpty()) {
               break;
            }

            int var28 = this.g + 1;
            this.g = var28;
         }
      }
   }

   private void f(Minecraft var1) {
      if (var1.player != null && this.e != null) {
         ClientPacketListener var10000 = var1.player.connection;
         int var17 = this.e.containerId;
         ServerboundContainerClosePacket var3 = new ServerboundContainerClosePacket(var17);
         var10000.send(var3);
         var1.player.containerMenu = var1.player.inventoryMenu;
      }
   }

   private void b() {
      MoveFix.setForced(false);
      this.state = ChestStealerState.IDLE;
      this.c = 0L;
      this.d = false;
      this.e = null;
      this.f.clear();
      this.g = 0;
      this.i = false;
      this.h = 0L;
   }

   private Set<Item> c() {
      if (!"Whitelist".equals(this.getSetting("Item Mode", "All"))) {
         return Collections.emptySet();
      } else {
         try {
            JsonObject var5 = ClarityConfig.getCurrent().getAsJsonObject("Chest Stealer");
            if (var5 == null) {
               return Collections.emptySet();
            } else {
               JsonObject var6 = var5.getAsJsonObject("values");
               if (var6 == null) {
                  return Collections.emptySet();
               } else {
                  JsonElement var7 = var6.get("Items");
                  if (var7 != null && var7.isJsonArray()) {
                     JsonArray var8 = var7.getAsJsonArray();
                     if (var8.size() == 0) {
                        return Collections.emptySet();
                     } else {
                        HashSet var35 = new HashSet();
                        HashSet var9 = var35;

                        for (JsonElement var11 : var8) {
                           if (var11.isJsonPrimitive()) {
                              try {
                                 String var12 = var11.getAsString();
                                 if (!var12.contains(":")) {
                                    var12 = "minecraft:" + var12;
                                 }

                                 Item var13 = (Item)BuiltInRegistries.ITEM.getValue(Identifier.parse(var12));
                                 if (var13 != Items.AIR) {
                                    var9.add(var13);
                                 }
                              } catch (Exception var61) {
                              }
                           }
                        }

                        return var9;
                     }
                  } else {
                     return Collections.emptySet();
                  }
               }
            }
         } catch (Exception var62) {
            return Collections.emptySet();
         }
      }
   }

   private int d() {
      int var5 = this.getSetting("Item Delay_lo", 50);
      int var6 = this.getSetting("Item Delay_hi", 100);
      return var5 >= var6 ? Math.max(0, var5) : var5 + j.nextInt(var6 - var5 + 1);
   }

   private static long e() {
      return System.currentTimeMillis();
   }

   static {
      Random var0 = new Random();
      j = var0;
   }
}
