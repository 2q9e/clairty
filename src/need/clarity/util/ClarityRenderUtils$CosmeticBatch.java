package need.clarity.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import need.clarity.modules.visual.cosmetics.CosmeticSink;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;

public final class ClarityRenderUtils$CosmeticBatch implements CosmeticSink {
   private final BufferSource vcp;
   private final RenderType type;
   private final VertexConsumer vc;
   private final Pose pose;
   private final Vec3 cam = ClarityRenderUtils.getCameraPos();

   ClarityRenderUtils$CosmeticBatch(PoseStack var1, int var2) {
      this.vcp = ClarityRenderUtils.getVCP();
      RenderType var19;
      if (var2 == 2) {
         var19 = ClarityRenderUtils.wingChamsType();
      } else if (var2 == 1) {
         var19 = ClarityRenderUtils.WINGS_WALLS;
      } else {
         var19 = ClarityRenderUtils.WINGS_OCCLUDED;
      }

      this.type = var19;
      this.vc = this.vcp.getBuffer(this.type);
      this.pose = var1.last();
   }

   private void put(double[] var1, int var2) {
      this.vc
         .addVertex(this.pose, (float)(var1[0] - this.cam.x), (float)(var1[1] - this.cam.y), (float)(var1[2] - this.cam.z))
         .setColor(ClarityRenderUtils.anim(var2));
   }

   @Override
   public void quad(double[] var1, double[] var2, double[] var3, double[] var4, int var5, int var6, int var7, int var8) {
      this.put(var1, var5);
      this.put(var2, var6);
      this.put(var3, var7);
      this.put(var4, var8);
   }

   public void end() {
      this.vcp.endBatch(this.type);
   }
}
