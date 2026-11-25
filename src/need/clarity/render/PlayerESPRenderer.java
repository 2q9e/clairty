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
            String var1 = "hand";
            String var2 = "esp_outline";
            Shader var5 = new Shader(var1, var2);
            espOutlineShader = var5;
            initialized = true;
         } catch (Exception var6) {
            initFailed = true;
         }
      }
   }

   public static void render(PoseStack var0, List<ClarityRenderUtils$ESPEntry> var1, float var2) {
      if (!var1.isEmpty()) {
         boolean var11 = PlayerESP.throughWalls();
         boolean var12 = "Corners".equals(PlayerESP.boxStyle());
         boolean var35;
         if (!"3D".equals(PlayerESP.mode()) && !PlayerESP.fillEnabled()) {
            var35 = false;
         } else {
            var35 = true;
         }

         boolean var14 = PlayerESP.outlineEnabled();
         int var10001 = PlayerESP.fillColorArgb();
         int var32 = Math.round(clamp01(PlayerESP.fillOpacity()) * 255.0F) << 24;
         int var40 = var10001 & 16777215;
         int var17 = var32 | var40;
         float var10 = PlayerESP.outlineThickness();
         ClarityRenderUtils.drawEspBoxes(var0, var1, var35, var17, var14, var11, var12, var10);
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
      RenderTarget var6 = Minecraft.getInstance().getMainRenderTarget();
      TextureTarget var7 = PlayerESPMaskCapture.getMaskFbo();
      if (var6 != null && var7 != null && espOutlineShader != null) {
         if (RawFramebufferUtil.bindDirect(var6)) {
            GLCompat.enableBlend();
            GLCompat.defaultBlendFunc();
            GLCompat.disableDepthTest();
            GLCompat.activeTexture(33984);
            GLCompat.bindTexture(var7.getColorTexture());
            int var8 = PlayerESP.fillColorArgb();
            espOutlineShader.bind();
            espOutlineShader.setUniform1i("PlayerMask", 0);
            espOutlineShader.setUniform1f("outlineThickness", PlayerESP.outlineThickness());
            espOutlineShader.setUniformBool("outlineEnabled", PlayerESP.outlineEnabled());
            espOutlineShader.setUniformBool("fillEnabled", PlayerESP.fillEnabled());
            espOutlineShader.setUniform3f("fillColor", red(var8), green(var8), blue(var8));
            espOutlineShader.setUniform1f("fillOpacity", PlayerESP.fillOpacity());
            drawFullScreenQuad();
            espOutlineShader.unbind();
         }
      }
   }

   private static float clamp01(float var0) {
      float var6;
      if (var0 < 0.0F) {
         var6 = 0.0F;
      } else if (var0 > 1.0F) {
         var6 = 1.0F;
      } else {
         var6 = var0;
      }

      return var6;
   }

   private static float red(int var0) {
      return (var0 >> 16 & 0xFF) / 255.0F;
   }

   private static float green(int var0) {
      return (var0 >> 8 & 0xFF) / 255.0F;
   }

   private static float blue(int var0) {
      return (var0 & 0xFF) / 255.0F;
   }

   private static void drawFullScreenQuad() {
      RenderSystem.assertOnRenderThread();
      BufferBuilder var4 = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION);
      var4.addVertex(-1.0F, -1.0F, 0.0F);
      var4.addVertex(1.0F, -1.0F, 0.0F);
      var4.addVertex(1.0F, 1.0F, 0.0F);
      var4.addVertex(-1.0F, 1.0F, 0.0F);
      RawShaderDrawUtil.draw(var4.buildOrThrow());
   }
}
