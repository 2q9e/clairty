package need.clarity.modules.combat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** The selected entity and the point intersected by the view ray. */
record PiercingTargetHit(LivingEntity target, Vec3 location) {
}
