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
      Object var1 = Hooks.obj("SkyShaders.preset");
      String var5;
      if (var1 == null) {
         var5 = "";
      } else {
         var5 = var1.toString();
      }

      return var5;
   }

   public static float[][] colors() {
      Object colors = Hooks.obj("SkyShaders.colors");
      if (colors instanceof float[][]) {
         return (float[][])colors;
      }

      return new float[][]{{0.0F, 0.0F, 0.0F}, {0.0F, 0.0F, 0.0F}};
   }

   public static float[] horizon(String var0, float[] var1, float[] var2) {
      Object[] var16 = new Object[]{var0, var1, var2};
      Object horizon = Hooks.obj1("SkyShaders.horizon", var16);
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

   public static void beginFrame(Object var0, Object var1) {
      Object[] var6 = new Object[]{var0, var1};
      Hooks.run1("SkyRenderer.beginFrame", var6);
   }

   public static void captureProjection(Object var0) {
      Hooks.run1("SkyRenderer.captureProjection", var0);
   }

   public static boolean tryRender(boolean var0) {
      return Hooks.bool1("SkyRenderer.tryRender", var0, false);
   }
}
