package need.clarity;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import need.clarity.sec.Diag;

public final class PerFrameEvents {
   private static final List<Runnable> CALLBACKS;
   private static long lastDiag = 0L;

   private PerFrameEvents() {
   }

   public static void register(Runnable var0) {
      if (!CALLBACKS.contains(var0)) {
         CALLBACKS.add(var0);
      }
   }

   public static void unregister(Runnable var0) {
      CALLBACKS.remove(var0);
   }

   public static void fire() {
      int var3 = 0;

      for (Runnable var5 : CALLBACKS) {
         var3++;

         try {
            var5.run();
         } catch (Throwable var40) {
            Throwable var6 = var40;

            try {
               Diag.log("perframe callback error: " + var6);
            } catch (Throwable var39) {
            }
         }
      }

      try {
         if (Diag.enabled()) {
            long var36 = System.currentTimeMillis();
            if (var36 - lastDiag >= 5000L) {
               lastDiag = var36;
               Diag.log("perframe callbacks=" + var3);
            }
         }
      } catch (Throwable var38) {
      }
   }

   static {
      CopyOnWriteArrayList var0 = new CopyOnWriteArrayList();
      CALLBACKS = var0;
   }
}
