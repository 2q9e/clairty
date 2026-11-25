package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.api.Hooks;
import need.clarity.modules.ModuleBase;
import need.clarity.render.PlayerESPRenderer;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$ESPEntry;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;

public class PlayerESP extends ModuleBase {
   public static PlayerESP instance;
   private final WorldRenderEvent$Listener renderListener = this::renderPlayers;
   private boolean renderListenerRegistered;

   public PlayerESP() {
      super("Player ESP", "Visual");
      instance = this;
      if (this.isEnabled()) {
         this.registerWorldRenderListener();
      }

      Hooks.obj0("PlayerESP.mode", PlayerESP::mode);
      Hooks.obj0("PlayerESP.boxStyle", PlayerESP::boxStyle);
      Hooks.bool0("PlayerESP.outlineEnabled", PlayerESP::outlineEnabled);
      Hooks.dbl0("PlayerESP.outlineThickness", PlayerESP::outlineThickness);
      Hooks.bool0("PlayerESP.fillEnabled", PlayerESP::fillEnabled);
      Hooks.dbl0("PlayerESP.fillColor", PlayerESP::fillColorArgb);
      Hooks.dbl0("PlayerESP.fillOpacity", PlayerESP::fillOpacity);
      Hooks.bool0("PlayerESP.throughWalls", PlayerESP::throughWalls);
   }

   @Override
   public void onEnable() {
      this.registerWorldRenderListener();
   }

   @Override
   public void onDisable() {
      this.unregisterWorldRenderListener();
   }

   private void registerWorldRenderListener() {
      if (!this.renderListenerRegistered) {
         this.renderListenerRegistered = true;
         WorldRenderEvent.register(this.renderListener);
      }
   }

   private void unregisterWorldRenderListener() {
      if (this.renderListenerRegistered) {
         this.renderListenerRegistered = false;
         WorldRenderEvent.unregister(this.renderListener);
      }
   }

   private void renderPlayers(PoseStack poseStack, float partialTick) {
      if (!this.isEnabled()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.level == null || minecraft.player == null) {
         return;
      }

      boolean hideSelf = hideSelf();
      boolean hideInvisible = hideInvisible();
      boolean hideTeammates = hideTeammates();
      boolean smoothPosition = smoothPosition();
      boolean useHealthColors = healthColorEnabled();
      boolean useChroma = chromaEnabled();
      float chromaSpeed = chromaSpeed();
      float maxDistance = maxDistance();
      float fadeDistance = maxDistance > 0.5F ? maxDistance : 32.0F;
      int outlineColor = outlineColorArgb();
      int healthLowColor = healthLowColorArgb();
      int healthHighColor = healthHighColorArgb();
      double currentTimeSeconds = System.nanoTime() / 1.0E9;
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      LocalPlayer localPlayer = minecraft.player;
      List<ClarityRenderUtils$ESPEntry> entries = new ArrayList<>();

      for (Player player : minecraft.level.players()) {
         if ((player == localPlayer && hideSelf)
            || !player.isAlive()
            || player.isSpectator()
            || (hideInvisible && player.isInvisible())
            || (hideTeammates && areTeammates(player, localPlayer))) {
            continue;
         }

         Vec3 renderPosition = smoothPosition ? player.getPosition(partialTick) : player.position();
         AABB renderBounds = player.getBoundingBox().move(
            renderPosition.x - player.getX(),
            renderPosition.y - player.getY(),
            renderPosition.z - player.getZ()
         );
         double distance = cameraPosition.distanceTo(renderPosition);
         if (maxDistance > 0.5F && distance > maxDistance) {
            continue;
         }

         float entryOpacity = 1.0F;
         if (distanceFadeEnabled()) {
            entryOpacity = clamp01((float)(1.0 - distance / fadeDistance));
         }

         int rgb;
         if (useChroma) {
            float hue = (float)(currentTimeSeconds * chromaSpeed + renderPosition.x * 0.03 + renderPosition.y * 0.02 + renderPosition.z * 0.03);
            rgb = hsbToRgb(hue, 1.0F, 1.0F);
         } else if (useHealthColors) {
            float healthFraction = player.getHealth() / Math.max(1.0F, player.getMaxHealth());
            rgb = interpolateRgb(healthLowColor, healthHighColor, clamp01(healthFraction));
         } else {
            rgb = outlineColor & 0xFFFFFF;
         }

         int argb = Math.round(255.0F * entryOpacity) << 24 | rgb & 0xFFFFFF;
         entries.add(new ClarityRenderUtils$ESPEntry(renderBounds, argb));
      }

      if (!entries.isEmpty()) {
         PlayerESPRenderer.render(poseStack, entries, partialTick);
      }
   }

   private static boolean areTeammates(Player firstPlayer, Player secondPlayer) {
      PlayerTeam firstTeam = firstPlayer.getTeam();
      PlayerTeam secondTeam = secondPlayer.getTeam();
      if (firstTeam == null || secondTeam == null) {
         return false;
      }

      String firstTeamName = firstTeam.getName();
      String secondTeamName = secondTeam.getName();
      return firstTeamName != null && firstTeamName.equals(secondTeamName);
   }

   private static float clamp01(float value) {
      if (value < 0.0F) {
         return 0.0F;
      }
      if (value > 1.0F) {
         return 1.0F;
      }
      return value;
   }

   private static int interpolateRgb(int startRgb, int endRgb, float fraction) {
      float startRed = (startRgb >> 16 & 0xFF) / 255.0F;
      float startGreen = (startRgb >> 8 & 0xFF) / 255.0F;
      float startBlue = (startRgb & 0xFF) / 255.0F;
      float endRed = (endRgb >> 16 & 0xFF) / 255.0F;
      float endGreen = (endRgb >> 8 & 0xFF) / 255.0F;
      float endBlue = (endRgb & 0xFF) / 255.0F;
      int red = Math.round((startRed + (endRed - startRed) * fraction) * 255.0F);
      int green = Math.round((startGreen + (endGreen - startGreen) * fraction) * 255.0F);
      int blue = Math.round((startBlue + (endBlue - startBlue) * fraction) * 255.0F);
      return red << 16 | green << 8 | blue;
   }

   private static int hsbToRgb(float hue, float saturation, float brightness) {
      float huePosition = (hue - (float)Math.floor(hue)) * 6.0F;
      int hueSector = (int)huePosition;
      float sectorFraction = huePosition - hueSector;
      float minimum = brightness * (1.0F - saturation);
      float descending = brightness * (1.0F - saturation * sectorFraction);
      float ascending = brightness * (1.0F - saturation * (1.0F - sectorFraction));
      float red;
      float green;
      float blue;

      switch (hueSector % 6) {
         case 0 -> {
            red = brightness;
            green = ascending;
            blue = minimum;
         }
         case 1 -> {
            red = descending;
            green = brightness;
            blue = minimum;
         }
         case 2 -> {
            red = minimum;
            green = brightness;
            blue = ascending;
         }
         case 3 -> {
            red = minimum;
            green = descending;
            blue = brightness;
         }
         case 4 -> {
            red = ascending;
            green = minimum;
            blue = brightness;
         }
         default -> {
            red = brightness;
            green = minimum;
            blue = descending;
         }
      }

      int redByte = Math.round(red * 255.0F);
      int greenByte = Math.round(green * 255.0F);
      int blueByte = Math.round(blue * 255.0F);
      return redByte << 16 | greenByte << 8 | blueByte;
   }

   public static String mode() {
      String selectedMode = instance != null ? instance.getSetting("Mode", "Outline") : "Outline";
      return "Box".equals(selectedMode) || "3D".equals(selectedMode) || "Outline".equals(selectedMode)
         ? selectedMode
         : "Outline";
   }

   public static boolean outlineEnabled() {
      return instance.getSetting("Outline", true);
   }

   public static int outlineColorArgb() {
      return resolveColorArgb(instance.getSetting("Outline Color", ""), -16733441, false);
   }

   public static float outlineThickness() {
      return instance.getSetting("Outline Thickness", 2.0F);
   }

   public static boolean fillEnabled() {
      return instance.getSetting("Fill", false);
   }

   public static int fillColorArgb() {
      return resolveColorArgb(instance.getSetting("Fill Color", ""), -16733441, true);
   }

   public static float fillOpacity() {
      return instance.getSetting("Fill Opacity", 0.25F);
   }

   public static String boxStyle() {
      return instance.getSetting("Box Style", "Full");
   }

   public static boolean chromaEnabled() {
      return instance.getSetting("Chroma", false);
   }

   public static float chromaSpeed() {
      return instance.getSetting("Chroma Speed", 0.3F);
   }

   public static boolean healthColorEnabled() {
      return instance.getSetting("Health Color", false);
   }

   public static int healthLowColorArgb() {
      return resolveColorArgb(instance.getSetting("Health Low", ""), -50373, true);
   }

   public static int healthHighColorArgb() {
      return resolveColorArgb(instance.getSetting("Health High", ""), -12845218, false);
   }

   public static float maxDistance() {
      return instance.getSetting("Max Distance", 0.0F);
   }

   public static boolean distanceFadeEnabled() {
      return instance.getSetting("Distance Fade", false);
   }

   public static boolean throughWalls() {
      return instance.getSetting("Through Walls", true);
   }

   public static boolean hideInvisible() {
      return instance.getSetting("Hide Invisible", true);
   }

   public static boolean hideTeammates() {
      return instance.getSetting("Hide Teammates", false);
   }

   public static boolean hideSelf() {
      return instance.getSetting("Hide Self", true);
   }

   public static boolean smoothPosition() {
      return instance.getSetting("Smooth", true);
   }

   private static int resolveColorArgb(String color, int fallbackArgb, boolean allowTheme) {
      return ThemeColors.resolveArgb(color, fallbackArgb, allowTheme);
   }
}
