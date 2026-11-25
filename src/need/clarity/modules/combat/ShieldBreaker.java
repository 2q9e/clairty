package need.clarity.modules.combat;

import java.util.Random;
import java.util.WeakHashMap;
import need.clarity.modules.ModuleBase;
import need.clarity.util.InventoryHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class ShieldBreaker extends ModuleBase {
   private static final WeakHashMap<LivingEntity, Long> recentlyDisabledShields = new WeakHashMap<>();
   private static final long SHIELD_DISABLE_WINDOW_MS = 600L;

   private ShieldBreakerPhase phase = ShieldBreakerPhase.IDLE;
   private long phaseStartedAtMs;
   private int originalSelectedSlot = -1;
   private final Random random = new Random();

   public ShieldBreaker() {
      super("Shield Breaker", "Combat");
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
      if (this.originalSelectedSlot >= 0 && minecraft.player != null) {
         setSelectedSlot(minecraft.player.getInventory(), this.originalSelectedSlot);
      }

      this.phase = ShieldBreakerPhase.IDLE;
      this.phaseStartedAtMs = 0L;
      this.originalSelectedSlot = -1;
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (!this.isEnabled() || minecraft.player == null || minecraft.level == null) {
         return;
      }

      LocalPlayer player = minecraft.player;
      if (this.getSetting("Not in GUI", true) && minecraft.screen != null) {
         return;
      }

      if (this.getSetting("Not While Using", true) && player.isUsingItem()) {
         if (this.phase != ShieldBreakerPhase.IDLE) {
            if (this.originalSelectedSlot >= 0) {
               setSelectedSlot(player.getInventory(), this.originalSelectedSlot);
               this.originalSelectedSlot = -1;
            }
            this.phase = ShieldBreakerPhase.IDLE;
         }
         return;
      }

      String mode = this.getSetting("Mode", "Normal");
      boolean swapBack = this.getSetting("Swap Back", false);
      int attackDelayMin = this.getSetting("Delay_lo", 50);
      int attackDelayMax = this.getSetting("Delay_hi", 75);
      int restoreDelayMin = this.getSetting("Swap Back Delay_lo", 50);
      int restoreDelayMax = this.getSetting("Swap Back Delay_hi", 75);
      long now = System.currentTimeMillis();

      if (this.phase == ShieldBreakerPhase.WAITING_TO_RESTORE) {
         if (now - this.phaseStartedAtMs >= this.randomBetween(restoreDelayMin, restoreDelayMax)) {
            if (this.originalSelectedSlot >= 0) {
               setSelectedSlot(player.getInventory(), this.originalSelectedSlot);
               this.originalSelectedSlot = -1;
            }
            this.phase = ShieldBreakerPhase.IDLE;
         }
         return;
      }

      if (this.phase == ShieldBreakerPhase.WAITING_TO_ATTACK) {
         if (now - this.phaseStartedAtMs < this.randomBetween(attackDelayMin, attackDelayMax)) {
            return;
         }

         LivingEntity target = getCurrentCrosshairLivingTarget(minecraft);
         if (target == null || !isShieldBlockingTarget(target)) {
            if (this.originalSelectedSlot >= 0) {
               setSelectedSlot(player.getInventory(), this.originalSelectedSlot);
               this.originalSelectedSlot = -1;
            }
            this.phase = ShieldBreakerPhase.IDLE;
            return;
         }

         this.performShieldBreakAttack(minecraft, player, target, mode, swapBack);
         return;
      }

      LivingEntity target = getCurrentCrosshairLivingTarget(minecraft);
      if (target == null || !isShieldBlockingTarget(target)) {
         return;
      }

      int axeSlot = findAxeSlot(player.getInventory());
      if (axeSlot < 0) {
         return;
      }

      this.originalSelectedSlot = getSelectedSlot(player.getInventory());
      if (axeSlot == this.originalSelectedSlot) {
         this.originalSelectedSlot = -1;
         this.performShieldBreakAttack(minecraft, player, target, mode, swapBack);
      } else {
         setSelectedSlot(player.getInventory(), axeSlot);
         this.phase = ShieldBreakerPhase.WAITING_TO_ATTACK;
         this.phaseStartedAtMs = now;
      }
   }

   private void performShieldBreakAttack(Minecraft minecraft, LocalPlayer player, LivingEntity target, String mode, boolean swapBack) {
      if (findAxeSlot(player.getInventory()) < 0) {
         if (this.originalSelectedSlot >= 0) {
            setSelectedSlot(player.getInventory(), this.originalSelectedSlot);
            this.originalSelectedSlot = -1;
         }
         this.phase = ShieldBreakerPhase.IDLE;
         return;
      }

      minecraft.gameMode.attack(player, target);
      player.swing(InteractionHand.MAIN_HAND);
      player.resetAttackStrengthTicker();
      if ("Stun".equals(mode)) {
         minecraft.gameMode.attack(player, target);
         player.swing(InteractionHand.MAIN_HAND);
         player.resetAttackStrengthTicker();
      }

      markShieldDisableAttempt(target);
      if (swapBack && this.originalSelectedSlot >= 0) {
         this.phase = ShieldBreakerPhase.WAITING_TO_RESTORE;
         this.phaseStartedAtMs = System.currentTimeMillis();
      } else {
         this.originalSelectedSlot = -1;
         this.phase = ShieldBreakerPhase.IDLE;
      }
   }

   public static boolean isShieldBlockingTarget(LivingEntity target) {
      if (target == null) {
         return false;
      }

      Long disabledAt = recentlyDisabledShields.get(target);
      if (disabledAt != null) {
         if (System.currentTimeMillis() - disabledAt < SHIELD_DISABLE_WINDOW_MS && target.isUsingItem()) {
            return false;
         }
         recentlyDisabledShields.remove(target);
      }

      return target.isBlocking();
   }

   public static void markShieldDisableAttempt(LivingEntity target) {
      recentlyDisabledShields.put(target, System.currentTimeMillis());
   }

   private static LivingEntity getCurrentCrosshairLivingTarget(Minecraft minecraft) {
      Entity target = minecraft.crosshairPickEntity;
      return target instanceof LivingEntity livingTarget ? livingTarget : null;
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

   private static int getSelectedSlot(Inventory inventory) {
      return InventoryHelper.getSelected(inventory);
   }

   private static void setSelectedSlot(Inventory inventory, int slot) {
      InventoryHelper.setSelected(inventory, slot);
   }

   private int randomBetween(int minimum, int maximum) {
      return maximum <= minimum ? minimum : minimum + this.random.nextInt(maximum - minimum + 1);
   }
}
