package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$ESPEntry;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TNTTimer extends ModuleBase {
   public static TNTTimer instance;

   private final WorldRenderEvent$Listener worldRenderListener = this::renderTntBoxes;
   private boolean renderListenerRegistered;

   public TNTTimer() {
      super("TNT Timer", "Visual");
      instance = this;
      if (this.isEnabled()) {
         this.registerWorldRenderListener();
      }
   }

   public static boolean isModuleEnabled() {
      return instance != null && instance.isEnabled();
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
         WorldRenderEvent.register(this.worldRenderListener);
      }
   }

   private void unregisterWorldRenderListener() {
      if (this.renderListenerRegistered) {
         this.renderListenerRegistered = false;
         WorldRenderEvent.unregister(this.worldRenderListener);
      }
   }

   private void renderTntBoxes(PoseStack poseStack, float partialTick) {
      if (!this.isEnabled()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.level == null) {
         return;
      }

      double maxDistance = maxDistance();
      boolean throughWalls = throughWalls();
      int safeColor = safeColor();
      int dangerColor = dangerColor();
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      ArrayList<ClarityRenderUtils$ESPEntry> boxes = new ArrayList<>();

      for (Entity entity : minecraft.level.entitiesForRendering()) {
         if (entity instanceof PrimedTnt tnt
            && (!(maxDistance > 0.5) || !(cameraPosition.distanceTo(tnt.position()) > maxDistance))) {
            float fuseProgress = clamp01(tnt.getFuse() / 80.0F);
            int color = interpolateRgb(dangerColor, safeColor, fuseProgress) & 0xFFFFFF;
            AABB bounds = tnt.getBoundingBox().inflate(0.1);
            boxes.add(new ClarityRenderUtils$ESPEntry(bounds, 0xFF000000 | color));
         }
      }

      if (!boxes.isEmpty()) {
         ClarityRenderUtils.drawEspBoxes(poseStack, boxes, false, 0, true, throughWalls, false, outlineThickness());
      }
   }

   public static double maxDistance() {
      return instance.getSetting("Max Distance", 0.0F).floatValue();
   }

   public static boolean throughWalls() {
      return instance.getSetting("Through Walls", true);
   }

   public static float outlineThickness() {
      return instance.getSetting("Outline Thickness", 2.0F);
   }

   public static int safeColor() {
      return ThemeColors.resolveArgb(instance.getSetting("Safe Color", ""), -12845218, false);
   }

   public static int dangerColor() {
      return ThemeColors.resolveArgb(instance.getSetting("Danger Color", ""), -50373, true);
   }

   private static float clamp01(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }

   private static int interpolateRgb(int startColor, int endColor, float amount) {
      int startRed = startColor >> 16 & 0xFF;
      int startGreen = startColor >> 8 & 0xFF;
      int startBlue = startColor & 0xFF;
      int endRed = endColor >> 16 & 0xFF;
      int endGreen = endColor >> 8 & 0xFF;
      int endBlue = endColor & 0xFF;
      int red = Math.round(startRed + (endRed - startRed) * amount);
      int green = Math.round(startGreen + (endGreen - startGreen) * amount);
      int blue = Math.round(startBlue + (endBlue - startBlue) * amount);
      return red << 16 | green << 8 | blue;
   }
}
