package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.combat.AimAssist;
import need.clarity.modules.visual.cosmetics.CosmeticAnchor;
import need.clarity.modules.visual.cosmetics.CosmeticTransform;
import need.clarity.modules.visual.cosmetics.CosmeticEntityPose;
import need.clarity.render.worldfx.CosmeticFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$CosmeticBatch;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import need.clarity.util.OpaqueControlFlow;

public class Hats extends ModuleBase {
   public static Hats instance;
   private final WorldRenderEvent$Listener renderListener = this::renderHat;
   private boolean renderListenerRegistered = false;
   private final long animationStartTimeNanos = System.nanoTime();

   public Hats() {
      super("Hats", "Visual");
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
   }

   private void registerRenderListener() {
      if (!this.renderListenerRegistered) {
         this.renderListenerRegistered = true;
         WorldRenderEvent.register(this.renderListener);
      }
   }

   private void unregisterRenderListener() {
      if (this.renderListenerRegistered) {
         this.renderListenerRegistered = false;
         WorldRenderEvent.unregister(this.renderListener);
      }
   }

   private void renderHat(PoseStack poseStack, float partialTick) {
      if (this.isEnabled()) {
         Minecraft minecraftClient = Minecraft.getInstance();
         if (minecraftClient != null && minecraftClient.level != null && minecraftClient.player != null) {
            boolean firstPersonWithoutFreecam;
            if (minecraftClient.options.getCameraType().isFirstPerson() && !Freecam.isActive()) {
               firstPersonWithoutFreecam = true;
            } else {
               firstPersonWithoutFreecam = false;
            }

            if (!firstPersonWithoutFreecam || !this.getSetting("Hide In First Person", true)) {
               LocalPlayer player = minecraftClient.player;
               String hatName = this.getSetting("Hat", "China Hat");
               int hatStyleIndex = CosmeticFx.hatStyle(hatName);
               need.clarity.modules.visual.cosmetics.hats.HatStyle hatStyle = need.clarity.modules.visual.cosmetics.hats.HatStyle.findByDisplayName(hatName);
               float renderScale = this.getSetting("Scale", 1.0F);
               float opacity = clampAlpha(this.getSetting("Opacity", 1.0F));
               float heightOffset = this.getSetting("Height", 0.0F);
               boolean animate = this.getSetting("Animate", true);
               boolean renderThroughWalls = this.getSetting("Through Walls", false);
               boolean followHeadTilt = this.getSetting("Follow Head Tilt", true);
               boolean bobEnabled = this.getSetting("Bob", true);
               int primaryColor = ThemeColors.resolveRgb(this.getSetting("Color", ""), -8090, false) & 16777215;
               int secondaryColor = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -26052, true) & 16777215;
               int[] configuredColors = this.getConfiguredColors();
               double centerAlpha = clampAlpha(this.getSetting("Center Alpha", 1.0F));
               double edgeAlpha = clampAlpha(this.getSetting("Edge Alpha", 0.4F));
               double rotationSpeed = this.getSetting("Rotation Speed", -0.2F).floatValue();
               double configuredSpin = this.getSetting("Spin", 0.15F).floatValue();
               boolean hasHeadEquipment;
               if (!player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                  hasHeadEquipment = true;
               } else {
                  hasHeadEquipment = false;
               }

               need.clarity.modules.visual.cosmetics.hats.HatRenderSettings renderSettings = new need.clarity.modules.visual.cosmetics.hats.HatRenderSettings(
                  configuredColors, centerAlpha, edgeAlpha, rotationSpeed, configuredSpin, hasHeadEquipment, bobEnabled
               );
               double interpolatedX = player.xOld + (player.getX() - player.xOld) * partialTick;
               double interpolatedY = player.yOld + (player.getY() - player.yOld) * partialTick;
               double interpolatedZ = player.zOld + (player.getZ() - player.zOld) * partialTick;
               float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
               float headYaw = Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot);
               float interpolatedPitch;
               if (ServerRotations.shouldApply() && AimAssist.hasSilentRotation()) {
                  interpolatedPitch = ServerRotations.lerpPitch(partialTick);
               } else {
                  interpolatedPitch = Mth.lerp(partialTick, player.xRotO, player.getXRot());
               }

               Pose entityPose = player.getPose();
               double bodyYawDegrees = bodyYaw;
               double headYawDegrees = headYaw;
               double pitchDegrees = interpolatedPitch;
               double entityHeight = player.getBbHeight();
               boolean crouching;
               if (entityPose == Pose.CROUCHING) {
                  crouching = true;
               } else {
                  crouching = false;
               }

               boolean swimming;
               if (entityPose == Pose.SWIMMING) {
                  swimming = true;
               } else {
                  swimming = false;
               }

               boolean fallFlying;
               if (entityPose == Pose.FALL_FLYING) {
                  fallFlying = true;
               } else {
                  fallFlying = false;
               }

               double headTiltFollowFactor;
               if (followHeadTilt) {
                  headTiltFollowFactor = 1.0;
               } else {
                  headTiltFollowFactor = 0.0;
               }

               CosmeticEntityPose entityRenderPose = new CosmeticEntityPose(
                  interpolatedX, interpolatedY, interpolatedZ, bodyYawDegrees, headYawDegrees, pitchDegrees, entityHeight, crouching, swimming, fallFlying, headTiltFollowFactor
               );
               CosmeticAnchor cosmeticAnchor = CosmeticAnchor.HEAD;
               CosmeticTransform cosmeticTransform = cosmeticAnchor.createTransform(entityRenderPose).withOffsetTranslation(0.0, 0.234 + heightOffset, 0.0);
               if (hatStyleIndex >= 0) {
                  double animationElapsedSeconds = (System.nanoTime() - this.animationStartTimeNanos) / 1.0E9;
                  double hatScale = renderScale;
                  float[] primaryColorComponents = CosmeticFx.rgb(primaryColor);
                  float[] secondaryColorComponents = CosmeticFx.rgb(secondaryColor);
                  double animationRotation;
                  if (animate) {
                     animationRotation = animationElapsedSeconds % 3600.0;
                  } else {
                     animationRotation = 0.0;
                  }

                  float animationRotationDegrees = (float)animationRotation;
                  float spinAmount = this.getSetting("Spin", 0.15F);
                  boolean animateBob;
                  if (bobEnabled && animate) {
                     animateBob = true;
                  } else {
                     animateBob = false;
                  }

                  CosmeticFx.hat(hatStyleIndex, cosmeticTransform, hatScale, primaryColorComponents, secondaryColorComponents, opacity, renderThroughWalls, animationRotationDegrees, spinAmount, animateBob);
               } else {
                  byte visibilityMode;
                  if (Chams.instance != null && Chams.instance.isEnabled() && Chams.throughWalls() && !Chams.hideSelf()) {
                     visibilityMode = 2;
                  } else {
                     byte defaultVisibilityMode;
                     if (renderThroughWalls) {
                        defaultVisibilityMode = 1;
                     } else {
                        defaultVisibilityMode = 0;
                     }

                     visibilityMode = defaultVisibilityMode;
                  }

                  double animationElapsedSeconds = (System.nanoTime() - this.animationStartTimeNanos) / 1.0E9;
                  ClarityRenderUtils$CosmeticBatch cosmeticBatch = ClarityRenderUtils.beginCosmetics(poseStack, visibilityMode);
                  double contextOpacity = opacity;
                  double contextAnimationTime = animationElapsedSeconds;
                  need.clarity.modules.visual.cosmetics.CosmeticRenderContext renderContext = new need.clarity.modules.visual.cosmetics.CosmeticRenderContext(
                     cosmeticBatch, primaryColor, secondaryColor, contextOpacity, contextAnimationTime, animate
                  );
                  Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
                  double[] cameraPositionComponents = new double[3];
                  double cameraX = cameraPosition.x;
                  cameraPositionComponents[0] = cameraX;
                  double cameraY = cameraPosition.y;
                  cameraPositionComponents[1] = cameraY;
                  double cameraZ = cameraPosition.z;
                  cameraPositionComponents[2] = cameraZ;
                  renderContext.cameraPosition = cameraPositionComponents;
                  renderContext.setTransform(cosmeticTransform, renderScale);
                  hatStyle.createRenderer(renderSettings).render(renderContext);
                  cosmeticBatch.end();
               }
            }
         }
      }
   }

   private int[] getConfiguredColors() {
      if (!"Custom".equals(this.getSetting("Color Mode", "Sync"))) {
         int[] colors = new int[1];
         int defaultColor = ThemeColors.resolveArgb("", -16714844, false);
         colors[0] = defaultColor;
         return colors;
      } else {
         String colorCount = this.getSetting("Color Count", "Quartet");
         byte colorCountVariant = -1;
         int transformedColorCountHash = colorCount.hashCode() ^ 1897650355;
         switch (OpaqueControlFlow.transformSwitchKey(transformedColorCountHash)) {
            case 186879129:
               if (colorCount.equals("Duo")) {
                  colorCountVariant = 1;
               }
               break;
            case 190581592:
               if (colorCount.equals("Triple")) {
                  colorCountVariant = 2;
               }
               break;
            case 191227055:
               if (colorCount.equals("Solo")) {
                  colorCountVariant = 0;
               }
         }

         int transformedColorCountVariant = colorCountVariant ^ 1361317637;
         int[] colors;
         switch (OpaqueControlFlow.transformSwitchKey(transformedColorCountVariant)) {
            case 221613107:
               colors = new int[2];
               int firstDuoColor = this.resolveConfiguredColor("Color 1", "#FFE96B", false);
               colors[0] = firstDuoColor;
               int secondDuoColor = this.resolveConfiguredColor("Color 2", "#3B5B30", true);
               colors[1] = secondDuoColor;
               break;
            case 221613113:
               colors = new int[3];
               int firstTripleColor = this.resolveConfiguredColor("Color 1", "#FFE96B", false);
               colors[0] = firstTripleColor;
               int secondTripleColor = this.resolveConfiguredColor("Color 2", "#3B5B30", true);
               colors[1] = secondTripleColor;
               int thirdTripleColor = this.resolveConfiguredColor("Color 3", "#9A4676", false);
               colors[2] = thirdTripleColor;
               break;
            case 221613117:
               colors = new int[1];
               int onlyColor = this.resolveConfiguredColor("Color 1", "#FFE96B", false);
               colors[0] = onlyColor;
               break;
            default:
               colors = new int[4];
               int firstQuartetColor = this.resolveConfiguredColor("Color 1", "#FFE96B", false);
               colors[0] = firstQuartetColor;
               int secondQuartetColor = this.resolveConfiguredColor("Color 2", "#3B5B30", true);
               colors[1] = secondQuartetColor;
               int thirdQuartetColor = this.resolveConfiguredColor("Color 3", "#9A4676", false);
               colors[2] = thirdQuartetColor;
               int fourthQuartetColor = this.resolveConfiguredColor("Color 4", "#F9B9EB", true);
               colors[3] = fourthQuartetColor;
         }

         return colors;
      }
   }

   private int resolveConfiguredColor(String settingName, String defaultColor, boolean useAlternateAlpha) {
      return ThemeColors.resolveArgb(this.getSetting(settingName, defaultColor), -16714844, useAlternateAlpha);
   }

   private static float clampAlpha(float alpha) {
      float clampedAlpha;
      if (alpha < 0.0F) {
         clampedAlpha = 0.0F;
      } else if (alpha > 1.0F) {
         clampedAlpha = 1.0F;
      } else {
         clampedAlpha = alpha;
      }

      return clampedAlpha;
   }
}
