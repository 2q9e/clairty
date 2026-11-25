package need.clarity.modules.visual;

import java.util.List;
import java.util.Random;
import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.PerPacketEvents;
import need.clarity.event.EventPacketReceive;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClaritySounds;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import need.clarity.util.OpaqueControlFlow;

public class HitSounds extends ModuleBase {
   private static final long a = 800000000L;
   private final Random b;
   private volatile long c;

   public HitSounds() {
      super("Hit Sounds", "Visual");
      Random var10 = new Random();
      this.b = var10;
      this.c = 0L;
      PerAttackEvents.register(this::a);
      PerPacketEvents.register(this::a);
   }

   private void a(EventPacketReceive var1) {
      if (this.isEnabled() && this.getSetting("Mute Vanilla Sound", true)) {
         if (System.nanoTime() <= this.c) {
            String var5 = ClaritySounds.soundPath(var1.getPacket());
            if (var5 != null && var5.startsWith("entity.player.attack")) {
               var1.cancel();
            }
         }
      }
   }

   private void a(EventStartAttack var1) {
      if (this.isEnabled()) {
         Entity var9 = var1.getTarget();
         if (var9 != null) {
            if (!this.getSetting("Only Players", false) || var9 instanceof Player) {
               if (!this.getSetting("Only Crit", false) || this.a(var9)) {
                  Minecraft var10 = Minecraft.getInstance();
                  if (var10.player != null) {
                     SoundEvent var150;
                     if (this.getSetting("Random Sound", false)) {
                        List var143 = List.of(
                           SoundEvents.PLAYER_ATTACK_CRIT, SoundEvents.PLAYER_ATTACK_STRONG, SoundEvents.PLAYER_ATTACK_WEAK, SoundEvents.PLAYER_ATTACK_SWEEP
                        );
                        java.util.ArrayList var80 = new java.util.ArrayList(var143);
                        java.util.ArrayList var151 = var80;

                        for (String var153 : ClaritySounds.HIT.keySet()) {
                           var151.add(ClaritySounds.hit(var153));
                        }

                        var150 = (SoundEvent)var151.get(this.b.nextInt(var151.size()));
                     } else {
                        var150 = a(this.getSetting("Sound", "Attack Crit"));
                     }

                     if (var150 != null) {
                        float var11 = this.getSetting("Volume", 1.0F);
                        float var12 = this.getSetting("Pitch", 1.0F);
                        float var13 = this.getSetting("Pitch Random", 0.0F);
                        if (var13 > 0.0F) {
                           var12 += (this.b.nextFloat() - 0.5F) * 2.0F * var13;
                           if (var12 < 0.5F) {
                              var12 = 0.5F;
                           }

                           if (var12 > 2.0F) {
                              var12 = 2.0F;
                           }
                        }

                        this.c = System.nanoTime() + 800000000L;
                        var10.player.playSound(var150, var11, var12);
                        String var14 = this.getSetting("Second Sound", "None");
                        if (var14 != null && !"None".equals(var14)) {
                           SoundEvent var15 = a(var14);
                           if (var15 != null) {
                              var10.player.playSound(var15, var11 * 0.6F, var12);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean a(Entity var1) {
      Minecraft var5 = Minecraft.getInstance();
      if (var5.player == null) {
         return false;
      } else if (!(var1 instanceof LivingEntity)) {
         return false;
      } else {
         boolean var26;
         if (var5.player.fallDistance > 0.0 && !var5.player.onGround() && !var5.player.isInWater() && !var5.player.isPassenger()) {
            var26 = true;
         } else {
            var26 = false;
         }

         return var26;
      }
   }

   public static SoundEvent a(String var0) {
      if (var0 == null) {
         return SoundEvents.PLAYER_ATTACK_CRIT;
      } else {
         SoundEvent var3 = ClaritySounds.hit(var0);
         if (var3 != null) {
            return var3;
         } else {
            byte var5 = -1;
            int var69 = var0.hashCode() ^ 1189091268;
            switch (OpaqueControlFlow.transformSwitchKey(var69)) {
               case 7638302:
                  if (var0.equals("Attack Knockback")) {
                     var5 = 3;
                  }
                  break;
               case 36391589:
                  if (var0.equals("Attack Strong")) {
                     var5 = 0;
                  }
                  break;
               case 73952666:
                  if (var0.equals("Anvil Land")) {
                     var5 = 7;
                  }
                  break;
               case 95572859:
                  if (var0.equals("Attack Crit")) {
                     var5 = 9;
                  }
                  break;
               case 96669078:
                  if (var0.equals("Attack Weak")) {
                     var5 = 1;
                  }
                  break;
               case 134582103:
                  if (var0.equals("Attack Sweep")) {
                     var5 = 2;
                  }
                  break;
               case 137690265:
                  if (var0.equals("Level Up")) {
                     var5 = 5;
                  }
                  break;
               case 143857838:
                  if (var0.equals("Totem Use")) {
                     var5 = 6;
                  }
                  break;
               case 160367904:
                  if (var0.equals("Bell")) {
                     var5 = 8;
                  }
                  break;
               case 185103379:
                  if (var0.equals("Orb Pickup")) {
                     var5 = 4;
                  }
            }

            var69 = var5 ^ 290189903;
            switch (OpaqueControlFlow.transformSwitchKey(var69)) {
               case 25375776:
                  return SoundEvents.ANVIL_LAND;
               case 25375778:
                  return SoundEvents.BELL_BLOCK;
               case 25375780:
                  return SoundEvents.PLAYER_LEVELUP;
               case 25375782:
                  return SoundEvents.TOTEM_USE;
               case 25375794:
                  return SoundEvents.PLAYER_ATTACK_STRONG;
               case 25375800:
                  return SoundEvents.PLAYER_ATTACK_KNOCKBACK;
               case 25375802:
                  return SoundEvents.EXPERIENCE_ORB_PICKUP;
               case 25375804:
                  return SoundEvents.PLAYER_ATTACK_WEAK;
               case 25375806:
                  return SoundEvents.PLAYER_ATTACK_SWEEP;
               default:
                  return SoundEvents.PLAYER_ATTACK_CRIT;
            }
         }
      }
   }
}
