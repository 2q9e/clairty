package need.clarity.modules.visual;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

record BlockEspBlock(AABB box, Block block, BlockPos pos, int mapColor) {
   // Preserve the accessors used by the decompiled BlockESP source.
   public AABB c() {
      return this.box;
   }

   public Block d() {
      return this.block;
   }

   public BlockPos e() {
      return this.pos;
   }

   public int f() {
      return this.mapColor;
   }
}
