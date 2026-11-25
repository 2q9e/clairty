package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.api.ChamsApi;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.visual.cosmetics.CosmeticAnchor;
import need.clarity.modules.visual.cosmetics.CosmeticEntityPose;
import need.clarity.modules.visual.cosmetics.CosmeticRenderContext;
import need.clarity.modules.visual.cosmetics.CosmeticTransform;
import need.clarity.modules.visual.cosmetics.kill_effect.KillEffectGroundFunction;
import need.clarity.modules.visual.cosmetics.kill_effect.KillEffectInstance;
import need.clarity.modules.visual.cosmetics.kill_effect.KillEffectSettings;
import need.clarity.modules.visual.cosmetics.kill_effect.KillEffectStyle;
import need.clarity.modules.visual.cosmetics.kill_effect.KillEffectTimeline;
import need.clarity.render.worldfx.KillFx;
import need.clarity.render.worldfx.ScanFx;
import need.clarity.render.worldfx.ShapeFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$CosmeticBatch;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public class KillEffect extends ModuleBase {
   public static KillEffect instance;
   private final Map<Integer, Float> lastKnownHealthByEntityId;
   private final KillEffectTimeline timeline;
   private final Map<Long, Integer> groundHeightByColumn;
   private ClientLevel activeLevel;
   private final WorldRenderEvent$Listener renderListener;
   private boolean renderListenerRegistered;

   public KillEffect() {
      super("Kill Effect", "Visual");
      this.lastKnownHealthByEntityId = new HashMap<>();
      this.timeline = new KillEffectTimeline();
      this.groundHeightByColumn = new HashMap<>();
      this.activeLevel = null;
      this.renderListener = this::renderKillEffects;
      this.renderListenerRegistered = false;
      instance = this;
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
      this.lastKnownHealthByEntityId.clear();
      this.timeline.clear();
      this.groundHeightByColumn.clear();
      this.activeLevel = null;
      KillFx.clear();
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

   @Override
   public void onTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.player == null || minecraft.level == null) {
         return;
      }

      if (minecraft.level != this.activeLevel) {
         this.activeLevel = minecraft.level;
         this.lastKnownHealthByEntityId.clear();
         this.timeline.clear();
         ScanFx.clear();
      }

      double maxDistance = this.getSetting("Max Distance", 0.0F).doubleValue();
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      this.lastKnownHealthByEntityId.keySet().removeIf(entityId -> minecraft.level.getEntity(entityId) == null);

      for (Entity entity : minecraft.level.entitiesForRendering()) {
         if (entity instanceof LivingEntity livingEntity) {
            float currentHealth = livingEntity.getHealth();
            Float previousHealth = this.lastKnownHealthByEntityId.put(livingEntity.getId(), currentHealth);
            boolean justDied = previousHealth != null && previousHealth > 0.0F && currentHealth <= 0.0F;
            boolean withinDistance = !(maxDistance > 0.5) || !(cameraPosition.distanceTo(livingEntity.position()) > maxDistance);
            if (justDied && withinDistance) {
               this.spawnKillEffect(livingEntity);
            }
         }
      }
   }

   private KillEffectStyle selectedEffectStyle() {
      KillEffectStyle selectedStyle = KillEffectStyle.findByDisplayName(this.getSetting("Effect", "Shockwave"));
      return selectedStyle != null ? selectedStyle : KillEffectStyle.SHOCKWAVE;
   }

   private void spawnKillEffect(LivingEntity entity) {
      String effectName = this.getSetting("Effect", "Shockwave");
      if ("Wireframe Scan".equals(effectName)) {
         Vec3 center = entity.getBoundingBox().getCenter();
         ScanFx.spawn(center.x, center.y, center.z, this.getSetting("Scan Range", 14.0F), this.getSetting("Scan Speed", 10.0F));
         return;
      }

      int builtInStyle = KillFx.style(effectName);
      if (builtInStyle >= 0) {
         Vec3 entityPosition = entity.position();
         KillFx.spawn(builtInStyle, entityPosition.x, entityPosition.y, entityPosition.z, entity.getBbWidth(), entity.getBbHeight());
         return;
      }

      KillEffectStyle style = this.selectedEffectStyle();
      double maxRadius = this.getSetting("Max Radius", 5.0F).doubleValue();
      double lifetimeSeconds;
      if (style == KillEffectStyle.SHOCKWAVE) {
         double speed = Math.max(0.5, this.getSetting("Speed", 8.0F).doubleValue());
         lifetimeSeconds = Math.max(0.1, maxRadius / speed);
      } else {
         lifetimeSeconds = Math.max(0.5, Math.min(10.0, this.getSetting("Duration", 2.5F).doubleValue()));
      }

      int segmentCount = this.getSetting("Points", 64);
      long startTimeNanos = System.nanoTime();
      Vec3 position = entity.position();
      int seed = KillEffectTimeline.mixSeed(entity.getId(), startTimeNanos / 1_000_000L);
      KillEffectInstance killEffectInstance = new KillEffectInstance(
         style,
         position.x,
         position.y,
         position.z,
         entity.getBbWidth(),
         entity.getBbHeight(),
         startTimeNanos / 1.0E9,
         lifetimeSeconds,
         maxRadius,
         segmentCount,
         seed
      );
      this.timeline.add(killEffectInstance);
   }

   private void renderKillEffects(PoseStack poseStack, float partialTick) {
      if (!this.isEnabled()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.level == null || minecraft.player == null) {
         return;
      }

      if (!ScanFx.isEmpty()) {
         int primaryRgb = ThemeColors.resolveRgb(this.getSetting("Color", ""), -12845218, false) & 0xFFFFFF;
         int secondaryRgb = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -3604522, true) & 0xFFFFFF;
         float[] scanPrimaryColor = ShapeFx.rgb(primaryRgb);
         float[] scanSecondaryColor = ShapeFx.rgb(secondaryRgb);
         for (int channel = 0; channel < scanPrimaryColor.length; channel++) {
            scanPrimaryColor[channel] = scanPrimaryColor[channel] * 0.45F + 0.55F;
         }

         ScanFx.render(
            partialTick,
            clamp01(this.getSetting("Opacity", 0.9F)),
            this.getSetting("Through Walls", true),
            scanPrimaryColor,
            scanSecondaryColor
         );
      }

      int primaryRgb = ThemeColors.resolveRgb(this.getSetting("Color", ""), -12845218, false) & 0xFFFFFF;
      int secondaryRgb = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -3604522, true) & 0xFFFFFF;
      float scale = Math.max(0.1F, this.getSetting("Scale", 1.0F));
      float opacity = clamp01(this.getSetting("Opacity", 0.9F));
      boolean throughWalls = this.getSetting("Through Walls", true);
      boolean naturalColors = this.getSetting("Natural Colors", true);
      KillFx.render(scale, opacity, throughWalls, naturalColors, ShapeFx.rgb(primaryRgb), ShapeFx.rgb(secondaryRgb));

      double currentTimeSeconds = System.nanoTime() / 1.0E9;
      this.timeline.removeExpired(currentTimeSeconds);
      if (this.timeline.isEmpty()) {
         return;
      }

      boolean chamsForceThroughWalls = Chams.instance != null && Chams.instance.isEnabled() && ChamsApi.isThroughWalls();
      int cosmeticRenderMode = chamsForceThroughWalls ? 2 : throughWalls ? 1 : 0;
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      this.groundHeightByColumn.clear();
      ClarityRenderUtils$CosmeticBatch cosmeticBatch = ClarityRenderUtils.beginCosmetics(poseStack, cosmeticRenderMode);

      for (KillEffectInstance effect : this.timeline.effects()) {
         CosmeticEntityPose entityPose = CosmeticEntityPose.fromBodyPose(effect.x(), effect.y(), effect.z(), 0.0, effect.height());
         CosmeticTransform transform = CosmeticAnchor.FEET.createTransform(entityPose);
         KillEffectGroundFunction groundFunction = this.createGroundFunction(minecraft, transform, scale);
         KillEffectSettings settings = effect.toSettingsAt(currentTimeSeconds, groundFunction);
         KillEffectStyle style = effect.style();
         int effectPrimaryColor = primaryRgb;
         int effectSecondaryColor = secondaryRgb;
         if (style.hasPresetColors() && naturalColors) {
            effectPrimaryColor = style.presetPrimaryColor;
            effectSecondaryColor = style.presetSecondaryColor;
         }

         CosmeticRenderContext renderContext = new CosmeticRenderContext(
            cosmeticBatch,
            effectPrimaryColor,
            effectSecondaryColor,
            opacity,
            settings.age(),
            true
         );
         renderContext.cameraPosition = new double[]{cameraPosition.x, cameraPosition.y, cameraPosition.z};
         renderContext.setTransform(transform, scale);
         style.createRenderer(settings).render(renderContext);
      }

      cosmeticBatch.end();
   }

   private KillEffectGroundFunction createGroundFunction(Minecraft minecraft, CosmeticTransform transform, double scale) {
      return (localX, localZ) -> {
         double[] worldPosition = transform.transformPosition(localX * scale, 0.0, localZ * scale);
         int blockX = (int)Math.floor(worldPosition[0]);
         int blockZ = (int)Math.floor(worldPosition[2]);
         long columnKey = (long)blockX << 32 ^ blockZ & 0xFFFFFFFFL;
         Integer groundY = this.groundHeightByColumn.get(columnKey);
         if (groundY == null) {
            groundY = minecraft.level.getHeight(Types.MOTION_BLOCKING, blockX, blockZ);
            this.groundHeightByColumn.put(columnKey, groundY);
         }

         double adjustedGroundY = Math.abs(groundY - transform.translationY) > 2.0 ? transform.translationY : groundY;
         return (adjustedGroundY - transform.translationY) / scale;
      };
   }

   private static float clamp01(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }
}
