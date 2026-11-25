package need.clarity.api;

import net.minecraft.client.renderer.state.LevelRenderState;

public final class OvertickApi {
   private OvertickApi() {
   }

   private static IOvertick o() {
      return Bus.get(IOvertick.class);
   }

   public static boolean isEnabled() {
      IOvertick var1 = o();
      boolean var5;
      if (var1 != null && var1.isEnabled()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean isElytraStopHeld() {
      IOvertick var1 = o();
      boolean var5;
      if (var1 != null && var1.isElytraStopHeld()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean isGhostState(Object var0) {
      IOvertick var3 = o();
      boolean var7;
      if (var3 != null && var3.isGhostState(var0)) {
         var7 = true;
      } else {
         var7 = false;
      }

      return var7;
   }

   public static int ghostOpacityAlpha() {
      IOvertick var1 = o();
      int var4;
      if (var1 != null) {
         var4 = var1.ghostOpacityAlpha();
      } else {
         var4 = 255;
      }

      return var4;
   }

   public static void addGhostRenderStates(LevelRenderState var0, float var1) {
      IOvertick var5 = o();
      if (var5 != null) {
         var5.addGhostRenderStates(var0, var1);
      }
   }
}
