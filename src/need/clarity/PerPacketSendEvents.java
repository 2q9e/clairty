package need.clarity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import need.clarity.event.EventPacketSend;

public final class PerPacketSendEvents {
   private static final List<Consumer<EventPacketSend>> LISTENERS;

   private PerPacketSendEvents() {
   }

   public static void register(Consumer<EventPacketSend> listener) {
      LISTENERS.add(listener);
   }

   public static void unregister(Consumer<EventPacketSend> listener) {
      LISTENERS.remove(listener);
   }

   public static EventPacketSend fire(EventPacketSend event) {
      for (Consumer<EventPacketSend> listener : LISTENERS) {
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
