package need.clarity.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import need.clarity.api.Hooks;
import need.clarity.modules.visual.MotionBlur;
import need.clarity.render.sky.SkyShaderRenderer;
import net.minecraft.client.Minecraft;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;

public final class MotionBlurRenderer {
   private static final float CUT_ANGLE = (float)Math.toRadians(45.0);
   private static final Matrix4f view = new Matrix4f();
   private static final Matrix3f cur = new Matrix3f();
   private static final Matrix3f prev = new Matrix3f();
   private static final Matrix3f delta = new Matrix3f();
   private static final Matrix4f proj = new Matrix4f();
   private static final float[] m3 = new float[9];
   private static boolean havePrev = false;
   private static long lastNanos = 0L;
   private static int program = 0;
   private static int locScene;
   private static int locDelta;
   private static int locFocal;
   private static int locScale;
   private static int locMaxLen;
   private static int locSize;
   private static boolean failed = false;
   private static int vao = 0;
   private static int vbo = 0;
   private static int sampler = 0;
   private static int copyTex = 0;
   private static int copyFbo = 0;
   private static int readFbo = 0;
   private static int copyW = 0;
   private static int copyH = 0;

   private MotionBlurRenderer() {
   }

   public static void apply() {
      if (MotionBlur.isActive() && !failed) {
         try {
            run();
         } catch (Throwable var0) {
            failed = true;
         }
      } else {
         havePrev = false;
         lastNanos = 0L;
      }
   }

   private static void run() {
      RenderSystem.assertOnRenderThread();
      Minecraft var0 = Minecraft.getInstance();
      if (var0.level != null && var0.player != null) {
         long var1 = System.nanoTime();
         float var3 = lastNanos == 0L ? 0.016666668F : (float)(var1 - lastNanos) / 1.0E9F;
         lastNanos = var1;
         var3 = Math.max(0.001F, Math.min(0.05F, var3));
         view.identity().rotate(var0.gameRenderer.getMainCamera().rotation());
         cur.set(view);
         if (!havePrev) {
            prev.set(cur);
            havePrev = true;
         } else {
            cur.transpose(delta);
            prev.mul(delta, delta);
            prev.set(cur);
            float var5 = delta.m00() + delta.m11() + delta.m22();
            float var6 = (float)Math.acos(Math.max(-1.0F, Math.min(1.0F, (var5 - 1.0F) * 0.5F)));
            if (!(var6 > CUT_ANGLE) && Float.isFinite(var6)) {
               RenderTarget var7 = var0.getMainRenderTarget();
               if (var7 != null && var7.width > 0 && var7.height > 0) {
                  if (SkyShaderRenderer.levelProjection(proj)) {
                     float var8 = Math.abs(proj.m00());
                     float var9 = Math.abs(proj.m11());
                     if (!(var8 < 1.0E-4F) && !(var9 < 1.0E-4F)) {
                        float var10 = MotionBlur.getBlurScale() / var3;
                        if (!(var6 * Math.max(var8, var9) * 0.5F * var10 * Math.max(var7.width, var7.height) < 0.75F)) {
                           int var12 = RawFramebufferUtil.getColorTextureId(var7);
                           if (var12 != 0) {
                              try (RawGlStateCapture var13 = RawGlStateCapture.capture()) {
                                 if (!ensureResources(var7.width, var7.height)) {
                                    return;
                                 }

                                 if (0 != var12) {
                                    GL30.glBindFramebuffer(36160, readFbo);
                                    GL30.glFramebufferTexture2D(36160, 36064, 3553, var12, 0);
                                    if (GL30.glCheckFramebufferStatus(36160) != 36053) {
                                       return;
                                    }
                                 }

                                 GlStateManager._disableScissorTest();
                                 GL30.glBindFramebuffer(36008, readFbo);
                                 GL11.glReadBuffer(36064);
                                 GL30.glBindFramebuffer(36009, copyFbo);
                                 GL11.glDrawBuffer(36064);
                                 GL30.glBlitFramebuffer(0, 0, var7.width, var7.height, 0, 0, var7.width, var7.height, 16384, 9728);
                                 if (!RawFramebufferUtil.bindDirect(var7)) {
                                    return;
                                 }

                                 GlStateManager._disableDepthTest();
                                 GlStateManager._depthMask(false);
                                 GlStateManager._disableBlend();
                                 GlStateManager._disableCull();
                                 GL11.glColorMask(true, true, true, true);
                                 GlStateManager._activeTexture(33984);
                                 int var14 = GL11.glGetInteger(35097);
                                 GlStateManager._bindTexture(copyTex);
                                 GL33.glBindSampler(0, sampler);
                                 GL20.glUseProgram(program);
                                 delta.get(m3);
                                 GL20.glUniform1i(locScene, 0);
                                 GL20.glUniformMatrix3fv(locDelta, false, m3);
                                 GL20.glUniform2f(locFocal, var8, var9);
                                 GL20.glUniform1f(locScale, var10);
                                 GL20.glUniform1f(locMaxLen, MotionBlur.getMaxBlurLengthFraction());
                                 GL20.glUniform2f(locSize, var7.width, var7.height);
                                 GL20.glUniform1i(0, MotionBlur.getSampleCount());
                                 GL30.glBindVertexArray(vao);
                                 GL11.glDrawArrays(4, 0, 3);
                                 GL30.glBindVertexArray(0);
                                 GL33.glBindSampler(0, var14);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         havePrev = false;
      }
   }

   private static boolean ensureResources(int var0, int var1) {
      if (program == 0 && !buildProgram()) {
         return false;
      } else {
         if (vao == 0) {
            vao = GL30.glGenVertexArrays();
            vbo = GL15.glGenBuffers();
            GL30.glBindVertexArray(vao);
            GL15.glBindBuffer(34962, vbo);
            GL15.glBufferData(34962, new float[]{-1.0F, -1.0F, 0.0F, 3.0F, -1.0F, 0.0F, -1.0F, 3.0F, 0.0F}, 35044);
            GL20.glEnableVertexAttribArray(0);
            GL20.glVertexAttribPointer(0, 3, 5126, false, 12, 0L);
            GL30.glBindVertexArray(0);
         }

         if (sampler == 0) {
            sampler = GL33.glGenSamplers();
            GL33.glSamplerParameteri(sampler, 10241, 9729);
            GL33.glSamplerParameteri(sampler, 10240, 9729);
            GL33.glSamplerParameteri(sampler, 10242, 33071);
            GL33.glSamplerParameteri(sampler, 10243, 33071);
         }

         if (readFbo == 0) {
            readFbo = GL30.glGenFramebuffers();
         }

         if (copyFbo != 0 && copyW == var0 && copyH == var1) {
            return true;
         } else {
            if (copyTex == 0) {
               copyTex = GL11.glGenTextures();
            }

            GlStateManager._activeTexture(33984);
            GlStateManager._bindTexture(copyTex);
            GL11.glTexParameteri(3553, 33085, 0);
            int var2 = GL11.glGetInteger(35055);
            GL15.glBindBuffer(35052, 0);
            GL11.glTexImage2D(3553, 0, 32856, var0, var1, 0, 6408, 5121, (ByteBuffer)null);
            GL15.glBindBuffer(35052, var2);
            if (copyFbo == 0) {
               copyFbo = GL30.glGenFramebuffers();
            }

            GL30.glBindFramebuffer(36160, copyFbo);
            GL30.glFramebufferTexture2D(36160, 36064, 3553, copyTex, 0);
            boolean var3 = GL30.glCheckFramebufferStatus(36160) == 36053;
            copyW = var3 ? var0 : 0;
            copyH = var3 ? var1 : 0;
            return var3;
         }
      }
   }

   private static boolean buildProgram() {
      try {
         int var0 = compile(35633, read("blur.vsh"));
         int var1 = compile(35632, read("blur.fsh"));
         int var2 = GL20.glCreateProgram();
         GL20.glAttachShader(var2, var0);
         GL20.glAttachShader(var2, var1);
         GL20.glBindAttribLocation(var2, 0, "Position");
         GL20.glLinkProgram(var2);
         GL20.glDetachShader(var2, var0);
         GL20.glDetachShader(var2, var1);
         GL20.glDeleteShader(var0);
         GL20.glDeleteShader(var1);
         if (GL20.glGetProgrami(var2, 35714) == 0) {
            GL20.glDeleteProgram(var2);
            failed = true;
            return false;
         } else {
            program = var2;
            locScene = GL20.glGetUniformLocation(var2, "uScene");
            locDelta = GL20.glGetUniformLocation(var2, "uDelta");
            locFocal = GL20.glGetUniformLocation(var2, "uFocal");
            locScale = GL20.glGetUniformLocation(var2, "uScale");
            locMaxLen = GL20.glGetUniformLocation(var2, "uMaxLen");
            locSize = GL20.glGetUniformLocation(var2, "uSize");
            GL20.glGetUniformLocation(var2, "uSamples");
            return true;
         }
      } catch (Throwable var3) {
         failed = true;
         return false;
      }
   }

   private static int compile(int var0, String var1) {
      int var2 = GL20.glCreateShader(var0);
      GL20.glShaderSource(var2, var1);
      GL20.glCompileShader(var2);
      if (GL20.glGetShaderi(var2, 35713) == 0) {
         String var3 = GL20.glGetShaderInfoLog(var2);
         GL20.glDeleteShader(var2);
         throw new RuntimeException(var3);
      } else {
         return var2;
      }
   }

   private static String read(String var0) throws IOException {
      String var2;
      try (InputStream var1 = MotionBlurRenderer.class.getResourceAsStream("/assets/clarity/shaders/motionblur/" + var0)) {
         if (var1 == null) {
            throw new IOException("missing " + var0);
         }

         var2 = new String(var1.readAllBytes(), StandardCharsets.UTF_8);
      }

      return var2;
   }

   static {
      Hooks.act0("MotionBlur.apply", MotionBlurRenderer::apply);
   }
}
