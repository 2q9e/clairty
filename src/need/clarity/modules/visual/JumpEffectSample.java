package need.clarity.modules.visual;

import java.util.Objects;
import net.minecraft.world.phys.Vec3;

/** A position and timing sample used by the jump effect renderer. */
final class JumpEffectSample {
   private final Vec3 a;
   private final long b;
   private final float c;

   JumpEffectSample(Vec3 origin, long time, float seed) {
      this.a = origin;
      this.b = time;
      this.c = seed;
   }

   public final String a() {
      return "E[origin=" + this.a + ", time=" + this.b + ", seed=" + this.c + "]";
   }

   public final int b() {
      int result = Objects.hashCode(this.a);
      result = 31 * result + Long.hashCode(this.b);
      result = 31 * result + Float.hashCode(this.c);
      return result;
   }

   public final boolean a(Object other) {
      if (this == other) {
         return true;
      }
      if (!(other instanceof JumpEffectSample that)) {
         return false;
      }
      return this.b == that.b
         && Float.compare(this.c, that.c) == 0
         && Objects.equals(this.a, that.a);
   }

   public Vec3 c() {
      return this.a;
   }

   public long d() {
      return this.b;
   }

   public float e() {
      return this.c;
   }
}
