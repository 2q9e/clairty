package need.clarity.modules.visual.player_model;

import com.mojang.blaze3d.vertex.VertexConsumer;

public final class PlayerModelMesh {
   public static final PlayerModelMesh EMPTY;
   final int vertexCount;
   final float[] positions;
   final int[] colors;

   PlayerModelMesh(float[] positions, int[] colors) {
      this.vertexCount = colors.length;
      this.positions = positions;
      this.colors = colors;
   }

   public int vertexCount() {
      return this.vertexCount;
   }

   public void render(VertexConsumer vertexConsumer, double[] transform, float alpha) {
      if (this.vertexCount != 0) {
         float transform00 = (float)transform[0];
         float transform01 = (float)transform[1];
         float transform02 = (float)transform[2];
         float translateX = (float)transform[3];
         float transform10 = (float)transform[4];
         float transform11 = (float)transform[5];
         float transform12 = (float)transform[6];
         float translateY = (float)transform[7];
         float transform20 = (float)transform[8];
         float transform21 = (float)transform[9];
         float transform22 = (float)transform[10];
         float translateZ = (float)transform[11];
         float[] positions = this.positions;
         int[] colors = this.colors;
         boolean adjustColorAlpha = alpha < 0.999F;

         int vertexIndex = 0;

         for (byte positionOffset = 0; vertexIndex < this.vertexCount; positionOffset += 3) {
            float vertexX = positions[positionOffset];
            float vertexY = positions[positionOffset + 1];
            float vertexZ = positions[positionOffset + 2];
            int vertexColor = colors[vertexIndex];
            if (adjustColorAlpha) {
               vertexColor = (int)((vertexColor >>> 24 & 0xFF) * alpha) << 24 | vertexColor & 16777215;
            }

            vertexConsumer.addVertex(
                  transform00 * vertexX + transform01 * vertexY + transform02 * vertexZ + translateX,
                  transform10 * vertexX + transform11 * vertexY + transform12 * vertexZ + translateY,
                  transform20 * vertexX + transform21 * vertexY + transform22 * vertexZ + translateZ
               )
               .setColor(vertexColor);
            vertexIndex++;
         }
      }
   }

   static {
      float[] emptyPositions = new float[0];
      int[] emptyColors = new int[0];
      PlayerModelMesh emptyMesh = new PlayerModelMesh(emptyPositions, emptyColors);
      EMPTY = emptyMesh;
   }
}
