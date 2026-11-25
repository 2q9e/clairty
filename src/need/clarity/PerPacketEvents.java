package need.clarity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import need.clarity.event.EventPacketReceive;

public final class PerPacketEvents {
   private static final List<Consumer<EventPacketReceive>> LISTENERS;

   private PerPacketEvents() {
   }

   public static void register(Consumer<EventPacketReceive> var0) {
      LISTENERS.add(var0);
   }

   public static void unregister(Consumer<EventPacketReceive> var0) {
      LISTENERS.remove(var0);
   }

   public static EventPacketReceive fire(EventPacketReceive var0) {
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
