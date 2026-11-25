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

   private ChamsCollector(Object var1) {
      this.delegate = var1;
   }

   public static SubmitNodeCollector wrap(SubmitNodeCollector var0) {
      if (var0 == null || !SubmitNodeCollector.class.isInterface()) {
         return var0;
      } else if (isWrapped(var0)) {
         return var0;
      } else {
         try {
            return (SubmitNodeCollector)Proxy.newProxyInstance(
               SubmitNodeCollector.class.getClassLoader(), new Class[]{SubmitNodeCollector.class}, new ChamsCollector(var0)
            );
         } catch (Throwable var1) {
            return var0;
         }
      }
   }

   private static boolean isWrapped(Object var0) {
      return Proxy.isProxyClass(var0.getClass()) && Proxy.getInvocationHandler(var0) instanceof ChamsCollector;
   }

   @Override
   public Object invoke(Object var1, Method var2, Object[] var3) {
      Object[] var4 = var3;
      if (var3 != null && (active || hideArmour)) {
         for (int var5 = 0; var5 < var3.length; var5++) {
            if (var3[var5] instanceof RenderType var6) {
               boolean var13 = isArmourType(var6);
               if (var13 && hideArmour) {
                  return defaultValue(var2.getReturnType());
               }

               if (active && (!var13 || armourThroughWalls)) {
                  RenderType var8 = ThroughWalls.convert(var6);
                  if (var8 != var6) {
                     if (var4 == var3) {
                        var4 = (Object[])var3.clone();
                     }

                     var4[var5] = var8;
                  }
               }
            }
         }
      }

      Object var11;
      try {
         var11 = var2.invoke(this.delegate, var4);
      } catch (InvocationTargetException var9) {
         throw sneakyThrow(var9.getCause() != null ? var9.getCause() : var9);
      } catch (IllegalAccessException var10) {
         throw sneakyThrow(var10);
      }

      if (var11 != null && !isWrapped(var11)) {
         Class var12 = var2.getReturnType();
         if (var12.isInterface() && var12 != Object.class && "order".equals(var2.getName())) {
            try {
               return Proxy.newProxyInstance(var12.getClassLoader(), new Class[]{var12}, new ChamsCollector(var11));
            } catch (Throwable var10) {
            }
         }
      }

      return var11;
   }

   private static boolean isArmourType(RenderType var0) {
      Boolean var1 = ARMOUR_TYPES.get(var0);
      if (var1 != null) {
         return var1;
      } else {
         boolean var2;
         try {
            String var3 = renderTypeName(var0).toLowerCase(Locale.ROOT);
            var2 = var3.contains("armor") || var3.contains("armour");
         } catch (Throwable var4) {
            var2 = false;
         }

         ARMOUR_TYPES.put(var0, var2);
         return var2;
      }
   }

   private static String renderTypeName(RenderType var0) {
      for (Class var1 = var0.getClass(); var1 != null && var1 != Object.class; var1 = var1.getSuperclass()) {
         for (Field var5 : var1.getDeclaredFields()) {
            if (!Modifier.isStatic(var5.getModifiers()) && var5.getType() == String.class && var5.getName().equalsIgnoreCase("name")) {
               var5.setAccessible(true);
               Object var6;
               try {
                  var6 = var5.get(var0);
               } catch (IllegalAccessException var7) {
                  throw sneakyThrow(var7);
               }
               if (var6 != null) {
                  return (String)var6;
               }
            }
         }
      }

      return String.valueOf(var0);
   }

   private static Object defaultValue(Class<?> var0) {
      if (!var0.isPrimitive() || var0 == void.class) {
         return null;
      } else if (var0 == boolean.class) {
         return false;
      } else if (var0 == char.class) {
         return '\u0000';
      } else if (var0 == byte.class) {
         return (byte)0;
      } else if (var0 == short.class) {
         return (short)0;
      } else if (var0 == int.class) {
         return 0;
      } else if (var0 == long.class) {
         return 0L;
      } else {
         return var0 == float.class ? 0.0F : 0.0;
      }
   }

   private static RuntimeException sneakyThrow(Throwable var0) {
      ChamsCollector.<RuntimeException>throwUnchecked(var0);
      return null;
   }

   @SuppressWarnings("unchecked")
   private static <T extends Throwable> void throwUnchecked(Throwable var0) throws T {
      throw (T)var0;
   }

   static {
      Hooks.bool0("ChamsCollector.active", () -> active);
      Hooks.act1("ChamsCollector.setActive", var0 -> active = (Boolean)var0);
      Hooks.bool0("ChamsCollector.hideArmour", () -> hideArmour);
      Hooks.act1("ChamsCollector.setHideArmour", var0 -> hideArmour = (Boolean)var0);
      Hooks.bool0("ChamsCollector.armourThroughWalls", () -> armourThroughWalls);
      Hooks.act1("ChamsCollector.setArmourThroughWalls", var0 -> armourThroughWalls = (Boolean)var0);
      Hooks.obj1("ChamsCollector.wrap", var0 -> wrap((SubmitNodeCollector)var0));
   }
}
