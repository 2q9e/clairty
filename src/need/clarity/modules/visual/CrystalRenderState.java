package need.clarity.modules.visual;

import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

public final class CrystalRenderState {
   public EndCrystal entity;
   public long effectStartNanos;
   public double visualX;
   public double visualY;
   public double visualZ;
   public double entityX;
   public double entityY;
   public double entityZ;
   public float rotationRadians;
   public float entityAgeTicks;
   public boolean popped;
   public boolean seenThisFrame;
   public final float hueOffset;

   CrystalRenderState(EndCrystal entity, long currentTimeNanos, boolean playSpawnAnimation) {
      this.entity = entity;
      this.effectStartNanos = playSpawnAnimation ? currentTimeNanos : currentTimeNanos - 10_000_000_000L;
      this.hueOffset = (float)(entity.getId() * 0.618034 % 1.0);
   }
}
