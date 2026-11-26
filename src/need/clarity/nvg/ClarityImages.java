package need.clarity.nvg;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.BufferUtils;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

public final class ClarityImages {
   private static final Map<String, Integer> CACHE;

   private ClarityImages() {
   }

   public static int get(long nanoVgContext, String imageName) {
      Integer cachedImageId = CACHE.get(imageName);
      if (cachedImageId != null) {
         return cachedImageId;
      } else {
         int imageId = 0;

         try (InputStream imageStream = ClarityImages.class.getResourceAsStream("/assets/clarity/textures/fx/" + imageName + ".png")) {
            if (imageStream != null) {
               byte[] imageBytes = imageStream.readAllBytes();
               ByteBuffer imageBuffer = BufferUtils.createByteBuffer(imageBytes.length);
               imageBuffer.put(imageBytes).flip();
               imageId = NanoVG.nvgCreateImageMem(nanoVgContext, 1, imageBuffer);
            }
         } catch (Throwable imageLoadFailure) {
         }

         CACHE.put(imageName, imageId);
         return imageId;
      }
   }

   public static void clear() {
      CACHE.clear();
   }

   public static void draw(long nanoVgContext, int imageId, float x, float y, float size, float rotation, int argbColor) {
      if (imageId > 0) {
         float alpha = (argbColor >>> 24 & 0xFF) / 255.0F;
         float red = (argbColor >>> 16 & 0xFF) / 255.0F;
         float green = (argbColor >>> 8 & 0xFF) / 255.0F;
         float blue = (argbColor & 0xFF) / 255.0F;
         float halfSize = size * 0.5F;
         MemoryStack memoryStack = MemoryStack.stackPush();

         try {
            NVGPaint imagePaint = NVGPaint.malloc(memoryStack);
            NanoVG.nvgSave(nanoVgContext);
            NanoVG.nvgTranslate(nanoVgContext, x, y);
            NanoVG.nvgRotate(nanoVgContext, rotation);
            NanoVG.nvgImagePattern(nanoVgContext, halfSize, halfSize, size, size, 0.0F, imageId, 1.0F, imagePaint);
            imagePaint.innerColor().r(red).g(green).b(blue).a(alpha);
            imagePaint.outerColor().r(red).g(green).b(blue).a(alpha);
            NanoVG.nvgBeginPath(nanoVgContext);
            NanoVG.nvgRect(nanoVgContext, halfSize, halfSize, size, size);
            NanoVG.nvgFillPaint(nanoVgContext, imagePaint);
            NanoVG.nvgFill(nanoVgContext);
            NanoVG.nvgRestore(nanoVgContext);
         } catch (Throwable drawFailure) {
            if (memoryStack != null) {
               try {
                  memoryStack.close();
               } catch (Throwable stackCloseFailure) {
                  drawFailure.addSuppressed(stackCloseFailure);
               }
            }

            throw drawFailure;
         }

         if (memoryStack != null) {
            memoryStack.close();
         }
      }
   }

   static {
      HashMap<String, Integer> imageCache = new HashMap<>();
      CACHE = imageCache;
   }
}
