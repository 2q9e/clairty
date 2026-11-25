package need.clarity.modules.utility;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.combat.AntiBot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

public class Targets extends ModuleBase {
   private static Targets instance;
   private static final Map<LivingEntity, Long> lastHitTimes = new WeakHashMap<>();

   public static final int TARGET_PLAYERS = 1;
   public static final int TARGET_MONSTERS = 2;
   public static final int TARGET_PASSIVE = 4;

   public Targets() {
      super("Targets", "Utility");
      instance = this;
   }

   public static void markLastHit(LivingEntity target) {
      lastHitTimes.put(target, System.currentTimeMillis());
   }

   @Override
   public boolean isEnabled() {
      return true;
   }

   public static boolean canTarget(LivingEntity target, Player localPlayer) {
      if (target == localPlayer || target.isRemoved() || AntiBot.isBot(target)) {
         return false;
      }

      if (getBooleanSetting("Don't Target Dead", true) && target.getHealth() <= 0.0F) {
         return false;
      }

      return isPlayerTarget(target);
   }

   public static boolean isPlayerTarget(LivingEntity target) {
      return target instanceof Player;
   }

   public static boolean matchesEntityCategory(LivingEntity entity, int categoryMask) {
      if (entity instanceof Player && (categoryMask & TARGET_PLAYERS) != 0) {
         return true;
      }

      if (entity instanceof Monster && (categoryMask & TARGET_MONSTERS) != 0) {
         return true;
      }

      return !(entity instanceof Player)
         && !(entity instanceof Monster)
         && (entity instanceof Animal || entity instanceof AmbientCreature || entity instanceof Mob)
         && (categoryMask & TARGET_PASSIVE) != 0;
   }

   public static LivingEntity selectTarget(List<? extends LivingEntity> candidates, Player localPlayer) {
      if (candidates == null || candidates.isEmpty()) {
         return null;
      }

      boolean excludeDead = getBooleanSetting("Don't Target Dead", true);
      List<LivingEntity> aliveCandidates = new ArrayList<>();
      for (LivingEntity candidate : candidates) {
         if (!excludeDead || candidate.getHealth() > 0.0F) {
            aliveCandidates.add(candidate);
         }
      }

      if (aliveCandidates.isEmpty()) {
         return null;
      }

      return switch (getStringSetting("Mode", "Nearest")) {
         case "Lowest HP" -> aliveCandidates.stream()
            .min(Comparator.comparingDouble(LivingEntity::getHealth))
            .orElse(null);
         case "Last Hit" -> aliveCandidates.stream()
            .max(Comparator.comparingLong(candidate -> lastHitTimes.getOrDefault(candidate, 0L)))
            .orElse(null);
         default -> aliveCandidates.stream()
            .min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(localPlayer)))
            .orElse(null);
      };
   }

   private static String getStringSetting(String name, String defaultValue) {
      return instance == null ? defaultValue : instance.getSetting(name, defaultValue);
   }

   private static boolean getBooleanSetting(String name, boolean defaultValue) {
      return instance == null ? defaultValue : instance.getSetting(name, defaultValue);
   }
}
