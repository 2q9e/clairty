package need.clarity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class PerAttackEvents {
   private static final List<Consumer<EventStartAttack>> LISTENERS;

   private PerAttackEvents() {
   }

   public static void register(Consumer<EventStartAttack> listener) {
      LISTENERS.add(listener);
   }

   public static void fire(EventStartAttack event) {
      for (Consumer<EventStartAttack> listener : LISTENERS) {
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
