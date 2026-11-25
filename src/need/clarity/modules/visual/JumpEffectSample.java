package need.clarity.modules.visual;

import java.util.Objects;
import net.minecraft.world.phys.Vec3;

/** A position and timing sample used by the jump effect renderer. */
final class JumpEffectSample {
   private final Vec3 origin;
   private final long timestampNanos;
   private final float seed;

   JumpEffectSample(Vec3 origin, long timestampNanos, float seed) {
      this.origin = origin;
      this.timestampNanos = timestampNanos;
      this.seed = seed;
   }

   @Override
   public final String toString() {
      return "E[origin=" + this.origin + ", time=" + this.timestampNanos + ", seed=" + this.seed + "]";
   }

   @Override
   public final int hashCode() {
      int result = Objects.hashCode(this.origin);
      result = 31 * result + Long.hashCode(this.timestampNanos);
      result = 31 * result + Float.hashCode(this.seed);
      return result;
   }

   @Override
   public final boolean equals(Object other) {
      if (this == other) {
         return true;
      }
      if (!(other instanceof JumpEffectSample that)) {
         return false;
      }
      return this.timestampNanos == that.timestampNanos
         && Float.compare(this.seed, that.seed) == 0
         && Objects.equals(this.origin, that.origin);
   }

   public Vec3 origin() {
      return this.origin;
   }

   public long timestampNanos() {
      return this.timestampNanos;
   }

   public float seed() {
      return this.seed;
   }
}
