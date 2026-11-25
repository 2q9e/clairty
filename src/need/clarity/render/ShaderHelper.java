package need.clarity.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.awt.Color;
import java.util.function.Consumer;
import need.clarity.api.Hooks;
import need.clarity.api.Modules;
import need.clarity.modules.visual.HandShaders;
import need.clarity.modules.visual.SkyShaders;
import need.clarity.render.handshader.HandFx;
import net.minecraft.client.Minecraft;
import org.joml.Vector3f;

public final class ShaderHelper {
   private static Shader chromaShader;
   private static Shader prismShader;
   private static Shader pixelShader;
   private static Shader galaxyShader;
   private static Shader neonShader;
   private static Shader invertShader;
   private static Shader edgeGlowShader;
   private static Shader outlineShader;
   private static Shader jfaInitShader;
   private static Shader jfaStepShader;
   private static Shader jfaCompositeShader;
   private static TextureTarget copyFbo;
   private static TextureTarget jfaFboA;
   private static TextureTarget jfaFboB;
   private static boolean initialized = false;

   private ShaderHelper() {
   }

   public static boolean isInitialized() {
      return initialized;
   }

   public static void initShadersIfNeeded() {
      if (!initialized) {
         try {
            chromaShader = new Shader("hand", "chroma");
            prismShader = new Shader("hand", "prism");
            pixelShader = new Shader("hand", "pixelate");
            galaxyShader = new Shader("hand", "galaxy");
            neonShader = new Shader("hand", "neon");
            invertShader = new Shader("hand", "invert");
            outlineShader = new Shader("hand", "outline");
            jfaInitShader = new Shader("hand", "jfa_init");
            jfaStepShader = new Shader("hand", "jfa_step");
            jfaCompositeShader = new Shader("hand", "jfa_composite");
            initialized = true;
         } catch (Exception var0) {
         }
      }
   }

   public static void checkFramebuffers() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0 != null && var0.getWindow() != null) {
         int var1 = var0.getWindow().getWidth();
         int var2 = var0.getWindow().getHeight();
         if (copyFbo != null && (copyFbo.width != var1 || copyFbo.height != var2)
            || jfaFboA != null && (jfaFboA.width != var1 || jfaFboA.height != var2)
            || jfaFboB != null && (jfaFboB.width != var1 || jfaFboB.height != var2)) {
            RawFramebufferUtil.invalidate();
         }

         if (copyFbo == null || copyFbo.width != var1 || copyFbo.height != var2) {
            if (copyFbo != null) {
               copyFbo.destroyBuffers();
            }

            copyFbo = new TextureTarget("clarity_hand_copy", var1, var2, true);
         }

         if (jfaFboA == null || jfaFboA.width != var1 || jfaFboA.height != var2) {
            if (jfaFboA != null) {
               jfaFboA.destroyBuffers();
            }

            jfaFboA = new TextureTarget("clarity_jfa_a", var1, var2, false);
         }

         if (jfaFboB == null || jfaFboB.width != var1 || jfaFboB.height != var2) {
            if (jfaFboB != null) {
               jfaFboB.destroyBuffers();
            }

            jfaFboB = new TextureTarget("clarity_jfa_b", var1, var2, false);
         }
      }
   }

   public static void render() {
      if (initialized) {
         try (RawGlStateCapture glStateCapture = RawGlStateCapture.capture()) {
            String shaderName = Modules.handShadersShader();
            switch (shaderName) {
               case "Chroma":
                  renderChroma();
                  break;
               case "Prism":
                  renderPrism();
                  break;
               case "Pixelate":
                  renderSimple(pixelShader, shader -> shader.setUniform1f("pixelSize", HandShaders.pixelSize()));
                  break;
               case "Galaxy":
                  renderSimple(galaxyShader, ShaderHelper::themeUniforms);
                  break;
               case "Neon":
                  renderSimple(neonShader, ShaderHelper::themeUniforms);
                  break;
               case "Invert":
                  renderInvert();
                  break;
               case "Outline":
                  renderOutline();
                  break;
               case "Glass":
               case "Glow":
               case "Hologram":
               case "Blur":
               case "Wisp":
                  renderFx(shaderName);
            }
         } catch (Exception ignored) {
         }
      }
   }

   public static void captureBackground() {
      HandFx.captureBackground();
   }

   private static void renderFx(String var0) {
      RenderTarget var2 = Minecraft.getInstance().getMainRenderTarget();
      if (var2 != null && copyFbo != null) {
         if (prepareShaderRender(var2, copyFbo)) {
            HandFx.render(var0, var2, copyFbo);
            cleanupShaderRender();
         }
      }
   }

   private static boolean prepareShaderRender(RenderTarget var0, TextureTarget var1) {
      RawFramebufferUtil.clear(var1);
      if (!RawFramebufferUtil.bindDirect(var1)) {
         return false;
      } else {
         GLCompat.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
         GLCompat.clear(16640);
         RawFramebufferUtil.copy(var0, var1, true);
         if (!RawFramebufferUtil.bindDirect(var0)) {
            return false;
         } else {
            GLCompat.enableBlend();
            GLCompat.defaultBlendFunc();
            GLCompat.disableDepthTest();
            return true;
         }
      }
   }

   private static void bindShaderTextures(TextureTarget var0) {
      GLCompat.activeTexture(33984);
      GLCompat.bindTexture(var0.getColorTexture());
      GLCompat.activeTexture(33985);
      GLCompat.bindTexture(var0.getDepthTexture());
   }

   private static void cleanupShaderRender() {
      GLCompat.activeTexture(33984);
      GLCompat.disableBlend();
      GLCompat.enableDepthTest();
      Minecraft var0 = Minecraft.getInstance();
      if (var0.getMainRenderTarget() != null) {
         RawFramebufferUtil.bindDirect(var0.getMainRenderTarget());
      }
   }

   private static Vector3f colorToVec(int var0) {
      Color var1 = new Color(var0, true);
      return new Vector3f(var1.getRed() / 255.0F, var1.getGreen() / 255.0F, var1.getBlue() / 255.0F);
   }

   private static void renderChroma() {
      RenderTarget var1 = Minecraft.getInstance().getMainRenderTarget();
      if (var1 != null && chromaShader != null && copyFbo != null) {
         if (prepareShaderRender(var1, copyFbo)) {
            bindShaderTextures(copyFbo);
            chromaShader.bind();
            chromaShader.setUniform1i("ColorTexture", 0);
            chromaShader.setUniform1i("DepthTexture", 1);
            chromaShader.setUniform1f("time", (float)System.nanoTime() / 1.0E9F);
            chromaShader.setUniform1f("chromaSpeed", Modules.handShadersChromaSpeed());
            chromaShader.setUniform1f("chromaSaturation", Modules.handShadersChromaSaturation());
            chromaShader.setUniform1f("chromaBrightness", Modules.handShadersChromaBrightness());
            drawFullScreenQuad();
            chromaShader.unbind();
            cleanupShaderRender();
         }
      }
   }

   private static void renderPrism() {
      RenderTarget var1 = Minecraft.getInstance().getMainRenderTarget();
      if (var1 != null && prismShader != null && copyFbo != null) {
         if (prepareShaderRender(var1, copyFbo)) {
            bindShaderTextures(copyFbo);
            float[][] var2 = SkyShaders.j();
            prismShader.bind();
            prismShader.setUniform1i("ColorTexture", 0);
            prismShader.setUniform1i("DepthTexture", 1);
            prismShader.setUniform1f("time", (float)(System.nanoTime() / 1.0E9 % 3600.0));
            prismShader.setUniform1f("aspect", (float)var1.width / Math.max(1, var1.height));
            prismShader.setUniform3f("uAccent", var2[0][0], var2[0][1], var2[0][2]);
            prismShader.setUniform3f("uAccent2", var2[1][0], var2[1][1], var2[1][2]);
            drawFullScreenQuad();
            prismShader.unbind();
            cleanupShaderRender();
         }
      }
   }

   private static void themeUniforms(Shader var0) {
      float[][] var1 = SkyShaders.j();
      var0.setUniform3f("uAccent", var1[0][0], var1[0][1], var1[0][2]);
      var0.setUniform3f("uAccent2", var1[1][0], var1[1][1], var1[1][2]);
   }

   private static void renderSimple(Shader var0, Consumer<Shader> var1) {
      RenderTarget var3 = Minecraft.getInstance().getMainRenderTarget();
      if (var3 != null && var0 != null && copyFbo != null) {
         if (prepareShaderRender(var3, copyFbo)) {
            bindShaderTextures(copyFbo);
            var0.bind();
            var0.setUniform1i("ColorTexture", 0);
            var0.setUniform1i("DepthTexture", 1);
            var0.setUniform1f("time", (float)(System.nanoTime() / 1.0E9 % 3600.0));
            var0.setUniform1f("aspect", (float)var3.width / Math.max(1, var3.height));
            var0.setUniform2f("texel", 1.0F / Math.max(1, var3.width), 1.0F / Math.max(1, var3.height));
            var0.setUniform1f("pxScale", var3.height / 1080.0F);
            var1.accept(var0);
            drawFullScreenQuad();
            var0.unbind();
            cleanupShaderRender();
         }
      }
   }

   private static void renderInvert() {
      RenderTarget var1 = Minecraft.getInstance().getMainRenderTarget();
      if (var1 != null && invertShader != null && copyFbo != null) {
         if (prepareShaderRender(var1, copyFbo)) {
            bindShaderTextures(copyFbo);
            invertShader.bind();
            invertShader.setUniform1i("ColorTexture", 0);
            invertShader.setUniform1i("DepthTexture", 1);
            invertShader.setUniform1f("time", (float)System.nanoTime() / 1.0E9F);
            invertShader.setUniformBool("hideHand", Modules.handShadersInvertHideHand());
            invertShader.setUniform1f("invertIntensity", Modules.handShadersInvertIntensity());
            invertShader.setUniformBool("invertHue", Modules.handShadersInvertHue());
            invertShader.setUniformBool("invertSaturation", Modules.handShadersInvertSaturation());
            invertShader.setUniformBool("invertBrightness", Modules.handShadersInvertBrightness());
            invertShader.setUniform1f("edgeGlow", Modules.handShadersInvertEdgeGlow());
            invertShader.setUniform3f("glowColor", colorToVec(Modules.handShadersInvertGlowColor()));
            drawFullScreenQuad();
            invertShader.unbind();
            cleanupShaderRender();
         }
      }
   }

   private static void renderEdgeGlow() {
   }

   private static void renderOutline() {
      RenderTarget var1 = Minecraft.getInstance().getMainRenderTarget();
      if (var1 != null && outlineShader != null && copyFbo != null) {
         if (prepareShaderRender(var1, copyFbo)) {
            bindShaderTextures(copyFbo);
            outlineShader.bind();
            outlineShader.setUniform1i("ColorTexture", 0);
            outlineShader.setUniform1i("DepthTexture", 1);
            outlineShader.setUniform3f("outlineColor", colorToVec(Modules.handShadersOutlineColor()));
            outlineShader.setUniform1f("outlineThickness", Modules.handShadersOutlineThickness());
            outlineShader.setUniformBool("tintEnabled", Modules.handShadersTintEnabled());
            outlineShader.setUniform3f("tintColor", colorToVec(Modules.handShadersTintColor()));
            outlineShader.setUniform1f("tintAmount", Modules.handShadersTintAmount());
            drawFullScreenQuad();
            outlineShader.unbind();
            cleanupShaderRender();
         }
      }
   }

   public static void drawFullScreenQuad() {
      RenderSystem.assertOnRenderThread();
      BufferBuilder var0 = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION);
      var0.addVertex(-1.0F, -1.0F, 0.0F);
      var0.addVertex(1.0F, -1.0F, 0.0F);
      var0.addVertex(1.0F, 1.0F, 0.0F);
      var0.addVertex(-1.0F, 1.0F, 0.0F);
      RawShaderDrawUtil.draw(var0.buildOrThrow());
   }

   static {
      Hooks.bool0("Shader.isInitialized", ShaderHelper::isInitialized);
      Hooks.act0("Shader.initIfNeeded", ShaderHelper::initShadersIfNeeded);
      Hooks.act0("Shader.checkFramebuffers", ShaderHelper::checkFramebuffers);
      Hooks.act0("Shader.captureBackground", ShaderHelper::captureBackground);
   }
}
