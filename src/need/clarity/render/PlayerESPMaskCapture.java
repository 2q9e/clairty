package need.clarity.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;

public final class PlayerESPMaskCapture {
   private static TextureTarget maskRenderTarget;

   private PlayerESPMaskCapture() {
   }

   public static boolean ensureFramebuffers() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.getWindow() != null) {
         int framebufferWidth = minecraft.getWindow().getWidth();
         int framebufferHeight = minecraft.getWindow().getHeight();
         if (framebufferWidth > 0 && framebufferHeight > 0) {
            if (maskRenderTarget == null || maskRenderTarget.width != framebufferWidth || maskRenderTarget.height != framebufferHeight) {
               if (maskRenderTarget != null) {
                  RawFramebufferUtil.invalidate();
                  maskRenderTarget.destroyBuffers();
               }

               String framebufferName = "clarity_esp_mask";
               TextureTarget newMaskFramebuffer = new TextureTarget(framebufferName, framebufferWidth, framebufferHeight, false);
               maskRenderTarget = newMaskFramebuffer;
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
      if (maskRenderTarget != null) {
         if (RawFramebufferUtil.bindDirect(maskRenderTarget)) {
            GLCompat.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
            GLCompat.clear(16384);
         }
      }
   }

   public static void beginMaskOverride(boolean fillPass) {
      if (maskRenderTarget != null) {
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

         RenderSystem.outputColorTextureOverride = maskRenderTarget.getColorTextureView();
         RenderSystem.outputDepthTextureOverride = null;
      }
   }

   public static void endMaskOverride() {
      RenderSystem.outputColorTextureOverride = null;
      RenderSystem.outputDepthTextureOverride = null;
   }

   public static TextureTarget getMaskFbo() {
      return maskRenderTarget;
   }

   public static void dispose() {
      if (maskRenderTarget != null) {
         RawFramebufferUtil.invalidate();
         maskRenderTarget.destroyBuffers();
         maskRenderTarget = null;
      }
   }
}
