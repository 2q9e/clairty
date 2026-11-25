package need.clarity.modules.visual;

import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.render.ShaderHelper;
import need.clarity.util.ThemeColors;

public class HandShaders extends ModuleBase {
   public static final String[] a;
   public static HandShaders b;

   public HandShaders() {
      super("Hand Shaders", "Visual");
      b = this;
      Hooks.bool0("HandShaders.enabled", () -> {
         boolean var3;
         if (b != null && b.isEnabled()) {
            var3 = true;
         } else {
            var3 = false;
         }

         return var3;
      });
      Hooks.obj0("HandShaders.shader", HandShaders::b);
      Hooks.bool0("HandShaders.glowArm", HandShaders::m);
      Hooks.bool0("HandShaders.glowItems", HandShaders::n);
      Hooks.dbl0("HandShaders.glowColor", () -> o());
      Hooks.dbl0("HandShaders.glowOpacity", HandShaders::p);
      Hooks.bool0("HandShaders.glowTextured", HandShaders::q);
      Hooks.bool0("HandShaders.glowFullbright", HandShaders::r);
      Hooks.bool0("HandShaders.glowOutline", HandShaders::s);
      Hooks.dbl0("HandShaders.glowOutlineColor", () -> t());
      Hooks.dbl0("HandShaders.glowOutlineWidth", HandShaders::u);
      Hooks.bool0("HandShaders.glowBloom", HandShaders::v);
      Hooks.dbl0("HandShaders.glowSpread", HandShaders::w);
      Hooks.bool0("HandShaders.glowAA", HandShaders::x);
      Hooks.bool0("HandShaders.invertHideHand", HandShaders::f);
      Hooks.act0("HandShaders.render", () -> {
         if (b != null) {
            b.a();
         }
      });
      Hooks.dbl0("HandShaders.chromaSpeed", HandShaders::c);
      Hooks.dbl0("HandShaders.chromaSat", HandShaders::d);
      Hooks.dbl0("HandShaders.chromaBright", HandShaders::e);
      Hooks.dbl0("HandShaders.invertIntensity", HandShaders::g);
      Hooks.bool0("HandShaders.invertHue", HandShaders::h);
      Hooks.bool0("HandShaders.invertSat", HandShaders::i);
      Hooks.bool0("HandShaders.invertBright", HandShaders::j);
      Hooks.dbl0("HandShaders.invertEdgeGlow", HandShaders::k);
      Hooks.dbl0("HandShaders.invertGlowColor", () -> l());
      Hooks.dbl0("HandShaders.outlineColor", () -> y());
      Hooks.dbl0("HandShaders.outlineThickness", HandShaders::z);
      Hooks.bool0("HandShaders.tintEnabled", HandShaders::A);
      Hooks.dbl0("HandShaders.tintColor", () -> B());
      Hooks.dbl0("HandShaders.tintAmount", HandShaders::C);
   }

   public void a() {
      ShaderHelper.render();
   }

   public static String b() {
      String var3;
      if (b != null) {
         var3 = b.getSetting("Shader", "Chroma");
      } else {
         var3 = "None";
      }

      return var3;
   }

   private static int a(String var0, int var1) {
      if (var0 != null && !var0.isEmpty()) {
         String var28;
         if (var0.startsWith("#")) {
            var28 = var0.substring(1);
         } else {
            var28 = var0;
         }

         String var6 = var28;

         try {
            if (var6.length() == 6) {
               return (int)(4278190080L | Long.parseLong(var6, 16));
            }

            if (var6.length() == 8) {
               return (int)Long.parseLong(var6, 16);
            }
         } catch (NumberFormatException var29) {
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static int b(String var0, int var1) {
      String var5 = b.getSetting(var0, "");
      return !var5.isEmpty() ? a(var5, var1) : var1;
   }

   private static int a(String var0, int var1, boolean var2) {
      String var6 = b.getSetting(var0, "");
      String var12;
      if (var6.isEmpty()) {
         var12 = null;
      } else {
         var12 = var6;
      }

      return ThemeColors.resolveArgb(var12, var1, var2);
   }

   public static float c() {
      return b.getSetting("Chroma Speed", 0.3F);
   }

   public static float d() {
      return b.getSetting("Chroma Saturation", 1.0F);
   }

   public static float e() {
      return b.getSetting("Chroma Brightness", 1.0F);
   }

   public static boolean f() {
      return b.getSetting("Hide Hand", true);
   }

   public static float g() {
      return b.getSetting("Invert Intensity", 1.0F);
   }

   public static boolean h() {
      return b.getSetting("Invert Hue", false);
   }

   public static boolean i() {
      return b.getSetting("Invert Saturation", false);
   }

   public static boolean j() {
      return b.getSetting("Invert Brightness", false);
   }

   public static float k() {
      return b.getSetting("Edge Glow", 0.5F);
   }

   public static int l() {
      return b("Invert Glow Color", -16776961);
   }

   public static boolean m() {
      return b.getSetting("Apply To Arm", true);
   }

   public static boolean n() {
      return b.getSetting("Apply To Items", true);
   }

   public static int o() {
      return b("Glow Color", -16720641);
   }

   public static double p() {
      return b.getSetting("Opacity", 0.6F).floatValue();
   }

   public static boolean q() {
      return b.getSetting("Textured", true);
   }

   public static boolean r() {
      return b.getSetting("Fullbright", false);
   }

   public static boolean s() {
      return b.getSetting("Outline", true);
   }

   public static int t() {
      return b("Glow Outline Color", -16720641);
   }

   public static double u() {
      return b.getSetting("Outline Width", 1.0F).floatValue();
   }

   public static boolean v() {
      return b.getSetting("Bloom", true);
   }

   public static double w() {
      return b.getSetting("Glow Spread", 1.0F).floatValue();
   }

   public static boolean x() {
      return b.getSetting("Antialiasing", true);
   }

   public static int y() {
      return a("Outline Color", -1, false);
   }

   public static float z() {
      return b.getSetting("Outline Thickness", 1.5F);
   }

   public static boolean A() {
      return b.getSetting("Tint", false);
   }

   public static int B() {
      return a("Tint Color", -65536, true);
   }

   public static float C() {
      return b.getSetting("Tint Amount", 0.4F);
   }

   public static boolean D() {
      return "Hand Itself".equals(b.getSetting("Blur Target", "Behind Hand"));
   }

   public static float E() {
      return b.getSetting("Pixel Size", 6.0F);
   }

   public static float F() {
      return b.getSetting("Blur", 10.0F);
   }

   public static int G() {
      return a("Glass Tint", -3151617, false);
   }

   public static float H() {
      return b.getSetting("Glass Tint Amount", 0.2F);
   }

   public static float I() {
      return b.getSetting("Refraction", 1.0F);
   }

   public static float J() {
      return b.getSetting("Detail", 0.35F);
   }

   public static float K() {
      return b.getSetting("Rim Light", 0.6F);
   }

   public static String L() {
      return b.getSetting("Glow Mode", "Custom");
   }

   public static int M() {
      return a("Glow Color", -8740097, false);
   }

   public static float N() {
      return b.getSetting("Glow Radius", 18.0F);
   }

   public static float O() {
      return b.getSetting("Glow Intensity", 1.0F);
   }

   public static boolean P() {
      return b.getSetting("Glow Pulse", false);
   }

   public static String Q() {
      return b.getSetting("Wisp Mode", "Custom");
   }

   public static int R() {
      return a("Wisp Color", -7701249, false);
   }

   public static float S() {
      return b.getSetting("Trail Length", 0.45F);
   }

   public static float T() {
      return b.getSetting("Turbulence", 1.0F);
   }

   public static float U() {
      return b.getSetting("Inertia", 1.0F);
   }

   public static float V() {
      return b.getSetting("Wisp Intensity", 1.0F);
   }

   public static int W() {
      return a("Holo Color", -13047553, false);
   }

   public static float X() {
      return b.getSetting("Holo Opacity", 0.55F);
   }

   public static boolean Y() {
      return b.getSetting("Scanlines", true);
   }

   public static boolean Z() {
      return b.getSetting("Glitch", true);
   }

   public static float aa() {
      return b.getSetting("Halo", 0.6F);
   }

   static {
      String[] var3 = new String[13];
      String var2 = "None";
      var3[0] = var2;
      String var16 = "Chroma";
      var3[1] = var16;
      String var17 = "Invert";
      var3[2] = var17;
      String var18 = "Outline";
      var3[3] = var18;
      String var19 = "Glass";
      var3[4] = var19;
      String var20 = "Glow";
      var3[5] = var20;
      String var21 = "Hologram";
      var3[6] = var21;
      String var22 = "Prism";
      var3[7] = var22;
      String var23 = "Blur";
      var3[8] = var23;
      String var24 = "Pixelate";
      var3[9] = var24;
      String var25 = "Galaxy";
      var3[10] = var25;
      String var26 = "Neon";
      var3[11] = var26;
      String var27 = "Wisp";
      var3[12] = var27;
      a = var3;
   }
}
