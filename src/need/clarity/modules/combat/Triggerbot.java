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
      if (this.minecraft.player != null && this.minecraft.level != null) {
         if (!this.getSetting("Not in GUI", true) || this.minecraft.screen == null) {
            if (!this.getSetting("Not While Using", true) || !this.minecraft.player.isUsingItem()) {
               HitResult var6 = this.minecraft.hitResult;
               if (var6 != null && var6.getType() == Type.ENTITY) {
                  if (((EntityHitResult)var6).getEntity() instanceof LivingEntity var8) {
                     if (var8 != this.minecraft.player && var8.isAlive()) {
                        if (!AimAssist.isRotationControlActive()) {
                           AimAssist.setTarget(var8);
                        }

                        if (this.getSetting("Only Weapon", false) && !isValidWeapon(this.minecraft.player.getMainHandItem())) {
                           this.clearPendingAttack();
                        } else if (this.getSetting("Check Shielding", true) && var8.isBlocking()) {
                           this.clearPendingAttack();
                        } else {
                           float var9 = this.getSetting("Cooldown Threshold_lo", 0.9F);
                           float var10000 = this.getSetting("Cooldown Threshold_hi", 1.0F);
                           float var159 = this.random.nextFloat();
                           float var194 = 0.0F;
                           float var209 = var10000 - var9;
                           float var195 = Math.max(var194, var209);
                           float var160 = var159 * var195;
                           var10000 = var9 + var160;
                           float var86 = this.minecraft.player.getAttackStrengthScale(0.0F);
                           float var162 = var10000;
                           if (var86 < var162) {
                              this.clearPendingAttack();
                           } else if (this.getSetting("Prioritize Criticals", true) && !isAttackTimingEligibleForCriticals()) {
                              this.clearPendingAttack();
                           } else {
                              int var12 = this.getSetting("Extra Delay_lo", 0);
                              int var13 = this.getSetting("Extra Delay_hi", 0);
                              long var14 = System.currentTimeMillis();
                              if (!this.attackPending) {
                                 long var142;
                                 if (var13 > var12) {
                                    var142 = (long)(this.random.nextFloat() * (var13 - var12)) + var12;
                                 } else {
                                    var142 = var12;
                                 }

                                 long var172 = var14 + var142;
                                 this.attackAtMs = var172;
                                 this.attackPending = true;
                              }

                              if (var14 >= this.attackAtMs) {
                                 HitResult var212 = this.minecraft.hitResult;
                                 if (var212 != null && var212.getType() == Type.ENTITY) {
                                    Entity var18 = ((EntityHitResult)var212).getEntity();
                                    if (var18 instanceof LivingEntity && var18.isAlive() && var18 != this.minecraft.player) {
                                       attack(var18);
                                    }
                                 }

                                 this.attackPending = false;
                                 this.attackAtMs = -1L;
                              }
                           }
                        }
                     } else {
                        this.clearPendingAttack();
                        if (!AimAssist.isRotationControlActive()) {
                           AimAssist.clearTarget();
                        }
                     }
                  } else {
                     this.clearPendingAttack();
                     if (!AimAssist.isRotationControlActive()) {
                        AimAssist.clearTarget();
                     }
                  }
               } else {
                  this.clearPendingAttack();
                  if (!AimAssist.isRotationControlActive()) {
                     AimAssist.clearTarget();
                  }
               }
            }
         }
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
         boolean var33;
         if (this.minecraft.player.getDeltaMovement().y <= -0.1) {
            var33 = true;
         } else {
            var33 = false;
         }

         return var33;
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
