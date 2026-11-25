package need.clarity.modules.visual;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import need.clarity.api.Bus;
import need.clarity.api.IChams;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;

public class Chams extends ModuleBase {
   public static final String[] MODES = {"Color", "Normal"};
   public static Chams instance;
   private static final Map<LivingEntityRenderState, Integer> STATE_TINTS;

   public static void updateRenderState(Avatar avatar, AvatarRenderState renderState) {
      if (instance != null && instance.isEnabled() && shouldApplyChams(avatar)) {
         STATE_TINTS.put(renderState, tintFor(avatar));
      } else {
         STATE_TINTS.remove(renderState);
      }
   }

   public static Integer getStateTint(LivingEntityRenderState renderState) {
      return instance != null && instance.isEnabled() ? STATE_TINTS.get(renderState) : null;
   }

   private static boolean shouldApplyChams(Avatar avatar) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.player == null || !(avatar instanceof Player)) {
         return false;
      }

      LocalPlayer localPlayer = minecraft.player;
      if (avatar == localPlayer && hideSelf()) {
         return false;
      }
      if (!avatar.isAlive() || avatar.isSpectator()) {
         return false;
      }
      if (avatar != localPlayer && hideTeammates() && areTeammates(avatar, localPlayer)) {
         return false;
      }

      float maxDistance = maxDistance();
      return !(maxDistance > 0.5F) || !(localPlayer.distanceTo(avatar) > maxDistance);
   }

   private static int tintFor(Avatar avatar) {
      if (isNormalMode()) {
         int alpha = Math.round(clampUnitInterval(normalOpacity()) * 255.0F);
         return Math.max(8, alpha) << 24 | 0xFFFFFF;
      }

      int rgb = chromaEnabled()
         ? chromaColorForHue((float)(System.nanoTime() / 1.0E9 * chromaSpeed() + avatar.getX() * 0.03 + avatar.getZ() * 0.03))
         : color() & 0xFFFFFF;
      int alpha = Math.round(clampUnitInterval(opacity()) * 255.0F);
      return Math.max(8, alpha) << 24 | rgb;
   }

   public Chams() {
      super("Chams", "Visual");
      instance = this;
      Bus.register(IChams.class, new ChamsApiAdapter());
   }

   public static String mode() {
      if (instance == null) {
         return "Color";
      }

      String selectedMode = instance.getSetting("Mode", "Color");
      for (String supportedMode : MODES) {
         if (supportedMode.equals(selectedMode)) {
            return selectedMode;
         }
      }
      return "Color";
   }

   public static boolean isNormalMode() {
      return "Normal".equals(mode());
   }

   public static int color() {
      return instance == null ? -43776 : ThemeColors.resolveArgb(instance.getSetting("Color", ""), -43776, false);
   }

   public static float opacity() {
      return instance == null ? 0.85F : instance.getSetting("Opacity", 0.85F);
   }

   public static float normalOpacity() {
      return instance == null ? 1.0F : instance.getSetting("Normal Opacity", 1.0F);
   }

   public static boolean renderArmour() {
      return isNormalMode() || instance != null && instance.getSetting("Render Armour", false);
   }

   public static boolean armourThroughWalls() {
      return isNormalMode() || instance == null || instance.getSetting("Armour Through Walls", true);
   }

   public static boolean throughWalls() {
      return instance != null && instance.getSetting("Through Walls", true);
   }

   public static boolean hideSelf() {
      return instance == null || instance.getSetting("Hide Self", true);
   }

   public static boolean hideTeammates() {
      return instance != null && instance.getSetting("Hide Teammates", false);
   }

   public static boolean chromaEnabled() {
      return instance != null && instance.getSetting("Chroma", false);
   }

   public static float chromaSpeed() {
      return instance == null ? 0.3F : instance.getSetting("Chroma Speed", 0.3F);
   }

   public static float maxDistance() {
      return instance == null ? 0.0F : instance.getSetting("Max Distance", 0.0F);
   }

   private static float clampUnitInterval(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }

   private static boolean areTeammates(Entity first, Entity second) {
      PlayerTeam firstTeam = first.getTeam();
      PlayerTeam secondTeam = second.getTeam();
      if (firstTeam == null || secondTeam == null) {
         return false;
      }
      String firstTeamName = firstTeam.getName();
      return firstTeamName != null && firstTeamName.equals(secondTeam.getName());
   }

   private static int chromaColorForHue(float hue) {
      float huePosition = (hue - (float)Math.floor(hue)) * 6.0F;
      int hueSector = (int)huePosition;
      float sectorOffset = huePosition - hueSector;
      float descending = 1.0F - sectorOffset;
      float red;
      float green;
      float blue;
      switch (hueSector % 6) {
         case 0 -> {
            red = 1.0F;
            green = sectorOffset;
            blue = 0.0F;
         }
         case 1 -> {
            red = descending;
            green = 1.0F;
            blue = 0.0F;
         }
         case 2 -> {
            red = 0.0F;
            green = 1.0F;
            blue = sectorOffset;
         }
         case 3 -> {
            red = 0.0F;
            green = descending;
            blue = 1.0F;
         }
         case 4 -> {
            red = sectorOffset;
            green = 0.0F;
            blue = 1.0F;
         }
         default -> {
            red = 1.0F;
            green = 0.0F;
            blue = descending;
         }
      }
      return (int)(red * 255.0F) << 16 | (int)(green * 255.0F) << 8 | (int)(blue * 255.0F);
   }

   static {
      STATE_TINTS = Collections.synchronizedMap(new WeakHashMap<>());
   }
}
