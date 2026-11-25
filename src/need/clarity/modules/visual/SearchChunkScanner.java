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

final class SearchChunkScanner {
   private final ChunkAccess chunk;
   private final ChunkAccess northChunk;
   private final ChunkAccess southChunk;
   private final ChunkAccess westChunk;
   private final ChunkAccess eastChunk;
   private final Set<Block> targetBlocks;
   private final boolean requireExposedFace;
   private volatile List<SearchBlockMatch> matches = Collections.emptyList();
   private CompletableFuture<Void> scanTask;
   private volatile boolean cancelled;

   SearchChunkScanner(
      ChunkAccess chunk,
      ChunkAccess northChunk,
      ChunkAccess southChunk,
      ChunkAccess westChunk,
      ChunkAccess eastChunk,
      Set<Block> targetBlocks,
      boolean requireExposedFace
   ) {
      this.chunk = chunk;
      this.northChunk = northChunk;
      this.southChunk = southChunk;
      this.westChunk = westChunk;
      this.eastChunk = eastChunk;
      this.targetBlocks = targetBlocks;
      this.requireExposedFace = requireExposedFace;
   }

   void scanAsync(ExecutorService executor) {
      this.scanTask = CompletableFuture.runAsync(this::scan, executor);
   }

   void cancel() {
      this.cancelled = true;
      if (this.scanTask != null) {
         this.scanTask.cancel(false);
      }
   }

   List<SearchBlockMatch> matches() {
      return this.matches;
   }

   private void scan() {
      ArrayList<SearchBlockMatch> foundMatches = new ArrayList<>();
      MutableBlockPos position = new MutableBlockPos();
      int minBlockX = this.chunk.getPos().getMinBlockX();
      int minBlockZ = this.chunk.getPos().getMinBlockZ();
      int minY = this.chunk.getMinY();
      int maxY = this.chunk.getMaxY();

      for (int x = minBlockX; x < minBlockX + 16 && !this.cancelled; x++) {
         for (int z = minBlockZ; z < minBlockZ + 16 && !this.cancelled; z++) {
            for (int y = minY; y < maxY && !this.cancelled; y++) {
               position.set(x, y, z);
               BlockState state = this.chunk.getBlockState(position);
               Block block = state.getBlock();
               if (this.targetBlocks.contains(block)
                  && (!this.requireExposedFace || this.hasExposedFace(x, y, z, minBlockX, minBlockZ, minY, maxY))) {
                  foundMatches.add(new SearchBlockMatch(new AABB(x, y, z, x + 1, y + 1, z + 1), block));
               }
            }
         }
      }

      if (!this.cancelled) {
         this.matches = foundMatches;
      }
   }

   private boolean hasExposedFace(int x, int y, int z, int minBlockX, int minBlockZ, int minY, int maxY) {
      if (y + 1 < maxY && isAir(this.chunk, x, y + 1, z)) {
         return true;
      }
      if (y - 1 >= minY && isAir(this.chunk, x, y - 1, z)) {
         return true;
      }
      if (y + 1 >= maxY || y - 1 < minY) {
         return true;
      }

      if (z - 1 >= minBlockZ) {
         if (isAir(this.chunk, x, y, z - 1)) {
            return true;
         }
      } else if (this.northChunk == null || isAir(this.northChunk, x, y, z - 1)) {
         return true;
      }

      if (z + 1 < minBlockZ + 16) {
         if (isAir(this.chunk, x, y, z + 1)) {
            return true;
         }
      } else if (this.southChunk == null || isAir(this.southChunk, x, y, z + 1)) {
         return true;
      }

      if (x - 1 >= minBlockX) {
         if (isAir(this.chunk, x - 1, y, z)) {
            return true;
         }
      } else if (this.westChunk == null || isAir(this.westChunk, x - 1, y, z)) {
         return true;
      }

      if (x + 1 < minBlockX + 16) {
         if (isAir(this.chunk, x + 1, y, z)) {
            return true;
         }
      } else if (this.eastChunk == null || isAir(this.eastChunk, x + 1, y, z)) {
         return true;
      }

      return false;
   }

   private static boolean isAir(ChunkAccess chunk, int x, int y, int z) {
      try {
         return chunk.getBlockState(new BlockPos(x, y, z)).isAir();
      } catch (Exception ignored) {
         return true;
      }
   }
}
