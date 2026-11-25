package need.clarity.modules.visual;

public final class CrystalPositionSample {
   public final double visualX;
   public final double visualY;
   public final double visualZ;
   public final double entityX;
   public final double entityY;
   public final double entityZ;
   public final long capturedAtNanos;
   public final float rotationRadians;
   public final float hueOffset;
   public final float entityAgeTicks;

   CrystalPositionSample(CrystalRenderState state, long capturedAtNanos) {
      this.visualX = state.visualX;
      this.visualY = state.visualY;
      this.visualZ = state.visualZ;
      this.entityX = state.entityX;
      this.entityY = state.entityY;
      this.entityZ = state.entityZ;
      this.capturedAtNanos = capturedAtNanos;
      this.rotationRadians = state.rotationRadians;
      this.hueOffset = state.hueOffset;
      this.entityAgeTicks = state.entityAgeTicks;
   }
}
