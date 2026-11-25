package need.clarity.modules.visual;

public final class HudScalePolicy {
   private HudScalePolicy() {
   }

   public static boolean isAutoScaleEnabled() {
      HUD hud = HUD.instance;
      return hud == null || hud.isAutoScaleEnabled();
   }

   public static float getConfiguredOverlayScale() {
      HUD hud = HUD.instance;
      float overlayScale = hud == null ? 1.0F : hud.getOverlayScale();
      return Math.max(0.5F, Math.min(3.0F, overlayScale));
   }

   public static float getFramebufferScale(float screenHeight) {
      if (!isAutoScaleEnabled()) {
         return getConfiguredOverlayScale();
      }

      return Math.max(0.75F, Math.min(4.0F, screenHeight / 720.0F));
   }

   public static int getSupersampleFactor() {
      HUD hud = HUD.instance;
      String supersampleMode = hud == null ? "2x" : hud.getSupersampleMode();
      if ("Off".equals(supersampleMode)) {
         return 1;
      }

      return "3x".equals(supersampleMode) ? 3 : 2;
   }
}
