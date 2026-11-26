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

   private static SoundEvent event(String soundPath) {
      return CACHE.computeIfAbsent(soundPath, resourcePath -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("clarity", resourcePath)));
   }

   public static SoundEvent raw(String soundPath) {
      SoundEvent soundEvent;
      if (soundPath == null) {
         soundEvent = null;
      } else {
         soundEvent = event(soundPath);
      }

      return soundEvent;
   }

   public static SoundEvent hit(String soundName) {
      String mappedSoundName;
      if (soundName == null) {
         mappedSoundName = null;
      } else {
         mappedSoundName = HIT.get(soundName);
      }

      SoundEvent soundEvent;
      if (mappedSoundName == null) {
         soundEvent = null;
      } else {
         soundEvent = event("hit." + mappedSoundName);
      }

      return soundEvent;
   }

   public static SoundEvent kill(String soundName) {
      String mappedSoundName;
      if (soundName == null) {
         mappedSoundName = null;
      } else {
         mappedSoundName = KILL.get(soundName);
      }

      SoundEvent soundEvent;
      if (mappedSoundName == null) {
         soundEvent = null;
      } else {
         soundEvent = event("kill." + mappedSoundName);
      }

      return soundEvent;
   }

   public static String soundPath(Packet<?> packet) {
      try {
         SoundEvent soundEvent = null;
         if (packet instanceof ClientboundSoundPacket) {
            soundEvent = (SoundEvent)((ClientboundSoundPacket)packet).getSound().value();
         } else if (packet instanceof ClientboundSoundEntityPacket) {
            soundEvent = (SoundEvent)((ClientboundSoundEntityPacket)packet).getSound().value();
         }

         if (soundEvent == null) {
            return null;
         } else {
            Identifier soundIdentifier = BuiltInRegistries.SOUND_EVENT.getKey(soundEvent);
            String resourcePath;
            if (soundIdentifier == null) {
               resourcePath = null;
            } else {
               resourcePath = soundIdentifier.getPath();
            }

            return resourcePath;
         }
      } catch (Throwable soundLookupFailure) {
         return null;
      }
   }

   static {
      LinkedHashMap<String, String> hitSounds = new LinkedHashMap<>();
      HIT = hitSounds;
      LinkedHashMap<String, String> killSounds = new LinkedHashMap<>();
      KILL = killSounds;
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
      HashMap<String, SoundEvent> soundEventCache = new HashMap<>();
      CACHE = soundEventCache;
   }
}
