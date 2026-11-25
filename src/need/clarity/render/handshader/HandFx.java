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
   private static Shader holoShader;
   private static Shader plainBlurShader;
   private static Shader wispAdvect;
   private static Shader wispShader;
   private static final HandFx$Target wispA = new HandFx$Target();
   private static final HandFx$Target wispB = new HandFx$Target();
   private static boolean initDone = false;
   private static boolean initFailed = false;
   private static final HandFx$Target half1 = new HandFx$Target();
   private static final HandFx$Target half2 = new HandFx$Target();
   private static final HandFx$Target quarter1 = new HandFx$Target();
   private static final HandFx$Target quarter2 = new HandFx$Target();
   private static int samplerLinear = 0;
   private static int samplerNearest = 0;
   private static boolean bgValid = false;
   private static int bgDiv = 2;
   private static long wispLastNanos = 0L;
   private static float windX;
   private static float windY;
   private static float windVX;
   private static float windVY;
   private static float lastYaw;
   private static float lastPitch;
   private static boolean haveLook = false;
   private static final long START = System.nanoTime();

   private HandFx() {
   }

   public static boolean handles(String var0) {
      return "Glass".equals(var0) || "Glow".equals(var0) || "Hologram".equals(var0) || "Blur".equals(var0) || "Wisp".equals(var0);
   }

   private static boolean ensureInit() {
      if (initDone) {
         return true;
      } else if (initFailed) {
         return false;
      } else {
         try {
            maskShader = new Shader("hand", "fx_mask");
            blurShader = new Shader("hand", "fx_blur");
            glowShader = new Shader("hand", "glowfx");
            glassShader = new Shader("hand", "glass");
            holoShader = new Shader("hand", "holo");
            plainBlurShader = new Shader("hand", "plainblur");
            wispAdvect = new Shader("hand", "wisp_advect");
            wispShader = new Shader("hand", "wisp");
            samplerLinear = makeSampler(9729);
            samplerNearest = makeSampler(9728);
            initDone = true;
         } catch (Exception var0) {
            initFailed = true;
         }

         return initDone;
      }
   }

   private static int makeSampler(int var0) {
      int var1 = GL33.glGenSamplers();
      GL33.glSamplerParameteri(var1, 10241, var0);
      GL33.glSamplerParameteri(var1, 10240, var0);
      GL33.glSamplerParameteri(var1, 10242, 33071);
      GL33.glSamplerParameteri(var1, 10243, 33071);
      return var1;
   }

   private static int glassDiv(float var0) {
      return HandShaders.F() * var0 <= 8.0F ? 2 : 4;
   }

   public static void captureBackground() {
      bgValid = false;
      String var0 = HandShaders.b();
      boolean var1 = "Blur".equals(var0) && !HandShaders.D();
      if ("Glass".equals(var0) || "Hologram".equals(var0) || var1) {
         RenderTarget var2 = Minecraft.getInstance().getMainRenderTarget();
         if (var2 != null && var2.width > 0 && var2.height > 0 && ensureInit()) {
            try {
               try (RawGlStateCapture var3 = RawGlStateCapture.capture()) {
                  int var4 = !"Glass".equals(var0) && !var1 ? 2 : glassDiv(var2.height / 1080.0F);
                  HandFx$Target var5 = var4 == 2 ? half1 : quarter1;
                  if (ensure(var5, var2.width / var4, var2.height / var4)) {
                     if (!RawFramebufferUtil.bindDirect(var2)) {
                        return;
                     }

                     GlStateManager._disableScissorTest();
                     GL30.glBindFramebuffer(36009, var5.fbo);
                     GL30.glBlitFramebuffer(0, 0, var2.width, var2.height, 0, 0, var5.w, var5.h, 16384, 9729);
                     bgValid = true;
                     bgDiv = var4;
                     return;
                  }
               }
            } catch (Throwable var8) {
            }
         }
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static void render(String var0, RenderTarget var1, RenderTarget var2) {
      if (ensureInit()) {
         int var3 = RawFramebufferUtil.getColorTextureId(var2);
         int var4 = RawFramebufferUtil.getDepthTextureId(var2);
         if (var3 != 0 && var4 != 0) {
            int[] var5 = new int[4];

            for (int var6 = 0; var6 < 4; var6++) {
               GlStateManager._activeTexture(33984 + var6);
               var5[var6] = GL11.glGetInteger(35097);
            }

            GlStateManager._activeTexture(33987);
            int var17 = GL11.glGetInteger(32873);
            boolean var15 = false /* VF: Semaphore variable */;

            try {
               var15 = true;
               GlStateManager._disableBlend();
               GlStateManager._disableDepthTest();
               GlStateManager._disableScissorTest();
               GlStateManager._disableCull();
               bind(0, var3, samplerLinear);
               bind(1, var4, samplerNearest);
               int var7 = var1.width;
               int var8 = var1.height;
               float var9 = var8 / 1080.0F;
               switch (var0) {
                  case "Glow":
                     glow(var1, var7, var8, var9);
                     var15 = false;
                     break;
                  case "Glass":
                     glass(var1, var7, var8, var9);
                     var15 = false;
                     break;
                  case "Hologram":
                     hologram(var1, var7, var8, var9);
                     var15 = false;
                     break;
                  case "Blur":
                     plainBlur(var1, var7, var8, var9);
                     var15 = false;
                     break;
                  case "Wisp":
                     wisp(var1, var7, var8);
                     var15 = false;
                     break;
                  default:
                     var15 = false;
               }
            } finally {
               if (var15) {
                  for (int var13 = 0; var13 < 4; var13++) {
                     GL33.glBindSampler(var13, var5[var13]);
                  }

                  GlStateManager._activeTexture(33987);
                  GlStateManager._bindTexture(var17);
                  GlStateManager._activeTexture(33984);
                  bgValid = false;
               }
            }

            for (int var18 = 0; var18 < 4; var18++) {
               GL33.glBindSampler(var18, var5[var18]);
            }

            GlStateManager._activeTexture(33987);
            GlStateManager._bindTexture(var17);
            GlStateManager._activeTexture(33984);
            bgValid = false;
         }
      }
   }

   private static void glow(RenderTarget var0, int var1, int var2, float var3) {
      float var4 = Math.max(0.5F, HandShaders.N() * var3 / 1.6F);
      int var5 = var4 <= 6.0F ? 2 : 4;
      HandFx$Target var6 = var5 == 2 ? half1 : quarter1;
      HandFx$Target var7 = var5 == 2 ? half2 : quarter2;
      if (ensure(var6, var1 / var5, var2 / var5) && ensure(var7, var1 / var5, var2 / var5)) {
         mask(var6, var1, var2, var5);
         blur(var6, var7, var4 / var5);
         if (RawFramebufferUtil.bindDirect(var0)) {
            bind(2, var6.tex, samplerLinear);
            int var8 = HandShaders.M();
            glowShader.bind();
            glowShader.setUniform1i("ColorTexture", 0);
            glowShader.setUniform1i("DepthTexture", 1);
            glowShader.setUniform1i("GlowTexture", 2);
            glowShader.setUniform3f("glowColor", r(var8), g(var8), b(var8));
            glowShader.setUniform1f("intensity", HandShaders.O());
            Shader var10000 = glowShader;
            String var9 = HandShaders.L();

            var10000.setUniform1i("mode", switch (var9) {
               case "Item Colors" -> 1;
               case "Chroma" -> 2;
               default -> 0;
            });
            glowShader.setUniform1f("time", time());
            glowShader.setUniform1f("pulse", HandShaders.P() ? 1.0F : 0.0F);
            ShaderHelper.drawFullScreenQuad();
            glowShader.unbind();
         }
      }
   }

   private static void plainBlur(RenderTarget var0, int var1, int var2, float var3) {
      boolean var4 = HandShaders.D();
      if (!var4) {
         if (!bgValid) {
            return;
         }

         int var5 = bgDiv;
         HandFx$Target var6 = var5 == 2 ? half1 : quarter1;
         HandFx$Target var7 = var5 == 2 ? half2 : quarter2;
         if (var6.fbo == 0 || !ensure(var7, var6.w, var6.h)) {
            return;
         }

         float var8 = HandShaders.F() * var3 / var5;
         if (var8 > 0.3F) {
            blur(var6, var7, var8);
         }

         if (!RawFramebufferUtil.bindDirect(var0)) {
            return;
         }

         bind(2, var6.tex, samplerLinear);
      } else if (!RawFramebufferUtil.bindDirect(var0)) {
         return;
      }

      plainBlurShader.bind();
      plainBlurShader.setUniform1i("ColorTexture", 0);
      plainBlurShader.setUniform1i("DepthTexture", 1);
      plainBlurShader.setUniform1i("Background", 2);
      plainBlurShader.setUniform1i("selfBlur", var4 ? 1 : 0);
      plainBlurShader.setUniform2f("texel", 1.0F / var1, 1.0F / var2);
      plainBlurShader.setUniform1f("radius", HandShaders.F() * var3);
      ShaderHelper.drawFullScreenQuad();
      plainBlurShader.unbind();
   }

   private static void glass(RenderTarget var0, int var1, int var2, float var3) {
      if (bgValid) {
         int var4 = bgDiv;
         HandFx$Target var5 = var4 == 2 ? half1 : quarter1;
         HandFx$Target var6 = var4 == 2 ? half2 : quarter2;
         if (var5.fbo != 0 && ensure(var6, var5.w, var5.h)) {
            float var7 = HandShaders.F() * var3 / var4;
            if (var7 > 0.3F) {
               blur(var5, var6, var7);
            }

            if (RawFramebufferUtil.bindDirect(var0)) {
               bind(2, var5.tex, samplerLinear);
               int var8 = HandShaders.G();
               glassShader.bind();
               glassShader.setUniform1i("ColorTexture", 0);
               glassShader.setUniform1i("DepthTexture", 1);
               glassShader.setUniform1i("Background", 2);
               glassShader.setUniform2f("texel", 1.0F / var1, 1.0F / var2);
               glassShader.setUniform1f("pxScale", var3);
               glassShader.setUniform3f("tint", r(var8), g(var8), b(var8));
               glassShader.setUniform1f("tintAmount", HandShaders.H());
               glassShader.setUniform1f("refraction", HandShaders.I());
               glassShader.setUniform1f("detail", HandShaders.J());
               glassShader.setUniform1f("rim", HandShaders.K());
               ShaderHelper.drawFullScreenQuad();
               glassShader.unbind();
            }
         }
      }
   }

   private static void hologram(RenderTarget var0, int var1, int var2, float var3) {
      float var4 = HandShaders.aa();
      if (var4 > 0.01F) {
         if (!ensure(quarter1, var1 / 4, var2 / 4) || !ensure(quarter2, var1 / 4, var2 / 4)) {
            return;
         }

         mask(quarter1, var1, var2, 4);
         blur(quarter1, quarter2, Math.max(0.5F, 9.0F * var3 / 4.0F));
      }

      boolean var5 = bgValid && bgDiv == 2 && half1.fbo != 0;
      if (RawFramebufferUtil.bindDirect(var0)) {
         bind(2, var5 ? half1.tex : 0, samplerLinear);
         bind(3, var4 > 0.01F ? quarter1.tex : 0, samplerLinear);
         int var6 = HandShaders.W();
         holoShader.bind();
         holoShader.setUniform1i("ColorTexture", 0);
         holoShader.setUniform1i("DepthTexture", 1);
         holoShader.setUniform1i("Background", 2);
         holoShader.setUniform1i("HaloTexture", 3);
         holoShader.setUniform2f("texel", 1.0F / var1, 1.0F / var2);
         holoShader.setUniform1f("pxScale", var3);
         holoShader.setUniform3f("holoColor", r(var6), g(var6), b(var6));
         holoShader.setUniform1f("opacity", HandShaders.X());
         holoShader.setUniform1f("scanlines", HandShaders.Y() ? 1.0F : 0.0F);
         holoShader.setUniform1f("glitch", HandShaders.Z() ? 1.0F : 0.0F);
         holoShader.setUniform1f("halo", var4);
         holoShader.setUniform1f("hasBackground", var5 ? 1.0F : 0.0F);
         holoShader.setUniform1f("time", time());
         ShaderHelper.drawFullScreenQuad();
         holoShader.unbind();
      }
   }

   private static void wisp(RenderTarget var0, int var1, int var2) {
      int var3 = Math.max(1, var1 / 4);
      int var4 = Math.max(1, var2 / 4);
      boolean var5 = wispA.w != var3 || wispA.h != var4;
      if (ensure(quarter1, var3, var4) && ensure(wispA, var3, var4) && ensure(wispB, var3, var4)) {
         long var6 = System.nanoTime();
         float var8 = wispLastNanos == 0L ? 0.016666668F : (float)(var6 - wispLastNanos) / 1.0E9F;
         boolean var10000 = wispLastNanos == 0L || var8 > 0.5F || var5;
         wispLastNanos = var6;
         var8 = Math.max(0.001F, Math.min(var8, 0.05F));
         if (var10000) {
            clear(wispA);
            clear(wispB);
            windVY = 0.0F;
            windVX = 0.0F;
            windY = 0.0F;
            windX = 0.0F;
            haveLook = false;
         }

         updateWind(var8, (float)var1 / var2);
         mask(quarter1, var1, var2, 4);
         float var10 = HandShaders.S();
         float var11 = (float)Math.exp(-var8 / Math.max(0.03F, var10 / 3.0F));
         target(wispB);
         bind(2, wispA.tex, samplerLinear);
         bind(3, quarter1.tex, samplerLinear);
         wispAdvect.bind();
         wispAdvect.setUniform1i("History", 2);
         wispAdvect.setUniform1i("Mask", 3);
         wispAdvect.setUniform2f("wind", windX, windY);
         wispAdvect.setUniform1f("dt", var8);
         wispAdvect.setUniform1f("decay", var11);
         wispAdvect.setUniform1f("turbulence", HandShaders.T());
         wispAdvect.setUniform1f("time", time());
         wispAdvect.setUniform1f("aspect", (float)var1 / var2);
         wispAdvect.setUniform1f("rise", 0.05F * HandShaders.T());
         wispAdvect.setUniform2f("texel", 1.0F / var3, 1.0F / var4);
         wispAdvect.setUniform1f("spread", Math.min(3.0F, 2.0F * (float)Math.sqrt(var8 * 60.0F)));
         ShaderHelper.drawFullScreenQuad();
         wispAdvect.unbind();
         int var12 = wispA.tex;
         wispA.tex = wispB.tex;
         wispB.tex = var12;
         int var13 = wispA.fbo;
         wispA.fbo = wispB.fbo;
         wispB.fbo = var13;
         if (RawFramebufferUtil.bindDirect(var0)) {
            bind(2, wispA.tex, samplerLinear);
            int var14 = HandShaders.R();
            wispShader.bind();
            wispShader.setUniform1i("ColorTexture", 0);
            wispShader.setUniform1i("DepthTexture", 1);
            wispShader.setUniform1i("WispTexture", 2);
            wispShader.setUniform3f("wispColor", r(var14), g(var14), b(var14));
            wispShader.setUniform1f("intensity", HandShaders.V());
            Shader var18 = wispShader;
            String var15 = HandShaders.Q();

            var18.setUniform1i("mode", switch (var15) {
               case "Item Colors" -> 1;
               case "Chroma" -> 2;
               default -> 0;
            });
            wispShader.setUniform1f("time", time());
            wispShader.setUniform2f("texel", 1.0F / var3, 1.0F / var4);
            wispShader.setUniform1f("aspect", (float)var1 / var2);
            ShaderHelper.drawFullScreenQuad();
            wispShader.unbind();
         }
      }
   }

   private static void updateWind(float var0, float var1) {
      Minecraft var2 = Minecraft.getInstance();
      float var3 = 0.0F;
      float var4 = 0.0F;
      if (var2.player != null) {
         float var5 = var2.player.getYRot();
         float var6 = var2.player.getXRot();
         if (haveLook) {
            float var7 = Mth.wrapDegrees(var5 - lastYaw) / var0;
            float var8 = (var6 - lastPitch) / var0;
            float var9 = 1.428F;
            var3 -= (float)Math.toRadians(var7) * var9 * 0.5F / var1;
            var4 += (float)Math.toRadians(var8) * var9 * 0.5F;
         }

         lastYaw = var5;
         lastPitch = var6;
         haveLook = true;
         Vec3 var16 = var2.player.getDeltaMovement();
         double var18 = Math.toRadians(var5);
         double var10 = -Math.cos(var18) * var16.x + -Math.sin(var18) * var16.z;
         var3 -= (float)var10 * 20.0F * 0.1F;
         var4 -= (float)var16.y * 20.0F * 0.06F;
      }

      float var14 = 0.7F * HandShaders.U();
      var3 *= var14;
      var4 *= var14;
      float var15 = (float)Math.hypot(var3, var4);
      if (var15 > 1.6F) {
         var3 *= 1.6F / var15;
         var4 *= 1.6F / var15;
      }

      float var17 = 55.0F;
      float var19 = 6.5F;
      int var20 = Math.max(1, (int)Math.ceil(var0 * 240.0F));
      float var21 = var0 / var20;

      for (int var11 = 0; var11 < var20; var11++) {
         windVX = windVX + ((var3 - windX) * 55.0F - windVX * 6.5F) * var21;
         windVY = windVY + ((var4 - windY) * 55.0F - windVY * 6.5F) * var21;
         windX = windX + windVX * var21;
         windY = windY + windVY * var21;
      }
   }

   private static void clear(HandFx$Target var0) {
      target(var0);
      GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      GL11.glClear(16384);
   }

   private static void mask(HandFx$Target var0, int var1, int var2, int var3) {
      target(var0);
      maskShader.bind();
      maskShader.setUniform1i("ColorTexture", 0);
      maskShader.setUniform1i("DepthTexture", 1);
      maskShader.setUniform2f("srcTexel", 1.0F / var1, 1.0F / var2);
      maskShader.setUniform1f("spread", var3 == 2 ? 0.5F : 1.0F);
      ShaderHelper.drawFullScreenQuad();
      maskShader.unbind();
   }

   private static void blur(HandFx$Target var0, HandFx$Target var1, float var2) {
      var2 = Math.min(var2, 16.0F);
      blurShader.bind();
      blurShader.setUniform1i("Source", 2);
      blurShader.setUniform1f("sigma", var2);
      target(var1);
      bind(2, var0.tex, samplerLinear);
      blurShader.setUniform2f("direction", 1.0F / var0.w, 0.0F);
      ShaderHelper.drawFullScreenQuad();
      target(var0);
      bind(2, var1.tex, samplerLinear);
      blurShader.setUniform2f("direction", 0.0F, 1.0F / var1.h);
      ShaderHelper.drawFullScreenQuad();
      blurShader.unbind();
   }

   private static void target(HandFx$Target var0) {
      GL30.glBindFramebuffer(36160, var0.fbo);
      GL11.glDrawBuffer(36064);
      GlStateManager._viewport(0, 0, var0.w, var0.h);
   }

   private static void bind(int var0, int var1, int var2) {
      GlStateManager._activeTexture(33984 + var0);
      GlStateManager._bindTexture(var1);
      GL33.glBindSampler(var0, var2);
      GlStateManager._activeTexture(33984);
   }

   private static boolean ensure(HandFx$Target var0, int var1, int var2) {
      var1 = Math.max(1, var1);
      var2 = Math.max(1, var2);
      if (var0.fbo != 0 && var0.w == var1 && var0.h == var2) {
         return true;
      } else {
         if (var0.tex == 0) {
            var0.tex = GL11.glGenTextures();
         }

         GlStateManager._activeTexture(33984);
         int var10000 = GL11.glGetInteger(32873);
         GlStateManager._bindTexture(var0.tex);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glTexParameteri(3553, 33085, 0);
         int var4 = GL11.glGetInteger(35055);
         GL15.glBindBuffer(35052, 0);
         GL11.glTexImage2D(3553, 0, 34842, var1, var2, 0, 6408, 5126, (FloatBuffer)null);
         GL15.glBindBuffer(35052, var4);
         GlStateManager._bindTexture(var10000);
         if (var0.fbo == 0) {
            var0.fbo = GL30.glGenFramebuffers();
         }

         int var5 = GL11.glGetInteger(36006);
         GL30.glBindFramebuffer(36160, var0.fbo);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, var0.tex, 0);
         boolean var6 = GL30.glCheckFramebufferStatus(36160) == 36053;
         GL30.glBindFramebuffer(36160, var5);
         var0.w = var6 ? var1 : 0;
         var0.h = var6 ? var2 : 0;
         if (!var6) {
         }

         return var6;
      }
   }

   private static float time() {
      return (float)((System.nanoTime() - START) / 1.0E9 % 3600.0);
   }

   private static float r(int var0) {
      return (var0 >> 16 & 0xFF) / 255.0F;
   }

   private static float g(int var0) {
      return (var0 >> 8 & 0xFF) / 255.0F;
   }

   private static float b(int var0) {
      return (var0 & 0xFF) / 255.0F;
   }
}
