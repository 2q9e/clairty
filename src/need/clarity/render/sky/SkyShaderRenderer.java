package need.clarity.render.sky;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import need.clarity.api.Hooks;
import need.clarity.modules.visual.SkyShaders;
import need.clarity.render.RawFramebufferUtil;
import need.clarity.render.RawGlStateCapture;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.material.FogType;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import org.lwjgl.system.MemoryUtil;

public final class SkyShaderRenderer {
   private static final Matrix4f levelProjection = new Matrix4f();
   private static boolean haveProjection = false;
   private static final Matrix4f viewRotation = new Matrix4f();
   private static Camera camera;
   private static boolean activeThisFrame = false;
   private static boolean activeLastFrame = false;
   private static final Map<String, SkyProgram> programs = new HashMap<>();
   private static final Set<String> failed = new HashSet<>();
   private static SkyProgram upscaleProgram;
   private static boolean upscaleFailed = false;
   private static int noiseTextureId = 0;
   private static int repeatSamplerId = 0;
   private static int clampSamplerId = 0;
   private static int vertexArrayObject = 0;
   private static int vertexBufferObject = 0;
   private static int reducedResolutionFramebufferId = 0;
   private static int reducedResolutionTextureId = 0;
   private static int reducedResolutionWidth = 0;
   private static int reducedResolutionHeight = 0;
   private static long previousFrameTimestampNanos = 0L;
   private static double animTime = 0.0;
   private static double celestialAngle = 0.0;
   private static final Matrix4f temporaryViewProjectionMatrix = new Matrix4f();
   private static final Matrix4f temporaryInverseViewProjectionMatrix = new Matrix4f();
   private static final Matrix3f temporaryCelestialRotationMatrix = new Matrix3f();
   private static final float[] matrix4UniformValues = new float[16];
   private static final float[] matrix3UniformValues = new float[9];
   private static final Vector3f CELESTIAL_AXIS = new Vector3f(0.0F, 0.766F, 0.643F);
   private static float celestialDirectionSign = 1.0F;
   private static final Matrix4f pixelScaleProjectionMatrix = new Matrix4f();
   private static final Vector4f negativeClipDepthPoint = new Vector4f();
   private static final Vector4f positiveClipDepthPoint = new Vector4f();

   private SkyShaderRenderer() {
   }

   public static void beginFrame(Matrix4fc viewMatrix, Camera currentCamera) {
      activeLastFrame = activeThisFrame;
      activeThisFrame = false;
      if (viewMatrix != null) {
         viewRotation.set(viewMatrix);
      }

      camera = currentCamera;
   }

   public static void captureProjection(Matrix4fc projectionMatrix) {
      levelProjection.set(projectionMatrix);
      haveProjection = true;
   }

   public static boolean levelViewProjection(Matrix4f outputMatrix) {
      if (!haveProjection) {
         return false;
      }
      levelProjection.mul(viewRotation, outputMatrix);
      return outputMatrix.isFinite();
   }

   public static boolean levelProjection(Matrix4f outputMatrix) {
      if (!haveProjection) {
         return false;
      }
      outputMatrix.set(levelProjection);
      return outputMatrix.isFinite();
   }

   public static void cameraAxes(float[] rightAxis, float[] upAxis, float[] forwardAxis) {
      rightAxis[0] = viewRotation.m00();
      rightAxis[1] = viewRotation.m10();
      rightAxis[2] = viewRotation.m20();
      upAxis[0] = viewRotation.m01();
      upAxis[1] = viewRotation.m11();
      upAxis[2] = viewRotation.m21();
      forwardAxis[0] = -viewRotation.m02();
      forwardAxis[1] = -viewRotation.m12();
      forwardAxis[2] = -viewRotation.m22();
   }

   public static boolean isActiveThisFrame() {
      return activeThisFrame;
   }

   public static boolean wasActiveLastFrame() {
      return activeLastFrame && SkyShaders.active();
   }

   public static boolean tryRender(boolean renderingBackground) {
      if (!SkyShaders.active()) {
         return false;
      } else if (renderingBackground && !SkyShaders.renderInEnd()) {
         return false;
      } else {
         Camera currentCamera = camera;
         if (currentCamera != null
            && currentCamera.getFluidInCamera() != null
            && currentCamera.getFluidInCamera() != FogType.NONE
            && currentCamera.getFluidInCamera() != FogType.ATMOSPHERIC) {
            return false;
         } else {
            boolean renderedSuccessfully;
            try {
               renderedSuccessfully = draw();
            } catch (Throwable renderFailure) {
               renderedSuccessfully = false;
            }

            activeThisFrame = renderedSuccessfully;
            return renderedSuccessfully;
         }
      }
   }

   private static boolean draw() {
      RenderSystem.assertOnRenderThread();
      RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
      if (mainTarget != null && mainTarget.width > 0 && mainTarget.height > 0) {
         String presetName = SkyShaders.preset();
         String presetKey = SkyShaders.normalizePresetKey(presetName);
         if (failed.contains(presetKey)) {
            return false;
         } else if (!computeMatrices()) {
            return false;
         } else {
            tickClocks();

            try (RawGlStateCapture glState = RawGlStateCapture.capture()) {
               SkyProgram skyProgram = program(presetKey);
               if (skyProgram != null && ensureCommon()) {
                  float resolutionScale = SkyShaders.resolutionScale();
                  boolean renderAtReducedResolution = resolutionScale < 0.999F && !upscaleFailed;
                  int targetWidth = mainTarget.width;
                  int targetHeight = mainTarget.height;
                  int renderWidth = renderAtReducedResolution ? Math.max(1, Math.round(targetWidth * resolutionScale)) : targetWidth;
                  int renderHeight = renderAtReducedResolution ? Math.max(1, Math.round(targetHeight * resolutionScale)) : targetHeight;
                  GlStateManager._disableDepthTest();
                  GlStateManager._depthMask(false);
                  GlStateManager._disableBlend();
                  GlStateManager._disableCull();
                  GlStateManager._disableScissorTest();
                  GL11.glColorMask(true, true, true, true);
                  if (renderAtReducedResolution && !ensureLowTarget(renderWidth, renderHeight)) {
                     renderAtReducedResolution = false;
                     renderWidth = targetWidth;
                     renderHeight = targetHeight;
                  }

                  if (renderAtReducedResolution) {
                     GL30.glBindFramebuffer(36160, reducedResolutionFramebufferId);
                     GL11.glDrawBuffer(36064);
                     GlStateManager._viewport(0, 0, renderWidth, renderHeight);
                  } else if (!RawFramebufferUtil.bindDirect(mainTarget)) {
                     boolean framebufferBindFailed = false;
                     return false;
                  }

                  int previousSampler = boundSampler0();
                  GlStateManager._activeTexture(33984);
                  GlStateManager._bindTexture(noiseTextureId);
                  GL33.glBindSampler(0, repeatSamplerId);
                  GL20.glUseProgram(skyProgram.programId);
                  setUniforms(skyProgram, presetName, renderHeight);
                  drawTriangle();
                  if (renderAtReducedResolution) {
                     SkyProgram upscaleShader = upscale();
                     if (upscaleShader != null && RawFramebufferUtil.bindDirect(mainTarget)) {
                        GlStateManager._bindTexture(reducedResolutionTextureId);
                        GL33.glBindSampler(0, clampSamplerId);
                        GL20.glUseProgram(upscaleShader.programId);
                        upscaleShader.set1i("uSource", 0);
                        drawTriangle();
                     }
                  }

                  GL33.glBindSampler(0, previousSampler);
                  boolean renderSucceeded = true;
                  return true;
               }

               boolean unusedProgramCheck = false;
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private static void setUniforms(SkyProgram program, String presetName, int targetHeight) {
      float[][] colors = SkyShaders.colors();
      float[] primaryColor = colors[0];
      float[] secondaryColor = colors[1];
      float[] horizonColor = SkyShaders.horizon(presetName, primaryColor, secondaryColor);
      temporaryInverseViewProjectionMatrix.get(matrix4UniformValues);
      program.setMat4("uInvViewProj", matrix4UniformValues);
      program.set1i("uNoise", 0);
      program.set1f("uTime", (float)(animTime % 10000.0));
      program.set3f("uColor1", lin(primaryColor[0]), lin(primaryColor[1]), lin(primaryColor[2]));
      program.set3f("uColor2", lin(secondaryColor[0]), lin(secondaryColor[1]), lin(secondaryColor[2]));
      program.set1f("uIntensity", SkyShaders.intensity());
      program.set1f("uScale", SkyShaders.shaderScale());
      program.set1f("uStars", SkyShaders.starAmount());
      program.set1f("uBrightness", SkyShaders.brightness());
      program.set3f("uHorizon", horizonColor[0], horizonColor[1], horizonColor[2]);
      program.set1f("uHorizonFog", SkyShaders.horizonBlend());
      program.set1f("uDirSign", celestialDirectionSign);
      temporaryCelestialRotationMatrix.rotation((float)celestialAngle, CELESTIAL_AXIS).get(matrix3UniformValues);
      program.setMat3("uCelestial", matrix3UniformValues);
      float pixelScale = Math.abs(pixelScaleProjectionMatrix.m11());
      program.set1f("uPixel", pixelScale > 1.0E-4F ? 2.0F / (pixelScale * targetHeight) : 0.002F);
   }

   private static boolean computeMatrices() {
      if (!haveProjection) {
         return false;
      }
      Matrix4f projectionMatrix = levelProjection;

      pixelScaleProjectionMatrix.set(projectionMatrix);
      projectionMatrix.mul(viewRotation, temporaryViewProjectionMatrix);
      if (temporaryViewProjectionMatrix.isFinite() && !(Math.abs(temporaryViewProjectionMatrix.determinant()) < 1.0E-12F)) {
         temporaryViewProjectionMatrix.invert(temporaryInverseViewProjectionMatrix);
         if (!temporaryInverseViewProjectionMatrix.isFinite()) {
            return false;
         } else {
            temporaryInverseViewProjectionMatrix.transform(0.0F, 0.0F, -1.0F, 1.0F, negativeClipDepthPoint);
            temporaryInverseViewProjectionMatrix.transform(0.0F, 0.0F, 1.0F, 1.0F, positiveClipDepthPoint);
            float horizontalProjection = positiveClipDepthPoint.x * negativeClipDepthPoint.w - negativeClipDepthPoint.x * positiveClipDepthPoint.w;
            float verticalProjection = positiveClipDepthPoint.y * negativeClipDepthPoint.w - negativeClipDepthPoint.y * positiveClipDepthPoint.w;
            float depthProjection = positiveClipDepthPoint.z * negativeClipDepthPoint.w - negativeClipDepthPoint.z * positiveClipDepthPoint.w;
            float viewAxisX = -viewRotation.m02();
            float viewAxisY = -viewRotation.m12();
            float viewAxisZ = -viewRotation.m22();
            celestialDirectionSign = horizontalProjection * viewAxisX + verticalProjection * viewAxisY + depthProjection * viewAxisZ < 0.0F ? -1.0F : 1.0F;
            return true;
         }
      } else {
         return false;
      }
   }

   private static void tickClocks() {
      long currentTimeNanos = System.nanoTime();
      double deltaSeconds = previousFrameTimestampNanos == 0L ? 0.0 : (currentTimeNanos - previousFrameTimestampNanos) / 1.0E9;
      previousFrameTimestampNanos = currentTimeNanos;
      deltaSeconds = Math.max(0.0, Math.min(deltaSeconds, 0.1));
      animTime = animTime + deltaSeconds * SkyShaders.speed();
      celestialAngle = (celestialAngle + deltaSeconds * SkyShaders.skyRotation() * 0.010471975511965976) % (Math.PI * 2);
   }

   private static float lin(float colorChannel) {
      return (float)Math.pow(Math.max(colorChannel, 0.0F), 2.2);
   }

   private static SkyProgram program(String presetKey) {
      SkyProgram skyProgram = programs.get(presetKey);
      if (skyProgram != null) {
         return skyProgram;
      } else {
         try {
            skyProgram = SkyProgram.preset(presetKey);
            programs.put(presetKey, skyProgram);
            return skyProgram;
         } catch (Throwable ignoredProgramCreationFailure) {
            failed.add(presetKey);
            return null;
         }
      }
   }

   private static SkyProgram upscale() {
      if (upscaleProgram == null && !upscaleFailed) {
         try {
            upscaleProgram = SkyProgram.upscale();
         } catch (Throwable ignoredUpscaleCreationFailure) {
            upscaleFailed = true;
         }

         return upscaleProgram;
      } else {
         return upscaleProgram;
      }
   }

   private static boolean ensureCommon() {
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

      if (repeatSamplerId == 0) {
         repeatSamplerId = makeSampler(10497);
         clampSamplerId = makeSampler(33071);
      }

      if (noiseTextureId == 0) {
         noiseTextureId = buildNoise();
      }

      return noiseTextureId != 0;
   }

   private static int makeSampler(int wrapMode) {
      int samplerId = GL33.glGenSamplers();
      GL33.glSamplerParameteri(samplerId, 10241, 9729);
      GL33.glSamplerParameteri(samplerId, 10240, 9729);
      GL33.glSamplerParameteri(samplerId, 10242, wrapMode);
      GL33.glSamplerParameteri(samplerId, 10243, wrapMode);
      return samplerId;
   }

   private static int buildNoise() {
      byte[] noiseChannelRed = new byte[65536];
      byte[] noiseChannelGreen = new byte[65536];
      byte[] noiseChannelBlue = new byte[65536];
      int randomState = -1640531527;

      for (int noisePixelIndex = 0; noisePixelIndex < 65536; noisePixelIndex++) {
         int redRandomStep1 = randomState ^ randomState << 13;
         int redRandomStep2 = redRandomStep1 ^ redRandomStep1 >>> 17;
         int redRandomSample = redRandomStep2 ^ redRandomStep2 << 5;
         noiseChannelRed[noisePixelIndex] = (byte)(redRandomSample >>> 24);
         int greenRandomStep1 = redRandomSample ^ redRandomSample << 13;
         int greenRandomStep2 = greenRandomStep1 ^ greenRandomStep1 >>> 17;
         int greenRandomSample = greenRandomStep2 ^ greenRandomStep2 << 5;
         noiseChannelGreen[noisePixelIndex] = (byte)(greenRandomSample >>> 24);
         int blueRandomStep1 = greenRandomSample ^ greenRandomSample << 13;
         int blueRandomStep2 = blueRandomStep1 ^ blueRandomStep1 >>> 17;
         randomState = blueRandomStep2 ^ blueRandomStep2 << 5;
         noiseChannelBlue[noisePixelIndex] = (byte)(randomState >>> 24);
      }

      ByteBuffer noisePixels = MemoryUtil.memAlloc(262144);

      int resultTexture;
      try {
         for (int noiseRow = 0; noiseRow < 256; noiseRow++) {
            for (int noiseColumn = 0; noiseColumn < 256; noiseColumn++) {
               int noisePixel = noiseRow * 256 + noiseColumn;
               int wrappedNoisePixel = (noiseRow - 17 & 0xFF) * 256 + (noiseColumn - 37 & 0xFF);
               noisePixels.put(noiseChannelRed[noisePixel]).put(noiseChannelRed[wrappedNoisePixel]).put(noiseChannelGreen[noisePixel]).put(noiseChannelBlue[noisePixel]);
            }
         }

         noisePixels.flip();
         int pixelUnpackBuffer = GL11.glGetInteger(35055);
         GL15.glBindBuffer(35052, 0);
         int unpackRowLength = GL11.glGetInteger(3314);
         int unpackSkipPixels = GL11.glGetInteger(3316);
         int unpackSkipRows = GL11.glGetInteger(3315);
         int unpackAlignment = GL11.glGetInteger(3317);
         GL11.glPixelStorei(3314, 0);
         GL11.glPixelStorei(3316, 0);
         GL11.glPixelStorei(3315, 0);
         GL11.glPixelStorei(3317, 4);
         int noiseTexture = GL11.glGenTextures();
         GlStateManager._activeTexture(33984);
         GlStateManager._bindTexture(noiseTexture);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 10497);
         GL11.glTexParameteri(3553, 10243, 10497);
         GL11.glTexParameteri(3553, 33085, 0);
         GL11.glTexImage2D(3553, 0, 32856, 256, 256, 0, 6408, 5121, noisePixels);
         GL11.glPixelStorei(3314, unpackRowLength);
         GL11.glPixelStorei(3316, unpackSkipPixels);
         GL11.glPixelStorei(3315, unpackSkipRows);
         GL11.glPixelStorei(3317, unpackAlignment);
         GL15.glBindBuffer(35052, pixelUnpackBuffer);
         resultTexture = noiseTexture;
      } finally {
         MemoryUtil.memFree(noisePixels);
      }

      return resultTexture;
   }

   private static boolean ensureLowTarget(int targetWidth, int targetHeight) {
      if (reducedResolutionFramebufferId != 0 && reducedResolutionWidth == targetWidth && reducedResolutionHeight == targetHeight) {
         return true;
      } else {
         if (reducedResolutionTextureId == 0) {
            reducedResolutionTextureId = GL11.glGenTextures();
         }

         GlStateManager._activeTexture(33984);
         GlStateManager._bindTexture(reducedResolutionTextureId);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 33085, 0);
         int pixelUnpackBuffer = GL11.glGetInteger(35055);
         GL15.glBindBuffer(35052, 0);
         GL11.glTexImage2D(3553, 0, 34842, targetWidth, targetHeight, 0, 6408, 5126, (FloatBuffer)null);
         GL15.glBindBuffer(35052, pixelUnpackBuffer);
         if (reducedResolutionFramebufferId == 0) {
            reducedResolutionFramebufferId = GL30.glGenFramebuffers();
         }

         GL30.glBindFramebuffer(36160, reducedResolutionFramebufferId);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, reducedResolutionTextureId, 0);
         boolean framebufferComplete = GL30.glCheckFramebufferStatus(36160) == 36053;
         reducedResolutionWidth = framebufferComplete ? targetWidth : 0;
         reducedResolutionHeight = framebufferComplete ? targetHeight : 0;
         if (!framebufferComplete) {
         }

         return framebufferComplete;
      }
   }

   private static int boundSampler0() {
      GlStateManager._activeTexture(33984);
      return GL11.glGetInteger(35097);
   }

   private static void drawTriangle() {
      GL30.glBindVertexArray(vertexArrayObject);
      GL11.glDrawArrays(4, 0, 3);
      GL30.glBindVertexArray(0);
   }

   public static void dispose() {
      try {
         Iterator programIterator = programs.values().iterator();

         while (programIterator.hasNext()) {
            ((SkyProgram)programIterator.next()).delete();
         }

         programs.clear();
         if (upscaleProgram != null) {
            upscaleProgram.delete();
            upscaleProgram = null;
         }

         if (noiseTextureId != 0) {
            GL11.glDeleteTextures(noiseTextureId);
            noiseTextureId = 0;
         }

         if (reducedResolutionTextureId != 0) {
            GL11.glDeleteTextures(reducedResolutionTextureId);
            reducedResolutionTextureId = 0;
         }

         if (reducedResolutionFramebufferId != 0) {
            GL30.glDeleteFramebuffers(reducedResolutionFramebufferId);
            reducedResolutionFramebufferId = 0;
         }

         if (repeatSamplerId != 0) {
            GL33.glDeleteSamplers(repeatSamplerId);
            repeatSamplerId = 0;
         }

         if (clampSamplerId != 0) {
            GL33.glDeleteSamplers(clampSamplerId);
            clampSamplerId = 0;
         }

         if (vertexBufferObject != 0) {
            GL15.glDeleteBuffers(vertexBufferObject);
            vertexBufferObject = 0;
         }

         if (vertexArrayObject != 0) {
            GL30.glDeleteVertexArrays(vertexArrayObject);
            vertexArrayObject = 0;
         }
      } catch (Throwable ignoredDisposeFailure) {
      }
   }

   static {
      Hooks.bool0("SkyRenderer.wasActiveLastFrame", SkyShaderRenderer::wasActiveLastFrame);
      Hooks.bool0("SkyRenderer.isActiveThisFrame", SkyShaderRenderer::isActiveThisFrame);
      Hooks.act1("SkyRenderer.beginFrame", hookArguments -> {
         Object[] hookParameters = (Object[])hookArguments;
         beginFrame((Matrix4fc)hookParameters[0], (Camera)hookParameters[1]);
      });
      Hooks.act1("SkyRenderer.captureProjection", hookArguments -> captureProjection((Matrix4fc)hookArguments));
      Hooks.bool1("SkyRenderer.tryRender", hookArguments -> tryRender((Boolean)hookArguments));
   }
}
