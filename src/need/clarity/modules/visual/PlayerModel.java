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

   public static void markModelState(LivingEntityRenderState var0) {
      j = var0;
   }

   public static void forget(LivingEntityRenderState var0) {
      if (j == var0) {
         j = null;
      }
   }

   public static boolean isModelState(LivingEntityRenderState var0) {
      return var0 != null && var0 == j && isActive();
   }

   public static double[] handPose(boolean var0) {
      if (m && isActive()) {
         return var0 ? k : l;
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

   private void a(PoseStack var1, float var2) {
      if (this.isEnabled()) {
         if (!this.getSetting("Show Timing", false)) {
            this.b(var1, var2);
         } else {
            long var3 = System.nanoTime();
            this.b(var1, var2);
            long var5 = System.nanoTime();
            this.n += var5 - var3;
            if (this.p != 0L) {
               this.q = this.q + (var5 - this.p);
            }

            this.p = var5;
            this.o++;
            if (var5 - this.r > 1000000000L && this.o > 1L) {
               Minecraft var7 = Minecraft.getInstance();
               if (var7.player != null) {
                  var7.player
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
               this.r = var5;
            }
         }
      }
   }

   private void b(PoseStack var1, float var2) {
      Minecraft var3 = Minecraft.getInstance();
      if (var3 != null && var3.level != null && var3.player != null) {
         if (!var3.options.getCameraType().isFirstPerson() || Freecam.isActive()) {
            LocalPlayer var4 = var3.player;
            double var5 = this.getSetting("Scale", 1.0F).floatValue();
            boolean var7 = this.getSetting("Through Walls", false);
            long var8 = System.nanoTime();
            double var10 = this.d == 0L ? 0.016 : Math.min(0.1, (var8 - this.d) / 1.0E9);
            this.d = var8;
            double var12 = Math.hypot(var4.getX() - var4.xOld, var4.getZ() - var4.zOld);
            double var14 = var4.onGround() ? Math.min(1.0, var12 / 0.2) : 0.25;
            this.f = this.f + (var14 - this.f) * Math.min(1.0, var10 * 12.0);
            this.e += var10 * var12 * 20.0 * 3.6;
            if (this.e > 1000000.0) {
               this.e -= 1000000.0;
            }

            double var16 = Mth.lerp(var2, var4.xOld, var4.getX());
            double var18 = Mth.lerp(var2, var4.yOld, var4.getY());
            double var20 = Mth.lerp(var2, var4.zOld, var4.getZ());
            float var22 = Mth.rotLerp(var2, var4.yBodyRotO, var4.yBodyRot);
            float var23 = Mth.rotLerp(var2, var4.yHeadRotO, var4.yHeadRot);
            float var10000 = ServerRotations.shouldApply() && AimAssist.hasSilentRotation() ? ServerRotations.lerpPitch(var2) : Mth.lerp(var2, var4.xRotO, var4.getXRot());
            double var25 = Math.toRadians(Mth.clamp(Mth.wrapDegrees(var23 - var22), -85.0F, 85.0F));
            double var27 = Math.toRadians(Mth.clamp(var10000, -89.0F, 89.0F));
            need.clarity.modules.visual.player_model.PlayerModelGeometry.a(this.e, this.f, var4.getAttackAnim(var2), var4.getPose() == Pose.CROUCHING, var25, var27, this.g);
            need.clarity.modules.visual.player_model.PlayerModelGeometry.a(this.g[2], k);
            need.clarity.modules.visual.player_model.PlayerModelGeometry.a(this.g[3], l);

            for (int var29 = 0; var29 < 3; var29++) {
               k[var29] = k[var29] * var5;
               l[var29] = l[var29] * var5;
            }

            m = true;
            Vec3 var43 = ClarityRenderUtils.getCameraPos();
            double var30 = Math.toRadians(var22);
            double var32 = -Math.sin(var30);
            double var34 = Math.cos(var30);
            double[] var36 = this.h;
            var36[0] = -var34 * var5;
            var36[1] = 0.0;
            var36[2] = var32 * var5;
            var36[3] = var16 - var43.x;
            var36[4] = 0.0;
            var36[5] = var5;
            var36[6] = 0.0;
            var36[7] = var18 - var43.y;
            var36[8] = var32 * var5;
            var36[9] = 0.0;
            var36[10] = var34 * var5;
            var36[11] = var20 - var43.z;
            Matrix4f var37 = var1.last().pose();
            double[] var38 = this.i;
            var38[0] = var37.m00();
            var38[1] = var37.m10();
            var38[2] = var37.m20();
            var38[3] = var37.m30();
            var38[4] = var37.m01();
            var38[5] = var37.m11();
            var38[6] = var37.m21();
            var38[7] = var37.m31();
            var38[8] = var37.m02();
            var38[9] = var37.m12();
            var38[10] = var37.m22();
            var38[11] = var37.m32();
            RenderType var40 = var7 || Chams.instance != null && Chams.instance.isEnabled() && Chams.throughWalls() && !Chams.hideSelf()
               ? KennyPipeline.throughWalls()
               : KennyPipeline.occluded();
            float var41 = RenderAnimations.getAnimationFactor();
            BufferSource var42 = var3.renderBuffers().bufferSource();
            need.clarity.modules.visual.player_model.PlayerModelTriangleRenderer.a(var42.getBuffer(var40), var36, var38, this.g, var41);
            var42.endBatch(var40);
         }
      }
   }
}
