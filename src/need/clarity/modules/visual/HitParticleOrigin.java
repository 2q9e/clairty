package need.clarity.modules.visual;

import net.minecraft.world.phys.Vec3;

/** A position and creation time for a hit-particle ring. */
record HitParticleOrigin(Vec3 origin, long time) {
   // Keep the accessor names used by the existing deobfuscated callers.
   Vec3 c() {
      return origin;
   }

   long d() {
      return time;
   }
}
