package need.clarity.modules.visual;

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
   private final ChunkAccess a;
   private final Set<Block> b;
   private final boolean c;
   private volatile List<BlockEspBlock> d = Collections.emptyList();
   private CompletableFuture<Void> e = null;
   private volatile boolean f = false;

   BlockEspChunkScanner(ChunkAccess var1, Set<Block> var2, boolean var3) {
      this.a = var1;
      this.b = var2;
      this.c = var3;
   }

   void a(ExecutorService var1) {
      this.e = CompletableFuture.runAsync(this::c, var1);
   }

   void a() {
      this.f = true;
      if (this.e != null) {
         this.e.cancel(false);
      }
   }

   List<BlockEspBlock> b() {
      return this.d;
   }

   private void c() {
      java.util.ArrayList var1 = new java.util.ArrayList();
      java.util.ArrayList var16 = var1;
      MutableBlockPos var27 = new MutableBlockPos();
      MutableBlockPos var17 = var27;
      int var18 = this.a.getPos().getMinBlockX();
      int var19 = this.a.getPos().getMinBlockZ();
      int var20 = this.a.getMinY();
      int var21 = this.a.getMaxY();

      for (int var22 = var18; var22 < var18 + 16 && !this.f; var22++) {
         for (int var23 = var19; var23 < var19 + 16 && !this.f; var23++) {
            for (int var24 = var20; var24 < var21 && !this.f; var24++) {
               var17.set(var22, var24, var23);
               BlockState var25 = this.a.getBlockState(var17);
               if (this.b.contains(var25.getBlock()) && (!this.c || this.a(var22, var24, var23, var18, var19, var20, var21))) {
                  int var10000 = var25.getMapColor(this.a, var17).col;
                  double var97 = var22;
                  double var103 = var24;
                  double var107 = var23;
                  double var111 = var22 + 1;
                  double var114 = var24 + 1;
                  double var117 = var23 + 1;
                  AABB var93 = new AABB(var97, var103, var107, var111, var114, var117);
                  Block var95 = var25.getBlock();
                  BlockPos var99 = new BlockPos(var22, var24, var23);
                  int var101 = var10000 & 16777215;
                  BlockEspBlock var86 = new BlockEspBlock(var93, var95, var99, var101);
                  var16.add(var86);
               }
            }
         }
      }

      if (!this.f) {
         this.d = var16;
      }
   }

   private boolean a(int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      if (var2 + 1 < var7 && a(this.a, var1, var2 + 1, var3)) {
         return true;
      } else if (var2 - 1 >= var6 && a(this.a, var1, var2 - 1, var3)) {
         return true;
      } else if (var2 + 1 >= var7 || var2 - 1 < var6) {
         return true;
      } else if (var3 - 1 >= var5 && a(this.a, var1, var2, var3 - 1)) {
         return true;
      } else if (var3 + 1 < var5 + 16 && a(this.a, var1, var2, var3 + 1)) {
         return true;
      } else {
         return var1 - 1 >= var4 && a(this.a, var1 - 1, var2, var3) ? true : var1 + 1 < var4 + 16 && a(this.a, var1 + 1, var2, var3);
      }
   }

   private static boolean a(ChunkAccess var0, int var1, int var2, int var3) {
      try {
         BlockPos var5 = new BlockPos(var1, var2, var3);
         return var0.getBlockState(var5).isAir();
      } catch (Exception var12) {
         return true;
      }
   }
}
