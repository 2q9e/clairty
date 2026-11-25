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

   public static void captureScene(ClickGui var0) {
      if (!failed) {
         RenderTarget var2 = Minecraft.getInstance().getMainRenderTarget();
         if (var2 != null && var2.width > 0 && var2.height > 0) {
            if (!var0.wantsScene()) {
               sceneValid = false;
            } else {
               try {
                  try (RawGlState var3 = RawGlState.capture()) {
                     int var4 = RawFramebufferUtil.getColorTextureId(var2);
                     int var5;
                     int var6;
                     int var7;
                     if (var0.blur() <= 0) {
                        var5 = var4;
                        var6 = var2.width;
                        var7 = var2.height;
                     } else {
                        var5 = BackdropBlur.capture(var4, var2.width, var2.height, var0.blur());
                        var6 = BackdropBlur.width();
                        var7 = BackdropBlur.height();
                     }

                     if (var5 != 0) {
                        if (!ensureSceneCopy(var6, var7)) {
                           sceneValid = false;
                           return;
                        }

                        GL33C.glBindFramebuffer(36008, sceneReadFbo);
                        GL33C.glFramebufferTexture2D(36008, 36064, 3553, var5, 0);
                        GL33C.glBindFramebuffer(36009, sceneCopyFbo);
                        GL33C.glDisable(3089);
                        GL33C.glBlitFramebuffer(0, 0, var6, var7, 0, 0, var6, var7, 16384, 9728);
                        sceneValid = true;
                        return;
                     }

                     sceneValid = false;
                  }
               } catch (Throwable var10) {
                  sceneValid = false;
               }
            }
         }
      }
   }

   private static boolean ensureSceneCopy(int var0, int var1) {
      if (sceneCopyFbo != 0 && sceneW == var0 && sceneH == var1) {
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
         GL33C.glTexImage2D(3553, 0, 32856, var0, var1, 0, 6408, 5121, (ByteBuffer)null);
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
            sceneW = var0;
            sceneH = var1;
            return true;
         }
      }
   }

   public static float designScale(ClickGui var0) {
      Minecraft var1 = Minecraft.getInstance();
      float var2 = Math.max(1, var1.getWindow().getHeight());
      return Math.max(0.55F, Math.min(2.4F, var2 / 900.0F)) * Math.max(0.5F, Math.min(1.6F, var0.scale()));
   }

   public static void render(GuiGraphics var0, ClickGui var1) {
      if (!failed) {
         Minecraft var2 = Minecraft.getInstance();
         int var3 = var2.getWindow().getWidth();
         int var4 = var2.getWindow().getHeight();
         if (var3 > 0 && var4 > 0) {
            try (RawGlState var5 = RawGlState.capture()) {
               ensure(var2, var3, var4);
               int var6 = sceneValid ? sceneCopyTex : 0;
               canvas.setGlassSource(var6, sceneW, sceneH);
               canvas.setCrisp(var1.crispText());
               float var7 = designScale(var1);
               if (var1.snapshotRequest() != 0) {
                  boolean var8 = false;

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
                     NanoVG.nvgScale(vg, var7, var7);
                     var1.renderSnapshot(canvas, var3 / var7, var4 / var7);
                     NanoVG.nvgRestore(vg);
                     NanoVG.nvgEndFrame(vg);
                     canvas.setSnapshot(snapFb.texture(), fbW, fbH);
                     var8 = true;
                  } catch (Throwable var10) {
                  }

                  var1.snapshotTaken(var8);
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

               for (int var14 = 0; var14 < 4; var14++) {
                  GL33C.glBindSampler(var14, 0);
               }

               GL33C.glActiveTexture(33984);
               if (var1.backgroundOn()) {
                  drawBackground(var1, var6, var3, var4);
               }

               NanoVG.nvgBeginFrame(vg, fbW, fbH, 1.0F);
               canvas.begin(fbW, fbH);
               NanoVG.nvgSave(vg);
               NanoVG.nvgScale(vg, var7, var7);
               var1.render(canvas, var3 / var7, var4 / var7, System.nanoTime());
               NanoVG.nvgRestore(vg);
               NanoVG.nvgEndFrame(vg);
            } catch (Throwable var12) {
               failed = true;
               return;
            }

            float var13 = var2.getWindow().getGuiScale();
            var0.pose().pushMatrix();
            var0.pose().scale(1.0F / var13, 1.0F / var13);
            var0.blit(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA, OVERLAY_ID, 0, 0, 0.0F, fbH, fbW, fbH, fbW, -fbH, fbW, fbH);
            var0.pose().popMatrix();
         }
      }
   }

   private static void drawBackground(ClickGui var0, int var1, int var2, int var3) {
      if (!bgFailed) {
         try {
            if (bgShader == null) {
               bgShader = new Shader("clickgui", "bg");
            }
         } catch (Exception var8) {
            bgFailed = true;
            return;
         }

         GL33C.glDisable(3042);
         GL33C.glActiveTexture(33984);
         GL33C.glBindTexture(3553, var1);
         bgShader.bind();
         bgShader.setUniform1i("uScene", 0);
         bgShader.setUniform1f("uTime", (float)((System.nanoTime() - START) / 1.0E9 % 3600.0));
         bgShader.setUniform1f("uOpen", var0.openProgress());
         bgShader.setUniform1f("uAspect", (float)var2 / var3);
         bgShader.setUniform1f("uDim", var0.backgroundDim());
         bgShader.setUniform1i("uHasScene", var1 != 0 && !var0.blurWindowOnly() ? 1 : 0);
         int var4 = var0.bgAccent();
         int var5 = var0.bgAccent2();
         bgShader.setUniform3f("uAccent", (var4 >> 16 & 0xFF) / 255.0F, (var4 >> 8 & 0xFF) / 255.0F, (var4 & 0xFF) / 255.0F);
         bgShader.setUniform3f("uAccent2", (var5 >> 16 & 0xFF) / 255.0F, (var5 >> 8 & 0xFF) / 255.0F, (var5 & 0xFF) / 255.0F);
         Shader var10000 = bgShader;
         String var6 = var0.background();

         var10000.setUniform1i("uStyle", switch (var6) {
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

   private static void ensure(Minecraft var0, int var1, int var2) {
      if (vg == 0L) {
         vg = NanoVGGL3.nvgCreate(3);
         if (vg == 0L) {
            throw new IllegalStateException("nvgCreate failed");
         }

         ClarityFonts.loadInto(vg);
         canvas = new NvgCanvas(vg);
      }

      if (fb == null || fbW != var1 || fbH != var2) {
         if (fb != null) {
            NanoVGGL3.nvgluDeleteFramebuffer(vg, fb);
            fb = null;
         }

         if (snapFb != null) {
            NanoVGGL3.nvgluDeleteFramebuffer(vg, snapFb);
            snapFb = null;
         }

         canvas.forgetImages();
         fb = NanoVGGL3.nvgluCreateFramebuffer(vg, var1, var2, 0);
         if (fb == null) {
            throw new IllegalStateException("nvgluCreateFramebuffer failed");
         } else {
            snapFb = NanoVGGL3.nvgluCreateFramebuffer(vg, var1, var2, 0);
            if (snapFb == null) {
               throw new IllegalStateException("nvgluCreateFramebuffer (snapshot) failed");
            } else {
               fbW = var1;
               fbH = var2;
               ClickGuiRenderer$BridgeGlTexture var3 = new ClickGuiRenderer$BridgeGlTexture(fb.texture(), fbW, fbH);
               GpuTextureView var4 = RenderSystem.getDevice().createTextureView(var3);
               GpuSampler var5 = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
               var0.getTextureManager().register(OVERLAY_ID, new ClickGuiRenderer$BridgeTexture(var3, var4, var5));
            }
         }
      }
   }
}
