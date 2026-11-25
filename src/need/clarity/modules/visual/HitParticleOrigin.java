package need.clarity.modules.visual;

import net.minecraft.world.phys.Vec3;

/** A position and creation time for a hit-particle ring. */
record HitParticleOrigin(Vec3 position, long createdAtNanos) {
}
