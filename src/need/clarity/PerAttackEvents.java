package need.clarity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class PerAttackEvents {
   private static final List<Consumer<EventStartAttack>> LISTENERS;

   private PerAttackEvents() {
   }

   public static void register(Consumer<EventStartAttack> var0) {
      LISTENERS.add(var0);
   }

   public static void fire(EventStartAttack var0) {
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
