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
   public static PlayerModel a;
   private final WorldRenderEvent$Listener b = this::a;
   private boolean c = false;
   private long d = 0L;
   private double e = 0.0;
   private double f = 0.0;
   private final double[][] g = new double[6][12];
   private final double[] h = new double[12];
   private final double[] i = new double[12];
   private static volatile LivingEntityRenderState j;
   private static final double[] k = new double[12];
   private static final double[] l = new double[12];
   private static volatile boolean m = false;
   private long n;
   private long o;
   private long p;
   private long q;
   private long r;

   public PlayerModel() {
      super("Player Model", "Visual");
      a = this;
      if (this.isEnabled()) {
         this.a();
      }
   }

   public static void markModelState(LivingEntityRenderState renderState) {
      j = renderState;
   }

   public static void forget(LivingEntityRenderState renderState) {
      if (j == renderState) {
         j = null;
      }
   }

   public static boolean isModelState(LivingEntityRenderState renderState) {
      return renderState != null && renderState == j && isActive();
   }

   public static double[] handPose(boolean rightHand) {
      if (m && isActive()) {
         return rightHand ? k : l;
      } else {
         return null;
      }
   }

   public static boolean isActive() {
      return a != null && a.isEnabled();
   }

   @Override
   public void onEnable() {
      this.a();
   }

   @Override
   public void onDisable() {
      this.b();
      m = false;
   }

   private void a() {
      if (!this.c) {
         this.c = true;
         WorldRenderEvent.register(this.b);
      }
   }

   private void b() {
      if (this.c) {
         this.c = false;
         WorldRenderEvent.unregister(this.b);
      }
   }

   private void a(PoseStack poseStack, float partialTick) {
      if (this.isEnabled()) {
         if (!this.getSetting("Show Timing", false)) {
            this.b(poseStack, partialTick);
         } else {
            long renderStartNanos = System.nanoTime();
            this.b(poseStack, partialTick);
            long renderEndNanos = System.nanoTime();
            this.n += renderEndNanos - renderStartNanos;
            if (this.p != 0L) {
               this.q = this.q + (renderEndNanos - this.p);
            }

            this.p = renderEndNanos;
            this.o++;
            if (renderEndNanos - this.r > 1000000000L && this.o > 1L) {
               Minecraft minecraftClient = Minecraft.getInstance();
               if (minecraftClient.player != null) {
                  minecraftClient.player
                     .displayClientMessage(
                        Component.literal(
                           String.format(
                              "Kenny: %.3f ms/frame  |  whole frame: %.1f ms (%.0f fps)",
                              this.n / 1000000.0 / this.o,
                              this.q / 1000000.0 / (this.o - 1L),
                              1.0E9 * (this.o - 1L) / Math.max(1L, this.q)
                           )
                        ),
                        true
                     );
               }

               this.n = this.q = this.o = 0L;
               this.r = renderEndNanos;
            }
         }
      }
   }

   private void b(PoseStack poseStack, float partialTick) {
      Minecraft minecraftClient = Minecraft.getInstance();
      if (minecraftClient != null && minecraftClient.level != null && minecraftClient.player != null) {
         if (!minecraftClient.options.getCameraType().isFirstPerson() || Freecam.isActive()) {
            LocalPlayer player = minecraftClient.player;
            double modelScale = this.getSetting("Scale", 1.0F).floatValue();
            boolean renderThroughWalls = this.getSetting("Through Walls", false);
            long frameTimeNanos = System.nanoTime();
            double deltaSeconds = this.d == 0L ? 0.016 : Math.min(0.1, (frameTimeNanos - this.d) / 1.0E9);
            this.d = frameTimeNanos;
            double horizontalTravelDistance = Math.hypot(player.getX() - player.xOld, player.getZ() - player.zOld);
            double strideFactor = player.onGround() ? Math.min(1.0, horizontalTravelDistance / 0.2) : 0.25;
            this.f = this.f + (strideFactor - this.f) * Math.min(1.0, deltaSeconds * 12.0);
            this.e += deltaSeconds * horizontalTravelDistance * 20.0 * 3.6;
            if (this.e > 1000000.0) {
               this.e -= 1000000.0;
            }

            double interpolatedX = Mth.lerp(partialTick, player.xOld, player.getX());
            double interpolatedY = Mth.lerp(partialTick, player.yOld, player.getY());
            double interpolatedZ = Mth.lerp(partialTick, player.zOld, player.getZ());
            float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
            float headYaw = Mth.rotLerp(partialTick, player.yHeadRotO, player.yHeadRot);
            float pitch = ServerRotations.shouldApply() && AimAssist.hasSilentRotation() ? ServerRotations.lerpPitch(partialTick) : Mth.lerp(partialTick, player.xRotO, player.getXRot());
            double headYawOffsetRadians = Math.toRadians(Mth.clamp(Mth.wrapDegrees(headYaw - bodyYaw), -85.0F, 85.0F));
            double pitchRadians = Math.toRadians(Mth.clamp(pitch, -89.0F, 89.0F));
            need.clarity.modules.visual.player_model.PlayerModelGeometry.a(this.e, this.f, player.getAttackAnim(partialTick), player.getPose() == Pose.CROUCHING, headYawOffsetRadians, pitchRadians, this.g);
            need.clarity.modules.visual.player_model.PlayerModelGeometry.a(this.g[2], k);
            need.clarity.modules.visual.player_model.PlayerModelGeometry.a(this.g[3], l);

            for (int scaleIndex = 0; scaleIndex < 3; scaleIndex++) {
               k[scaleIndex] = k[scaleIndex] * modelScale;
               l[scaleIndex] = l[scaleIndex] * modelScale;
            }

            m = true;
            Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
            double bodyYawRadians = Math.toRadians(bodyYaw);
            double negativeSineOfBodyYaw = -Math.sin(bodyYawRadians);
            double cosineOfBodyYaw = Math.cos(bodyYawRadians);
            double[] worldTransform = this.h;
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
            double[] viewMatrixValues = this.i;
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
            need.clarity.modules.visual.player_model.PlayerModelTriangleRenderer.a(bufferSource.getBuffer(renderType), worldTransform, viewMatrixValues, this.g, animationFactor);
            bufferSource.endBatch(renderType);
         }
      }
   }
}
