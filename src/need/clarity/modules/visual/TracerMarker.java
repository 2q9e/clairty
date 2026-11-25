package need.clarity.modules.visual;

import net.minecraft.world.phys.Vec3;

public record TracerMarker(Vec3 pos, int argb) {
   /** Compatibility accessor retained for the deobfuscated callers. */
   public Vec3 c() {
      return this.pos;
   }

   /** Compatibility accessor retained for the deobfuscated callers. */
   public int d() {
      return this.argb;
   }

   public final String a() {
      return this.toString();
   }

   public final int b() {
      return this.hashCode();
   }

   public final boolean a(Object other) {
      return this.equals(other);
   }
}
