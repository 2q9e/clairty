package need.clarity.nvg;

import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryStack;

public final class ClarityDraw {
   public static final float[] BOUNDS = new float[4];

   private ClarityDraw() {
   }

   public static void fillRRect(long nanoVgContext, float x, float y, float width, float height, float radius, int argb) {
      try (MemoryStack stack = MemoryStack.stackPush()) {
         NVGColor fillColor = ClarityNvg.argb(argb, NVGColor.malloc(stack));
         NanoVG.nvgBeginPath(nanoVgContext);
         NanoVG.nvgRoundedRect(nanoVgContext, x, y, width, height, radius);
         NanoVG.nvgFillColor(nanoVgContext, fillColor);
         NanoVG.nvgFill(nanoVgContext);
      }
   }

   public static void fillRRect(long nanoVgContext, float x, float y, float width, float height, float radius, NVGColor fillColor) {
      NanoVG.nvgBeginPath(nanoVgContext);
      NanoVG.nvgRoundedRect(nanoVgContext, x, y, width, height, radius);
      NanoVG.nvgFillColor(nanoVgContext, fillColor);
      NanoVG.nvgFill(nanoVgContext);
   }

   public static void fillRRectVarying(
      long nanoVgContext,
      float x,
      float y,
      float width,
      float height,
      float topLeftRadius,
      float topRightRadius,
      float bottomRightRadius,
      float bottomLeftRadius,
      int argb
   ) {
      try (MemoryStack stack = MemoryStack.stackPush()) {
         NVGColor fillColor = ClarityNvg.argb(argb, NVGColor.malloc(stack));
         NanoVG.nvgBeginPath(nanoVgContext);
         NanoVG.nvgRoundedRectVarying(
            nanoVgContext, x, y, width, height, topLeftRadius, topRightRadius, bottomRightRadius, bottomLeftRadius
         );
         NanoVG.nvgFillColor(nanoVgContext, fillColor);
         NanoVG.nvgFill(nanoVgContext);
      }
   }

   public static void fillRRectVaryingLinear(
      long nanoVgContext,
      float x,
      float y,
      float width,
      float height,
      float topLeftRadius,
      float topRightRadius,
      float bottomRightRadius,
      float bottomLeftRadius,
      float gradientStartX,
      float gradientStartY,
      float gradientEndX,
      float gradientEndY,
      int startArgb,
      int endArgb
   ) {
      try (MemoryStack stack = MemoryStack.stackPush()) {
         NVGColor gradientColor = NVGColor.malloc(stack);
         NVGPaint gradientPaint = NVGPaint.malloc(stack);
         NanoVG.nvgBeginPath(nanoVgContext);
         NanoVG.nvgRoundedRectVarying(
            nanoVgContext, x, y, width, height, topLeftRadius, topRightRadius, bottomRightRadius, bottomLeftRadius
         );
         NVGColor startColor = ClarityNvg.argb(startArgb, gradientColor);
         NVGColor endColor = ClarityNvg.argb(endArgb, gradientColor);
         NanoVG.nvgLinearGradient(
            nanoVgContext, gradientStartX, gradientStartY, gradientEndX, gradientEndY, startColor, endColor, gradientPaint
         );
         NanoVG.nvgFillPaint(nanoVgContext, gradientPaint);
         NanoVG.nvgFill(nanoVgContext);
      }
   }

   public static void fillRRectLinear(
      long nanoVgContext,
      float x,
      float y,
      float width,
      float height,
      float radius,
      float gradientStartX,
      float gradientStartY,
      float gradientEndX,
      float gradientEndY,
      int startArgb,
      int endArgb
   ) {
      try (MemoryStack stack = MemoryStack.stackPush()) {
         NVGColor gradientColor = NVGColor.malloc(stack);
         NVGPaint gradientPaint = NVGPaint.malloc(stack);
         NanoVG.nvgBeginPath(nanoVgContext);
         NanoVG.nvgRoundedRect(nanoVgContext, x, y, width, height, radius);
         NVGColor startColor = ClarityNvg.argb(startArgb, gradientColor);
         NVGColor endColor = ClarityNvg.argb(endArgb, gradientColor);
         NanoVG.nvgLinearGradient(
            nanoVgContext, gradientStartX, gradientStartY, gradientEndX, gradientEndY, startColor, endColor, gradientPaint
         );
         NanoVG.nvgFillPaint(nanoVgContext, gradientPaint);
         NanoVG.nvgFill(nanoVgContext);
      }
   }

   public static void strokeRRect(
      long nanoVgContext, float x, float y, float width, float height, float radius, float lineWidth, int argb
   ) {
      try (MemoryStack stack = MemoryStack.stackPush()) {
         NVGColor strokeColor = NVGColor.malloc(stack);
         float halfLineWidth = lineWidth * 0.5F;
         NanoVG.nvgBeginPath(nanoVgContext);
         NanoVG.nvgRoundedRect(
            nanoVgContext,
            x + halfLineWidth,
            y + halfLineWidth,
            width - lineWidth,
            height - lineWidth,
            Math.max(0.0F, radius - halfLineWidth)
         );
         NanoVG.nvgStrokeColor(nanoVgContext, ClarityNvg.argb(argb, strokeColor));
         NanoVG.nvgStrokeWidth(nanoVgContext, lineWidth);
         NanoVG.nvgStroke(nanoVgContext);
      }
   }

   public static void edgeHighlight(
      long nanoVgContext, float x, float y, float width, float height, boolean leftEdge, float opacity
   ) {
      try (MemoryStack stack = MemoryStack.stackPush()) {
         NVGColor highlightColor = NVGColor.malloc(stack);
         NanoVG.nvgBeginPath(nanoVgContext);
         if (leftEdge) {
            NanoVG.nvgMoveTo(nanoVgContext, x + 0.75F, y + 1.0F);
            NanoVG.nvgLineTo(nanoVgContext, x + 0.75F, y + height - 1.0F);
         } else {
            NanoVG.nvgMoveTo(nanoVgContext, x + width - 0.75F, y + 1.0F);
            NanoVG.nvgLineTo(nanoVgContext, x + width - 0.75F, y + height - 1.0F);
         }

         NanoVG.nvgStrokeColor(nanoVgContext, ClarityNvg.white(opacity, highlightColor));
         NanoVG.nvgStrokeWidth(nanoVgContext, 1.0F);
         NanoVG.nvgStroke(nanoVgContext);
      }
   }

   public static void textOutlined(
      long nanoVgContext,
      String fontFace,
      float fontSize,
      float letterSpacing,
      int textAlign,
      float x,
      float y,
      String value,
      int textArgb,
      int outlineArgb,
      float outlineRadius
   ) {
      if (outlineRadius <= 0.0F) {
         text(nanoVgContext, fontFace, fontSize, letterSpacing, textArgb, textAlign, x, y, value);
         return;
      }

      try (MemoryStack stack = MemoryStack.stackPush()) {
         NVGColor outlineColor = ClarityNvg.argb(outlineArgb, NVGColor.malloc(stack));
         NanoVG.nvgFontFace(nanoVgContext, fontFace);
         NanoVG.nvgFontSize(nanoVgContext, fontSize);
         NanoVG.nvgTextLetterSpacing(nanoVgContext, letterSpacing);
         NanoVG.nvgTextAlign(nanoVgContext, textAlign);
         NanoVG.nvgFillColor(nanoVgContext, outlineColor);

         for (int xOffset = -1; xOffset <= 1; xOffset++) {
            for (int yOffset = -1; yOffset <= 1; yOffset++) {
               if (xOffset != 0 || yOffset != 0) {
                  NanoVG.nvgText(nanoVgContext, x + xOffset * outlineRadius, y + yOffset * outlineRadius, value);
               }
            }
         }
      }

      text(nanoVgContext, fontFace, fontSize, letterSpacing, textArgb, textAlign, x, y, value);
   }

   public static void panel(
      long nanoVgContext,
      float x,
      float y,
      float width,
      float height,
      float radius,
      int topArgb,
      int bottomArgb,
      int borderArgb,
      float borderWidth
   ) {
      fillRRectLinear(nanoVgContext, x, y, width, height, radius, x, y, x, y + height, topArgb, bottomArgb);
      if (borderWidth > 0.0F) {
         strokeRRect(nanoVgContext, x, y, width, height, radius, borderWidth, borderArgb);
      }
   }

   public static void topHighlight(long nanoVgContext, float x, float y, float width, float height, float radius, int argb) {
      float horizontalInset = Math.max(2.0F, radius * 0.7F);
      fillRRect(nanoVgContext, x + horizontalInset, y + 1.0F, Math.max(1.0F, width - horizontalInset * 2.0F), 1.0F, 0.5F, argb);
   }

   public static void bottomShadow(long nanoVgContext, float x, float y, float width, float height, float radius, int argb) {
      float horizontalInset = Math.max(2.0F, radius * 0.7F);
      fillRRect(
         nanoVgContext,
         x + horizontalInset,
         y + height - 2.0F,
         Math.max(1.0F, width - horizontalInset * 2.0F),
         1.0F,
         0.5F,
         argb
      );
   }

   public static float text(
      long nanoVgContext,
      String fontFace,
      float fontSize,
      float letterSpacing,
      NVGColor fillColor,
      int textAlign,
      float x,
      float y,
      String value
   ) {
      NanoVG.nvgFontFace(nanoVgContext, fontFace);
      NanoVG.nvgFontSize(nanoVgContext, fontSize);
      NanoVG.nvgTextLetterSpacing(nanoVgContext, letterSpacing);
      NanoVG.nvgTextAlign(nanoVgContext, textAlign);
      NanoVG.nvgFillColor(nanoVgContext, fillColor);
      return NanoVG.nvgText(nanoVgContext, x, y, value);
   }

   public static float text(
      long nanoVgContext,
      String fontFace,
      float fontSize,
      float letterSpacing,
      int textArgb,
      int textAlign,
      float x,
      float y,
      String value
   ) {
      try (MemoryStack stack = MemoryStack.stackPush()) {
         NVGColor fillColor = ClarityNvg.argb(textArgb, NVGColor.malloc(stack));
         NanoVG.nvgFontFace(nanoVgContext, fontFace);
         NanoVG.nvgFontSize(nanoVgContext, fontSize);
         NanoVG.nvgTextLetterSpacing(nanoVgContext, letterSpacing);
         NanoVG.nvgTextAlign(nanoVgContext, textAlign);
         NanoVG.nvgFillColor(nanoVgContext, fillColor);
         return NanoVG.nvgText(nanoVgContext, x, y, value);
      }
   }

   public static float textWidth(long nanoVgContext, String fontFace, float fontSize, float letterSpacing, String value) {
      NanoVG.nvgFontFace(nanoVgContext, fontFace);
      NanoVG.nvgFontSize(nanoVgContext, fontSize);
      NanoVG.nvgTextLetterSpacing(nanoVgContext, letterSpacing);
      NanoVG.nvgTextAlign(nanoVgContext, 9);
      return NanoVG.nvgTextBounds(nanoVgContext, 0.0F, 0.0F, value, BOUNDS);
   }

   public static void hudText(long nanoVgContext, float fontSize, int textArgb, int textAlign, float x, float y, String value) {
      text(nanoVgContext, "inter-sb", fontSize, 0.0F, textArgb, textAlign, x, y, value);
   }
}
