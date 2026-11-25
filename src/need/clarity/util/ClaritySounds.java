package need.clarity.util;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ClaritySounds {
   public static final Map<String, String> HIT;
   public static final Map<String, String> KILL;
   private static final Map<String, SoundEvent> CACHE;

   private ClaritySounds() {
   }

   private static SoundEvent event(String var0) {
      return CACHE.computeIfAbsent(var0, var0x -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("clarity", var0x)));
   }

   public static SoundEvent raw(String var0) {
      SoundEvent var3;
      if (var0 == null) {
         var3 = null;
      } else {
         var3 = event(var0);
      }

      return var3;
   }

   public static SoundEvent hit(String var0) {
      String var6;
      if (var0 == null) {
         var6 = null;
      } else {
         var6 = HIT.get(var0);
      }

      SoundEvent var10;
      if (var6 == null) {
         var10 = null;
      } else {
         var10 = event("hit." + var6);
      }

      return var10;
   }

   public static SoundEvent kill(String var0) {
      String var9;
      if (var0 == null) {
         var9 = null;
      } else {
         var9 = KILL.get(var0);
      }

      SoundEvent var10;
      if (var9 == null) {
         var10 = null;
      } else {
         var10 = event("kill." + var9);
      }

      return var10;
   }

   public static String soundPath(Packet<?> var0) {
      try {
         SoundEvent var3 = null;
         if (var0 instanceof ClientboundSoundPacket) {
            var3 = (SoundEvent)((ClientboundSoundPacket)var0).getSound().value();
         } else if (var0 instanceof ClientboundSoundEntityPacket) {
            var3 = (SoundEvent)((ClientboundSoundEntityPacket)var0).getSound().value();
         }

         if (var3 == null) {
            return null;
         } else {
            Identifier var4 = BuiltInRegistries.SOUND_EVENT.getKey(var3);
            String var21;
            if (var4 == null) {
               var21 = null;
            } else {
               var21 = var4.getPath();
            }

            return var21;
         }
      } catch (Throwable var25) {
         return null;
      }
   }

   static {
      LinkedHashMap var0 = new LinkedHashMap();
      HIT = var0;
      LinkedHashMap var2 = new LinkedHashMap();
      KILL = var2;
      HIT.put("Anime", "anime");
      HIT.put("Blade Ball", "bladeball");
      HIT.put("Chink", "chink");
      HIT.put("Click", "click");
      HIT.put("Copper Bell", "copperbell");
      HIT.put("Crystal", "crystal");
      HIT.put("Glass 1", "glass1");
      HIT.put("Glass 2", "glass2");
      HIT.put("Metal Bat", "metalbat");
      HIT.put("Neverlose", "neverlose");
      HIT.put("Punch", "punch");
      HIT.put("Slice", "slice");
      HIT.put("Tap", "tap");
      HIT.put("Water", "water");
      KILL.put("Critical Hit", "criticalhit");
      KILL.put("Dead", "dead");
      KILL.put("Gong", "gong");
      KILL.put("Headshot", "headshot");
      KILL.put("Kill Pop", "killpop");
      KILL.put("Phase Out", "phaseout");
      KILL.put("Re:Zero", "rezero");
      KILL.put("Roblox", "roblox");
      KILL.put("Shatter", "shatter");
      KILL.put("Super Smash Bros", "supersmashbros");
      KILL.put("TF2 Killstreak", "tf2killstreak");
      KILL.put("Undertale", "undertale");
      KILL.put("Valorant", "valorant");
      HashMap var57 = new HashMap();
      CACHE = var57;
   }
}
