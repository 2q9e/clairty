package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.visual.cosmetics.CosmeticAnchor;
import need.clarity.modules.visual.cosmetics.aura.AuraOrbitSettings;
import need.clarity.modules.visual.cosmetics.aura.AuraOrbitMath;
import need.clarity.modules.visual.cosmetics.aura.AuraCircleRenderer;
import need.clarity.modules.visual.cosmetics.aura.AuraCircleSettings;
import need.clarity.modules.visual.cosmetics.aura.AuraElement;
import need.clarity.modules.visual.cosmetics.aura.AuraElementSettings;
import need.clarity.modules.visual.cosmetics.aura.AuraIcosphereRenderer;
import need.clarity.modules.visual.cosmetics.aura.AuraOrbitStyle;
import need.clarity.modules.visual.cosmetics.aura.AuraRippleSample;
import need.clarity.render.worldfx.ShapeFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$CosmeticBatch;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class Aura extends ModuleBase {
   public static Aura instance;
   private final WorldRenderEvent$Listener worldRenderListener = this::renderAura;
   private boolean renderListenerRegistered = false;
   private final long creationTimeNanos = System.nanoTime();
   private long lastRenderTimeNanos = 0L;
   private double orbitPhase = 0.0;
   private double rotationDegrees = 0.0;
   private long lastMotionSampleTimeNanos = 0L;
   private double lastMotionSampleX = 0.0;
   private double lastMotionSampleZ = 0.0;
   private double horizontalSpeed = 0.0;
   private static final int MAX_HIT_RIPPLES = 4;
   private static final double MAX_NEARBY_ENTITY_DISTANCE_SQUARED = 64.0;
   private final List<double[]> hitRippleDirections = new java.util.ArrayList<>();
   private int previousHurtTime;
   static final String ORBITING_STYLE = "Orbiting";
   static final String ENERGY_SPHERE_STYLE = "Energy Sphere";
   static final String LIGHTNING_ARCS_STYLE = "Lightning Arcs";
   static final String GROUND_RUNES_STYLE = "Ground Runes";
   static final String ELEMENTAL_STYLE = "Elemental";

   private String selectedStyle() {
      String configuredStyle = this.getSetting("Mode", "");
      if (ShapeFx.auraStyle(configuredStyle) >= 0) {
         return configuredStyle;
      } else if (ORBITING_STYLE.equals(configuredStyle)
         || ENERGY_SPHERE_STYLE.equals(configuredStyle)
         || LIGHTNING_ARCS_STYLE.equals(configuredStyle)
         || GROUND_RUNES_STYLE.equals(configuredStyle)
         || ELEMENTAL_STYLE.equals(configuredStyle)) {
         return configuredStyle;
      } else if (this.getSetting(ENERGY_SPHERE_STYLE, false)) {
         return ENERGY_SPHERE_STYLE;
      } else {
         return this.getSetting(LIGHTNING_ARCS_STYLE, false) ? LIGHTNING_ARCS_STYLE : ORBITING_STYLE;
      }
   }

   public Aura() {
      super("Aura", "Visual");
      instance = this;
      if (this.isEnabled()) {
         this.registerRenderListener();
      }
   }

   @Override
   public void onEnable() {
      this.registerRenderListener();
   }

   @Override
   public void onDisable() {
      this.unregisterRenderListener();
      this.lastRenderTimeNanos = 0L;
      this.hitRippleDirections.clear();
      this.previousHurtTime = 0;
      this.lastMotionSampleTimeNanos = 0L;
      this.horizontalSpeed = 0.0;
   }

   private void registerRenderListener() {
      if (!this.renderListenerRegistered) {
         this.renderListenerRegistered = true;
         WorldRenderEvent.register(this.worldRenderListener);
      }
   }

   private void unregisterRenderListener() {
      if (this.renderListenerRegistered) {
         this.renderListenerRegistered = false;
         WorldRenderEvent.unregister(this.worldRenderListener);
      }
   }

   private void renderAura(PoseStack poseStack, float tickDelta) {
      if (!this.isEnabled()) {
         return;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft == null || minecraft.level == null || minecraft.player == null) {
         return;
      }

      LocalPlayer player = minecraft.player;
      double elapsedSeconds = (System.nanoTime() - this.creationTimeNanos) / 1.0E9;
      this.updateHitRippleState(minecraft, player, elapsedSeconds);
      this.updateHorizontalMotion(player, tickDelta);

      boolean firstPerson = minecraft.options.getCameraType().isFirstPerson() && !Freecam.isActive();
      if (firstPerson && this.getSetting("Hide In First Person", false)) {
         return;
      }

      String styleName = this.selectedStyle();
      boolean orbiting = ORBITING_STYLE.equals(styleName);
      boolean energySphere = ENERGY_SPHERE_STYLE.equals(styleName);
      boolean lightningArcs = LIGHTNING_ARCS_STYLE.equals(styleName);
      boolean groundRunes = GROUND_RUNES_STYLE.equals(styleName);
      boolean elemental = ELEMENTAL_STYLE.equals(styleName);
      AuraOrbitStyle orbitStyle = need.clarity.modules.visual.cosmetics.aura.AuraOrbitStyle.findByDisplayName(this.getSetting("Orbit Style", "Shards"));
      AuraElement element = need.clarity.modules.visual.cosmetics.aura.AuraElement.findByDisplayName(this.getSetting("Element", "Flame"));
      float scale = this.getSetting("Scale", 1.0F);
      float opacity = clampOpacity(this.getSetting("Opacity", 1.0F));
      float heightOffset = this.getSetting("Height", 0.0F);
      float speed = this.getSetting("Speed", 0.25F);
      boolean animate = this.getSetting("Animate", true);
      boolean throughWalls = this.getSetting("Through Walls", false);
      int primaryColor = ThemeColors.resolveRgb(this.getSetting("Color", ""), -9443329, false) & 16777215;
      int secondaryColor = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -5936129, true) & 16777215;
      if (elemental && this.getSetting("Natural Colors", true)) {
         primaryColor = element.primaryColor;
         secondaryColor = element.secondaryColor;
      }

      long renderTimeNanos = System.nanoTime();
      double renderDeltaSeconds = this.lastRenderTimeNanos == 0L
         ? 0.0
         : Math.min(0.1, (renderTimeNanos - this.lastRenderTimeNanos) / 1.0E9);
      this.lastRenderTimeNanos = renderTimeNanos;
      need.clarity.modules.visual.cosmetics.aura.AuraMotionParameters motion = need.clarity.modules.visual.cosmetics.aura.AuraOrbitMath.motionParameters(
         this.horizontalSpeed, this.getSetting("Speed Reaction", 1.0F).floatValue()
      );
      if (animate) {
         this.orbitPhase += renderDeltaSeconds * speed * motion.turn();
         if (this.orbitPhase > 10000.0 || this.orbitPhase < -10000.0) {
            this.orbitPhase %= 1.0;
         }

         this.rotationDegrees += renderDeltaSeconds * motion.clock();
         if (this.rotationDegrees > 100000.0) {
            this.rotationDegrees %= 3600.0;
         }
      }

      int elementCount = this.getSetting("Count", 5);
      double orbitRadius = this.getSetting("Radius", 1.0F).floatValue() * motion.radius();
      AuraOrbitSettings orbitSettings = new AuraOrbitSettings(elementCount, orbitRadius, this.orbitPhase, speed);
      double playerX = player.xOld + (player.getX() - player.xOld) * tickDelta;
      double playerY = player.yOld + (player.getY() - player.yOld) * tickDelta;
      double playerZ = player.zOld + (player.getZ() - player.zOld) * tickDelta;
      float bodyYaw = Mth.rotLerp(tickDelta, player.yBodyRotO, player.yBodyRot);
      float headYaw = Mth.rotLerp(tickDelta, player.yHeadRotO, player.yHeadRot);
      float pitch = Mth.lerp(tickDelta, player.xRotO, player.getXRot());
      Pose playerPose = player.getPose();
      double playerHeight = player.getBbHeight();
      need.clarity.modules.visual.cosmetics.CosmeticEntityPose entityPose = new need.clarity.modules.visual.cosmetics.CosmeticEntityPose(
         playerX,
         playerY,
         playerZ,
         bodyYaw,
         headYaw,
         pitch,
         playerHeight,
         playerPose == Pose.CROUCHING,
         playerPose == Pose.SWIMMING,
         playerPose == Pose.FALL_FLYING,
         1.0
      );
      int shapeStyle = ShapeFx.auraStyle(styleName);
      if (shapeStyle >= 0) {
         ShapeFx.aura(
            shapeStyle,
            playerX,
            playerY + heightOffset,
            playerZ,
            player.getBbHeight(),
            scale * (float)motion.radius(),
            this.getSetting("Radius", 1.0F),
            elementCount,
            ShapeFx.rgb(primaryColor),
            ShapeFx.rgb(secondaryColor),
            opacity,
            (float)(this.rotationDegrees % 3600.0),
            throughWalls
         );
         return;
      }

      CosmeticAnchor anchor = !groundRunes && !elemental ? CosmeticAnchor.CENTER : CosmeticAnchor.FEET;
      need.clarity.modules.visual.cosmetics.CosmeticTransform transform = anchor.createTransform(entityPose).withOffsetTranslation(0.0, heightOffset, 0.0);
      byte wallMode;
      if (Chams.instance != null && Chams.instance.isEnabled() && Chams.throughWalls() && !Chams.hideSelf()) {
         wallMode = 2;
      } else {
         wallMode = throughWalls ? (byte)1 : (byte)0;
      }

      ClarityRenderUtils$CosmeticBatch batch = ClarityRenderUtils.beginCosmetics(poseStack, wallMode);
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext = new need.clarity.modules.visual.cosmetics.CosmeticRenderContext(
         batch, primaryColor, secondaryColor, opacity, this.rotationDegrees, animate
      );
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      renderContext.cameraPosition = new double[]{cameraPosition.x, cameraPosition.y, cameraPosition.z};
      renderContext.setTransform(transform, scale);
      if (orbiting) {
         orbitStyle.createRenderer(orbitSettings).render(renderContext);
      } else if (energySphere) {
         double sphereRadius = this.getSetting("Sphere Radius", 1.2F).floatValue();
         int sphereDetail = "Low".equalsIgnoreCase(this.getSetting("Sphere Detail", "High")) ? 2 : 3;
         List<AuraRippleSample> rippleSamples = this.getSetting("Hit Ripple", true)
            ? this.buildRippleSamples(transform, elapsedSeconds)
            : List.of();
         need.clarity.modules.visual.cosmetics.aura.AuraIcosphereSettings sphereSettings = new need.clarity.modules.visual.cosmetics.aura.AuraIcosphereSettings(
            sphereRadius, sphereDetail, rippleSamples
         );
         new AuraIcosphereRenderer(sphereSettings).render(renderContext);
      } else if (lightningArcs) {
         int arcCount = this.getSetting("Arc Count", 6);
         double arcReach = this.getSetting("Arc Reach", 1.2F).floatValue() * motion.reach();
         int crackleRate = this.getSetting("Crackle Rate", 20).intValue();
         need.clarity.modules.visual.cosmetics.aura.AuraParticleSettings particleSettings = new need.clarity.modules.visual.cosmetics.aura.AuraParticleSettings(
            arcCount, arcReach, crackleRate, 600
         );
         new need.clarity.modules.visual.cosmetics.aura.AuraParticleOrbitRenderer(particleSettings).render(renderContext);
      } else if (groundRunes) {
         double circleRadius = this.getSetting("Circle Radius", 1.5F).floatValue() * motion.radius();
         AuraCircleSettings circleSettings = new AuraCircleSettings(circleRadius, this.orbitPhase);
         new AuraCircleRenderer(circleSettings).render(renderContext);
      } else if (elemental) {
         double elementRadius = this.getSetting("Radius", 1.0F).floatValue() * motion.radius();
         AuraElementSettings elementSettings = new AuraElementSettings(elementRadius, player.getBbHeight());
         element.createRenderer(elementSettings).render(renderContext);
      }

      batch.end();
   }

   private void updateHorizontalMotion(Player player, float tickDelta) {
      long sampleTimeNanos = System.nanoTime();
      double interpolatedX = player.xOld + (player.getX() - player.xOld) * tickDelta;
      double interpolatedZ = player.zOld + (player.getZ() - player.zOld) * tickDelta;
      double elapsedSeconds = this.lastMotionSampleTimeNanos == 0L
         ? 0.0
         : (sampleTimeNanos - this.lastMotionSampleTimeNanos) / 1.0E9;

      if (this.lastMotionSampleTimeNanos == 0L || !(elapsedSeconds < 0.002)) {
         if (this.lastMotionSampleTimeNanos != 0L && elapsedSeconds <= 0.25) {
            double distance = Math.hypot(interpolatedX - this.lastMotionSampleX, interpolatedZ - this.lastMotionSampleZ);
            if (distance <= need.clarity.modules.visual.cosmetics.aura.AuraOrbitMath.MAX_MOTION_SAMPLE_DISTANCE) {
               this.horizontalSpeed = need.clarity.modules.visual.cosmetics.aura.AuraOrbitMath.smoothUnitValue(
                  this.horizontalSpeed,
                  need.clarity.modules.visual.cosmetics.aura.AuraOrbitMath.motionProgressFromSpeed(distance / elapsedSeconds),
                  elapsedSeconds
               );
            }
         }

         this.lastMotionSampleX = interpolatedX;
         this.lastMotionSampleZ = interpolatedZ;
         this.lastMotionSampleTimeNanos = sampleTimeNanos;
      }
   }

   private void updateHitRippleState(Minecraft minecraft, Player player, double elapsedSeconds) {
      this.hitRippleDirections.removeIf(direction -> elapsedSeconds - direction[3] > 1.3);
      int hurtTime = player.hurtTime;
      boolean wasHitThisFrame = hurtTime > this.previousHurtTime && hurtTime > 0;
      this.previousHurtTime = hurtTime;
      if (!wasHitThisFrame || !ENERGY_SPHERE_STYLE.equals(this.selectedStyle()) || !this.getSetting("Hit Ripple", true)) {
         return;
      }

      double playerX = player.getX();
      double playerCenterY = player.getY() + player.getBbHeight() * 0.5;
      double playerZ = player.getZ();
      double nearestDistanceSquared = MAX_NEARBY_ENTITY_DISTANCE_SQUARED;
      double directionX = 0.0;
      double directionY = 0.0;
      double directionZ = 0.0;
      boolean foundNearbyEntity = false;

      for (Entity entity : minecraft.level.entitiesForRendering()) {
         if (entity != player && entity instanceof LivingEntity livingEntity && !livingEntity.isRemoved()) {
            double offsetX = livingEntity.getX() - playerX;
            double offsetY = livingEntity.getY() + livingEntity.getBbHeight() * 0.5 - playerCenterY;
            double offsetZ = livingEntity.getZ() - playerZ;
            double distanceSquared = offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ;
            if (distanceSquared < nearestDistanceSquared && distanceSquared > 1.0E-6) {
               nearestDistanceSquared = distanceSquared;
               directionX = offsetX;
               directionY = offsetY;
               directionZ = offsetZ;
               foundNearbyEntity = true;
            }
         }
      }

      if (!foundNearbyEntity) {
         double bodyYawRadians = Math.toRadians(player.yBodyRot);
         directionX = -Math.sin(bodyYawRadians);
         directionY = 0.25;
         directionZ = Math.cos(bodyYawRadians);
      }

      double directionLength = Math.sqrt(directionX * directionX + directionY * directionY + directionZ * directionZ);
      if (this.hitRippleDirections.size() >= MAX_HIT_RIPPLES) {
         this.hitRippleDirections.remove(0);
      }

      this.hitRippleDirections.add(new double[]{
         directionX / directionLength,
         directionY / directionLength,
         directionZ / directionLength,
         elapsedSeconds
      });
   }

   private List<AuraRippleSample> buildRippleSamples(need.clarity.modules.visual.cosmetics.CosmeticTransform transform, double elapsedSeconds) {
      List<AuraRippleSample> rippleSamples = new java.util.ArrayList<>(this.hitRippleDirections.size());
      for (double[] direction : this.hitRippleDirections) {
         double localDirectionX = direction[0] * transform.xAxisX + direction[1] * transform.xAxisY + direction[2] * transform.xAxisZ;
         double localDirectionY = direction[0] * transform.yAxisX + direction[1] * transform.yAxisY + direction[2] * transform.yAxisZ;
         double localDirectionZ = direction[0] * transform.zAxisX + direction[1] * transform.zAxisY + direction[2] * transform.zAxisZ;
         double rippleAgeSeconds = elapsedSeconds - direction[3];
         rippleSamples.add(new AuraRippleSample(localDirectionX, localDirectionY, localDirectionZ, rippleAgeSeconds));
      }

      return rippleSamples;
   }

   private static float clampOpacity(float opacity) {
      if (opacity < 0.0F) {
         return 0.0F;
      }

      return opacity > 1.0F ? 1.0F : opacity;
   }
}
