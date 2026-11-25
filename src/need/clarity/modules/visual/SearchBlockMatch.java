package need.clarity.modules.visual;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

record SearchBlockMatch(AABB box, Block block) {
}
