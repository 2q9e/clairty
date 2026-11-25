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
   private static FloatBuffer buf = MemoryUtil.memAllocFloat(67584);
   private static int verts = 0;
   private static final Map<String, Shader> shaders = new HashMap<>();
   private static final Set<String> failed = new HashSet<>();
   private static int vao = 0;
   private static int vbo = 0;
   private static final Matrix4f viewProj = new Matrix4f();
   private static final float[] mat = new float[16];
   private static final float[] axR = new float[3];
   private static final float[] axU = new float[3];
   private static final float[] axF = new float[3];
   private static int emptyVao = 0;
   private static int linearSampler = 0;

   private WorldFx() {
   }

   public static void begin() {
      buf.clear();
      verts = 0;
   }

   public static boolean isEmpty() {
      return verts == 0;
   }

   public static void vertex(
      float var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10
   ) {
      if (buf.remaining() < 11) {
         buf = MemoryUtil.memRealloc(buf, buf.capacity() * 2);
      }

      buf.put(var0).put(var1).put(var2).put(var3).put(var4).put(var5).put(var6).put(var7).put(var8).put(var9).put(var10);
      verts++;
   }

   public static void flushTextured(String var0, boolean var1, int var2, Consumer<Shader> var3) {
      if (var2 == 0) {
         begin();
      } else {
         int var4 = 0;

         try {
            GlStateManager._activeTexture(33984);
            var4 = GL11.glGetInteger(35097);
            int var5 = GL11.glGetInteger(32873);
            if (linearSampler == 0) {
               linearSampler = GL33.glGenSamplers();
               GL33.glSamplerParameteri(linearSampler, 10241, 9729);
               GL33.glSamplerParameteri(linearSampler, 10240, 9729);
               GL33.glSamplerParameteri(linearSampler, 10242, 33071);
               GL33.glSamplerParameteri(linearSampler, 10243, 33071);
            }

            GlStateManager._bindTexture(var2);
            GL33.glBindSampler(0, linearSampler);
            flush(var0, var1, var3);
            GlStateManager._activeTexture(33984);
            GlStateManager._bindTexture(var5);
         } finally {
            GL33.glBindSampler(0, var4);
         }
      }
   }

   public static void flush(String var0, boolean var1, Consumer<Shader> var2) {
      try {
         if (verts == 0) {
            return;
         }

         Shader var3 = shader(var0);
         if (var3 == null) {
            return;
         }

         if (!SkyShaderRenderer.levelViewProjection(viewProj)) {
            return;
         }

         RenderTarget var4 = Minecraft.getInstance().getMainRenderTarget();
         if (var4 == null) {
            return;
         }

         try (RawGlStateCapture var5 = RawGlStateCapture.capture()) {
            if (RawFramebufferUtil.bindDirect(var4)) {
               GlStateManager._disableScissorTest();
               GlStateManager._disableCull();
               GlStateManager._depthMask(false);
               if (var1) {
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

               buf.flip();
               GL30.glBindVertexArray(vao);
               GL15.glBindBuffer(34962, vbo);
               GL15.glBufferData(34962, buf, 35040);
               var3.bind();
               var3.setUniformMatrix4f("uViewProj", viewProj.get(mat));
               setAxes(var3);
               if (var2 != null) {
                  var2.accept(var3);
               }

               GL11.glDrawArrays(4, 0, verts);
               var3.unbind();
               GL30.glBindVertexArray(0);
               return;
            }
         }
      } catch (Throwable var14) {
         return;
      } finally {
         buf.clear();
         verts = 0;
      }
   }

   public static void drawInstanced(String var0, int var1, boolean var2, int var3, Consumer<Shader> var4) {
      if (var1 > 0) {
         try {
            Shader var5 = shader(var0);
            if (var5 != null) {
               if (SkyShaderRenderer.levelViewProjection(viewProj)) {
                  RenderTarget var6 = Minecraft.getInstance().getMainRenderTarget();
                  if (var6 != null) {
                     try (RawGlStateCapture var7 = RawGlStateCapture.capture()) {
                        if (RawFramebufferUtil.bindDirect(var6)) {
                           GlStateManager._disableScissorTest();
                           GlStateManager._disableCull();
                           GlStateManager._depthMask(false);
                           if (var2) {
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
                           int var8 = 0;
                           if (var3 != 0) {
                              GlStateManager._activeTexture(33984);
                              var8 = GL11.glGetInteger(35097);
                              GlStateManager._bindTexture(var3);
                              GL33.glBindSampler(0, 0);
                           }

                           var5.bind();
                           var5.setUniformMatrix4f("uViewProj", viewProj.get(mat));
                           setAxes(var5);
                           if (var4 != null) {
                              var4.accept(var5);
                           }

                           GL31.glDrawArraysInstanced(5, 0, 4, var1);
                           var5.unbind();
                           GL30.glBindVertexArray(0);
                           if (var3 != 0) {
                              GL33.glBindSampler(0, var8);
                           }

                           return;
                        }
                     }
                  }
               }
            }
         } catch (Throwable var12) {
         }
      }
   }

   private static void setAxes(Shader var0) {
      SkyShaderRenderer.cameraAxes(axR, axU, axF);
      var0.setUniform3f("uRight", axR[0], axR[1], axR[2]);
      var0.setUniform3f("uUp", axU[0], axU[1], axU[2]);
      var0.setUniform3f("uFwd", axF[0], axF[1], axF[2]);
   }

   public static void axes(float[] var0, float[] var1, float[] var2) {
      SkyShaderRenderer.cameraAxes(var0, var1, var2);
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

   private static Shader shader(String var0) {
      Shader var1 = shaders.get(var0);
      if (var1 == null && !failed.contains(var0)) {
         try {
            var1 = new Shader("worldfx", var0);
            shaders.put(var0, var1);
         } catch (Exception var2) {
            failed.add(var0);
         }

         return var1;
      } else {
         return var1;
      }
   }
}
