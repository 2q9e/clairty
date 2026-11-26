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
   private final long nanoVgContext;
   private final NVGColor scratchColorA = NVGColor.create();
   private final NVGColor scratchColorB = NVGColor.create();
   private final NVGPaint paint = NVGPaint.create();
   private final Deque<Float> alphaStack = new ArrayDeque<>();
   private final float[] currentTransform = new float[6];
   private float alpha = 1.0F;
   private int framebufferWidth;
   private int framebufferHeight;
   private int glassImageId = 0;
   private int glassTextureId = 0;
   private int glassWidth = 0;
   private int glassHeight = 0;
   private boolean crisp = true;
   private int snapshotImageId = 0;
   private int snapshotTextureId = 0;
   private int snapshotWidth = 0;
   private int snapshotHeight = 0;
   private int glassSourceTextureId;
   private int glassSourceWidth;
   private int glassSourceHeight;
   private final Map<String, Integer> images = new HashMap<>();
   private final float[] bounds = new float[4];

   public NvgCanvas(long contextHandle) {
      this.nanoVgContext = contextHandle;
   }

   void begin(int framebufferWidth, int framebufferHeight) {
      this.framebufferWidth = framebufferWidth;
      this.framebufferHeight = framebufferHeight;
      this.alpha = 1.0F;
      this.alphaStack.clear();
   }

   void setCrisp(boolean crispText) {
      this.crisp = crispText;
   }

   void setSnapshot(int textureId, int textureWidth, int textureHeight) {
      if (this.snapshotImageId == 0 || this.snapshotTextureId != textureId || this.snapshotWidth != textureWidth || this.snapshotHeight != textureHeight) {
         if (this.snapshotImageId != 0) {
            NanoVG.nvgDeleteImage(this.nanoVgContext, this.snapshotImageId);
         }

         this.snapshotImageId = textureId == 0 ? 0 : NanoVGGL3.nvglCreateImageFromHandle(this.nanoVgContext, textureId, textureWidth, textureHeight, 65560);
         this.snapshotTextureId = textureId;
         this.snapshotWidth = textureWidth;
         this.snapshotHeight = textureHeight;
      }
   }

   void forgetSnapshot() {
      this.snapshotImageId = 0;
      this.snapshotTextureId = 0;
   }

   @Override
   public boolean hasSnapshot() {
      return this.snapshotImageId != 0;
   }

   @Override
   public void snapPiece(float[] points, float patternWidth, float patternHeight, float opacity) {
      if (this.snapshotImageId != 0 && points.length >= 6) {
         NanoVG.nvgImagePattern(this.nanoVgContext, 0.0F, 0.0F, patternWidth, patternHeight, 0.0F, this.snapshotImageId, Math.max(0.0F, Math.min(1.0F, opacity * this.alpha)), this.paint);
         this.polyPath(points);
         NanoVG.nvgFillPaint(this.nanoVgContext, this.paint);
         NanoVG.nvgFill(this.nanoVgContext);
      }
   }

   @Override
   public void snapHole(float centerX, float centerY, float radius, float patternWidth, float patternHeight, float opacity) {
      if (this.snapshotImageId != 0) {
         NanoVG.nvgImagePattern(this.nanoVgContext, 0.0F, 0.0F, patternWidth, patternHeight, 0.0F, this.snapshotImageId, Math.max(0.0F, Math.min(1.0F, opacity * this.alpha)), this.paint);
         NanoVG.nvgBeginPath(this.nanoVgContext);
         NanoVG.nvgRect(this.nanoVgContext, 0.0F, 0.0F, patternWidth, patternHeight);
         NanoVG.nvgCircle(this.nanoVgContext, centerX, centerY, radius);
         NanoVG.nvgPathWinding(this.nanoVgContext, 2);
         NanoVG.nvgFillPaint(this.nanoVgContext, this.paint);
         NanoVG.nvgFill(this.nanoVgContext);
      }
   }

   @Override
   public void strokePoly(float[] points, float strokeWidth, int color) {
      if (points.length >= 6) {
         this.polyPath(points);
         NanoVG.nvgStrokeWidth(this.nanoVgContext, strokeWidth);
         NanoVG.nvgStrokeColor(this.nanoVgContext, this.col(color, this.scratchColorA));
         NanoVG.nvgStroke(this.nanoVgContext);
      }
   }

   private void polyPath(float[] points) {
      NanoVG.nvgBeginPath(this.nanoVgContext);
      NanoVG.nvgMoveTo(this.nanoVgContext, points[0], points[1]);

      for (byte coordinateIndex = 2; coordinateIndex + 1 < points.length; coordinateIndex += 2) {
         NanoVG.nvgLineTo(this.nanoVgContext, points[coordinateIndex], points[coordinateIndex + 1]);
      }

      NanoVG.nvgClosePath(this.nanoVgContext);
   }

   @Override
   public void rotate(float angleRadians) {
      NanoVG.nvgRotate(this.nanoVgContext, angleRadians);
   }

   @Override
   public void scale2(float scaleX, float scaleY) {
      NanoVG.nvgScale(this.nanoVgContext, scaleX, scaleY);
   }

   @Override
   public boolean logo(float x, float y, float size, int color, float tintFactor) {
      Integer imageId = this.images.get("clarity_logo");
      if (imageId == null) {
         this.image("clarity_logo", x, y, 0.0F, 0.0F, 0.0F);
         imageId = this.images.get("clarity_logo");
      }

      if (imageId != null && imageId > 0) {
         NanoVG.nvgImagePattern(this.nanoVgContext, x, y, size, size, 0.0F, imageId, 1.0F, this.paint);
         this.paint.innerColor(this.col(Theme.withAlpha(color, tintFactor), this.scratchColorA));
         this.paint.outerColor(this.col(Theme.withAlpha(color, tintFactor), this.scratchColorB));
         NanoVG.nvgBeginPath(this.nanoVgContext);
         NanoVG.nvgRect(this.nanoVgContext, x, y, size, size);
         NanoVG.nvgFillPaint(this.nanoVgContext, this.paint);
         NanoVG.nvgFill(this.nanoVgContext);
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
      NanoVG.nvgSave(this.nanoVgContext);
      this.alphaStack.push(this.alpha);
   }

   @Override
   public void restore() {
      NanoVG.nvgRestore(this.nanoVgContext);
      this.alpha = this.alphaStack.isEmpty() ? 1.0F : this.alphaStack.pop();
   }

   @Override
   public void translate(float x, float y) {
      NanoVG.nvgTranslate(this.nanoVgContext, x, y);
   }

   @Override
   public void scale(float scaleFactor) {
      NanoVG.nvgScale(this.nanoVgContext, scaleFactor, scaleFactor);
   }

   @Override
   public void alpha(float opacity) {
      this.alpha = this.alpha * Math.max(0.0F, Math.min(1.0F, opacity));
   }

   @Override
   public void scissor(float x, float y, float width, float height) {
      NanoVG.nvgIntersectScissor(this.nanoVgContext, x, y, Math.max(0.0F, width), Math.max(0.0F, height));
   }

   private void path(float x, float y, float width, float height, float cornerRadius) {
      NanoVG.nvgBeginPath(this.nanoVgContext);
      cornerRadius = Math.min(cornerRadius, Math.min(width, height) / 2.0F);
      if (cornerRadius <= 0.01F) {
         NanoVG.nvgRect(this.nanoVgContext, x, y, width, height);
      } else {
         NanoVG.nvgRoundedRect(this.nanoVgContext, x, y, width, height, cornerRadius);
      }
   }

   @Override
   public void rect(float x, float y, float width, float height, float cornerRadius, int color) {
      if (!(width <= 0.0F) && !(height <= 0.0F)) {
         this.path(x, y, width, height, cornerRadius);
         NanoVG.nvgFillColor(this.nanoVgContext, this.col(color, this.scratchColorA));
         NanoVG.nvgFill(this.nanoVgContext);
      }
   }

   @Override
   public void gradient(float x, float y, float width, float height, float cornerRadius, int startColor, int endColor, boolean horizontal) {
      if (!(width <= 0.0F) && !(height <= 0.0F)) {
         NanoVG.nvgLinearGradient(
            this.nanoVgContext, x, y, horizontal ? x + width : x, horizontal ? y : y + height, this.col(startColor, this.scratchColorA), this.col(endColor, this.scratchColorB), this.paint
         );
         this.path(x, y, width, height, cornerRadius);
         NanoVG.nvgFillPaint(this.nanoVgContext, this.paint);
         NanoVG.nvgFill(this.nanoVgContext);
      }
   }

   @Override
   public void stroke(float x, float y, float width, float height, float cornerRadius, float strokeWidth, int color) {
      this.path(x, y, width, height, cornerRadius);
      NanoVG.nvgStrokeWidth(this.nanoVgContext, strokeWidth);
      NanoVG.nvgStrokeColor(this.nanoVgContext, this.col(color, this.scratchColorA));
      NanoVG.nvgStroke(this.nanoVgContext);
   }

   @Override
   public void strokeGradient(float x, float y, float width, float height, float cornerRadius, float strokeWidth, int startColor, int endColor) {
      NanoVG.nvgLinearGradient(this.nanoVgContext, x, y, x + width, y + height, this.col(startColor, this.scratchColorA), this.col(endColor, this.scratchColorB), this.paint);
      this.path(x, y, width, height, cornerRadius);
      NanoVG.nvgStrokeWidth(this.nanoVgContext, strokeWidth);
      NanoVG.nvgStrokePaint(this.nanoVgContext, this.paint);
      NanoVG.nvgStroke(this.nanoVgContext);
   }

   @Override
   public void shadow(float x, float y, float width, float height, float cornerRadius, float shadowExtent, int color) {
      NanoVG.nvgBoxGradient(this.nanoVgContext, x, y, width, height, cornerRadius, shadowExtent, this.col(color, this.scratchColorA), this.col(color & 16777215, this.scratchColorB), this.paint);
      NanoVG.nvgBeginPath(this.nanoVgContext);
      NanoVG.nvgRect(this.nanoVgContext, x - shadowExtent * 1.5F, y - shadowExtent * 1.5F, width + shadowExtent * 3.0F, height + shadowExtent * 3.0F);
      NanoVG.nvgFillPaint(this.nanoVgContext, this.paint);
      NanoVG.nvgFill(this.nanoVgContext);
   }

   @Override
   public void glass(float x, float y, float width, float height, float cornerRadius, float opacity) {
      int imageId = this.glassImage();
      if (imageId != 0) {
         NanoVG.nvgCurrentTransform(this.nanoVgContext, this.currentTransform);
         float scaleX = this.currentTransform[0];
         float scaleY = this.currentTransform[3];
         float translateX = this.currentTransform[4];
         float translateY = this.currentTransform[5];
         if (!(Math.abs(scaleX) < 1.0E-6F) && !(Math.abs(scaleY) < 1.0E-6F)) {
            NanoVG.nvgImagePattern(
               this.nanoVgContext,
               -translateX / scaleX,
               -translateY / scaleY,
               this.framebufferWidth / scaleX,
               this.framebufferHeight / scaleY,
               0.0F,
               imageId,
               Math.max(0.0F, Math.min(1.0F, opacity * this.alpha)),
               this.paint
            );
            this.path(x, y, width, height, cornerRadius);
            NanoVG.nvgFillPaint(this.nanoVgContext, this.paint);
            NanoVG.nvgFill(this.nanoVgContext);
         }
      }
   }

   void setGlassSource(int textureId, int textureWidth, int textureHeight) {
      this.glassSourceTextureId = textureId;
      this.glassSourceWidth = textureWidth;
      this.glassSourceHeight = textureHeight;
   }

   private int glassImage() {
      int sourceTextureId = this.glassSourceTextureId;
      if (sourceTextureId == 0) {
         return 0;
      } else {
         int sourceWidth = this.glassSourceWidth;
         int sourceHeight = this.glassSourceHeight;
         if (this.glassImageId != 0 && this.glassTextureId == sourceTextureId && this.glassWidth == sourceWidth && this.glassHeight == sourceHeight) {
            return this.glassImageId;
         } else {
            if (this.glassImageId != 0) {
               NanoVG.nvgDeleteImage(this.nanoVgContext, this.glassImageId);
            }

            this.glassImageId = NanoVGGL3.nvglCreateImageFromHandle(this.nanoVgContext, sourceTextureId, sourceWidth, sourceHeight, 65544);
            this.glassTextureId = sourceTextureId;
            this.glassWidth = sourceWidth;
            this.glassHeight = sourceHeight;
            return this.glassImageId;
         }
      }
   }

   void forgetImages() {
      this.glassImageId = 0;
      this.glassTextureId = 0;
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
               imageId = NanoVG.nvgCreateImageMem(this.nanoVgContext, 1, imageBuffer);
            }
         } catch (Throwable ignoredImageLoadFailure) {
         }

         this.images.put(imageKey, imageId);
      }

      if (imageId != null && imageId > 0 && !(width <= 0.0F) && !(height <= 0.0F)) {
         NanoVG.nvgImagePattern(this.nanoVgContext, x, y, width, height, 0.0F, imageId, Math.max(0.0F, Math.min(1.0F, opacity * this.alpha)), this.paint);
         NanoVG.nvgBeginPath(this.nanoVgContext);
         NanoVG.nvgRect(this.nanoVgContext, x, y, width, height);
         NanoVG.nvgFillPaint(this.nanoVgContext, this.paint);
         NanoVG.nvgFill(this.nanoVgContext);
      }
   }

   @Override
   public void circle(float centerX, float centerY, float radius, int color) {
      NanoVG.nvgBeginPath(this.nanoVgContext);
      NanoVG.nvgCircle(this.nanoVgContext, centerX, centerY, radius);
      NanoVG.nvgFillColor(this.nanoVgContext, this.col(color, this.scratchColorA));
      NanoVG.nvgFill(this.nanoVgContext);
   }

   @Override
   public void ring(float centerX, float centerY, float radius, float strokeWidth, int color) {
      NanoVG.nvgBeginPath(this.nanoVgContext);
      NanoVG.nvgCircle(this.nanoVgContext, centerX, centerY, radius);
      NanoVG.nvgStrokeWidth(this.nanoVgContext, strokeWidth);
      NanoVG.nvgStrokeColor(this.nanoVgContext, this.col(color, this.scratchColorA));
      NanoVG.nvgStroke(this.nanoVgContext);
   }

   @Override
   public void arc(float centerX, float centerY, float radius, float startAngle, float endAngle, float strokeWidth, int color) {
      if (!(strokeWidth <= 0.05F)) {
         NanoVG.nvgBeginPath(this.nanoVgContext);
         NanoVG.nvgArc(this.nanoVgContext, centerX, centerY, radius, startAngle, endAngle, 2);
         NanoVG.nvgLineCap(this.nanoVgContext, 1);
         NanoVG.nvgStrokeWidth(this.nanoVgContext, strokeWidth);
         NanoVG.nvgStrokeColor(this.nanoVgContext, this.col(color, this.scratchColorA));
         NanoVG.nvgStroke(this.nanoVgContext);
      }
   }

   @Override
   public void line(float startX, float startY, float endX, float endY, float strokeWidth, int color) {
      NanoVG.nvgBeginPath(this.nanoVgContext);
      NanoVG.nvgMoveTo(this.nanoVgContext, startX, startY);
      NanoVG.nvgLineTo(this.nanoVgContext, endX, endY);
      NanoVG.nvgLineCap(this.nanoVgContext, 1);
      NanoVG.nvgStrokeWidth(this.nanoVgContext, strokeWidth);
      NanoVG.nvgStrokeColor(this.nanoVgContext, this.col(color, this.scratchColorA));
      NanoVG.nvgStroke(this.nanoVgContext);
   }

   @Override
   public void glow(float centerX, float centerY, float radius, int color) {
      NanoVG.nvgRadialGradient(this.nanoVgContext, centerX, centerY, 0.0F, radius, this.col(color, this.scratchColorA), this.col(color & 16777215, this.scratchColorB), this.paint);
      NanoVG.nvgBeginPath(this.nanoVgContext);
      NanoVG.nvgCircle(this.nanoVgContext, centerX, centerY, radius);
      NanoVG.nvgFillPaint(this.nanoVgContext, this.paint);
      NanoVG.nvgFill(this.nanoVgContext);
   }

   @Override
   public float text(String fontFace, float fontSize, float x, float y, int textAlignment, int color, String text) {
      if (text != null && !text.isEmpty()) {
         NanoVG.nvgFontFace(this.nanoVgContext, fontFace);
         NanoVG.nvgFontSize(this.nanoVgContext, fontSize);
         NanoVG.nvgTextAlign(this.nanoVgContext, textAlignment);
         NanoVG.nvgFillColor(this.nanoVgContext, this.col(color, this.scratchColorA));
         if (this.crisp) {
            NanoVG.nvgCurrentTransform(this.nanoVgContext, this.currentTransform);
            if (Math.abs(this.currentTransform[1]) < 1.0E-5F && Math.abs(this.currentTransform[2]) < 1.0E-5F && Math.abs(this.currentTransform[0]) > 1.0E-4F && Math.abs(this.currentTransform[3]) > 1.0E-4F) {
               x = (Math.round(this.currentTransform[0] * x + this.currentTransform[4]) - this.currentTransform[4]) / this.currentTransform[0];
               y = (Math.round(this.currentTransform[3] * y + this.currentTransform[5]) - this.currentTransform[5]) / this.currentTransform[3];
            }
         }

         return NanoVG.nvgText(this.nanoVgContext, x, y, text) - x;
      } else {
         return 0.0F;
      }
   }

   @Override
   public float textWidth(String fontFace, float fontSize, String text) {
      if (text != null && !text.isEmpty()) {
         NanoVG.nvgFontFace(this.nanoVgContext, fontFace);
         NanoVG.nvgFontSize(this.nanoVgContext, fontSize);
         NanoVG.nvgTextAlign(this.nanoVgContext, 65);
         return NanoVG.nvgTextBounds(this.nanoVgContext, 0.0F, 0.0F, text, this.bounds);
      } else {
         return 0.0F;
      }
   }
}
