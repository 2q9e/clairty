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
   private final Minecraft minecraftClient = Minecraft.getInstance();
   private boolean wasBreakingBlock = false;
   private int originalHotbarSlot = -1;
   private long toolSwapAtMillis = -1L;
   private long toolSwapBackAtMillis = -1L;
   private boolean changedHotbarSlot = false;

   public AutoTool() {
      super("Auto Tool", "Utility");
   }

   @Override
   public void onDisable() {
      this.wasBreakingBlock = false;
      this.originalHotbarSlot = -1;
      this.toolSwapAtMillis = -1L;
      this.toolSwapBackAtMillis = -1L;
      this.changedHotbarSlot = false;
   }

   @Override
   public void onTick() {
      if (this.minecraftClient.player == null || this.minecraftClient.level == null || this.minecraftClient.gameMode == null) {
         return;
      }

      boolean isBreakingBlock = this.minecraftClient.screen == null
         && this.minecraftClient.options.keyAttack.isDown()
         && this.minecraftClient.hitResult != null
         && this.minecraftClient.hitResult.getType() == Type.BLOCK;
      long currentTimeMillis = System.currentTimeMillis();

      if (isBreakingBlock && !this.wasBreakingBlock) {
         this.originalHotbarSlot = InventoryHelper.getSelected(this.minecraftClient.player.getInventory());
         this.toolSwapBackAtMillis = -1L;
         this.changedHotbarSlot = false;
         long swapDelayMillis = this.getSetting("Swap Delay", 0).intValue();
         this.toolSwapAtMillis = currentTimeMillis + swapDelayMillis;
      }

      if (isBreakingBlock) {
         if (this.toolSwapAtMillis != -1L && currentTimeMillis >= this.toolSwapAtMillis) {
            this.toolSwapAtMillis = -1L;
            this.selectBestToolForBlock();
         }
      } else if (this.wasBreakingBlock) {
         this.toolSwapAtMillis = -1L;
         if (this.changedHotbarSlot && this.getSetting("Swap Back", false) && this.originalHotbarSlot != -1) {
            int swapBackDelayMillis = this.getSetting("Swap Back Delay", 0);
            this.toolSwapBackAtMillis = currentTimeMillis + swapBackDelayMillis;
         } else {
            this.originalHotbarSlot = -1;
         }

         this.changedHotbarSlot = false;
      }

      if (!isBreakingBlock && this.toolSwapBackAtMillis != -1L && currentTimeMillis >= this.toolSwapBackAtMillis) {
         if (this.originalHotbarSlot != -1) {
            InventoryHelper.setSelected(this.minecraftClient.player.getInventory(), this.originalHotbarSlot);
         }

         this.originalHotbarSlot = -1;
         this.toolSwapBackAtMillis = -1L;
      }

      this.wasBreakingBlock = isBreakingBlock;
   }

   private void selectBestToolForBlock() {
      if (this.minecraftClient.player == null || this.minecraftClient.level == null) {
         return;
      }

      if (this.minecraftClient.hitResult != null && this.minecraftClient.hitResult.getType() == Type.BLOCK) {
         BlockPos targetBlockPosition = ((BlockHitResult)this.minecraftClient.hitResult).getBlockPos();
         ClientLevel level = this.minecraftClient.level;
         BlockState targetBlockState = level.getBlockState(targetBlockPosition);
         boolean onlyPickaxes = this.getSetting("Only Pickaxe", false);
         Inventory inventory = this.minecraftClient.player.getInventory();
         int selectedHotbarSlot = InventoryHelper.getSelected(inventory);
         float bestDestroySpeed = this.toolDestroySpeed(inventory.getItem(selectedHotbarSlot), targetBlockState);
         int bestToolHotbarSlot = -1;

         for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
            if (hotbarSlot != selectedHotbarSlot) {
               ItemStack candidateTool = inventory.getItem(hotbarSlot);
               if (!candidateTool.isEmpty() && (!onlyPickaxes || candidateTool.is(ItemTags.PICKAXES))) {
                  float candidateDestroySpeed = this.toolDestroySpeed(candidateTool, targetBlockState);
                  if (candidateDestroySpeed > bestDestroySpeed) {
                     bestDestroySpeed = candidateDestroySpeed;
                     bestToolHotbarSlot = hotbarSlot;
                  }
               }
            }
         }

         if (bestToolHotbarSlot != -1) {
            InventoryHelper.setSelected(inventory, bestToolHotbarSlot);
            this.changedHotbarSlot = true;
         }
      }
   }

   private float toolDestroySpeed(ItemStack toolStack, BlockState blockState) {
      if (toolStack.isEmpty()) {
         return 1.0F;
      } else {
         float destroySpeed = toolStack.getDestroySpeed(blockState);
         if (destroySpeed > 1.0F && this.minecraftClient.level != null) {
            try {
               int efficiencyLevel = this.minecraftClient
                  .level
                  .registryAccess()
                  .lookupOrThrow(Registries.ENCHANTMENT)
                  .get(Enchantments.EFFICIENCY)
                  .map(enchantment -> EnchantmentHelper.getItemEnchantmentLevel(enchantment, toolStack))
                  .orElse(0);
               if (efficiencyLevel > 0) {
                  destroySpeed += efficiencyLevel * efficiencyLevel + 1;
               }
            } catch (Exception ignored) {
            }
         }

         return destroySpeed;
      }
   }
}
