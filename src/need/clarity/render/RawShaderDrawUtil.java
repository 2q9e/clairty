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

   public static void draw(MeshData meshData) {
      RenderSystem.assertOnRenderThread();
      ensureBuffers();
      ByteBuffer vertexData = meshData.vertexBuffer();
      DrawState drawState = meshData.drawState();
      VertexFormat vertexFormat = drawState.format();
      Mode drawMode = drawState.mode();
      int vertexCount = drawState.vertexCount();
      GL30.glBindVertexArray(vertexArray);
      GL15.glBindBuffer(34962, vertexBuffer);
      GL15.glBufferData(34962, vertexData, 35040);
      configureAttributes(vertexFormat);
      drawArrays(drawMode, vertexCount);
      List<VertexFormatElement> vertexElements = vertexFormat.getElements();

      for (int attributeIndex = 0; attributeIndex < vertexElements.size(); attributeIndex++) {
         GL20.glDisableVertexAttribArray(attributeIndex);
      }

      GL30.glBindVertexArray(0);
      GL15.glBindBuffer(34962, 0);
      meshData.close();
   }

   private static void ensureBuffers() {
      if (vertexArray == -1) {
         vertexArray = GL30.glGenVertexArrays();
         vertexBuffer = GL15.glGenBuffers();
         indexBuffer = GL15.glGenBuffers();
      }
   }

   private static void configureAttributes(VertexFormat vertexFormat) {
      List<VertexFormatElement> vertexElements = vertexFormat.getElements();
      List<String> attributeNames = vertexFormat.getElementAttributeNames();
      int vertexStride = vertexFormat.getVertexSize();
      int[] elementOffsets = vertexFormat.getOffsetsByElement();

      for (int elementIndex = 0; elementIndex < vertexElements.size(); elementIndex++) {
         VertexFormatElement element = vertexElements.get(elementIndex);
         String attributeName = attributeNames.get(elementIndex);
         int attributeLocation = resolveAttributeLocation(element, attributeName);
         if (attributeLocation >= 0) {
            GL20.glEnableVertexAttribArray(attributeLocation);
            GL20.glVertexAttribPointer(attributeLocation, element.count(), toGlType(element.type()), shouldNormalize(element), vertexStride, elementOffsets[elementIndex]);
         }
      }
   }

   private static int resolveAttributeLocation(VertexFormatElement element, String attributeName) {
      if (element == VertexFormatElement.POSITION) {
         return 0;
      } else if (element == VertexFormatElement.UV0) {
         return 1;
      } else if (element == VertexFormatElement.COLOR) {
         return 2;
      } else {
         return element == VertexFormatElement.NORMAL ? 3 : GL20.glGetAttribLocation(GL11.glGetInteger(35725), attributeName);
      }
   }

   private static void drawArrays(Mode drawMode, int vertexCount) {
      if (drawMode == Mode.QUADS) {
         int quadCount = vertexCount / 4;
         ensureQuadIndices(quadCount);
         GL15.glBindBuffer(34963, indexBuffer);
         GL11.glDrawElements(4, quadCount * 6, 5125, 0L);
         GL15.glBindBuffer(34963, 0);
      } else {
         byte glPrimitiveMode = switch (drawMode) {
            case TRIANGLES -> 4;
            case TRIANGLE_STRIP -> 5;
            case TRIANGLE_FAN -> 6;
            case LINES -> 1;
            default -> 4;
         };
         GL11.glDrawArrays(glPrimitiveMode, 0, vertexCount);
      }
   }

   private static void ensureQuadIndices(int quadCount) {
      if (quadCount > indexedQuadCapacity) {
         int newQuadCapacity = Math.max(quadCount, indexedQuadCapacity * 2);
         IntBuffer indexData = MemoryUtil.memAllocInt(newQuadCapacity * 6);

         for (int quadIndex = 0; quadIndex < newQuadCapacity; quadIndex++) {
            int firstVertexIndex = quadIndex * 4;
            indexData.put(firstVertexIndex);
            indexData.put(firstVertexIndex + 1);
            indexData.put(firstVertexIndex + 2);
            indexData.put(firstVertexIndex + 2);
            indexData.put(firstVertexIndex + 3);
            indexData.put(firstVertexIndex);
         }

         indexData.flip();
         GL15.glBindBuffer(34963, indexBuffer);
         GL15.glBufferData(34963, indexData, 35044);
         GL15.glBindBuffer(34963, 0);
         MemoryUtil.memFree(indexData);
         indexedQuadCapacity = newQuadCapacity;
      }
   }

   private static int toGlType(Type elementType) {
      return switch (elementType) {
         case FLOAT -> 5126;
         case UBYTE, BYTE -> 5121;
         case USHORT, SHORT -> 5123;
         case UINT, INT -> 5125;
         default -> throw new MatchException(null, null);
      };
   }

   private static boolean shouldNormalize(VertexFormatElement element) {
      return element == VertexFormatElement.COLOR || element == VertexFormatElement.NORMAL;
   }
}
