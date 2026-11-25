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
   public static ItemESP a;
   private static final double b = 4096.0;
   private final WorldRenderEvent$Listener c = this::a;
   private boolean d = false;

   public ItemESP() {
      super("Item ESP", "Visual");
      a = this;
      if (this.isEnabled()) {
         this.n();
      }
   }

   @Override
   public void onEnable() {
      this.n();
   }

   @Override
   public void onDisable() {
      this.o();
   }

   private void n() {
      if (!this.d) {
         this.d = true;
         WorldRenderEvent.register(this.c);
      }
   }

   private void o() {
      if (this.d) {
         this.d = false;
         WorldRenderEvent.unregister(this.c);
      }
   }

   public static boolean a() {
      ItemESP itemEsp = a;
      boolean usesShaderGlow;
      if (itemEsp != null && itemEsp.isEnabled() && "Shader Glow".equals(itemEsp.getSetting("Style", "Box"))) {
         usesShaderGlow = true;
      } else {
         usesShaderGlow = false;
      }

      return usesShaderGlow;
   }

   public static int b() {
      ItemESP itemEsp = a;
      int glowColor;
      if (itemEsp == null) {
         glowColor = 16765503;
      } else {
         glowColor = ThemeColors.resolveRgb(itemEsp.getSetting("Glow Color", "#FFD23F"), 16765503, false);
      }

      return glowColor;
   }

   public static float c() {
      ItemESP itemEsp = a;
      float glowRadius;
      if (itemEsp == null) {
         glowRadius = 10.0F;
      } else {
         glowRadius = Math.max(2.0F, Math.min(40.0F, itemEsp.getSetting("Glow Radius", 10.0F)));
      }

      return glowRadius;
   }

   public static boolean a(Entity entity) {
      if (a == null) {
         return false;
      } else {
         double maxDistance = l();
         boolean withinMaxDistance;
         if (!(maxDistance <= 0.5) && !(ClarityRenderUtils.getCameraPos().distanceTo(entity.position()) <= maxDistance)) {
            withinMaxDistance = false;
         } else {
            withinMaxDistance = true;
         }

         return withinMaxDistance;
      }
   }

   private void a(PoseStack poseStack, float partialTick) {
      if (this.isEnabled()) {
         if (!a()) {
            Minecraft minecraftClient = Minecraft.getInstance();
            if (minecraftClient != null && minecraftClient.level != null && minecraftClient.player != null) {
               boolean throughWalls = d();
               boolean fillEnabled = e();
               boolean outlineEnabled = h();
               double maxDistance = l();
               float outlineThickness = k();
               int fillColor = b(f(), g());
               int outlineColor = b(i(), j());
               Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
               java.util.ArrayList entityEntries = new java.util.ArrayList();
               java.util.ArrayList renderEntries = entityEntries;
               int renderedItemCount = 0;

               for (Entity entity : minecraftClient.level.entitiesForRendering()) {
                  if (entity instanceof ItemEntity) {
                     if (renderedItemCount >= 4096.0) {
                        break;
                     }

                     double interpolatedX = entity.xOld + (entity.getX() - entity.xOld) * partialTick;
                     double interpolatedY = entity.yOld + (entity.getY() - entity.yOld) * partialTick;
                     double interpolatedZ = entity.zOld + (entity.getZ() - entity.zOld) * partialTick;
                     Vec3 interpolatedPosition = new Vec3(interpolatedX, interpolatedY, interpolatedZ);
                     double cameraDistance = cameraPosition.distanceTo(interpolatedPosition);
                     if (!(maxDistance > 0.5) || !(cameraDistance > maxDistance)) {
                        float distanceOpacity = 1.0F;
                        if (m() && maxDistance > 0.5) {
                           distanceOpacity = (float)(1.0 - cameraDistance / maxDistance);
                           if (distanceOpacity < 0.0F) {
                              distanceOpacity = 0.0F;
                           }

                           if (distanceOpacity > 1.0F) {
                              distanceOpacity = 1.0F;
                           }
                        }

                        AABB itemBounds = entity.getBoundingBox().move(interpolatedPosition.x - entity.getX(), interpolatedPosition.y - entity.getY(), interpolatedPosition.z - entity.getZ()).inflate(0.05);
                        int fadedOutlineColor = a(outlineColor, distanceOpacity);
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

   public static boolean d() {
      return a.getSetting("Through Walls", true);
   }

   public static boolean e() {
      return a.getSetting("Fill", false);
   }

   public static int f() {
      return a("Fill Color", -16733441, true);
   }

   public static float g() {
      return a.getSetting("Fill Opacity", 0.25F);
   }

   public static boolean h() {
      return a.getSetting("Outline", true);
   }

   public static int i() {
      return a("Outline Color", -10934, false);
   }

   public static float j() {
      return a.getSetting("Outline Opacity", 0.85F);
   }

   public static float k() {
      return a.getSetting("Outline Thickness", 2.0F);
   }

   public static float l() {
      return a.getSetting("Max Distance", 0.0F);
   }

   public static boolean m() {
      return a.getSetting("Distance Fade", false);
   }

   private static int a(int argbColor, float opacity) {
      int alpha = Math.round((argbColor >>> 24 & 0xFF) * opacity);
      if (alpha < 0) {
         alpha = 0;
      } else if (alpha > 255) {
         alpha = 255;
      }

      return alpha << 24 | argbColor & 16777215;
   }

   private static int a(String settingName, int fallbackArgb, boolean useSecondAccent) {
      return ThemeColors.resolveArgb(a.getSetting(settingName, ""), fallbackArgb, useSecondAccent);
   }

   private static int b(int rgbColor, float opacity) {
      return Math.round(a(opacity) * 255.0F) << 24 | rgbColor & 16777215;
   }

   private static float a(float opacity) {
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
