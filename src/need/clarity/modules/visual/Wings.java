package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.visual.cosmetics.CosmeticAnchor;
import need.clarity.modules.visual.cosmetics.CosmeticTransform;
import need.clarity.modules.visual.cosmetics.CosmeticEntityPose;
import need.clarity.render.worldfx.CosmeticFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$CosmeticBatch;
import need.clarity.util.ThemeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class Wings extends ModuleBase {
   public static Wings instance;
   private static final double BASE_FLAP_ANGLE = 0.1;
   private static final double BASE_FOLD_ANGLE = 0.18;
   private final WorldRenderEvent$Listener renderListener = this::renderWings;
   private boolean renderListenerRegistered = false;
   private long lastRenderTimestampNanos = 0L;
   private double flapPhaseRadians = 0.0;
   private double flapAmplitude = 0.0;
   private final long animationStartTimestampNanos = System.nanoTime();

   public Wings() {
      super("Wings", "Visual");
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

   private void renderWings(PoseStack poseStack, float partialTick) {
      if (this.isEnabled()) {
         Minecraft minecraftClient = Minecraft.getInstance();
         if (minecraftClient != null && minecraftClient.level != null && minecraftClient.player != null) {
            boolean renderThroughWalls = this.getSetting("Through Walls", false);
            float renderScale = this.getSetting("Scale", 1.0F);
            float opacity = clampAlpha(this.getSetting("Opacity", 0.85F));
            boolean animate = this.getSetting("Animate", true);
            float flapSpeed = this.getSetting("Flap Speed", 1.0F);
            float verticalOffset = this.getSetting("Y Offset", 0.0F);
            need.clarity.modules.visual.wings.WingStyle wingStyle = need.clarity.modules.visual.wings.WingStyle.fromName(this.getSetting("Style", "Angel"));
            int primaryColor = ThemeColors.resolveRgb(this.getSetting("Color", ""), -16720641, false) & 16777215;
            int secondaryColor = ThemeColors.resolveRgb(this.getSetting("Second Color", ""), -8769793, true) & 16777215;
            LocalPlayer player = minecraftClient.player;
            double interpolatedX = player.xOld + (player.getX() - player.xOld) * partialTick;
            double interpolatedY = player.yOld + (player.getY() - player.yOld) * partialTick;
            double interpolatedZ = player.zOld + (player.getZ() - player.zOld) * partialTick;
            Vec3 interpolatedPosition = new Vec3(interpolatedX, interpolatedY, interpolatedZ);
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

            long currentTimeNanos = System.nanoTime();
            double deltaSeconds;
            if (this.lastRenderTimestampNanos == 0L) {
               deltaSeconds = 0.016;
            } else {
               deltaSeconds = Math.min(0.1, (currentTimeNanos - this.lastRenderTimestampNanos) / 1.0E9);
            }

            this.lastRenderTimestampNanos = currentTimeNanos;
            double elapsedSeconds = (currentTimeNanos - this.animationStartTimestampNanos) / 1.0E9;
            double flapAngle = 0.1;
            double wingFold = 0.18;
            if (animate) {
               double horizontalSpeed = Math.hypot(player.getX() - player.xOld, player.getZ() - player.zOld);
               boolean airborne;
               if (!player.onGround()) {
                  airborne = true;
               } else {
                  airborne = false;
               }

               double targetFlapAmplitude;
               if (airborne) {
                  targetFlapAmplitude = 0.36;
               } else {
                  targetFlapAmplitude = 0.05 + Math.min(horizontalSpeed, 0.3) * 0.35;
               }

               double flapCyclesPerSecond;
               if (airborne) {
                  flapCyclesPerSecond = 2.3;
               } else {
                  flapCyclesPerSecond = 0.7 + Math.min(horizontalSpeed, 0.3) * 3.0;
               }

               double flapSpeedMultiplier = flapSpeed;
               double effectiveFlapSpeed = flapCyclesPerSecond * flapSpeedMultiplier;
               double smoothedFlapAmplitude = this.flapAmplitude + (targetFlapAmplitude - this.flapAmplitude) * Math.min(1.0, deltaSeconds * 6.0);
               this.flapAmplitude = smoothedFlapAmplitude;
               double nextFlapPhase = this.flapPhaseRadians + deltaSeconds * effectiveFlapSpeed * Math.PI * 2.0;
               this.flapPhaseRadians = nextFlapPhase;
               if (this.flapPhaseRadians > 1000000.0) {
                  double wrappedFlapPhase = this.flapPhaseRadians - 1000000.0;
                  this.flapPhaseRadians = wrappedFlapPhase;
               }

               flapAngle = BASE_FLAP_ANGLE + this.flapAmplitude * Math.sin(this.flapPhaseRadians);
               wingFold = Math.max(0.0, BASE_FOLD_ANGLE - this.flapAmplitude * 0.35 * (0.5 + 0.5 * Math.sin(this.flapPhaseRadians)));
            }

            int wingStyleIndex = CosmeticFx.wingStyle(this.getSetting("Style", "Angel"));
            if (wingStyleIndex >= 0) {
               float bodyYaw = player.yBodyRotO + (player.yBodyRot - player.yBodyRotO) * partialTick;
               CosmeticAnchor cosmeticAnchor = CosmeticAnchor.BACK;
               double positionX = interpolatedPosition.x;
               double positionY = interpolatedPosition.y;
               double positionZ = interpolatedPosition.z;
               double bodyYawForPose = bodyYaw;
               double playerHeight = player.getBbHeight();
               CosmeticEntityPose entityPose = CosmeticEntityPose.fromBodyPose(positionX, positionY, positionZ, bodyYawForPose, playerHeight);
               CosmeticTransform cosmeticTransform = cosmeticAnchor.createTransform(entityPose);
               double[] anchorPosition = new double[3];
               double anchorX = cosmeticTransform.translationX;
               anchorPosition[0] = anchorX;
               double anchorYWithOffset = cosmeticTransform.translationY + verticalOffset;
               anchorPosition[1] = anchorYWithOffset;
               double anchorZ = cosmeticTransform.translationZ;
               anchorPosition[2] = anchorZ;
               double negativeBackAnchorXAxisX = -cosmeticTransform.xAxisX;
               double negativeBackAnchorXAxisZ = -cosmeticTransform.xAxisZ;
               double backAnchorZAxisX = cosmeticTransform.zAxisX;
               double backAnchorZAxisZ = cosmeticTransform.zAxisZ;
               double wingScale = 1.1 * renderScale;
               float[] primaryColorComponents = CosmeticFx.rgb(primaryColor);
               float[] secondaryColorComponents = CosmeticFx.rgb(secondaryColor);
               float animationRotation = (float)(elapsedSeconds % 3600.0);
               CosmeticFx.wings(wingStyleIndex, anchorPosition, negativeBackAnchorXAxisX, negativeBackAnchorXAxisZ, backAnchorZAxisX, backAnchorZAxisZ, wingScale, flapAngle, wingFold, primaryColorComponents, secondaryColorComponents, opacity, renderThroughWalls, animationRotation);
            } else {
               this.renderCustomWingStyle(poseStack, player, interpolatedPosition, partialTick, wingStyle, renderScale, primaryColor, secondaryColor, opacity, visibilityMode, animate, elapsedSeconds, flapAngle, wingFold, verticalOffset);
            }
         }
      }
   }

   private void renderCustomWingStyle(
      PoseStack poseStack,
      Player player,
      Vec3 interpolatedPosition,
      float partialTick,
      need.clarity.modules.visual.wings.WingStyle wingStyle,
      float renderScale,
      int primaryColor,
      int secondaryColor,
      float opacity,
      int visibilityMode,
      boolean animate,
      double elapsedSeconds,
      double flapAngle,
      double wingFold,
      float verticalOffset
   ) {
      float bodyYaw = player.yBodyRotO + (player.yBodyRot - player.yBodyRotO) * partialTick;
      CosmeticAnchor cosmeticAnchor = CosmeticAnchor.BACK;
      double positionX = interpolatedPosition.x;
      double positionY = interpolatedPosition.y;
      double positionZ = interpolatedPosition.z;
      double bodyYawForPose = bodyYaw;
      double playerHeight = player.getBbHeight();
      CosmeticEntityPose entityPose = CosmeticEntityPose.fromBodyPose(positionX, positionY, positionZ, bodyYawForPose, playerHeight);
      CosmeticTransform cosmeticTransform = cosmeticAnchor.createTransform(entityPose);
      double backAnchorZAxisX = cosmeticTransform.zAxisX;
      double backAnchorZAxisZ = cosmeticTransform.zAxisZ;
      double negativeBackAnchorXAxisX = -cosmeticTransform.xAxisX;
      double negativeBackAnchorXAxisZ = -cosmeticTransform.xAxisZ;
      double[] anchorPosition = new double[3];
      double anchorX = cosmeticTransform.translationX;
      anchorPosition[0] = anchorX;
      double anchorYWithOffset = cosmeticTransform.translationY + verticalOffset;
      anchorPosition[1] = anchorYWithOffset;
      double anchorZ = cosmeticTransform.translationZ;
      anchorPosition[2] = anchorZ;
      double scaledWingSize = renderScale * wingStyle.scale;
      ClarityRenderUtils$CosmeticBatch cosmeticBatch = ClarityRenderUtils.beginCosmetics(poseStack, visibilityMode);
      double renderOpacity = opacity;
      need.clarity.modules.visual.wings.WingRenderSink wingRenderSink = new need.clarity.modules.visual.wings.WingRenderSink(cosmeticBatch, primaryColor, secondaryColor, renderOpacity, elapsedSeconds, animate);
      wingRenderSink.configureWingTransform(anchorPosition, negativeBackAnchorXAxisX, negativeBackAnchorXAxisZ, backAnchorZAxisX, backAnchorZAxisZ, scaledWingSize, flapAngle, wingFold, 0);
      wingStyle.render(wingRenderSink);
      wingRenderSink.configureWingTransform(anchorPosition, -negativeBackAnchorXAxisX, -negativeBackAnchorXAxisZ, backAnchorZAxisX, backAnchorZAxisZ, scaledWingSize, flapAngle, wingFold, 1);
      wingStyle.render(wingRenderSink);
      cosmeticBatch.end();
   }

   private static float clampAlpha(float value) {
      float clampedValue;
      if (value < 0.0F) {
         clampedValue = 0.0F;
      } else if (value > 1.0F) {
         clampedValue = 1.0F;
      } else {
         clampedValue = value;
      }

      return clampedValue;
   }
}
