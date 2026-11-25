package need.clarity.api;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public final class PlayerModelApi {
   private PlayerModelApi() {
   }

   private static IPlayerModel p() {
      return Bus.get(IPlayerModel.class);
   }

   public static boolean isActive() {
      IPlayerModel var1 = p();
      boolean var5;
      if (var1 != null && var1.isActive()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean isModelState(LivingEntityRenderState var0) {
      IPlayerModel var3 = p();
      boolean var7;
      if (var3 != null && var3.isModelState(var0)) {
         var7 = true;
      } else {
         var7 = false;
      }

      return var7;
   }

   public static void markModelState(LivingEntityRenderState var0) {
      IPlayerModel var3 = p();
      if (var3 != null) {
         var3.markModelState(var0);
      }
   }

   public static void forget(LivingEntityRenderState var0) {
      IPlayerModel var3 = p();
      if (var3 != null) {
         var3.forget(var0);
      }
   }

   public static double[] handPose(boolean var0) {
      IPlayerModel var3 = p();
      double[] var6;
      if (var3 != null) {
         var6 = var3.handPose(var0);
      } else {
         var6 = null;
      }

      return var6;
   }
}
