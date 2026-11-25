package need.clarity.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import need.clarity.api.Hooks;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import sun.misc.Unsafe;

public final class ThroughWalls {
   private static final Map<RenderType, RenderType> CACHE = new ConcurrentHashMap<>();
   private static final Map<RenderType, Boolean> CONVERTED = new ConcurrentHashMap<>();
   private static final AtomicInteger COUNTER = new AtomicInteger();
   private static final Set<RenderType> FAILED_LOGGED = ConcurrentHashMap.newKeySet();
   private static final Unsafe UNSAFE = loadUnsafe();

   private ThroughWalls() {
   }

   private static Unsafe loadUnsafe() {
      try {
         Field var0 = Unsafe.class.getDeclaredField("theUnsafe");
         var0.setAccessible(true);
         return (Unsafe)var0.get(null);
      } catch (Throwable var1) {
         return null;
      }
   }

   public static RenderType convert(RenderType var0) {
      if (var0 == null) {
         return null;
      } else if (!ChamsRenderer.isOwnType(var0) && !CONVERTED.containsKey(var0)) {
         RenderType var1 = CACHE.get(var0);
         if (var1 != null) {
            return var1;
         } else {
            RenderType var2;
            try {
               var2 = build(var0);
            } catch (Throwable var3) {
               if (FAILED_LOGGED.add(var0)) {
               }

               var2 = var0;
            }

            CACHE.put(var0, var2);
            if (var2 != var0) {
               CONVERTED.put(var2, Boolean.TRUE);
            }

            return var2;
         }
      } else {
         return var0;
      }
   }

   private static RenderType build(RenderType var0) throws IllegalAccessException, InstantiationException {
      if (UNSAFE == null) {
         throw new IllegalStateException("Unsafe unavailable");
      } else {
         Field var1 = findFieldOfType(var0.getClass(), RenderSetup.class);
         if (var1 == null) {
            throw new IllegalStateException("RenderType has no RenderSetup field");
         } else {
            Object var2 = var1.get(var0);
            Field var3 = findFieldOfType(var2.getClass(), RenderPipeline.class);
            if (var3 == null) {
               throw new IllegalStateException("RenderSetup has no RenderPipeline field");
            } else {
               Object var10000 = var3.get(var2);
               int var5 = COUNTER.incrementAndGet();
               Object var6 = shallowCopy(var10000);
               setDepthBehavior(var6);

               for (Class var7 = var6.getClass(); var7 != null && var7 != Object.class; var7 = var7.getSuperclass()) {
                  for (Field var11 : var7.getDeclaredFields()) {
                     if (!Modifier.isStatic(var11.getModifiers()) && var11.getType() == Identifier.class && var11.getName().equalsIgnoreCase("location")) {
                        var11.setAccessible(true);
                        var11.set(var6, Identifier.parse("clarity:chams_tw_" + var5));
                     }
                  }
               }

               Object var12 = shallowCopy(var2);
               var3.set(var12, var6);
               return RenderType.create("clarity:chams_tw_" + var5, (RenderSetup)var12);
            }
         }
      }
   }

   private static void setDepthBehavior(Object pipeline) throws IllegalAccessException {
      Field depthTestField = null;
      Field writeDepthField = null;

      for (Class<?> type = pipeline.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
         for (Field field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
               if (field.getType() == DepthTestFunction.class) {
                  depthTestField = field;
               } else if (field.getType() == boolean.class && field.getName().toLowerCase().contains("depth")) {
                  writeDepthField = field;
               }
            }
         }
      }

      if (depthTestField == null) {
         throw new IllegalStateException("RenderPipeline has no depth test field");
      }
      depthTestField.setAccessible(true);
      if (UNSAFE != null) {
         UNSAFE.putObject(pipeline, UNSAFE.objectFieldOffset(depthTestField), DepthTestFunction.NO_DEPTH_TEST);
      } else {
         depthTestField.set(pipeline, DepthTestFunction.NO_DEPTH_TEST);
      }
      if (writeDepthField != null) {
         writeDepthField.setAccessible(true);
         if (UNSAFE != null) {
            UNSAFE.putBoolean(pipeline, UNSAFE.objectFieldOffset(writeDepthField), false);
         } else {
            writeDepthField.setBoolean(pipeline, false);
         }
      }
   }

   private static Field findFieldOfType(Class<?> var0, Class<?> var1) {
      for (Class var2 = var0; var2 != null && var2 != Object.class; var2 = var2.getSuperclass()) {
         for (Field var6 : var2.getDeclaredFields()) {
            if (!Modifier.isStatic(var6.getModifiers()) && var1.isAssignableFrom(var6.getType())) {
               var6.setAccessible(true);
               return var6;
            }
         }
      }

      return null;
   }

   private static Object shallowCopy(Object var0) throws InstantiationException, IllegalAccessException {
      Object var1 = UNSAFE.allocateInstance(var0.getClass());

      for (Class var2 = var0.getClass(); var2 != null && var2 != Object.class; var2 = var2.getSuperclass()) {
         for (Field var6 : var2.getDeclaredFields()) {
            if (!Modifier.isStatic(var6.getModifiers())) {
               var6.setAccessible(true);
               var6.set(var1, var6.get(var0));
            }
         }
      }

      return var1;
   }

   static {
      Hooks.obj1("ThroughWalls.convert", var0 -> convert((RenderType)var0));
   }
}
