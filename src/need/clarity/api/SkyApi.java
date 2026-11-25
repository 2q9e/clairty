package need.clarity.api;

public final class SkyApi {
   private SkyApi() {
   }

   public static boolean matchFog() {
      return Hooks.bool("SkyShaders.matchFog", false);
   }

   public static boolean hideClouds() {
      return Hooks.bool("SkyShaders.hideClouds", false);
   }

   public static boolean keepSunMoon() {
      return Hooks.bool("SkyShaders.keepSunMoon", false);
   }

   public static String preset() {
      Object preset = Hooks.obj("SkyShaders.preset");
      return preset == null ? "" : preset.toString();
   }

   public static float[][] colors() {
      Object colors = Hooks.obj("SkyShaders.colors");
      if (colors instanceof float[][]) {
         return (float[][])colors;
      }

      return new float[][]{{0.0F, 0.0F, 0.0F}, {0.0F, 0.0F, 0.0F}};
   }

   public static float[] horizon(String preset, float[] firstColor, float[] secondColor) {
      Object[] arguments = new Object[]{preset, firstColor, secondColor};
      Object horizon = Hooks.obj1("SkyShaders.horizon", arguments);
      if (horizon instanceof float[]) {
         return (float[])horizon;
      }

      return new float[]{0.0F, 0.0F, 0.0F};
   }

   public static boolean wasActiveLastFrame() {
      return Hooks.bool("SkyRenderer.wasActiveLastFrame", false);
   }

   public static boolean isActiveThisFrame() {
      return Hooks.bool("SkyRenderer.isActiveThisFrame", false);
   }

   public static void beginFrame(Object viewMatrix, Object camera) {
      Object[] arguments = new Object[]{viewMatrix, camera};
      Hooks.run1("SkyRenderer.beginFrame", arguments);
   }

   public static void captureProjection(Object projectionMatrix) {
      Hooks.run1("SkyRenderer.captureProjection", projectionMatrix);
   }

   public static boolean tryRender(boolean endSky) {
      return Hooks.bool1("SkyRenderer.tryRender", endSky, false);
   }
}
