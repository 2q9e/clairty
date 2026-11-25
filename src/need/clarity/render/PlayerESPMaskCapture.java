package need.clarity.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;

public final class PlayerESPMaskCapture {
   private static TextureTarget maskFbo;

   private PlayerESPMaskCapture() {
   }

   public static boolean ensureFramebuffers() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.getWindow() != null) {
         int framebufferWidth = minecraft.getWindow().getWidth();
         int framebufferHeight = minecraft.getWindow().getHeight();
         if (framebufferWidth > 0 && framebufferHeight > 0) {
            if (maskFbo == null || maskFbo.width != framebufferWidth || maskFbo.height != framebufferHeight) {
               if (maskFbo != null) {
                  RawFramebufferUtil.invalidate();
                  maskFbo.destroyBuffers();
               }

               String framebufferName = "clarity_esp_mask";
               TextureTarget newMaskFramebuffer = new TextureTarget(framebufferName, framebufferWidth, framebufferHeight, false);
               maskFbo = newMaskFramebuffer;
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void clearMask() {
      if (maskFbo != null) {
         if (RawFramebufferUtil.bindDirect(maskFbo)) {
            GLCompat.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
            GLCompat.clear(16384);
         }
      }
   }

   public static void beginMaskOverride(boolean fillPass) {
      if (maskFbo != null) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft != null && minecraft.renderBuffers() != null) {
            minecraft.renderBuffers().bufferSource().endBatch();
         }

         if (!fillPass) {
            RenderTarget mainRenderTarget;
            if (minecraft != null) {
               mainRenderTarget = minecraft.getMainRenderTarget();
            } else {
               mainRenderTarget = null;
            }

            if (mainRenderTarget != null) {
               RawFramebufferUtil.bindDirect(mainRenderTarget);
            }
         }

         RenderSystem.outputColorTextureOverride = maskFbo.getColorTextureView();
         RenderSystem.outputDepthTextureOverride = null;
      }
   }

   public static void endMaskOverride() {
      RenderSystem.outputColorTextureOverride = null;
      RenderSystem.outputDepthTextureOverride = null;
   }

   public static TextureTarget getMaskFbo() {
      return maskFbo;
   }

   public static void dispose() {
      if (maskFbo != null) {
         RawFramebufferUtil.invalidate();
         maskFbo.destroyBuffers();
         maskFbo = null;
      }
   }
}
