package need.clarity.nvg;

import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

public final class ClarityDraw {
   public static final float[] BOUNDS = new float[4];

   private ClarityDraw() {
   }

   public static void fillRRect(long var0, float var2, float var3, float var4, float var5, float var6, int var7) {
      MemoryStack var15 = MemoryStack.stackPush();

      try {
         NVGColor var10000 = NVGColor.malloc(var15);
         NanoVG.nvgBeginPath(var0);
         NanoVG.nvgRoundedRect(var0, var2, var3, var4, var5, var6);
         NVGColor var38 = var10000;
         NVGColor var37 = ClarityNvg.argb(var7, var38);
         NanoVG.nvgFillColor(var0, var37);
         NanoVG.nvgFill(var0);
      } catch (Throwable var41) {
         if (var15 != null) {
            try {
               var15.close();
            } catch (Throwable var40) {
               var41.addSuppressed(var40);
            }
         }

         throw var41;
      }

      if (var15 != null) {
         var15.close();
      }
   }

   public static void fillRRect(long var0, float var2, float var3, float var4, float var5, float var6, NVGColor var7) {
      NanoVG.nvgBeginPath(var0);
      NanoVG.nvgRoundedRect(var0, var2, var3, var4, var5, var6);
      NanoVG.nvgFillColor(var0, var7);
      NanoVG.nvgFill(var0);
   }

   public static void fillRRectVarying(long var0, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, int var10) {
      MemoryStack var21 = MemoryStack.stackPush();

      try {
         NVGColor var10000 = NVGColor.malloc(var21);
         NanoVG.nvgBeginPath(var0);
         NanoVG.nvgRoundedRectVarying(var0, var2, var3, var4, var5, var6, var7, var8, var9);
         NVGColor var44 = var10000;
         NVGColor var43 = ClarityNvg.argb(var10, var44);
         NanoVG.nvgFillColor(var0, var43);
         NanoVG.nvgFill(var0);
      } catch (Throwable var47) {
         if (var21 != null) {
            try {
               var21.close();
            } catch (Throwable var46) {
               var47.addSuppressed(var46);
            }
         }

         throw var47;
      }

      if (var21 != null) {
         var21.close();
      }
   }

   public static void fillRRectVaryingLinear(
      long var0,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      int var14,
      int var15
   ) {
      MemoryStack var26 = MemoryStack.stackPush();

      try {
         NVGColor var28;
         NVGColor var10000 = var28 = NVGColor.malloc(var26);
         NVGPaint var29 = NVGPaint.malloc(var26);
         NanoVG.nvgBeginPath(var0);
         NanoVG.nvgRoundedRectVarying(var0, var2, var3, var4, var5, var6, var7, var8, var9);
         NVGColor var62 = var10000;
         NVGColor var61 = ClarityNvg.argb(var14, var62);
         NVGColor var64 = ClarityNvg.argb(var15, var28);
         NanoVG.nvgLinearGradient(var0, var10, var11, var12, var13, var61, var64, var29);
         NanoVG.nvgFillPaint(var0, var29);
         NanoVG.nvgFill(var0);
      } catch (Throwable var69) {
         if (var26 != null) {
            try {
               var26.close();
            } catch (Throwable var68) {
               var69.addSuppressed(var68);
            }
         }

         throw var69;
      }

      if (var26 != null) {
         var26.close();
      }
   }

   public static void fillRRectLinear(
      long var0, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, int var11, int var12
   ) {
      MemoryStack var22 = MemoryStack.stackPush();

      try {
         NVGColor var24;
         NVGColor var10000 = var24 = NVGColor.malloc(var22);
         NVGPaint var25 = NVGPaint.malloc(var22);
         NanoVG.nvgBeginPath(var0);
         NanoVG.nvgRoundedRect(var0, var2, var3, var4, var5, var6);
         NVGColor var20 = var10000;
         NVGColor var57 = ClarityNvg.argb(var11, var20);
         NVGColor var59 = ClarityNvg.argb(var12, var24);
         NanoVG.nvgLinearGradient(var0, var7, var8, var9, var10, var57, var59, var25);
         NanoVG.nvgFillPaint(var0, var25);
         NanoVG.nvgFill(var0);
      } catch (Throwable var64) {
         if (var22 != null) {
            try {
               var22.close();
            } catch (Throwable var63) {
               var64.addSuppressed(var63);
            }
         }

         throw var64;
      }

      if (var22 != null) {
         var22.close();
      }
   }

   public static void strokeRRect(long var0, float var2, float var3, float var4, float var5, float var6, float var7, int var8) {
      MemoryStack var18 = MemoryStack.stackPush();

      try {
         NVGColor var19 = NVGColor.malloc(var18);
         float var20 = var7 * 0.5F;
         NanoVG.nvgBeginPath(var0);
         NanoVG.nvgRoundedRect(var0, var2 + var20, var3 + var20, var4 - var7, var5 - var7, Math.max(0.0F, var6 - var20));
         NanoVG.nvgStrokeColor(var0, ClarityNvg.argb(var8, var19));
         NanoVG.nvgStrokeWidth(var0, var7);
         NanoVG.nvgStroke(var0);
      } catch (Throwable var61) {
         if (var18 != null) {
            try {
               var18.close();
            } catch (Throwable var60) {
               var61.addSuppressed(var60);
            }
         }

         throw var61;
      }

      if (var18 != null) {
         var18.close();
      }
   }

   public static void edgeHighlight(long var0, float var2, float var3, float var4, float var5, boolean var6, float var7) {
      MemoryStack var13 = MemoryStack.stackPush();

      try {
         NVGColor var14 = NVGColor.malloc(var13);
         NanoVG.nvgBeginPath(var0);
         if (var6) {
            NanoVG.nvgMoveTo(var0, var2 + 0.75F, var3 + 1.0F);
            NanoVG.nvgLineTo(var0, var2 + 0.75F, var3 + var5 - 1.0F);
         } else {
            NanoVG.nvgMoveTo(var0, var2 + var4 - 0.75F, var3 + 1.0F);
            NanoVG.nvgLineTo(var0, var2 + var4 - 0.75F, var3 + var5 - 1.0F);
         }

         NanoVG.nvgStrokeColor(var0, ClarityNvg.white(var7, var14));
         NanoVG.nvgStrokeWidth(var0, 1.0F);
         NanoVG.nvgStroke(var0);
      } catch (Throwable var78) {
         if (var13 != null) {
            try {
               var13.close();
            } catch (Throwable var77) {
               var78.addSuppressed(var77);
            }
         }

         throw var78;
      }

      if (var13 != null) {
         var13.close();
      }
   }

   public static void textOutlined(
      long var0, String var2, float var3, float var4, int var5, float var6, float var7, String var8, int var9, int var10, float var11
   ) {
      if (var11 <= 0.0F) {
         text(var0, var2, var3, var4, var9, var5, var6, var7, var8);
      } else {
         MemoryStack var22 = MemoryStack.stackPush();

         try {
            NVGColor var10000 = NVGColor.malloc(var22);
            NanoVG.nvgFontFace(var0, var2);
            NanoVG.nvgFontSize(var0, var3);
            NanoVG.nvgTextLetterSpacing(var0, var4);
            NanoVG.nvgTextAlign(var0, var5);
            NVGColor var75 = var10000;
            NVGColor var71 = ClarityNvg.argb(var10, var75);
            NanoVG.nvgFillColor(var0, var71);

            for (int var24 = -1; var24 <= 1; var24++) {
               for (int var25 = -1; var25 <= 1; var25++) {
                  if (var24 != 0 || var25 != 0) {
                     NanoVG.nvgText(var0, var6 + var24 * var11, var7 + var25 * var11, var8);
                  }
               }
            }
         } catch (Throwable var97) {
            if (var22 != null) {
               try {
                  var22.close();
               } catch (Throwable var96) {
                  var97.addSuppressed(var96);
               }
            }

            throw var97;
         }

         if (var22 != null) {
            var22.close();
         }

         text(var0, var2, var3, var4, var9, var5, var6, var7, var8);
      }
   }

   public static void panel(long var0, float var2, float var3, float var4, float var5, float var6, int var7, int var8, int var9, float var10) {
      fillRRectLinear(var0, var2, var3, var4, var5, var6, var2, var3, var2, var3 + var5, var7, var8);
      if (var10 > 0.0F) {
         strokeRRect(var0, var2, var3, var4, var5, var6, var10, var9);
      }
   }

   public static void topHighlight(long var0, float var2, float var3, float var4, float var5, float var6, int var7) {
      float var16 = Math.max(2.0F, var6 * 0.7F);
      fillRRect(var0, var2 + var16, var3 + 1.0F, Math.max(1.0F, var4 - var16 * 2.0F), 1.0F, 0.5F, var7);
   }

   public static void bottomShadow(long var0, float var2, float var3, float var4, float var5, float var6, int var7) {
      float var16 = Math.max(2.0F, var6 * 0.7F);
      fillRRect(var0, var2 + var16, var3 + var5 - 2.0F, Math.max(1.0F, var4 - var16 * 2.0F), 1.0F, 0.5F, var7);
   }

   public static float text(long var0, String var2, float var3, float var4, NVGColor var5, int var6, float var7, float var8, String var9) {
      NanoVG.nvgFontFace(var0, var2);
      NanoVG.nvgFontSize(var0, var3);
      NanoVG.nvgTextLetterSpacing(var0, var4);
      NanoVG.nvgTextAlign(var0, var6);
      NanoVG.nvgFillColor(var0, var5);
      return NanoVG.nvgText(var0, var7, var8, var9);
   }

   public static float text(long var0, String var2, float var3, float var4, int var5, int var6, float var7, float var8, String var9) {
      MemoryStack var15 = MemoryStack.stackPush();

      float var17;
      try {
         NVGColor var10000 = NVGColor.malloc(var15);
         NanoVG.nvgFontFace(var0, var2);
         NanoVG.nvgFontSize(var0, var3);
         NanoVG.nvgTextLetterSpacing(var0, var4);
         NanoVG.nvgTextAlign(var0, var6);
         NVGColor var13 = var10000;
         NVGColor var46 = ClarityNvg.argb(var5, var13);
         NanoVG.nvgFillColor(var0, var46);
         var17 = NanoVG.nvgText(var0, var7, var8, var9);
      } catch (Throwable var52) {
         if (var15 != null) {
            try {
               var15.close();
            } catch (Throwable var51) {
               var52.addSuppressed(var51);
            }
         }

         throw var52;
      }

      if (var15 != null) {
         var15.close();
      }

      return var17;
   }

   public static float textWidth(long var0, String var2, float var3, float var4, String var5) {
      NanoVG.nvgFontFace(var0, var2);
      NanoVG.nvgFontSize(var0, var3);
      NanoVG.nvgTextLetterSpacing(var0, var4);
      NanoVG.nvgTextAlign(var0, 9);
      return NanoVG.nvgTextBounds(var0, 0.0F, 0.0F, var5, BOUNDS);
   }

   public static void hudText(long var0, float var2, int var3, int var4, float var5, float var6, String var7) {
      text(var0, "inter-sb", var2, 0.0F, var3, var4, var5, var6, var7);
   }
}
