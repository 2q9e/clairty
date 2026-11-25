package need.clarity.render.handshader;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.RenderTarget;
import java.nio.FloatBuffer;
import need.clarity.modules.visual.HandShaders;
import need.clarity.render.RawFramebufferUtil;
import need.clarity.render.RawGlStateCapture;
import need.clarity.render.Shader;
import need.clarity.render.ShaderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;

public final class HandFx {
   private static Shader maskShader;
   private static Shader blurShader;
   private static Shader glowShader;
   private static Shader glassShader;
   private static Shader hologramShader;
   private static Shader plainBlurShader;
   private static Shader wispAdvectionShader;
   private static Shader wispShader;
   private static final HandFxTarget currentWispHistory = new HandFxTarget();
   private static final HandFxTarget nextWispHistory = new HandFxTarget();
   private static boolean initialized = false;
   private static boolean initializationFailed = false;
   private static final HandFxTarget halfResolutionTarget = new HandFxTarget();
   private static final HandFxTarget halfResolutionScratch = new HandFxTarget();
   private static final HandFxTarget quarterResolutionTarget = new HandFxTarget();
   private static final HandFxTarget quarterResolutionScratch = new HandFxTarget();
   private static int linearSampler = 0;
   private static int nearestSampler = 0;
   private static boolean backgroundCaptureValid = false;
   private static int backgroundCaptureDivisor = 2;
   private static long lastWispUpdateNanos = 0L;
   private static float windX;
   private static float windY;
   private static float windVelocityX;
   private static float windVelocityY;
   private static float previousYaw;
   private static float previousPitch;
   private static boolean havePreviousLook = false;
   private static final long START_NANOS = System.nanoTime();

   private HandFx() {
   }

   public static boolean handles(String shaderName) {
      return "Glass".equals(shaderName) || "Glow".equals(shaderName) || "Hologram".equals(shaderName) || "Blur".equals(shaderName) || "Wisp".equals(shaderName);
   }

   private static boolean ensureInitialized() {
      if (initialized) {
         return true;
      } else if (initializationFailed) {
         return false;
      } else {
         try {
            maskShader = new Shader("hand", "fx_mask");
            blurShader = new Shader("hand", "fx_blur");
            glowShader = new Shader("hand", "glowfx");
            glassShader = new Shader("hand", "glass");
            hologramShader = new Shader("hand", "holo");
            plainBlurShader = new Shader("hand", "plainblur");
            wispAdvectionShader = new Shader("hand", "wisp_advect");
            wispShader = new Shader("hand", "wisp");
            linearSampler = makeSampler(9729);
            nearestSampler = makeSampler(9728);
            initialized = true;
         } catch (Exception initializationError) {
            initializationFailed = true;
         }

         return initialized;
      }
   }

   private static int makeSampler(int filterMode) {
      int samplerId = GL33.glGenSamplers();
      GL33.glSamplerParameteri(samplerId, 10241, filterMode);
      GL33.glSamplerParameteri(samplerId, 10240, filterMode);
      GL33.glSamplerParameteri(samplerId, 10242, 33071);
      GL33.glSamplerParameteri(samplerId, 10243, 33071);
      return samplerId;
   }

   private static int backgroundDownsampleDivisor(float resolutionScale) {
      return HandShaders.blurRadius() * resolutionScale <= 8.0F ? 2 : 4;
   }

   public static void captureBackground() {
      backgroundCaptureValid = false;
      String shaderName = HandShaders.selectedShader();
      boolean captureBackgroundBlur = "Blur".equals(shaderName) && !HandShaders.blurTargetsHandItself();
      if ("Glass".equals(shaderName) || "Hologram".equals(shaderName) || captureBackgroundBlur) {
         RenderTarget mainRenderTarget = Minecraft.getInstance().getMainRenderTarget();
         if (mainRenderTarget != null && mainRenderTarget.width > 0 && mainRenderTarget.height > 0 && ensureInitialized()) {
            try {
               try (RawGlStateCapture glStateCapture = RawGlStateCapture.capture()) {
                  int downsampleDivisor = !"Glass".equals(shaderName) && !captureBackgroundBlur ? 2 : backgroundDownsampleDivisor(mainRenderTarget.height / 1080.0F);
                  HandFxTarget captureTarget = downsampleDivisor == 2 ? halfResolutionTarget : quarterResolutionTarget;
                  if (ensure(captureTarget, mainRenderTarget.width / downsampleDivisor, mainRenderTarget.height / downsampleDivisor)) {
                     if (!RawFramebufferUtil.bindDirect(mainRenderTarget)) {
                        return;
                     }

                     GlStateManager._disableScissorTest();
                     GL30.glBindFramebuffer(36009, captureTarget.framebufferId);
                     GL30.glBlitFramebuffer(0, 0, mainRenderTarget.width, mainRenderTarget.height, 0, 0, captureTarget.width, captureTarget.height, 16384, 9729);
                     backgroundCaptureValid = true;
                     backgroundCaptureDivisor = downsampleDivisor;
                     return;
                  }
               }
            } catch (Throwable captureError) {
            }
         }
      }
   }

   public static void render(String shaderName, RenderTarget mainRenderTarget, RenderTarget copyTarget) {
      if (ensureInitialized()) {
         int colorTextureId = RawFramebufferUtil.getColorTextureId(copyTarget);
         int depthTextureId = RawFramebufferUtil.getDepthTextureId(copyTarget);
         if (colorTextureId != 0 && depthTextureId != 0) {
            int[] previousSamplers = new int[4];

            for (int textureUnit = 0; textureUnit < 4; textureUnit++) {
               GlStateManager._activeTexture(33984 + textureUnit);
               previousSamplers[textureUnit] = GL11.glGetInteger(35097);
            }

            GlStateManager._activeTexture(33987);
            int previousTextureBinding = GL11.glGetInteger(32873);
            try {
               GlStateManager._disableBlend();
               GlStateManager._disableDepthTest();
               GlStateManager._disableScissorTest();
               GlStateManager._disableCull();
               bind(0, colorTextureId, linearSampler);
               bind(1, depthTextureId, nearestSampler);
               int width = mainRenderTarget.width;
               int height = mainRenderTarget.height;
               float resolutionScale = height / 1080.0F;
               switch (shaderName) {
                  case "Glow":
                     glow(mainRenderTarget, width, height, resolutionScale);
                     break;
                  case "Glass":
                     glass(mainRenderTarget, width, height, resolutionScale);
                     break;
                  case "Hologram":
                     hologram(mainRenderTarget, width, height, resolutionScale);
                     break;
                  case "Blur":
                     plainBlur(mainRenderTarget, width, height, resolutionScale);
                     break;
                  case "Wisp":
                     wisp(mainRenderTarget, width, height);
                     break;
                  default:
                     break;
               }
            } finally {
               for (int textureUnit = 0; textureUnit < 4; textureUnit++) {
                  GL33.glBindSampler(textureUnit, previousSamplers[textureUnit]);
               }

               GlStateManager._activeTexture(33987);
               GlStateManager._bindTexture(previousTextureBinding);
               GlStateManager._activeTexture(33984);
               backgroundCaptureValid = false;
            }
         }
      }
   }

   private static void glow(RenderTarget mainRenderTarget, int width, int height, float resolutionScale) {
      float blurSigma = Math.max(0.5F, HandShaders.glowRadius() * resolutionScale / 1.6F);
      int downsampleDivisor = blurSigma <= 6.0F ? 2 : 4;
      HandFxTarget glowMask = downsampleDivisor == 2 ? halfResolutionTarget : quarterResolutionTarget;
      HandFxTarget blurScratch = downsampleDivisor == 2 ? halfResolutionScratch : quarterResolutionScratch;
      if (ensure(glowMask, width / downsampleDivisor, height / downsampleDivisor) && ensure(blurScratch, width / downsampleDivisor, height / downsampleDivisor)) {
         mask(glowMask, width, height, downsampleDivisor);
         blur(glowMask, blurScratch, blurSigma / downsampleDivisor);
         if (RawFramebufferUtil.bindDirect(mainRenderTarget)) {
            bind(2, glowMask.textureId, linearSampler);
            int argbColor = HandShaders.glowModeColor();
            glowShader.bind();
            glowShader.setUniform1i("ColorTexture", 0);
            glowShader.setUniform1i("DepthTexture", 1);
            glowShader.setUniform1i("GlowTexture", 2);
            glowShader.setUniform3f("glowColor", redChannel(argbColor), greenChannel(argbColor), blueChannel(argbColor));
            glowShader.setUniform1f("intensity", HandShaders.glowIntensity());
            Shader shader = glowShader;
            String mode = HandShaders.glowMode();

            shader.setUniform1i("mode", switch (mode) {
               case "Item Colors" -> 1;
               case "Chroma" -> 2;
               default -> 0;
            });
            glowShader.setUniform1f("time", time());
            glowShader.setUniform1f("pulse", HandShaders.glowPulseEnabled() ? 1.0F : 0.0F);
            ShaderHelper.drawFullScreenQuad();
            glowShader.unbind();
         }
      }
   }

   private static void plainBlur(RenderTarget mainRenderTarget, int width, int height, float resolutionScale) {
      boolean blurHandItself = HandShaders.blurTargetsHandItself();
      if (!blurHandItself) {
         if (!backgroundCaptureValid) {
            return;
         }

         int downsampleDivisor = backgroundCaptureDivisor;
         HandFxTarget backgroundTarget = downsampleDivisor == 2 ? halfResolutionTarget : quarterResolutionTarget;
         HandFxTarget blurScratch = downsampleDivisor == 2 ? halfResolutionScratch : quarterResolutionScratch;
         if (backgroundTarget.framebufferId == 0 || !ensure(blurScratch, backgroundTarget.width, backgroundTarget.height)) {
            return;
         }

         float blurSigma = HandShaders.blurRadius() * resolutionScale / downsampleDivisor;
         if (blurSigma > 0.3F) {
            blur(backgroundTarget, blurScratch, blurSigma);
         }

         if (!RawFramebufferUtil.bindDirect(mainRenderTarget)) {
            return;
         }

         bind(2, backgroundTarget.textureId, linearSampler);
      } else if (!RawFramebufferUtil.bindDirect(mainRenderTarget)) {
         return;
      }

      plainBlurShader.bind();
      plainBlurShader.setUniform1i("ColorTexture", 0);
      plainBlurShader.setUniform1i("DepthTexture", 1);
      plainBlurShader.setUniform1i("Background", 2);
      plainBlurShader.setUniform1i("selfBlur", blurHandItself ? 1 : 0);
      plainBlurShader.setUniform2f("texel", 1.0F / width, 1.0F / height);
      plainBlurShader.setUniform1f("radius", HandShaders.blurRadius() * resolutionScale);
      ShaderHelper.drawFullScreenQuad();
      plainBlurShader.unbind();
   }

   private static void glass(RenderTarget mainRenderTarget, int width, int height, float resolutionScale) {
      if (backgroundCaptureValid) {
         int downsampleDivisor = backgroundCaptureDivisor;
         HandFxTarget backgroundTarget = downsampleDivisor == 2 ? halfResolutionTarget : quarterResolutionTarget;
         HandFxTarget blurScratch = downsampleDivisor == 2 ? halfResolutionScratch : quarterResolutionScratch;
         if (backgroundTarget.framebufferId != 0 && ensure(blurScratch, backgroundTarget.width, backgroundTarget.height)) {
            float blurSigma = HandShaders.blurRadius() * resolutionScale / downsampleDivisor;
            if (blurSigma > 0.3F) {
               blur(backgroundTarget, blurScratch, blurSigma);
            }

            if (RawFramebufferUtil.bindDirect(mainRenderTarget)) {
               bind(2, backgroundTarget.textureId, linearSampler);
               int argbTint = HandShaders.glassTint();
               glassShader.bind();
               glassShader.setUniform1i("ColorTexture", 0);
               glassShader.setUniform1i("DepthTexture", 1);
               glassShader.setUniform1i("Background", 2);
               glassShader.setUniform2f("texel", 1.0F / width, 1.0F / height);
               glassShader.setUniform1f("pxScale", resolutionScale);
               glassShader.setUniform3f("tint", redChannel(argbTint), greenChannel(argbTint), blueChannel(argbTint));
               glassShader.setUniform1f("tintAmount", HandShaders.glassTintAmount());
               glassShader.setUniform1f("refraction", HandShaders.refraction());
               glassShader.setUniform1f("detail", HandShaders.detail());
               glassShader.setUniform1f("rim", HandShaders.rimLight());
               ShaderHelper.drawFullScreenQuad();
               glassShader.unbind();
            }
         }
      }
   }

   private static void hologram(RenderTarget mainRenderTarget, int width, int height, float resolutionScale) {
      float haloStrength = HandShaders.haloStrength();
      if (haloStrength > 0.01F) {
         if (!ensure(quarterResolutionTarget, width / 4, height / 4) || !ensure(quarterResolutionScratch, width / 4, height / 4)) {
            return;
         }

         mask(quarterResolutionTarget, width, height, 4);
         blur(quarterResolutionTarget, quarterResolutionScratch, Math.max(0.5F, 9.0F * resolutionScale / 4.0F));
      }

      boolean hasBackground = backgroundCaptureValid && backgroundCaptureDivisor == 2 && halfResolutionTarget.framebufferId != 0;
      if (RawFramebufferUtil.bindDirect(mainRenderTarget)) {
         bind(2, hasBackground ? halfResolutionTarget.textureId : 0, linearSampler);
         bind(3, haloStrength > 0.01F ? quarterResolutionTarget.textureId : 0, linearSampler);
         int argbColor = HandShaders.hologramColor();
         hologramShader.bind();
         hologramShader.setUniform1i("ColorTexture", 0);
         hologramShader.setUniform1i("DepthTexture", 1);
         hologramShader.setUniform1i("Background", 2);
         hologramShader.setUniform1i("HaloTexture", 3);
         hologramShader.setUniform2f("texel", 1.0F / width, 1.0F / height);
         hologramShader.setUniform1f("pxScale", resolutionScale);
         hologramShader.setUniform3f("holoColor", redChannel(argbColor), greenChannel(argbColor), blueChannel(argbColor));
         hologramShader.setUniform1f("opacity", HandShaders.hologramOpacity());
         hologramShader.setUniform1f("scanlines", HandShaders.scanlinesEnabled() ? 1.0F : 0.0F);
         hologramShader.setUniform1f("glitch", HandShaders.glitchEnabled() ? 1.0F : 0.0F);
         hologramShader.setUniform1f("halo", haloStrength);
         hologramShader.setUniform1f("hasBackground", hasBackground ? 1.0F : 0.0F);
         hologramShader.setUniform1f("time", time());
         ShaderHelper.drawFullScreenQuad();
         hologramShader.unbind();
      }
   }

   private static void wisp(RenderTarget mainRenderTarget, int width, int height) {
      int quarterWidth = Math.max(1, width / 4);
      int quarterHeight = Math.max(1, height / 4);
      boolean historySizeChanged = currentWispHistory.width != quarterWidth || currentWispHistory.height != quarterHeight;
      if (ensure(quarterResolutionTarget, quarterWidth, quarterHeight) && ensure(currentWispHistory, quarterWidth, quarterHeight) && ensure(nextWispHistory, quarterWidth, quarterHeight)) {
         long currentNanos = System.nanoTime();
         float deltaSeconds = lastWispUpdateNanos == 0L ? 0.016666668F : (float)(currentNanos - lastWispUpdateNanos) / 1.0E9F;
         boolean resetHistory = lastWispUpdateNanos == 0L || deltaSeconds > 0.5F || historySizeChanged;
         lastWispUpdateNanos = currentNanos;
         deltaSeconds = Math.max(0.001F, Math.min(deltaSeconds, 0.05F));
         if (resetHistory) {
            clear(currentWispHistory);
            clear(nextWispHistory);
            windVelocityY = 0.0F;
            windVelocityX = 0.0F;
            windY = 0.0F;
            windX = 0.0F;
            havePreviousLook = false;
         }

         updateWind(deltaSeconds, (float)width / height);
         mask(quarterResolutionTarget, width, height, 4);
         float trailLength = HandShaders.trailLength();
         float historyDecay = (float)Math.exp(-deltaSeconds / Math.max(0.03F, trailLength / 3.0F));
         target(nextWispHistory);
         bind(2, currentWispHistory.textureId, linearSampler);
         bind(3, quarterResolutionTarget.textureId, linearSampler);
         wispAdvectionShader.bind();
         wispAdvectionShader.setUniform1i("History", 2);
         wispAdvectionShader.setUniform1i("Mask", 3);
         wispAdvectionShader.setUniform2f("wind", windX, windY);
         wispAdvectionShader.setUniform1f("dt", deltaSeconds);
         wispAdvectionShader.setUniform1f("decay", historyDecay);
         wispAdvectionShader.setUniform1f("turbulence", HandShaders.turbulence());
         wispAdvectionShader.setUniform1f("time", time());
         wispAdvectionShader.setUniform1f("aspect", (float)width / height);
         wispAdvectionShader.setUniform1f("rise", 0.05F * HandShaders.turbulence());
         wispAdvectionShader.setUniform2f("texel", 1.0F / quarterWidth, 1.0F / quarterHeight);
         wispAdvectionShader.setUniform1f("spread", Math.min(3.0F, 2.0F * (float)Math.sqrt(deltaSeconds * 60.0F)));
         ShaderHelper.drawFullScreenQuad();
         wispAdvectionShader.unbind();
         int textureId = currentWispHistory.textureId;
         currentWispHistory.textureId = nextWispHistory.textureId;
         nextWispHistory.textureId = textureId;
         int framebufferId = currentWispHistory.framebufferId;
         currentWispHistory.framebufferId = nextWispHistory.framebufferId;
         nextWispHistory.framebufferId = framebufferId;
         if (RawFramebufferUtil.bindDirect(mainRenderTarget)) {
            bind(2, currentWispHistory.textureId, linearSampler);
            int argbColor = HandShaders.wispColor();
            wispShader.bind();
            wispShader.setUniform1i("ColorTexture", 0);
            wispShader.setUniform1i("DepthTexture", 1);
            wispShader.setUniform1i("WispTexture", 2);
            wispShader.setUniform3f("wispColor", redChannel(argbColor), greenChannel(argbColor), blueChannel(argbColor));
            wispShader.setUniform1f("intensity", HandShaders.wispIntensity());
            Shader shader = wispShader;
            String mode = HandShaders.wispMode();

            shader.setUniform1i("mode", switch (mode) {
               case "Item Colors" -> 1;
               case "Chroma" -> 2;
               default -> 0;
            });
            wispShader.setUniform1f("time", time());
            wispShader.setUniform2f("texel", 1.0F / quarterWidth, 1.0F / quarterHeight);
            wispShader.setUniform1f("aspect", (float)width / height);
            ShaderHelper.drawFullScreenQuad();
            wispShader.unbind();
         }
      }
   }

   private static void updateWind(float deltaSeconds, float aspectRatio) {
      Minecraft minecraft = Minecraft.getInstance();
      float targetWindX = 0.0F;
      float targetWindY = 0.0F;
      if (minecraft.player != null) {
         float playerYaw = minecraft.player.getYRot();
         float playerPitch = minecraft.player.getXRot();
         if (havePreviousLook) {
            float yawRate = Mth.wrapDegrees(playerYaw - previousYaw) / deltaSeconds;
            float pitchRate = (playerPitch - previousPitch) / deltaSeconds;
            float lookSensitivity = 1.428F;
            targetWindX -= (float)Math.toRadians(yawRate) * lookSensitivity * 0.5F / aspectRatio;
            targetWindY += (float)Math.toRadians(pitchRate) * lookSensitivity * 0.5F;
         }

         previousYaw = playerYaw;
         previousPitch = playerPitch;
         havePreviousLook = true;
         Vec3 movement = minecraft.player.getDeltaMovement();
         double yawRadians = Math.toRadians(playerYaw);
         double forwardSpeed = -Math.cos(yawRadians) * movement.x + -Math.sin(yawRadians) * movement.z;
         targetWindX -= (float)forwardSpeed * 20.0F * 0.1F;
         targetWindY -= (float)movement.y * 20.0F * 0.06F;
      }

      float inertiaScale = 0.7F * HandShaders.inertia();
      targetWindX *= inertiaScale;
      targetWindY *= inertiaScale;
      float windMagnitude = (float)Math.hypot(targetWindX, targetWindY);
      if (windMagnitude > 1.6F) {
         targetWindX *= 1.6F / windMagnitude;
         targetWindY *= 1.6F / windMagnitude;
      }

      float springStrength = 55.0F;
      float drag = 6.5F;
      int simulationSteps = Math.max(1, (int)Math.ceil(deltaSeconds * 240.0F));
      float stepSeconds = deltaSeconds / simulationSteps;

      for (int step = 0; step < simulationSteps; step++) {
         windVelocityX = windVelocityX + ((targetWindX - windX) * springStrength - windVelocityX * drag) * stepSeconds;
         windVelocityY = windVelocityY + ((targetWindY - windY) * springStrength - windVelocityY * drag) * stepSeconds;
         windX = windX + windVelocityX * stepSeconds;
         windY = windY + windVelocityY * stepSeconds;
      }
   }

   private static void clear(HandFxTarget target) {
      target(target);
      GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      GL11.glClear(16384);
   }

   private static void mask(HandFxTarget target, int sourceWidth, int sourceHeight, int downsampleDivisor) {
      target(target);
      maskShader.bind();
      maskShader.setUniform1i("ColorTexture", 0);
      maskShader.setUniform1i("DepthTexture", 1);
      maskShader.setUniform2f("srcTexel", 1.0F / sourceWidth, 1.0F / sourceHeight);
      maskShader.setUniform1f("spread", downsampleDivisor == 2 ? 0.5F : 1.0F);
      ShaderHelper.drawFullScreenQuad();
      maskShader.unbind();
   }

   private static void blur(HandFxTarget input, HandFxTarget scratch, float sigma) {
      sigma = Math.min(sigma, 16.0F);
      blurShader.bind();
      blurShader.setUniform1i("Source", 2);
      blurShader.setUniform1f("sigma", sigma);
      target(scratch);
      bind(2, input.textureId, linearSampler);
      blurShader.setUniform2f("direction", 1.0F / input.width, 0.0F);
      ShaderHelper.drawFullScreenQuad();
      target(input);
      bind(2, scratch.textureId, linearSampler);
      blurShader.setUniform2f("direction", 0.0F, 1.0F / scratch.height);
      ShaderHelper.drawFullScreenQuad();
      blurShader.unbind();
   }

   private static void target(HandFxTarget target) {
      GL30.glBindFramebuffer(36160, target.framebufferId);
      GL11.glDrawBuffer(36064);
      GlStateManager._viewport(0, 0, target.width, target.height);
   }

   private static void bind(int textureUnit, int textureId, int samplerId) {
      GlStateManager._activeTexture(33984 + textureUnit);
      GlStateManager._bindTexture(textureId);
      GL33.glBindSampler(textureUnit, samplerId);
      GlStateManager._activeTexture(33984);
   }

   private static boolean ensure(HandFxTarget target, int width, int height) {
      width = Math.max(1, width);
      height = Math.max(1, height);
      if (target.framebufferId != 0 && target.width == width && target.height == height) {
         return true;
      } else {
         if (target.textureId == 0) {
            target.textureId = GL11.glGenTextures();
         }

         GlStateManager._activeTexture(33984);
         int previousTextureBinding = GL11.glGetInteger(32873);
         GlStateManager._bindTexture(target.textureId);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glTexParameteri(3553, 33085, 0);
         int previousPixelUnpackBuffer = GL11.glGetInteger(35055);
         GL15.glBindBuffer(35052, 0);
         GL11.glTexImage2D(3553, 0, 34842, width, height, 0, 6408, 5126, (FloatBuffer)null);
         GL15.glBindBuffer(35052, previousPixelUnpackBuffer);
         GlStateManager._bindTexture(previousTextureBinding);
         if (target.framebufferId == 0) {
            target.framebufferId = GL30.glGenFramebuffers();
         }

         int previousFramebuffer = GL11.glGetInteger(36006);
         GL30.glBindFramebuffer(36160, target.framebufferId);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, target.textureId, 0);
         boolean framebufferComplete = GL30.glCheckFramebufferStatus(36160) == 36053;
         GL30.glBindFramebuffer(36160, previousFramebuffer);
         target.width = framebufferComplete ? width : 0;
         target.height = framebufferComplete ? height : 0;
         return framebufferComplete;
      }
   }

   private static float time() {
      return (float)((System.nanoTime() - START_NANOS) / 1.0E9 % 3600.0);
   }

   private static float redChannel(int argbColor) {
      return (argbColor >> 16 & 0xFF) / 255.0F;
   }

   private static float greenChannel(int argbColor) {
      return (argbColor >> 8 & 0xFF) / 255.0F;
   }

   private static float blueChannel(int argbColor) {
      return (argbColor & 0xFF) / 255.0F;
   }
}
