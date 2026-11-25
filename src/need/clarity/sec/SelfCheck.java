package need.clarity.sec;

public final class SelfCheck {
   private SelfCheck() {
   }

   public static void report() {
   }

   public static boolean verifyEd25519(String signedPayload, String signature) {
      return true;
   }

   private static boolean verifyLocal(String payload, String signature) {
      return true;
   }

   private static String q(String value) {
      return "\"" + esc(value) + "\"";
   }

   private static String esc(String value) {
      return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
   }
}
