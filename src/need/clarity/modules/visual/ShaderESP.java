package need.clarity.modules.visual;

import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;
import need.clarity.util.OpaqueControlFlow;

public class ShaderESP extends ModuleBase {
   public static final String[] a;
   private static ShaderESP b;

   public ShaderESP() {
      super("Shader ESP", "Visual");
      b = this;
   }

   public static boolean a() {
      ShaderESP var1 = b;
      boolean var5;
      if (var1 != null && var1.isEnabled()) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static String b() {
      String var2 = a("Mode", "Glow");

      for (String var6 : a) {
         if (var6.equals(var2)) {
            return var6;
         }
      }

      return "Glow";
   }

   public static String c() {
      return a("Color Mode", "Custom");
   }

   public static boolean d() {
      return "Chroma".equals(c());
   }

   public static float e() {
      return a(a("Glow Radius", 12.0F), 1.0F, 60.0F);
   }

   public static float f() {
      return a(a("Intensity", 1.0F), 0.0F, 3.0F);
   }

   public static float g() {
      return a(a("Fill Opacity", 0.15F), 0.0F, 1.0F);
   }

   public static boolean h() {
      return a("Outline", true);
   }

   public static float i() {
      return a(a("Blur", 10.0F), 0.0F, 40.0F);
   }

   public static float j() {
      return a(a("Tint Amount", 0.35F), 0.0F, 1.0F);
   }

   public static float k() {
      return a(a("Speed", 1.0F), 0.0F, 5.0F);
   }

   public static boolean l() {
      boolean var5;
      if (!a("Self", false)) {
         var5 = true;
      } else {
         var5 = false;
      }

      return var5;
   }

   public static boolean m() {
      return a("Hide Teammates", false);
   }

   public static boolean n() {
      return a("Show Invisible", true);
   }

   public static float o() {
      return Math.max(0.0F, a("Max Distance", 0.0F));
   }

   public static int p() {
      return b == null ? 9075967 : ThemeColors.resolveRgb(b.getSetting("Color", null), 9075967, false);
   }

   public static boolean a(Player var0) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3 != null && var3.player != null && var0 != null) {
         LocalPlayer var4 = var3.player;
         if (var0 == var4 && l()) {
            return false;
         } else if (!var0.isAlive() || var0.isSpectator()) {
            return false;
         } else if (var0.isInvisible() && !n()) {
            return false;
         } else if (var0 != var4 && m() && a(var0, var4)) {
            return false;
         } else {
            float var5 = o();
            boolean var33;
            if (!(var5 <= 0.5F) && !(var4.distanceTo(var0) <= var5)) {
               var33 = false;
            } else {
               var33 = true;
            }

            return var33;
         }
      } else {
         return false;
      }
   }

   public static int b(Player var0) {
      String var6 = c();
      byte var7 = -1;
      int var71 = var6.hashCode() ^ 2100074571;
      switch (OpaqueControlFlow.transformSwitchKey(var71)) {
         case 1710504:
            if (var6.equals("Health")) {
               var7 = 1;
            }
            break;
         case 38130819:
            if (var6.equals("Team")) {
               var7 = 0;
            }
      }

      var71 = var7 ^ 1168798995;

      return switch (OpaqueControlFlow.transformSwitchKey(var71)) {
         case 117049208 -> {
            float var27;
            if (var0.getMaxHealth() > 0.0F) {
               var27 = a(var0.getHealth() / var0.getMaxHealth(), 0.0F, 1.0F);
            } else {
               var27 = 1.0F;
            }

            int var10000 = Math.round(255.0F * Math.min(1.0F, 2.0F - 2.0F * var27));
            int var10 = Math.round(255.0F * Math.min(1.0F, 2.0F * var27));
            yield var10000 << 16 | var10 << 8 | 48;
         }
         case 117049214 -> {
            int var8 = var0.getTeamColor() & 16777215;
            if (var8 == 16777215 && var0.getTeam() == null) {
               yield p();
            } else {
               yield var8;
            }
         }
         default -> p();
      };
   }

   private static <T> T a(String var0, T var1) {
      ShaderESP var5 = b;
      if (var5 == null) {
         return (T)var1;
      } else {
         Object var6 = var5.getSetting(var0, var1);
         if (var1 instanceof Float && var6 instanceof Number) {
            return (T)Float.valueOf(((Number)var6).floatValue());
         } else if (var1 instanceof Boolean && !(var6 instanceof Boolean)) {
            return (T)var1;
         } else {
            return (T)(var1 instanceof String && !(var6 instanceof String) ? var1 : var6);
         }
      }
   }

   private static float a(float var0, float var1, float var2) {
      float var8;
      if (Float.isNaN(var0)) {
         var8 = var1;
      } else {
         var8 = Math.max(var1, Math.min(var2, var0));
      }

      return var8;
   }

   private static boolean a(Player var0, Player var1) {
      PlayerTeam var4 = var0.getTeam();
      PlayerTeam var5 = var1.getTeam();
      if (var4 != null && var5 != null) {
         String var6 = var4.getName();
         boolean var18;
         if (var6 != null && var6.equals(var5.getName())) {
            var18 = true;
         } else {
            var18 = false;
         }

         return var18;
      } else {
         return false;
      }
   }

   static {
      String[] var3 = new String[6];
      String var2 = "Glow";
      var3[0] = var2;
      String var9 = "Blur";
      var3[1] = var9;
      String var10 = "Galaxy";
      var3[2] = var10;
      String var11 = "Prism";
      var3[3] = var11;
      String var12 = "Neon";
      var3[4] = var12;
      String var13 = "Scan";
      var3[5] = var13;
      a = var3;
   }
}
