package need.clarity.modules.visual.player_model;

import need.clarity.util.OpaqueControlFlow;

public final class PlayerModelGeometry {
   private static final int PRIMARY_ORANGE_COLOR = -423139;
   private static final int FACE_ORANGE_COLOR = -2594292;
   private static final int DARK_BROWN_COLOR = -9551068;
   private static final int LIGHT_FACE_COLOR = -405080;
   private static final int WHITE_COLOR = -1;
   private static final int DEPTH_OFFSET_COLOR = -16119286;
   private static final int MESH_COUNT = 5;
   private static final int BODY_MESH_INDEX = 0;
   private static final int HEAD_MESH_INDEX = 1;
   private static final int FACE_MESH_INDEX = 2;
   private static final int ARM_MESH_INDEX = 3;
   private static final int LEG_MESH_INDEX = 4;
   private static final double OUTLINE_DEPTH_SIZE = 0.024;
   private static final double BODY_CENTER_Y = 0.27;
   private static final double LEG_SIDE_OFFSET = 0.1;
   private static final double BODY_ORIGIN_Y = 0.27;
   private static final double LIMB_PIVOT_Y = 0.3;
   private static final double HEAD_PIVOT_DISTANCE = 0.4;
   private static final double LIMB_RADIUS = 0.28;
   private static final double HEAD_PIVOT_HEIGHT = 0.4;
   private static final double MODEL_PIVOT_Y = 0.3;
   private static final double LEG_RADIUS = 0.28;
   public static final int BODY_PART_INDEX = 0;
   public static final int HEAD_PART_INDEX = 1;
   public static final int RIGHT_ARM_PART_INDEX = 2;
   public static final int LEFT_ARM_PART_INDEX = 3;
   public static final int RIGHT_LEG_PART_INDEX = 4;
   public static final int LEFT_LEG_PART_INDEX = 5;
   public static final int PART_COUNT = 6;
   private static final int BODY_PART_CODE = 0;
   private static final int HEAD_PART_CODE = 1;
   private static final int RIGHT_ARM_PART_CODE = 2;
   private static final int LEFT_ARM_PART_CODE = 3;
   private static final int RIGHT_LEG_PART_CODE = 4;
   private static final int LEFT_LEG_PART_CODE = 5;
   static final double LIMB_ANCHOR_HEIGHT = 0.3;
   static final double PART_ANCHOR_RADIUS = 0.28;
   private static PlayerModelMesh[] cachedMeshes;
   static final double[][] PART_ANCHOR_POSITIONS;

   private PlayerModelGeometry() {
   }

   public static PlayerModelMesh[] getMeshes() {
      PlayerModelMesh[] existingMeshes = cachedMeshes;
      if (existingMeshes != null) {
         return existingMeshes;
      } else {
         PlayerModelMeshBuilder meshBuilder = new PlayerModelMeshBuilder();
         meshBuilder.setDepthOffsetColor(DEPTH_OFFSET_COLOR);
         PlayerModelMesh[] meshes = new PlayerModelMesh[MESH_COUNT];
         meshBuilder.reset();
         double shellCenterY = 0.19;
         double shellRadiusY = 0.24;
         double shellRadiusZ = 0.21;
         meshBuilder.addExpandedAndBaseGeometry(OUTLINE_DEPTH_SIZE, () -> meshBuilder.addEllipsoid(0.0, shellCenterY, 0.0, 0.27, shellRadiusY, shellRadiusZ, 20, 12, PRIMARY_ORANGE_COLOR));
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

         meshBuilder.addRibbon(rimPoints, 0.014, DEPTH_OFFSET_COLOR);
         PlayerModelMesh shellMesh = meshBuilder.buildMesh();
         meshes[BODY_MESH_INDEX] = shellMesh;
         meshBuilder.reset();
         meshBuilder.translate(0.0, 0.28, 0.0);
         meshBuilder.addExpandedAndBaseGeometry(OUTLINE_DEPTH_SIZE, () -> meshBuilder.addEllipsoid(0.0, 0.0, 0.0, 0.38, 0.36, 0.36, 24, 14, PRIMARY_ORANGE_COLOR));
         PlayerModelMesh sphereMesh = meshBuilder.buildMesh();
         meshes[HEAD_MESH_INDEX] = sphereMesh;
         meshBuilder.reset();
         meshBuilder.translate(0.0, 0.28, 0.0);
         double facialFeatureOffsetY = -0.01;
         meshBuilder.addExpandedAndBaseGeometry(0.016, () -> meshBuilder.addEllipsoid(0.0, facialFeatureOffsetY, 0.27, 0.255, 0.175, 0.095, 18, 10, FACE_ORANGE_COLOR));
         meshBuilder.addExpandedAndBaseGeometry(0.014, () -> meshBuilder.addEllipsoid(0.0, facialFeatureOffsetY, 0.29, 0.185, 0.12, 0.09, 16, 10, LIGHT_FACE_COLOR));

         for (byte side = -1; side <= 1; side += 2) {
            double eyeOffsetX = side * 0.088;
            meshBuilder.addExpandedAndBaseGeometry(0.01, () -> meshBuilder.addEllipsoid(eyeOffsetX, facialFeatureOffsetY + 0.005, 0.31, 0.082, 0.088, 0.07, 12, 8, WHITE_COLOR));
         }

         for (byte side = -1; side <= 1; side += 2) {
            meshBuilder.addSphere(side * 0.068, facialFeatureOffsetY + 0.005, 0.376, 0.02, 8, 5, DEPTH_OFFSET_COLOR);
         }

         PlayerModelMesh faceMesh = meshBuilder.buildMesh();
         meshes[FACE_MESH_INDEX] = faceMesh;
         meshBuilder.reset();
         meshBuilder.addExpandedAndBaseGeometry(OUTLINE_DEPTH_SIZE, () -> meshBuilder.addEllipsoid(0.0, -0.13, 0.0, 0.075, 0.155, 0.075, 12, 8, PRIMARY_ORANGE_COLOR));
         meshBuilder.addExpandedAndBaseGeometry(OUTLINE_DEPTH_SIZE, () -> meshBuilder.addSphere(0.0, -0.3, 0.0, 0.085, 12, 8, DARK_BROWN_COLOR));
         PlayerModelMesh armMesh = meshBuilder.buildMesh();
         meshes[ARM_MESH_INDEX] = armMesh;
         meshBuilder.reset();
         meshBuilder.addExpandedAndBaseGeometry(OUTLINE_DEPTH_SIZE, () -> meshBuilder.addCylinder(-0.19, 0.02, 0.09, 12, PRIMARY_ORANGE_COLOR));
         meshBuilder.addExpandedAndBaseGeometry(OUTLINE_DEPTH_SIZE, () -> meshBuilder.addEllipsoid(0.0, -0.215, 0.04, 0.1, 0.055, 0.15, 12, 8, DARK_BROWN_COLOR));
         PlayerModelMesh legMesh = meshBuilder.buildMesh();
         meshes[LEG_MESH_INDEX] = legMesh;
         cachedMeshes = meshes;
         return meshes;
      }
   }

   public static void buildPartTransforms(double motionTime, double walkingAmplitude, double limbSwingProgress, boolean isCrouching, double headYaw, double headPitch, double[][] partTransforms) {
      double walkingRotation = Math.sin(motionTime) * walkingAmplitude * 0.7;
      double crouchRotation;
      if (isCrouching) {
         crouchRotation = 0.4;
      } else {
         crouchRotation = 0.0;
      }

      double limbSwingSine = Math.sin(limbSwingProgress * Math.PI);
      double[] bodyTransform = partTransforms[BODY_PART_INDEX];
      AffineMatrix3x4.setTranslation(bodyTransform, 0.0, 0.27, 0.0);
      AffineMatrix3x4.rotateX(bodyTransform, crouchRotation);
      double[] headTransform = partTransforms[HEAD_PART_INDEX];
      AffineMatrix3x4.setTranslation(headTransform, 0.0, 0.27 + 0.4 * Math.cos(crouchRotation), 0.4 * Math.sin(crouchRotation));
      AffineMatrix3x4.rotateY(headTransform, headYaw);
      AffineMatrix3x4.rotateX(headTransform, headPitch);
      setChildTransform(bodyTransform, partTransforms[RIGHT_ARM_PART_INDEX], 0.27, 0.28, -walkingRotation - limbSwingSine * 1.6);
      setChildTransform(bodyTransform, partTransforms[LEFT_ARM_PART_INDEX], -0.27, -0.28, walkingRotation);
      AffineMatrix3x4.setTranslation(partTransforms[RIGHT_LEG_PART_INDEX], 0.1, 0.27, 0.0);
      AffineMatrix3x4.rotateX(partTransforms[RIGHT_LEG_PART_INDEX], walkingRotation);
      AffineMatrix3x4.setTranslation(partTransforms[LEFT_LEG_PART_INDEX], -0.1, 0.27, 0.0);
      AffineMatrix3x4.rotateX(partTransforms[LEFT_LEG_PART_INDEX], -walkingRotation);
   }

   private static void setChildTransform(double[] parentTransform, double[] childTransform, double childOffsetX, double childRotationZ, double childRotationX) {
      AffineMatrix3x4.copy(parentTransform, childTransform);
      AffineMatrix3x4.translate(childTransform, childOffsetX, 0.3, 0.0);
      AffineMatrix3x4.rotateZ(childTransform, childRotationZ);
      AffineMatrix3x4.rotateX(childTransform, childRotationX);
   }

   public static void writeHandPoseTransform(double[] sourceTransform, double[] pivotedTransform) {
      double pivotX = AffineMatrix3x4.transformX(sourceTransform, 0.0, -0.3, 0.0);
      pivotedTransform[0] = pivotX;
      double pivotY = AffineMatrix3x4.transformY(sourceTransform, 0.0, -0.3, 0.0);
      pivotedTransform[1] = pivotY;
      double pivotZ = AffineMatrix3x4.transformZ(sourceTransform, 0.0, -0.3, 0.0);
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

   static PlayerModelMesh meshForPart(int partIndex) {
      PlayerModelMesh[] meshes = getMeshes();

      return switch (OpaqueControlFlow.transformSwitchKey(partIndex ^ 1892807309)) {
         case 177648928 -> meshes[BODY_MESH_INDEX];
         case 177648930, 177648932 -> meshes[ARM_MESH_INDEX];
         case 177648958 -> meshes[HEAD_MESH_INDEX];
         default -> meshes[LEG_MESH_INDEX];
      };
   }

   static PlayerModelMesh faceMesh() {
      return getMeshes()[FACE_MESH_INDEX];
   }

   static {
      double[][] partAnchorPositions = new double[PART_COUNT][];
      double[] bodyAnchor = new double[3];
      double bodyAnchorX = 0.0;
      bodyAnchor[0] = bodyAnchorX;
      double bodyAnchorY = 0.47000000000000003;
      bodyAnchor[1] = bodyAnchorY;
      double bodyAnchorZ = 0.0;
      bodyAnchor[2] = bodyAnchorZ;
      partAnchorPositions[BODY_PART_INDEX] = bodyAnchor;
      Object absentHeadAnchor = null;
      partAnchorPositions[HEAD_PART_INDEX] = (double[])absentHeadAnchor;
      double[] positiveArmAnchor = new double[3];
      double positiveArmAnchorX = 0.27;
      positiveArmAnchor[0] = positiveArmAnchorX;
      double positiveArmAnchorY = 0.47000000000000003;
      positiveArmAnchor[1] = positiveArmAnchorY;
      double positiveArmAnchorZ = 0.0;
      positiveArmAnchor[2] = positiveArmAnchorZ;
      partAnchorPositions[RIGHT_ARM_PART_INDEX] = positiveArmAnchor;
      double[] negativeArmAnchor = new double[3];
      double negativeArmAnchorX = -0.27;
      negativeArmAnchor[0] = negativeArmAnchorX;
      double negativeArmAnchorY = 0.47000000000000003;
      negativeArmAnchor[1] = negativeArmAnchorY;
      double negativeArmAnchorZ = 0.0;
      negativeArmAnchor[2] = negativeArmAnchorZ;
      partAnchorPositions[LEFT_ARM_PART_INDEX] = negativeArmAnchor;
      double[] positiveLegAnchor = new double[3];
      double positiveLegAnchorX = 0.1;
      positiveLegAnchor[0] = positiveLegAnchorX;
      double positiveLegAnchorY = 0.13;
      positiveLegAnchor[1] = positiveLegAnchorY;
      double positiveLegAnchorZ = 0.0;
      positiveLegAnchor[2] = positiveLegAnchorZ;
      partAnchorPositions[RIGHT_LEG_PART_INDEX] = positiveLegAnchor;
      double[] negativeLegAnchor = new double[3];
      double negativeLegAnchorX = -0.1;
      negativeLegAnchor[0] = negativeLegAnchorX;
      double negativeLegAnchorY = 0.13;
      negativeLegAnchor[1] = negativeLegAnchorY;
      double negativeLegAnchorZ = 0.0;
      negativeLegAnchor[2] = negativeLegAnchorZ;
      partAnchorPositions[LEFT_LEG_PART_INDEX] = negativeLegAnchor;
      PART_ANCHOR_POSITIONS = partAnchorPositions;
   }
}
