package need.clarity.modules.visual.player_model;

import com.mojang.blaze3d.vertex.VertexConsumer;

public final class PlayerModelMesh {
   public static final PlayerModelMesh a;
   final int b;
   final float[] c;
   final int[] d;

   PlayerModelMesh(float[] var1, int[] var2) {
      this.b = var2.length;
      this.c = var1;
      this.d = var2;
   }

   public int a() {
      return this.b;
   }

   public void a(VertexConsumer var1, double[] var2, float var3) {
      if (this.b != 0) {
         float var10 = (float)var2[0];
         float var11 = (float)var2[1];
         float var12 = (float)var2[2];
         float var13 = (float)var2[3];
         float var14 = (float)var2[4];
         float var15 = (float)var2[5];
         float var16 = (float)var2[6];
         float var17 = (float)var2[7];
         float var18 = (float)var2[8];
         float var19 = (float)var2[9];
         float var20 = (float)var2[10];
         float var21 = (float)var2[11];
         float[] var22 = this.c;
         int[] var23 = this.d;
         boolean var109;
         if (var3 < 0.999F) {
            var109 = true;
         } else {
            var109 = false;
         }

         boolean var24 = var109;
         int var25 = 0;

         for (byte var26 = 0; var25 < this.b; var26 += 3) {
            float var27 = var22[var26];
            float var28 = var22[var26 + 1];
            float var29 = var22[var26 + 2];
            int var30 = var23[var25];
            if (var24) {
               var30 = (int)((var30 >>> 24 & 0xFF) * var3) << 24 | var30 & 16777215;
            }

            var1.addVertex(
                  var10 * var27 + var11 * var28 + var12 * var29 + var13,
                  var14 * var27 + var15 * var28 + var16 * var29 + var17,
                  var18 * var27 + var19 * var28 + var20 * var29 + var21
               )
               .setColor(var30);
            var25++;
         }
      }
   }

   static {
      float[] var3 = new float[0];
      int[] var4 = new int[0];
      PlayerModelMesh var0 = new PlayerModelMesh(var3, var4);
      a = var0;
   }
}
