package need.clarity.modules.combat;

import java.lang.reflect.Field;
import java.util.Random;
import need.clarity.mixin.KeyMappingAccessor;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.ModuleRegistry;
import need.clarity.util.InventoryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.phys.Vec3;

public class AutoHitCrystal extends ModuleBase {
   private AutoHitCrystalPhase interactionPhase;
   private long nextActionAtMillis;
   private long nextPlaceAtMillis;
   private long nextBreakAtMillis;
   private boolean waitingForObsidianPlacement;
   private BlockPos targetBlockPos;
   private BlockPos crystalBasePos;
   private int originalHotbarSlot;
   private int lastCrystalEntityId;
   private final Random delayRandomizer;
   private static final Field RIGHT_CLICK_DELAY_FIELD = findRightClickDelayField();

   private static Field findRightClickDelayField() {
      try {
         Field rightClickDelayField = Minecraft.class.getDeclaredField("rightClickDelay");
         rightClickDelayField.setAccessible(true);
         return rightClickDelayField;
      } catch (NoSuchFieldException ignored) {
         return null;
      }
   }

   public AutoHitCrystal() {
      super("Auto Hit Crystal", "Combat");
      this.interactionPhase = AutoHitCrystalPhase.NONE;
      this.nextActionAtMillis = 0L;
      this.nextPlaceAtMillis = 0L;
      this.nextBreakAtMillis = 0L;
      this.waitingForObsidianPlacement = false;
      this.targetBlockPos = null;
      this.crystalBasePos = null;
      this.originalHotbarSlot = -1;
      this.lastCrystalEntityId = -1;
      this.delayRandomizer = new Random();
   }

   @Override
   public void onDisable() {
      this.restoreOriginalSlot(Minecraft.getInstance());
      this.resetInteractionCycle();
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (!this.isEnabled()
         || minecraft.player == null
         || minecraft.level == null
         || minecraft.gameMode == null
         || minecraft.screen != null
         || minecraft.player.isUsingItem()) {
         return;
      }

      long currentTimeMillis = System.currentTimeMillis();
      boolean useKeyDown = minecraft.options.keyUse.isDown();
      if (!useKeyDown && this.interactionPhase != AutoHitCrystalPhase.NONE) {
         this.restoreOriginalSlot(minecraft);
         this.resetInteractionCycle();
      } else if (useKeyDown) {
         int transitionsThisTick = 0;
         AutoHitCrystalPhase previousPhase;
         do {
            previousPhase = this.interactionPhase;
            switch (this.interactionPhase) {
               case NONE -> this.handleIdleInteraction(minecraft, currentTimeMillis);
               case SWITCH_OBSIDIAN -> this.switchToObsidianWhenReady(minecraft, currentTimeMillis);
               case PLACE_OBSIDIAN -> this.placeObsidianWhenReady(minecraft, currentTimeMillis);
               case SWITCH_CRYSTAL -> this.switchToCrystalWhenReady(minecraft, currentTimeMillis);
               case DONE -> this.handleCrystalInteraction(minecraft, currentTimeMillis);
            }
         } while (this.interactionPhase != previousPhase
            && this.interactionPhase != AutoHitCrystalPhase.NONE
            && this.interactionPhase != AutoHitCrystalPhase.DONE
            && currentTimeMillis >= this.nextActionAtMillis
            && ++transitionsThisTick < 10);
      }
   }

   private void handleIdleInteraction(Minecraft minecraft, long now) {
      if (this.isAllowedWithCurrentItem(minecraft)) {
         if (this.canStartInteraction(minecraft)) {
            this.beginInteraction(minecraft, now);
         }
      }
   }

   private boolean canStartInteraction(Minecraft minecraft) {
      HitResult hitResult = minecraft.hitResult;
      if (hitResult instanceof EntityHitResult && ((EntityHitResult)hitResult).getEntity() instanceof EndCrystal) {
         return this.hasEndCrystalInHotbar(minecraft);
      } else if (minecraft.hitResult instanceof BlockHitResult blockHit) {
         BlockPos hitBlockPos = blockHit.getBlockPos();
         BlockState hitBlockState = minecraft.level.getBlockState(hitBlockPos);
         if (hitBlockState.isAir()) {
            return false;
         } else if (hitBlockState.is(Blocks.OBSIDIAN) || hitBlockState.is(Blocks.BEDROCK)) {
            return this.hasEndCrystalInHotbar(minecraft);
         } else if (this.hasObsidianOrBedrockInHotbar(minecraft) && this.hasEndCrystalInHotbar(minecraft)) {
            Direction hitFace = blockHit.getDirection();
            BlockPos placementPos;
            if (hitBlockState.canBeReplaced()) {
               placementPos = hitBlockPos;
            } else {
               placementPos = hitBlockPos.relative(hitFace);
            }

            BlockState placementState = minecraft.level.getBlockState(placementPos);
            return placementState.isAir() || placementState.canBeReplaced();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void beginInteraction(Minecraft minecraft, long now) {
      HitResult hitResult = minecraft.hitResult;
      if (hitResult instanceof EntityHitResult && ((EntityHitResult)hitResult).getEntity() instanceof EndCrystal) {
         this.nextActionAtMillis = now;
         this.interactionPhase = AutoHitCrystalPhase.SWITCH_CRYSTAL;
      } else if (minecraft.hitResult instanceof BlockHitResult blockHit) {
         BlockPos hitBlockPos = blockHit.getBlockPos();
         BlockState hitBlockState = minecraft.level.getBlockState(hitBlockPos);
         if (hitBlockState.is(Blocks.OBSIDIAN) || hitBlockState.is(Blocks.BEDROCK)) {
            this.nextActionAtMillis = now;
            this.interactionPhase = AutoHitCrystalPhase.SWITCH_CRYSTAL;
         } else if (!hitBlockState.isAir()) {
            Direction hitFace = blockHit.getDirection();
            BlockPos placementPos;
            if (hitBlockState.canBeReplaced()) {
               placementPos = hitBlockPos;
            } else {
               placementPos = hitBlockPos.relative(hitFace);
            }

            BlockState placementState = minecraft.level.getBlockState(placementPos);
            if (placementState.isAir() || placementState.canBeReplaced()) {
               this.targetBlockPos = placementPos;
               this.crystalBasePos = placementPos.below();
               this.waitingForObsidianPlacement = false;
               this.nextActionAtMillis = now;
               this.interactionPhase = AutoHitCrystalPhase.SWITCH_OBSIDIAN;
            }
         }
      }
   }

   private void switchToObsidianWhenReady(Minecraft minecraft, long now) {
      if (now >= this.nextActionAtMillis) {
         int blockSlot = this.findHotbarItem(minecraft, Items.OBSIDIAN);
         if (blockSlot == -1) {
            blockSlot = this.findHotbarItem(minecraft, Items.BEDROCK);
         }

         if (blockSlot == -1) {
            this.resetInteractionCycle();
         } else {
            this.selectHotbarSlot(minecraft, blockSlot);
            ((KeyMappingAccessor)minecraft.options.keyUse).setClickCount(0);
            this.setRightClickDelay(minecraft, 4);
            this.waitingForObsidianPlacement = false;
            this.nextActionAtMillis = now + this.getObsidianPlaceDelay();
            this.interactionPhase = AutoHitCrystalPhase.PLACE_OBSIDIAN;
         }
      }
   }

   private void placeObsidianWhenReady(Minecraft minecraft, long now) {
      if (now >= this.nextActionAtMillis) {
         if (this.waitingForObsidianPlacement && this.targetBlockPos != null) {
            BlockState targetState = minecraft.level.getBlockState(this.targetBlockPos);
            if (targetState.is(Blocks.OBSIDIAN) || targetState.is(Blocks.BEDROCK)) {
               this.waitingForObsidianPlacement = false;
               this.nextActionAtMillis = now;
               this.interactionPhase = AutoHitCrystalPhase.SWITCH_CRYSTAL;
            }
         } else {
            if (this.targetBlockPos == null) {
               if (!(minecraft.hitResult instanceof BlockHitResult blockHit)) {
                  this.resetInteractionCycle();
                  return;
               }

               this.targetBlockPos = this.getBlockToReplace(minecraft, blockHit);
               if (this.targetBlockPos == null) {
                  this.resetInteractionCycle();
                  return;
               }

               this.crystalBasePos = this.targetBlockPos.below();
            }

            BlockState targetState = minecraft.level.getBlockState(this.targetBlockPos);
            if (targetState.is(Blocks.OBSIDIAN) || targetState.is(Blocks.BEDROCK)) {
               this.waitingForObsidianPlacement = false;
               this.targetBlockPos = null;
               this.crystalBasePos = null;
               this.nextActionAtMillis = now;
               this.interactionPhase = AutoHitCrystalPhase.SWITCH_CRYSTAL;
            } else if (!targetState.isAir() && !targetState.canBeReplaced()) {
               this.resetInteractionCycle();
            } else {
               Vec3 hitLocation = new Vec3(this.targetBlockPos.getX() + 0.5, this.targetBlockPos.getY(), this.targetBlockPos.getZ() + 0.5);
               BlockHitResult blockHit = new BlockHitResult(hitLocation, Direction.UP, this.crystalBasePos, false);
               MultiPlayerGameMode gameMode = minecraft.gameMode;
               LocalPlayer player = minecraft.player;
               if (gameMode.useItemOn(player, InteractionHand.MAIN_HAND, blockHit).consumesAction()) {
                  player.swing(InteractionHand.MAIN_HAND);
                  this.setRightClickDelay(minecraft, 4);
               }

               this.waitingForObsidianPlacement = true;
            }
         }
      }
   }

   private void switchToCrystalWhenReady(Minecraft minecraft, long now) {
      if (now >= this.nextActionAtMillis) {
         int crystalSlot = this.findHotbarItem(minecraft, Items.END_CRYSTAL);
         if (crystalSlot == -1) {
            this.resetInteractionCycle();
         } else {
            this.selectHotbarSlot(minecraft, crystalSlot);
            this.nextPlaceAtMillis = 0L;
            this.nextBreakAtMillis = now + this.getBreakDelay();
            this.nextActionAtMillis = now;
            this.interactionPhase = AutoHitCrystalPhase.DONE;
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
            if ((blockState.is(Blocks.OBSIDIAN) || blockState.is(Blocks.BEDROCK)) && now >= this.nextPlaceAtMillis) {
               if (this.lastCrystalEntityId != -1) {
                  if (this.isCrystalAlive(minecraft, this.lastCrystalEntityId)) {
                     return;
                  }

                  this.lastCrystalEntityId = -1;
               }

               if (!this.hasCrystalOnBase(minecraft, blockPos)) {
                  this.simulateUseClick(minecraft);
                  this.nextPlaceAtMillis = now + this.getCrystalPlaceDelay();
               }
            }
         }

         if (hitResult instanceof EntityHitResult
            && ((EntityHitResult)hitResult).getEntity() instanceof EndCrystal crystal
            && !crystal.isRemoved()
            && crystal.isAlive()
            && now >= this.nextBreakAtMillis) {
            this.attackCurrentTarget(minecraft);
            this.lastCrystalEntityId = crystal.getId();
            this.nextBreakAtMillis = now + this.getBreakDelay();
            this.finishCrystalAttack();
            this.resetInteractionCycle();
         }
      }
   }

   private void finishCrystalAttack() {
      AutoCrystal autoCrystal = (AutoCrystal)ModuleRegistry.get("Auto Crystal");
      if (autoCrystal != null && autoCrystal.isEnabled()) {
         autoCrystal.beginExternalCrystalCycle(this.originalHotbarSlot);
         this.originalHotbarSlot = -1;
      } else {
         this.restoreOriginalSlot(Minecraft.getInstance());
      }
   }

   private void resetInteractionCycle() {
      this.interactionPhase = AutoHitCrystalPhase.NONE;
      this.nextActionAtMillis = 0L;
      this.nextPlaceAtMillis = 0L;
      this.nextBreakAtMillis = 0L;
      this.waitingForObsidianPlacement = false;
      this.targetBlockPos = null;
      this.crystalBasePos = null;
      this.lastCrystalEntityId = -1;
   }

   private void restoreOriginalSlot(Minecraft minecraft) {
      if (this.originalHotbarSlot >= 0 && minecraft.player != null) {
         setSelectedSlot(minecraft.player.getInventory(), this.originalHotbarSlot);
      }

      this.originalHotbarSlot = -1;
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

   private BlockPos getBlockToReplace(Minecraft minecraft, BlockHitResult blockHit) {
      try {
         BlockPos hitBlockPos = blockHit.getBlockPos();
         BlockState hitBlockState = minecraft.level.getBlockState(hitBlockPos);
         if (hitBlockState.isAir()) {
            return null;
         } else {
            Direction hitFace = blockHit.getDirection();
            if (hitBlockState.canBeReplaced()) {
               return hitBlockPos;
            } else {
               return hitBlockPos.relative(hitFace);
            }
         }
      } catch (Exception ignored) {
         return null;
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

   private void setRightClickDelay(Minecraft minecraft, int delay) {
      if (RIGHT_CLICK_DELAY_FIELD != null) {
         try {
            RIGHT_CLICK_DELAY_FIELD.setInt(minecraft, delay);
         } catch (IllegalAccessException ignored) {
         }
      }
   }

   private boolean isAllowedWithCurrentItem(Minecraft minecraft) {
      boolean allowCrystal = this.getSetting("Work with Crystal", true);
      boolean allowObsidian = this.getSetting("Work with Obsidian", true);
      boolean allowSword = this.getSetting("Work with Sword", true);
      boolean allowTotem = this.getSetting("Work with Totem", true);
      boolean allowFist = this.getSetting("Work with Fist", true);
      if (!allowCrystal && !allowObsidian && !allowSword && !allowTotem && !allowFist) {
         return true;
      } else {
         ItemStack heldStack = minecraft.player.getMainHandItem();
         if (allowCrystal && heldStack.is(Items.END_CRYSTAL)) {
            return true;
         } else if (allowObsidian && heldStack.is(Items.OBSIDIAN)) {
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

   private boolean hasObsidianOrBedrockInHotbar(Minecraft minecraft) {
      return this.findHotbarItem(minecraft, Items.OBSIDIAN) != -1 || this.findHotbarItem(minecraft, Items.BEDROCK) != -1;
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
      if (this.originalHotbarSlot == -1) {
         this.originalHotbarSlot = getSelectedSlot(minecraft.player.getInventory());
      }

      setSelectedSlot(minecraft.player.getInventory(), slot);
   }

   private static int getSelectedSlot(Inventory inventory) {
      return InventoryHelper.getSelected(inventory);
   }

   private static void setSelectedSlot(Inventory inventory, int slot) {
      InventoryHelper.setSelected(inventory, slot);
   }

   private long getObsidianPlaceDelay() {
      return this.randomizedDelay("Place Obsidian Delay", 0L, 25L);
   }

   private long getCrystalPlaceDelay() {
      return this.randomizedDelay("Place Delay", 0L, 25L);
   }

   private long getBreakDelay() {
      return this.randomizedDelay("Break Delay", 0L, 25L);
   }

   private long randomizedDelay(String settingName, long defaultMinimum, long defaultMaximum) {
      long minimum = toLong(this.getSetting(settingName + "_lo", defaultMinimum));
      long maximum = toLong(this.getSetting(settingName + "_hi", defaultMaximum));
      if (maximum < minimum) {
         maximum = minimum;
      }

      return minimum == maximum ? minimum : minimum + (long)(this.delayRandomizer.nextDouble() * (maximum - minimum + 1L));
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
