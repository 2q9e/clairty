package need.clarity.api;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Bus {
   private static final Map<Class<?>, Object> REG;

   private Bus() {
   }

   public static <T> void register(Class<T> var0, T var1) {
      if (var0 != null && var1 != null) {
         REG.put(var0, var1);
      }
   }

   public static void unregister(Class<?> var0) {
      if (var0 != null) {
         REG.remove(var0);
      }
   }

   public static <T> T get(Class<T> var0) {
      Object var4;
      if (var0 == null) {
         var4 = null;
      } else {
         var4 = REG.get(var0);
      }

      return (T)var4;
   }

   public static boolean has(Class<?> var0) {
      boolean var5;
      if (var0 != null && REG.containsKey(var0)) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static IRotation rotation() {
      return get(IRotation.class);
   }

   public static IMovement movement() {
      return get(IMovement.class);
   }

   public static IChams chams() {
      return get(IChams.class);
   }

   public static IFreecam freecam() {
      return get(IFreecam.class);
   }

   public static IPlayerModel playerModel() {
      return get(IPlayerModel.class);
   }

   public static IOvertick overtick() {
      return get(IOvertick.class);
   }

   static {
      ConcurrentHashMap var0 = new ConcurrentHashMap();
      REG = var0;
   }
}
