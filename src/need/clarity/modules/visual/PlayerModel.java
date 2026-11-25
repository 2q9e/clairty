package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.WorldRenderEvent;
import need.clarity.WorldRenderEvent$Listener;
import need.clarity.modules.ModuleBase;
import need.clarity.modules.combat.AimAssist;
import need.clarity.modules.visual.player_model.PlayerModelGeometry;
import need.clarity.modules.visual.player_model.PlayerModelTriangleRenderer;
import need.clarity.render.KennyPipeline;
import need.clarity.util.ClarityRenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class PlayerModel extends ModuleBase {
   public static PlayerModel instance;
   private final WorldRenderEvent$Listener worldRenderListener = this::handleWorldRender;
   private boolean worldRenderListenerRegistered = false;
   private long lastFrameTimeNanos = 0L;
   private double motionPhase = 0.0;
   private double walkingAmplitude = 0.0;
   private final double[][] partTransforms = new double[PlayerModelGeometry.PART_COUNT][12];
   private final double[] worldTransform = new double[12];
   private final double[] viewMatrixValues = new double[12];
   private static volatile LivingEntityRenderState markedRenderState;
   private static final double[] rightHandPose = new double[12];
   private static final double[] leftHandPose = new double[12];
   private static volatile boolean handPosesReady = false;
   private long renderTimeAccumulatedNanos;
   private long timedFrameCount;
   private long previousFrameEndNanos;
   private long frameIntervalAccumulatedNanos;
   private long lastTimingMessageNanos;

   public PlayerModel() {
      super("Player Model", "Visual");
      instance = this;
      if (this.isEnabled()) {
         this.registerWorldRenderListener();
      }
   }

   public static void markModelState(LivingEntityRenderState renderState) {
      markedRenderState = renderState;
   }

   public static void forget(LivingEntityRenderState renderState) {
      if (markedRenderState == renderState) {
         markedRenderState = null;
      }
   }

   public static boolean isModelState(LivingEntityRenderState renderState) {
      return renderState != null && renderState == markedRenderState && isActive();
   }

   public static double[] handPose(boolean rightHand) {
      if (handPosesReady && isActive()) {
         return rightHand ? rightHandPose : leftHandPose;
      } else {
         return null;
      }
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }

   @Override
   public void onEnable() {
      this.registerWorldRenderListener();
   }

   @Override
   public void onDisable() {
      this.unregisterWorldRenderListener();
      handPosesReady = false;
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

   private void handleWorldRender(PoseStack poseStack, float partialTick) {
      if (this.isEnabled()) {
         if (!this.getSetting("Show Timing", false)) {
            this.renderPlayerModel(poseStack, partialTick);
         } else {
            long renderStartNanos = System.nanoTime();
            this.renderPlayerModel(poseStack, partialTick);
            long renderEndNanos = System.nanoTime();
            this.renderTimeAccumulatedNanos += renderEndNanos - renderStartNanos;
            if (this.previousFrameEndNanos != 0L) {
               this.frameIntervalAccumulatedNanos = this.frameIntervalAccumulatedNanos + (renderEndNanos - this.previousFrameEndNanos);
            }

            this.previousFrameEndNanos = renderEndNanos;
            this.timedFrameCount++;
            if (renderEndNanos - this.lastTimingMessageNanos > 1000000000L && this.timedFrameCount > 1L) {
               Minecraft minecraftClient = Minecraft.getInstance();
               if (minecraftClient.player != null) {
                  minecraftClient.player
                     .displayClientMessage(
                        Component.literal(
                           String.format(
                              "Kenny: %.3f ms/frame  |  whole frame: %.1f ms (%.0f fps)",
                              this.renderTimeAccumulatedNanos / 1000000.0 / this.timedFrameCount,
                              this.frameIntervalAccumulatedNanos / 1000000.0 / (this.timedFrameCount - 1L),
                              1.0E9 * (this.timedFrameCount - 1L) / Math.max(1L, this.frameIntervalAccumulatedNanos)
                           )
                        ),
                        true
                     );
               }

               this.renderTimeAccumulatedNanos = this.frameIntervalAccumulatedNanos = this.timedFrameCount = 0L;
               this.lastTimingMessageNanos = renderEndNanos;
            }
         }
      }
   }

   private void renderPlayerModel(PoseStack poseStack, float partialTick) {
      Minecraft minecraftClient = Minecraft.getInstance();
      if (minecraftClient != null && minecraftClient.level != null && minecraftClient.player != null) {
         if (!minecraftClient.options.getCameraType().isFirstPerson() || Freecam.isActive()) {
            LocalPlayer player = minecraftClient.player;
            double modelScale = this.getSetting("Scale", 1.0F).floatValue();
            boolean renderThroughWalls = this.getSetting("Through Walls", false);
            long frameTimeNanos = System.nanoTime();
            double deltaSeconds = this.lastFrameTimeNanos == 0L ? 0.016 : Math.min(0.1, (frameTimeNanos - this.lastFrameTimeNanos) / 1.0E9);
            this.lastFrameTimeNanos = frameTimeNanos;
            double horizontalTravelDistance = Math.hypot(player.getX() - player.xOld, player.getZ() - player.zOld);
            double strideFactor = player.onGround() ? Math.min(1.0, horizontalTravelDistance / 0.2) : 0.25;
            this.walkingAmplitude = this.walkingAmplitude + (strideFactor - this.walkingAmplitude) * Math.min(1.0, deltaSeconds * 12.0);
            this.motionPhase += deltaSeconds * horizontalTravelDistance * 20.0 * 3.6;
            if (this.motionPhase > 1000000.0) {
               this.motionPhase -= 1000000.0;
            }

            double interpolatedX = Mth.lerp(partialTick, player.xOld, player.getX());
            double interpolatedY = Mth.lerp(partialTick, player.yOld, player.getY());
            double interpolatedZ = Mth.lerp(partialTick, player.zOld, player.getZ());
            float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
            float headYaw = Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot);
            float pitch = ServerRotations.shouldApply() && AimAssist.hasSilentRotation() ? ServerRotations.lerpPitch(partialTick) : Mth.lerp(partialTick, player.xRotO, player.getXRot());
            double headYawOffsetRadians = Math.toRadians(Mth.clamp(Mth.wrapDegrees(headYaw - bodyYaw), -85.0F, 85.0F));
            double pitchRadians = Math.toRadians(Mth.clamp(pitch, -89.0F, 89.0F));
            PlayerModelGeometry.buildPartTransforms(this.motionPhase, this.walkingAmplitude, player.getAttackAnim(partialTick), player.getPose() == Pose.CROUCHING, headYawOffsetRadians, pitchRadians, this.partTransforms);
            PlayerModelGeometry.writeHandPoseTransform(this.partTransforms[PlayerModelGeometry.RIGHT_ARM_PART_INDEX], rightHandPose);
            PlayerModelGeometry.writeHandPoseTransform(this.partTransforms[PlayerModelGeometry.LEFT_ARM_PART_INDEX], leftHandPose);

            for (int scaleIndex = 0; scaleIndex < 3; scaleIndex++) {
               rightHandPose[scaleIndex] = rightHandPose[scaleIndex] * modelScale;
               leftHandPose[scaleIndex] = leftHandPose[scaleIndex] * modelScale;
            }

            handPosesReady = true;
            Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
            double bodyYawRadians = Math.toRadians(bodyYaw);
            double negativeSineOfBodyYaw = -Math.sin(bodyYawRadians);
            double cosineOfBodyYaw = Math.cos(bodyYawRadians);
            double[] worldTransform = this.worldTransform;
            worldTransform[0] = -cosineOfBodyYaw * modelScale;
            worldTransform[1] = 0.0;
            worldTransform[2] = negativeSineOfBodyYaw * modelScale;
            worldTransform[3] = interpolatedX - cameraPosition.x;
            worldTransform[4] = 0.0;
            worldTransform[5] = modelScale;
            worldTransform[6] = 0.0;
            worldTransform[7] = interpolatedY - cameraPosition.y;
            worldTransform[8] = negativeSineOfBodyYaw * modelScale;
            worldTransform[9] = 0.0;
            worldTransform[10] = cosineOfBodyYaw * modelScale;
            worldTransform[11] = interpolatedZ - cameraPosition.z;
            Matrix4f viewMatrix = poseStack.last().pose();
            double[] viewMatrixValues = this.viewMatrixValues;
            viewMatrixValues[0] = viewMatrix.m00();
            viewMatrixValues[1] = viewMatrix.m10();
            viewMatrixValues[2] = viewMatrix.m20();
            viewMatrixValues[3] = viewMatrix.m30();
            viewMatrixValues[4] = viewMatrix.m01();
            viewMatrixValues[5] = viewMatrix.m11();
            viewMatrixValues[6] = viewMatrix.m21();
            viewMatrixValues[7] = viewMatrix.m31();
            viewMatrixValues[8] = viewMatrix.m02();
            viewMatrixValues[9] = viewMatrix.m12();
            viewMatrixValues[10] = viewMatrix.m22();
            viewMatrixValues[11] = viewMatrix.m32();
            RenderType renderType = renderThroughWalls || Chams.instance != null && Chams.instance.isEnabled() && Chams.throughWalls() && !Chams.hideSelf()
               ? KennyPipeline.throughWalls()
               : KennyPipeline.occluded();
            float animationFactor = RenderAnimations.getAnimationFactor();
            BufferSource bufferSource = minecraftClient.renderBuffers().bufferSource();
            PlayerModelTriangleRenderer.render(bufferSource.getBuffer(renderType), worldTransform, viewMatrixValues, this.partTransforms, animationFactor);
            bufferSource.endBatch(renderType);
         }
      }
   }
}
