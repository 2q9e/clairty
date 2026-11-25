package need.clarity.clickgui;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import org.lwjgl.BufferUtils;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;

public final class NvgCanvas implements Canvas {
   private final long vg;
   private final NVGColor c1 = NVGColor.create();
   private final NVGColor c2 = NVGColor.create();
   private final NVGPaint paint = NVGPaint.create();
   private final Deque<Float> alphaStack = new ArrayDeque<>();
   private final float[] xf = new float[6];
   private float alpha = 1.0F;
   private int fbW;
   private int fbH;
   private int glassImg = 0;
   private int glassTex = 0;
   private int glassW = 0;
   private int glassH = 0;
   private boolean crisp = true;
   private int snapImg = 0;
   private int snapTex = 0;
   private int snapW = 0;
   private int snapH = 0;
   private int glassSrcTex;
   private int glassSrcW;
   private int glassSrcH;
   private final Map<String, Integer> images = new HashMap<>();
   private final float[] bounds = new float[4];

   public NvgCanvas(long contextHandle) {
      this.vg = contextHandle;
   }

   void begin(int framebufferWidth, int framebufferHeight) {
      this.fbW = framebufferWidth;
      this.fbH = framebufferHeight;
      this.alpha = 1.0F;
      this.alphaStack.clear();
   }

   void setCrisp(boolean crispText) {
      this.crisp = crispText;
   }

   void setSnapshot(int textureId, int textureWidth, int textureHeight) {
      if (this.snapImg == 0 || this.snapTex != textureId || this.snapW != textureWidth || this.snapH != textureHeight) {
         if (this.snapImg != 0) {
            NanoVG.nvgDeleteImage(this.vg, this.snapImg);
         }

         this.snapImg = textureId == 0 ? 0 : NanoVGGL3.nvglCreateImageFromHandle(this.vg, textureId, textureWidth, textureHeight, 65560);
         this.snapTex = textureId;
         this.snapW = textureWidth;
         this.snapH = textureHeight;
      }
   }

   void forgetSnapshot() {
      this.snapImg = 0;
      this.snapTex = 0;
   }

   @Override
   public boolean hasSnapshot() {
      return this.snapImg != 0;
   }

   @Override
   public void snapPiece(float[] points, float patternWidth, float patternHeight, float opacity) {
      if (this.snapImg != 0 && points.length >= 6) {
         NanoVG.nvgImagePattern(this.vg, 0.0F, 0.0F, patternWidth, patternHeight, 0.0F, this.snapImg, Math.max(0.0F, Math.min(1.0F, opacity * this.alpha)), this.paint);
         this.polyPath(points);
         NanoVG.nvgFillPaint(this.vg, this.paint);
         NanoVG.nvgFill(this.vg);
      }
   }

   @Override
   public void snapHole(float centerX, float centerY, float radius, float patternWidth, float patternHeight, float opacity) {
      if (this.snapImg != 0) {
         NanoVG.nvgImagePattern(this.vg, 0.0F, 0.0F, patternWidth, patternHeight, 0.0F, this.snapImg, Math.max(0.0F, Math.min(1.0F, opacity * this.alpha)), this.paint);
         NanoVG.nvgBeginPath(this.vg);
         NanoVG.nvgRect(this.vg, 0.0F, 0.0F, patternWidth, patternHeight);
         NanoVG.nvgCircle(this.vg, centerX, centerY, radius);
         NanoVG.nvgPathWinding(this.vg, 2);
         NanoVG.nvgFillPaint(this.vg, this.paint);
         NanoVG.nvgFill(this.vg);
      }
   }

   @Override
   public void strokePoly(float[] points, float strokeWidth, int color) {
      if (points.length >= 6) {
         this.polyPath(points);
         NanoVG.nvgStrokeWidth(this.vg, strokeWidth);
         NanoVG.nvgStrokeColor(this.vg, this.col(color, this.c1));
         NanoVG.nvgStroke(this.vg);
      }
   }

   private void polyPath(float[] points) {
      NanoVG.nvgBeginPath(this.vg);
      NanoVG.nvgMoveTo(this.vg, points[0], points[1]);

      for (byte coordinateIndex = 2; coordinateIndex + 1 < points.length; coordinateIndex += 2) {
         NanoVG.nvgLineTo(this.vg, points[coordinateIndex], points[coordinateIndex + 1]);
      }

      NanoVG.nvgClosePath(this.vg);
   }

   @Override
   public void rotate(float angleRadians) {
      NanoVG.nvgRotate(this.vg, angleRadians);
   }

   @Override
   public void scale2(float scaleX, float scaleY) {
      NanoVG.nvgScale(this.vg, scaleX, scaleY);
   }

   @Override
   public boolean logo(float x, float y, float size, int color, float tintFactor) {
      Integer imageId = this.images.get("clarity_logo");
      if (imageId == null) {
         this.image("clarity_logo", x, y, 0.0F, 0.0F, 0.0F);
         imageId = this.images.get("clarity_logo");
      }

      if (imageId != null && imageId > 0) {
         NanoVG.nvgImagePattern(this.vg, x, y, size, size, 0.0F, imageId, 1.0F, this.paint);
         this.paint.innerColor(this.col(Theme.withAlpha(color, tintFactor), this.c1));
         this.paint.outerColor(this.col(Theme.withAlpha(color, tintFactor), this.c2));
         NanoVG.nvgBeginPath(this.vg);
         NanoVG.nvgRect(this.vg, x, y, size, size);
         NanoVG.nvgFillPaint(this.vg, this.paint);
         NanoVG.nvgFill(this.vg);
         return true;
      } else {
         return false;
      }
   }

   private NVGColor col(int color, NVGColor destination) {
      float effectiveAlpha = (color >>> 24 & 0xFF) / 255.0F * this.alpha;
      return NanoVG.nvgRGBAf((color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, Math.max(0.0F, Math.min(1.0F, effectiveAlpha)), destination);
   }

   @Override
   public void save() {
      NanoVG.nvgSave(this.vg);
      this.alphaStack.push(this.alpha);
   }

   @Override
   public void restore() {
      NanoVG.nvgRestore(this.vg);
      this.alpha = this.alphaStack.isEmpty() ? 1.0F : this.alphaStack.pop();
   }

   @Override
   public void translate(float x, float y) {
      NanoVG.nvgTranslate(this.vg, x, y);
   }

   @Override
   public void scale(float scaleFactor) {
      NanoVG.nvgScale(this.vg, scaleFactor, scaleFactor);
   }

   @Override
   public void alpha(float opacity) {
      this.alpha = this.alpha * Math.max(0.0F, Math.min(1.0F, opacity));
   }

   @Override
   public void scissor(float x, float y, float width, float height) {
      NanoVG.nvgIntersectScissor(this.vg, x, y, Math.max(0.0F, width), Math.max(0.0F, height));
   }

   private void path(float x, float y, float width, float height, float cornerRadius) {
      NanoVG.nvgBeginPath(this.vg);
      cornerRadius = Math.min(cornerRadius, Math.min(width, height) / 2.0F);
      if (cornerRadius <= 0.01F) {
         NanoVG.nvgRect(this.vg, x, y, width, height);
      } else {
         NanoVG.nvgRoundedRect(this.vg, x, y, width, height, cornerRadius);
      }
   }

   @Override
   public void rect(float x, float y, float width, float height, float cornerRadius, int color) {
      if (!(width <= 0.0F) && !(height <= 0.0F)) {
         this.path(x, y, width, height, cornerRadius);
         NanoVG.nvgFillColor(this.vg, this.col(color, this.c1));
         NanoVG.nvgFill(this.vg);
      }
   }

   @Override
   public void gradient(float x, float y, float width, float height, float cornerRadius, int startColor, int endColor, boolean horizontal) {
      if (!(width <= 0.0F) && !(height <= 0.0F)) {
         NanoVG.nvgLinearGradient(
            this.vg, x, y, horizontal ? x + width : x, horizontal ? y : y + height, this.col(startColor, this.c1), this.col(endColor, this.c2), this.paint
         );
         this.path(x, y, width, height, cornerRadius);
         NanoVG.nvgFillPaint(this.vg, this.paint);
         NanoVG.nvgFill(this.vg);
      }
   }

   @Override
   public void stroke(float x, float y, float width, float height, float cornerRadius, float strokeWidth, int color) {
      this.path(x, y, width, height, cornerRadius);
      NanoVG.nvgStrokeWidth(this.vg, strokeWidth);
      NanoVG.nvgStrokeColor(this.vg, this.col(color, this.c1));
      NanoVG.nvgStroke(this.vg);
   }

   @Override
   public void strokeGradient(float x, float y, float width, float height, float cornerRadius, float strokeWidth, int startColor, int endColor) {
      NanoVG.nvgLinearGradient(this.vg, x, y, x + width, y + height, this.col(startColor, this.c1), this.col(endColor, this.c2), this.paint);
      this.path(x, y, width, height, cornerRadius);
      NanoVG.nvgStrokeWidth(this.vg, strokeWidth);
      NanoVG.nvgStrokePaint(this.vg, this.paint);
      NanoVG.nvgStroke(this.vg);
   }

   @Override
   public void shadow(float x, float y, float width, float height, float cornerRadius, float shadowExtent, int color) {
      NanoVG.nvgBoxGradient(this.vg, x, y, width, height, cornerRadius, shadowExtent, this.col(color, this.c1), this.col(color & 16777215, this.c2), this.paint);
      NanoVG.nvgBeginPath(this.vg);
      NanoVG.nvgRect(this.vg, x - shadowExtent * 1.5F, y - shadowExtent * 1.5F, width + shadowExtent * 3.0F, height + shadowExtent * 3.0F);
      NanoVG.nvgFillPaint(this.vg, this.paint);
      NanoVG.nvgFill(this.vg);
   }

   @Override
   public void glass(float x, float y, float width, float height, float cornerRadius, float opacity) {
      int imageId = this.glassImage();
      if (imageId != 0) {
         NanoVG.nvgCurrentTransform(this.vg, this.xf);
         float scaleX = this.xf[0];
         float scaleY = this.xf[3];
         float translateX = this.xf[4];
         float translateY = this.xf[5];
         if (!(Math.abs(scaleX) < 1.0E-6F) && !(Math.abs(scaleY) < 1.0E-6F)) {
            NanoVG.nvgImagePattern(
               this.vg,
               -translateX / scaleX,
               -translateY / scaleY,
               this.fbW / scaleX,
               this.fbH / scaleY,
               0.0F,
               imageId,
               Math.max(0.0F, Math.min(1.0F, opacity * this.alpha)),
               this.paint
            );
            this.path(x, y, width, height, cornerRadius);
            NanoVG.nvgFillPaint(this.vg, this.paint);
            NanoVG.nvgFill(this.vg);
         }
      }
   }

   void setGlassSource(int textureId, int textureWidth, int textureHeight) {
      this.glassSrcTex = textureId;
      this.glassSrcW = textureWidth;
      this.glassSrcH = textureHeight;
   }

   private int glassImage() {
      int sourceTextureId = this.glassSrcTex;
      if (sourceTextureId == 0) {
         return 0;
      } else {
         int sourceWidth = this.glassSrcW;
         int sourceHeight = this.glassSrcH;
         if (this.glassImg != 0 && this.glassTex == sourceTextureId && this.glassW == sourceWidth && this.glassH == sourceHeight) {
            return this.glassImg;
         } else {
            if (this.glassImg != 0) {
               NanoVG.nvgDeleteImage(this.vg, this.glassImg);
            }

            this.glassImg = NanoVGGL3.nvglCreateImageFromHandle(this.vg, sourceTextureId, sourceWidth, sourceHeight, 65544);
            this.glassTex = sourceTextureId;
            this.glassW = sourceWidth;
            this.glassH = sourceHeight;
            return this.glassImg;
         }
      }
   }

   void forgetImages() {
      this.glassImg = 0;
      this.glassTex = 0;
      this.forgetSnapshot();
   }

   @Override
   public void image(String imageKey, float x, float y, float width, float height, float opacity) {
      Integer imageId = this.images.get(imageKey);
      if (imageId == null) {
         imageId = 0;

         try (InputStream inputStream = NvgCanvas.class.getResourceAsStream("/assets/clarity/textures/fx/" + imageKey + ".png")) {
            if (inputStream != null) {
               byte[] imageBytes = inputStream.readAllBytes();
               ByteBuffer imageBuffer = BufferUtils.createByteBuffer(imageBytes.length);
               imageBuffer.put(imageBytes).flip();
               imageId = NanoVG.nvgCreateImageMem(this.vg, 1, imageBuffer);
            }
         } catch (Throwable ignoredImageLoadFailure) {
         }

         this.images.put(imageKey, imageId);
      }

      if (imageId != null && imageId > 0 && !(width <= 0.0F) && !(height <= 0.0F)) {
         NanoVG.nvgImagePattern(this.vg, x, y, width, height, 0.0F, imageId, Math.max(0.0F, Math.min(1.0F, opacity * this.alpha)), this.paint);
         NanoVG.nvgBeginPath(this.vg);
         NanoVG.nvgRect(this.vg, x, y, width, height);
         NanoVG.nvgFillPaint(this.vg, this.paint);
         NanoVG.nvgFill(this.vg);
      }
   }

   @Override
   public void circle(float centerX, float centerY, float radius, int color) {
      NanoVG.nvgBeginPath(this.vg);
      NanoVG.nvgCircle(this.vg, centerX, centerY, radius);
      NanoVG.nvgFillColor(this.vg, this.col(color, this.c1));
      NanoVG.nvgFill(this.vg);
   }

   @Override
   public void ring(float centerX, float centerY, float radius, float strokeWidth, int color) {
      NanoVG.nvgBeginPath(this.vg);
      NanoVG.nvgCircle(this.vg, centerX, centerY, radius);
      NanoVG.nvgStrokeWidth(this.vg, strokeWidth);
      NanoVG.nvgStrokeColor(this.vg, this.col(color, this.c1));
      NanoVG.nvgStroke(this.vg);
   }

   @Override
   public void arc(float centerX, float centerY, float radius, float startAngle, float endAngle, float strokeWidth, int color) {
      if (!(strokeWidth <= 0.05F)) {
         NanoVG.nvgBeginPath(this.vg);
         NanoVG.nvgArc(this.vg, centerX, centerY, radius, startAngle, endAngle, 2);
         NanoVG.nvgLineCap(this.vg, 1);
         NanoVG.nvgStrokeWidth(this.vg, strokeWidth);
         NanoVG.nvgStrokeColor(this.vg, this.col(color, this.c1));
         NanoVG.nvgStroke(this.vg);
      }
   }

   @Override
   public void line(float startX, float startY, float endX, float endY, float strokeWidth, int color) {
      NanoVG.nvgBeginPath(this.vg);
      NanoVG.nvgMoveTo(this.vg, startX, startY);
      NanoVG.nvgLineTo(this.vg, endX, endY);
      NanoVG.nvgLineCap(this.vg, 1);
      NanoVG.nvgStrokeWidth(this.vg, strokeWidth);
      NanoVG.nvgStrokeColor(this.vg, this.col(color, this.c1));
      NanoVG.nvgStroke(this.vg);
   }

   @Override
   public void glow(float centerX, float centerY, float radius, int color) {
      NanoVG.nvgRadialGradient(this.vg, centerX, centerY, 0.0F, radius, this.col(color, this.c1), this.col(color & 16777215, this.c2), this.paint);
      NanoVG.nvgBeginPath(this.vg);
      NanoVG.nvgCircle(this.vg, centerX, centerY, radius);
      NanoVG.nvgFillPaint(this.vg, this.paint);
      NanoVG.nvgFill(this.vg);
   }

   @Override
   public float text(String fontFace, float fontSize, float x, float y, int textAlignment, int color, String text) {
      if (text != null && !text.isEmpty()) {
         NanoVG.nvgFontFace(this.vg, fontFace);
         NanoVG.nvgFontSize(this.vg, fontSize);
         NanoVG.nvgTextAlign(this.vg, textAlignment);
         NanoVG.nvgFillColor(this.vg, this.col(color, this.c1));
         if (this.crisp) {
            NanoVG.nvgCurrentTransform(this.vg, this.xf);
            if (Math.abs(this.xf[1]) < 1.0E-5F && Math.abs(this.xf[2]) < 1.0E-5F && Math.abs(this.xf[0]) > 1.0E-4F && Math.abs(this.xf[3]) > 1.0E-4F) {
               x = (Math.round(this.xf[0] * x + this.xf[4]) - this.xf[4]) / this.xf[0];
               y = (Math.round(this.xf[3] * y + this.xf[5]) - this.xf[5]) / this.xf[3];
            }
         }

         return NanoVG.nvgText(this.vg, x, y, text) - x;
      } else {
         return 0.0F;
      }
   }

   @Override
   public float textWidth(String fontFace, float fontSize, String text) {
      if (text != null && !text.isEmpty()) {
         NanoVG.nvgFontFace(this.vg, fontFace);
         NanoVG.nvgFontSize(this.vg, fontSize);
         NanoVG.nvgTextAlign(this.vg, 65);
         return NanoVG.nvgTextBounds(this.vg, 0.0F, 0.0F, text, this.bounds);
      } else {
         return 0.0F;
      }
   }
}
