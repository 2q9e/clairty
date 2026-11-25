package need.clarity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import need.clarity.api.MovementEvent;

public final class PerMovementEvents {
   private static final List<Consumer<MovementEvent>> LISTENERS;
   public static MovementEvent lastEvent = null;

   private PerMovementEvents() {
   }

   public static void register(Consumer<MovementEvent> var0) {
      LISTENERS.add(var0);
   }

   public static void fire(MovementEvent var0) {
      lastEvent = var0;

      for (Consumer var4 : LISTENERS) {
         try {
            var4.accept(var0);
         } catch (Throwable var5) {
         }
      }
   }

   static {
      ArrayList var0 = new ArrayList();
      LISTENERS = var0;
   }
}
