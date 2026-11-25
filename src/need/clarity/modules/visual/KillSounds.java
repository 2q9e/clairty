package need.clarity.modules.visual;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import need.clarity.EventStartAttack;
import need.clarity.PerAttackEvents;
import need.clarity.PerPacketEvents;
import need.clarity.event.EventPacketReceive;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClaritySounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class KillSounds extends ModuleBase {
   public static KillSounds instance;
   private static final long RECENT_ATTACK_WINDOW_NANOS = 6000000000L;
   private static final long ATTACK_HISTORY_RETENTION_NANOS = 12000000000L;
   private final Random random;
   private final Map<Integer, Float> lastKnownHealth;
   private final Map<Integer, Long> recentAttackNanos;

   public KillSounds() {
      super("Kill Sounds", "Visual");
      this.random = new Random();
      this.lastKnownHealth = new HashMap<>();
      this.recentAttackNanos = new ConcurrentHashMap<>();
      instance = this;
      PerAttackEvents.register(this::trackAttack);
      PerPacketEvents.register(this::onPacketReceive);
   }

   @Override
   public void onDisable() {
      this.lastKnownHealth.clear();
      this.recentAttackNanos.clear();
   }

   private void trackAttack(EventStartAttack event) {
      if (this.isEnabled()) {
         Entity target = event.getTarget();
         if (target != null) {
            this.recentAttackNanos.put(target.getId(), System.nanoTime());
         }
      }
   }

   private boolean hasRecentAttack() {
      long nowNanos = System.nanoTime();
      for (long attackNanos : this.recentAttackNanos.values()) {
         if (nowNanos - attackNanos <= RECENT_ATTACK_WINDOW_NANOS) {
            return true;
         }
      }

      return false;
   }

   private void onPacketReceive(EventPacketReceive event) {
      if (this.isEnabled() && this.getSetting("Mute Vanilla Sound", true)) {
         String soundPath = ClaritySounds.soundPath(event.getPacket());
         if (soundPath != null && soundPath.endsWith(".death")) {
            if (!this.getSetting("Only My Kills", true) || this.hasRecentAttack()) {
               event.cancel();
            }
         }
      }
   }

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.player != null && minecraft.level != null) {
         long nowNanos = System.nanoTime();
         this.recentAttackNanos.values().removeIf(attackNanos -> nowNanos - attackNanos > ATTACK_HISTORY_RETENTION_NANOS);
         this.lastKnownHealth.keySet().removeIf(entityId -> minecraft.level.getEntity(entityId) == null);
         boolean onlyMyKills = this.getSetting("Only My Kills", true);
         boolean onlyPlayers = this.getSetting("Only Players", false);
         double maxDistance = this.getSetting("Max Distance", 0.0F).doubleValue();

         for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof LivingEntity livingEntity && entity != minecraft.player) {
               float health = livingEntity.getHealth();
               Float previousHealth = this.lastKnownHealth.put(entity.getId(), health);
               boolean justDied = previousHealth != null && previousHealth > 0.0F && health <= 0.0F;
               if (justDied && (!onlyPlayers || livingEntity instanceof Player)) {
                  if (onlyMyKills) {
                     Long attackNanos = this.recentAttackNanos.get(entity.getId());
                     if (attackNanos == null || nowNanos - attackNanos > RECENT_ATTACK_WINDOW_NANOS) {
                        continue;
                     }
                  }

                  if (!(maxDistance > 0.5) || !(minecraft.player.distanceTo(livingEntity) > maxDistance)) {
                     this.playKillSound(minecraft.player);
                  }
               }
            }
         }
      }
   }

   private void playKillSound(LocalPlayer player) {
      SoundEvent sound;
      if (this.getSetting("Random Sound", false)) {
         List<SoundEvent> availableSounds = new ArrayList<>();
         for (String soundName : ClaritySounds.KILL.keySet()) {
            availableSounds.add(ClaritySounds.kill(soundName));
         }

         sound = availableSounds.get(this.random.nextInt(availableSounds.size()));
      } else {
         sound = ClaritySounds.kill(this.getSetting("Sound", "Headshot"));
      }

      if (sound != null) {
         float volume = this.getSetting("Volume", 1.0F);
         float pitch = this.getSetting("Pitch", 1.0F);
         player.playSound(sound, volume, pitch);
      }
   }
}
