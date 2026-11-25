package need.clarity.modules.combat;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.utility.FakePlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;

public class AntiBot extends ModuleBase {
   private static AntiBot instance;
   private static final Set<UUID> manuallyFlaggedPlayers = ConcurrentHashMap.newKeySet();

   public AntiBot() {
      super("Anti Bot", "Combat");
      instance = this;
   }

   public static boolean isBot(LivingEntity entity) {
      AntiBot antiBot = instance;
      if (antiBot == null || !antiBot.isEnabled() || !(entity instanceof Player player)) {
         return false;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (entity == minecraft.player || FakePlayer.isFakePlayer(entity)) {
         return false;
      }

      if (manuallyFlaggedPlayers.contains(entity.getUUID())) {
         return true;
      }

      if (minecraft.level == null || minecraft.getConnection() == null) {
         return false;
      }

      PlayerInfo playerInfo = minecraft.getConnection().getPlayerInfo(player.getUUID());
      if (antiBot.getSetting("Not in Tab List", true) && playerInfo == null) {
         return true;
      }

      if (playerInfo != null) {
         if (antiBot.getSetting("Invalid Ping", true) && playerInfo.getLatency() == 0) {
            return true;
         }

         if (antiBot.getSetting("No Skin", false)) {
            try {
               PlayerSkin skin = playerInfo.getSkin();
               if (skin == null || skin.body() == null) {
                  return true;
               }
            } catch (Exception ignored) {
               return true;
            }
         }
      }

      return antiBot.getSetting("Invalid UUID", true)
         && (entity.getUUID().getMostSignificantBits() >> 12 & 15L) != 4;
   }

   public static void toggleFlaggedPlayer(UUID playerId) {
      if (!manuallyFlaggedPlayers.remove(playerId)) {
         manuallyFlaggedPlayers.add(playerId);
      }
   }

   public static void clearFlaggedPlayers() {
      manuallyFlaggedPlayers.clear();
   }

   @Override
   public void onDisable() {
   }
}
