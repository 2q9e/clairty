package need.clarity.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.List;
import need.clarity.modules.visual.PlayerESP;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ClarityRenderUtils$ESPEntry;
import net.minecraft.client.Minecraft;

public final class PlayerESPRenderer {
   private static Shader espOutlineShader;
   private static boolean initialized = false;
   private static boolean initFailed = false;

   private PlayerESPRenderer() {
   }

   public static boolean isInitialized() {
      return initialized;
   }

   public static void initIfNeeded() {
      if (!initialized && !initFailed) {
         try {
            String shaderCategory = "hand";
            String shaderName = "esp_outline";
            Shader shader = new Shader(shaderCategory, shaderName);
            espOutlineShader = shader;
            initialized = true;
         } catch (Exception shaderInitializationFailure) {
            initFailed = true;
         }
      }
   }

   public static void render(PoseStack poseStack, List<ClarityRenderUtils$ESPEntry> entries, float partialTick) {
      if (!entries.isEmpty()) {
         boolean throughWalls = PlayerESP.throughWalls();
         boolean cornerStyle = "Corners".equals(PlayerESP.boxStyle());
         boolean drawFill;
         if (!"3D".equals(PlayerESP.mode()) && !PlayerESP.fillEnabled()) {
            drawFill = false;
         } else {
            drawFill = true;
         }

         boolean drawOutline = PlayerESP.outlineEnabled();
         int fillColorArgb = PlayerESP.fillColorArgb();
         int fillAlpha = Math.round(clamp01(PlayerESP.fillOpacity()) * 255.0F) << 24;
         int fillRgb = fillColorArgb & 16777215;
         int fillColorWithOpacity = fillAlpha | fillRgb;
         float outlineThickness = PlayerESP.outlineThickness();
         ClarityRenderUtils.drawEspBoxes(poseStack, entries, drawFill, fillColorWithOpacity, drawOutline, throughWalls, cornerStyle, outlineThickness);
      }
   }

   private static void renderScreenOutline(PoseStack poseStack, List<ClarityRenderUtils$ESPEntry> entries, boolean fill) {
      boolean outlineEnabled = PlayerESP.outlineEnabled();
      boolean fillEnabled = PlayerESP.fillEnabled();
      if (!outlineEnabled && !fillEnabled) {
         return;
      }

      if (!initialized) {
         if (initFailed) {
            return;
         }

         initIfNeeded();
         if (!initialized) {
            return;
         }
      }

      if (!PlayerESPMaskCapture.ensureFramebuffers()) {
         return;
      }

      try (RawGlStateCapture ignored = RawGlStateCapture.capture()) {
         PlayerESPMaskCapture.clearMask();
         PlayerESPMaskCapture.beginMaskOverride(fill);
         try {
            ClarityRenderUtils.drawEspMask(poseStack, entries, fill);
         } finally {
            PlayerESPMaskCapture.endMaskOverride();
         }
         renderOutline();
      } catch (Exception ignored) {
      }
   }

   private static void renderOutline() {
      RenderTarget mainRenderTarget = Minecraft.getInstance().getMainRenderTarget();
      TextureTarget maskFramebuffer = PlayerESPMaskCapture.getMaskFbo();
      if (mainRenderTarget != null && maskFramebuffer != null && espOutlineShader != null) {
         if (RawFramebufferUtil.bindDirect(mainRenderTarget)) {
            GLCompat.enableBlend();
            GLCompat.defaultBlendFunc();
            GLCompat.disableDepthTest();
            GLCompat.activeTexture(33984);
            GLCompat.bindTexture(maskFramebuffer.getColorTexture());
            int fillColorArgb = PlayerESP.fillColorArgb();
            espOutlineShader.bind();
            espOutlineShader.setUniform1i("PlayerMask", 0);
            espOutlineShader.setUniform1f("outlineThickness", PlayerESP.outlineThickness());
            espOutlineShader.setUniformBool("outlineEnabled", PlayerESP.outlineEnabled());
            espOutlineShader.setUniformBool("fillEnabled", PlayerESP.fillEnabled());
            espOutlineShader.setUniform3f("fillColor", red(fillColorArgb), green(fillColorArgb), blue(fillColorArgb));
            espOutlineShader.setUniform1f("fillOpacity", PlayerESP.fillOpacity());
            drawFullScreenQuad();
            espOutlineShader.unbind();
         }
      }
   }

   private static float clamp01(float value) {
      float clampedValue;
      if (value < 0.0F) {
         clampedValue = 0.0F;
      } else if (value > 1.0F) {
         clampedValue = 1.0F;
      } else {
         clampedValue = value;
      }

      return clampedValue;
   }

   private static float red(int argbColor) {
      return (argbColor >> 16 & 0xFF) / 255.0F;
   }

   private static float green(int argbColor) {
      return (argbColor >> 8 & 0xFF) / 255.0F;
   }

   private static float blue(int argbColor) {
      return (argbColor & 0xFF) / 255.0F;
   }

   private static void drawFullScreenQuad() {
      RenderSystem.assertOnRenderThread();
      BufferBuilder bufferBuilder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION);
      bufferBuilder.addVertex(-1.0F, -1.0F, 0.0F);
      bufferBuilder.addVertex(1.0F, -1.0F, 0.0F);
      bufferBuilder.addVertex(1.0F, 1.0F, 0.0F);
      bufferBuilder.addVertex(-1.0F, 1.0F, 0.0F);
      RawShaderDrawUtil.draw(bufferBuilder.buildOrThrow());
   }
}
