package need.clarity.render;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import java.lang.reflect.Method;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class RawFramebufferUtil {
   private static int fbo = 0;
   private static boolean loggedBadTexture = false;
   private static boolean loggedIncomplete = false;

   private RawFramebufferUtil() {
   }

   public static void copy(RenderTarget var0, RenderTarget var1, boolean var2) {
      RenderSystem.assertOnRenderThread();
      if (isUsable(var0) && isUsable(var1)) {
         CommandEncoder var4 = RenderSystem.getDevice().createCommandEncoder();
         int var5 = Math.min(var0.width, var1.width);
         int var6 = Math.min(var0.height, var1.height);
         GpuTexture var7 = var0.getColorTexture();
         GpuTexture var8 = var1.getColorTexture();
         if (var7 != null && var8 != null) {
            var4.copyTextureToTexture(var7, var8, 0, 0, 0, 0, 0, var5, var6);
         }

         if (var2) {
            GpuTexture var9 = var0.getDepthTexture();
            GpuTexture var10 = var1.getDepthTexture();
            if (var9 != null && var10 != null) {
               var4.copyTextureToTexture(var9, var10, 0, 0, 0, 0, 0, var5, var6);
            }
         }
      }
   }

   public static void clear(RenderTarget var0) {
      RenderSystem.assertOnRenderThread();
      if (isUsable(var0)) {
         CommandEncoder var2 = RenderSystem.getDevice().createCommandEncoder();
         GpuTexture var3 = var0.getColorTexture();
         if (var3 != null && !var3.isClosed()) {
            var2.clearColorTexture(var3, 0);
         }
      }
   }

   public static void clearColorAndDepth(RenderTarget var0) {
      RenderSystem.assertOnRenderThread();
      if (isUsable(var0)) {
         CommandEncoder var2 = RenderSystem.getDevice().createCommandEncoder();
         GpuTexture var3 = var0.getColorTexture();
         GpuTexture var4 = var0.getDepthTexture();
         if (var3 != null && !var3.isClosed()) {
            if (var4 != null && !var4.isClosed()) {
               var2.clearColorAndDepthTextures(var3, 0, var4, 1.0);
            } else {
               var2.clearColorTexture(var3, 0);
            }
         }
      }
   }

   public static boolean bindDirect(RenderTarget var0) {
      RenderSystem.assertOnRenderThread();
      if (!isUsable(var0)) {
         return false;
      } else {
         int var1 = GL11.glGetInteger(36006);
         int var3 = getGlId(var0.getColorTexture());
         GpuTexture var4 = var0.getDepthTexture();
         int var5 = var4 != null && !var4.isClosed() ? getGlId(var4) : 0;
         if (var3 == 0 || !GL11.glIsTexture(var3) || var5 != 0 && !GL11.glIsTexture(var5)) {
            if (!loggedBadTexture) {
               loggedBadTexture = true;
            }

            return false;
         } else {
            for (int var6 = 0; var6 < 2; var6++) {
               ensureFbo();
               attach(var3, var5);
               if (GL30.glCheckFramebufferStatus(36160) == 36053) {
                  GL11.glDrawBuffer(36064);
                  GL11.glViewport(0, 0, var0.width, var0.height);
                  return true;
               }

               if (!loggedIncomplete) {
                  loggedIncomplete = true;
               }

               deleteFbo();
            }

            GL30.glBindFramebuffer(36160, GL30.glIsFramebuffer(var1) ? var1 : 0);
            return false;
         }
      }
   }

   private static void attach(int var0, int var1) {
      GL30.glBindFramebuffer(36160, fbo);
      GL30.glFramebufferTexture2D(36160, 36064, 3553, var0, 0);
      GL30.glFramebufferTexture2D(36160, 36096, 3553, var1, 0);
   }

   public static void invalidate() {
      if (fbo != 0) {
         int var0 = GL11.glGetInteger(36006);
         int var1 = GL11.glGetInteger(36010);
         GL30.glBindFramebuffer(36160, fbo);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
         GL30.glFramebufferTexture2D(36160, 36096, 3553, 0, 0);
         GL30.glBindFramebuffer(36009, var0 == fbo ? 0 : var0);
         GL30.glBindFramebuffer(36008, var1 == fbo ? 0 : var1);
      }
   }

   public static void dispose() {
      deleteFbo();
   }

   private static void deleteFbo() {
      if (fbo != 0) {
         if (GL11.glGetInteger(36006) == fbo) {
            GL30.glBindFramebuffer(36009, 0);
         }

         if (GL11.glGetInteger(36010) == fbo) {
            GL30.glBindFramebuffer(36008, 0);
         }

         GL30.glDeleteFramebuffers(fbo);
         fbo = 0;
      }
   }

   public static void unbind() {
      GL30.glBindFramebuffer(36160, 0);
   }

   public static int getColorTextureId(RenderTarget var0) {
      return var0 == null ? 0 : getGlId(var0.getColorTexture());
   }

   public static int getDepthTextureId(RenderTarget var0) {
      return var0 == null ? 0 : getGlId(var0.getDepthTexture());
   }

   private static boolean isUsable(RenderTarget var0) {
      return var0 != null && var0.width > 0 && var0.height > 0 && var0.getColorTexture() != null;
   }

   private static void ensureFbo() {
      if (fbo == 0) {
         fbo = GL30.glGenFramebuffers();
      }
   }

   public static int getGlId(GpuTexture var0) {
      if (var0 == null || var0.isClosed()) {
         return 0;
      } else if (var0 instanceof GlTexture var3) {
         return var3.glId();
      } else {
         try {
            Method var1 = var0.getClass().getMethod("glId");
            return (Integer)var1.invoke(var0);
         } catch (Exception var2) {
            return 0;
         }
      }
   }
}
