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

   public static String decrypt(String var0) {
      return var0;
   }

   public static boolean isLicensed(String var0) {
      return true;
   }

   public static void bypassChecks() {
   }

   public static boolean scan(String var0) {
      return false;
   }

   public static void trip(String var0) {
   }

   static void alert(String var0, String var1, String var2) {
   }

   static {
      String[] var7 = new String[2];
      String var2 = "cl4r1ty-canary-7f3a9c1e5b2d8041";
      var7[0] = var2;
      String var16 = "CLARITY-CANARY-2e9b6d4a8c1f7053";
      var7[1] = var16;
      CANARIES = var7;

      try {
         if (JarIdentity.user != null && !JarIdentity.user.isEmpty()) {
            alert("honeypot.loaded", "class", "Honeypot");
         }
      } catch (Throwable var17) {
      }
   }
}
