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
   private static final Matrix4f viewRotationMatrix = new Matrix4f();
   private static final Matrix3f currentViewRotation = new Matrix3f();
   private static final Matrix3f previousViewRotation = new Matrix3f();
   private static final Matrix3f rotationDeltaMatrix = new Matrix3f();
   private static final Matrix4f projectionMatrix = new Matrix4f();
   private static final float[] rotationDeltaMatrixValues = new float[9];
   private static boolean hasPreviousViewRotation = false;
   private static long previousFrameTimestampNanos = 0L;
   private static int program = 0;
   private static int sceneTextureUniformLocation;
   private static int rotationDeltaUniformLocation;
   private static int focalScaleUniformLocation;
   private static int blurScaleUniformLocation;
   private static int maxBlurLengthUniformLocation;
   private static int renderTargetSizeUniformLocation;
   private static boolean failed = false;
   private static int vertexArrayObject = 0;
   private static int vertexBufferObject = 0;
   private static int textureSamplerId = 0;
   private static int sceneCopyTextureId = 0;
   private static int sceneCopyFramebufferId = 0;
   private static int sceneReadFramebufferId = 0;
   private static int sceneCopyWidth = 0;
   private static int sceneCopyHeight = 0;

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
         hasPreviousViewRotation = false;
         previousFrameTimestampNanos = 0L;
      }
   }

   private static void run() {
      RenderSystem.assertOnRenderThread();
      Minecraft minecraftClient = Minecraft.getInstance();
      if (minecraftClient.level != null && minecraftClient.player != null) {
         long currentTimeNanos = System.nanoTime();
         float frameDeltaSeconds = previousFrameTimestampNanos == 0L ? 0.016666668F : (float)(currentTimeNanos - previousFrameTimestampNanos) / 1.0E9F;
         previousFrameTimestampNanos = currentTimeNanos;
         frameDeltaSeconds = Math.max(0.001F, Math.min(0.05F, frameDeltaSeconds));
         viewRotationMatrix.identity().rotate(minecraftClient.gameRenderer.getMainCamera().rotation());
         currentViewRotation.set(viewRotationMatrix);
         if (!hasPreviousViewRotation) {
            previousViewRotation.set(currentViewRotation);
            hasPreviousViewRotation = true;
         } else {
            currentViewRotation.transpose(rotationDeltaMatrix);
            previousViewRotation.mul(rotationDeltaMatrix, rotationDeltaMatrix);
            previousViewRotation.set(currentViewRotation);
            float rotationTrace = rotationDeltaMatrix.m00() + rotationDeltaMatrix.m11() + rotationDeltaMatrix.m22();
            float cameraRotationAngle = (float)Math.acos(Math.max(-1.0F, Math.min(1.0F, (rotationTrace - 1.0F) * 0.5F)));
            if (!(cameraRotationAngle > CUT_ANGLE) && Float.isFinite(cameraRotationAngle)) {
               RenderTarget mainRenderTarget = minecraftClient.getMainRenderTarget();
               if (mainRenderTarget != null && mainRenderTarget.width > 0 && mainRenderTarget.height > 0) {
                  if (SkyShaderRenderer.levelProjection(projectionMatrix)) {
                     float horizontalFocalScale = Math.abs(projectionMatrix.m00());
                     float verticalFocalScale = Math.abs(projectionMatrix.m11());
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
                                    GL30.glBindFramebuffer(36160, sceneReadFramebufferId);
                                    GL30.glFramebufferTexture2D(36160, 36064, 3553, sceneTexture, 0);
                                    if (GL30.glCheckFramebufferStatus(36160) != 36053) {
                                       return;
                                    }
                                 }

                                 GlStateManager._disableScissorTest();
                                 GL30.glBindFramebuffer(36008, sceneReadFramebufferId);
                                 GL11.glReadBuffer(36064);
                                 GL30.glBindFramebuffer(36009, sceneCopyFramebufferId);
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
                                 GlStateManager._bindTexture(sceneCopyTextureId);
                                 GL33.glBindSampler(0, textureSamplerId);
                                 GL20.glUseProgram(program);
                                 rotationDeltaMatrix.get(rotationDeltaMatrixValues);
                                 GL20.glUniform1i(sceneTextureUniformLocation, 0);
                                 GL20.glUniformMatrix3fv(rotationDeltaUniformLocation, false, rotationDeltaMatrixValues);
                                 GL20.glUniform2f(focalScaleUniformLocation, horizontalFocalScale, verticalFocalScale);
                                 GL20.glUniform1f(blurScaleUniformLocation, blurScale);
                                 GL20.glUniform1f(maxBlurLengthUniformLocation, MotionBlur.getMaxBlurLengthFraction());
                                 GL20.glUniform2f(renderTargetSizeUniformLocation, mainRenderTarget.width, mainRenderTarget.height);
                                 GL20.glUniform1i(0, MotionBlur.getSampleCount());
                                 GL30.glBindVertexArray(vertexArrayObject);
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
         hasPreviousViewRotation = false;
      }
   }

   private static boolean ensureResources(int targetWidth, int targetHeight) {
      if (program == 0 && !buildProgram()) {
         return false;
      } else {
         if (vertexArrayObject == 0) {
            vertexArrayObject = GL30.glGenVertexArrays();
            vertexBufferObject = GL15.glGenBuffers();
            GL30.glBindVertexArray(vertexArrayObject);
            GL15.glBindBuffer(34962, vertexBufferObject);
            GL15.glBufferData(34962, new float[]{-1.0F, -1.0F, 0.0F, 3.0F, -1.0F, 0.0F, -1.0F, 3.0F, 0.0F}, 35044);
            GL20.glEnableVertexAttribArray(0);
            GL20.glVertexAttribPointer(0, 3, 5126, false, 12, 0L);
            GL30.glBindVertexArray(0);
         }

         if (textureSamplerId == 0) {
            textureSamplerId = GL33.glGenSamplers();
            GL33.glSamplerParameteri(textureSamplerId, 10241, 9729);
            GL33.glSamplerParameteri(textureSamplerId, 10240, 9729);
            GL33.glSamplerParameteri(textureSamplerId, 10242, 33071);
            GL33.glSamplerParameteri(textureSamplerId, 10243, 33071);
         }

         if (sceneReadFramebufferId == 0) {
            sceneReadFramebufferId = GL30.glGenFramebuffers();
         }

         if (sceneCopyFramebufferId != 0 && sceneCopyWidth == targetWidth && sceneCopyHeight == targetHeight) {
            return true;
         } else {
            if (sceneCopyTextureId == 0) {
               sceneCopyTextureId = GL11.glGenTextures();
            }

            GlStateManager._activeTexture(33984);
            GlStateManager._bindTexture(sceneCopyTextureId);
            GL11.glTexParameteri(3553, 33085, 0);
            int previousPixelUnpackBuffer = GL11.glGetInteger(35055);
            GL15.glBindBuffer(35052, 0);
            GL11.glTexImage2D(3553, 0, 32856, targetWidth, targetHeight, 0, 6408, 5121, (ByteBuffer)null);
            GL15.glBindBuffer(35052, previousPixelUnpackBuffer);
            if (sceneCopyFramebufferId == 0) {
               sceneCopyFramebufferId = GL30.glGenFramebuffers();
            }

            GL30.glBindFramebuffer(36160, sceneCopyFramebufferId);
            GL30.glFramebufferTexture2D(36160, 36064, 3553, sceneCopyTextureId, 0);
            boolean framebufferComplete = GL30.glCheckFramebufferStatus(36160) == 36053;
            sceneCopyWidth = framebufferComplete ? targetWidth : 0;
            sceneCopyHeight = framebufferComplete ? targetHeight : 0;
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
            sceneTextureUniformLocation = GL20.glGetUniformLocation(shaderProgram, "uScene");
            rotationDeltaUniformLocation = GL20.glGetUniformLocation(shaderProgram, "uDelta");
            focalScaleUniformLocation = GL20.glGetUniformLocation(shaderProgram, "uFocal");
            blurScaleUniformLocation = GL20.glGetUniformLocation(shaderProgram, "uScale");
            maxBlurLengthUniformLocation = GL20.glGetUniformLocation(shaderProgram, "uMaxLen");
            renderTargetSizeUniformLocation = GL20.glGetUniformLocation(shaderProgram, "uSize");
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
