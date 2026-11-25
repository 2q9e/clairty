package need.clarity.render.worldfx;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import need.clarity.util.ClarityRenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ScanFx {
   private static final int MAX_BLOCKS = 14000;
   private static final int MAX_DRAWN = 2600;
   private static final float TRAIL = 1.6F;
   private static final List<ScanFx$Scan> scans;

   private ScanFx() {
   }

   public static void clear() {
      scans.clear();
   }

   public static void spawn(double var0, double var2, double var4, float var6, float var7) {
      ClientLevel var25 = Minecraft.getInstance().level;
      if (var25 != null) {
         float var471 = Math.max(2.0F, Math.min(40.0F, var6));
         int var26 = (int)Math.ceil(var471);
         int var27 = (int)Math.floor(var0);
         int var28 = (int)Math.floor(var2);
         int var29 = (int)Math.floor(var4);
         ArrayList<float[]> var30 = new ArrayList<>();
         MutableBlockPos var85 = new MutableBlockPos();
         MutableBlockPos var31 = var85;
         MutableBlockPos var86 = new MutableBlockPos();
         MutableBlockPos var32 = var86;
         int[][] var88 = new int[6][];
         int[] var340 = new int[]{1, 0, 0};
         var88[0] = var340;
         int[] var342 = new int[]{-1, 0, 0};
         var88[1] = var342;
         int[] var344 = new int[]{0, 1, 0};
         var88[2] = var344;
         int[] var346 = new int[]{0, -1, 0};
         var88[3] = var346;
         int[] var348 = new int[]{0, 0, 1};
         var88[4] = var348;
         int[] var350 = new int[]{0, 0, -1};
         var88[5] = var350;
         int[][] var33 = var88;
         double var34 = (double)var471 * var471;

         for (int var36 = -var26; var36 <= var26; var36++) {
            for (int var37 = -var26; var37 <= var26; var37++) {
               for (int var38 = -var26; var38 <= var26; var38++) {
                  if (!((var36 + 0.5) * (var36 + 0.5) + (var37 + 0.5) * (var37 + 0.5) + (var38 + 0.5) * (var38 + 0.5) > var34)) {
                     var31.set(var27 + var36, var28 + var37, var29 + var38);
                     BlockState var42 = var25.getBlockState(var31);
                     if (!var42.isAir()) {
                        int var43 = 0;

                        for (int var44 = 0; var44 < 6; var44++) {
                           int[] var45 = var33[var44];
                           var32.set(var31.getX() + var45[0], var31.getY() + var45[1], var31.getZ() + var45[2]);
                           if (!var25.getBlockState(var32).canOcclude()) {
                              var43 |= 1 << var44;
                           }
                        }

                        if (var43 != 0) {
                           VoxelShape var476 = var42.getShape(var25, var31);
                           if (!var476.isEmpty()) {
                              AABB var477 = var476.bounds();
                              float var46 = (float)(var31.getX() + var477.minX);
                              float var47 = (float)(var31.getY() + var477.minY);
                              float var48 = (float)(var31.getZ() + var477.minZ);
                              float var49 = (float)(var31.getX() + var477.maxX);
                              float var50 = (float)(var31.getY() + var477.maxY);
                              float var51 = (float)(var31.getZ() + var477.maxZ);
                              double var52 = (var46 + var49) * 0.5 - var0;
                              double var54 = (var47 + var50) * 0.5 - var2;
                              double var56 = (var48 + var51) * 0.5 - var4;
                              float[] var249 = new float[]{var46, var47, var48, var49, var50, var51, 0.0F, 0.0F};
                              float var410 = (float)Math.sqrt(var52 * var52 + var54 * var54 + var56 * var56);
                              var249[6] = var410;
                              float var412 = var43;
                              var249[7] = var412;
                              var30.add(var249);
                           }
                        }
                     }
                  }
               }
            }
         }

         var30.sort((float[] var0x, float[] var1x) -> Float.compare(var0x[6], var1x[6]));
         int var472 = Math.min(var30.size(), 14000);
         float[] var473 = new float[var472 * 7];
         float[] var474 = new float[var472];

         for (byte var475 = 0; var475 < var472; var475 += 1) {
            float[] var41 = var30.get(var475);
            int var369 = var475 * 7;
            System.arraycopy(var41, 0, var473, var369, 6);
            var473[var475 * 7 + 6] = var41[7];
            var474[var475] = var41[6];
         }

         List var10000 = scans;
         float var468 = Math.max(1.0F, var7);
         long var469 = System.nanoTime();
         ScanFx$Scan var260 = new ScanFx$Scan(var0, var2, var4, var471, var468, var469, var473, var474, var472);
         var10000.add(var260);
      }
   }

   public static boolean isEmpty() {
      return scans.isEmpty();
   }

   public static void render(float var0, float var1, boolean var2, float[] var3, float[] var4) {
      if (!scans.isEmpty()) {
         Minecraft var19 = Minecraft.getInstance();
         if (var19.level == null) {
            scans.clear();
         } else {
            Vec3 var20 = ClarityRenderUtils.getCameraPos();
            long var21 = System.nanoTime();
            float var23 = 0.0F;
            WorldFx.begin();
            Iterator var24 = scans.iterator();

            while (var24.hasNext()) {
               ScanFx$Scan var25 = (ScanFx$Scan)var24.next();
               float var27 = (float)(var21 - var25.t) / 1.0E9F * var25.speed;
               if (var27 > var25.range + 8.0F) {
                  var24.remove();
               } else {
                  var23 = Math.max(var23, var25.range);
                  float var28 = (float)(var25.x - var20.x);
                  float var29 = (float)(var25.y - var20.y);
                  float var30 = (float)(var25.z - var20.z);
                  int var10000 = lowerBound(var25.dist, var25.n, var27 - 8.0F);
                  int var32 = 0;

                  for (int var33 = var10000;
                     var33 < var25.n && var25.dist[var33] <= var27 + 1.2F && var32 < 2600 && !(var25.dist[var33] > var25.range);
                     var33++
                  ) {
                     int var34 = var33 * 7;
                     faces(
                        var25.bx[var34],
                        var25.bx[var34 + 1],
                        var25.bx[var34 + 2],
                        var25.bx[var34 + 3],
                        var25.bx[var34 + 4],
                        var25.bx[var34 + 5],
                        (int)var25.bx[var34 + 6],
                        0.004F,
                        var20,
                        var28,
                        var29,
                        var30,
                        var27
                     );
                     var32++;
                  }

                  double var199 = var25.x - var25.range;
                  double var245 = var25.y - var25.range;
                  double var283 = var25.z - var25.range;
                  double var302 = var25.x + var25.range;
                  double var313 = var25.y + var25.range;
                  double var324 = var25.z + var25.range;
                  AABB var104 = new AABB(var199, var245, var283, var302, var313, var324);

                  for (Entity var35 : var19.level.getEntities((Entity)null, var104, var1x -> {
                     boolean var8;
                     if (var1x instanceof LivingEntity && var1x != var19.player && var1x.isAlive()) {
                        var8 = true;
                     } else {
                        var8 = false;
                     }

                     return var8;
                  })) {
                     Vec3 var36 = var35.getPosition(var0);
                     AABB var37 = var35.getBoundingBox().move(var36.x - var35.getX(), var36.y - var35.getY(), var36.z - var35.getZ()).inflate(0.04);
                     float var335 = (float)var37.minX;
                     float var10001 = (float)var37.minY;
                     float var10002 = (float)var37.minZ;
                     float var10003 = (float)var37.maxX;
                     float var10004 = (float)var37.maxY;
                     float var10005 = (float)var37.maxZ;
                     float var293 = 0.0F;
                     faces(var335, var10001, var10002, var10003, var10004, var10005, 63, var293, var20, var28, var29, var30, var27);
                  }
               }
            }

            if (!WorldFx.isEmpty()) {
               float var331 = var23;
               float var332 = (float)(var21 / 1.0E9 % 3600.0);
               WorldFx.flush("scan", var2, var5 -> {
                  var5.setUniform3f("uColor1", var3[0], var3[1], var3[2]);
                  var5.setUniform3f("uColor2", var4[0], var4[1], var4[2]);
                  var5.setUniform1f("uRange", var331);
                  var5.setUniform1f("uTrail", 1.6F);
                  var5.setUniform1f("uOpacity", var1);
                  var5.setUniform1f("uTime", var332);
               });
            }
         }
      }
   }

   static void faces(
      float var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      int var6,
      float var7,
      Vec3 var8,
      float var9,
      float var10,
      float var11,
      float var12
   ) {
      float var28 = (float)var8.x;
      float var29 = (float)var8.y;
      float var30 = (float)var8.z;
      float var178 = var0 - var28;
      float var181 = var3 - var28;
      float var179 = var1 - var29;
      float var182 = var4 - var29;
      float var180 = var2 - var30;
      float var183 = var5 - var30;
      float var31 = var181 - var178;
      float var32 = var182 - var179;
      float var33 = var183 - var180;
      if ((var6 & 1) != 0) {
         quad(var181 + var7, var179, var180, 0.0F, var32, 0.0F, 0.0F, 0.0F, var33, var32, var33, var9, var10, var11, var12);
      }

      if ((var6 & 2) != 0) {
         quad(var178 - var7, var179, var180, 0.0F, var32, 0.0F, 0.0F, 0.0F, var33, var32, var33, var9, var10, var11, var12);
      }

      if ((var6 & 4) != 0) {
         quad(var178, var182 + var7, var180, var31, 0.0F, 0.0F, 0.0F, 0.0F, var33, var31, var33, var9, var10, var11, var12);
      }

      if ((var6 & 8) != 0) {
         quad(var178, var179 - var7, var180, var31, 0.0F, 0.0F, 0.0F, 0.0F, var33, var31, var33, var9, var10, var11, var12);
      }

      if ((var6 & 16) != 0) {
         quad(var178, var179, var183 + var7, var31, 0.0F, 0.0F, 0.0F, var32, 0.0F, var31, var32, var9, var10, var11, var12);
      }

      if ((var6 & 32) != 0) {
         quad(var178, var179, var180 - var7, var31, 0.0F, 0.0F, 0.0F, var32, 0.0F, var31, var32, var9, var10, var11, var12);
      }
   }

   static void quad(
      float var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      float var14
   ) {
      WorldFx.vertex(var0, var1, var2, 0.0F, 0.0F, var11, var12, var13, var14, var9, var10);
      WorldFx.vertex(var0 + var3, var1 + var4, var2 + var5, 1.0F, 0.0F, var11, var12, var13, var14, var9, var10);
      WorldFx.vertex(var0 + var3 + var6, var1 + var4 + var7, var2 + var5 + var8, 1.0F, 1.0F, var11, var12, var13, var14, var9, var10);
      WorldFx.vertex(var0, var1, var2, 0.0F, 0.0F, var11, var12, var13, var14, var9, var10);
      WorldFx.vertex(var0 + var3 + var6, var1 + var4 + var7, var2 + var5 + var8, 1.0F, 1.0F, var11, var12, var13, var14, var9, var10);
      WorldFx.vertex(var0 + var6, var1 + var7, var2 + var8, 0.0F, 1.0F, var11, var12, var13, var14, var9, var10);
   }

   private static int lowerBound(float[] var0, int var1, float var2) {
      int var5 = 0;
      int var6 = var1;

      while (var5 < var6) {
         int var7 = var5 + var6 >>> 1;
         if (var0[var7] < var2) {
            var5 = var7 + 1;
         } else {
            var6 = var7;
         }
      }

      return var5;
   }

   static {
      ArrayList var0 = new ArrayList();
      scans = var0;
   }
}
