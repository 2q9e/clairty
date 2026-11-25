package need.clarity.modules.combat;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Optional;
import java.util.Random;
import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.util.InventoryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

public class HitSwap extends ModuleBase {
   private static final double DEFAULT_DYNAMIC_THRESHOLD = -0.25;

   private HitSwapPhase phase = HitSwapPhase.IDLE;
   private long phaseStartedAtMs;
   private int originalSelectedSlot = -1;
   private int maceSlot = -1;
   private LivingEntity slamTarget;
   private final Random random = new Random();

   public HitSwap() {
      super("Hit Swap", "Combat");
      PerAttackEvents.register(this::onAttackStart);
   }

   @Override
   public void onEnable() {
      resetState(Minecraft.getInstance());
   }

   @Override
   public void onDisable() {
      resetState(Minecraft.getInstance());
   }

   private void resetState(Minecraft minecraft) {
      if (minecraft.player != null && this.originalSelectedSlot >= 0) {
         InventoryHelper.setSelected(minecraft.player.getInventory(), this.originalSelectedSlot);
      }

      this.phase = HitSwapPhase.IDLE;
      this.phaseStartedAtMs = 0L;
      this.originalSelectedSlot = -1;
      this.maceSlot = -1;
      this.slamTarget = null;
   }

   private void onAttackStart(EventStartAttack event) {
      if (!this.isEnabled() || this.phase != HitSwapPhase.IDLE) {
         return;
      }

      Entity target = event.getTarget();
      if (target == null || !this.isTargetAllowed(target) || !(target instanceof LivingEntity livingTarget)) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) {
         return;
      }

      LocalPlayer player = minecraft.player;
      if (this.getSetting("Only Weapon", false) && !isHoldingAttackWeapon(player)) {
         return;
      }

      boolean stunSlam = this.getSetting("Stun Slam", false) && isBlockingWithShield(livingTarget);
      boolean checkShield = !stunSlam && this.getSetting("Check Shield", false);
      if (checkShield && isBlockingWithShield(livingTarget)) {
         return;
      }

      this.originalSelectedSlot = InventoryHelper.getSelected(player.getInventory());
      Inventory inventory = player.getInventory();
      boolean preferDensity = this.shouldPreferDensity(player);
      this.maceSlot = this.findMaceSlot(inventory, preferDensity);
      if (this.maceSlot < 0) {
         return;
      }

      if (stunSlam) {
         int axeSlot = findAxeSlot(inventory);
         if (axeSlot < 0) {
            return;
         }

         this.slamTarget = livingTarget;
         if (axeSlot != this.originalSelectedSlot) {
            InventoryHelper.setSelected(inventory, axeSlot);
         }
         this.enterPhase(HitSwapPhase.SLAM_WAIT_TO_FIRE);
         return;
      }

      InventoryHelper.setSelected(inventory, this.maceSlot);
      int minimumDelay = this.getSetting("Swap Delay_lo", 0);
      int maximumDelay = this.getSetting("Swap Delay_hi", 0);
      if (minimumDelay == 0 && maximumDelay == 0) {
         this.finishSwapOrScheduleRestore();
      } else {
         this.enterPhase(HitSwapPhase.WAIT_SWAP);
      }
   }

   @Override
   public void onTick() {
      if (!this.isEnabled()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player == null) {
         return;
      }

      long now = System.currentTimeMillis();
      int stepDelay = this.getSetting("Step Delay", 50);
      switch (this.phase) {
         case WAIT_SWAP -> {
            int minimumDelay = this.getSetting("Swap Delay_lo", 0);
            int maximumDelay = this.getSetting("Swap Delay_hi", 0);
            if (now - this.phaseStartedAtMs >= this.randomBetween(minimumDelay, maximumDelay)) {
               this.finishSwapOrScheduleRestore();
            }
         }
         case WAIT_RESTORE -> {
            int minimumDelay = this.getSetting("Swap Back Delay_lo", 100);
            int maximumDelay = this.getSetting("Swap Back Delay_hi", 150);
            if (now - this.phaseStartedAtMs >= this.randomBetween(minimumDelay, maximumDelay)) {
               this.restoreOriginalSlot(minecraft);
            }
         }
         case SLAM_WAIT_TO_FIRE -> {
            if (now - this.phaseStartedAtMs >= stepDelay) {
               if (this.maceSlot >= 0) {
                  InventoryHelper.setSelected(minecraft.player.getInventory(), this.maceSlot);
               }

               if (this.slamTarget != null && this.slamTarget.isAlive()) {
                  attack(minecraft, this.slamTarget);
               }

               this.slamTarget = null;
               if (this.getSetting("Swap Back", true) && this.originalSelectedSlot >= 0) {
                  this.enterPhase(HitSwapPhase.SLAM_WAIT_RESTORE);
               } else {
                  this.originalSelectedSlot = -1;
                  this.phase = HitSwapPhase.IDLE;
               }
            }
         }
         case SLAM_WAIT_RESTORE -> {
            int minimumDelay = this.getSetting("Swap Back Delay_lo", 100);
            int maximumDelay = this.getSetting("Swap Back Delay_hi", 150);
            if (now - this.phaseStartedAtMs >= this.randomBetween(minimumDelay, maximumDelay)) {
               this.restoreOriginalSlot(minecraft);
            }
         }
         case IDLE -> {
         }
      }
   }

   private void enterPhase(HitSwapPhase nextPhase) {
      this.phase = nextPhase;
      this.phaseStartedAtMs = System.currentTimeMillis();
   }

   private void finishSwapOrScheduleRestore() {
      if (this.getSetting("Swap Back", true) && this.originalSelectedSlot >= 0) {
         this.enterPhase(HitSwapPhase.WAIT_RESTORE);
      } else {
         this.originalSelectedSlot = -1;
         this.phase = HitSwapPhase.IDLE;
      }
   }

   private void restoreOriginalSlot(Minecraft minecraft) {
      if (this.originalSelectedSlot >= 0 && minecraft.player != null) {
         InventoryHelper.setSelected(minecraft.player.getInventory(), this.originalSelectedSlot);
         this.originalSelectedSlot = -1;
      }

      this.phase = HitSwapPhase.IDLE;
   }

   private static void attack(Minecraft minecraft, LivingEntity target) {
      if (minecraft.player != null) {
         minecraft.gameMode.attack(minecraft.player, target);
         minecraft.player.swing(InteractionHand.MAIN_HAND);
         minecraft.player.resetAttackStrengthTicker();
      }
   }

   private static boolean isBlockingWithShield(LivingEntity target) {
      if (!target.isUsingItem()) {
         return false;
      }

      ItemStack usedItem = target.getUseItem();
      return !usedItem.isEmpty() && usedItem.is(Items.SHIELD) && target.getTicksUsingItem() >= 5;
   }

   private boolean shouldPreferDensity(LocalPlayer player) {
      String mode = this.getSetting("Mode", "Breach");
      if (mode.equals("Density")) {
         return true;
      }

      return mode.equals("Dynamic")
         && player.getDeltaMovement().y < this.getSetting("Dynamic Threshold", DEFAULT_DYNAMIC_THRESHOLD);
   }

   private int findMaceSlot(Inventory inventory, boolean preferDensity) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) {
         return -1;
      }

      if (this.getSetting("Mode", "Breach").equals("Any")) {
         for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && stack.is(Items.MACE)) {
               return slot;
            }
         }
         return -1;
      }

      Registry<Enchantment> enchantments;
      try {
         enchantments = minecraft.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
      } catch (Exception ignored) {
         return -1;
      }

      Holder<Enchantment> desiredEnchantment = getDamageEnchantment(enchantments, preferDensity);
      int firstMaceSlot = -1;
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (!stack.isEmpty() && stack.is(Items.MACE)) {
            if (desiredEnchantment != null && EnchantmentHelper.getItemEnchantmentLevel(desiredEnchantment, stack) > 0) {
               return slot;
            }

            if (firstMaceSlot < 0) {
               firstMaceSlot = slot;
            }
         }
      }

      return firstMaceSlot;
   }

   private static int findAxeSlot(Inventory inventory) {
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = inventory.getItem(slot);
         if (!stack.isEmpty() && stack.is(ItemTags.AXES)) {
            return slot;
         }
      }

      return -1;
   }

   private static Holder<Enchantment> getDamageEnchantment(Registry<Enchantment> enchantments, boolean preferDensity) {
      try {
         Optional<? extends Holder<Enchantment>> enchantment = preferDensity
            ? enchantments.get(Enchantments.DENSITY)
            : enchantments.get(Enchantments.BREACH);
         return enchantment.orElse(null);
      } catch (Exception ignored) {
         return null;
      }
   }

   private static boolean isHoldingAttackWeapon(LocalPlayer player) {
      ItemStack mainHand = player.getMainHandItem();
      return !mainHand.isEmpty()
         && (mainHand.is(ItemTags.SWORDS)
            || mainHand.is(ItemTags.AXES)
            || mainHand.is(ItemTags.MACE_ENCHANTABLE)
            || mainHand.getItem() instanceof TridentItem);
   }

   private boolean isTargetAllowed(Entity target) {
      if (target instanceof Player) {
         return this.isTargetCategoryEnabled("Players");
      }

      if (target instanceof Mob) {
         return this.isTargetCategoryEnabled("Mobs");
      }

      return this.isTargetCategoryEnabled("Entities");
   }

   private boolean isTargetCategoryEnabled(String category) {
      try {
         JsonObject moduleConfig = ClarityConfig.getCurrent().getAsJsonObject("Hit Swap");
         JsonObject values = moduleConfig == null ? null : moduleConfig.getAsJsonObject("values");
         JsonElement targets = values == null ? null : values.get("Targets");
         if (targets == null || !targets.isJsonArray()) {
            return true;
         }

         for (JsonElement target : targets.getAsJsonArray()) {
            if (target.isJsonPrimitive() && target.getAsString().equals(category)) {
               return true;
            }
         }

         return false;
      } catch (Exception ignored) {
         return true;
      }
   }

   private int randomBetween(int minimum, int maximum) {
      return maximum <= minimum ? minimum : minimum + this.random.nextInt(maximum - minimum + 1);
   }
}
