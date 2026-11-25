package need.clarity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import need.clarity.event.EventPacketReceive;

public final class PerPacketEvents {
   private static final List<Consumer<EventPacketReceive>> LISTENERS;

   private PerPacketEvents() {
   }

   public static void register(Consumer<EventPacketReceive> listener) {
      LISTENERS.add(listener);
   }

   public static void unregister(Consumer<EventPacketReceive> listener) {
      LISTENERS.remove(listener);
   }

   public static EventPacketReceive fire(EventPacketReceive event) {
      for (Consumer<EventPacketReceive> listener : LISTENERS) {
         try {
            listener.accept(event);
         } catch (Throwable ignored) {
         }
      }

      return event;
   }

   static {
      LISTENERS = new ArrayList<>();
   }
}
