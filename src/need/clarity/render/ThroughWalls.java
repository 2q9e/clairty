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
         Field unsafeInstanceField = Unsafe.class.getDeclaredField("theUnsafe");
         unsafeInstanceField.setAccessible(true);
         return (Unsafe)unsafeInstanceField.get(null);
      } catch (Throwable reflectionFailure) {
         return null;
      }
   }

   public static RenderType convert(RenderType renderType) {
      if (renderType == null) {
         return null;
      } else if (!ChamsRenderer.isOwnType(renderType) && !CONVERTED.containsKey(renderType)) {
         RenderType cachedRenderType = CACHE.get(renderType);
         if (cachedRenderType != null) {
            return cachedRenderType;
         } else {
            RenderType convertedRenderType;
            try {
               convertedRenderType = build(renderType);
            } catch (Throwable conversionFailure) {
               if (FAILED_LOGGED.add(renderType)) {
               }

               convertedRenderType = renderType;
            }

            CACHE.put(renderType, convertedRenderType);
            if (convertedRenderType != renderType) {
               CONVERTED.put(convertedRenderType, Boolean.TRUE);
            }

            return convertedRenderType;
         }
      } else {
         return renderType;
      }
   }

   private static RenderType build(RenderType renderType) throws IllegalAccessException, InstantiationException {
      if (UNSAFE == null) {
         throw new IllegalStateException("Unsafe unavailable");
      } else {
         Field renderSetupField = findFieldOfType(renderType.getClass(), RenderSetup.class);
         if (renderSetupField == null) {
            throw new IllegalStateException("RenderType has no RenderSetup field");
         } else {
            Object renderSetup = renderSetupField.get(renderType);
            Field renderPipelineField = findFieldOfType(renderSetup.getClass(), RenderPipeline.class);
            if (renderPipelineField == null) {
               throw new IllegalStateException("RenderSetup has no RenderPipeline field");
            } else {
               Object originalPipeline = renderPipelineField.get(renderSetup);
               int convertedTypeId = COUNTER.incrementAndGet();
               Object copiedPipeline = shallowCopy(originalPipeline);
               setDepthBehavior(copiedPipeline);

               for (Class<?> pipelineType = copiedPipeline.getClass(); pipelineType != null && pipelineType != Object.class; pipelineType = pipelineType.getSuperclass()) {
                  for (Field field : pipelineType.getDeclaredFields()) {
                     if (!Modifier.isStatic(field.getModifiers()) && field.getType() == Identifier.class && field.getName().equalsIgnoreCase("location")) {
                        field.setAccessible(true);
                        field.set(copiedPipeline, Identifier.parse("clarity:chams_tw_" + convertedTypeId));
                     }
                  }
               }

               Object copiedRenderSetup = shallowCopy(renderSetup);
               renderPipelineField.set(copiedRenderSetup, copiedPipeline);
               return RenderType.create("clarity:chams_tw_" + convertedTypeId, (RenderSetup)copiedRenderSetup);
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

   private static Field findFieldOfType(Class<?> startingType, Class<?> requestedFieldType) {
      for (Class<?> currentType = startingType; currentType != null && currentType != Object.class; currentType = currentType.getSuperclass()) {
         for (Field field : currentType.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) && requestedFieldType.isAssignableFrom(field.getType())) {
               field.setAccessible(true);
               return field;
            }
         }
      }

      return null;
   }

   private static Object shallowCopy(Object source) throws InstantiationException, IllegalAccessException {
      Object copy = UNSAFE.allocateInstance(source.getClass());

      for (Class<?> currentType = source.getClass(); currentType != null && currentType != Object.class; currentType = currentType.getSuperclass()) {
         for (Field field : currentType.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
               field.setAccessible(true);
               field.set(copy, field.get(source));
            }
         }
      }

      return copy;
   }

   static {
      Hooks.obj1("ThroughWalls.convert", renderType -> convert((RenderType)renderType));
   }
}
