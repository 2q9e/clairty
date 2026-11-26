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
         } catch (Throwable ignoredRenderFailure) {
            failed = true;
         }
      } else {
         havePrev = false;
         lastNanos = 0L;
      }
   }

   private static void run() {
      RenderSystem.assertOnRenderThread();
      Minecraft minecraftClient = Minecraft.getInstance();
      if (minecraftClient.level != null && minecraftClient.player != null) {
         long currentTimeNanos = System.nanoTime();
         float frameDeltaSeconds = lastNanos == 0L ? 0.016666668F : (float)(currentTimeNanos - lastNanos) / 1.0E9F;
         lastNanos = currentTimeNanos;
         frameDeltaSeconds = Math.max(0.001F, Math.min(0.05F, frameDeltaSeconds));
         view.identity().rotate(minecraftClient.gameRenderer.getMainCamera().rotation());
         cur.set(view);
         if (!havePrev) {
            prev.set(cur);
            havePrev = true;
         } else {
            cur.transpose(delta);
            prev.mul(delta, delta);
            prev.set(cur);
            float rotationTrace = delta.m00() + delta.m11() + delta.m22();
            float cameraRotationAngle = (float)Math.acos(Math.max(-1.0F, Math.min(1.0F, (rotationTrace - 1.0F) * 0.5F)));
            if (!(cameraRotationAngle > CUT_ANGLE) && Float.isFinite(cameraRotationAngle)) {
               RenderTarget mainRenderTarget = minecraftClient.getMainRenderTarget();
               if (mainRenderTarget != null && mainRenderTarget.width > 0 && mainRenderTarget.height > 0) {
                  if (SkyShaderRenderer.levelProjection(proj)) {
                     float horizontalFocalScale = Math.abs(proj.m00());
                     float verticalFocalScale = Math.abs(proj.m11());
                     if (!(horizontalFocalScale < 1.0E-4F) && !(verticalFocalScale < 1.0E-4F)) {
                        float blurScale = MotionBlur.getBlurScale() / frameDeltaSeconds;
                        if (!(cameraRotationAngle * Math.max(horizontalFocalScale, verticalFocalScale) * 0.5F * blurScale * Math.max(mainRenderTarget.width, mainRenderTarget.height) < 0.75F)) {
                           int sceneTexture = RawFramebufferUtil.getColorTextureId(mainRenderTarget);
                           if (sceneTexture != 0) {
                              try (RawGlStateCapture glState = RawGlStateCapture.capture()) {
                                 if (!ensureResources(mainRenderTarget.width, mainRenderTarget.height)) {
                                    return;
                                 }

                                 if (0 != sceneTexture) {
                                    GL30.glBindFramebuffer(36160, readFbo);
                                    GL30.glFramebufferTexture2D(36160, 36064, 3553, sceneTexture, 0);
                                    if (GL30.glCheckFramebufferStatus(36160) != 36053) {
                                       return;
                                    }
                                 }

                                 GlStateManager._disableScissorTest();
                                 GL30.glBindFramebuffer(36008, readFbo);
                                 GL11.glReadBuffer(36064);
                                 GL30.glBindFramebuffer(36009, copyFbo);
                                 GL11.glDrawBuffer(36064);
                                 GL30.glBlitFramebuffer(0, 0, mainRenderTarget.width, mainRenderTarget.height, 0, 0, mainRenderTarget.width, mainRenderTarget.height, 16384, 9728);
                                 if (!RawFramebufferUtil.bindDirect(mainRenderTarget)) {
                                    return;
                                 }

                                 GlStateManager._disableDepthTest();
                                 GlStateManager._depthMask(false);
                                 GlStateManager._disableBlend();
                                 GlStateManager._disableCull();
                                 GL11.glColorMask(true, true, true, true);
                                 GlStateManager._activeTexture(33984);
                                 int previousSamplerBinding = GL11.glGetInteger(35097);
                                 GlStateManager._bindTexture(copyTex);
                                 GL33.glBindSampler(0, sampler);
                                 GL20.glUseProgram(program);
                                 delta.get(m3);
                                 GL20.glUniform1i(locScene, 0);
                                 GL20.glUniformMatrix3fv(locDelta, false, m3);
                                 GL20.glUniform2f(locFocal, horizontalFocalScale, verticalFocalScale);
                                 GL20.glUniform1f(locScale, blurScale);
                                 GL20.glUniform1f(locMaxLen, MotionBlur.getMaxBlurLengthFraction());
                                 GL20.glUniform2f(locSize, mainRenderTarget.width, mainRenderTarget.height);
                                 GL20.glUniform1i(0, MotionBlur.getSampleCount());
                                 GL30.glBindVertexArray(vao);
                                 GL11.glDrawArrays(4, 0, 3);
                                 GL30.glBindVertexArray(0);
                                 GL33.glBindSampler(0, previousSamplerBinding);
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

   private static boolean ensureResources(int targetWidth, int targetHeight) {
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

         if (copyFbo != 0 && copyW == targetWidth && copyH == targetHeight) {
            return true;
         } else {
            if (copyTex == 0) {
               copyTex = GL11.glGenTextures();
            }

            GlStateManager._activeTexture(33984);
            GlStateManager._bindTexture(copyTex);
            GL11.glTexParameteri(3553, 33085, 0);
            int previousPixelUnpackBuffer = GL11.glGetInteger(35055);
            GL15.glBindBuffer(35052, 0);
            GL11.glTexImage2D(3553, 0, 32856, targetWidth, targetHeight, 0, 6408, 5121, (ByteBuffer)null);
            GL15.glBindBuffer(35052, previousPixelUnpackBuffer);
            if (copyFbo == 0) {
               copyFbo = GL30.glGenFramebuffers();
            }

            GL30.glBindFramebuffer(36160, copyFbo);
            GL30.glFramebufferTexture2D(36160, 36064, 3553, copyTex, 0);
            boolean framebufferComplete = GL30.glCheckFramebufferStatus(36160) == 36053;
            copyW = framebufferComplete ? targetWidth : 0;
            copyH = framebufferComplete ? targetHeight : 0;
            return framebufferComplete;
         }
      }
   }

   private static boolean buildProgram() {
      try {
         int vertexShader = compile(35633, read("blur.vsh"));
         int fragmentShader = compile(35632, read("blur.fsh"));
         int shaderProgram = GL20.glCreateProgram();
         GL20.glAttachShader(shaderProgram, vertexShader);
         GL20.glAttachShader(shaderProgram, fragmentShader);
         GL20.glBindAttribLocation(shaderProgram, 0, "Position");
         GL20.glLinkProgram(shaderProgram);
         GL20.glDetachShader(shaderProgram, vertexShader);
         GL20.glDetachShader(shaderProgram, fragmentShader);
         GL20.glDeleteShader(vertexShader);
         GL20.glDeleteShader(fragmentShader);
         if (GL20.glGetProgrami(shaderProgram, 35714) == 0) {
            GL20.glDeleteProgram(shaderProgram);
            failed = true;
            return false;
         } else {
            program = shaderProgram;
            locScene = GL20.glGetUniformLocation(shaderProgram, "uScene");
            locDelta = GL20.glGetUniformLocation(shaderProgram, "uDelta");
            locFocal = GL20.glGetUniformLocation(shaderProgram, "uFocal");
            locScale = GL20.glGetUniformLocation(shaderProgram, "uScale");
            locMaxLen = GL20.glGetUniformLocation(shaderProgram, "uMaxLen");
            locSize = GL20.glGetUniformLocation(shaderProgram, "uSize");
            GL20.glGetUniformLocation(shaderProgram, "uSamples");
            return true;
         }
      } catch (Throwable ignoredShaderBuildFailure) {
         failed = true;
         return false;
      }
   }

   private static int compile(int shaderType, String shaderSource) {
      int shader = GL20.glCreateShader(shaderType);
      GL20.glShaderSource(shader, shaderSource);
      GL20.glCompileShader(shader);
      if (GL20.glGetShaderi(shader, 35713) == 0) {
         String shaderInfoLog = GL20.glGetShaderInfoLog(shader);
         GL20.glDeleteShader(shader);
         throw new RuntimeException(shaderInfoLog);
      } else {
         return shader;
      }
   }

   private static String read(String resourceName) throws IOException {
      String shaderSource;
      try (InputStream shaderStream = MotionBlurRenderer.class.getResourceAsStream("/assets/clarity/shaders/motionblur/" + resourceName)) {
         if (shaderStream == null) {
            throw new IOException("missing " + resourceName);
         }

         shaderSource = new String(shaderStream.readAllBytes(), StandardCharsets.UTF_8);
      }

      return shaderSource;
   }

   static {
      Hooks.act0("MotionBlur.apply", MotionBlurRenderer::apply);
   }
}
