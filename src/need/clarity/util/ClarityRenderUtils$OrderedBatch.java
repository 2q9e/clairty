package need.clarity.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.Arrays;
import need.clarity.modules.visual.cosmetics.CosmeticSink;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;

public final class ClarityRenderUtils$OrderedBatch implements CosmeticSink {
   private static float[] pos = new float[12288];
   private static int[] col = new int[4096];
   private static long[] keys = new long[1024];
   private final BufferSource vcp;
   private final RenderType type;
   private final VertexConsumer vc;
   private final Pose pose;
   private final Vec3 cam = ClarityRenderUtils.getCameraPos();
   private int n;

   ClarityRenderUtils$OrderedBatch(PoseStack var1, int var2) {
      this.vcp = ClarityRenderUtils.getVCP();
      this.type = ClarityRenderUtils.orderedType(var2);
      this.vc = this.vcp.getBuffer(this.type);
      this.pose = var1.last();
   }

   @Override
   public void quad(double[] var1, double[] var2, double[] var3, double[] var4, int var5, int var6, int var7, int var8) {
      if (this.n == keys.length) {
         keys = Arrays.copyOf(keys, this.n * 2);
         pos = Arrays.copyOf(pos, this.n * 24);
         col = Arrays.copyOf(col, this.n * 8);
      }

      int var15 = this.n * 12;
      double var16 = 0.0;
      double var18 = 0.0;
      double var20 = 0.0;

      for (int var22 = 0; var22 < 4; var22++) {
         double[] var111;
         if (var22 == 0) {
            var111 = var1;
         } else if (var22 == 1) {
            var111 = var2;
         } else if (var22 == 2) {
            var111 = var3;
         } else {
            var111 = var4;
         }

         float var24 = (float)(var111[0] - this.cam.x);
         float var25 = (float)(var111[1] - this.cam.y);
         float var26 = (float)(var111[2] - this.cam.z);
         pos[var15 + var22 * 3] = var24;
         pos[var15 + var22 * 3 + 1] = var25;
         pos[var15 + var22 * 3 + 2] = var26;
         var16 += var24;
         var18 += var25;
         var20 += var26;
      }

      double var224 = var16 * 0.25;
      double var226 = var18 * 0.25;
      double var228 = var20 * 0.25;
      int var230 = this.n * 4;
      col[var230] = var5;
      col[var230 + 1] = var6;
      col[var230 + 2] = var7;
      col[var230 + 3] = var8;
      float var10000 = (float)(var224 * var224 + var226 * var226 + var228 * var228);
      long[] var73 = keys;
      int var133 = this.n;
      long var180 = (long)Float.floatToIntBits(var10000) << 32 | this.n;
      var73[var133] = var180;
      int var135 = this.n + 1;
      this.n = var135;
   }

   public void nextLayer() {
      if (this.n != 0) {
         int var48 = this.n;
         Arrays.sort(keys, 0, var48);

         for (int var9 = this.n - 1; var9 >= 0; var9 += -1) {
            int var10 = (int)(keys[var9] & 4294967295L);
            int var11 = var10 * 12;
            int var12 = var10 * 4;

            for (int var13 = 0; var13 < 4; var13++) {
               this.vc
                  .addVertex(this.pose, pos[var11 + var13 * 3], pos[var11 + var13 * 3 + 1], pos[var11 + var13 * 3 + 2])
                  .setColor(ClarityRenderUtils.anim(col[var12 + var13]));
            }
         }

         this.n = 0;
      }
   }

   public void end() {
      this.nextLayer();
      this.vcp.endBatch(this.type);
   }
}
