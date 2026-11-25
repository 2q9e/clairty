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
      Minecraft var6 = Minecraft.getInstance();
      if (var6 != null && var6.getWindow() != null) {
         int var7 = var6.getWindow().getWidth();
         int var8 = var6.getWindow().getHeight();
         if (var7 > 0 && var8 > 0) {
            if (maskFbo == null || maskFbo.width != var7 || maskFbo.height != var8) {
               if (maskFbo != null) {
                  RawFramebufferUtil.invalidate();
                  maskFbo.destroyBuffers();
               }

               String var2 = "clarity_esp_mask";
               TextureTarget var29 = new TextureTarget(var2, var7, var8, false);
               maskFbo = var29;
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

   public static void beginMaskOverride(boolean var0) {
      if (maskFbo != null) {
         Minecraft var2 = Minecraft.getInstance();
         if (var2 != null && var2.renderBuffers() != null) {
            var2.renderBuffers().bufferSource().endBatch();
         }

         if (!var0) {
            RenderTarget var20;
            if (var2 != null) {
               var20 = var2.getMainRenderTarget();
            } else {
               var20 = null;
            }

            if (var20 != null) {
               RawFramebufferUtil.bindDirect(var20);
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
