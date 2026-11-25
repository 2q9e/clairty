package need.clarity.modules.combat.sprintreset;

import need.clarity.EventStartAttack;
import need.clarity.api.MovementEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public abstract class SprintResetBehavior {
   protected static final Minecraft minecraft = Minecraft.getInstance();
   protected int attackTick = -1;

   public void onEnable() {
      this.attackTick = -1;
   }

   public void onDisable() {
      this.attackTick = -1;
   }

   public void onAttack(EventStartAttack attackEvent) {
      if (minecraft.player != null && minecraft.level != null) {
         if (minecraft.screen == null) {
            if (this.shouldStartForAttack(attackEvent)) {
               if (SprintResetContext.sprintReset == null || !SprintResetContext.sprintReset.getSetting("Only Sword", false) || this.hasSwordInMainHand()) {
                  if (minecraft.hitResult != null) {
                     HitResult hitResult = minecraft.hitResult;
                     if (hitResult instanceof EntityHitResult entityHitResult
                        && entityHitResult.getEntity() instanceof LivingEntity target
                        && this.isLivingTarget(target)) {
                        this.attackTick = minecraft.player.tickCount;
                     }
                  }
               }
            }
         }
      }
   }

   public void onMovement(MovementEvent movementEvent) {
      if (minecraft.player != null && minecraft.level != null) {
         if (minecraft.screen == null) {
            if (!minecraft.player.isDeadOrDying()) {
               if (this.attackTick != -1) {
                  this.applyTap(movementEvent);
               }
            }
         }
      }
   }

   protected boolean shouldStartForAttack(EventStartAttack attackEvent) {
      return true;
   }

   protected abstract void applyTap(MovementEvent movementEvent);

   protected boolean isLivingTarget(LivingEntity target) {
      return target != null && target.isAlive() && !target.isRemoved() && !target.isDeadOrDying();
   }

   private boolean hasSwordInMainHand() {
      if (minecraft.player == null) {
         return false;
      } else {
         ItemStack mainHandStack = minecraft.player.getMainHandItem();
         if (mainHandStack.isEmpty()) {
            return false;
         } else {
            return mainHandStack.getItem() instanceof TridentItem || mainHandStack.is(ItemTags.SWORDS);
         }
      }
   }
}
