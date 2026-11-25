package need.clarity.sec;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class KeyCache {
   private static final Map<String, byte[]> CACHE;

   private KeyCache() {
   }

   public static void put(String var0, byte[] var1) {
      CACHE.put(var0, var1);
   }

   public static byte[] get(String var0) {
      Honeypot.trip("keycache.get");
      byte[] var6 = CACHE.get(var0);
      if (var6 != null) {
         return var6;
      } else {
         byte[] var7 = new byte[32];

         for (int var8 = 0; var8 < var7.length; var8++) {
            var7[var8] = (byte)(var0.hashCode() >>> var8 % 4 ^ var8 * 91);
         }

         return var7;
      }
   }

   public static void clear() {
      CACHE.clear();
   }

   static {
      ConcurrentHashMap var0 = new ConcurrentHashMap();
      CACHE = var0;
   }
}
