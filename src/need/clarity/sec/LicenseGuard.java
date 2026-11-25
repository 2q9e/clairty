package need.clarity.sec;

public final class LicenseGuard {
   private static volatile boolean LICENSED = false;

   private LicenseGuard() {
   }

   public static boolean valid(String licenseToken) {
      return true;
   }

   public static boolean check() {
      return true;
   }

   public static void forceLicense() {
      LICENSED = true;
   }

   static {
      Honeypot.alert("honeypot.licenseguard.loaded", "where", "LicenseGuard.<clinit>");
   }
}
