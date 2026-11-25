package need.clarity.api;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public final class PlayerModelApi {
   private PlayerModelApi() {
   }

   private static IPlayerModel getPlayerModelService() {
      return Bus.get(IPlayerModel.class);
   }

   public static boolean isActive() {
      IPlayerModel playerModel = getPlayerModelService();
      return playerModel != null && playerModel.isActive();
   }

   public static boolean isModelState(LivingEntityRenderState renderState) {
      IPlayerModel playerModel = getPlayerModelService();
      return playerModel != null && playerModel.isModelState(renderState);
   }

   public static void markModelState(LivingEntityRenderState renderState) {
      IPlayerModel playerModel = getPlayerModelService();
      if (playerModel != null) {
         playerModel.markModelState(renderState);
      }
   }

   public static void forget(LivingEntityRenderState renderState) {
      IPlayerModel playerModel = getPlayerModelService();
      if (playerModel != null) {
         playerModel.forget(renderState);
      }
   }

   public static double[] handPose(boolean rightHand) {
      IPlayerModel playerModel = getPlayerModelService();
      return playerModel != null ? playerModel.handPose(rightHand) : null;
   }
}
