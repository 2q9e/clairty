package need.clarity.sec;

import java.util.Map;

/**
 * Compatibility facade for older event call sites.
 *
 * <p>The standalone client does not collect or transmit telemetry. These
 * methods deliberately do nothing, and the session identifier is empty.</p>
 */
public final class Telemetry {
   public static final String SESSION_ID = "";

   private Telemetry() {
   }

   public static void setToken(String token) {
   }

   public static synchronized void init() {
   }

   public static void info(String event, Map<String, Object> fields) {
   }

   public static void warn(String event, Map<String, Object> fields) {
   }

   public static void alert(String event, Map<String, Object> fields) {
   }
}
