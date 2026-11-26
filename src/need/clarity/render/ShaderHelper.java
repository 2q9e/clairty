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
   private static Shader jumpFloodInitializationShader;
   private static Shader jumpFloodStepShader;
   private static Shader jumpFloodCompositeShader;
   private static TextureTarget backgroundCopyRenderTarget;
   private static TextureTarget jumpFloodRenderTargetA;
   private static TextureTarget jumpFloodRenderTargetB;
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
            jumpFloodInitializationShader = new Shader("hand", "jfa_init");
            jumpFloodStepShader = new Shader("hand", "jfa_step");
            jumpFloodCompositeShader = new Shader("hand", "jfa_composite");
            initialized = true;
         } catch (Exception initializationFailure) {
         }
      }
   }

   public static void checkFramebuffers() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.getWindow() != null) {
         int windowWidth = minecraft.getWindow().getWidth();
         int windowHeight = minecraft.getWindow().getHeight();
         if (backgroundCopyRenderTarget != null && (backgroundCopyRenderTarget.width != windowWidth || backgroundCopyRenderTarget.height != windowHeight)
            || jumpFloodRenderTargetA != null && (jumpFloodRenderTargetA.width != windowWidth || jumpFloodRenderTargetA.height != windowHeight)
            || jumpFloodRenderTargetB != null && (jumpFloodRenderTargetB.width != windowWidth || jumpFloodRenderTargetB.height != windowHeight)) {
            RawFramebufferUtil.invalidate();
         }

         if (backgroundCopyRenderTarget == null || backgroundCopyRenderTarget.width != windowWidth || backgroundCopyRenderTarget.height != windowHeight) {
            if (backgroundCopyRenderTarget != null) {
               backgroundCopyRenderTarget.destroyBuffers();
            }

            backgroundCopyRenderTarget = new TextureTarget("clarity_hand_copy", windowWidth, windowHeight, true);
         }

         if (jumpFloodRenderTargetA == null || jumpFloodRenderTargetA.width != windowWidth || jumpFloodRenderTargetA.height != windowHeight) {
            if (jumpFloodRenderTargetA != null) {
               jumpFloodRenderTargetA.destroyBuffers();
            }

            jumpFloodRenderTargetA = new TextureTarget("clarity_jfa_a", windowWidth, windowHeight, false);
         }

         if (jumpFloodRenderTargetB == null || jumpFloodRenderTargetB.width != windowWidth || jumpFloodRenderTargetB.height != windowHeight) {
            if (jumpFloodRenderTargetB != null) {
               jumpFloodRenderTargetB.destroyBuffers();
            }

            jumpFloodRenderTargetB = new TextureTarget("clarity_jfa_b", windowWidth, windowHeight, false);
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

   private static void renderFx(String shaderName) {
      RenderTarget mainRenderTarget = Minecraft.getInstance().getMainRenderTarget();
      if (mainRenderTarget != null && backgroundCopyRenderTarget != null) {
         if (prepareShaderRender(mainRenderTarget, backgroundCopyRenderTarget)) {
            HandFx.render(shaderName, mainRenderTarget, backgroundCopyRenderTarget);
            cleanupShaderRender();
         }
      }
   }

   private static boolean prepareShaderRender(RenderTarget mainRenderTarget, TextureTarget copyTarget) {
      RawFramebufferUtil.clear(copyTarget);
      if (!RawFramebufferUtil.bindDirect(copyTarget)) {
         return false;
      } else {
         GLCompat.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
         GLCompat.clear(16640);
         RawFramebufferUtil.copy(mainRenderTarget, copyTarget, true);
         if (!RawFramebufferUtil.bindDirect(mainRenderTarget)) {
            return false;
         } else {
            GLCompat.enableBlend();
            GLCompat.defaultBlendFunc();
            GLCompat.disableDepthTest();
            return true;
         }
      }
   }

   private static void bindShaderTextures(TextureTarget copyTarget) {
      GLCompat.activeTexture(33984);
      GLCompat.bindTexture(copyTarget.getColorTexture());
      GLCompat.activeTexture(33985);
      GLCompat.bindTexture(copyTarget.getDepthTexture());
   }

   private static void cleanupShaderRender() {
      GLCompat.activeTexture(33984);
      GLCompat.disableBlend();
      GLCompat.enableDepthTest();
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.getMainRenderTarget() != null) {
         RawFramebufferUtil.bindDirect(minecraft.getMainRenderTarget());
      }
   }

   private static Vector3f colorToVec(int argbColor) {
      Color color = new Color(argbColor, true);
      return new Vector3f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F);
   }

   private static void renderChroma() {
      RenderTarget mainRenderTarget = Minecraft.getInstance().getMainRenderTarget();
      if (mainRenderTarget != null && chromaShader != null && backgroundCopyRenderTarget != null) {
         if (prepareShaderRender(mainRenderTarget, backgroundCopyRenderTarget)) {
            bindShaderTextures(backgroundCopyRenderTarget);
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
      RenderTarget mainRenderTarget = Minecraft.getInstance().getMainRenderTarget();
      if (mainRenderTarget != null && prismShader != null && backgroundCopyRenderTarget != null) {
         if (prepareShaderRender(mainRenderTarget, backgroundCopyRenderTarget)) {
            bindShaderTextures(backgroundCopyRenderTarget);
            float[][] accentColors = SkyShaders.animatedThemeColors();
            prismShader.bind();
            prismShader.setUniform1i("ColorTexture", 0);
            prismShader.setUniform1i("DepthTexture", 1);
            prismShader.setUniform1f("time", (float)(System.nanoTime() / 1.0E9 % 3600.0));
            prismShader.setUniform1f("aspect", (float)mainRenderTarget.width / Math.max(1, mainRenderTarget.height));
            prismShader.setUniform3f("uAccent", accentColors[0][0], accentColors[0][1], accentColors[0][2]);
            prismShader.setUniform3f("uAccent2", accentColors[1][0], accentColors[1][1], accentColors[1][2]);
            drawFullScreenQuad();
            prismShader.unbind();
            cleanupShaderRender();
         }
      }
   }

   private static void themeUniforms(Shader shader) {
      float[][] accentColors = SkyShaders.animatedThemeColors();
      shader.setUniform3f("uAccent", accentColors[0][0], accentColors[0][1], accentColors[0][2]);
      shader.setUniform3f("uAccent2", accentColors[1][0], accentColors[1][1], accentColors[1][2]);
   }

   private static void renderSimple(Shader shader, Consumer<Shader> uniformSetup) {
      RenderTarget mainRenderTarget = Minecraft.getInstance().getMainRenderTarget();
      if (mainRenderTarget != null && shader != null && backgroundCopyRenderTarget != null) {
         if (prepareShaderRender(mainRenderTarget, backgroundCopyRenderTarget)) {
            bindShaderTextures(backgroundCopyRenderTarget);
            shader.bind();
            shader.setUniform1i("ColorTexture", 0);
            shader.setUniform1i("DepthTexture", 1);
            shader.setUniform1f("time", (float)(System.nanoTime() / 1.0E9 % 3600.0));
            shader.setUniform1f("aspect", (float)mainRenderTarget.width / Math.max(1, mainRenderTarget.height));
            shader.setUniform2f("texel", 1.0F / Math.max(1, mainRenderTarget.width), 1.0F / Math.max(1, mainRenderTarget.height));
            shader.setUniform1f("pxScale", mainRenderTarget.height / 1080.0F);
            uniformSetup.accept(shader);
            drawFullScreenQuad();
            shader.unbind();
            cleanupShaderRender();
         }
      }
   }

   private static void renderInvert() {
      RenderTarget mainRenderTarget = Minecraft.getInstance().getMainRenderTarget();
      if (mainRenderTarget != null && invertShader != null && backgroundCopyRenderTarget != null) {
         if (prepareShaderRender(mainRenderTarget, backgroundCopyRenderTarget)) {
            bindShaderTextures(backgroundCopyRenderTarget);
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
      RenderTarget mainRenderTarget = Minecraft.getInstance().getMainRenderTarget();
      if (mainRenderTarget != null && outlineShader != null && backgroundCopyRenderTarget != null) {
         if (prepareShaderRender(mainRenderTarget, backgroundCopyRenderTarget)) {
            bindShaderTextures(backgroundCopyRenderTarget);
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
      BufferBuilder bufferBuilder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION);
      bufferBuilder.addVertex(-1.0F, -1.0F, 0.0F);
      bufferBuilder.addVertex(1.0F, -1.0F, 0.0F);
      bufferBuilder.addVertex(1.0F, 1.0F, 0.0F);
      bufferBuilder.addVertex(-1.0F, 1.0F, 0.0F);
      RawShaderDrawUtil.draw(bufferBuilder.buildOrThrow());
   }

   static {
      Hooks.bool0("Shader.isInitialized", ShaderHelper::isInitialized);
      Hooks.act0("Shader.initIfNeeded", ShaderHelper::initShadersIfNeeded);
      Hooks.act0("Shader.checkFramebuffers", ShaderHelper::checkFramebuffers);
      Hooks.act0("Shader.captureBackground", ShaderHelper::captureBackground);
   }
}
