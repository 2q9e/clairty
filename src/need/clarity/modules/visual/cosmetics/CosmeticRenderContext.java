package need.clarity.modules.visual.cosmetics;

import java.util.ArrayDeque;
import java.util.function.Predicate;

public class CosmeticRenderContext {
   public final int primaryColor;
   public final int secondaryColor;
   public final double animationTime;
   public final boolean animate;
   public double zLayerOffset;
   public double[] cameraPosition;
   public Predicate<double[][]> quadVisibilityPredicate;
   protected final CosmeticSink sink;
   protected final double opacity;
   private CosmeticTransform worldTransform = CosmeticTransform.identity();
   private double renderScale = 1.0;
   private boolean mirrorX = false;
   private double[] localTransformMatrix = identityMatrix();
   private final ArrayDeque<double[]> transformStack;

   public CosmeticRenderContext(CosmeticSink sink, int primaryColor, int secondaryColor, double opacity, double animationTime, boolean animate) {
      this.transformStack = new ArrayDeque<>();
      this.sink = sink;
      this.primaryColor = primaryColor | 0xFF000000;
      this.secondaryColor = secondaryColor | 0xFF000000;
      this.opacity = opacity;
      this.animationTime = animationTime;
      this.animate = animate;
   }

   private static double[] identityMatrix() {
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

   public void setTransform(CosmeticTransform transform, double scale) {
      this.worldTransform = transform;
      this.renderScale = scale;
      this.localTransformMatrix = identityMatrix();
      this.transformStack.clear();
      this.mirrorX = false;
   }

   public double getRenderScale() {
      return this.renderScale;
   }

   public CosmeticRenderContext setMirrorX(boolean mirrorX) {
      this.mirrorX = mirrorX;
      return this;
   }

   public CosmeticRenderContext pushTransform() {
      this.transformStack.push((double[])this.localTransformMatrix.clone());
      return this;
   }

   public CosmeticRenderContext popTransform() {
      this.localTransformMatrix = this.transformStack.pop();
      return this;
   }

   public CosmeticRenderContext translate(double x, double y, double z) {
      double[] transform = this.localTransformMatrix;
      double translatedX = transform[9] + (this.localTransformMatrix[0] * x + this.localTransformMatrix[1] * y + this.localTransformMatrix[2] * z);
      transform[9] = translatedX;
      double translatedY = transform[10] + (this.localTransformMatrix[3] * x + this.localTransformMatrix[4] * y + this.localTransformMatrix[5] * z);
      transform[10] = translatedY;
      double translatedZ = transform[11] + (this.localTransformMatrix[6] * x + this.localTransformMatrix[7] * y + this.localTransformMatrix[8] * z);
      transform[11] = translatedZ;
      return this;
   }

   public CosmeticRenderContext scaleTransform(double scale) {
      for (int index = 0; index < 9; index++) {
         this.localTransformMatrix[index] *= scale;
      }

      return this;
   }

   public CosmeticRenderContext rotateY(double angle) {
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
      return this.composeRotation(rotationY);
   }

   public CosmeticRenderContext rotateX(double angle) {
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
      return this.composeRotation(rotationX);
   }

   public CosmeticRenderContext rotateZ(double angle) {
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
      return this.composeRotation(rotationZ);
   }

   private CosmeticRenderContext composeRotation(double... rotationMatrix) {
      double[] composedTransform = new double[12];

      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 3; column++) {
            composedTransform[row * 3 + column] = this.localTransformMatrix[row * 3] * rotationMatrix[column]
               + this.localTransformMatrix[row * 3 + 1] * rotationMatrix[3 + column]
               + this.localTransformMatrix[row * 3 + 2] * rotationMatrix[6 + column];
         }
      }

      composedTransform[9] = this.localTransformMatrix[9];
      composedTransform[10] = this.localTransformMatrix[10];
      composedTransform[11] = this.localTransformMatrix[11];
      this.localTransformMatrix = composedTransform;
      return this;
   }

   public double[] getCameraPositionInLocalSpace() {
      if (this.cameraPosition != null && this.renderScale != 0.0) {
         double worldOffsetX = this.cameraPosition[0] - this.worldTransform.translationX;
         double worldOffsetY = this.cameraPosition[1] - this.worldTransform.translationY;
         double worldOffsetZ = this.cameraPosition[2] - this.worldTransform.translationZ;
         double inverseScale = 1.0 / this.renderScale;
         double localCameraX = (this.worldTransform.xAxisX * worldOffsetX + this.worldTransform.xAxisY * worldOffsetY + this.worldTransform.xAxisZ * worldOffsetZ) * inverseScale;
         double localCameraY = (this.worldTransform.yAxisX * worldOffsetX + this.worldTransform.yAxisY * worldOffsetY + this.worldTransform.yAxisZ * worldOffsetZ) * inverseScale;
         double localCameraZ = (this.worldTransform.zAxisX * worldOffsetX + this.worldTransform.zAxisY * worldOffsetY + this.worldTransform.zAxisZ * worldOffsetZ) * inverseScale;
         if (this.mirrorX) {
            localCameraX = -localCameraX;
         }

         double cameraDeltaX = localCameraX - this.localTransformMatrix[9];
         double cameraDeltaY = localCameraY - this.localTransformMatrix[10];
         double cameraDeltaZ = localCameraZ - this.localTransformMatrix[11];
         double matrix00 = this.localTransformMatrix[0];
         double matrix01 = this.localTransformMatrix[1];
         double matrix02 = this.localTransformMatrix[2];
         double matrix10 = this.localTransformMatrix[3];
         double matrix11 = this.localTransformMatrix[4];
         double matrix12 = this.localTransformMatrix[5];
         double matrix20 = this.localTransformMatrix[6];
         double matrix21 = this.localTransformMatrix[7];
         double matrix22 = this.localTransformMatrix[8];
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

   public double getCameraAlignment(double[] referencePosition, double[] direction) {
      double[] cameraOffset = this.getCameraPositionInLocalSpace();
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

   public double[] transformPosition(double[] position) {
      double x = this.localTransformMatrix[0] * position[0] + this.localTransformMatrix[1] * position[1] + this.localTransformMatrix[2] * position[2] + this.localTransformMatrix[9];
      double y = this.localTransformMatrix[3] * position[0] + this.localTransformMatrix[4] * position[1] + this.localTransformMatrix[5] * position[2] + this.localTransformMatrix[10];
      double z = this.localTransformMatrix[6] * position[0] + this.localTransformMatrix[7] * position[1] + this.localTransformMatrix[8] * position[2] + this.localTransformMatrix[11];
      if (this.mirrorX) {
         x = -x;
      }

      return this.worldTransform.transformPosition(x * this.renderScale, y * this.renderScale, z * this.renderScale);
   }

   protected final int applyOpacity(int argbColor) {
      if (this.opacity >= 0.999) {
         return argbColor;
      }

      return need.clarity.modules.visual.cosmetics.CosmeticColorUtils.scaleAlpha(argbColor, this.opacity);
   }

   public void drawQuad(
      double[] firstVertex,
      double[] secondVertex,
      double[] thirdVertex,
      double[] fourthVertex,
      int firstColor,
      int secondColor,
      int thirdColor,
      int fourthColor
   ) {
      double[] transformedFirstVertex = this.transformPosition(firstVertex);
      double[] transformedSecondVertex = this.transformPosition(secondVertex);
      double[] transformedThirdVertex = this.transformPosition(thirdVertex);
      double[] transformedFourthVertex = this.transformPosition(fourthVertex);
      if (this.quadVisibilityPredicate != null) {
         double[][] transformedVertices = new double[][]{
            transformedFirstVertex, transformedSecondVertex, transformedThirdVertex, transformedFourthVertex
         };
         if (!this.quadVisibilityPredicate.test(transformedVertices)) {
            return;
         }
      }

      this.sink.quad(
         transformedFirstVertex,
         transformedSecondVertex,
         transformedThirdVertex,
         transformedFourthVertex,
         this.applyOpacity(firstColor),
         this.applyOpacity(secondColor),
         this.applyOpacity(thirdColor),
         this.applyOpacity(fourthColor)
      );
   }

   public void drawQuad(double[] firstVertex, double[] secondVertex, double[] thirdVertex, double[] fourthVertex, int color) {
      this.drawQuad(firstVertex, secondVertex, thirdVertex, fourthVertex, color, color, color, color);
   }

   public void drawTriangle(double[] firstVertex, double[] secondVertex, double[] thirdVertex, int firstColor, int secondColor, int thirdColor) {
      this.drawQuad(firstVertex, secondVertex, thirdVertex, thirdVertex, firstColor, secondColor, thirdColor, thirdColor);
   }

   public void drawTriangle(double[] firstVertex, double[] secondVertex, double[] thirdVertex, int color) {
      this.drawTriangle(firstVertex, secondVertex, thirdVertex, color, color, color);
   }

   public void drawLine(double[] start, double[] end, double startWidth, double endWidth, int startColor, int endColor) {
      double deltaX = end[0] - start[0];
      double deltaY = end[1] - start[1];
      double segmentLength = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
      if (!(segmentLength < 1.0E-9)) {
         double perpendicularX = -deltaY / segmentLength;
         double perpendicularY = deltaX / segmentLength;

         for (byte depthSide = -1; depthSide <= 1; depthSide += 2) {
            double layerZ = this.zLayerOffset + 0.005 * depthSide;
            this.drawQuad(
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
                  start[0] + perpendicularX * startWidth * 0.5, start[1] + perpendicularY * startWidth * 0.5, start[2] + layerZ
               ),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
                  start[0] - perpendicularX * startWidth * 0.5, start[1] - perpendicularY * startWidth * 0.5, start[2] + layerZ
               ),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
                  end[0] - perpendicularX * endWidth * 0.5, end[1] - perpendicularY * endWidth * 0.5, end[2] + layerZ
               ),
               need.clarity.modules.visual.cosmetics.CosmeticGeometry.vector3(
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
