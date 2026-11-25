package need.clarity.modules.visual;

import java.util.Locale;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;
import need.clarity.util.OpaqueControlFlow;

public class SkyShaders extends ModuleBase {
   public static final String[] a;
   private static SkyShaders b;
   private static float[] c;
   private static float[] d;
   private static long e = 0L;

   public SkyShaders() {
      super("Sky Shaders", "Visual");
      b = this;
      Hooks.bool0("SkyShaders.matchFog", SkyShaders::matchFog);
      Hooks.bool0("SkyShaders.hideClouds", SkyShaders::hideClouds);
      Hooks.bool0("SkyShaders.keepSunMoon", SkyShaders::keepSunMoon);
      Hooks.obj0("SkyShaders.preset", SkyShaders::preset);
      Hooks.obj0("SkyShaders.colors", SkyShaders::colors);
      Hooks.obj1("SkyShaders.horizon", var0 -> {
         Object[] var5 = (Object[])var0;
         return horizon((String)var5[0], (float[])var5[1], (float[])var5[2]);
      });
   }

   public static boolean active() {
      SkyShaders var1 = b;
      boolean var5;
      if (var1 != null && var1.isEnabled()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static String preset() {
      String var21;
      if (b != null) {
         var21 = b.getSetting("Preset", "Aurora");
      } else {
         var21 = "Aurora";
      }

      String var3 = var21;

      for (String var7 : a) {
         if (var7.equals(var3)) {
            return var7;
         }
      }

      return "Aurora";
   }

   public static String a(String var0) {
      return var0.toLowerCase(Locale.ROOT).replace(" ", "");
   }

   public static float a() {
      return a(a("Speed", 1.0F), 0.0F, 5.0F);
   }

   public static float b() {
      return a(a("Brightness", 1.0F), 0.0F, 3.0F);
   }

   public static float c() {
      return a(a("Intensity", 1.0F), 0.0F, 3.0F);
   }

   public static float d() {
      return a(a("Scale", 1.0F), 0.25F, 3.0F);
   }

   public static float e() {
      return a(a("Stars", 1.0F), 0.0F, 3.0F);
   }

   public static float f() {
      return a(a("Sky Rotation", 0.3F), -5.0F, 5.0F);
   }

   public static float g() {
      return a(a("Horizon Blend", 0.5F), 0.0F, 1.0F);
   }

   public static boolean matchFog() {
      return a("Match Fog", true);
   }

   public static boolean keepSunMoon() {
      return a("Sun & Moon", false);
   }

   public static boolean hideClouds() {
      boolean var6;
      if (active() && a("Hide Clouds", true)) {
         var6 = true;
      } else {
         var6 = false;
      }

      return var6;
   }

   public static boolean h() {
      return a("In The End", true);
   }

   public static float i() {
      String var20;
      if (b != null) {
         var20 = b.getSetting("Resolution", "Full");
      } else {
         var20 = "Full";
      }

      byte var5 = -1;
      int var27 = var20.hashCode() ^ 1342100621;
      switch (OpaqueControlFlow.transformSwitchKey(var27)) {
         case 184287417:
            if (var20.equals("50%")) {
               var5 = 1;
            }
            break;
         case 184315141:
            if (var20.equals("75%")) {
               var5 = 0;
            }
      }

      var27 = var5 ^ 1307755805;

      return switch (OpaqueControlFlow.transformSwitchKey(var27)) {
         case 117837844 -> 0.5F;
         case 117837850 -> 0.75F;
         default -> 1.0F;
      };
   }

   private static int[] b(String var0) {
      byte var6 = -1;
      int var90 = var0.hashCode() ^ 1149849940;
      switch (OpaqueControlFlow.transformSwitchKey(var90)) {
         case 13505753:
            if (var0.equals("Galaxy")) {
               var6 = 0;
            }
            break;
         case 84423905:
            if (var0.equals("Black Hole")) {
               var6 = 1;
            }
            break;
         case 88645449:
            if (var0.equals("Synthwave")) {
               var6 = 4;
            }
            break;
         case 182392028:
            if (var0.equals("Dreamscape")) {
               var6 = 6;
            }
            break;
         case 204049367:
            if (var0.equals("Prism")) {
               var6 = 7;
            }
            break;
         case 235709583:
            if (var0.equals("Blood Moon")) {
               var6 = 5;
            }
            break;
         case 253316194:
            if (var0.equals("Thunderstorm")) {
               var6 = 2;
            }
            break;
         case 265769451:
            if (var0.equals("Nebula")) {
               var6 = 3;
            }
      }

      var90 = var6 ^ 1837867307;
      int[] var44;
      switch (OpaqueControlFlow.transformSwitchKey(var90)) {
         case 71230900:
            var44 = new int[]{13227775, 5923712};
            break;
         case 71230902:
            var44 = new int[]{16727450, 3065343};
            break;
         case 71230912:
            var44 = new int[]{16722541, 383464};
            break;
         case 71230914:
            var44 = new int[]{16726831, 5900810};
            break;
         case 71230920:
            var44 = new int[]{16763274, 9413375};
            break;
         case 71230922:
            var44 = new int[]{16767392, 16738847};
            break;
         case 71230924:
            var44 = new int[]{8300543, 16757703};
            break;
         case 71230926:
            var44 = new int[2];
            int var76 = ThemeColors.getAccentRgb();
            var44[0] = var76;
            int var77 = ThemeColors.getAccent2Rgb();
            var44[1] = var77;
            break;
         default:
            var44 = new int[]{2883464, 9063935};
      }

      return var44;
   }

   public static float[][] colors() {
      String var4 = preset();
      if ("Prism".equals(var4) && a("Natural Colors", true)) {
         return j();
      } else {
         int[] var5 = b(var4);
         int var6 = var5[0];
         int var7 = var5[1];
         if (!a("Natural Colors", true) && b != null) {
            Object var10000 = b.getSetting("Color", null);
            Object var9 = b.getSetting("Second Color", null);
            var6 = ThemeColors.resolveRgb(var10000, var6, false);
            var7 = ThemeColors.resolveRgb(var9, var7, true);
         }

         float[][] var37 = new float[2][];
         float[] var53 = a(var6);
         var37[0] = var53;
         float[] var55 = a(var7);
         var37[1] = var55;
         return var37;
      }
   }

   public static float[] horizon(String var0, float[] var1, float[] var2) {
      byte var8 = -1;
      int var83 = var0.hashCode() ^ 1480215748;
      switch (OpaqueControlFlow.transformSwitchKey(var83)) {
         case 58911341:
            if (var0.equals("Prism")) {
               var8 = 7;
            }
            break;
         case 79459062:
            if (var0.equals("Dreamscape")) {
               var8 = 6;
            }
            break;
         case 100976512:
            if (var0.equals("Synthwave")) {
               var8 = 4;
            }
            break;
         case 107331845:
            if (var0.equals("Blood Moon")) {
               var8 = 5;
            }
            break;
         case 138716584:
            if (var0.equals("Thunderstorm")) {
               var8 = 2;
            }
            break;
         case 145492881:
            if (var0.equals("Nebula")) {
               var8 = 3;
            }
            break;
         case 179236131:
            if (var0.equals("Galaxy")) {
               var8 = 0;
            }
            break;
         case 245584155:
            if (var0.equals("Black Hole")) {
               var8 = 1;
            }
      }

      var83 = var8 ^ 1898611887;

      return switch (OpaqueControlFlow.transformSwitchKey(var83)) {
         case 188878881 -> a(var1, 0.8F);
         case 188878883 -> a(var2, 0.8F);
         case 188878885 -> a(var2, 0.45F);
         case 188878887 -> a(a(789014), a(var1, var2, 0.5F), 0.08F);
         case 188878893 -> a(var2, a(16769216), 0.25F);
         case 188878895 -> a(a(460815), a(var1, var2, 0.5F), 0.14F);
         case 188878905 -> a(a(790300), var2, 0.1F);
         case 188878907 -> a(a(657936), var2, 0.06F);
         default -> a(a(726562), var1, 0.08F);
      };
   }

   public static synchronized float[][] j() {
      float[] var7 = a(ThemeColors.getAccentRgb());
      float[] var8 = a(ThemeColors.getAccent2Rgb());
      long var9 = System.nanoTime();
      if (c == null) {
         c = (float[])var7.clone();
         d = (float[])var8.clone();
      }

      float var39;
      if (e == 0L) {
         var39 = 0.0F;
      } else {
         var39 = Math.min(0.1F, (float)(var9 - e) / 1.0E9F);
      }

      e = var9;
      float var31 = 1.0F;
      float var50 = (float)Math.exp(var39 * 3.2F);
      float var12 = var31 - var50;
      c = a(c, var7, var12);
      d = a(d, var8, var12);
      float[][] var38 = new float[2][];
      float[] var61 = (float[])c.clone();
      var38[0] = var61;
      float[] var64 = (float[])d.clone();
      var38[1] = var64;
      return var38;
   }

   private static <T> T a(String var0, T var1) {
      SkyShaders var5 = b;
      if (var5 == null) {
         return (T)var1;
      } else {
         Object var6 = var5.getSetting(var0, var1);
         if (var1 instanceof Float && var6 instanceof Number) {
            return (T)Float.valueOf(((Number)var6).floatValue());
         } else {
            return (T)(var1 instanceof Boolean && !(var6 instanceof Boolean) ? var1 : var6);
         }
      }
   }

   private static float a(float var0, float var1, float var2) {
      return Float.isNaN(var0) ? var1 : Math.max(var1, Math.min(var2, var0));
   }

   private static float[] a(int var0) {
      float[] var5 = new float[3];
      float var11 = (var0 >> 16 & 0xFF) / 255.0F;
      var5[0] = var11;
      float var16 = (var0 >> 8 & 0xFF) / 255.0F;
      var5[1] = var16;
      float var20 = (var0 & 0xFF) / 255.0F;
      var5[2] = var20;
      return var5;
   }

   private static float[] a(float[] var0, float[] var1, float var2) {
      float[] var9 = new float[3];
      float var13 = var0[0] + (var1[0] - var0[0]) * var2;
      var9[0] = var13;
      float var16 = var0[1] + (var1[1] - var0[1]) * var2;
      var9[1] = var16;
      float var19 = var0[2] + (var1[2] - var0[2]) * var2;
      var9[2] = var19;
      return var9;
   }

   private static float[] a(float[] var0, float var1) {
      float[] var6 = new float[3];
      float var10 = var0[0] * var1;
      var6[0] = var10;
      float var13 = var0[1] * var1;
      var6[1] = var13;
      float var16 = var0[2] * var1;
      var6[2] = var16;
      return var6;
   }

   static {
      String[] var3 = new String[9];
      String var2 = "Aurora";
      var3[0] = var2;
      String var14 = "Galaxy";
      var3[1] = var14;
      String var15 = "Black Hole";
      var3[2] = var15;
      String var16 = "Thunderstorm";
      var3[3] = var16;
      String var17 = "Nebula";
      var3[4] = var17;
      String var18 = "Synthwave";
      var3[5] = var18;
      String var19 = "Blood Moon";
      var3[6] = var19;
      String var20 = "Dreamscape";
      var3[7] = var20;
      String var21 = "Prism";
      var3[8] = var21;
      a = var3;
   }
}
