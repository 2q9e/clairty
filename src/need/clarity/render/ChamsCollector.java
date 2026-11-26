package need.clarity.render;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import need.clarity.api.Hooks;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class ChamsCollector implements InvocationHandler {
   public static volatile boolean active = false;
   public static volatile boolean hideArmour = false;
   public static volatile boolean armourThroughWalls = true;
   private static final Map<RenderType, Boolean> ARMOUR_TYPES = new ConcurrentHashMap<>();
   private final Object delegate;

   private ChamsCollector(Object delegate) {
      this.delegate = delegate;
   }

   public static SubmitNodeCollector wrap(SubmitNodeCollector collector) {
      if (collector == null || !SubmitNodeCollector.class.isInterface()) {
         return collector;
      } else if (isWrapped(collector)) {
         return collector;
      } else {
         try {
            return (SubmitNodeCollector)Proxy.newProxyInstance(
               SubmitNodeCollector.class.getClassLoader(), new Class<?>[]{SubmitNodeCollector.class}, new ChamsCollector(collector)
            );
         } catch (Throwable ignoredProxyFailure) {
            return collector;
         }
      }
   }

   private static boolean isWrapped(Object candidate) {
      return Proxy.isProxyClass(candidate.getClass()) && Proxy.getInvocationHandler(candidate) instanceof ChamsCollector;
   }

   @Override
   public Object invoke(Object proxy, Method method, Object[] arguments) {
      Object[] invocationArguments = arguments;
      if (arguments != null && (active || hideArmour)) {
         for (int argumentIndex = 0; argumentIndex < arguments.length; argumentIndex++) {
            if (arguments[argumentIndex] instanceof RenderType renderType) {
               boolean armourType = isArmourType(renderType);
               if (armourType && hideArmour) {
                  return defaultValue(method.getReturnType());
               }

               if (active && (!armourType || armourThroughWalls)) {
                  RenderType wrappedRenderType = ThroughWalls.convert(renderType);
                  if (wrappedRenderType != renderType) {
                     if (invocationArguments == arguments) {
                        invocationArguments = (Object[])arguments.clone();
                     }

                     invocationArguments[argumentIndex] = wrappedRenderType;
                  }
               }
            }
         }
      }

      Object result;
      try {
         result = method.invoke(this.delegate, invocationArguments);
      } catch (InvocationTargetException invocationFailure) {
         throw sneakyThrow(invocationFailure.getCause() != null ? invocationFailure.getCause() : invocationFailure);
      } catch (IllegalAccessException accessFailure) {
         throw sneakyThrow(accessFailure);
      }

      if (result != null && !isWrapped(result)) {
         Class<?> returnType = method.getReturnType();
         if (returnType.isInterface() && returnType != Object.class && "order".equals(method.getName())) {
            try {
               return Proxy.newProxyInstance(returnType.getClassLoader(), new Class<?>[]{returnType}, new ChamsCollector(result));
            } catch (Throwable accessFailure) {
            }
         }
      }

      return result;
   }

   private static boolean isArmourType(RenderType renderType) {
      Boolean cachedResult = ARMOUR_TYPES.get(renderType);
      if (cachedResult != null) {
         return cachedResult;
      } else {
         boolean isArmourType;
         try {
            String name = renderTypeName(renderType).toLowerCase(Locale.ROOT);
            isArmourType = name.contains("armor") || name.contains("armour");
         } catch (Throwable ignoredNameLookupFailure) {
            isArmourType = false;
         }

         ARMOUR_TYPES.put(renderType, isArmourType);
         return isArmourType;
      }
   }

   private static String renderTypeName(RenderType renderType) {
      for (Class<?> renderTypeClass = renderType.getClass(); renderTypeClass != null && renderTypeClass != Object.class; renderTypeClass = renderTypeClass.getSuperclass()) {
         for (Field field : renderTypeClass.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) && field.getType() == String.class && field.getName().equalsIgnoreCase("name")) {
               field.setAccessible(true);
               Object fieldValue;
               try {
                  fieldValue = field.get(renderType);
               } catch (IllegalAccessException fieldAccessFailure) {
                  throw sneakyThrow(fieldAccessFailure);
               }
               if (fieldValue != null) {
                  return (String)fieldValue;
               }
            }
         }
      }

      return String.valueOf(renderType);
   }

   private static Object defaultValue(Class<?> returnType) {
      if (!returnType.isPrimitive() || returnType == void.class) {
         return null;
      } else if (returnType == boolean.class) {
         return false;
      } else if (returnType == char.class) {
         return '\u0000';
      } else if (returnType == byte.class) {
         return (byte)0;
      } else if (returnType == short.class) {
         return (short)0;
      } else if (returnType == int.class) {
         return 0;
      } else if (returnType == long.class) {
         return 0L;
      } else {
         return returnType == float.class ? 0.0F : 0.0;
      }
   }

   private static RuntimeException sneakyThrow(Throwable failure) {
      ChamsCollector.<RuntimeException>throwUnchecked(failure);
      return null;
   }

   @SuppressWarnings("unchecked")
   private static <T extends Throwable> void throwUnchecked(Throwable failure) throws T {
      throw (T)failure;
   }

   static {
      Hooks.bool0("ChamsCollector.active", () -> active);
      Hooks.act1("ChamsCollector.setActive", activeState -> active = (Boolean)activeState);
      Hooks.bool0("ChamsCollector.hideArmour", () -> hideArmour);
      Hooks.act1("ChamsCollector.setHideArmour", hideArmourSetting -> hideArmour = (Boolean)hideArmourSetting);
      Hooks.bool0("ChamsCollector.armourThroughWalls", () -> armourThroughWalls);
      Hooks.act1("ChamsCollector.setArmourThroughWalls", throughWallsSetting -> armourThroughWalls = (Boolean)throughWallsSetting);
      Hooks.obj1("ChamsCollector.wrap", collector -> wrap((SubmitNodeCollector)collector));
   }
}
