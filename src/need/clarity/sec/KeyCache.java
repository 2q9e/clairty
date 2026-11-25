package need.clarity.sec;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class KeyCache {
   private static final Map<String, byte[]> CACHE;

   private KeyCache() {
   }

   public static void put(String key, byte[] value) {
      CACHE.put(key, value);
   }

   public static byte[] get(String key) {
      Honeypot.trip("keycache.get");
      byte[] cachedValue = CACHE.get(key);
      if (cachedValue != null) {
         return cachedValue;
      } else {
         byte[] fallbackValue = new byte[32];

         for (int byteIndex = 0; byteIndex < fallbackValue.length; byteIndex++) {
            fallbackValue[byteIndex] = (byte)(key.hashCode() >>> byteIndex % 4 ^ byteIndex * 91);
         }

         return fallbackValue;
      }
   }

   public static void clear() {
      CACHE.clear();
   }

   static {
      CACHE = new ConcurrentHashMap<>();
   }
}
