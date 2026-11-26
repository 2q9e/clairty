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

   private static String quoteJsonString(String value) {
      return "\"" + escapeJsonString(value) + "\"";
   }

   private static String escapeJsonString(String value) {
      return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
   }
}
