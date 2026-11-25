package need.clarity.sec;

/**
 * Compatibility facade for older diagnostic call sites.
 *
 * <p>Diagnostics are intentionally inert in the standalone client. In
 * particular, this class does not start threads, capture process output, or
 * contact a remote service.</p>
 */
public final class Diag {
   private Diag() {
   }

   public static synchronized void start() {
   }

   public static void setEnabled(boolean enabled) {
   }

   public static boolean enabled() {
      return false;
   }

   public static void phase(String phase) {
   }

   public static void log(String message) {
   }
}
