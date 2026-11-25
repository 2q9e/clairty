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

   public void onAttack(EventStartAttack var1) {
      if (minecraft.player != null && minecraft.level != null) {
         if (minecraft.screen == null) {
            if (this.shouldStartForAttack(var1)) {
               if (SprintResetContext.sprintReset == null || !SprintResetContext.sprintReset.getSetting("Only Sword", false) || this.hasSwordInMainHand()) {
                  if (minecraft.hitResult != null) {
                     HitResult var6 = minecraft.hitResult;
                     if (var6 instanceof EntityHitResult) {
                        if (((EntityHitResult)var6).getEntity() instanceof LivingEntity var45) {
                           if (this.isLivingTarget(var45)) {
                              this.attackTick = minecraft.player.tickCount;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void onMovement(MovementEvent var1) {
      if (minecraft.player != null && minecraft.level != null) {
         if (minecraft.screen == null) {
            if (!minecraft.player.isDeadOrDying()) {
               if (this.attackTick != -1) {
                  this.applyTap(var1);
               }
            }
         }
      }
   }

   protected boolean shouldStartForAttack(EventStartAttack var1) {
      return true;
   }

   protected abstract void applyTap(MovementEvent var1);

   protected boolean isLivingTarget(LivingEntity var1) {
      if (var1 == null) {
         return false;
      } else {
         boolean var10;
         if (var1.isAlive() && !var1.isRemoved() && !var1.isDeadOrDying()) {
            var10 = true;
         } else {
            var10 = false;
         }

         return var10;
      }
   }

   private boolean hasSwordInMainHand() {
      if (minecraft.player == null) {
         return false;
      } else {
         ItemStack var3 = minecraft.player.getMainHandItem();
         if (var3.isEmpty()) {
            return false;
         } else {
            return var3.getItem() instanceof TridentItem ? true : var3.is(ItemTags.SWORDS);
         }
      }
   }
}
