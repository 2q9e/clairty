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
      ShaderESP shaderEspModule = b;
      boolean enabled;
      if (shaderEspModule != null && shaderEspModule.isEnabled()) {
         enabled = true;
      } else {
         enabled = false;
      }

      return enabled;
   }

   public static String b() {
      String configuredMode = a("Mode", "Glow");

      for (String modeName : a) {
         if (modeName.equals(configuredMode)) {
            return modeName;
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
      boolean shouldHideSelf;
      if (!a("Self", false)) {
         shouldHideSelf = true;
      } else {
         shouldHideSelf = false;
      }

      return shouldHideSelf;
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

   public static boolean a(Player player) {
      Minecraft minecraftClient = Minecraft.getInstance();
      if (minecraftClient != null && minecraftClient.player != null && player != null) {
         LocalPlayer localPlayer = minecraftClient.player;
         if (player == localPlayer && l()) {
            return false;
         } else if (!player.isAlive() || player.isSpectator()) {
            return false;
         } else if (player.isInvisible() && !n()) {
            return false;
         } else if (player != localPlayer && m() && a(player, localPlayer)) {
            return false;
         } else {
            float maximumDistance = o();
            boolean withinDistance;
            if (!(maximumDistance <= 0.5F) && !(localPlayer.distanceTo(player) <= maximumDistance)) {
               withinDistance = false;
            } else {
               withinDistance = true;
            }

            return withinDistance;
         }
      } else {
         return false;
      }
   }

   public static int b(Player player) {
      String colorMode = c();
      byte colorModeVariant = -1;
      int transformedColorModeHash = colorMode.hashCode() ^ 2100074571;
      switch (OpaqueControlFlow.transformSwitchKey(transformedColorModeHash)) {
         case 1710504:
            if (colorMode.equals("Health")) {
               colorModeVariant = 1;
            }
            break;
         case 38130819:
            if (colorMode.equals("Team")) {
               colorModeVariant = 0;
            }
      }

      transformedColorModeHash = colorModeVariant ^ 1168798995;

      return switch (OpaqueControlFlow.transformSwitchKey(transformedColorModeHash)) {
         case 117049208 -> {
            float healthRatio;
            if (player.getMaxHealth() > 0.0F) {
               healthRatio = a(player.getHealth() / player.getMaxHealth(), 0.0F, 1.0F);
            } else {
               healthRatio = 1.0F;
            }

            int redComponent = Math.round(255.0F * Math.min(1.0F, 2.0F - 2.0F * healthRatio));
            int greenComponent = Math.round(255.0F * Math.min(1.0F, 2.0F * healthRatio));
            yield redComponent << 16 | greenComponent << 8 | 48;
         }
         case 117049214 -> {
            int teamColor = player.getTeamColor() & 16777215;
            if (teamColor == 16777215 && player.getTeam() == null) {
               yield p();
            } else {
               yield teamColor;
            }
         }
         default -> p();
      };
   }

   private static <T> T a(String settingName, T defaultValue) {
      ShaderESP shaderEspModule = b;
      if (shaderEspModule == null) {
         return (T)defaultValue;
      } else {
         Object settingValue = shaderEspModule.getSetting(settingName, defaultValue);
         if (defaultValue instanceof Float && settingValue instanceof Number) {
            return (T)Float.valueOf(((Number)settingValue).floatValue());
         } else if (defaultValue instanceof Boolean && !(settingValue instanceof Boolean)) {
            return (T)defaultValue;
         } else {
            return (T)(defaultValue instanceof String && !(settingValue instanceof String) ? defaultValue : settingValue);
         }
      }
   }

   private static float a(float value, float minimum, float maximum) {
      float clampedValue;
      if (Float.isNaN(value)) {
         clampedValue = minimum;
      } else {
         clampedValue = Math.max(minimum, Math.min(maximum, value));
      }

      return clampedValue;
   }

   private static boolean a(Player candidate, Player localPlayer) {
      PlayerTeam candidateTeam = candidate.getTeam();
      PlayerTeam localTeam = localPlayer.getTeam();
      if (candidateTeam != null && localTeam != null) {
         String candidateTeamName = candidateTeam.getName();
         boolean sameTeam;
         if (candidateTeamName != null && candidateTeamName.equals(localTeam.getName())) {
            sameTeam = true;
         } else {
            sameTeam = false;
         }

         return sameTeam;
      } else {
         return false;
      }
   }

   static {
      String[] modeNames = new String[6];
      String glowMode = "Glow";
      modeNames[0] = glowMode;
      String blurMode = "Blur";
      modeNames[1] = blurMode;
      String galaxyMode = "Galaxy";
      modeNames[2] = galaxyMode;
      String prismMode = "Prism";
      modeNames[3] = prismMode;
      String neonMode = "Neon";
      modeNames[4] = neonMode;
      String scanMode = "Scan";
      modeNames[5] = scanMode;
      a = modeNames;
   }
}
