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
   private static final List<ScanFx.Scan> scans;

   private ScanFx() {
   }

   public static void clear() {
      scans.clear();
   }

   public static void spawn(double originX, double originY, double originZ, float requestedRange, float speed) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null) {
         float scanRange = Math.max(2.0F, Math.min(40.0F, requestedRange));
         int blockRadius = (int)Math.ceil(scanRange);
         int centerBlockX = (int)Math.floor(originX);
         int centerBlockY = (int)Math.floor(originY);
         int centerBlockZ = (int)Math.floor(originZ);
         ArrayList<float[]> blockSamples = new ArrayList<>();
         MutableBlockPos blockPos = new MutableBlockPos();
         MutableBlockPos adjacentBlockPos = new MutableBlockPos();
         int[][] neighborOffsets = new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
         double scanRangeSquared = (double)scanRange * scanRange;

         for (int offsetX = -blockRadius; offsetX <= blockRadius; offsetX++) {
            for (int offsetY = -blockRadius; offsetY <= blockRadius; offsetY++) {
               for (int offsetZ = -blockRadius; offsetZ <= blockRadius; offsetZ++) {
                  if (!((offsetX + 0.5) * (offsetX + 0.5)
                     + (offsetY + 0.5) * (offsetY + 0.5)
                     + (offsetZ + 0.5) * (offsetZ + 0.5) > scanRangeSquared)) {
                     blockPos.set(centerBlockX + offsetX, centerBlockY + offsetY, centerBlockZ + offsetZ);
                     BlockState blockState = level.getBlockState(blockPos);
                     if (!blockState.isAir()) {
                        int exposedFaceMask = 0;

                        for (int faceIndex = 0; faceIndex < 6; faceIndex++) {
                           int[] neighborOffset = neighborOffsets[faceIndex];
                           adjacentBlockPos.set(
                              blockPos.getX() + neighborOffset[0],
                              blockPos.getY() + neighborOffset[1],
                              blockPos.getZ() + neighborOffset[2]
                           );
                           if (!level.getBlockState(adjacentBlockPos).canOcclude()) {
                              exposedFaceMask |= 1 << faceIndex;
                           }
                        }

                        if (exposedFaceMask != 0) {
                           VoxelShape blockShape = blockState.getShape(level, blockPos);
                           if (!blockShape.isEmpty()) {
                              AABB shapeBounds = blockShape.bounds();
                              float minX = (float)(blockPos.getX() + shapeBounds.minX);
                              float minY = (float)(blockPos.getY() + shapeBounds.minY);
                              float minZ = (float)(blockPos.getZ() + shapeBounds.minZ);
                              float maxX = (float)(blockPos.getX() + shapeBounds.maxX);
                              float maxY = (float)(blockPos.getY() + shapeBounds.maxY);
                              float maxZ = (float)(blockPos.getZ() + shapeBounds.maxZ);
                              double centerOffsetX = (minX + maxX) * 0.5 - originX;
                              double centerOffsetY = (minY + maxY) * 0.5 - originY;
                              double centerOffsetZ = (minZ + maxZ) * 0.5 - originZ;
                              float[] blockSample = new float[]{minX, minY, minZ, maxX, maxY, maxZ, 0.0F, 0.0F};
                              blockSample[6] = (float)Math.sqrt(
                                 centerOffsetX * centerOffsetX + centerOffsetY * centerOffsetY + centerOffsetZ * centerOffsetZ
                              );
                              blockSample[7] = exposedFaceMask;
                              blockSamples.add(blockSample);
                           }
                        }
                     }
                  }
               }
            }
         }

         blockSamples.sort((firstSample, secondSample) -> Float.compare(firstSample[6], secondSample[6]));
         int blockCount = Math.min(blockSamples.size(), MAX_BLOCKS);
         float[] packedBoundsAndFaces = new float[blockCount * 7];
         float[] blockDistances = new float[blockCount];

         for (byte blockIndex = 0; blockIndex < blockCount; blockIndex += 1) {
            float[] blockSample = blockSamples.get(blockIndex);
            int packedOffset = blockIndex * 7;
            System.arraycopy(blockSample, 0, packedBoundsAndFaces, packedOffset, 6);
            packedBoundsAndFaces[blockIndex * 7 + 6] = blockSample[7];
            blockDistances[blockIndex] = blockSample[6];
         }

         float clampedSpeed = Math.max(1.0F, speed);
         long createdAtNanos = System.nanoTime();
         scans.add(new ScanFx.Scan(
            originX, originY, originZ, scanRange, clampedSpeed, createdAtNanos, packedBoundsAndFaces, blockDistances, blockCount
         ));
      }
   }

   public static boolean isEmpty() {
      return scans.isEmpty();
   }

   public static void render(float partialTick, float opacity, boolean throughWalls, float[] primaryColor, float[] secondaryColor) {
      if (!scans.isEmpty()) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.level == null) {
            scans.clear();
         } else {
            Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
            long currentTimeNanos = System.nanoTime();
            float maximumScanRange = 0.0F;
            WorldFx.begin();
            Iterator<ScanFx.Scan> scanIterator = scans.iterator();

            while (scanIterator.hasNext()) {
               ScanFx.Scan scan = scanIterator.next();
               float scanProgress = (float)(currentTimeNanos - scan.createdAtNanos) / 1.0E9F * scan.speed;
               if (scanProgress > scan.range + 8.0F) {
                  scanIterator.remove();
               } else {
                  maximumScanRange = Math.max(maximumScanRange, scan.range);
                  float scanOffsetX = (float)(scan.x - cameraPosition.x);
                  float scanOffsetY = (float)(scan.y - cameraPosition.y);
                  float scanOffsetZ = (float)(scan.z - cameraPosition.z);
                  int firstVisibleBlock = lowerBound(scan.blockDistances, scan.blockCount, scanProgress - 8.0F);
                  int renderedBlockCount = 0;

                  for (int blockIndex = firstVisibleBlock;
                     blockIndex < scan.blockCount
                        && scan.blockDistances[blockIndex] <= scanProgress + 1.2F
                        && renderedBlockCount < MAX_DRAWN
                        && !(scan.blockDistances[blockIndex] > scan.range);
                     blockIndex++
                  ) {
                     int packedOffset = blockIndex * 7;
                     faces(
                        scan.packedBoundsAndFaces[packedOffset],
                        scan.packedBoundsAndFaces[packedOffset + 1],
                        scan.packedBoundsAndFaces[packedOffset + 2],
                        scan.packedBoundsAndFaces[packedOffset + 3],
                        scan.packedBoundsAndFaces[packedOffset + 4],
                        scan.packedBoundsAndFaces[packedOffset + 5],
                        (int)scan.packedBoundsAndFaces[packedOffset + 6],
                        0.004F,
                        cameraPosition,
                        scanOffsetX,
                        scanOffsetY,
                        scanOffsetZ,
                        scanProgress
                     );
                     renderedBlockCount++;
                  }

                  AABB scanBounds = new AABB(
                     scan.x - scan.range,
                     scan.y - scan.range,
                     scan.z - scan.range,
                     scan.x + scan.range,
                     scan.y + scan.range,
                     scan.z + scan.range
                  );

                  for (Entity entity : minecraft.level.getEntities(
                     (Entity)null,
                     scanBounds,
                     candidate -> candidate instanceof LivingEntity && candidate != minecraft.player && candidate.isAlive()
                  )) {
                     Vec3 entityPosition = entity.getPosition(partialTick);
                     AABB entityBounds = entity.getBoundingBox()
                        .move(
                           entityPosition.x - entity.getX(),
                           entityPosition.y - entity.getY(),
                           entityPosition.z - entity.getZ()
                        )
                        .inflate(0.04);
                     faces(
                        (float)entityBounds.minX,
                        (float)entityBounds.minY,
                        (float)entityBounds.minZ,
                        (float)entityBounds.maxX,
                        (float)entityBounds.maxY,
                        (float)entityBounds.maxZ,
                        63,
                        0.0F,
                        cameraPosition,
                        scanOffsetX,
                        scanOffsetY,
                        scanOffsetZ,
                        scanProgress
                     );
                  }
               }
            }

            if (!WorldFx.isEmpty()) {
               float rangeUniform = maximumScanRange;
               float timeUniform = (float)(currentTimeNanos / 1.0E9 % 3600.0);
               WorldFx.flush("scan", throughWalls, shader -> {
                  shader.setUniform3f("uColor1", primaryColor[0], primaryColor[1], primaryColor[2]);
                  shader.setUniform3f("uColor2", secondaryColor[0], secondaryColor[1], secondaryColor[2]);
                  shader.setUniform1f("uRange", rangeUniform);
                  shader.setUniform1f("uTrail", 1.6F);
                  shader.setUniform1f("uOpacity", opacity);
                  shader.setUniform1f("uTime", timeUniform);
               });
            }
         }
      }
   }

   static void faces(
      float minX,
      float minY,
      float minZ,
      float maxX,
      float maxY,
      float maxZ,
      int visibleFaceMask,
      float faceOffset,
      Vec3 cameraPosition,
      float scanOffsetX,
      float scanOffsetY,
      float scanOffsetZ,
      float scanProgress
   ) {
      float minRelativeX = minX - (float)cameraPosition.x;
      float maxRelativeX = maxX - (float)cameraPosition.x;
      float minRelativeY = minY - (float)cameraPosition.y;
      float maxRelativeY = maxY - (float)cameraPosition.y;
      float minRelativeZ = minZ - (float)cameraPosition.z;
      float maxRelativeZ = maxZ - (float)cameraPosition.z;
      float sizeX = maxRelativeX - minRelativeX;
      float sizeY = maxRelativeY - minRelativeY;
      float sizeZ = maxRelativeZ - minRelativeZ;
      if ((visibleFaceMask & 1) != 0) {
         quad(
            maxRelativeX + faceOffset, minRelativeY, minRelativeZ,
            0.0F, sizeY, 0.0F, 0.0F, 0.0F, sizeZ, sizeY, sizeZ,
            scanOffsetX, scanOffsetY, scanOffsetZ, scanProgress
         );
      }

      if ((visibleFaceMask & 2) != 0) {
         quad(
            minRelativeX - faceOffset, minRelativeY, minRelativeZ,
            0.0F, sizeY, 0.0F, 0.0F, 0.0F, sizeZ, sizeY, sizeZ,
            scanOffsetX, scanOffsetY, scanOffsetZ, scanProgress
         );
      }

      if ((visibleFaceMask & 4) != 0) {
         quad(
            minRelativeX, maxRelativeY + faceOffset, minRelativeZ,
            sizeX, 0.0F, 0.0F, 0.0F, 0.0F, sizeZ, sizeX, sizeZ,
            scanOffsetX, scanOffsetY, scanOffsetZ, scanProgress
         );
      }

      if ((visibleFaceMask & 8) != 0) {
         quad(
            minRelativeX, minRelativeY - faceOffset, minRelativeZ,
            sizeX, 0.0F, 0.0F, 0.0F, 0.0F, sizeZ, sizeX, sizeZ,
            scanOffsetX, scanOffsetY, scanOffsetZ, scanProgress
         );
      }

      if ((visibleFaceMask & 16) != 0) {
         quad(
            minRelativeX, minRelativeY, maxRelativeZ + faceOffset,
            sizeX, 0.0F, 0.0F, 0.0F, sizeY, 0.0F, sizeX, sizeY,
            scanOffsetX, scanOffsetY, scanOffsetZ, scanProgress
         );
      }

      if ((visibleFaceMask & 32) != 0) {
         quad(
            minRelativeX, minRelativeY, minRelativeZ - faceOffset,
            sizeX, 0.0F, 0.0F, 0.0F, sizeY, 0.0F, sizeX, sizeY,
            scanOffsetX, scanOffsetY, scanOffsetZ, scanProgress
         );
      }
   }

   static void quad(
      float x,
      float y,
      float z,
      float edgeOneX,
      float edgeOneY,
      float edgeOneZ,
      float edgeTwoX,
      float edgeTwoY,
      float edgeTwoZ,
      float textureWidth,
      float textureHeight,
      float scanOffsetX,
      float scanOffsetY,
      float scanOffsetZ,
      float scanProgress
   ) {
      WorldFx.vertex(x, y, z, 0.0F, 0.0F, scanOffsetX, scanOffsetY, scanOffsetZ, scanProgress, textureWidth, textureHeight);
      WorldFx.vertex(
         x + edgeOneX, y + edgeOneY, z + edgeOneZ, 1.0F, 0.0F,
         scanOffsetX, scanOffsetY, scanOffsetZ, scanProgress, textureWidth, textureHeight
      );
      WorldFx.vertex(
         x + edgeOneX + edgeTwoX, y + edgeOneY + edgeTwoY, z + edgeOneZ + edgeTwoZ, 1.0F, 1.0F,
         scanOffsetX, scanOffsetY, scanOffsetZ, scanProgress, textureWidth, textureHeight
      );
      WorldFx.vertex(x, y, z, 0.0F, 0.0F, scanOffsetX, scanOffsetY, scanOffsetZ, scanProgress, textureWidth, textureHeight);
      WorldFx.vertex(
         x + edgeOneX + edgeTwoX, y + edgeOneY + edgeTwoY, z + edgeOneZ + edgeTwoZ, 1.0F, 1.0F,
         scanOffsetX, scanOffsetY, scanOffsetZ, scanProgress, textureWidth, textureHeight
      );
      WorldFx.vertex(
         x + edgeTwoX, y + edgeTwoY, z + edgeTwoZ, 0.0F, 1.0F,
         scanOffsetX, scanOffsetY, scanOffsetZ, scanProgress, textureWidth, textureHeight
      );
   }

   private static int lowerBound(float[] sortedDistances, int length, float targetDistance) {
      int low = 0;
      int high = length;

      while (low < high) {
         int middle = low + high >>> 1;
         if (sortedDistances[middle] < targetDistance) {
            low = middle + 1;
         } else {
            high = middle;
         }
      }

      return low;
   }

   static {
      scans = new ArrayList<>();
   }

   static final class Scan {
      final double x;
      final double y;
      final double z;
      final float range;
      final float speed;
      final long createdAtNanos;
      final float[] packedBoundsAndFaces;
      final float[] blockDistances;
      final int blockCount;

      Scan(
         double originX,
         double originY,
         double originZ,
         float range,
         float speed,
         long createdAtNanos,
         float[] packedBoundsAndFaces,
         float[] blockDistances,
         int blockCount
      ) {
         this.x = originX;
         this.y = originY;
         this.z = originZ;
         this.range = range;
         this.speed = speed;
         this.createdAtNanos = createdAtNanos;
         this.packedBoundsAndFaces = packedBoundsAndFaces;
         this.blockDistances = blockDistances;
         this.blockCount = blockCount;
      }
   }
}
