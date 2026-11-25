package need.clarity.render.sky;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import need.clarity.api.Hooks;
import need.clarity.modules.visual.SkyShaders;
import need.clarity.render.RawFramebufferUtil;
import need.clarity.render.RawGlStateCapture;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.material.FogType;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import org.lwjgl.system.MemoryUtil;

public final class SkyShaderRenderer {
   private static final Matrix4f levelProjection = new Matrix4f();
   private static boolean haveProjection = false;
   private static final Matrix4f viewRotation = new Matrix4f();
   private static Camera camera;
   private static boolean activeThisFrame = false;
   private static boolean activeLastFrame = false;
   private static final Map<String, SkyProgram> programs = new HashMap<>();
   private static final Set<String> failed = new HashSet<>();
   private static SkyProgram upscaleProgram;
   private static boolean upscaleFailed = false;
   private static int noiseTex = 0;
   private static int samplerRepeat = 0;
   private static int samplerClamp = 0;
   private static int vao = 0;
   private static int vbo = 0;
   private static int lowFbo = 0;
   private static int lowTex = 0;
   private static int lowW = 0;
   private static int lowH = 0;
   private static long lastNanos = 0L;
   private static double animTime = 0.0;
   private static double celestialAngle = 0.0;
   private static final Matrix4f tmpVP = new Matrix4f();
   private static final Matrix4f tmpInv = new Matrix4f();
   private static final Matrix3f tmpCel = new Matrix3f();
   private static final float[] mat4 = new float[16];
   private static final float[] mat3 = new float[9];
   private static final Vector3f CELESTIAL_AXIS = new Vector3f(0.0F, 0.766F, 0.643F);
   private static float dirSign = 1.0F;
   private static final Matrix4f projForPixel = new Matrix4f();
   private static final Vector4f tmpA = new Vector4f();
   private static final Vector4f tmpB = new Vector4f();

   private SkyShaderRenderer() {
   }

   public static void beginFrame(Matrix4fc var0, Camera var1) {
      activeLastFrame = activeThisFrame;
      activeThisFrame = false;
      if (var0 != null) {
         viewRotation.set(var0);
      }

      camera = var1;
   }

   public static void captureProjection(Matrix4fc var0) {
      levelProjection.set(var0);
      haveProjection = true;
   }

   public static boolean levelViewProjection(Matrix4f var0) {
      if (!haveProjection) {
         return false;
      }
      levelProjection.mul(viewRotation, var0);
      return var0.isFinite();
   }

   public static boolean levelProjection(Matrix4f var0) {
      if (!haveProjection) {
         return false;
      }
      var0.set(levelProjection);
      return var0.isFinite();
   }

   public static void cameraAxes(float[] var0, float[] var1, float[] var2) {
      var0[0] = viewRotation.m00();
      var0[1] = viewRotation.m10();
      var0[2] = viewRotation.m20();
      var1[0] = viewRotation.m01();
      var1[1] = viewRotation.m11();
      var1[2] = viewRotation.m21();
      var2[0] = -viewRotation.m02();
      var2[1] = -viewRotation.m12();
      var2[2] = -viewRotation.m22();
   }

   public static boolean isActiveThisFrame() {
      return activeThisFrame;
   }

   public static boolean wasActiveLastFrame() {
      return activeLastFrame && SkyShaders.active();
   }

   public static boolean tryRender(boolean var0) {
      if (!SkyShaders.active()) {
         return false;
      } else if (var0 && !SkyShaders.h()) {
         return false;
      } else {
         Camera currentCamera = camera;
         if (currentCamera != null
            && currentCamera.getFluidInCamera() != null
            && currentCamera.getFluidInCamera() != FogType.NONE
            && currentCamera.getFluidInCamera() != FogType.ATMOSPHERIC) {
            return false;
         } else {
            boolean var2;
            try {
               var2 = draw();
            } catch (Throwable var3) {
               var2 = false;
            }

            activeThisFrame = var2;
            return var2;
         }
      }
   }

   private static boolean draw() {
      RenderSystem.assertOnRenderThread();
      RenderTarget var1 = Minecraft.getInstance().getMainRenderTarget();
      if (var1 != null && var1.width > 0 && var1.height > 0) {
         String var2 = SkyShaders.preset();
         String var3 = SkyShaders.a(var2);
         if (failed.contains(var3)) {
            return false;
         } else if (!computeMatrices()) {
            return false;
         } else {
            tickClocks();

            try (RawGlStateCapture var4 = RawGlStateCapture.capture()) {
               SkyProgram var5 = program(var3);
               if (var5 != null && ensureCommon()) {
                  float var16 = SkyShaders.i();
                  boolean var7 = var16 < 0.999F && !upscaleFailed;
                  int var8 = var1.width;
                  int var9 = var1.height;
                  int var10 = var7 ? Math.max(1, Math.round(var8 * var16)) : var8;
                  int var11 = var7 ? Math.max(1, Math.round(var9 * var16)) : var9;
                  GlStateManager._disableDepthTest();
                  GlStateManager._depthMask(false);
                  GlStateManager._disableBlend();
                  GlStateManager._disableCull();
                  GlStateManager._disableScissorTest();
                  GL11.glColorMask(true, true, true, true);
                  if (var7 && !ensureLowTarget(var10, var11)) {
                     var7 = false;
                     var10 = var8;
                     var11 = var9;
                  }

                  if (var7) {
                     GL30.glBindFramebuffer(36160, lowFbo);
                     GL11.glDrawBuffer(36064);
                     GlStateManager._viewport(0, 0, var10, var11);
                  } else if (!RawFramebufferUtil.bindDirect(var1)) {
                     boolean var17 = false;
                     return false;
                  }

                  int var12 = boundSampler0();
                  GlStateManager._activeTexture(33984);
                  GlStateManager._bindTexture(noiseTex);
                  GL33.glBindSampler(0, samplerRepeat);
                  GL20.glUseProgram(var5.id);
                  setUniforms(var5, var2, var11);
                  drawTriangle();
                  if (var7) {
                     SkyProgram var13 = upscale();
                     if (var13 != null && RawFramebufferUtil.bindDirect(var1)) {
                        GlStateManager._bindTexture(lowTex);
                        GL33.glBindSampler(0, samplerClamp);
                        GL20.glUseProgram(var13.id);
                        var13.set1i("uSource", 0);
                        drawTriangle();
                     }
                  }

                  GL33.glBindSampler(0, var12);
                  boolean var18 = true;
                  return true;
               }

               boolean var6 = false;
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private static void setUniforms(SkyProgram var0, String var1, int var2) {
      float[][] var3 = SkyShaders.colors();
      float[] var4 = var3[0];
      float[] var5 = var3[1];
      float[] var6 = SkyShaders.horizon(var1, var4, var5);
      tmpInv.get(mat4);
      var0.setMat4("uInvViewProj", mat4);
      var0.set1i("uNoise", 0);
      var0.set1f("uTime", (float)(animTime % 10000.0));
      var0.set3f("uColor1", lin(var4[0]), lin(var4[1]), lin(var4[2]));
      var0.set3f("uColor2", lin(var5[0]), lin(var5[1]), lin(var5[2]));
      var0.set1f("uIntensity", SkyShaders.c());
      var0.set1f("uScale", SkyShaders.d());
      var0.set1f("uStars", SkyShaders.e());
      var0.set1f("uBrightness", SkyShaders.b());
      var0.set3f("uHorizon", var6[0], var6[1], var6[2]);
      var0.set1f("uHorizonFog", SkyShaders.g());
      var0.set1f("uDirSign", dirSign);
      tmpCel.rotation((float)celestialAngle, CELESTIAL_AXIS).get(mat3);
      var0.setMat3("uCelestial", mat3);
      float var7 = Math.abs(projForPixel.m11());
      var0.set1f("uPixel", var7 > 1.0E-4F ? 2.0F / (var7 * var2) : 0.002F);
   }

   private static boolean computeMatrices() {
      if (!haveProjection) {
         return false;
      }
      Matrix4f var0 = levelProjection;

      projForPixel.set(var0);
      var0.mul(viewRotation, tmpVP);
      if (tmpVP.isFinite() && !(Math.abs(tmpVP.determinant()) < 1.0E-12F)) {
         tmpVP.invert(tmpInv);
         if (!tmpInv.isFinite()) {
            return false;
         } else {
            tmpInv.transform(0.0F, 0.0F, -1.0F, 1.0F, tmpA);
            tmpInv.transform(0.0F, 0.0F, 1.0F, 1.0F, tmpB);
            float var10000 = tmpB.x * tmpA.w - tmpA.x * tmpB.w;
            float var2 = tmpB.y * tmpA.w - tmpA.y * tmpB.w;
            float var3 = tmpB.z * tmpA.w - tmpA.z * tmpB.w;
            float var10001 = -viewRotation.m02();
            float var5 = -viewRotation.m12();
            float var6 = -viewRotation.m22();
            dirSign = var10000 * var10001 + var2 * var5 + var3 * var6 < 0.0F ? -1.0F : 1.0F;
            return true;
         }
      } else {
         return false;
      }
   }

   private static void tickClocks() {
      long var0 = System.nanoTime();
      double var2 = lastNanos == 0L ? 0.0 : (var0 - lastNanos) / 1.0E9;
      lastNanos = var0;
      var2 = Math.max(0.0, Math.min(var2, 0.1));
      animTime = animTime + var2 * SkyShaders.a();
      celestialAngle = (celestialAngle + var2 * SkyShaders.f() * 0.010471975511965976) % (Math.PI * 2);
   }

   private static float lin(float var0) {
      return (float)Math.pow(Math.max(var0, 0.0F), 2.2);
   }

   private static SkyProgram program(String var0) {
      SkyProgram var1 = programs.get(var0);
      if (var1 != null) {
         return var1;
      } else {
         try {
            var1 = SkyProgram.preset(var0);
            programs.put(var0, var1);
            return var1;
         } catch (Throwable var2) {
            failed.add(var0);
            return null;
         }
      }
   }

   private static SkyProgram upscale() {
      if (upscaleProgram == null && !upscaleFailed) {
         try {
            upscaleProgram = SkyProgram.upscale();
         } catch (Throwable var0) {
            upscaleFailed = true;
         }

         return upscaleProgram;
      } else {
         return upscaleProgram;
      }
   }

   private static boolean ensureCommon() {
      if (vao == 0) {
         vao = GL30.glGenVertexArrays();
         vbo = GL15.glGenBuffers();
         GL30.glBindVertexArray(vao);
         GL15.glBindBuffer(34962, vbo);
         GL15.glBufferData(34962, new float[]{-1.0F, -1.0F, 0.0F, 3.0F, -1.0F, 0.0F, -1.0F, 3.0F, 0.0F}, 35044);
         GL20.glEnableVertexAttribArray(0);
         GL20.glVertexAttribPointer(0, 3, 5126, false, 12, 0L);
         GL30.glBindVertexArray(0);
      }

      if (samplerRepeat == 0) {
         samplerRepeat = makeSampler(10497);
         samplerClamp = makeSampler(33071);
      }

      if (noiseTex == 0) {
         noiseTex = buildNoise();
      }

      return noiseTex != 0;
   }

   private static int makeSampler(int var0) {
      int var1 = GL33.glGenSamplers();
      GL33.glSamplerParameteri(var1, 10241, 9729);
      GL33.glSamplerParameteri(var1, 10240, 9729);
      GL33.glSamplerParameteri(var1, 10242, var0);
      GL33.glSamplerParameteri(var1, 10243, var0);
      return var1;
   }

   private static int buildNoise() {
      byte[] var1 = new byte[65536];
      byte[] var2 = new byte[65536];
      byte[] var3 = new byte[65536];
      int var4 = -1640531527;

      for (int var5 = 0; var5 < 65536; var5++) {
         int var15 = var4 ^ var4 << 13;
         int var16 = var15 ^ var15 >>> 17;
         int var17 = var16 ^ var16 << 5;
         var1[var5] = (byte)(var17 >>> 24);
         int var18 = var17 ^ var17 << 13;
         int var19 = var18 ^ var18 >>> 17;
         int var20 = var19 ^ var19 << 5;
         var2[var5] = (byte)(var20 >>> 24);
         int var21 = var20 ^ var20 << 13;
         int var22 = var21 ^ var21 >>> 17;
         var4 = var22 ^ var22 << 5;
         var3[var5] = (byte)(var4 >>> 24);
      }

      ByteBuffer var23 = MemoryUtil.memAlloc(262144);

      int var12;
      try {
         for (int var6 = 0; var6 < 256; var6++) {
            for (int var7 = 0; var7 < 256; var7++) {
               int var8 = var6 * 256 + var7;
               int var9 = (var6 - 17 & 0xFF) * 256 + (var7 - 37 & 0xFF);
               var23.put(var1[var8]).put(var1[var9]).put(var2[var8]).put(var3[var8]);
            }
         }

         var23.flip();
         int var24 = GL11.glGetInteger(35055);
         GL15.glBindBuffer(35052, 0);
         int var25 = GL11.glGetInteger(3314);
         int var26 = GL11.glGetInteger(3316);
         int var27 = GL11.glGetInteger(3315);
         int var10 = GL11.glGetInteger(3317);
         GL11.glPixelStorei(3314, 0);
         GL11.glPixelStorei(3316, 0);
         GL11.glPixelStorei(3315, 0);
         GL11.glPixelStorei(3317, 4);
         int var11 = GL11.glGenTextures();
         GlStateManager._activeTexture(33984);
         GlStateManager._bindTexture(var11);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 10497);
         GL11.glTexParameteri(3553, 10243, 10497);
         GL11.glTexParameteri(3553, 33085, 0);
         GL11.glTexImage2D(3553, 0, 32856, 256, 256, 0, 6408, 5121, var23);
         GL11.glPixelStorei(3314, var25);
         GL11.glPixelStorei(3316, var26);
         GL11.glPixelStorei(3315, var27);
         GL11.glPixelStorei(3317, var10);
         GL15.glBindBuffer(35052, var24);
         var12 = var11;
      } finally {
         MemoryUtil.memFree(var23);
      }

      return var12;
   }

   private static boolean ensureLowTarget(int var0, int var1) {
      if (lowFbo != 0 && lowW == var0 && lowH == var1) {
         return true;
      } else {
         if (lowTex == 0) {
            lowTex = GL11.glGenTextures();
         }

         GlStateManager._activeTexture(33984);
         GlStateManager._bindTexture(lowTex);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 33085, 0);
         int var2 = GL11.glGetInteger(35055);
         GL15.glBindBuffer(35052, 0);
         GL11.glTexImage2D(3553, 0, 34842, var0, var1, 0, 6408, 5126, (FloatBuffer)null);
         GL15.glBindBuffer(35052, var2);
         if (lowFbo == 0) {
            lowFbo = GL30.glGenFramebuffers();
         }

         GL30.glBindFramebuffer(36160, lowFbo);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, lowTex, 0);
         boolean var3 = GL30.glCheckFramebufferStatus(36160) == 36053;
         lowW = var3 ? var0 : 0;
         lowH = var3 ? var1 : 0;
         if (!var3) {
         }

         return var3;
      }
   }

   private static int boundSampler0() {
      GlStateManager._activeTexture(33984);
      return GL11.glGetInteger(35097);
   }

   private static void drawTriangle() {
      GL30.glBindVertexArray(vao);
      GL11.glDrawArrays(4, 0, 3);
      GL30.glBindVertexArray(0);
   }

   public static void dispose() {
      try {
         Iterator var0 = programs.values().iterator();

         while (var0.hasNext()) {
            ((SkyProgram)var0.next()).delete();
         }

         programs.clear();
         if (upscaleProgram != null) {
            upscaleProgram.delete();
            upscaleProgram = null;
         }

         if (noiseTex != 0) {
            GL11.glDeleteTextures(noiseTex);
            noiseTex = 0;
         }

         if (lowTex != 0) {
            GL11.glDeleteTextures(lowTex);
            lowTex = 0;
         }

         if (lowFbo != 0) {
            GL30.glDeleteFramebuffers(lowFbo);
            lowFbo = 0;
         }

         if (samplerRepeat != 0) {
            GL33.glDeleteSamplers(samplerRepeat);
            samplerRepeat = 0;
         }

         if (samplerClamp != 0) {
            GL33.glDeleteSamplers(samplerClamp);
            samplerClamp = 0;
         }

         if (vbo != 0) {
            GL15.glDeleteBuffers(vbo);
            vbo = 0;
         }

         if (vao != 0) {
            GL30.glDeleteVertexArrays(vao);
            vao = 0;
         }
      } catch (Throwable var1) {
      }
   }

   static {
      Hooks.bool0("SkyRenderer.wasActiveLastFrame", SkyShaderRenderer::wasActiveLastFrame);
      Hooks.bool0("SkyRenderer.isActiveThisFrame", SkyShaderRenderer::isActiveThisFrame);
      Hooks.act1("SkyRenderer.beginFrame", var0 -> {
         Object[] var1 = (Object[])var0;
         beginFrame((Matrix4fc)var1[0], (Camera)var1[1]);
      });
      Hooks.act1("SkyRenderer.captureProjection", var0 -> captureProjection((Matrix4fc)var0));
      Hooks.bool1("SkyRenderer.tryRender", var0 -> tryRender((Boolean)var0));
   }
}
