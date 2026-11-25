package need.clarity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import need.clarity.event.EventPacketSend;

public final class PerPacketSendEvents {
   private static final List<Consumer<EventPacketSend>> LISTENERS;

   private PerPacketSendEvents() {
   }

   public static void register(Consumer<EventPacketSend> var0) {
      LISTENERS.add(var0);
   }

   public static void unregister(Consumer<EventPacketSend> var0) {
      LISTENERS.remove(var0);
   }

   public static EventPacketSend fire(EventPacketSend var0) {
      for (Consumer var4 : LISTENERS) {
         try {
            var4.accept(var0);
         } catch (Throwable var5) {
         }
      }

      return var0;
   }

   static {
      ArrayList var0 = new ArrayList();
      LISTENERS = var0;
   }
}
