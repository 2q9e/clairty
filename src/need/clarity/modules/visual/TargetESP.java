package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.api.ChamsApi;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.combat.AimAssist;
import need.clarity.modules.visual.cosmetics.CosmeticAnchor;
import need.clarity.modules.visual.cosmetics.CosmeticTransform;
import need.clarity.modules.visual.cosmetics.CosmeticEntityPose;
import need.clarity.modules.visual.cosmetics.CosmeticColorUtils;
import need.clarity.render.FxTextures;
import need.clarity.render.esp.ShaderEspRenderer;
import need.clarity.render.worldfx.CorpseFx;
import need.clarity.render.worldfx.ShapeFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$CosmeticBatch;
import need.clarity.util.ClarityRenderUtils$ESPEntry;
import need.clarity.util.ClarityRenderUtils$TexBatch;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TargetESP extends ModuleBase {
   public static TargetESP instance;
   private final WorldRenderEvent$Listener worldRenderListener = this::renderTargetEsp;
   private boolean renderListenerRegistered = false;
   private long lastCosmeticFrameTimeNanos = 0L;
   private double cosmeticAnimationPhase = 0.0;
   private double cosmeticRotationTime = 0.0;
   private int transitionTargetId = Integer.MIN_VALUE;
   private long targetTransitionStartNanos = 0L;
   private int hitFlashTargetId = Integer.MIN_VALUE;
   private int previousTargetHurtTime = 0;
   private long hitFlashStartNanos = 0L;
   private double hitFlashProgress = 0.0;
   private int hitFlashColor = 16711680;
   private int comboTargetId = Integer.MIN_VALUE;

   public TargetESP() {
      super("Target ESP", "Visual");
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
      this.lastCosmeticFrameTimeNanos = 0L;
      this.transitionTargetId = Integer.MIN_VALUE;
      this.resetHitFlashState();
      ShaderEspRenderer.setComboTarget(Integer.MIN_VALUE);
      this.comboTargetId = Integer.MIN_VALUE;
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

   private void renderTargetEsp(PoseStack poseStack, float tickDelta) {
      if (this.isEnabled()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft != null && minecraft.level != null && minecraft.player != null) {
            LivingEntity target = null;

            try {
               target = AimAssist.getTarget();
            } catch (Throwable ignored) {
            }

            String configuredMode = this.getSetting("Mode", "Box");
            int comboStyle = ShapeFx.comboStyle(configuredMode);
            int primaryRgb = ThemeColors.resolveRgb(this.getSetting("Color", ""), -50373, false) & 16777215;
            int secondaryRgb = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -19635, true) & 16777215;
            CorpseFx.render(ShapeFx.rgb(primaryRgb), ShapeFx.rgb(secondaryRgb), this.getSetting("Through Walls", true));
            if (comboStyle >= 0) {
               if (target != null && target.isDeadOrDying()) {
                  ShaderEspRenderer.requestCorpse(target.getId(), comboStyle);
                  this.comboTargetId = Integer.MIN_VALUE;
               } else if (target != null && target.isAlive()) {
                  this.comboTargetId = target.getId();
                  ShaderEspRenderer.setComboTarget(this.comboTargetId);
               } else if (this.comboTargetId != Integer.MIN_VALUE) {
                  Entity previousTarget = minecraft.level.getEntity(this.comboTargetId);
                  if (previousTarget instanceof LivingEntity && ((LivingEntity)previousTarget).isDeadOrDying()) {
                     ShaderEspRenderer.requestCorpse(this.comboTargetId, comboStyle);
                  } else {
                     ShaderEspRenderer.setComboTarget(Integer.MIN_VALUE);
                  }

                  this.comboTargetId = Integer.MIN_VALUE;
               }
            } else if (this.comboTargetId != Integer.MIN_VALUE) {
               ShaderEspRenderer.setComboTarget(Integer.MIN_VALUE);
               this.comboTargetId = Integer.MIN_VALUE;
            }

            if (target != null && target.isAlive()) {
               this.updateHitFlashState(target);
               String targetMode = this.getSetting("Mode", "Box");
               int targetShapeStyle = ShapeFx.targetStyle(targetMode);
               if (targetShapeStyle >= 0) {
                  this.renderShapeTargetEffect(tickDelta, target, targetShapeStyle);
               } else if ("Image".equals(targetMode)) {
                  this.renderImageTargetEffect(poseStack, tickDelta, target);
               } else {
                  need.clarity.modules.visual.cosmetics.target_esp.TargetEffectStyle effectStyle = need.clarity.modules.visual.cosmetics.target_esp.TargetEffectStyle.findByDisplayName(targetMode);
                  if (effectStyle != null) {
                     this.renderCosmeticTargetEffect(poseStack, tickDelta, target, effectStyle);
                  } else {
                     boolean fillEnabled = this.getSetting("Fill", false);
                     boolean throughWalls = this.getSetting("Through Walls", true);
                     int outlineRgb = this.applyHitFlashColor(ThemeColors.resolveRgb(this.getSetting("Color", ""), -50373, false));
                     int fillRgb = this.applyHitFlashColor(ThemeColors.resolveRgb(this.getSetting("Fill Color", ""), -50373, true));
                     float outlineOpacity = this.getSetting("Outline Opacity", 0.9F);
                     float fillOpacity = this.getSetting("Fill Opacity", 0.2F);
                     int outlineArgb = Math.round(clampOpacity(outlineOpacity) * 255.0F) << 24 | outlineRgb & 16777215;
                     int fillArgb = Math.round(clampOpacity(fillOpacity) * 255.0F) << 24 | fillRgb & 16777215;
                     AABB targetBounds = target.getBoundingBox().inflate(0.12);
                     List<ClarityRenderUtils$ESPEntry> entries = List.of(new ClarityRenderUtils$ESPEntry(targetBounds, outlineArgb));
                     float outlineThickness = this.getSetting("Outline Thickness", 2.0F);
                     ClarityRenderUtils.drawEspBoxes(poseStack, entries, fillEnabled, fillArgb, true, throughWalls, false, outlineThickness);
                  }
               }
            } else {
               this.transitionTargetId = Integer.MIN_VALUE;
               this.lastCosmeticFrameTimeNanos = 0L;
               this.resetHitFlashState();
            }
         }
      }
   }

   private void renderShapeTargetEffect(float tickDelta, LivingEntity target, int styleIndex) {
      long currentTimeNanos = System.nanoTime();
      if (target.getId() != this.transitionTargetId) {
         this.transitionTargetId = target.getId();
         this.targetTransitionStartNanos = currentTimeNanos;
      }

      double transitionElapsedSeconds = (currentTimeNanos - this.targetTransitionStartNanos) / 1.0E9;
      float transitionProgress = (float)Math.min(1.0, transitionElapsedSeconds / 0.35);
      float speed = this.getSetting("Speed", 0.4F);
      double currentTimeSeconds = currentTimeNanos / 1.0E9;
      double rotationSpeed = Math.max(0.1, Math.abs(speed) * 2.5);
      float rotationDegrees = (float)(currentTimeSeconds * rotationSpeed % 3600.0);
      int primaryRgb = this.applyHitFlashColor(ThemeColors.resolveRgb(this.getSetting("Color", ""), -50373, false)) & 16777215;
      int secondaryRgb = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -19635, true) & 16777215;
      float scale = this.getSetting("Scale", 1.0F);
      double targetX = target.xOld + (target.getX() - target.xOld) * tickDelta;
      double targetY = target.yOld + (target.getY() - target.yOld) * tickDelta;
      double targetZ = target.zOld + (target.getZ() - target.zOld) * tickDelta;
      float targetWidth = target.getBbWidth() * scale;
      float targetHeight = target.getBbHeight() * scale;
      float[] primaryColor = ShapeFx.rgb(primaryRgb);
      float[] secondaryColor = ShapeFx.rgb(secondaryRgb);
      float hitFlashAmount = (float)this.hitFlashProgress;
      boolean throughWalls = this.getSetting("Through Walls", true);
      ShapeFx.target(
         styleIndex,
         targetX,
         targetY,
         targetZ,
         targetWidth,
         targetHeight,
         primaryColor,
         secondaryColor,
         rotationDegrees,
         hitFlashAmount,
         transitionProgress,
         throughWalls
      );
   }

   private void renderCosmeticTargetEffect(
      PoseStack poseStack,
      float tickDelta,
      LivingEntity target,
      need.clarity.modules.visual.cosmetics.target_esp.TargetEffectStyle effectStyle
   ) {
      long currentTimeNanos = System.nanoTime();
      double frameDeltaSeconds;
      if (this.lastCosmeticFrameTimeNanos == 0L) {
         frameDeltaSeconds = 0.0;
      } else {
         frameDeltaSeconds = Math.min(0.1, (currentTimeNanos - this.lastCosmeticFrameTimeNanos) / 1.0E9);
      }

      this.lastCosmeticFrameTimeNanos = currentTimeNanos;
      if (target.getId() != this.transitionTargetId) {
         this.transitionTargetId = target.getId();
         this.targetTransitionStartNanos = currentTimeNanos;
      }

      double targetElapsedSeconds = (currentTimeNanos - this.targetTransitionStartNanos) / 1.0E9;
      boolean animate = this.getSetting("Animate", true);
      float speed = this.getSetting("Speed", 0.4F);
      if (animate) {
         this.cosmeticAnimationPhase += frameDeltaSeconds * speed;
         if (this.cosmeticAnimationPhase > 10000.0 || this.cosmeticAnimationPhase < -10000.0) {
            this.cosmeticAnimationPhase %= 1.0;
         }

         this.cosmeticRotationTime += frameDeltaSeconds;
         if (this.cosmeticRotationTime > 100000.0) {
            this.cosmeticRotationTime %= 3600.0;
         }
      }

      float scale = this.getSetting("Scale", 1.0F);
      float opacity = clampOpacity(this.getSetting("Opacity", 0.9F));
      boolean throughWalls = this.getSetting("Through Walls", true);
      int primaryRgb = ThemeColors.resolveRgb(this.getSetting("Color", ""), -50373, false) & 16777215;
      int secondaryRgb = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -24005, true) & 16777215;
      if (effectStyle.hasPresetColors() && this.getSetting("Natural Colors", true)) {
         primaryRgb = effectStyle.defaultPrimaryColor;
         secondaryRgb = effectStyle.defaultSecondaryColor;
      }

      int primaryColor = this.applyHitFlashColor(primaryRgb);
      int secondaryColor = this.applyHitFlashColor(secondaryRgb);
      CosmeticEntityPose entityPose = CosmeticEntityPose.fromBodyPose(
         target.xOld + (target.getX() - target.xOld) * tickDelta,
         target.yOld + (target.getY() - target.yOld) * tickDelta,
         target.zOld + (target.getZ() - target.zOld) * tickDelta,
         0.0,
         target.getBbHeight()
      );
      CosmeticTransform targetTransform = CosmeticAnchor.CENTER.createTransform(entityPose);
      double targetWidth = target.getBbWidth();
      double targetHeight = target.getBbHeight();
      need.clarity.modules.visual.cosmetics.target_esp.TargetEffectSettings effectSettings = new need.clarity.modules.visual.cosmetics.target_esp.TargetEffectSettings(
         targetWidth, targetHeight, this.cosmeticAnimationPhase, speed, targetElapsedSeconds
      );
      boolean chamsAllowsThroughWalls;
      if (Chams.instance != null && Chams.instance.isEnabled() && ChamsApi.isThroughWalls()) {
         chamsAllowsThroughWalls = true;
      } else {
         chamsAllowsThroughWalls = false;
      }

      byte wallMode;
      if (chamsAllowsThroughWalls) {
         wallMode = 2;
      } else {
         wallMode = throughWalls ? (byte)1 : (byte)0;
      }

      ClarityRenderUtils$CosmeticBatch batch = ClarityRenderUtils.beginCosmetics(poseStack, wallMode);
      need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext = new need.clarity.modules.visual.cosmetics.CosmeticRenderContext(
         batch, primaryColor, secondaryColor, opacity, this.cosmeticRotationTime, animate
      );
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      renderContext.cameraPosition = new double[]{cameraPosition.x, cameraPosition.y, cameraPosition.z};
      renderContext.setTransform(targetTransform, scale);
      effectStyle.createRenderer(effectSettings).render(renderContext);
      batch.end();
   }

   private void renderImageTargetEffect(PoseStack poseStack, float tickDelta, LivingEntity target) {
      Identifier texture = FxTextures.get("target");
      if (texture != null) {
         Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
         double targetX = target.xOld + (target.getX() - target.xOld) * tickDelta;
         double targetY = target.yOld + (target.getY() - target.yOld) * tickDelta + target.getBbHeight() * 0.5;
         double targetZ = target.zOld + (target.getZ() - target.zOld) * tickDelta;
         Vec3 targetCenter = new Vec3(targetX, targetY, targetZ);
         double cameraDistance = cameraPosition.distanceTo(targetCenter);
         if (!(cameraDistance < 0.5)) {
            double cameraOffsetDistance = Math.min(cameraDistance - 0.1, target.getBbWidth() * 0.5 + 0.35);
            Vec3 cameraOffset = cameraPosition.subtract(targetCenter).scale(1.0 / cameraDistance).scale(cameraOffsetDistance);
            Vec3 billboardPosition = targetCenter.add(cameraOffset);
            double perspectiveScale = cameraDistance / Math.max(0.1, cameraDistance - cameraOffsetDistance);
            double baseImageSize = target.getBbHeight() / 3.0 * 0.5 * clamp(this.getSetting("Image Size", 1.0F).floatValue(), 0.2, 4.0);
            double imageSize = baseImageSize * perspectiveScale;
            double spinDegreesPerSecond = this.getSetting("Image Spin", 45.0F).floatValue();
            double elapsedSeconds = System.nanoTime() / 1.0E9;
            double imageRotationRadians = Math.toRadians(elapsedSeconds * spinDegreesPerSecond % 360.0);
            int imageRgb = this.applyHitFlashColor(ThemeColors.resolveRgb(this.getSetting("Image Colour", ""), -50373, false)) & 16777215;
            int imageOpacity = Math.round(clampOpacity(this.getSetting("Image Opacity", 0.9F)) * 255.0F);
            boolean throughWalls = Chams.instance != null && Chams.instance.isEnabled() && ChamsApi.isThroughWalls();

            ClarityRenderUtils$TexBatch textureBatch = ClarityRenderUtils.beginTextured(poseStack, texture, throughWalls);
            textureBatch.billboard(billboardPosition, imageSize, imageSize, imageRotationRadians, imageOpacity << 24 | imageRgb);
            textureBatch.end();
         }
      }
   }

   private void resetHitFlashState() {
      this.hitFlashTargetId = Integer.MIN_VALUE;
      this.previousTargetHurtTime = 0;
      this.hitFlashStartNanos = 0L;
      this.hitFlashProgress = 0.0;
   }

   private void updateHitFlashState(LivingEntity target) {
      if (!this.getSetting("Hit Flash", false)) {
         this.resetHitFlashState();
      } else {
         int hurtTime = target.hurtTime;
         if (target.getId() != this.hitFlashTargetId) {
            this.hitFlashTargetId = target.getId();
            this.previousTargetHurtTime = hurtTime;
            this.hitFlashStartNanos = 0L;
         } else if (hurtTime > this.previousTargetHurtTime) {
            this.hitFlashStartNanos = System.nanoTime();
         }

         this.previousTargetHurtTime = hurtTime;
         this.hitFlashColor = ThemeColors.resolveRgb(this.getSetting("Hit Flash Color", "#FF0000"), -65536, false) & 16777215;
         if (this.hitFlashStartNanos == 0L) {
            this.hitFlashProgress = 0.0;
         } else {
            double durationSeconds = Math.max(0.05, (double)this.getSetting("Hit Flash Duration", 0.35F).floatValue());
            double elapsedSeconds = (System.nanoTime() - this.hitFlashStartNanos) / 1.0E9;
            double normalizedAge = elapsedSeconds / durationSeconds;
            if (normalizedAge >= 1.0) {
               this.hitFlashProgress = 0.0;
               this.hitFlashStartNanos = 0L;
            } else {
               this.hitFlashProgress = 1.0 - normalizedAge * normalizedAge;
            }
         }
      }
   }

   private int applyHitFlashColor(int argbColor) {
      if (this.hitFlashProgress <= 0.0) {
         return argbColor;
      } else {
         int rgbColor = argbColor & 16777215;
         int opaqueBaseColor = 0xFF000000 | rgbColor;
         int opaqueFlashColor = 0xFF000000 | this.hitFlashColor;
         return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.blendArgb(opaqueBaseColor, opaqueFlashColor, this.hitFlashProgress)
               & 16777215
            | argbColor & 0xFF000000;
      }
   }

   private static double clamp(double value, double minimum, double maximum) {
      return Math.max(minimum, Math.min(maximum, value));
   }

   private static float clampOpacity(float opacity) {
      if (opacity < 0.0F) {
         return 0.0F;
      }

      return opacity > 1.0F ? 1.0F : opacity;
   }
}
