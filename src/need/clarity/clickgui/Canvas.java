package need.clarity.clickgui;

public interface Canvas {
   int LEFT = 1;
   int CENTER = 2;
   int RIGHT = 4;
   int TOP = 8;
   int MIDDLE = 16;
   int BASELINE = 64;
   String REGULAR = "inter";
   String MEDIUM = "inter-med";
   String SEMIBOLD = "inter-sb";

   void save();

   void restore();

   void translate(float x, float y);

   void scale(float factor);

   void alpha(float alpha);

   void scissor(float x, float y, float width, float height);

   void rect(float x, float y, float width, float height, float cornerRadius, int color);

   void gradient(float x, float y, float width, float height, float cornerRadius, int startColor, int endColor, boolean horizontal);

   void stroke(float x, float y, float width, float height, float cornerRadius, float strokeWidth, int color);

   void strokeGradient(float x, float y, float width, float height, float cornerRadius, float strokeWidth, int startColor, int endColor);

   void shadow(float x, float y, float width, float height, float cornerRadius, float blurRadius, int color);

   void glass(float x, float y, float width, float height, float cornerRadius, float opacity);

   void circle(float centerX, float centerY, float radius, int color);

   void ring(float centerX, float centerY, float innerRadius, float outerRadius, int color);

   void arc(float centerX, float centerY, float radius, float startAngle, float endAngle, float strokeWidth, int color);

   void line(float startX, float startY, float endX, float endY, float strokeWidth, int color);

   void glow(float centerX, float centerY, float radius, int color);

   void image(String imagePath, float x, float y, float width, float height, float alpha);

   float text(String fontFace, float fontSize, float x, float y, int textAlignment, int color, String text);

   float textWidth(String fontFace, float fontSize, String text);

   default void rotate(float angleRadians) {
   }

   default void scale2(float scaleX, float scaleY) {
      this.scale((scaleX + scaleY) / 2.0F);
   }

   default boolean logo(float x, float y, float size, int color, float alpha) {
      return false;
   }

   default boolean hasSnapshot() {
      return false;
   }

   default void snapPiece(float[] points, float patternWidth, float patternHeight, float opacity) {
   }

   default void snapHole(float centerX, float centerY, float radius, float patternWidth, float patternHeight, float opacity) {
   }

   default void strokePoly(float[] points, float strokeWidth, int color) {
   }
}
