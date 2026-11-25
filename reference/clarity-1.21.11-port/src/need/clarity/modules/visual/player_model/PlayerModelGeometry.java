package need.clarity.modules.visual.player_model;

import need.clarity.util.OpaqueControlFlow;

public final class PlayerModelGeometry {
   private static final int k = -423139;
   private static final int l = -2594292;
   private static final int m = -9551068;
   private static final int n = -405080;
   private static final int o = -1;
   private static final int p = -16119286;
   private static final double q = 0.024;
   private static final double r = 0.27;
   private static final double s = 0.1;
   private static final double t = 0.27;
   private static final double u = 0.3;
   private static final double v = 0.4;
   private static final double w = 0.28;
   private static final double x = 0.4;
   private static final double y = 0.3;
   private static final double z = 0.28;
   public static final int a = 0;
   public static final int b = 1;
   public static final int c = 2;
   public static final int d = 3;
   public static final int e = 4;
   public static final int f = 5;
   public static final int g = 6;
   private static final int A = 0;
   private static final int B = 1;
   private static final int C = 2;
   private static final int D = 3;
   private static final int E = 4;
   private static final int F = 5;
   static final double h = 0.3;
   static final double i = 0.28;
   private static PlayerModelMesh[] G;
   static final double[][] j;

   private PlayerModelGeometry() {
   }

   public static PlayerModelMesh[] a() {
      PlayerModelMesh[] cachedMeshes = G;
      if (cachedMeshes != null) {
         return cachedMeshes;
      } else {
         PlayerModelMeshBuilder meshBuilder = new PlayerModelMeshBuilder();
         meshBuilder.a(-16119286);
         PlayerModelMesh[] meshes = new PlayerModelMesh[5];
         meshBuilder.a();
         double shellCenterY = 0.19;
         double shellRadiusY = 0.24;
         double shellRadiusZ = 0.21;
         meshBuilder.a(0.024, () -> meshBuilder.a(0.0, shellCenterY, 0.0, 0.27, shellRadiusY, shellRadiusZ, 20, 12, -423139));
         double[][] rimPoints = new double[9][];

         for (int pointIndex = 0; pointIndex <= 8; pointIndex++) {
            double pointY = shellCenterY - 0.2 + 0.36 * pointIndex / 8;
            double normalizedHeight = (pointY - shellCenterY) / shellRadiusY;
            double[] rimPoint = new double[3];
            double pointX = 0.0;
            rimPoint[0] = pointX;
            rimPoint[1] = pointY;
            double pointZ = shellRadiusZ * Math.sqrt(Math.max(0.0, 1.0 - normalizedHeight * normalizedHeight)) + 0.006;
            rimPoint[2] = pointZ;
            rimPoints[pointIndex] = rimPoint;
         }

         meshBuilder.a(rimPoints, 0.014, -16119286);
         PlayerModelMesh shellMesh = meshBuilder.b();
         meshes[0] = shellMesh;
         meshBuilder.a();
         meshBuilder.a(0.0, 0.28, 0.0);
         meshBuilder.a(0.024, () -> meshBuilder.a(0.0, 0.0, 0.0, 0.38, 0.36, 0.36, 24, 14, -423139));
         PlayerModelMesh sphereMesh = meshBuilder.b();
         meshes[1] = sphereMesh;
         meshBuilder.a();
         meshBuilder.a(0.0, 0.28, 0.0);
         double facialFeatureOffsetY = -0.01;
         meshBuilder.a(0.016, () -> meshBuilder.a(0.0, facialFeatureOffsetY, 0.27, 0.255, 0.175, 0.095, 18, 10, -2594292));
         meshBuilder.a(0.014, () -> meshBuilder.a(0.0, facialFeatureOffsetY, 0.29, 0.185, 0.12, 0.09, 16, 10, -405080));

         for (byte side = -1; side <= 1; side += 2) {
            double eyeOffsetX = side * 0.088;
            meshBuilder.a(0.01, () -> meshBuilder.a(eyeOffsetX, facialFeatureOffsetY + 0.005, 0.31, 0.082, 0.088, 0.07, 12, 8, -1));
         }

         for (byte side = -1; side <= 1; side += 2) {
            meshBuilder.a(side * 0.068, facialFeatureOffsetY + 0.005, 0.376, 0.02, 8, 5, -16119286);
         }

         PlayerModelMesh faceMesh = meshBuilder.b();
         meshes[2] = faceMesh;
         meshBuilder.a();
         meshBuilder.a(0.024, () -> meshBuilder.a(0.0, -0.13, 0.0, 0.075, 0.155, 0.075, 12, 8, -423139));
         meshBuilder.a(0.024, () -> meshBuilder.a(0.0, -0.3, 0.0, 0.085, 12, 8, -9551068));
         PlayerModelMesh upperBodyMesh = meshBuilder.b();
         meshes[3] = upperBodyMesh;
         meshBuilder.a();
         meshBuilder.a(0.024, () -> meshBuilder.a(-0.19, 0.02, 0.09, 12, -423139));
         meshBuilder.a(0.024, () -> meshBuilder.a(0.0, -0.215, 0.04, 0.1, 0.055, 0.15, 12, 8, -9551068));
         PlayerModelMesh lowerBodyMesh = meshBuilder.b();
         meshes[4] = lowerBodyMesh;
         G = meshes;
         return meshes;
      }
   }

   public static void a(double motionTime, double walkingAmplitude, double limbSwingProgress, boolean isCrouching, double headYaw, double headPitch, double[][] partTransforms) {
      double walkingRotation = Math.sin(motionTime) * walkingAmplitude * 0.7;
      double crouchRotation;
      if (isCrouching) {
         crouchRotation = 0.4;
      } else {
         crouchRotation = 0.0;
      }

      double limbSwingSine = Math.sin(limbSwingProgress * Math.PI);
      double[] bodyTransform = partTransforms[0];
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(bodyTransform, 0.0, 0.27, 0.0);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(bodyTransform, crouchRotation);
      double[] headTransform = partTransforms[1];
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(headTransform, 0.0, 0.27 + 0.4 * Math.cos(crouchRotation), 0.4 * Math.sin(crouchRotation));
      need.clarity.modules.visual.player_model.AffineMatrix3x4.c(headTransform, headYaw);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(headTransform, headPitch);
      a(bodyTransform, partTransforms[2], 0.27, 0.28, -walkingRotation - limbSwingSine * 1.6);
      a(bodyTransform, partTransforms[3], -0.27, -0.28, walkingRotation);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(partTransforms[4], 0.1, 0.27, 0.0);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(partTransforms[4], walkingRotation);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(partTransforms[5], -0.1, 0.27, 0.0);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(partTransforms[5], -walkingRotation);
   }

   private static void a(double[] parentTransform, double[] childTransform, double childOffsetX, double childRotationZ, double childRotationX) {
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(parentTransform, childTransform);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.a(childTransform, childOffsetX, 0.3, 0.0);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.d(childTransform, childRotationZ);
      need.clarity.modules.visual.player_model.AffineMatrix3x4.b(childTransform, childRotationX);
   }

   public static void a(double[] sourceTransform, double[] pivotedTransform) {
      double pivotX = need.clarity.modules.visual.player_model.AffineMatrix3x4.c(sourceTransform, 0.0, -0.3, 0.0);
      pivotedTransform[0] = pivotX;
      double pivotY = need.clarity.modules.visual.player_model.AffineMatrix3x4.d(sourceTransform, 0.0, -0.3, 0.0);
      pivotedTransform[1] = pivotY;
      double pivotZ = need.clarity.modules.visual.player_model.AffineMatrix3x4.e(sourceTransform, 0.0, -0.3, 0.0);
      pivotedTransform[2] = pivotZ;
      double basisXx = sourceTransform[0];
      pivotedTransform[3] = basisXx;
      double basisYx = sourceTransform[4];
      pivotedTransform[4] = basisYx;
      double basisZx = sourceTransform[8];
      pivotedTransform[5] = basisZx;
      double basisXy = sourceTransform[1];
      pivotedTransform[6] = basisXy;
      double basisYy = sourceTransform[5];
      pivotedTransform[7] = basisYy;
      double basisZy = sourceTransform[9];
      pivotedTransform[8] = basisZy;
      double basisXz = sourceTransform[2];
      pivotedTransform[9] = basisXz;
      double basisYz = sourceTransform[6];
      pivotedTransform[10] = basisYz;
      double basisZz = sourceTransform[10];
      pivotedTransform[11] = basisZz;
   }

   static PlayerModelMesh a(int modelPartType) {
      PlayerModelMesh[] meshes = a();

      return switch (OpaqueControlFlow.transformSwitchKey(modelPartType ^ 1892807309)) {
         case 177648928 -> meshes[0];
         case 177648930, 177648932 -> meshes[3];
         case 177648958 -> meshes[1];
         default -> meshes[4];
      };
   }

   static PlayerModelMesh b() {
      return a()[2];
   }

   static {
      double[][] partAnchorPositions = new double[6][];
      double[] bodyAnchor = new double[3];
      double bodyAnchorX = 0.0;
      bodyAnchor[0] = bodyAnchorX;
      double bodyAnchorY = 0.47000000000000003;
      bodyAnchor[1] = bodyAnchorY;
      double bodyAnchorZ = 0.0;
      bodyAnchor[2] = bodyAnchorZ;
      partAnchorPositions[0] = bodyAnchor;
      Object absentHeadAnchor = null;
      partAnchorPositions[1] = (double[])absentHeadAnchor;
      double[] positiveArmAnchor = new double[3];
      double positiveArmAnchorX = 0.27;
      positiveArmAnchor[0] = positiveArmAnchorX;
      double positiveArmAnchorY = 0.47000000000000003;
      positiveArmAnchor[1] = positiveArmAnchorY;
      double positiveArmAnchorZ = 0.0;
      positiveArmAnchor[2] = positiveArmAnchorZ;
      partAnchorPositions[2] = positiveArmAnchor;
      double[] negativeArmAnchor = new double[3];
      double negativeArmAnchorX = -0.27;
      negativeArmAnchor[0] = negativeArmAnchorX;
      double negativeArmAnchorY = 0.47000000000000003;
      negativeArmAnchor[1] = negativeArmAnchorY;
      double negativeArmAnchorZ = 0.0;
      negativeArmAnchor[2] = negativeArmAnchorZ;
      partAnchorPositions[3] = negativeArmAnchor;
      double[] positiveLegAnchor = new double[3];
      double positiveLegAnchorX = 0.1;
      positiveLegAnchor[0] = positiveLegAnchorX;
      double positiveLegAnchorY = 0.13;
      positiveLegAnchor[1] = positiveLegAnchorY;
      double positiveLegAnchorZ = 0.0;
      positiveLegAnchor[2] = positiveLegAnchorZ;
      partAnchorPositions[4] = positiveLegAnchor;
      double[] negativeLegAnchor = new double[3];
      double negativeLegAnchorX = -0.1;
      negativeLegAnchor[0] = negativeLegAnchorX;
      double negativeLegAnchorY = 0.13;
      negativeLegAnchor[1] = negativeLegAnchorY;
      double negativeLegAnchorZ = 0.0;
      negativeLegAnchor[2] = negativeLegAnchorZ;
      partAnchorPositions[5] = negativeLegAnchor;
      j = partAnchorPositions;
   }
}
