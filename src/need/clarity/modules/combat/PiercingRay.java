package need.clarity.modules.combat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** The player and the endpoints of the current view ray. */
record PiercingRay(Player player, Vec3 start, Vec3 end) {
}
