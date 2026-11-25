package need.clarity.modules.visual;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Comparator;
import java.util.List;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.config.ClarityConfig;
import need.clarity.modules.ModuleBase;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class Tracers extends ModuleBase {
   private static Tracers instance;
   private final WorldRenderEvent$Listener renderListener = this::renderLines;
   public static final String ARROW_STYLE = "Arrows";
   private static final String CROSSHAIR_ARROW_STYLE = "Crosshair Arrows";

   public Tracers() {
      super("Tracers", "Visual");
      instance = this;
   }

   @Override
   public void onEnable() {
      WorldRenderEvent.register(this.renderListener);
   }

   @Override
   public void onDisable() {
      WorldRenderEvent.unregister(this.renderListener);
   }

   public static boolean isArrowStyleActive() {
      Tracers tracers = instance;
      if (tracers == null || !tracers.isEnabled()) {
         return false;
      }

      String style = tracers.getSetting("Style", "Lines");
      return ARROW_STYLE.equals(style) || CROSSHAIR_ARROW_STYLE.equals(style);
   }

   public String getArrowTextureKey() {
      return switch (this.getArrowImageStyle()) {
         case "Triangle 1" -> "arrow_triangle1";
         case "Triangle 2" -> "arrow_triangle2";
         default -> "arrow_smooth";
      };
   }

   public float getArrowImageScale() {
      return switch (this.getArrowImageStyle()) {
         case "Triangle 1" -> 0.052F;
         case "Triangle 2" -> 0.071F;
         default -> 0.098F;
      };
   }

   private String getArrowImageStyle() {
      return this.getSetting("Arrow Image", "Smooth");
   }

   public float getArrowDistance() {
      return this.getSetting("Arrow Distance", 60.0F);
   }

   public float getArrowScale() {
      return this.getSetting("Arrow Scale", 22.0F);
   }

   private TracerSnapshot buildSnapshot(float partialTick) {
      Minecraft minecraft = Minecraft.getInstance();
      int alpha = this.getSetting("Alpha", 200);
      int playerArgb = resolveColorWithAlpha(this.getSetting("Player Colour", "#ff4444"), alpha, false);
      int mobArgb = resolveColorWithAlpha(this.getSetting("Mob Colour", "#44ff44"), alpha, true);
      int entityArgb = resolveColorWithAlpha(this.getSetting("Tracer Colour", "#ffb52e"), alpha, false);
      boolean includePlayers = this.isCategoryEnabled("Players");
      boolean includeMobs = this.isCategoryEnabled("Mobs");
      boolean includeEntities = this.isCategoryEnabled("Entities");
      List<Vec3> players = new java.util.ArrayList<>();
      List<Vec3> mobs = new java.util.ArrayList<>();
      List<Vec3> entities = new java.util.ArrayList<>();

      for (Entity entity : minecraft.level.entitiesForRendering()) {
         if (entity != minecraft.player && entity.isAlive()) {
            double x = entity.xOld + (entity.getX() - entity.xOld) * partialTick;
            double y = entity.yOld + (entity.getY() - entity.yOld) * partialTick + entity.getBbHeight() * 0.5;
            double z = entity.zOld + (entity.getZ() - entity.zOld) * partialTick;
            Vec3 position = new Vec3(x, y, z);
            if (includePlayers && entity instanceof Player) {
               players.add(position);
            } else if (includeMobs && entity instanceof Mob) {
               mobs.add(position);
            } else if (includeEntities && !(entity instanceof LivingEntity)) {
               entities.add(position);
            }
         }
      }

      return new TracerSnapshot(players, mobs, entities, playerArgb, mobArgb, withAlpha(entityArgb, alpha / 2));
   }

   public List<TracerMarker> getHudMarkers(float partialTick) {
      Minecraft minecraft = Minecraft.getInstance();
      List<TracerMarker> markers = new java.util.ArrayList<>();
      if (minecraft.level == null || minecraft.player == null) {
         return markers;
      }

      TracerSnapshot snapshot = this.buildSnapshot(partialTick);
      for (Vec3 position : snapshot.players()) {
         markers.add(new TracerMarker(position, snapshot.playerArgb()));
      }

      for (Vec3 position : snapshot.mobs()) {
         markers.add(new TracerMarker(position, snapshot.mobArgb()));
      }

      for (Vec3 position : snapshot.entities()) {
         markers.add(new TracerMarker(position, snapshot.entityArgb()));
      }

      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      markers.sort(Comparator.comparingDouble((TracerMarker marker) -> marker.pos().distanceToSqr(cameraPosition)).reversed());
      return markers;
   }

   private void renderLines(PoseStack poseStack, float partialTick) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null || minecraft.player == null || isArrowStyleActive()) {
         return;
      }

      int alpha = this.getSetting("Alpha", 200);
      float thickness = this.getSetting("Thickness", 2.0F);
      TracerSnapshot snapshot = this.buildSnapshot(partialTick);
      List<Vec3> players = snapshot.players();
      List<Vec3> mobs = snapshot.mobs();
      List<Vec3> entities = snapshot.entities();
      if (!players.isEmpty()) {
         ClarityRenderUtils.drawTracers(poseStack, partialTick, players, snapshot.playerArgb(), thickness);
      }

      if (!mobs.isEmpty()) {
         ClarityRenderUtils.drawTracers(poseStack, partialTick, mobs, snapshot.mobArgb(), thickness);
      }

      if (!entities.isEmpty()) {
         int entityArgb = withAlpha(snapshot.entityArgb(), alpha / 2);
         ClarityRenderUtils.drawTracers(poseStack, partialTick, entities, entityArgb, thickness);
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   private boolean isCategoryEnabled(String category) {
      try {
         JsonObject tracersConfig = ClarityConfig.getCurrent().getAsJsonObject("Tracers");
         if (tracersConfig == null) {
            return true;
         }

         JsonObject values = tracersConfig.getAsJsonObject("values");
         if (values == null) {
            return true;
         }

         JsonElement selectedCategories = values.get("Tracer Mode");
         if (selectedCategories == null || !selectedCategories.isJsonArray()) {
            return true;
         }

         for (JsonElement selectedCategory : selectedCategories.getAsJsonArray()) {
            if (selectedCategory.isJsonPrimitive() && category.equals(selectedCategory.getAsString())) {
               return true;
            }
         }

         return false;
      } catch (Exception ignored) {
         // Missing or malformed saved settings should leave tracer categories enabled.
         return true;
      }
   }

   private static int resolveColorWithAlpha(String color, int alpha, boolean allowAlpha) {
      int rgb = ThemeColors.resolveRgb(color, 16758062, allowAlpha);
      int alphaBits = (alpha & 0xFF) << 24;
      return alphaBits | rgb & 16777215;
   }

   private static int withAlpha(int argb, int alpha) {
      return argb & 16777215 | (alpha & 0xFF) << 24;
   }

   public static Tracers getInstance() {
      return instance;
   }
}
