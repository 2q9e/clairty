package need.clarity;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import need.clarity.sec.Diag;

public final class PerFrameEvents {
   private static final List<Runnable> CALLBACKS;
   private static long lastDiag = 0L;

   private PerFrameEvents() {
   }

   public static void register(Runnable callback) {
      if (!CALLBACKS.contains(callback)) {
         CALLBACKS.add(callback);
      }
   }

   public static void unregister(Runnable callback) {
      CALLBACKS.remove(callback);
   }

   public static void fire() {
      int callbackCount = 0;

      for (Runnable callback : CALLBACKS) {
         callbackCount++;

         try {
            callback.run();
         } catch (Throwable callbackError) {
            try {
               Diag.log("perframe callback error: " + callbackError);
            } catch (Throwable ignored) {
            }
         }
      }

      try {
         if (Diag.enabled()) {
            long currentTimeMillis = System.currentTimeMillis();
            if (currentTimeMillis - lastDiag >= 5000L) {
               lastDiag = currentTimeMillis;
               Diag.log("perframe callbacks=" + callbackCount);
            }
         }
      } catch (Throwable ignored) {
      }
   }

   static {
      CALLBACKS = new CopyOnWriteArrayList<>();
   }
}
