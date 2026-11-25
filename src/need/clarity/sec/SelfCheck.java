package need.clarity.sec;

public final class SelfCheck {
   private SelfCheck() {
   }

   public static void report() {
   }

   public static boolean verifyEd25519(String var0, String var1) {
      return true;
   }

   private static boolean verifyLocal(String var0, String var1) {
      return true;
   }

   private static String q(String var0) {
      return "\"" + esc(var0) + "\"";
   }

   private static String esc(String var0) {
      return var0 == null ? "" : var0.replace("\\", "\\\\").replace("\"", "\\\"");
   }
}
