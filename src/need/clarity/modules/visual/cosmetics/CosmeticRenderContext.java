package need.clarity.modules.visual.cosmetics;

import java.util.ArrayDeque;
import java.util.function.Predicate;

public class CosmeticRenderContext {
   public final int a;
   public final int b;
   public final double c;
   public final boolean d;
   public double e;
   public double[] f;
   public Predicate<double[][]> g;
   protected final CosmeticSink h;
   protected final double i;
   private CosmeticTransform j = CosmeticTransform.a();
   private double k = 1.0;
   private boolean l = false;
   private double[] m = e();
   private final ArrayDeque<double[]> n;

   public CosmeticRenderContext(CosmeticSink sink, int primaryColor, int secondaryColor, double opacity, double animationTime, boolean animate) {
      this.n = new ArrayDeque<>();
      this.h = sink;
      this.a = primaryColor | 0xFF000000;
      this.b = secondaryColor | 0xFF000000;
      this.i = opacity;
      this.c = animationTime;
      this.d = animate;
   }

   private static double[] e() {
      double[] identityTransform = new double[12];
      identityTransform[0] = 1.0;
      identityTransform[1] = 0.0;
      identityTransform[2] = 0.0;
      identityTransform[3] = 0.0;
      identityTransform[4] = 1.0;
      identityTransform[5] = 0.0;
      identityTransform[6] = 0.0;
      identityTransform[7] = 0.0;
      identityTransform[8] = 1.0;
      identityTransform[9] = 0.0;
      identityTransform[10] = 0.0;
      identityTransform[11] = 0.0;
      return identityTransform;
   }

   public void a(CosmeticTransform transform, double scale) {
      this.j = transform;
      this.k = scale;
      this.m = e();
      this.n.clear();
      this.l = false;
   }

   public double a() {
      return this.k;
   }

   public CosmeticRenderContext a(boolean mirrorX) {
      this.l = mirrorX;
      return this;
   }

   public CosmeticRenderContext b() {
      this.n.push((double[])this.m.clone());
      return this;
   }

   public CosmeticRenderContext c() {
      this.m = this.n.pop();
      return this;
   }

   public CosmeticRenderContext a(double x, double y, double z) {
      double[] transform = this.m;
      double translatedX = transform[9] + (this.m[0] * x + this.m[1] * y + this.m[2] * z);
      transform[9] = translatedX;
      double translatedY = transform[10] + (this.m[3] * x + this.m[4] * y + this.m[5] * z);
      transform[10] = translatedY;
      double translatedZ = transform[11] + (this.m[6] * x + this.m[7] * y + this.m[8] * z);
      transform[11] = translatedZ;
      return this;
   }

   public CosmeticRenderContext a(double scale) {
      for (int index = 0; index < 9; index++) {
         this.m[index] *= scale;
      }

      return this;
   }

   public CosmeticRenderContext b(double angle) {
      double cosine = Math.cos(angle);
      double sine = Math.sin(angle);
      double[] rotationY = new double[9];
      rotationY[0] = cosine;
      rotationY[1] = 0.0;
      rotationY[2] = sine;
      rotationY[3] = 0.0;
      rotationY[4] = 1.0;
      rotationY[5] = 0.0;
      rotationY[6] = -sine;
      rotationY[7] = 0.0;
      rotationY[8] = cosine;
      return this.b(rotationY);
   }

   public CosmeticRenderContext c(double angle) {
      double cosine = Math.cos(angle);
      double sine = Math.sin(angle);
      double[] rotationX = new double[9];
      rotationX[0] = 1.0;
      rotationX[1] = 0.0;
      rotationX[2] = 0.0;
      rotationX[3] = 0.0;
      rotationX[4] = cosine;
      rotationX[5] = -sine;
      rotationX[6] = 0.0;
      rotationX[7] = sine;
      rotationX[8] = cosine;
      return this.b(rotationX);
   }

   public CosmeticRenderContext d(double angle) {
      double cosine = Math.cos(angle);
      double sine = Math.sin(angle);
      double[] rotationZ = new double[9];
      rotationZ[0] = cosine;
      rotationZ[1] = -sine;
      rotationZ[2] = 0.0;
      rotationZ[3] = sine;
      rotationZ[4] = cosine;
      rotationZ[5] = 0.0;
      rotationZ[6] = 0.0;
      rotationZ[7] = 0.0;
      rotationZ[8] = 1.0;
      return this.b(rotationZ);
   }

   private CosmeticRenderContext b(double... rotationMatrix) {
      double[] composedTransform = new double[12];

      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 3; column++) {
            composedTransform[row * 3 + column] = this.m[row * 3] * rotationMatrix[column]
               + this.m[row * 3 + 1] * rotationMatrix[3 + column]
               + this.m[row * 3 + 2] * rotationMatrix[6 + column];
         }
      }

      composedTransform[9] = this.m[9];
      composedTransform[10] = this.m[10];
      composedTransform[11] = this.m[11];
      this.m = composedTransform;
      return this;
   }

   public double[] d() {
      if (this.f != null && this.k != 0.0) {
         double worldOffsetX = this.f[0] - this.j.a;
         double worldOffsetY = this.f[1] - this.j.b;
         double worldOffsetZ = this.f[2] - this.j.c;
         double inverseScale = 1.0 / this.k;
         double localCameraX = (this.j.d * worldOffsetX + this.j.e * worldOffsetY + this.j.f * worldOffsetZ) * inverseScale;
         double localCameraY = (this.j.g * worldOffsetX + this.j.h * worldOffsetY + this.j.i * worldOffsetZ) * inverseScale;
         double localCameraZ = (this.j.j * worldOffsetX + this.j.k * worldOffsetY + this.j.l * worldOffsetZ) * inverseScale;
         if (this.l) {
            localCameraX = -localCameraX;
         }

         double cameraDeltaX = localCameraX - this.m[9];
         double cameraDeltaY = localCameraY - this.m[10];
         double cameraDeltaZ = localCameraZ - this.m[11];
         double matrix00 = this.m[0];
         double matrix01 = this.m[1];
         double matrix02 = this.m[2];
         double matrix10 = this.m[3];
         double matrix11 = this.m[4];
         double matrix12 = this.m[5];
         double matrix20 = this.m[6];
         double matrix21 = this.m[7];
         double matrix22 = this.m[8];
         double determinant = matrix00 * (matrix11 * matrix22 - matrix12 * matrix21)
            - matrix01 * (matrix10 * matrix22 - matrix12 * matrix20)
            + matrix02 * (matrix10 * matrix21 - matrix11 * matrix20);
         if (Math.abs(determinant) < 1.0E-12) {
            return null;
         } else {
            double inverseDeterminant = 1.0 / determinant;
            double[] cameraPositionInLocalTransform = new double[3];
            cameraPositionInLocalTransform[0] = (
               (matrix11 * matrix22 - matrix12 * matrix21) * cameraDeltaX
                  + (matrix02 * matrix21 - matrix01 * matrix22) * cameraDeltaY
                  + (matrix01 * matrix12 - matrix02 * matrix11) * cameraDeltaZ
            ) * inverseDeterminant;
            cameraPositionInLocalTransform[1] = (
               (matrix12 * matrix20 - matrix10 * matrix22) * cameraDeltaX
                  + (matrix00 * matrix22 - matrix02 * matrix20) * cameraDeltaY
                  + (matrix02 * matrix10 - matrix00 * matrix12) * cameraDeltaZ
            ) * inverseDeterminant;
            cameraPositionInLocalTransform[2] = (
               (matrix10 * matrix21 - matrix11 * matrix20) * cameraDeltaX
                  + (matrix01 * matrix20 - matrix00 * matrix21) * cameraDeltaY
                  + (matrix00 * matrix11 - matrix01 * matrix10) * cameraDeltaZ
            ) * inverseDeterminant;
            return cameraPositionInLocalTransform;
         }
      } else {
         return null;
      }
   }

   public double a(double[] referencePosition, double[] direction) {
      double[] cameraOffset = this.d();
      if (cameraOffset == null) {
         return 0.5;
      } else {
         double offsetX = cameraOffset[0] - referencePosition[0];
         double offsetY = cameraOffset[1] - referencePosition[1];
         double offsetZ = cameraOffset[2] - referencePosition[2];
         double offsetLength = Math.sqrt(offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ);
         double directionLength = Math.sqrt(direction[0] * direction[0] + direction[1] * direction[1] + direction[2] * direction[2]);
         return !(offsetLength < 1.0E-9) && !(directionLength < 1.0E-9)
            ? Math.abs((offsetX * direction[0] + offsetY * direction[1] + offsetZ * direction[2]) / (offsetLength * directionLength))
            : 0.5;
      }
   }

   public double[] a(double[] position) {
      double x = this.m[0] * position[0] + this.m[1] * position[1] + this.m[2] * position[2] + this.m[9];
      double y = this.m[3] * position[0] + this.m[4] * position[1] + this.m[5] * position[2] + this.m[10];
      double z = this.m[6] * position[0] + this.m[7] * position[1] + this.m[8] * position[2] + this.m[11];
      if (this.l) {
         x = -x;
      }

      return this.j.a(x * this.k, y * this.k, z * this.k);
   }

   protected final int a(int argbColor) {
      if (this.i >= 0.999) {
         return argbColor;
      }

      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.a(argbColor, this.i);
   }

   public void a(
      double[] firstVertex,
      double[] secondVertex,
      double[] thirdVertex,
      double[] fourthVertex,
      int firstColor,
      int secondColor,
      int thirdColor,
      int fourthColor
   ) {
      double[] transformedFirstVertex = this.a(firstVertex);
      double[] transformedSecondVertex = this.a(secondVertex);
      double[] transformedThirdVertex = this.a(thirdVertex);
      double[] transformedFourthVertex = this.a(fourthVertex);
      if (this.g != null) {
         double[][] transformedVertices = new double[][]{
            transformedFirstVertex, transformedSecondVertex, transformedThirdVertex, transformedFourthVertex
         };
         if (!this.g.test(transformedVertices)) {
            return;
         }
      }

      this.h.quad(
         transformedFirstVertex,
         transformedSecondVertex,
         transformedThirdVertex,
         transformedFourthVertex,
         this.a(firstColor),
         this.a(secondColor),
         this.a(thirdColor),
         this.a(fourthColor)
      );
   }

   public void a(double[] firstVertex, double[] secondVertex, double[] thirdVertex, double[] fourthVertex, int color) {
      this.a(firstVertex, secondVertex, thirdVertex, fourthVertex, color, color, color, color);
   }

   public void a(double[] firstVertex, double[] secondVertex, double[] thirdVertex, int firstColor, int secondColor, int thirdColor) {
      this.a(firstVertex, secondVertex, thirdVertex, thirdVertex, firstColor, secondColor, thirdColor, thirdColor);
   }

   public void a(double[] firstVertex, double[] secondVertex, double[] thirdVertex, int color) {
      this.a(firstVertex, secondVertex, thirdVertex, color, color, color);
   }

   public void a(double[] start, double[] end, double startWidth, double endWidth, int startColor, int endColor) {
      double deltaX = end[0] - start[0];
      double deltaY = end[1] - start[1];
      double segmentLength = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
      if (!(segmentLength < 1.0E-9)) {
         double perpendicularX = -deltaY / segmentLength;
         double perpendicularY = deltaX / segmentLength;

         for (byte depthSide = -1; depthSide <= 1; depthSide += 2) {
            double layerZ = this.e + 0.005 * depthSide;
            this.a(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
                  start[0] + perpendicularX * startWidth * 0.5, start[1] + perpendicularY * startWidth * 0.5, start[2] + layerZ
               ),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
                  start[0] - perpendicularX * startWidth * 0.5, start[1] - perpendicularY * startWidth * 0.5, start[2] + layerZ
               ),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
                  end[0] - perpendicularX * endWidth * 0.5, end[1] - perpendicularY * endWidth * 0.5, end[2] + layerZ
               ),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.a(
                  end[0] + perpendicularX * endWidth * 0.5, end[1] + perpendicularY * endWidth * 0.5, end[2] + layerZ
               ),
               startColor,
               startColor,
               endColor,
               endColor
            );
         }
      }
   }
}
