package need.clarity.modules.combat;

import java.util.Random;
import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.modules.ModuleBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;

public class Triggerbot extends ModuleBase {
   private final Minecraft minecraft = Minecraft.getInstance();
   private final Random random = new Random();
   private boolean attackPending;
   private long attackAtMs;

   public Triggerbot() {
      super("Triggerbot", "Combat");
      this.attackPending = false;
      this.attackAtMs = -1L;
   }

   @Override
   public void onDisable() {
      this.attackPending = false;
      this.attackAtMs = -1L;
      if (!AimAssist.isRotationControlActive()) {
         AimAssist.clearTarget();
      }
   }

   @Override
   public void onTick() {
      if (this.minecraft.player == null || this.minecraft.level == null) {
         return;
      }

      if (this.getSetting("Not in GUI", true) && this.minecraft.screen != null) {
         return;
      }

      if (this.getSetting("Not While Using", true) && this.minecraft.player.isUsingItem()) {
         return;
      }

      HitResult hitResult = this.minecraft.hitResult;
      if (hitResult == null || hitResult.getType() != Type.ENTITY) {
         this.clearPendingAttack();
         if (!AimAssist.isRotationControlActive()) {
            AimAssist.clearTarget();
         }
         return;
      }

      Entity hitEntity = ((EntityHitResult)hitResult).getEntity();
      if (!(hitEntity instanceof LivingEntity target) || target == this.minecraft.player || !target.isAlive()) {
         this.clearPendingAttack();
         if (!AimAssist.isRotationControlActive()) {
            AimAssist.clearTarget();
         }
         return;
      }

      if (!AimAssist.isRotationControlActive()) {
         AimAssist.setTarget(target);
      }

      if (this.getSetting("Only Weapon", false) && !isValidWeapon(this.minecraft.player.getMainHandItem())) {
         this.clearPendingAttack();
         return;
      }

      if (this.getSetting("Check Shielding", true) && target.isBlocking()) {
         this.clearPendingAttack();
         return;
      }

      float minimumCooldownThreshold = this.getSetting("Cooldown Threshold_lo", 0.9F);
      float maximumCooldownThreshold = this.getSetting("Cooldown Threshold_hi", 1.0F);
      float randomizedCooldownThreshold = minimumCooldownThreshold
         + this.random.nextFloat() * Math.max(0.0F, maximumCooldownThreshold - minimumCooldownThreshold);
      float attackStrength = this.minecraft.player.getAttackStrengthScale(0.0F);
      if (attackStrength < randomizedCooldownThreshold) {
         this.clearPendingAttack();
         return;
      }

      if (this.getSetting("Prioritize Criticals", true) && !isAttackTimingEligibleForCriticals()) {
         this.clearPendingAttack();
         return;
      }

      int minimumExtraDelayMs = this.getSetting("Extra Delay_lo", 0);
      int maximumExtraDelayMs = this.getSetting("Extra Delay_hi", 0);
      long currentTimeMs = System.currentTimeMillis();
      if (!this.attackPending) {
         long extraDelayMs = minimumExtraDelayMs;
         if (maximumExtraDelayMs > minimumExtraDelayMs) {
            extraDelayMs = (long)(this.random.nextFloat() * (maximumExtraDelayMs - minimumExtraDelayMs)) + minimumExtraDelayMs;
         }

         this.attackAtMs = currentTimeMs + extraDelayMs;
         this.attackPending = true;
      }

      if (currentTimeMs >= this.attackAtMs) {
         HitResult currentHitResult = this.minecraft.hitResult;
         if (currentHitResult != null && currentHitResult.getType() == Type.ENTITY) {
            Entity currentHitEntity = ((EntityHitResult)currentHitResult).getEntity();
            if (currentHitEntity instanceof LivingEntity livingEntity && livingEntity.isAlive() && livingEntity != this.minecraft.player) {
               this.attack(livingEntity);
            }
         }

         this.attackPending = false;
         this.attackAtMs = -1L;
      }
   }

   private boolean isAttackTimingEligibleForCriticals() {
      if (this.minecraft.player == null) {
         return false;
      } else if (this.minecraft.player.onGround()) {
         return true;
      } else if (this.minecraft.player.isInWater() || this.minecraft.player.isInLava()) {
         return false;
      } else if (this.minecraft.player.isPassenger()) {
         return false;
      } else {
         return this.minecraft.player.getDeltaMovement().y <= -0.1;
      }
   }

   private static boolean isValidWeapon(ItemStack stack) {
      if (stack.isEmpty()) {
         return false;
      } else {
         if (stack.getItem() instanceof TridentItem) {
            return true;
         } else {
            if (stack.is(ItemTags.SWORDS)) {
               return true;
            } else {
               return stack.is(ItemTags.AXES) || stack.is(ItemTags.MACE_ENCHANTABLE);
            }
         }
      }
   }

   private void attack(Entity target) {
      if (this.minecraft.gameMode != null && this.minecraft.player != null) {
         LocalPlayer player = this.minecraft.player;
         EventStartAttack event = new EventStartAttack(player, target);
         PerAttackEvents.fire(event);
         this.minecraft.gameMode.attack(player, target);
         player.swing(InteractionHand.MAIN_HAND);
      }
   }

   private void clearPendingAttack() {
      this.attackPending = false;
      this.attackAtMs = -1L;
   }
}
