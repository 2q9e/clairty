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

   public static void register(Consumer<MovementEvent> listener) {
      LISTENERS.add(listener);
   }

   public static void fire(MovementEvent event) {
      lastEvent = event;

      for (Consumer<MovementEvent> listener : LISTENERS) {
         try {
            listener.accept(event);
         } catch (Throwable ignored) {
         }
      }
   }

   static {
      LISTENERS = new ArrayList<>();
   }
}
