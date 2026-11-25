package need.clarity.modules.utility;

import java.util.Random;
import need.clarity.mixin.KeyMappingAccessor;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class RightClicker extends ModuleBase {
   private final Random a;
   private long b;
   private long c;
   private long d;
   private boolean e;

   public RightClicker() {
      super("Right Clicker", "utility");
      Random var9 = new Random();
      this.a = var9;
      this.b = 0L;
      this.c = 0L;
      this.d = 0L;
      this.e = false;
   }

   @Override
   public void onTick() {
      Minecraft var6 = Minecraft.getInstance();
      if (var6.player != null && var6.level != null) {
         if (!var6.options.keyUse.isDown()) {
            this.e = false;
            this.c = 0L;
            this.b = 0L;
         } else if (!this.b(var6)) {
            this.e = false;
            this.c = 0L;
            this.b = 0L;
         } else {
            long var8 = System.nanoTime();
            if (!this.e) {
               this.e = true;
               this.b = var8;
               this.c = 0L;
               this.d = this.a();
            } else {
               long var10 = var8 - this.b;
               this.b = var8;
               if (var10 > 200000000L) {
                  var10 = 50000000L;
               }

               long var67 = this.c + var10;

               for (this.c = var67; this.c >= this.d; this.d = this.a()) {
                  this.a(var6);
                  long var72 = this.c - this.d;
                  this.c = var72;
               }
            }
         }
      }
   }

   private void a(Minecraft var1) {
      KeyMappingAccessor var5 = (KeyMappingAccessor)var1.options.keyUse;
      var5.setClickCount(var5.getClickCount() + 1);
   }

   private boolean b(Minecraft var1) {
      boolean var10000 = this.getSetting("All", false);
      boolean var6 = this.getSetting("Blocks", true);
      boolean var7 = this.getSetting("Experience Bottles", true);
      if (var10000) {
         return true;
      } else {
         ItemStack var8 = var1.player.getMainHandItem();
         if (var8.isEmpty()) {
            return false;
         } else {
            return var6 && var8.getItem() instanceof BlockItem ? true : var7 && var8.is(Items.EXPERIENCE_BOTTLE);
         }
      }
   }

   private long a() {
      int var5 = this.getSetting("CPS Low", 15);
      int var6 = this.getSetting("CPS High", 18);
      if (var5 <= 0) {
         var5 = 1;
      }

      if (var6 <= 0) {
         var6 = 1;
      }

      if (var6 < var5) {
         var6 = var5;
      }

      int var32;
      if (var6 > var5) {
         var32 = this.a.nextInt(var6 - var5 + 1);
      } else {
         var32 = 0;
      }

      int var10000 = var5 + var32;
      long var23 = 1000000000L;
      long var41 = var10000;
      return var23 / var41;
   }
}
