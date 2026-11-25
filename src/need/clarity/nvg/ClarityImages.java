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

   public static int get(long var0, String var2) {
      Integer var7 = CACHE.get(var2);
      if (var7 != null) {
         return var7;
      } else {
         int var8 = 0;

         try (InputStream var9 = ClarityImages.class.getResourceAsStream("/assets/clarity/textures/fx/" + var2 + ".png")) {
            if (var9 != null) {
               byte[] var10 = var9.readAllBytes();
               ByteBuffer var11 = BufferUtils.createByteBuffer(var10.length);
               var11.put(var10).flip();
               var8 = NanoVG.nvgCreateImageMem(var0, 1, var11);
            }
         } catch (Throwable var56) {
         }

         CACHE.put(var2, var8);
         return var8;
      }
   }

   public static void clear() {
      CACHE.clear();
   }

   public static void draw(long var0, int var2, float var3, float var4, float var5, float var6, int var7) {
      if (var2 > 0) {
         float var18 = (var7 >>> 24 & 0xFF) / 255.0F;
         float var19 = (var7 >>> 16 & 0xFF) / 255.0F;
         float var20 = (var7 >>> 8 & 0xFF) / 255.0F;
         float var21 = (var7 & 0xFF) / 255.0F;
         float var22 = var5 * 0.5F;
         MemoryStack var23 = MemoryStack.stackPush();

         try {
            NVGPaint var24 = NVGPaint.malloc(var23);
            NanoVG.nvgSave(var0);
            NanoVG.nvgTranslate(var0, var3, var4);
            NanoVG.nvgRotate(var0, var6);
            NanoVG.nvgImagePattern(var0, var22, var22, var5, var5, 0.0F, var2, 1.0F, var24);
            var24.innerColor().r(var19).g(var20).b(var21).a(var18);
            var24.outerColor().r(var19).g(var20).b(var21).a(var18);
            NanoVG.nvgBeginPath(var0);
            NanoVG.nvgRect(var0, var22, var22, var5, var5);
            NanoVG.nvgFillPaint(var0, var24);
            NanoVG.nvgFill(var0);
            NanoVG.nvgRestore(var0);
         } catch (Throwable var119) {
            if (var23 != null) {
               try {
                  var23.close();
               } catch (Throwable var118) {
                  var119.addSuppressed(var118);
               }
            }

            throw var119;
         }

         if (var23 != null) {
            var23.close();
         }
      }
   }

   static {
      HashMap var0 = new HashMap();
      CACHE = var0;
   }
}
