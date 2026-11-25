package need.clarity.modules.visual;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.AABB;

final class BlockEspChunkScanner {
   private final ChunkAccess chunk;
   private final Set<Block> blocksToScan;
   private final boolean scanOnlyExposedBlocks;
   private volatile List<BlockEspBlock> scannedBlocks = Collections.emptyList();
   private CompletableFuture<Void> scanTask = null;
   private volatile boolean cancelled = false;

   BlockEspChunkScanner(ChunkAccess chunk, Set<Block> blocksToScan, boolean scanOnlyExposedBlocks) {
      this.chunk = chunk;
      this.blocksToScan = blocksToScan;
      this.scanOnlyExposedBlocks = scanOnlyExposedBlocks;
   }

   void scanAsync(ExecutorService executor) {
      this.scanTask = CompletableFuture.runAsync(this::scanChunk, executor);
   }

   void cancelScan() {
      this.cancelled = true;
      if (this.scanTask != null) {
         this.scanTask.cancel(false);
      }
   }

   List<BlockEspBlock> getScannedBlocks() {
      return this.scannedBlocks;
   }

   private void scanChunk() {
      List<BlockEspBlock> results = new ArrayList<>();
      MutableBlockPos mutableBlockPos = new MutableBlockPos();
      int chunkMinX = this.chunk.getPos().getMinBlockX();
      int chunkMinZ = this.chunk.getPos().getMinBlockZ();
      int minY = this.chunk.getMinY();
      int maxY = this.chunk.getMaxY();

      for (int x = chunkMinX; x < chunkMinX + 16 && !this.cancelled; x++) {
         for (int z = chunkMinZ; z < chunkMinZ + 16 && !this.cancelled; z++) {
            for (int y = minY; y < maxY && !this.cancelled; y++) {
               mutableBlockPos.set(x, y, z);
               BlockState blockState = this.chunk.getBlockState(mutableBlockPos);
               if (this.blocksToScan.contains(blockState.getBlock())
                  && (!this.scanOnlyExposedBlocks || this.hasExposedFace(x, y, z, chunkMinX, chunkMinZ, minY, maxY))) {
                  int mapColor = blockState.getMapColor(this.chunk, mutableBlockPos).col;
                  AABB blockBox = new AABB(x, y, z, x + 1, y + 1, z + 1);
                  Block block = blockState.getBlock();
                  BlockPos blockPos = new BlockPos(x, y, z);
                  results.add(new BlockEspBlock(blockBox, block, blockPos, mapColor & 16777215));
               }
            }
         }
      }

      if (!this.cancelled) {
         this.scannedBlocks = results;
      }
   }

   private boolean hasExposedFace(int x, int y, int z, int chunkMinX, int chunkMinZ, int minY, int maxY) {
      if (y + 1 < maxY && isAir(this.chunk, x, y + 1, z)) {
         return true;
      }
      if (y - 1 >= minY && isAir(this.chunk, x, y - 1, z)) {
         return true;
      }
      if (y + 1 >= maxY || y - 1 < minY) {
         return true;
      }
      if (z - 1 >= chunkMinZ && isAir(this.chunk, x, y, z - 1)) {
         return true;
      }
      if (z + 1 < chunkMinZ + 16 && isAir(this.chunk, x, y, z + 1)) {
         return true;
      }
      if (x - 1 >= chunkMinX && isAir(this.chunk, x - 1, y, z)) {
         return true;
      }
      return x + 1 < chunkMinX + 16 && isAir(this.chunk, x + 1, y, z);
   }

   private static boolean isAir(ChunkAccess chunk, int x, int y, int z) {
      try {
         return chunk.getBlockState(new BlockPos(x, y, z)).isAir();
      } catch (Exception ignored) {
         return true;
      }
   }
}
