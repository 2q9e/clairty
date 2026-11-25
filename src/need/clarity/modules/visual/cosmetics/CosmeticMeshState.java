package need.clarity.modules.visual.cosmetics;

import java.util.function.BiConsumer;

public final class CosmeticMeshState {
   public int maxBranchDepth = 1;
   public int branchesPerParent = 3;
   public int mainSegmentCount = 6;
   public int branchSegmentCount = 4;
   public int radialSegmentCount = 5;
   public int randomSeed = 1;
   public double branchStartFraction = 0.3;
   public double branchEndFraction = 0.85;
   public double branchSpreadAngleRadians = 0.9;
   public double branchLengthScale = 0.55;
   public double branchRadiusScale = 0.72;
   public double tipRadiusScale = 0.3;
   public double bendStrength = 0.0;
   public double terminalForkHalfAngleRadians = 0.5;
   public double branchAzimuthJitter = 0.0;
   public double[] bendDirection = {0.0, 0.0, 0.0};
   public double[] orientationReferenceUp = {0.0, 0.0, 1.0};
   public double[] branchAzimuthOffsets = {0.0};
   public boolean forkAtBranchTips = false;
   public BiConsumer<double[], Integer> branchEndpointCallback;
}
