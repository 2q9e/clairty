package need.clarity.api;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class Bus {
   private static final Map<Class<?>, Object> REG;

   private Bus() {
   }

   public static <T> void register(Class<T> serviceType, T service) {
      if (serviceType != null && service != null) {
         REG.put(serviceType, service);
      }
   }

   public static void unregister(Class<?> serviceType) {
      if (serviceType != null) {
         REG.remove(serviceType);
      }
   }

   @SuppressWarnings("unchecked")
   public static <T> T get(Class<T> serviceType) {
      return serviceType == null ? null : (T)REG.get(serviceType);
   }

   public static boolean has(Class<?> serviceType) {
      return serviceType != null && REG.containsKey(serviceType);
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
      REG = new ConcurrentHashMap<>();
   }
}
