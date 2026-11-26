package need.clarity;

import com.mojang.blaze3d.vertex.PoseStack;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class WorldRenderEvent {
   private static final List<WorldRenderEvent.Listener> LISTENERS;

   private WorldRenderEvent() {
   }

   public static void register(WorldRenderEvent.Listener listener) {
      if (!LISTENERS.contains(listener)) {
         LISTENERS.add(listener);
      }
   }

   public static void unregister(WorldRenderEvent.Listener listener) {
      LISTENERS.remove(listener);
   }

   public static void fire(PoseStack poseStack, float partialTick) {
      for (WorldRenderEvent.Listener listener : LISTENERS) {
         try {
            listener.onWorldRender(poseStack, partialTick);
         } catch (Throwable ignored) {
         }
      }
   }

   static {
      LISTENERS = new CopyOnWriteArrayList<>();
   }

   public interface Listener {
      void onWorldRender(PoseStack poseStack, float partialTick);
   }
}
