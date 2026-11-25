package need.clarity.modules.combat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;

/** A candidate position, face hit, and hotbar slot for AutoTrap. */
record AutoTrapPlacementCandidate(BlockPos pos, BlockHitResult hit, int slot) {
}
