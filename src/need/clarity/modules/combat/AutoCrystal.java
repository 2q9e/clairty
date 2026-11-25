package need.clarity.modules.combat;

import java.lang.reflect.Field;
import java.util.Random;
import need.clarity.mixin.KeyMappingAccessor;
import need.clarity.modules.ModuleBase;
import need.clarity.util.InventoryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class AutoCrystal extends ModuleBase {
   private AutoCrystalPhase phase;
   private long switchReadyAtMs;
   private long nextPlaceAtMs;
   private long nextBreakAtMs;
   private long pendingRestoreAtMs;
   private int originalSelectedSlot = -1;
   private int lastCrystalId = -1;
   private final Random random;
   private static final Field USE_DELAY_FIELD = findUseDelayField();

   private static Field findUseDelayField() {
      try {
         Field var2 = Minecraft.class.getDeclaredField("rightClickDelay");
         var2.setAccessible(true);
         return var2;
      } catch (NoSuchFieldException var6) {
         return null;
      }
   }

   public AutoCrystal() {
      super("Auto Crystal", "Combat");
      this.phase = AutoCrystalPhase.IDLE;
      this.switchReadyAtMs = 0L;
      this.nextPlaceAtMs = 0L;
      this.nextBreakAtMs = 0L;
      this.pendingRestoreAtMs = 0L;
      this.originalSelectedSlot = -1;
      this.lastCrystalId = -1;
      this.random = new Random();
   }

   @Override
   public void onDisable() {
      AimAssist.clearSilentRotation();
      this.pendingRestoreAtMs = 0L;
      this.restoreOriginalSlot(Minecraft.getInstance());
      this.resetInteractionCycle();
   }

   @Override
   public void onTick() {
      Minecraft var5 = Minecraft.getInstance();
      if (this.isEnabled()) {
         if (var5.player != null && var5.level != null && var5.gameMode != null) {
            if (var5.screen == null) {
               if (!var5.player.isUsingItem()) {
                  long var6 = System.currentTimeMillis();
                  if (this.pendingRestoreAtMs > 0L && var6 >= this.pendingRestoreAtMs) {
                     this.restoreOriginalSlot(var5);
                     this.pendingRestoreAtMs = 0L;
                  }

                  boolean useKeyDown = var5.options.keyUse.isDown();
                  if (!useKeyDown && this.phase != AutoCrystalPhase.IDLE) {
                     AimAssist.clearSilentRotation();
                     this.finishInteractionCycle(var5, var6);
                     this.resetInteractionCycle();
                  } else if (useKeyDown) {
                     switch (this.phase) {
                        case IDLE -> this.handleIdleCrystalInteraction(var5, var6);
                        case SWITCH_CRYSTAL -> this.switchToCrystalWhenReady(var5, var6);
                        case NORMAL -> this.handleCrystalInteraction(var5, var6);
                     }
                  }
               }
            }
         }
      }
   }

   private void handleIdleCrystalInteraction(Minecraft minecraft, long now) {
      if (this.canStartCrystalAction(minecraft)) {
         if (this.isAllowedWithCurrentItem(minecraft)) {
            this.beginCrystalSwitch(minecraft, now);
         }
      }
   }

   private boolean canStartCrystalAction(Minecraft minecraft) {
      HitResult hitResult = minecraft.hitResult;
      if (hitResult instanceof EntityHitResult && ((EntityHitResult)hitResult).getEntity() instanceof EndCrystal) {
         return this.hasEndCrystalInHotbar(minecraft);
      } else {
         HitResult blockHit = minecraft.hitResult;
         if (blockHit instanceof BlockHitResult) {
            BlockPos blockPos = ((BlockHitResult)blockHit).getBlockPos();
            BlockState blockState = minecraft.level.getBlockState(blockPos);
            if (blockState.isAir()) {
               return false;
            } else {
               return !blockState.is(Blocks.OBSIDIAN) && !blockState.is(Blocks.BEDROCK) ? false : this.hasEndCrystalInHotbar(minecraft);
            }
         } else {
            return false;
         }
      }
   }

   private void beginCrystalSwitch(Minecraft minecraft, long now) {
      HitResult hitResult = minecraft.hitResult;
      if (hitResult instanceof EntityHitResult && ((EntityHitResult)hitResult).getEntity() instanceof EndCrystal) {
         this.switchReadyAtMs = now + this.getSwitchDelay();
         this.phase = AutoCrystalPhase.SWITCH_CRYSTAL;
      } else if (minecraft.hitResult instanceof BlockHitResult blockHit) {
         BlockPos blockPos = blockHit.getBlockPos();
         BlockState blockState = minecraft.level.getBlockState(blockPos);
         if (blockState.is(Blocks.OBSIDIAN) || blockState.is(Blocks.BEDROCK)) {
            this.switchReadyAtMs = now + this.getSwitchDelay();
            this.phase = AutoCrystalPhase.SWITCH_CRYSTAL;
         }
      }
   }

   private void switchToCrystalWhenReady(Minecraft minecraft, long now) {
      if (now >= this.switchReadyAtMs) {
         int crystalSlot = this.findHotbarItem(minecraft, Items.END_CRYSTAL);
         if (crystalSlot == -1) {
            this.resetInteractionCycle();
         } else {
            this.selectHotbarSlot(minecraft, crystalSlot);
            this.nextPlaceAtMs = 0L;
            this.nextBreakAtMs = now + this.getBreakDelay();
            this.phase = AutoCrystalPhase.NORMAL;
         }
      }
   }

   private void handleCrystalInteraction(Minecraft minecraft, long now) {
      if (!minecraft.player.getMainHandItem().is(Items.END_CRYSTAL)) {
         int crystalSlot = this.findHotbarItem(minecraft, Items.END_CRYSTAL);
         if (crystalSlot == -1) {
            this.resetInteractionCycle();
         } else {
            this.selectHotbarSlot(minecraft, crystalSlot);
         }
      } else {
         HitResult hitResult = minecraft.hitResult;
         if (hitResult instanceof BlockHitResult blockHit) {
            BlockPos blockPos = blockHit.getBlockPos();
            BlockState blockState = minecraft.level.getBlockState(blockPos);
            boolean var31;
            if (!blockState.is(Blocks.OBSIDIAN) && !blockState.is(Blocks.BEDROCK)) {
               var31 = false;
            } else {
               var31 = true;
            }

            if (var31 && now >= this.nextPlaceAtMs) {
               if (this.lastCrystalId != -1) {
                  if (this.isCrystalAlive(minecraft, this.lastCrystalId)) {
                     return;
                  }

                  this.lastCrystalId = -1;
               }

               if (!this.hasCrystalOnBase(minecraft, blockPos)) {
                  this.simulateUseClick(minecraft);
                  this.nextPlaceAtMs = now + this.getPlaceDelay();
               }
            }
         }

         if (hitResult instanceof EntityHitResult
            && ((EntityHitResult)hitResult).getEntity() instanceof EndCrystal crystal
            && !crystal.isRemoved()
            && crystal.isAlive()
            && now >= this.nextBreakAtMs) {
            this.attackCurrentTarget(minecraft);
            this.lastCrystalId = crystal.getId();
            this.nextBreakAtMs = now + this.getBreakDelay();
         }
      }
   }

   public void beginExternalCrystalCycle(int originalSlot) {
      if (this.isEnabled()) {
         if (this.phase == AutoCrystalPhase.IDLE) {
            long now = System.currentTimeMillis();
            this.originalSelectedSlot = originalSlot;
            this.lastCrystalId = -1;
            this.nextPlaceAtMs = 0L;
            this.nextBreakAtMs = now + this.getBreakDelay();
            this.phase = AutoCrystalPhase.NORMAL;
         }
      }
   }

   private void resetInteractionCycle() {
      this.phase = AutoCrystalPhase.IDLE;
      this.switchReadyAtMs = 0L;
      this.lastCrystalId = -1;
      this.nextPlaceAtMs = 0L;
      this.nextBreakAtMs = 0L;
   }

   private void finishInteractionCycle(Minecraft minecraft, long now) {
      if (this.originalSelectedSlot >= 0 && minecraft.player != null) {
         if (!this.getSetting("Swap Back", true)) {
            this.originalSelectedSlot = -1;
         } else {
            long swapBackDelay = this.getSwapBackDelay();
            if (swapBackDelay <= 0L) {
               this.restoreOriginalSlot(minecraft);
            } else {
               this.pendingRestoreAtMs = now + swapBackDelay;
            }
         }
      }
   }

   private void restoreOriginalSlot(Minecraft minecraft) {
      if (this.originalSelectedSlot >= 0 && minecraft.player != null) {
         setSelectedSlot(minecraft.player.getInventory(), this.originalSelectedSlot);
      }

      this.originalSelectedSlot = -1;
      this.pendingRestoreAtMs = 0L;
   }

   private void simulateUseClick(Minecraft minecraft) {
      ((KeyMappingAccessor)minecraft.options.keyUse).setClickCount(((KeyMappingAccessor)minecraft.options.keyUse).getClickCount() + 1);
   }

   private void attackCurrentTarget(Minecraft minecraft) {
      if (minecraft.hitResult instanceof EntityHitResult entityHit) {
         MultiPlayerGameMode gameMode = minecraft.gameMode;
         LocalPlayer player = minecraft.player;
         Entity target = entityHit.getEntity();
         gameMode.attack(player, target);
         player.swing(InteractionHand.MAIN_HAND);
      }
   }

   private EndCrystal findCrystalOnBase(Minecraft minecraft, BlockPos basePosition) {
      for (Entity entity : minecraft.level.entitiesForRendering()) {
         if (entity instanceof EndCrystal crystal && !crystal.isRemoved() && BlockPos.containing(crystal.position()).below().equals(basePosition)) {
            return crystal;
         }
      }

      return null;
   }

   private boolean hasCrystalOnBase(Minecraft minecraft, BlockPos basePosition) {
      return this.findCrystalOnBase(minecraft, basePosition) != null;
   }

   private boolean isCrystalAlive(Minecraft minecraft, int entityId) {
      for (Entity entity : minecraft.level.entitiesForRendering()) {
         if (entity.getId() == entityId && entity instanceof EndCrystal crystal) {
            return !crystal.isRemoved() && crystal.isAlive();
         }
      }

      return false;
   }

   private boolean isAllowedWithCurrentItem(Minecraft minecraft) {
      boolean allowCrystal = this.getSetting("Work with Crystal", true);
      boolean allowSword = this.getSetting("Work with Sword", true);
      boolean allowTotem = this.getSetting("Work with Totem", true);
      boolean allowFist = this.getSetting("Work with Fist", true);
      if (!allowCrystal && !allowSword && !allowTotem && !allowFist) {
         return true;
      } else {
         ItemStack heldStack = minecraft.player.getMainHandItem();
         if (allowCrystal && heldStack.is(Items.END_CRYSTAL)) {
            return true;
         } else if (allowSword && heldStack.is(ItemTags.SWORDS)) {
            return true;
         } else {
            return allowTotem && heldStack.is(Items.TOTEM_OF_UNDYING) || allowFist && heldStack.isEmpty();
         }
      }
   }

   private boolean hasEndCrystalInHotbar(Minecraft minecraft) {
      return this.findHotbarItem(minecraft, Items.END_CRYSTAL) != -1;
   }

   private int findHotbarItem(Minecraft minecraft, Item item) {
      for (int slot = 0; slot < 9; slot++) {
         if (minecraft.player.getInventory().getItem(slot).is(item)) {
            return slot;
         }
      }

      return -1;
   }

   private void selectHotbarSlot(Minecraft minecraft, int slot) {
      if (this.originalSelectedSlot == -1) {
         this.originalSelectedSlot = getSelectedSlot(minecraft.player.getInventory());
      }

      setSelectedSlot(minecraft.player.getInventory(), slot);
   }

   private static int getSelectedSlot(Inventory inventory) {
      return InventoryHelper.getSelected(inventory);
   }

   private static void setSelectedSlot(Inventory inventory, int slot) {
      InventoryHelper.setSelected(inventory, slot);
   }

   private long getSwitchDelay() {
      return this.randomizedDelay("Switch Delay", 1L, 50L);
   }

   private long getPlaceDelay() {
      return this.randomizedDelay("Place Delay", 50L, 100L);
   }

   private long getBreakDelay() {
      return this.randomizedDelay("Break Delay", 50L, 100L);
   }

   private long getSwapBackDelay() {
      return this.randomizedDelay("Swap Back Delay", 50L, 100L);
   }

   private long randomizedDelay(String settingName, long defaultMinimum, long defaultMaximum) {
      long minimum = toLong(this.getSetting(settingName + "_lo", defaultMinimum));
      long maximum = toLong(this.getSetting(settingName + "_hi", defaultMaximum));
      if (maximum < minimum) {
         maximum = minimum;
      }

      return minimum == maximum ? minimum : minimum + (long)(this.random.nextDouble() * (maximum - minimum + 1L));
   }

   private static long toLong(Object value) {
      if (value == null) {
         return 0L;
      } else if (value instanceof Number number) {
         return number.longValue();
      } else {
         try {
            return Long.parseLong(value.toString());
         } catch (NumberFormatException ignored) {
            return 0L;
         }
      }
   }
}
