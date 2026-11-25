package need.clarity.clickgui;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import need.clarity.nvg.BackdropBlur;
import need.clarity.nvg.ClarityFonts;
import need.clarity.render.RawFramebufferUtil;
import need.clarity.render.Shader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.lwjgl.nanovg.NVGLUFramebuffer;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;
import org.lwjgl.opengl.GL33C;

public final class ClickGuiRenderer {
   private static final Identifier OVERLAY_ID = Identifier.fromNamespaceAndPath("clarity", "clickgui-overlay");
   private static long vg;
   private static NvgCanvas canvas;
   private static NVGLUFramebuffer fb;
   private static NVGLUFramebuffer snapFb;
   private static int fbW;
   private static int fbH;
   private static Shader bgShader;
   private static boolean failed = false;
   private static boolean bgFailed = false;
   private static final long START = System.nanoTime();
   private static int bgVao = 0;
   private static int bgVbo = 0;
   private static int sceneCopyTex = 0;
   private static int sceneCopyFbo = 0;
   private static int sceneReadFbo = 0;
   private static int sceneW = 0;
   private static int sceneH = 0;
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

                        GL33C.glBindFramebuffer(36008, sceneReadFbo);
                        GL33C.glFramebufferTexture2D(36008, 36064, 3553, sourceTexture, 0);
                        GL33C.glBindFramebuffer(36009, sceneCopyFbo);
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
      if (sceneCopyFbo != 0 && sceneW == width && sceneH == height) {
         return true;
      } else {
         if (sceneCopyTex == 0) {
            sceneCopyTex = GL33C.glGenTextures();
         }

         if (sceneCopyFbo == 0) {
            sceneCopyFbo = GL33C.glGenFramebuffers();
         }

         if (sceneReadFbo == 0) {
            sceneReadFbo = GL33C.glGenFramebuffers();
         }

         GL33C.glActiveTexture(33984);
         GL33C.glBindBuffer(35052, 0);
         GL33C.glBindTexture(3553, sceneCopyTex);
         GL33C.glTexImage2D(3553, 0, 32856, width, height, 0, 6408, 5121, (ByteBuffer)null);
         GL33C.glTexParameteri(3553, 10241, 9729);
         GL33C.glTexParameteri(3553, 10240, 9729);
         GL33C.glTexParameteri(3553, 10242, 33071);
         GL33C.glTexParameteri(3553, 10243, 33071);
         GL33C.glTexParameteri(3553, 33085, 0);
         GL33C.glBindFramebuffer(36160, sceneCopyFbo);
         GL33C.glFramebufferTexture2D(36160, 36064, 3553, sceneCopyTex, 0);
         if (GL33C.glCheckFramebufferStatus(36160) != 36053) {
            sceneH = 0;
            sceneW = 0;
            return false;
         } else {
            sceneW = width;
            sceneH = height;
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
               int glassSceneTexture = sceneValid ? sceneCopyTex : 0;
               canvas.setGlassSource(glassSceneTexture, sceneW, sceneH);
               canvas.setCrisp(clickGui.crispText());
               float designScale = designScale(clickGui);
               if (clickGui.snapshotRequest() != 0) {
                  boolean snapshotSucceeded = false;

                  try {
                     NanoVGGL3.nvgluBindFramebuffer(vg, snapFb);
                     GL33C.glViewport(0, 0, fbW, fbH);
                     GL33C.glDisable(3089);
                     GL33C.glColorMask(true, true, true, true);
                     GL33C.glStencilMask(255);
                     GL33C.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
                     GL33C.glClearStencil(0);
                     GL33C.glClear(17408);
                     NanoVG.nvgBeginFrame(vg, fbW, fbH, 1.0F);
                     canvas.begin(fbW, fbH);
                     NanoVG.nvgSave(vg);
                     NanoVG.nvgScale(vg, designScale, designScale);
                     clickGui.renderSnapshot(canvas, screenWidth / designScale, screenHeight / designScale);
                     NanoVG.nvgRestore(vg);
                     NanoVG.nvgEndFrame(vg);
                     canvas.setSnapshot(snapFb.texture(), fbW, fbH);
                     snapshotSucceeded = true;
                  } catch (Throwable ignoredSnapshotFailure) {
                  }

                  clickGui.snapshotTaken(snapshotSucceeded);
               }

               NanoVGGL3.nvgluBindFramebuffer(vg, fb);
               GL33C.glViewport(0, 0, fbW, fbH);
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

               NanoVG.nvgBeginFrame(vg, fbW, fbH, 1.0F);
               canvas.begin(fbW, fbH);
               NanoVG.nvgSave(vg);
               NanoVG.nvgScale(vg, designScale, designScale);
               clickGui.render(canvas, screenWidth / designScale, screenHeight / designScale, System.nanoTime());
               NanoVG.nvgRestore(vg);
               NanoVG.nvgEndFrame(vg);
            } catch (Throwable ignoredRenderFailure) {
               failed = true;
               return;
            }

            float guiScale = minecraftClient.getWindow().getGuiScale();
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().scale(1.0F / guiScale, 1.0F / guiScale);
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA, OVERLAY_ID, 0, 0, 0.0F, fbH, fbW, fbH, fbW, -fbH, fbW, fbH);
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
         if (bgVao == 0) {
            bgVao = GL33C.glGenVertexArrays();
            bgVbo = GL33C.glGenBuffers();
            GL33C.glBindVertexArray(bgVao);
            GL33C.glBindBuffer(34962, bgVbo);
            GL33C.glBufferData(34962, new float[]{-1.0F, -1.0F, 0.0F, 3.0F, -1.0F, 0.0F, -1.0F, 3.0F, 0.0F}, 35044);
            GL33C.glEnableVertexAttribArray(0);
            GL33C.glVertexAttribPointer(0, 3, 5126, false, 12, 0L);
         }

         GL33C.glBindVertexArray(bgVao);
         GL33C.glDrawArrays(4, 0, 3);
         GL33C.glBindVertexArray(0);
         bgShader.unbind();
      }
   }

   private static void ensure(Minecraft minecraftClient, int width, int height) {
      if (vg == 0L) {
         vg = NanoVGGL3.nvgCreate(3);
         if (vg == 0L) {
            throw new IllegalStateException("nvgCreate failed");
         }

         ClarityFonts.loadInto(vg);
         canvas = new NvgCanvas(vg);
      }

      if (fb == null || fbW != width || fbH != height) {
         if (fb != null) {
            NanoVGGL3.nvgluDeleteFramebuffer(vg, fb);
            fb = null;
         }

         if (snapFb != null) {
            NanoVGGL3.nvgluDeleteFramebuffer(vg, snapFb);
            snapFb = null;
         }

         canvas.forgetImages();
         fb = NanoVGGL3.nvgluCreateFramebuffer(vg, width, height, 0);
         if (fb == null) {
            throw new IllegalStateException("nvgluCreateFramebuffer failed");
         } else {
            snapFb = NanoVGGL3.nvgluCreateFramebuffer(vg, width, height, 0);
            if (snapFb == null) {
               throw new IllegalStateException("nvgluCreateFramebuffer (snapshot) failed");
            } else {
               fbW = width;
               fbH = height;
               ClickGuiRenderer$BridgeGlTexture bridgeGlTexture = new ClickGuiRenderer$BridgeGlTexture(fb.texture(), fbW, fbH);
               GpuTextureView textureView = RenderSystem.getDevice().createTextureView(bridgeGlTexture);
               GpuSampler sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
               minecraftClient.getTextureManager().register(OVERLAY_ID, new ClickGuiRenderer$BridgeTexture(bridgeGlTexture, textureView, sampler));
            }
         }
      }
   }
}
