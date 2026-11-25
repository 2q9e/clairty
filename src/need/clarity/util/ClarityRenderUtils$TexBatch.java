package need.clarity.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

public final class ClarityRenderUtils$TexBatch {
   private final BufferSource vcp;
   private final RenderType type;
   private final VertexConsumer vc;
   private final Pose pose;
   private final Vec3 cam;

   ClarityRenderUtils$TexBatch(BufferSource var1, RenderType var2, PoseStack var3, Vec3 var4) {
      this.vcp = var1;
      this.type = var2;
      this.vc = var1.getBuffer(var2);
      this.pose = var3.last();
      this.cam = var4;
   }

   public void quad(Vec3 var1, Vec3 var2, Vec3 var3, Vec3 var4, int var5) {
      int var69 = ClarityRenderUtils.anim(var5);
      boolean var30;
      if (var2.subtract(var1).cross(var3.subtract(var1)).dot(this.cam.subtract(var1)) >= 0.0) {
         var30 = true;
      } else {
         var30 = false;
      }

      if (var30) {
         this.vert(var1, 0.0F, 0.0F, var69);
         this.vert(var2, 1.0F, 0.0F, var69);
         this.vert(var3, 1.0F, 1.0F, var69);
         this.vert(var4, 0.0F, 1.0F, var69);
      } else {
         this.vert(var4, 0.0F, 1.0F, var69);
         this.vert(var3, 1.0F, 1.0F, var69);
         this.vert(var2, 1.0F, 0.0F, var69);
         this.vert(var1, 0.0F, 0.0F, var69);
      }
   }

   public void billboard(Vec3 var1, double var2, double var4, double var6, int var8) {
      Vec3 var20 = this.cam.subtract(var1);
      double var21 = var20.length();
      if (!(var21 < 1.0E-4)) {
         Vec3 var140 = var20.scale(1.0 / var21);
         double var105 = 0.0;
         double var15 = 1.0;
         double var18 = 0.0;
         Vec3 var44 = new Vec3(var105, var15, var18);
         Vec3 var23 = var44.cross(var140);
         double var24 = var23.length();
         Vec3 var79;
         if (var24 < 1.0E-4) {
            double var120 = 1.0;
            double var134 = 0.0;
            double var138 = 0.0;
            var79 = new Vec3(var120, var134, var138);
         } else {
            var79 = var23.scale(1.0 / var24);
         }

         Vec3 var141 = var79;
         Vec3 var26 = var140.cross(var79);
         if (var6 != 0.0) {
            double var27 = Math.cos(var6);
            double var30 = Math.sin(var6);
            Vec3 var10000 = var79.scale(var27).add(var26.scale(var30));
            Vec3 var33 = var26.scale(var27).subtract(var79.scale(var30));
            var141 = var10000;
            var26 = var33;
         }

         Vec3 var142 = var141.scale(var2);
         Vec3 var29 = var26.scale(var4);
         this.quad(var1.subtract(var142).add(var29), var1.add(var142).add(var29), var1.add(var142).subtract(var29), var1.subtract(var142).subtract(var29), var8);
      }
   }

   public void flat(Vec3 var1, double var2, double var4, int var6) {
      double var20 = Math.cos(var4) * var2;
      double var22 = Math.sin(var4) * var2;
      Vec3 var10000 = var1.add(-var20 + var22, 0.0, -var22 - var20);
      Vec3 var25 = var1.add(var20 + var22, 0.0, var22 - var20);
      Vec3 var26 = var1.add(var20 - var22, 0.0, var22 + var20);
      Vec3 var27 = var1.add(-var20 - var22, 0.0, -var22 + var20);
      Vec3 var65 = var10000;
      this.quad(var65, var25, var26, var27, var6);
   }

   private void vert(Vec3 var1, float var2, float var3, int var4) {
      this.vc
         .addVertex(this.pose, (float)(var1.x - this.cam.x), (float)(var1.y - this.cam.y), (float)(var1.z - this.cam.z))
         .setColor(var4)
         .setUv(var2, var3)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(this.pose, 0.0F, 1.0F, 0.0F);
   }

   public void end() {
      this.vcp.endBatch(this.type);
   }
}
