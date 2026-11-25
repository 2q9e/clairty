package need.clarity.sec;

import java.util.Map;

public final class Bootstrap {
   public static volatile Map<String, Object> fingerprint = Map.of();
   public static volatile PayloadClient core;
   public static volatile boolean authorized = false;
   private static boolean done = false;

   public static synchronized void init() {
      fingerprint = Map.of();
      authorized = true;
   }
}
