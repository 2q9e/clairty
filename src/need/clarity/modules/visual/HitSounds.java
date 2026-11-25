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

public class HitSounds extends ModuleBase {
   private static final long VANILLA_MUTE_WINDOW_NANOS = 800000000L;
   private final Random random;
   private volatile long customSoundMuteDeadlineNanos;

   public HitSounds() {
      super("Hit Sounds", "Visual");
      this.random = new Random();
      this.customSoundMuteDeadlineNanos = 0L;
      PerAttackEvents.register(this::onAttack);
      PerPacketEvents.register(this::onPacketReceive);
   }

   private void onPacketReceive(EventPacketReceive event) {
      if (this.isEnabled() && this.getSetting("Mute Vanilla Sound", true)) {
         if (System.nanoTime() <= this.customSoundMuteDeadlineNanos) {
            String soundPath = ClaritySounds.soundPath(event.getPacket());
            if (soundPath != null && soundPath.startsWith("entity.player.attack")) {
               event.cancel();
            }
            }
      }
   }

   private void onAttack(EventStartAttack event) {
      if (this.isEnabled()) {
         Entity target = event.getTarget();
         if (target != null) {
            if (!this.getSetting("Only Players", false) || target instanceof Player) {
               if (!this.getSetting("Only Crit", false) || this.isCriticalHit(target)) {
                  Minecraft minecraft = Minecraft.getInstance();
                  if (minecraft.player != null) {
                     SoundEvent sound;
                     if (this.getSetting("Random Sound", false)) {
                        List<SoundEvent> availableSounds = new java.util.ArrayList<>(List.of(
                           SoundEvents.PLAYER_ATTACK_CRIT, SoundEvents.PLAYER_ATTACK_STRONG, SoundEvents.PLAYER_ATTACK_WEAK, SoundEvents.PLAYER_ATTACK_SWEEP
                        ));

                        for (String hitSoundName : ClaritySounds.HIT.keySet()) {
                           availableSounds.add(ClaritySounds.hit(hitSoundName));
                        }

                        sound = availableSounds.get(this.random.nextInt(availableSounds.size()));
                     } else {
                        sound = getSoundEvent(this.getSetting("Sound", "Attack Crit"));
                     }

                     if (sound != null) {
                        float volume = this.getSetting("Volume", 1.0F);
                        float pitch = this.getSetting("Pitch", 1.0F);
                        float pitchRandomness = this.getSetting("Pitch Random", 0.0F);
                        if (pitchRandomness > 0.0F) {
                           pitch += (this.random.nextFloat() - 0.5F) * 2.0F * pitchRandomness;
                           pitch = Math.max(0.5F, Math.min(2.0F, pitch));
                        }

                        this.customSoundMuteDeadlineNanos = System.nanoTime() + VANILLA_MUTE_WINDOW_NANOS;
                        minecraft.player.playSound(sound, volume, pitch);
                        String secondSoundName = this.getSetting("Second Sound", "None");
                        if (secondSoundName != null && !"None".equals(secondSoundName)) {
                           SoundEvent secondSound = getSoundEvent(secondSoundName);
                           if (secondSound != null) {
                              minecraft.player.playSound(secondSound, volume * 0.6F, pitch);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isCriticalHit(Entity target) {
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft.player != null
         && target instanceof LivingEntity
         && minecraft.player.fallDistance > 0.0F
         && !minecraft.player.onGround()
         && !minecraft.player.isInWater()
         && !minecraft.player.isPassenger();
   }

   public static SoundEvent getSoundEvent(String soundName) {
      if (soundName == null) {
         return SoundEvents.PLAYER_ATTACK_CRIT;
      } else {
         SoundEvent customSound = ClaritySounds.hit(soundName);
         if (customSound != null) {
            return customSound;
         }

         return switch (soundName) {
            case "Attack Strong" -> SoundEvents.PLAYER_ATTACK_STRONG;
            case "Attack Weak" -> SoundEvents.PLAYER_ATTACK_WEAK;
            case "Attack Sweep" -> SoundEvents.PLAYER_ATTACK_SWEEP;
            case "Attack Knockback" -> SoundEvents.PLAYER_ATTACK_KNOCKBACK;
            case "Orb Pickup" -> SoundEvents.EXPERIENCE_ORB_PICKUP;
            case "Level Up" -> SoundEvents.PLAYER_LEVELUP;
            case "Totem Use" -> SoundEvents.TOTEM_USE;
            case "Anvil Land" -> SoundEvents.ANVIL_LAND;
            case "Bell" -> SoundEvents.BELL_BLOCK;
            default -> SoundEvents.PLAYER_ATTACK_CRIT;
         };
      }
   }
}
