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
   private static int framebufferObjectId = 0;
   private static boolean loggedBadTexture = false;
   private static boolean loggedIncomplete = false;

   private RawFramebufferUtil() {
   }

   public static void copy(RenderTarget sourceTarget, RenderTarget destinationTarget, boolean copyDepth) {
      RenderSystem.assertOnRenderThread();
      if (isUsable(sourceTarget) && isUsable(destinationTarget)) {
         CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
         int copyWidth = Math.min(sourceTarget.width, destinationTarget.width);
         int copyHeight = Math.min(sourceTarget.height, destinationTarget.height);
         GpuTexture sourceColorTexture = sourceTarget.getColorTexture();
         GpuTexture destinationColorTexture = destinationTarget.getColorTexture();
         if (sourceColorTexture != null && destinationColorTexture != null) {
            commandEncoder.copyTextureToTexture(sourceColorTexture, destinationColorTexture, 0, 0, 0, 0, 0, copyWidth, copyHeight);
         }

         if (copyDepth) {
            GpuTexture sourceDepthTexture = sourceTarget.getDepthTexture();
            GpuTexture destinationDepthTexture = destinationTarget.getDepthTexture();
            if (sourceDepthTexture != null && destinationDepthTexture != null) {
               commandEncoder.copyTextureToTexture(sourceDepthTexture, destinationDepthTexture, 0, 0, 0, 0, 0, copyWidth, copyHeight);
            }
         }
      }
   }

   public static void clear(RenderTarget target) {
      RenderSystem.assertOnRenderThread();
      if (isUsable(target)) {
         CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
         GpuTexture colorTexture = target.getColorTexture();
         if (colorTexture != null && !colorTexture.isClosed()) {
            commandEncoder.clearColorTexture(colorTexture, 0);
         }
      }
   }

   public static void clearColorAndDepth(RenderTarget target) {
      RenderSystem.assertOnRenderThread();
      if (isUsable(target)) {
         CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
         GpuTexture colorTexture = target.getColorTexture();
         GpuTexture depthTexture = target.getDepthTexture();
         if (colorTexture != null && !colorTexture.isClosed()) {
            if (depthTexture != null && !depthTexture.isClosed()) {
               commandEncoder.clearColorAndDepthTextures(colorTexture, 0, depthTexture, 1.0);
            } else {
               commandEncoder.clearColorTexture(colorTexture, 0);
            }
         }
      }
   }

   public static boolean bindDirect(RenderTarget target) {
      RenderSystem.assertOnRenderThread();
      if (!isUsable(target)) {
         return false;
      } else {
         int previousDrawFramebuffer = GL11.glGetInteger(36006);
         int colorTextureId = getGlId(target.getColorTexture());
         GpuTexture depthTexture = target.getDepthTexture();
         int depthTextureId = depthTexture != null && !depthTexture.isClosed() ? getGlId(depthTexture) : 0;
         if (colorTextureId == 0 || !GL11.glIsTexture(colorTextureId) || depthTextureId != 0 && !GL11.glIsTexture(depthTextureId)) {
            if (!loggedBadTexture) {
               loggedBadTexture = true;
            }

            return false;
         } else {
            for (int attempt = 0; attempt < 2; attempt++) {
               ensureFbo();
               attach(colorTextureId, depthTextureId);
               if (GL30.glCheckFramebufferStatus(36160) == 36053) {
                  GL11.glDrawBuffer(36064);
                  GL11.glViewport(0, 0, target.width, target.height);
                  return true;
               }

               if (!loggedIncomplete) {
                  loggedIncomplete = true;
               }

               deleteFbo();
            }

            GL30.glBindFramebuffer(36160, GL30.glIsFramebuffer(previousDrawFramebuffer) ? previousDrawFramebuffer : 0);
            return false;
         }
      }
   }

   private static void attach(int colorTextureId, int depthTextureId) {
      GL30.glBindFramebuffer(36160, framebufferObjectId);
      GL30.glFramebufferTexture2D(36160, 36064, 3553, colorTextureId, 0);
      GL30.glFramebufferTexture2D(36160, 36096, 3553, depthTextureId, 0);
   }

   public static void invalidate() {
      if (framebufferObjectId != 0) {
         int previousDrawFramebuffer = GL11.glGetInteger(36006);
         int previousReadFramebuffer = GL11.glGetInteger(36010);
         GL30.glBindFramebuffer(36160, framebufferObjectId);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
         GL30.glFramebufferTexture2D(36160, 36096, 3553, 0, 0);
         GL30.glBindFramebuffer(36009, previousDrawFramebuffer == framebufferObjectId ? 0 : previousDrawFramebuffer);
         GL30.glBindFramebuffer(36008, previousReadFramebuffer == framebufferObjectId ? 0 : previousReadFramebuffer);
      }
   }

   public static void dispose() {
      deleteFbo();
   }

   private static void deleteFbo() {
      if (framebufferObjectId != 0) {
         if (GL11.glGetInteger(36006) == framebufferObjectId) {
            GL30.glBindFramebuffer(36009, 0);
         }

         if (GL11.glGetInteger(36010) == framebufferObjectId) {
            GL30.glBindFramebuffer(36008, 0);
         }

         GL30.glDeleteFramebuffers(framebufferObjectId);
         framebufferObjectId = 0;
      }
   }

   public static void unbind() {
      GL30.glBindFramebuffer(36160, 0);
   }

   public static int getColorTextureId(RenderTarget target) {
      return target == null ? 0 : getGlId(target.getColorTexture());
   }

   public static int getDepthTextureId(RenderTarget target) {
      return target == null ? 0 : getGlId(target.getDepthTexture());
   }

   private static boolean isUsable(RenderTarget target) {
      return target != null && target.width > 0 && target.height > 0 && target.getColorTexture() != null;
   }

   private static void ensureFbo() {
      if (framebufferObjectId == 0) {
         framebufferObjectId = GL30.glGenFramebuffers();
      }
   }

   public static int getGlId(GpuTexture texture) {
      if (texture == null || texture.isClosed()) {
         return 0;
      } else if (texture instanceof GlTexture glTexture) {
         return glTexture.glId();
      } else {
         try {
            Method glIdMethod = texture.getClass().getMethod("glId");
            return (Integer)glIdMethod.invoke(texture);
         } catch (Exception reflectionFailure) {
            return 0;
         }
      }
   }
}
