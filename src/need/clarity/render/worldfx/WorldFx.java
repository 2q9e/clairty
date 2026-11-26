package need.clarity.render.worldfx;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.RenderTarget;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import need.clarity.render.RawFramebufferUtil;
import need.clarity.render.RawGlStateCapture;
import need.clarity.render.Shader;
import need.clarity.render.sky.SkyShaderRenderer;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL33;
import org.lwjgl.system.MemoryUtil;

public final class WorldFx {
   public static final String TRAIL = "trail";
   public static final String RING = "jumpring";
   public static final String WINGS = "wings";
   public static final String HATS = "hats";
   public static final String WEATHER = "weather";
   public static final String BURST = "burst";
   public static final String AURA_PARTICLES = "aurap";
   public static final String TARGET = "target";
   public static final String AURA = "aura";
   public static final String KILL = "killfx";
   public static final String BEATS = "beats";
   public static final String CORPSE = "corpse";
   private static final int FLOATS = 11;
   private static FloatBuffer vertexBuffer = MemoryUtil.memAllocFloat(67584);
   private static int vertexCount = 0;
   private static final Map<String, Shader> shaders = new HashMap<>();
   private static final Set<String> failed = new HashSet<>();
   private static int vao = 0;
   private static int vbo = 0;
   private static final Matrix4f viewProjectionMatrix = new Matrix4f();
   private static final float[] viewProjectionMatrixValues = new float[16];
   private static final float[] cameraRightAxis = new float[3];
   private static final float[] cameraUpAxis = new float[3];
   private static final float[] cameraForwardAxis = new float[3];
   private static int emptyVao = 0;
   private static int linearSampler = 0;

   private WorldFx() {
   }

   public static void begin() {
      vertexBuffer.clear();
      vertexCount = 0;
   }

   public static boolean isEmpty() {
      return vertexCount == 0;
   }

   public static void vertex(
      float x,
      float y,
      float z,
      float textureU,
      float textureV,
      float red,
      float green,
      float blue,
      float alpha,
      float effectData0,
      float effectData1
   ) {
      if (vertexBuffer.remaining() < 11) {
         vertexBuffer = MemoryUtil.memRealloc(vertexBuffer, vertexBuffer.capacity() * 2);
      }

      vertexBuffer.put(x).put(y).put(z).put(textureU).put(textureV).put(red).put(green).put(blue).put(alpha).put(effectData0).put(effectData1);
      vertexCount++;
   }

   public static void flushTextured(String shaderKey, boolean throughWalls, int textureId, Consumer<Shader> uniformSetter) {
      if (textureId == 0) {
         begin();
      } else {
         int previousSampler = 0;

         try {
            GlStateManager._activeTexture(33984);
            previousSampler = GL11.glGetInteger(35097);
            int previousTexture = GL11.glGetInteger(32873);
            if (linearSampler == 0) {
               linearSampler = GL33.glGenSamplers();
               GL33.glSamplerParameteri(linearSampler, 10241, 9729);
               GL33.glSamplerParameteri(linearSampler, 10240, 9729);
               GL33.glSamplerParameteri(linearSampler, 10242, 33071);
               GL33.glSamplerParameteri(linearSampler, 10243, 33071);
            }

            GlStateManager._bindTexture(textureId);
            GL33.glBindSampler(0, linearSampler);
            flush(shaderKey, throughWalls, uniformSetter);
            GlStateManager._activeTexture(33984);
            GlStateManager._bindTexture(previousTexture);
         } finally {
            GL33.glBindSampler(0, previousSampler);
         }
      }
   }

   public static void flush(String shaderKey, boolean throughWalls, Consumer<Shader> uniformSetter) {
      try {
         if (vertexCount == 0) {
            return;
         }

         Shader shader = shader(shaderKey);
         if (shader == null) {
            return;
         }

         if (!SkyShaderRenderer.levelViewProjection(viewProjectionMatrix)) {
            return;
         }

         RenderTarget renderTarget = Minecraft.getInstance().getMainRenderTarget();
         if (renderTarget == null) {
            return;
         }

         try (RawGlStateCapture ignored = RawGlStateCapture.capture()) {
            if (RawFramebufferUtil.bindDirect(renderTarget)) {
               GlStateManager._disableScissorTest();
               GlStateManager._disableCull();
               GlStateManager._depthMask(false);
               if (throughWalls) {
                  GlStateManager._disableDepthTest();
               } else {
                  GlStateManager._enableDepthTest();
                  GlStateManager._depthFunc(515);
               }

               GlStateManager._enableBlend();
               GlStateManager._blendFuncSeparate(1, 771, 1, 771);
               GL14.glBlendEquation(32774);
               if (vao == 0) {
                  createVao();
               }

               vertexBuffer.flip();
               GL30.glBindVertexArray(vao);
               GL15.glBindBuffer(34962, vbo);
               GL15.glBufferData(34962, vertexBuffer, 35040);
               shader.bind();
               shader.setUniformMatrix4f("uViewProj", viewProjectionMatrix.get(viewProjectionMatrixValues));
               setAxes(shader);
               if (uniformSetter != null) {
                  uniformSetter.accept(shader);
               }

               GL11.glDrawArrays(4, 0, vertexCount);
               shader.unbind();
               GL30.glBindVertexArray(0);
               return;
            }
         }
      } catch (Throwable ignored) {
         return;
      } finally {
         vertexBuffer.clear();
         vertexCount = 0;
      }
   }

   public static void drawInstanced(String shaderKey, int instanceCount, boolean throughWalls, int textureId, Consumer<Shader> uniformSetter) {
      if (instanceCount > 0) {
         try {
            Shader shader = shader(shaderKey);
            if (shader != null) {
               if (SkyShaderRenderer.levelViewProjection(viewProjectionMatrix)) {
                  RenderTarget renderTarget = Minecraft.getInstance().getMainRenderTarget();
                  if (renderTarget != null) {
                     try (RawGlStateCapture ignored = RawGlStateCapture.capture()) {
                        if (RawFramebufferUtil.bindDirect(renderTarget)) {
                           GlStateManager._disableScissorTest();
                           GlStateManager._disableCull();
                           GlStateManager._depthMask(false);
                           if (throughWalls) {
                              GlStateManager._disableDepthTest();
                           } else {
                              GlStateManager._enableDepthTest();
                              GlStateManager._depthFunc(515);
                           }

                           GlStateManager._enableBlend();
                           GlStateManager._blendFuncSeparate(1, 771, 1, 771);
                           GL14.glBlendEquation(32774);
                           if (emptyVao == 0) {
                              emptyVao = GL30.glGenVertexArrays();
                           }

                           GL30.glBindVertexArray(emptyVao);
                           int previousSampler = 0;
                           if (textureId != 0) {
                              GlStateManager._activeTexture(33984);
                              previousSampler = GL11.glGetInteger(35097);
                              GlStateManager._bindTexture(textureId);
                              GL33.glBindSampler(0, 0);
                           }

                           shader.bind();
                           shader.setUniformMatrix4f("uViewProj", viewProjectionMatrix.get(viewProjectionMatrixValues));
                           setAxes(shader);
                           if (uniformSetter != null) {
                              uniformSetter.accept(shader);
                           }

                           GL31.glDrawArraysInstanced(5, 0, 4, instanceCount);
                           shader.unbind();
                           GL30.glBindVertexArray(0);
                           if (textureId != 0) {
                              GL33.glBindSampler(0, previousSampler);
                           }

                           return;
                        }
                     }
                  }
               }
            }
         } catch (Throwable ignored) {
         }
      }
   }

   private static void setAxes(Shader shader) {
      SkyShaderRenderer.cameraAxes(cameraRightAxis, cameraUpAxis, cameraForwardAxis);
      shader.setUniform3f("uRight", cameraRightAxis[0], cameraRightAxis[1], cameraRightAxis[2]);
      shader.setUniform3f("uUp", cameraUpAxis[0], cameraUpAxis[1], cameraUpAxis[2]);
      shader.setUniform3f("uFwd", cameraForwardAxis[0], cameraForwardAxis[1], cameraForwardAxis[2]);
   }

   public static void axes(float[] right, float[] up, float[] forward) {
      SkyShaderRenderer.cameraAxes(right, up, forward);
   }

   private static void createVao() {
      vao = GL30.glGenVertexArrays();
      vbo = GL15.glGenBuffers();
      GL30.glBindVertexArray(vao);
      GL15.glBindBuffer(34962, vbo);
      GL20.glEnableVertexAttribArray(0);
      GL20.glVertexAttribPointer(0, 3, 5126, false, 44, 0L);
      GL20.glEnableVertexAttribArray(1);
      GL20.glVertexAttribPointer(1, 2, 5126, false, 44, 12L);
      GL20.glEnableVertexAttribArray(2);
      GL20.glVertexAttribPointer(2, 4, 5126, false, 44, 20L);
      GL20.glEnableVertexAttribArray(3);
      GL20.glVertexAttribPointer(3, 2, 5126, false, 44, 36L);
      GL30.glBindVertexArray(0);
   }

   private static Shader shader(String shaderKey) {
      Shader shader = shaders.get(shaderKey);
      if (shader == null && !failed.contains(shaderKey)) {
         try {
            shader = new Shader("worldfx", shaderKey);
            shaders.put(shaderKey, shader);
         } catch (Exception ignored) {
            failed.add(shaderKey);
         }

         return shader;
      } else {
         return shader;
      }
   }
}
