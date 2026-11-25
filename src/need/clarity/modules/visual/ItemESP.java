package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$ESPEntry;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ItemESP extends ModuleBase {
   public static ItemESP INSTANCE;
   private static final double MAX_RENDERED_ITEMS = 4096.0;
   private final WorldRenderEvent$Listener worldRenderListener = this::onWorldRender;
   private boolean worldRenderListenerRegistered = false;

   public ItemESP() {
      super("Item ESP", "Visual");
      INSTANCE = this;
      if (this.isEnabled()) {
         this.registerWorldRenderListener();
      }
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
      if (!this.worldRenderListenerRegistered) {
         this.worldRenderListenerRegistered = true;
         WorldRenderEvent.register(this.worldRenderListener);
      }
   }

   private void unregisterWorldRenderListener() {
      if (this.worldRenderListenerRegistered) {
         this.worldRenderListenerRegistered = false;
         WorldRenderEvent.unregister(this.worldRenderListener);
      }
   }

   public static boolean usesShaderGlow() {
      ItemESP itemEsp = INSTANCE;
      boolean usesShaderGlow;
      if (itemEsp != null && itemEsp.isEnabled() && "Shader Glow".equals(itemEsp.getSetting("Style", "Box"))) {
         usesShaderGlow = true;
      } else {
         usesShaderGlow = false;
      }

      return usesShaderGlow;
   }

   public static int getGlowColorRgb() {
      ItemESP itemEsp = INSTANCE;
      int glowColor;
      if (itemEsp == null) {
         glowColor = 16765503;
      } else {
         glowColor = ThemeColors.resolveRgb(itemEsp.getSetting("Glow Color", "#FFD23F"), 16765503, false);
      }

      return glowColor;
   }

   public static float getGlowRadius() {
      ItemESP itemEsp = INSTANCE;
      float glowRadius;
      if (itemEsp == null) {
         glowRadius = 10.0F;
      } else {
         glowRadius = Math.max(2.0F, Math.min(40.0F, itemEsp.getSetting("Glow Radius", 10.0F)));
      }

      return glowRadius;
   }

   public static boolean isEntityWithinMaxDistance(Entity entity) {
      if (INSTANCE == null) {
         return false;
      } else {
         double maxDistance = getMaxDistance();
         boolean withinMaxDistance;
         if (!(maxDistance <= 0.5) && !(ClarityRenderUtils.getCameraPos().distanceTo(entity.position()) <= maxDistance)) {
            withinMaxDistance = false;
         } else {
            withinMaxDistance = true;
         }

         return withinMaxDistance;
      }
   }

   private void onWorldRender(PoseStack poseStack, float partialTick) {
      if (this.isEnabled()) {
         if (!usesShaderGlow()) {
            Minecraft minecraftClient = Minecraft.getInstance();
            if (minecraftClient != null && minecraftClient.level != null && minecraftClient.player != null) {
               boolean throughWalls = isThroughWallsEnabled();
               boolean fillEnabled = isFillEnabled();
               boolean outlineEnabled = isOutlineEnabled();
               double maxDistance = getMaxDistance();
               float outlineThickness = getOutlineThickness();
               int fillColor = withOpacity(getFillColorArgb(), getFillOpacity());
               int outlineColor = withOpacity(getOutlineColorArgb(), getOutlineOpacity());
               Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
               java.util.ArrayList entityEntries = new java.util.ArrayList();
               java.util.ArrayList renderEntries = entityEntries;
               int renderedItemCount = 0;

               for (Entity entity : minecraftClient.level.entitiesForRendering()) {
                  if (entity instanceof ItemEntity) {
                     if (renderedItemCount >= MAX_RENDERED_ITEMS) {
                        break;
                     }

                     double interpolatedX = entity.xOld + (entity.getX() - entity.xOld) * partialTick;
                     double interpolatedY = entity.yOld + (entity.getY() - entity.yOld) * partialTick;
                     double interpolatedZ = entity.zOld + (entity.getZ() - entity.zOld) * partialTick;
                     Vec3 interpolatedPosition = new Vec3(interpolatedX, interpolatedY, interpolatedZ);
                     double cameraDistance = cameraPosition.distanceTo(interpolatedPosition);
                     if (!(maxDistance > 0.5) || !(cameraDistance > maxDistance)) {
                        float distanceOpacity = 1.0F;
                        if (isDistanceFadeEnabled() && maxDistance > 0.5) {
                           distanceOpacity = (float)(1.0 - cameraDistance / maxDistance);
                           if (distanceOpacity < 0.0F) {
                              distanceOpacity = 0.0F;
                           }

                           if (distanceOpacity > 1.0F) {
                              distanceOpacity = 1.0F;
                           }
                        }

                        AABB itemBounds = entity.getBoundingBox().move(interpolatedPosition.x - entity.getX(), interpolatedPosition.y - entity.getY(), interpolatedPosition.z - entity.getZ()).inflate(0.05);
                        int fadedOutlineColor = applyOpacityToArgb(outlineColor, distanceOpacity);
                        ClarityRenderUtils$ESPEntry espEntry = new ClarityRenderUtils$ESPEntry(itemBounds, fadedOutlineColor);
                        renderEntries.add(espEntry);
                        renderedItemCount++;
                     }
                  }
               }

               if (!renderEntries.isEmpty()) {
                  ClarityRenderUtils.drawEspBoxes(poseStack, renderEntries, fillEnabled, fillColor, outlineEnabled, throughWalls, false, outlineThickness);
               }
            }
         }
      }
   }

   public static boolean isThroughWallsEnabled() {
      return INSTANCE.getSetting("Through Walls", true);
   }

   public static boolean isFillEnabled() {
      return INSTANCE.getSetting("Fill", false);
   }

   public static int getFillColorArgb() {
      return resolveThemeArgb("Fill Color", -16733441, true);
   }

   public static float getFillOpacity() {
      return INSTANCE.getSetting("Fill Opacity", 0.25F);
   }

   public static boolean isOutlineEnabled() {
      return INSTANCE.getSetting("Outline", true);
   }

   public static int getOutlineColorArgb() {
      return resolveThemeArgb("Outline Color", -10934, false);
   }

   public static float getOutlineOpacity() {
      return INSTANCE.getSetting("Outline Opacity", 0.85F);
   }

   public static float getOutlineThickness() {
      return INSTANCE.getSetting("Outline Thickness", 2.0F);
   }

   public static float getMaxDistance() {
      return INSTANCE.getSetting("Max Distance", 0.0F);
   }

   public static boolean isDistanceFadeEnabled() {
      return INSTANCE.getSetting("Distance Fade", false);
   }

   private static int applyOpacityToArgb(int argbColor, float opacity) {
      int alpha = Math.round((argbColor >>> 24 & 0xFF) * opacity);
      if (alpha < 0) {
         alpha = 0;
      } else if (alpha > 255) {
         alpha = 255;
      }

      return alpha << 24 | argbColor & 16777215;
   }

   private static int resolveThemeArgb(String settingName, int fallbackArgb, boolean useSecondAccent) {
      return ThemeColors.resolveArgb(INSTANCE.getSetting(settingName, ""), fallbackArgb, useSecondAccent);
   }

   private static int withOpacity(int rgbColor, float opacity) {
      return Math.round(clampOpacity(opacity) * 255.0F) << 24 | rgbColor & 16777215;
   }

   private static float clampOpacity(float opacity) {
      float clampedOpacity;
      if (opacity < 0.0F) {
         clampedOpacity = 0.0F;
      } else if (opacity > 1.0F) {
         clampedOpacity = 1.0F;
      } else {
         clampedOpacity = opacity;
      }

      return clampedOpacity;
   }
}
