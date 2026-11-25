package need.clarity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class WorldRenderEvent {
   private static final List<WorldRenderEvent$Listener> LISTENERS;

   private WorldRenderEvent() {
   }

   public static void register(WorldRenderEvent$Listener var0) {
      if (!LISTENERS.contains(var0)) {
         LISTENERS.add(var0);
      }
   }

   public static void unregister(WorldRenderEvent$Listener var0) {
      LISTENERS.remove(var0);
   }

   public static void fire(PoseStack var0, float var1) {
      for (WorldRenderEvent$Listener var6 : LISTENERS) {
         try {
            var6.onWorldRender(var0, var1);
         } catch (Throwable var7) {
         }
      }
   }

   static {
      CopyOnWriteArrayList var0 = new CopyOnWriteArrayList();
      LISTENERS = var0;
   }
}
