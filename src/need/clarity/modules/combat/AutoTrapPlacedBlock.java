package need.clarity.modules.combat;

import net.minecraft.core.BlockPos;

/** A block position and the time AutoTrap placed it. */
record AutoTrapPlacedBlock(BlockPos pos, long placedAtMs) {
}
