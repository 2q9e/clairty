package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;

public class Ambience extends ModuleBase {
   private static Ambience a;
   private static final int b = 12638463;
   private static final int c = 16777215;
   private static final int d = 7907327;
   private static final int e = 1714796;

   public Ambience() {
      super("Ambience", "Visual");
      a = this;
      Hooks.bool0("Ambience.overrideTime", Ambience::a);
      Hooks.dbl0("Ambience.dayTime", Ambience::b);
      Hooks.bool0("Ambience.overrideWeather", Ambience::c);
      Hooks.obj0("Ambience.weatherMode", Ambience::d);
      Hooks.bool0("Ambience.overrideFogColour", Ambience::e);
      Hooks.obj0("Ambience.fogColour", Ambience::f);
      Hooks.bool0("Ambience.overrideFogDistance", Ambience::g);
      Hooks.dbl0("Ambience.fogDistanceChunks", Ambience::h);
      Hooks.bool0("Ambience.overrideLightmap", Ambience::i);
      Hooks.obj0("Ambience.lightmapColour", Ambience::j);
      Hooks.bool0("Ambience.overrideSkyColour", Ambience::k);
      Hooks.obj0("Ambience.skyColour", Ambience::l);
      Hooks.bool0("Ambience.skyGradient", Ambience::m);
      Hooks.obj0("Ambience.skyGradientColour2", Ambience::n);
   }

   @Override
   public void onEnable() {
      String[] var10 = new String[6];
      String var3 = "Override Time";
      var10[0] = var3;
      String var31 = "Override Weather";
      var10[1] = var31;
      String var32 = "Override Fog Colour";
      var10[2] = var32;
      String var33 = "Override Fog Distance";
      var10[3] = var33;
      String var34 = "Override Lightmap";
      var10[4] = var34;
      String var35 = "Override Sky Colour";
      var10[5] = var35;

      for (String var8 : var10) {
         try {
            ClarityConfig.putSetting(this.getName(), var8, true);
         } catch (Throwable var36) {
         }
      }
   }

   @Override
   public void onDisable() {
   }

   public static boolean a() {
      Ambience var3 = a;
      boolean var11;
      if (var3 != null && var3.isEnabled() && var3.getSetting("Override Time", false)) {
         var11 = true;
      } else {
         var11 = false;
      }

      return var11;
   }

   public static long b() {
      Ambience var4 = a;
      int var7;
      if (var4 != null) {
         var7 = var4.getSetting("Time of Day", 6000);
      } else {
         var7 = 6000;
      }

      return Math.clamp((long)var7, 0, 23999);
   }

   public static float a(float var0) {
      return !a() ? var0 : (float)b() / 24000.0F;
   }

   public static boolean c() {
      Ambience var3 = a;
      boolean var11;
      if (var3 != null && var3.isEnabled() && var3.getSetting("Override Weather", false)) {
         var11 = true;
      } else {
         var11 = false;
      }

      return var11;
   }

   public static String d() {
      Ambience var3 = a;
      String var5;
      if (var3 != null) {
         var5 = var3.getSetting("Weather", "Clear");
      } else {
         var5 = "Clear";
      }

      return var5;
   }

   public static boolean e() {
      Ambience var3 = a;
      boolean var11;
      if (var3 != null && var3.isEnabled() && var3.getSetting("Override Fog Colour", false)) {
         var11 = true;
      } else {
         var11 = false;
      }

      return var11;
   }

   public static float[] f() {
      Ambience var3 = a;
      String var10;
      if (var3 != null) {
         var10 = var3.getSetting("Fog Colour", "#c0d8ff");
      } else {
         var10 = "#c0d8ff";
      }

      return a(var10, 12638463, false);
   }

   public static boolean g() {
      Ambience var3 = a;
      boolean var11;
      if (var3 != null && var3.isEnabled() && var3.getSetting("Override Fog Distance", false)) {
         var11 = true;
      } else {
         var11 = false;
      }

      return var11;
   }

   public static int h() {
      Ambience var3 = a;
      int var11;
      if (var3 != null) {
         var11 = var3.getSetting("Fog Distance", 16);
      } else {
         var11 = 16;
      }

      byte var12 = (byte)var11;
      return Math.max(0, var12);
   }

   public static boolean i() {
      Ambience var3 = a;
      boolean var11;
      if (var3 != null && var3.isEnabled() && var3.getSetting("Override Lightmap", false)) {
         var11 = true;
      } else {
         var11 = false;
      }

      return var11;
   }

   public static float[] j() {
      Ambience var5 = a;
      String var15;
      if (var5 != null) {
         var15 = var5.getSetting("Lightmap Colour", "#ffffff");
      } else {
         var15 = "#ffffff";
      }

      int var7 = ThemeColors.resolveRgb(var15, 16777215, false);
      float[] var14 = new float[3];
      float var24 = (var7 >> 16 & 0xFF) / 255.0F;
      var14[0] = var24;
      float var29 = (var7 >> 8 & 0xFF) / 255.0F;
      var14[1] = var29;
      float var33 = (var7 & 0xFF) / 255.0F;
      var14[2] = var33;
      return var14;
   }

   public static boolean k() {
      Ambience var3 = a;
      boolean var11;
      if (var3 != null && var3.isEnabled() && var3.getSetting("Override Sky Colour", false)) {
         var11 = true;
      } else {
         var11 = false;
      }

      return var11;
   }

   public static float[] l() {
      Ambience var3 = a;
      String var10;
      if (var3 != null) {
         var10 = var3.getSetting("Sky Colour", "#78a7ff");
      } else {
         var10 = "#78a7ff";
      }

      return a(var10, 7907327, false);
   }

   public static boolean m() {
      Ambience var3 = a;
      boolean var11;
      if (var3 != null && var3.isEnabled() && var3.getSetting("Sky Gradient", false)) {
         var11 = true;
      } else {
         var11 = false;
      }

      return var11;
   }

   public static float[] n() {
      Ambience var3 = a;
      String var10;
      if (var3 != null) {
         var10 = var3.getSetting("Sky Gradient Colour 2", "#1a2a6c");
      } else {
         var10 = "#1a2a6c";
      }

      return a(var10, 1714796, true);
   }

   private static float[] a(String var0, int var1, boolean var2) {
      int var8 = ThemeColors.resolveRgb(var0, var1, var2);
      float[] var11 = new float[3];
      float var18 = (var8 >> 16 & 0xFF) / 255.0F;
      var11[0] = var18;
      float var23 = (var8 >> 8 & 0xFF) / 255.0F;
      var11[1] = var23;
      float var27 = (var8 & 0xFF) / 255.0F;
      var11[2] = var27;
      return var11;
   }
}
