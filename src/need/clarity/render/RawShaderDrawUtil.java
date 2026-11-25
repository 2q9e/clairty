package need.clarity.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.MeshData.DrawState;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.blaze3d.vertex.VertexFormatElement.Type;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.List;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

public final class RawShaderDrawUtil {
   private static int vertexArray = -1;
   private static int vertexBuffer = -1;
   private static int indexBuffer = -1;
   private static int indexedQuadCapacity = 0;

   private RawShaderDrawUtil() {
   }

   public static void draw(MeshData var0) {
      RenderSystem.assertOnRenderThread();
      ensureBuffers();
      ByteBuffer var1 = var0.vertexBuffer();
      DrawState var2 = var0.drawState();
      VertexFormat var3 = var2.format();
      Mode var10000 = var2.mode();
      int var10001 = var2.vertexCount();
      GL30.glBindVertexArray(vertexArray);
      GL15.glBindBuffer(34962, vertexBuffer);
      GL15.glBufferData(34962, var1, 35040);
      configureAttributes(var3);
      drawArrays(var10000, var10001);
      List var6 = var3.getElements();

      for (int var7 = 0; var7 < var6.size(); var7++) {
         GL20.glDisableVertexAttribArray(var7);
      }

      GL30.glBindVertexArray(0);
      GL15.glBindBuffer(34962, 0);
      var0.close();
   }

   private static void ensureBuffers() {
      if (vertexArray == -1) {
         vertexArray = GL30.glGenVertexArrays();
         vertexBuffer = GL15.glGenBuffers();
         indexBuffer = GL15.glGenBuffers();
      }
   }

   private static void configureAttributes(VertexFormat var0) {
      List var1 = var0.getElements();
      List var2 = var0.getElementAttributeNames();
      int var3 = var0.getVertexSize();
      int[] var4 = var0.getOffsetsByElement();

      for (int var5 = 0; var5 < var1.size(); var5++) {
         VertexFormatElement var6 = (VertexFormatElement)var1.get(var5);
         String var7 = (String)var2.get(var5);
         int var8 = resolveAttributeLocation(var6, var7);
         if (var8 >= 0) {
            GL20.glEnableVertexAttribArray(var8);
            GL20.glVertexAttribPointer(var8, var6.count(), toGlType(var6.type()), shouldNormalize(var6), var3, var4[var5]);
         }
      }
   }

   private static int resolveAttributeLocation(VertexFormatElement var0, String var1) {
      if (var0 == VertexFormatElement.POSITION) {
         return 0;
      } else if (var0 == VertexFormatElement.UV0) {
         return 1;
      } else if (var0 == VertexFormatElement.COLOR) {
         return 2;
      } else {
         return var0 == VertexFormatElement.NORMAL ? 3 : GL20.glGetAttribLocation(GL11.glGetInteger(35725), var1);
      }
   }

   private static void drawArrays(Mode var0, int var1) {
      if (var0 == Mode.QUADS) {
         int var2 = var1 / 4;
         ensureQuadIndices(var2);
         GL15.glBindBuffer(34963, indexBuffer);
         GL11.glDrawElements(4, var2 * 6, 5125, 0L);
         GL15.glBindBuffer(34963, 0);
      } else {
         byte var3 = switch (var0) {
            case TRIANGLES -> 4;
            case TRIANGLE_STRIP -> 5;
            case TRIANGLE_FAN -> 6;
            case LINES -> 1;
            default -> 4;
         };
         GL11.glDrawArrays(var3, 0, var1);
      }
   }

   private static void ensureQuadIndices(int var0) {
      if (var0 > indexedQuadCapacity) {
         int var1 = Math.max(var0, indexedQuadCapacity * 2);
         IntBuffer var2 = MemoryUtil.memAllocInt(var1 * 6);

         for (int var3 = 0; var3 < var1; var3++) {
            int var4 = var3 * 4;
            var2.put(var4);
            var2.put(var4 + 1);
            var2.put(var4 + 2);
            var2.put(var4 + 2);
            var2.put(var4 + 3);
            var2.put(var4);
         }

         var2.flip();
         GL15.glBindBuffer(34963, indexBuffer);
         GL15.glBufferData(34963, var2, 35044);
         GL15.glBindBuffer(34963, 0);
         MemoryUtil.memFree(var2);
         indexedQuadCapacity = var1;
      }
   }

   private static int toGlType(Type var0) {
      return switch (var0) {
         case FLOAT -> 5126;
         case UBYTE, BYTE -> 5121;
         case USHORT, SHORT -> 5123;
         case UINT, INT -> 5125;
         default -> throw new MatchException(null, null);
      };
   }

   private static boolean shouldNormalize(VertexFormatElement var0) {
      return var0 == VertexFormatElement.COLOR || var0 == VertexFormatElement.NORMAL;
   }
}
