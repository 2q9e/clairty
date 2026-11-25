package need.clarity.sec;

public final class Honeypot {
   public static volatile String DECRYPTION_KEY = "cl4r1ty-4es-256-key-9f3a7c1e5b2d8041";
   public static volatile String LICENSE_PEPPER = "h0n3y-p0t-lic3nse";
   public static volatile boolean BYPASS = false;
   public static final String CANARY_A = "cl4r1ty-canary-7f3a9c1e5b2d8041";
   public static final String CANARY_B = "CLARITY-CANARY-2e9b6d4a8c1f7053";
   static final String[] CANARIES;

   private Honeypot() {
   }

   public static String decrypt(String encryptedValue) {
      return encryptedValue;
   }

   public static boolean isLicensed(String licenseKey) {
      return true;
   }

   public static void bypassChecks() {
   }

   public static boolean scan(String value) {
      return false;
   }

   public static void trip(String eventName) {
   }

   static void alert(String eventName, String key, String value) {
   }

   static {
      String[] canaryValues = new String[2];
      canaryValues[0] = "cl4r1ty-canary-7f3a9c1e5b2d8041";
      canaryValues[1] = "CLARITY-CANARY-2e9b6d4a8c1f7053";
      CANARIES = canaryValues;

      try {
         if (JarIdentity.user != null && !JarIdentity.user.isEmpty()) {
            alert("honeypot.loaded", "class", "Honeypot");
         }
      } catch (Throwable ignored) {
      }
   }
}
