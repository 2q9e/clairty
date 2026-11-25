package need.clarity.modules.visual;

public final class HudScalePolicy {
   private HudScalePolicy() {
   }

   public static boolean a() {
      HUD var1 = HUD.a;
      boolean var5;
      if (var1 != null && !var1.s()) {
         var5 = false;
      } else {
         var5 = true;
      }

      return var5;
   }

   public static float b() {
      HUD var3 = HUD.a;
      float var6;
      if (var3 != null) {
         var6 = var3.t();
      } else {
         var6 = 1.0F;
      }

      return Math.max(0.5F, Math.min(3.0F, var6));
   }

   public static float a(float var0, float var1) {
      if (!a()) {
         return b();
      } else {
         float var10000 = var1 / 720.0F;
         float var9 = 0.75F;
         float var11 = 4.0F;
         float var4 = var10000;
         float var12 = Math.min(var11, var4);
         return Math.max(var9, var12);
      }
   }

   public static int c() {
      HUD var2 = HUD.a;
      String var13;
      if (var2 != null) {
         var13 = var2.u();
      } else {
         var13 = "2x";
      }

      if ("Off".equals(var13)) {
         return 1;
      } else {
         return "3x".equals(var13) ? 3 : 2;
      }
   }
}
