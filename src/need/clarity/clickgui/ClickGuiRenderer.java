package need.clarity.clickgui;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;

import java.nio.ByteBuffer;

import need.clarity.nvg.BackdropBlur;
import need.clarity.nvg.ClarityFonts;
import need.clarity.render.RawFramebufferUtil;
import need.clarity.render.Shader;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;

import org.lwjgl.nanovg.NVGLUFramebuffer;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.opengl.GL33C;

public final class ClickGuiRenderer {
   private static final Identifier OVERLAY_ID = Identifier.fromNamespaceAndPath("clarity", "clickgui-overlay");
   private static long nanoVgContext;
   private static NvgCanvas canvas;
   private static NVGLUFramebuffer framebuffer;
   private static NVGLUFramebuffer snapshotFramebuffer;
   private static int framebufferWidth;
   private static int framebufferHeight;
   private static Shader bgShader;
   private static boolean failed = false;
   private static boolean bgFailed = false;
   private static final long START = System.nanoTime();
   private static int backgroundVertexArrayObject = 0;
   private static int backgroundVertexBufferObject = 0;
   private static int sceneCopyTexture = 0;
   private static int sceneCopyFramebuffer = 0;
   private static int sceneReadFramebuffer = 0;
   private static int sceneWidth = 0;
   private static int sceneHeight = 0;
   private static boolean sceneValid = false;

   private ClickGuiRenderer() {
   }

   public static boolean hasFailed() {
      return failed;
   }

   public static void resetScene() {
      sceneValid = false;
   }

   public static void captureScene(ClickGui clickGui) {
      if (!failed) {
         RenderTarget mainRenderTarget = Minecraft.getInstance().getMainRenderTarget();
         if (mainRenderTarget != null && mainRenderTarget.width > 0 && mainRenderTarget.height > 0) {
            if (!clickGui.wantsScene()) {
               sceneValid = false;
            } else {
               try {
                  try (RawGlState rawGlState = RawGlState.capture()) {
                     int mainColorTexture = RawFramebufferUtil.getColorTextureId(mainRenderTarget);
                     int sourceTexture;
                     int sourceWidth;
                     int sourceHeight;
                     if (clickGui.blur() <= 0) {
                        sourceTexture = mainColorTexture;
                        sourceWidth = mainRenderTarget.width;
                        sourceHeight = mainRenderTarget.height;
                     } else {
                        sourceTexture = BackdropBlur.capture(mainColorTexture, mainRenderTarget.width, mainRenderTarget.height, clickGui.blur());
                        sourceWidth = BackdropBlur.width();
                        sourceHeight = BackdropBlur.height();
                     }

                     if (sourceTexture != 0) {
                        if (!ensureSceneCopy(sourceWidth, sourceHeight)) {
                           sceneValid = false;
                           return;
                        }

                        GL33C.glBindFramebuffer(36008, sceneReadFramebuffer);
                        GL33C.glFramebufferTexture2D(36008, 36064, 3553, sourceTexture, 0);
                        GL33C.glBindFramebuffer(36009, sceneCopyFramebuffer);
                        GL33C.glDisable(3089);
                        GL33C.glBlitFramebuffer(0, 0, sourceWidth, sourceHeight, 0, 0, sourceWidth, sourceHeight, 16384, 9728);
                        sceneValid = true;
                        return;
                     }

                     sceneValid = false;
                  }
               } catch (Throwable ignoredCaptureFailure) {
                  sceneValid = false;
               }
            }
         }
      }
   }

   private static boolean ensureSceneCopy(int width, int height) {
      if (sceneCopyFramebuffer != 0 && sceneWidth == width && sceneHeight == height) {
         return true;
      } else {
         if (sceneCopyTexture == 0) {
            sceneCopyTexture = GL33C.glGenTextures();
         }

         if (sceneCopyFramebuffer == 0) {
            sceneCopyFramebuffer = GL33C.glGenFramebuffers();
         }

         if (sceneReadFramebuffer == 0) {
            sceneReadFramebuffer = GL33C.glGenFramebuffers();
         }

         GL33C.glActiveTexture(33984);
         GL33C.glBindBuffer(35052, 0);
         GL33C.glBindTexture(3553, sceneCopyTexture);
         GL33C.glTexImage2D(3553, 0, 32856, width, height, 0, 6408, 5121, (ByteBuffer)null);
         GL33C.glTexParameteri(3553, 10241, 9729);
         GL33C.glTexParameteri(3553, 10240, 9729);
         GL33C.glTexParameteri(3553, 10242, 33071);
         GL33C.glTexParameteri(3553, 10243, 33071);
         GL33C.glTexParameteri(3553, 33085, 0);
         GL33C.glBindFramebuffer(36160, sceneCopyFramebuffer);
         GL33C.glFramebufferTexture2D(36160, 36064, 3553, sceneCopyTexture, 0);
         if (GL33C.glCheckFramebufferStatus(36160) != 36053) {
            sceneHeight = 0;
            sceneWidth = 0;
            return false;
         } else {
            sceneWidth = width;
            sceneHeight = height;
            return true;
         }
      }
   }

   public static float designScale(ClickGui clickGui) {
      Minecraft minecraftClient = Minecraft.getInstance();
      float screenHeight = Math.max(1, minecraftClient.getWindow().getHeight());
      return Math.max(0.55F, Math.min(2.4F, screenHeight / 900.0F)) * Math.max(0.5F, Math.min(1.6F, clickGui.scale()));
   }

   public static void render(GuiGraphics guiGraphics, ClickGui clickGui) {
      if (!failed) {
         Minecraft minecraftClient = Minecraft.getInstance();
         int screenWidth = minecraftClient.getWindow().getWidth();
         int screenHeight = minecraftClient.getWindow().getHeight();
         if (screenWidth > 0 && screenHeight > 0) {
            try (RawGlState rawGlState = RawGlState.capture()) {
               ensure(minecraftClient, screenWidth, screenHeight);
               int glassSceneTexture = sceneValid ? sceneCopyTexture : 0;
               canvas.setGlassSource(glassSceneTexture, sceneWidth, sceneHeight);
               canvas.setCrisp(clickGui.crispText());
               float designScale = designScale(clickGui);
               if (clickGui.snapshotRequest() != 0) {
                  boolean snapshotSucceeded = false;

                  try {
                     NanoVGGL3.nvgluBindFramebuffer(nanoVgContext, snapshotFramebuffer);
                     GL33C.glViewport(0, 0, framebufferWidth, framebufferHeight);
                     GL33C.glDisable(3089);
                     GL33C.glColorMask(true, true, true, true);
                     GL33C.glStencilMask(255);
                     GL33C.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
                     GL33C.glClearStencil(0);
                     GL33C.glClear(17408);
                     NanoVG.nvgBeginFrame(nanoVgContext, framebufferWidth, framebufferHeight, 1.0F);
                     canvas.begin(framebufferWidth, framebufferHeight);
                     NanoVG.nvgSave(nanoVgContext);
                     NanoVG.nvgScale(nanoVgContext, designScale, designScale);
                     clickGui.renderSnapshot(canvas, screenWidth / designScale, screenHeight / designScale);
                     NanoVG.nvgRestore(nanoVgContext);
                     NanoVG.nvgEndFrame(nanoVgContext);
                     canvas.setSnapshot(snapshotFramebuffer.texture(), framebufferWidth, framebufferHeight);
                     snapshotSucceeded = true;
                  } catch (Throwable ignoredSnapshotFailure) {
                  }

                  clickGui.snapshotTaken(snapshotSucceeded);
               }

               NanoVGGL3.nvgluBindFramebuffer(nanoVgContext, framebuffer);
               GL33C.glViewport(0, 0, framebufferWidth, framebufferHeight);
               GL33C.glDisable(3089);
               GL33C.glColorMask(true, true, true, true);
               GL33C.glStencilMask(255);
               GL33C.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
               GL33C.glClearStencil(0);
               GL33C.glClear(17408);
               GL33C.glDisable(2929);
               GL33C.glDisable(2884);
               GL33C.glBindBuffer(35052, 0);
               GL33C.glPixelStorei(3317, 1);
               GL33C.glPixelStorei(3314, 0);
               GL33C.glPixelStorei(3316, 0);
               GL33C.glPixelStorei(3315, 0);

               for (int samplerIndex = 0; samplerIndex < 4; samplerIndex++) {
                  GL33C.glBindSampler(samplerIndex, 0);
               }

               GL33C.glActiveTexture(33984);
               if (clickGui.backgroundOn()) {
                  drawBackground(clickGui, glassSceneTexture, screenWidth, screenHeight);
               }

               NanoVG.nvgBeginFrame(nanoVgContext, framebufferWidth, framebufferHeight, 1.0F);
               canvas.begin(framebufferWidth, framebufferHeight);
               NanoVG.nvgSave(nanoVgContext);
               NanoVG.nvgScale(nanoVgContext, designScale, designScale);
               clickGui.render(canvas, screenWidth / designScale, screenHeight / designScale, System.nanoTime());
               NanoVG.nvgRestore(nanoVgContext);
               NanoVG.nvgEndFrame(nanoVgContext);
            } catch (Throwable ignoredRenderFailure) {
               failed = true;
               return;
            }

            float guiScale = minecraftClient.getWindow().getGuiScale();
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().scale(1.0F / guiScale, 1.0F / guiScale);
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA, OVERLAY_ID, 0, 0, 0.0F, framebufferHeight, framebufferWidth, framebufferHeight, framebufferWidth, -framebufferHeight, framebufferWidth, framebufferHeight);
            guiGraphics.pose().popMatrix();
         }
      }
   }

   private static void drawBackground(ClickGui clickGui, int sceneTexture, int screenWidth, int screenHeight) {
      if (!bgFailed) {
         try {
            if (bgShader == null) {
               bgShader = new Shader("clickgui", "bg");
            }
         } catch (Exception ignoredShaderInitializationFailure) {
            bgFailed = true;
            return;
         }

         GL33C.glDisable(3042);
         GL33C.glActiveTexture(33984);
         GL33C.glBindTexture(3553, sceneTexture);
         bgShader.bind();
         bgShader.setUniform1i("uScene", 0);
         bgShader.setUniform1f("uTime", (float)((System.nanoTime() - START) / 1.0E9 % 3600.0));
         bgShader.setUniform1f("uOpen", clickGui.openProgress());
         bgShader.setUniform1f("uAspect", (float)screenWidth / screenHeight);
         bgShader.setUniform1f("uDim", clickGui.backgroundDim());
         bgShader.setUniform1i("uHasScene", sceneTexture != 0 && !clickGui.blurWindowOnly() ? 1 : 0);
         int accentRgb = clickGui.bgAccent();
         int secondaryAccentRgb = clickGui.bgAccent2();
         bgShader.setUniform3f("uAccent", (accentRgb >> 16 & 0xFF) / 255.0F, (accentRgb >> 8 & 0xFF) / 255.0F, (accentRgb & 0xFF) / 255.0F);
         bgShader.setUniform3f("uAccent2", (secondaryAccentRgb >> 16 & 0xFF) / 255.0F, (secondaryAccentRgb >> 8 & 0xFF) / 255.0F, (secondaryAccentRgb & 0xFF) / 255.0F);
         Shader backgroundShader = bgShader;
         String backgroundStyle = clickGui.background();

         backgroundShader.setUniform1i("uStyle", switch (backgroundStyle) {
            case "Nebula" -> 1;
            case "Waves" -> 2;
            case "Solid" -> 3;
            default -> 0;
         });
         if (backgroundVertexArrayObject == 0) {
            backgroundVertexArrayObject = GL33C.glGenVertexArrays();
            backgroundVertexBufferObject = GL33C.glGenBuffers();
            GL33C.glBindVertexArray(backgroundVertexArrayObject);
            GL33C.glBindBuffer(34962, backgroundVertexBufferObject);
            GL33C.glBufferData(34962, new float[]{-1.0F, -1.0F, 0.0F, 3.0F, -1.0F, 0.0F, -1.0F, 3.0F, 0.0F}, 35044);
            GL33C.glEnableVertexAttribArray(0);
            GL33C.glVertexAttribPointer(0, 3, 5126, false, 12, 0L);
         }

         GL33C.glBindVertexArray(backgroundVertexArrayObject);
         GL33C.glDrawArrays(4, 0, 3);
         GL33C.glBindVertexArray(0);
         bgShader.unbind();
      }
   }

   private static void ensure(Minecraft minecraftClient, int width, int height) {
      if (nanoVgContext == 0L) {
         nanoVgContext = NanoVGGL3.nvgCreate(3);
         if (nanoVgContext == 0L) {
            throw new IllegalStateException("nvgCreate failed");
         }

         ClarityFonts.loadInto(nanoVgContext);
         canvas = new NvgCanvas(nanoVgContext);
      }

      if (framebuffer == null || framebufferWidth != width || framebufferHeight != height) {
         if (framebuffer != null) {
            NanoVGGL3.nvgluDeleteFramebuffer(nanoVgContext, framebuffer);
            framebuffer = null;
         }

         if (snapshotFramebuffer != null) {
            NanoVGGL3.nvgluDeleteFramebuffer(nanoVgContext, snapshotFramebuffer);
            snapshotFramebuffer = null;
         }

         canvas.forgetImages();
         framebuffer = NanoVGGL3.nvgluCreateFramebuffer(nanoVgContext, width, height, 0);
         if (framebuffer == null) {
            throw new IllegalStateException("nvgluCreateFramebuffer failed");
         } else {
            snapshotFramebuffer = NanoVGGL3.nvgluCreateFramebuffer(nanoVgContext, width, height, 0);
            if (snapshotFramebuffer == null) {
               throw new IllegalStateException("nvgluCreateFramebuffer (snapshot) failed");
            } else {
               framebufferWidth = width;
               framebufferHeight = height;
               ClickGuiRenderer.BridgeGlTexture bridgeGlTexture = new ClickGuiRenderer.BridgeGlTexture(framebuffer.texture(), framebufferWidth, framebufferHeight);
               GpuTextureView textureView = RenderSystem.getDevice().createTextureView(bridgeGlTexture);
               GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
               minecraftClient.getTextureManager().register(OVERLAY_ID, new ClickGuiRenderer.BridgeTexture(bridgeGlTexture, textureView, sampler));
            }
         }
      }
   }

   static final class BridgeGlTexture extends GlTexture {
      BridgeGlTexture(int textureId, int width, int height) {
         super(12, "clarity-clickgui-overlay", TextureFormat.RGBA8, width, height, 1, 1, textureId);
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
