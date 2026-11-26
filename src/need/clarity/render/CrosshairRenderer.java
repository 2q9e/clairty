package need.clarity.render;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import need.clarity.api.Hooks;
import need.clarity.modules.visual.CustomCrosshair;
import need.clarity.util.ThemeColors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.HitResult.Type;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public final class CrosshairRenderer {
   private static final Identifier TEXTURE_ID = Identifier.fromNamespaceAndPath("clarity", "crosshair_overlay");
   private static int shaderProgram = 0;
   private static int vertexArrayObject = 0;
   private static int vertexBufferObject = 0;
   private static int framebufferTexture = 0;
   private static int framebufferObject = 0;
   private static int framebufferSize = 0;
   private static boolean initializationFailed = false;
   private static final Map<String, Integer> uniformLocations = new HashMap<>();
   private static float spreadAmount = 0.0F;
   private static float targetHighlightProgress = 0.0F;
   private static float spinAngleDegrees = 0.0F;
   private static long lastRenderNanos = 0L;
   private static final long animationStartNanos = System.nanoTime();

   private CrosshairRenderer() {
   }

   public static boolean render(GuiGraphics graphics) {
      CustomCrosshair settings = CustomCrosshair.instance;
      if (settings != null && settings.isEnabled() && !initializationFailed) {
         try {
            return drawCrosshair(graphics, settings);
         } catch (Throwable ignored) {
            initializationFailed = true;
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean drawCrosshair(GuiGraphics graphics, CustomCrosshair settings) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      if (player == null) {
         return true;
      } else if (!minecraft.options.getCameraType().isFirstPerson() || player.isSpectator()) {
         return true;
      }

      long currentTimeNanos = System.nanoTime();
      float deltaSeconds = lastRenderNanos == 0L
         ? 0.016F
         : Math.min(0.1F, (float)(currentTimeNanos - lastRenderNanos) / 1.0E9F);
      lastRenderNanos = currentTimeNanos;
      int windowWidth = minecraft.getWindow().getWidth();
      int windowHeight = minecraft.getWindow().getHeight();
      double guiScale = minecraft.getWindow().getGuiScale();
      float renderScale = Math.max(0.75F, windowHeight / 1080.0F);
      float desiredSpread = 0.0F;
      if (settings.dynamicSpreadEnabled()) {
         double horizontalSpeed = Math.hypot(player.getDeltaMovement().x, player.getDeltaMovement().z) * 20.0;
         desiredSpread = (float)Math.min(4.0, horizontalSpeed * 0.45) + (player.onGround() ? 0.0F : 2.5F);
      }

      spreadAmount += (desiredSpread - spreadAmount) * Math.min(1.0F, deltaSeconds * 12.0F);
      boolean aimingAtEntity = minecraft.hitResult != null && minecraft.hitResult.getType() == Type.ENTITY;
      float targetHighlightTarget = settings.targetHighlightEnabled() && aimingAtEntity ? 1.0F : 0.0F;
      targetHighlightProgress += (targetHighlightTarget - targetHighlightProgress) * Math.min(1.0F, deltaSeconds * 14.0F);
      spinAngleDegrees = (spinAngleDegrees + settings.spinSpeed() * 90.0F * deltaSeconds) % 360.0F;
      float cooldownProgress = settings.cooldownRingEnabled() ? player.getAttackStrengthScale(0.0F) : 1.0F;
      float hitAgeSeconds = settings.hitAgeSeconds(currentTimeNanos);
      float killAgeSeconds = settings.killAgeSeconds(currentTimeNanos);
      float crosshairBounds = (settings.gap() + settings.size() + 22.0F + settings.glow() * 8.0F + 4.0F) * renderScale;
      int crosshairSize = (int)Math.ceil(2.0F * crosshairBounds / guiScale);
      int textureSize = (int)Math.round(crosshairSize * guiScale);
      if (!ensureFramebufferTexture(textureSize)) {
         return false;
      }

      try (RawGlStateCapture ignored = RawGlStateCapture.capture()) {
         GL30.glBindFramebuffer(36160, framebufferObject);
         GL11.glDrawBuffer(36064);
         GlStateManager._viewport(0, 0, textureSize, textureSize);
         GlStateManager._disableScissorTest();
         GlStateManager._disableDepthTest();
         GlStateManager._disableBlend();
         GlStateManager._disableCull();
         GL11.glColorMask(true, true, true, true);
         GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
         GL11.glClear(16384);
         GL20.glUseProgram(shaderProgram);

         int guiWidth = minecraft.getWindow().getGuiScaledWidth();
         int guiHeight = minecraft.getWindow().getGuiScaledHeight();
         int drawX = (guiWidth - crosshairSize) / 2;
         int drawY = (guiHeight - crosshairSize) / 2;
         float framebufferOffsetX = (float)(windowWidth / 2.0 - (drawX * guiScale + textureSize / 2.0));
         float framebufferOffsetY = (float)(-(windowHeight / 2.0 - (drawY * guiScale + textureSize / 2.0)));
         uploadVec2Uniform("uRes", textureSize, textureSize);
         uploadVec2Uniform("uOffset", framebufferOffsetX, framebufferOffsetY);
         uploadFloatUniform("uK", renderScale);
         uploadIntUniform("uStyle", styleIndex(settings.style()));
         uploadFloatUniform("uLen", settings.size());
         uploadFloatUniform("uGap", settings.gap());
         uploadFloatUniform("uThick", settings.thickness());
         uploadFloatUniform("uDot", settings.dotSize());
         uploadFloatUniform("uRot", settings.rotation() + spinAngleDegrees);
         uploadFloatUniform("uOutline", settings.outlineEnabled() ? settings.outlineThickness() : 0.0F);
         uploadFloatUniform("uGlow", settings.glow());
         uploadFloatUniform("uTime", (float)((currentTimeNanos - animationStartNanos) / 1.0E9 % 3600.0));
         uploadFloatUniform("uSpread", spreadAmount);
         uploadIntUniform("uColorMode", switch (settings.colorMode()) {
            case "Gradient" -> 1;
            case "Chroma" -> 2;
            default -> 0;
         });
         uploadColorUniform("uCol1", ThemeColors.resolveArgb(settings.primaryColor(), -1, false));
         uploadColorUniform("uCol2", ThemeColors.resolveArgb(settings.secondaryColor(), -8745729, true));
         GL20.glUniform3f(uniformLocation("uOutCol"), 0.02F, 0.02F, 0.03F);
         uploadHexColorUniform("uHitCol", settings.hitColor());
         uploadHexColorUniform("uTargetCol", settings.targetColor());
         if (ThemeColors.isThemeValue(settings.hitColor())) {
            uploadColorUniform("uHitCol", ThemeColors.resolveArgb(settings.hitColor(), -50373, false));
         }
         if (ThemeColors.isThemeValue(settings.targetColor())) {
            uploadColorUniform("uTargetCol", ThemeColors.resolveArgb(settings.targetColor(), -44976, true));
         }

         uploadFloatUniform("uTarget", targetHighlightProgress);
         uploadFloatUniform("uHitAge", hitAgeSeconds);
         uploadFloatUniform("uKillAge", killAgeSeconds);
         uploadIntUniform("uHitmarker", settings.hitmarkerEnabled() ? 1 : 0);
         uploadIntUniform("uExpand", settings.expandOnHit() ? 1 : 0);
         uploadIntUniform("uFlash", settings.hitFlashEnabled() ? 1 : 0);
         uploadIntUniform("uShock", settings.shockwaveEnabled() ? 1 : 0);
         uploadFloatUniform("uCooldown", cooldownProgress);
         GL30.glBindVertexArray(vertexArrayObject);
         GL11.glDrawArrays(4, 0, 3);
         GL30.glBindVertexArray(0);
         graphics.blit(
            RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
            TEXTURE_ID,
            drawX,
            drawY,
            0.0F,
            textureSize,
            crosshairSize,
            crosshairSize,
            textureSize,
            -textureSize,
            textureSize,
            textureSize
         );
      }

      return true;
   }

   private static int styleIndex(String style) {
      return switch (style) {
         case "Dot" -> 1;
         case "Circle" -> 2;
         case "Cross + Dot" -> 3;
         case "Segments" -> 4;
         case "Chevron" -> 5;
         case "Diamond" -> 6;
         case "Brackets" -> 7;
         default -> 0;
      };
   }

   private static int uniformLocation(String uniformName) {
      return uniformLocations.computeIfAbsent(uniformName, name -> GL20.glGetUniformLocation(shaderProgram, name));
   }

   private static void uploadFloatUniform(String uniformName, float value) {
      GL20.glUniform1f(uniformLocation(uniformName), value);
   }

   private static void uploadIntUniform(String uniformName, int value) {
      GL20.glUniform1i(uniformLocation(uniformName), value);
   }

   private static void uploadVec2Uniform(String uniformName, float x, float y) {
      GL20.glUniform2f(uniformLocation(uniformName), x, y);
   }

   private static void uploadColorUniform(String uniformName, int argbColor) {
      GL20.glUniform3f(
         uniformLocation(uniformName),
         (argbColor >> 16 & 0xFF) / 255.0F,
         (argbColor >> 8 & 0xFF) / 255.0F,
         (argbColor & 0xFF) / 255.0F
      );
   }

   private static void uploadHexColorUniform(String uniformName, String colorValue) {
      int rgb = 0xFFFFFF;

      try {
         String hex = colorValue.startsWith("#") ? colorValue.substring(1) : colorValue;
         rgb = (int)Long.parseLong(hex.length() > 6 ? hex.substring(hex.length() - 6) : hex, 16);
      } catch (Throwable ignored) {
      }

      GL20.glUniform3f(
         uniformLocation(uniformName),
         (rgb >> 16 & 0xFF) / 255.0F,
         (rgb >> 8 & 0xFF) / 255.0F,
         (rgb & 0xFF) / 255.0F
      );
   }

   private static boolean ensureFramebufferTexture(int requiredTextureSize) {
      if (shaderProgram == 0 && !buildShaderProgram()) {
         return false;
      } else if (framebufferTexture != 0 && framebufferSize == requiredTextureSize) {
         return true;
      }

      if (framebufferTexture == 0) {
         framebufferTexture = GL11.glGenTextures();
      }

      GlStateManager._activeTexture(33984);
      int previousTextureBinding = GL11.glGetInteger(32873);
      GlStateManager._bindTexture(framebufferTexture);
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexParameteri(3553, 33085, 0);
      int previousPixelUnpackBuffer = GL11.glGetInteger(35055);
      GL15.glBindBuffer(35052, 0);
      GL11.glTexImage2D(3553, 0, 32856, requiredTextureSize, requiredTextureSize, 0, 6408, 5121, (ByteBuffer)null);
      GL15.glBindBuffer(35052, previousPixelUnpackBuffer);
      GlStateManager._bindTexture(previousTextureBinding);

      if (framebufferObject == 0) {
         framebufferObject = GL30.glGenFramebuffers();
      }

      int previousFramebuffer = GL11.glGetInteger(36006);
      GL30.glBindFramebuffer(36160, framebufferObject);
      GL30.glFramebufferTexture2D(36160, 36064, 3553, framebufferTexture, 0);
      boolean framebufferComplete = GL30.glCheckFramebufferStatus(36160) == 36053;
      GL30.glBindFramebuffer(36160, previousFramebuffer);
      if (!framebufferComplete) {
         return false;
      }

      framebufferSize = requiredTextureSize;
      CrosshairRenderer.BridgeGlTexture texture = new CrosshairRenderer.BridgeGlTexture(framebufferTexture, requiredTextureSize);
      GpuTextureView textureView = RenderSystem.getDevice().createTextureView(texture);
      GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
      Minecraft.getInstance().getTextureManager().register(TEXTURE_ID, new CrosshairRenderer.BridgeTexture(texture, textureView, sampler));
      return true;
   }

   private static boolean buildShaderProgram() {
      try {
         int vertexShader = compileShader(35633, readShaderSource("crosshair.vsh"));
         int fragmentShader = compileShader(35632, readShaderSource("crosshair.fsh"));
         int programId = GL20.glCreateProgram();
         GL20.glAttachShader(programId, vertexShader);
         GL20.glAttachShader(programId, fragmentShader);
         GL20.glBindAttribLocation(programId, 0, "Position");
         GL20.glLinkProgram(programId);
         GL20.glDetachShader(programId, vertexShader);
         GL20.glDetachShader(programId, fragmentShader);
         GL20.glDeleteShader(vertexShader);
         GL20.glDeleteShader(fragmentShader);
         if (GL20.glGetProgrami(programId, 35714) == 0) {
            GL20.glDeleteProgram(programId);
            initializationFailed = true;
            return false;
         }

         shaderProgram = programId;
         vertexArrayObject = GL30.glGenVertexArrays();
         vertexBufferObject = GL15.glGenBuffers();
         int previousVertexArray = GL11.glGetInteger(34229);
         int previousArrayBuffer = GL11.glGetInteger(34964);
         GL30.glBindVertexArray(vertexArrayObject);
         GL15.glBindBuffer(34962, vertexBufferObject);
         GL15.glBufferData(34962, new float[] {-1.0F, -1.0F, 0.0F, 3.0F, -1.0F, 0.0F, -1.0F, 3.0F, 0.0F}, 35044);
         GL20.glEnableVertexAttribArray(0);
         GL20.glVertexAttribPointer(0, 3, 5126, false, 12, 0L);
         GL30.glBindVertexArray(previousVertexArray);
         GL15.glBindBuffer(34962, previousArrayBuffer);
         return true;
      } catch (Throwable ignored) {
         initializationFailed = true;
         return false;
      }
   }

   private static int compileShader(int shaderType, String source) {
      int shader = GL20.glCreateShader(shaderType);
      GL20.glShaderSource(shader, source);
      GL20.glCompileShader(shader);
      if (GL20.glGetShaderi(shader, 35713) == 0) {
         String compileLog = GL20.glGetShaderInfoLog(shader);
         GL20.glDeleteShader(shader);
         throw new RuntimeException(compileLog);
      }
      return shader;
   }

   private static String readShaderSource(String resourceName) throws IOException {
      try (InputStream input = CrosshairRenderer.class.getResourceAsStream("/assets/clarity/shaders/crosshair/" + resourceName)) {
         if (input == null) {
            throw new IOException("missing " + resourceName);
         }
         return new String(input.readAllBytes(), StandardCharsets.UTF_8);
      }
   }

   static {
      Hooks.bool1("Crosshair.render", graphics -> render((GuiGraphics)graphics));
   }

   static final class BridgeGlTexture extends GlTexture {
      BridgeGlTexture(int textureId, int textureSize) {
         super(12, "clarity-crosshair", TextureFormat.RGBA8, textureSize, textureSize, 1, 1, textureId);
      }

      public void close() {
      }
   }

   static final class BridgeTexture extends AbstractTexture {
      BridgeTexture(GpuTexture texture, GpuTextureView textureView, GpuSampler sampler) {
         this.texture = texture;
         this.textureView = textureView;
         this.sampler = sampler;
      }

      public void close() {
      }
   }
}
