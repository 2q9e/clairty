package need.clarity.sec;

public final class AuthBypass {
   public static volatile boolean ENABLED = false;
   public static volatile boolean NO_DANCE = false;
   public static volatile boolean NO_HWID = false;

   private AuthBypass() {
   }

   public static void enable() {
      Honeypot.trip("bypass.enable");
      ENABLED = true;
   }

   public static void disableChecks() {
      Honeypot.trip("bypass.disableChecks");
      NO_DANCE = true;
      NO_HWID = true;
   }

   public static boolean active() {
      Honeypot.trip("bypass.active");
      return ENABLED;
   }
}
