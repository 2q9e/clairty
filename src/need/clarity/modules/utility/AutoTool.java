package need.clarity.modules.utility;

import need.clarity.modules.ModuleBase;
import need.clarity.util.InventoryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;

public class AutoTool extends ModuleBase {
   private final Minecraft minecraft = Minecraft.getInstance();
   private boolean wasBreakingBlock = false;
   private int originalSelectedSlot = -1;
   private long swapAtMillis = -1L;
   private long swapBackAtMillis = -1L;
   private boolean changedToolSlot = false;

   public AutoTool() {
      super("Auto Tool", "Utility");
   }

   @Override
   public void onDisable() {
      this.wasBreakingBlock = false;
      this.originalSelectedSlot = -1;
      this.swapAtMillis = -1L;
      this.swapBackAtMillis = -1L;
      this.changedToolSlot = false;
   }

   @Override
   public void onTick() {
      if (this.minecraft.player != null && this.minecraft.level != null && this.minecraft.gameMode != null) {
         boolean var90;
         if (this.minecraft.screen == null && this.minecraft.options.keyAttack.isDown() && this.minecraft.hitResult != null && this.minecraft.hitResult.getType() == Type.BLOCK) {
            var90 = true;
         } else {
            var90 = false;
         }

         long var6 = System.currentTimeMillis();
         if (var90 && !this.wasBreakingBlock) {
            this.originalSelectedSlot = InventoryHelper.getSelected(this.minecraft.player.getInventory());
            this.swapBackAtMillis = -1L;
            this.changedToolSlot = false;
            long var139 = this.getSetting("Swap Delay", 0).intValue();
            long var102 = var6 + var139;
            this.swapAtMillis = var102;
         }

         if (var90) {
            if (this.swapAtMillis != -1L && var6 >= this.swapAtMillis) {
               this.swapAtMillis = -1L;
               this.selectBestToolForBlock();
            }
         } else if (this.wasBreakingBlock) {
            this.swapAtMillis = -1L;
            if (this.changedToolSlot && this.getSetting("Swap Back", false) && this.originalSelectedSlot != -1) {
               int var144 = this.getSetting("Swap Back Delay", 0);
               this.swapBackAtMillis = var6 + var144;
            } else {
               this.originalSelectedSlot = -1;
            }

            this.changedToolSlot = false;
         }

         if (!var90 && this.swapBackAtMillis != -1L && var6 >= this.swapBackAtMillis) {
            if (this.originalSelectedSlot != -1) {
               InventoryHelper.setSelected(this.minecraft.player.getInventory(), this.originalSelectedSlot);
            }

            this.originalSelectedSlot = -1;
            this.swapBackAtMillis = -1L;
         }

         this.wasBreakingBlock = var90;
      }
   }

   private void selectBestToolForBlock() {
      if (this.minecraft.player != null && this.minecraft.level != null) {
         if (this.minecraft.hitResult != null && this.minecraft.hitResult.getType() == Type.BLOCK) {
            BlockPos var10000 = ((BlockHitResult)this.minecraft.hitResult).getBlockPos();
            ClientLevel var33 = this.minecraft.level;
            BlockPos var67 = var10000;
            BlockState var5 = var33.getBlockState(var67);
            boolean var6 = this.getSetting("Only Pickaxe", false);
            Inventory var7 = this.minecraft.player.getInventory();
            int var8 = InventoryHelper.getSelected(var7);
            float var9 = this.toolDestroySpeed(var7.getItem(var8), var5);
            int var10 = -1;

            for (int var11 = 0; var11 < 9; var11++) {
               if (var11 != var8) {
                  ItemStack var12 = var7.getItem(var11);
                  if (!var12.isEmpty() && (!var6 || var12.is(ItemTags.PICKAXES))) {
                     float var13 = this.toolDestroySpeed(var12, var5);
                     if (var13 > var9) {
                        var9 = var13;
                        var10 = var11;
                     }
                  }
               }
            }

            if (var10 != -1) {
               InventoryHelper.setSelected(var7, var10);
               this.changedToolSlot = true;
            }
         }
      }
   }

   private float toolDestroySpeed(ItemStack var1, BlockState var2) {
      if (var1.isEmpty()) {
         return 1.0F;
      } else {
         float var6 = var1.getDestroySpeed(var2);
         if (var6 > 1.0F && this.minecraft.level != null) {
            try {
               int var9 = this.minecraft
                  .level
                  .registryAccess()
                  .lookupOrThrow(Registries.ENCHANTMENT)
                  .get(Enchantments.EFFICIENCY)
                  .map(var1x -> EnchantmentHelper.getItemEnchantmentLevel(var1x, var1))
                  .orElse(0);
               if (var9 > 0) {
                  var6 += var9 * var9 + 1;
               }
            } catch (Exception var10) {
            }
         }

         return var6;
      }
   }
}
