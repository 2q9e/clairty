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

final class SearchChunkScanner {
   private final ChunkAccess a;
   private final ChunkAccess b;
   private final ChunkAccess c;
   private final ChunkAccess d;
   private final ChunkAccess e;
   private final Set<Block> f;
   private final boolean g;
   private volatile List<SearchBlockMatch> h = Collections.emptyList();
   private CompletableFuture<Void> i = null;
   private volatile boolean j = false;

   SearchChunkScanner(ChunkAccess var1, ChunkAccess var2, ChunkAccess var3, ChunkAccess var4, ChunkAccess var5, Set<Block> var6, boolean var7) {
      this.a = var1;
      this.b = var2;
      this.c = var3;
      this.d = var4;
      this.e = var5;
      this.f = var6;
      this.g = var7;
   }

   void a(ExecutorService var1) {
      this.i = CompletableFuture.runAsync(this::c, var1);
   }

   void a() {
      this.j = true;
      if (this.i != null) {
         this.i.cancel(false);
      }
   }

   List<SearchBlockMatch> b() {
      return this.h;
   }

   private void c() {
      java.util.ArrayList var1 = new java.util.ArrayList();
      java.util.ArrayList var15 = var1;
      MutableBlockPos var25 = new MutableBlockPos();
      MutableBlockPos var16 = var25;
      int var17 = this.a.getPos().getMinBlockX();
      int var18 = this.a.getPos().getMinBlockZ();
      int var19 = this.a.getMinY();
      int var20 = this.a.getMaxY();

      for (int var21 = var17; var21 < var17 + 16 && !this.j; var21++) {
         for (int var22 = var18; var22 < var18 + 16 && !this.j; var22++) {
            for (int var23 = var19; var23 < var20 && !this.j; var23++) {
               var16.set(var21, var23, var22);
               BlockState var24 = this.a.getBlockState(var16);
               if (this.f.contains(var24.getBlock()) && (!this.g || this.a(var21, var23, var22, var17, var18, var19, var20))) {
                  double var89 = var21;
                  double var92 = var23;
                  double var94 = var22;
                  double var97 = var21 + 1;
                  double var100 = var23 + 1;
                  double var103 = var22 + 1;
                  AABB var85 = new AABB(var89, var92, var94, var97, var100, var103);
                  Block var87 = var24.getBlock();
                  SearchBlockMatch var79 = new SearchBlockMatch(var85, var87);
                  var15.add(var79);
               }
            }
         }
      }

      if (!this.j) {
         this.h = var15;
      }
   }

   private boolean a(int var1, int var2, int var3, int var4, int var5, int var6, int var7) {
      if (var2 + 1 < var7 && a(this.a, var1, var2 + 1, var3)) {
         return true;
      } else if (var2 - 1 >= var6 && a(this.a, var1, var2 - 1, var3)) {
         return true;
      } else if (var2 + 1 < var7 && var2 - 1 >= var6) {
         if (var3 - 1 >= var5) {
            if (a(this.a, var1, var2, var3 - 1)) {
               return true;
            }
         } else if (this.b == null || a(this.b, var1, var2, var3 - 1)) {
            return true;
         }

         if (var3 + 1 < var5 + 16) {
            if (a(this.a, var1, var2, var3 + 1)) {
               return true;
            }
         } else if (this.c == null || a(this.c, var1, var2, var3 + 1)) {
            return true;
         }

         if (var1 - 1 >= var4) {
            if (a(this.a, var1 - 1, var2, var3)) {
               return true;
            }
         } else if (this.d == null || a(this.d, var1 - 1, var2, var3)) {
            return true;
         }

         if (var1 + 1 < var4 + 16) {
            if (a(this.a, var1 + 1, var2, var3)) {
               return true;
            }
         } else if (this.e == null || a(this.e, var1 + 1, var2, var3)) {
            return true;
         }

         return false;
      } else {
         return true;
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
