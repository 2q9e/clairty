package need.clarity.modules.visual.player_model;

public final class AffineMatrix3x4 {
   private static final double[] MULTIPLICATION_SCRATCH = new double[12];

   private AffineMatrix3x4() {
   }

   public static double[] identity() {
      double[] identity = new double[12];
      identity[0] = 1.0;
      identity[1] = 0.0;
      identity[2] = 0.0;
      identity[3] = 0.0;
      identity[4] = 0.0;
      identity[5] = 1.0;
      identity[6] = 0.0;
      identity[7] = 0.0;
      identity[8] = 0.0;
      identity[9] = 0.0;
      identity[10] = 1.0;
      identity[11] = 0.0;
      return identity;
   }

   public static void setIdentity(double[] matrix) {
      matrix[0] = 1.0;
      matrix[1] = 0.0;
      matrix[2] = 0.0;
      matrix[3] = 0.0;
      matrix[4] = 0.0;
      matrix[5] = 1.0;
      matrix[6] = 0.0;
      matrix[7] = 0.0;
      matrix[8] = 0.0;
      matrix[9] = 0.0;
      matrix[10] = 1.0;
      matrix[11] = 0.0;
   }

   public static void copy(double[] source, double[] destination) {
      System.arraycopy(source, 0, destination, 0, 12);
   }

   public static void multiply(double[] leftMatrix, double[] rightMatrix, double[] resultMatrix) {
      double[] scratchMatrix = MULTIPLICATION_SCRATCH;

      for (int rowIndex = 0; rowIndex < 3; rowIndex++) {
         int rowOffset = rowIndex * 4;
         double leftX = leftMatrix[rowOffset];
         double leftY = leftMatrix[rowOffset + 1];
         double leftZ = leftMatrix[rowOffset + 2];
         scratchMatrix[rowOffset] = leftX * rightMatrix[0] + leftY * rightMatrix[4] + leftZ * rightMatrix[8];
         scratchMatrix[rowOffset + 1] = leftX * rightMatrix[1] + leftY * rightMatrix[5] + leftZ * rightMatrix[9];
         scratchMatrix[rowOffset + 2] = leftX * rightMatrix[2] + leftY * rightMatrix[6] + leftZ * rightMatrix[10];
         scratchMatrix[rowOffset + 3] = leftX * rightMatrix[3] + leftY * rightMatrix[7] + leftZ * rightMatrix[11] + leftMatrix[rowOffset + 3];
      }

      System.arraycopy(scratchMatrix, 0, resultMatrix, 0, 12);
   }

   public static void translate(double[] matrix, double translateX, double translateY, double translateZ) {
      double translatedX = matrix[3] + (matrix[0] * translateX + matrix[1] * translateY + matrix[2] * translateZ);
      matrix[3] = translatedX;
      double translatedY = matrix[7] + (matrix[4] * translateX + matrix[5] * translateY + matrix[6] * translateZ);
      matrix[7] = translatedY;
      double translatedZ = matrix[11] + (matrix[8] * translateX + matrix[9] * translateY + matrix[10] * translateZ);
      matrix[11] = translatedZ;
   }

   public static void scaleBasis(double[] matrix, double scale) {
      double scaledRow0Column0 = matrix[0] * scale;
      matrix[0] = scaledRow0Column0;
      double scaledRow0Column1 = matrix[1] * scale;
      matrix[1] = scaledRow0Column1;
      double scaledRow0Column2 = matrix[2] * scale;
      matrix[2] = scaledRow0Column2;
      double scaledRow1Column0 = matrix[4] * scale;
      matrix[4] = scaledRow1Column0;
      double scaledRow1Column1 = matrix[5] * scale;
      matrix[5] = scaledRow1Column1;
      double scaledRow1Column2 = matrix[6] * scale;
      matrix[6] = scaledRow1Column2;
      double scaledRow2Column0 = matrix[8] * scale;
      matrix[8] = scaledRow2Column0;
      double scaledRow2Column1 = matrix[9] * scale;
      matrix[9] = scaledRow2Column1;
      double scaledRow2Column2 = matrix[10] * scale;
      matrix[10] = scaledRow2Column2;
   }

   public static void rotateX(double[] matrix, double angleRadians) {
      if (angleRadians != 0.0) {
         double cosine = Math.cos(angleRadians);
         double sine = Math.sin(angleRadians);

         for (byte rowOffset = 0; rowOffset < 12; rowOffset += 4) {
            double rowY = matrix[rowOffset + 1];
            double rowZ = matrix[rowOffset + 2];
            matrix[rowOffset + 1] = rowY * cosine + rowZ * sine;
            matrix[rowOffset + 2] = -rowY * sine + rowZ * cosine;
         }
      }
   }

   public static void rotateY(double[] matrix, double angleRadians) {
      if (angleRadians != 0.0) {
         double cosine = Math.cos(angleRadians);
         double sine = Math.sin(angleRadians);

         for (byte rowOffset = 0; rowOffset < 12; rowOffset += 4) {
            double rowX = matrix[rowOffset];
            double rowZ = matrix[rowOffset + 2];
            matrix[rowOffset] = rowX * cosine - rowZ * sine;
            matrix[rowOffset + 2] = rowX * sine + rowZ * cosine;
         }
      }
   }

   public static void rotateZ(double[] matrix, double angleRadians) {
      if (angleRadians != 0.0) {
         double cosine = Math.cos(angleRadians);
         double sine = Math.sin(angleRadians);

         for (byte rowOffset = 0; rowOffset < 12; rowOffset += 4) {
            double rowX = matrix[rowOffset];
            double rowY = matrix[rowOffset + 1];
            matrix[rowOffset] = rowX * cosine + rowY * sine;
            matrix[rowOffset + 1] = -rowX * sine + rowY * cosine;
         }
      }
   }

   public static void setTranslation(double[] matrix, double translateX, double translateY, double translateZ) {
      setIdentity(matrix);
      matrix[3] = translateX;
      matrix[7] = translateY;
      matrix[11] = translateZ;
   }

   public static double transformX(double[] matrix, double coordinateX, double coordinateY, double coordinateZ) {
      return matrix[0] * coordinateX + matrix[1] * coordinateY + matrix[2] * coordinateZ + matrix[3];
   }

   public static double transformY(double[] matrix, double coordinateX, double coordinateY, double coordinateZ) {
      return matrix[4] * coordinateX + matrix[5] * coordinateY + matrix[6] * coordinateZ + matrix[7];
   }

   public static double transformZ(double[] matrix, double coordinateX, double coordinateY, double coordinateZ) {
      return matrix[8] * coordinateX + matrix[9] * coordinateY + matrix[10] * coordinateZ + matrix[11];
   }
}
