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

   public NvgCanvas(long var1) {
      this.vg = var1;
   }

   void begin(int var1, int var2) {
      this.fbW = var1;
      this.fbH = var2;
      this.alpha = 1.0F;
      this.alphaStack.clear();
   }

   void setCrisp(boolean var1) {
      this.crisp = var1;
   }

   void setSnapshot(int var1, int var2, int var3) {
      if (this.snapImg == 0 || this.snapTex != var1 || this.snapW != var2 || this.snapH != var3) {
         if (this.snapImg != 0) {
            NanoVG.nvgDeleteImage(this.vg, this.snapImg);
         }

         this.snapImg = var1 == 0 ? 0 : NanoVGGL3.nvglCreateImageFromHandle(this.vg, var1, var2, var3, 65560);
         this.snapTex = var1;
         this.snapW = var2;
         this.snapH = var3;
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
   public void snapPiece(float[] var1, float var2, float var3, float var4) {
      if (this.snapImg != 0 && var1.length >= 6) {
         NanoVG.nvgImagePattern(this.vg, 0.0F, 0.0F, var2, var3, 0.0F, this.snapImg, Math.max(0.0F, Math.min(1.0F, var4 * this.alpha)), this.paint);
         this.polyPath(var1);
         NanoVG.nvgFillPaint(this.vg, this.paint);
         NanoVG.nvgFill(this.vg);
      }
   }

   @Override
   public void snapHole(float var1, float var2, float var3, float var4, float var5, float var6) {
      if (this.snapImg != 0) {
         NanoVG.nvgImagePattern(this.vg, 0.0F, 0.0F, var4, var5, 0.0F, this.snapImg, Math.max(0.0F, Math.min(1.0F, var6 * this.alpha)), this.paint);
         NanoVG.nvgBeginPath(this.vg);
         NanoVG.nvgRect(this.vg, 0.0F, 0.0F, var4, var5);
         NanoVG.nvgCircle(this.vg, var1, var2, var3);
         NanoVG.nvgPathWinding(this.vg, 2);
         NanoVG.nvgFillPaint(this.vg, this.paint);
         NanoVG.nvgFill(this.vg);
      }
   }

   @Override
   public void strokePoly(float[] var1, float var2, int var3) {
      if (var1.length >= 6) {
         this.polyPath(var1);
         NanoVG.nvgStrokeWidth(this.vg, var2);
         NanoVG.nvgStrokeColor(this.vg, this.col(var3, this.c1));
         NanoVG.nvgStroke(this.vg);
      }
   }

   private void polyPath(float[] var1) {
      NanoVG.nvgBeginPath(this.vg);
      NanoVG.nvgMoveTo(this.vg, var1[0], var1[1]);

      for (byte var2 = 2; var2 + 1 < var1.length; var2 += 2) {
         NanoVG.nvgLineTo(this.vg, var1[var2], var1[var2 + 1]);
      }

      NanoVG.nvgClosePath(this.vg);
   }

   @Override
   public void rotate(float var1) {
      NanoVG.nvgRotate(this.vg, var1);
   }

   @Override
   public void scale2(float var1, float var2) {
      NanoVG.nvgScale(this.vg, var1, var2);
   }

   @Override
   public boolean logo(float var1, float var2, float var3, int var4, float var5) {
      Integer var6 = this.images.get("clarity_logo");
      if (var6 == null) {
         this.image("clarity_logo", var1, var2, 0.0F, 0.0F, 0.0F);
         var6 = this.images.get("clarity_logo");
      }

      if (var6 != null && var6 > 0) {
         NanoVG.nvgImagePattern(this.vg, var1, var2, var3, var3, 0.0F, var6, 1.0F, this.paint);
         this.paint.innerColor(this.col(Theme.a(var4, var5), this.c1));
         this.paint.outerColor(this.col(Theme.a(var4, var5), this.c2));
         NanoVG.nvgBeginPath(this.vg);
         NanoVG.nvgRect(this.vg, var1, var2, var3, var3);
         NanoVG.nvgFillPaint(this.vg, this.paint);
         NanoVG.nvgFill(this.vg);
         return true;
      } else {
         return false;
      }
   }

   private NVGColor col(int var1, NVGColor var2) {
      float var3 = (var1 >>> 24 & 0xFF) / 255.0F * this.alpha;
      return NanoVG.nvgRGBAf((var1 >> 16 & 0xFF) / 255.0F, (var1 >> 8 & 0xFF) / 255.0F, (var1 & 0xFF) / 255.0F, Math.max(0.0F, Math.min(1.0F, var3)), var2);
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
   public void translate(float var1, float var2) {
      NanoVG.nvgTranslate(this.vg, var1, var2);
   }

   @Override
   public void scale(float var1) {
      NanoVG.nvgScale(this.vg, var1, var1);
   }

   @Override
   public void alpha(float var1) {
      this.alpha = this.alpha * Math.max(0.0F, Math.min(1.0F, var1));
   }

   @Override
   public void scissor(float var1, float var2, float var3, float var4) {
      NanoVG.nvgIntersectScissor(this.vg, var1, var2, Math.max(0.0F, var3), Math.max(0.0F, var4));
   }

   private void path(float var1, float var2, float var3, float var4, float var5) {
      NanoVG.nvgBeginPath(this.vg);
      var5 = Math.min(var5, Math.min(var3, var4) / 2.0F);
      if (var5 <= 0.01F) {
         NanoVG.nvgRect(this.vg, var1, var2, var3, var4);
      } else {
         NanoVG.nvgRoundedRect(this.vg, var1, var2, var3, var4, var5);
      }
   }

   @Override
   public void rect(float var1, float var2, float var3, float var4, float var5, int var6) {
      if (!(var3 <= 0.0F) && !(var4 <= 0.0F)) {
         this.path(var1, var2, var3, var4, var5);
         NanoVG.nvgFillColor(this.vg, this.col(var6, this.c1));
         NanoVG.nvgFill(this.vg);
      }
   }

   @Override
   public void gradient(float var1, float var2, float var3, float var4, float var5, int var6, int var7, boolean var8) {
      if (!(var3 <= 0.0F) && !(var4 <= 0.0F)) {
         NanoVG.nvgLinearGradient(
            this.vg, var1, var2, var8 ? var1 + var3 : var1, var8 ? var2 : var2 + var4, this.col(var6, this.c1), this.col(var7, this.c2), this.paint
         );
         this.path(var1, var2, var3, var4, var5);
         NanoVG.nvgFillPaint(this.vg, this.paint);
         NanoVG.nvgFill(this.vg);
      }
   }

   @Override
   public void stroke(float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      this.path(var1, var2, var3, var4, var5);
      NanoVG.nvgStrokeWidth(this.vg, var6);
      NanoVG.nvgStrokeColor(this.vg, this.col(var7, this.c1));
      NanoVG.nvgStroke(this.vg);
   }

   @Override
   public void strokeGradient(float var1, float var2, float var3, float var4, float var5, float var6, int var7, int var8) {
      NanoVG.nvgLinearGradient(this.vg, var1, var2, var1 + var3, var2 + var4, this.col(var7, this.c1), this.col(var8, this.c2), this.paint);
      this.path(var1, var2, var3, var4, var5);
      NanoVG.nvgStrokeWidth(this.vg, var6);
      NanoVG.nvgStrokePaint(this.vg, this.paint);
      NanoVG.nvgStroke(this.vg);
   }

   @Override
   public void shadow(float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      NanoVG.nvgBoxGradient(this.vg, var1, var2, var3, var4, var5, var6, this.col(var7, this.c1), this.col(var7 & 16777215, this.c2), this.paint);
      NanoVG.nvgBeginPath(this.vg);
      NanoVG.nvgRect(this.vg, var1 - var6 * 1.5F, var2 - var6 * 1.5F, var3 + var6 * 3.0F, var4 + var6 * 3.0F);
      NanoVG.nvgFillPaint(this.vg, this.paint);
      NanoVG.nvgFill(this.vg);
   }

   @Override
   public void glass(float var1, float var2, float var3, float var4, float var5, float var6) {
      int var7 = this.glassImage();
      if (var7 != 0) {
         NanoVG.nvgCurrentTransform(this.vg, this.xf);
         float var8 = this.xf[0];
         float var9 = this.xf[3];
         float var10 = this.xf[4];
         float var11 = this.xf[5];
         if (!(Math.abs(var8) < 1.0E-6F) && !(Math.abs(var9) < 1.0E-6F)) {
            NanoVG.nvgImagePattern(
               this.vg,
               -var10 / var8,
               -var11 / var9,
               this.fbW / var8,
               this.fbH / var9,
               0.0F,
               var7,
               Math.max(0.0F, Math.min(1.0F, var6 * this.alpha)),
               this.paint
            );
            this.path(var1, var2, var3, var4, var5);
            NanoVG.nvgFillPaint(this.vg, this.paint);
            NanoVG.nvgFill(this.vg);
         }
      }
   }

   void setGlassSource(int var1, int var2, int var3) {
      this.glassSrcTex = var1;
      this.glassSrcW = var2;
      this.glassSrcH = var3;
   }

   private int glassImage() {
      int var1 = this.glassSrcTex;
      if (var1 == 0) {
         return 0;
      } else {
         int var2 = this.glassSrcW;
         int var3 = this.glassSrcH;
         if (this.glassImg != 0 && this.glassTex == var1 && this.glassW == var2 && this.glassH == var3) {
            return this.glassImg;
         } else {
            if (this.glassImg != 0) {
               NanoVG.nvgDeleteImage(this.vg, this.glassImg);
            }

            this.glassImg = NanoVGGL3.nvglCreateImageFromHandle(this.vg, var1, var2, var3, 65544);
            this.glassTex = var1;
            this.glassW = var2;
            this.glassH = var3;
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
   public void image(String var1, float var2, float var3, float var4, float var5, float var6) {
      Integer var7 = this.images.get(var1);
      if (var7 == null) {
         var7 = 0;

         try (InputStream var8 = NvgCanvas.class.getResourceAsStream("/assets/clarity/textures/fx/" + var1 + ".png")) {
            if (var8 != null) {
               byte[] var9 = var8.readAllBytes();
               ByteBuffer var10 = BufferUtils.createByteBuffer(var9.length);
               var10.put(var9).flip();
               var7 = NanoVG.nvgCreateImageMem(this.vg, 1, var10);
            }
         } catch (Throwable var13) {
         }

         this.images.put(var1, var7);
      }

      if (var7 != null && var7 > 0 && !(var4 <= 0.0F) && !(var5 <= 0.0F)) {
         NanoVG.nvgImagePattern(this.vg, var2, var3, var4, var5, 0.0F, var7, Math.max(0.0F, Math.min(1.0F, var6 * this.alpha)), this.paint);
         NanoVG.nvgBeginPath(this.vg);
         NanoVG.nvgRect(this.vg, var2, var3, var4, var5);
         NanoVG.nvgFillPaint(this.vg, this.paint);
         NanoVG.nvgFill(this.vg);
      }
   }

   @Override
   public void circle(float var1, float var2, float var3, int var4) {
      NanoVG.nvgBeginPath(this.vg);
      NanoVG.nvgCircle(this.vg, var1, var2, var3);
      NanoVG.nvgFillColor(this.vg, this.col(var4, this.c1));
      NanoVG.nvgFill(this.vg);
   }

   @Override
   public void ring(float var1, float var2, float var3, float var4, int var5) {
      NanoVG.nvgBeginPath(this.vg);
      NanoVG.nvgCircle(this.vg, var1, var2, var3);
      NanoVG.nvgStrokeWidth(this.vg, var4);
      NanoVG.nvgStrokeColor(this.vg, this.col(var5, this.c1));
      NanoVG.nvgStroke(this.vg);
   }

   @Override
   public void arc(float var1, float var2, float var3, float var4, float var5, float var6, int var7) {
      if (!(var6 <= 0.05F)) {
         NanoVG.nvgBeginPath(this.vg);
         NanoVG.nvgArc(this.vg, var1, var2, var3, var4, var5, 2);
         NanoVG.nvgLineCap(this.vg, 1);
         NanoVG.nvgStrokeWidth(this.vg, var6);
         NanoVG.nvgStrokeColor(this.vg, this.col(var7, this.c1));
         NanoVG.nvgStroke(this.vg);
      }
   }

   @Override
   public void line(float var1, float var2, float var3, float var4, float var5, int var6) {
      NanoVG.nvgBeginPath(this.vg);
      NanoVG.nvgMoveTo(this.vg, var1, var2);
      NanoVG.nvgLineTo(this.vg, var3, var4);
      NanoVG.nvgLineCap(this.vg, 1);
      NanoVG.nvgStrokeWidth(this.vg, var5);
      NanoVG.nvgStrokeColor(this.vg, this.col(var6, this.c1));
      NanoVG.nvgStroke(this.vg);
   }

   @Override
   public void glow(float var1, float var2, float var3, int var4) {
      NanoVG.nvgRadialGradient(this.vg, var1, var2, 0.0F, var3, this.col(var4, this.c1), this.col(var4 & 16777215, this.c2), this.paint);
      NanoVG.nvgBeginPath(this.vg);
      NanoVG.nvgCircle(this.vg, var1, var2, var3);
      NanoVG.nvgFillPaint(this.vg, this.paint);
      NanoVG.nvgFill(this.vg);
   }

   @Override
   public float text(String var1, float var2, float var3, float var4, int var5, int var6, String var7) {
      if (var7 != null && !var7.isEmpty()) {
         NanoVG.nvgFontFace(this.vg, var1);
         NanoVG.nvgFontSize(this.vg, var2);
         NanoVG.nvgTextAlign(this.vg, var5);
         NanoVG.nvgFillColor(this.vg, this.col(var6, this.c1));
         if (this.crisp) {
            NanoVG.nvgCurrentTransform(this.vg, this.xf);
            if (Math.abs(this.xf[1]) < 1.0E-5F && Math.abs(this.xf[2]) < 1.0E-5F && Math.abs(this.xf[0]) > 1.0E-4F && Math.abs(this.xf[3]) > 1.0E-4F) {
               var3 = (Math.round(this.xf[0] * var3 + this.xf[4]) - this.xf[4]) / this.xf[0];
               var4 = (Math.round(this.xf[3] * var4 + this.xf[5]) - this.xf[5]) / this.xf[3];
            }
         }

         return NanoVG.nvgText(this.vg, var3, var4, var7) - var3;
      } else {
         return 0.0F;
      }
   }

   @Override
   public float textWidth(String var1, float var2, String var3) {
      if (var3 != null && !var3.isEmpty()) {
         NanoVG.nvgFontFace(this.vg, var1);
         NanoVG.nvgFontSize(this.vg, var2);
         NanoVG.nvgTextAlign(this.vg, 65);
         return NanoVG.nvgTextBounds(this.vg, 0.0F, 0.0F, var3, this.bounds);
      } else {
         return 0.0F;
      }
   }
}
