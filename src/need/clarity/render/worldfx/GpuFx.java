package need.clarity.render.worldfx;

import com.mojang.blaze3d.opengl.GlStateManager;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import need.clarity.util.ClarityRenderUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.system.MemoryUtil;

public final class GpuFx {
   public static final String[] SKY = new String[]{"Snow", "Rain", "Sakura", "Embers", "Fireflies", "Starfall", "Leaves", "Hearts"};
   public static final String[] HIT = new String[]{"Sparks", "Stars", "Hearts", "Shards", "Blood", "Magic", "Nova", "Confetti"};
   private static final float[] HIT_LIFE = new float[]{0.6F, 0.9F, 1.2F, 0.9F, 0.8F, 1.1F, 0.7F, 1.4F};
   private static final int HEIGHTMAP_SIZE = 96;
   private static final float[] heightOffsets = new float[HEIGHTMAP_SIZE * HEIGHTMAP_SIZE];
   private static int heightmapOriginBlockX;
   private static int heightmapOriginBlockZ;
   private static int heightmapBaseY;
   private static boolean heightmapValid = false;
   private static boolean heightmapTextureDirty = false;
   private static long heightmapBuiltAtNanos = 0L;
   private static int heightmapTextureId = 0;
   private static FloatBuffer heightmapUploadBuffer;
   private static final List<GpuFx.Burst> bursts = new ArrayList<>();
   private static final float[] burstUniformData = new float[128];
   private static final float[] burstInfoUniformData = new float[128];
   private static int burstCounter = 0;

   private GpuFx() {
   }

   public static int skyStyle(String styleName) {
      return indexOf(SKY, styleName);
   }

   public static int hitStyle(String styleName) {
      return indexOf(HIT, styleName);
   }

   public static void tickHeightmap() {
      Minecraft minecraftClient = Minecraft.getInstance();
      if (minecraftClient != null && minecraftClient.level != null) {
         Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
         int cameraBlockX = (int)Math.floor(cameraPosition.x);
         int cameraBlockZ = (int)Math.floor(cameraPosition.z);
         long currentTimeNanos = System.nanoTime();
         int heightmapCenterOffset = HEIGHTMAP_SIZE / 2;
         boolean cameraMovedFar = Math.abs(cameraBlockX - (heightmapOriginBlockX + heightmapCenterOffset)) > 10
            || Math.abs(cameraBlockZ - (heightmapOriginBlockZ + heightmapCenterOffset)) > 10;
         if (!heightmapValid || cameraMovedFar || currentTimeNanos - heightmapBuiltAtNanos >= 2000000000L) {
            heightmapOriginBlockX = cameraBlockX - heightmapCenterOffset;
            heightmapOriginBlockZ = cameraBlockZ - heightmapCenterOffset;
            heightmapBaseY = (int)Math.floor(cameraPosition.y);

            for (int columnZ = 0; columnZ < HEIGHTMAP_SIZE; columnZ++) {
               for (int columnX = 0; columnX < HEIGHTMAP_SIZE; columnX++) {
                  int worldHeight = minecraftClient.level.getHeight(
                     Types.MOTION_BLOCKING, heightmapOriginBlockX + columnX, heightmapOriginBlockZ + columnZ
                  );
                  heightOffsets[columnZ * HEIGHTMAP_SIZE + columnX] = worldHeight - heightmapBaseY;
               }
            }

            heightmapValid = true;
            heightmapTextureDirty = true;
            heightmapBuiltAtNanos = currentTimeNanos;
         }
      }
   }

   private static int heightTexture() {
      if (!heightmapValid) {
         return 0;
      } else if (heightmapTextureId != 0 && !heightmapTextureDirty) {
         return heightmapTextureId;
      } else {
         if (heightmapUploadBuffer == null) {
            heightmapUploadBuffer = MemoryUtil.memAllocFloat(HEIGHTMAP_SIZE * HEIGHTMAP_SIZE);
         }

         heightmapUploadBuffer.clear();
         heightmapUploadBuffer.put(heightOffsets).flip();
         GlStateManager._activeTexture(33984);
         int previousTextureBinding = GL11.glGetInteger(32873);
         int previousUnpackBufferBinding = GL11.glGetInteger(35055);
         int previousUnpackRowLength = GL11.glGetInteger(3314);
         int previousUnpackSkipPixels = GL11.glGetInteger(3316);
         int previousUnpackSkipRows = GL11.glGetInteger(3315);
         int previousUnpackAlignment = GL11.glGetInteger(3317);
         GL15.glBindBuffer(35052, 0);
         GL11.glPixelStorei(3314, 0);
         GL11.glPixelStorei(3316, 0);
         GL11.glPixelStorei(3315, 0);
         GL11.glPixelStorei(3317, 4);
         boolean createTexture = heightmapTextureId == 0;
         if (createTexture) {
            heightmapTextureId = GL11.glGenTextures();
         }

         GlStateManager._bindTexture(heightmapTextureId);
         if (createTexture) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            GL11.glTexParameteri(3553, 33085, 0);
            GL11.glTexImage2D(3553, 0, 33326, HEIGHTMAP_SIZE, HEIGHTMAP_SIZE, 0, 6403, 5126, heightmapUploadBuffer);
         } else {
            GL11.glTexSubImage2D(3553, 0, 0, 0, HEIGHTMAP_SIZE, HEIGHTMAP_SIZE, 6403, 5126, heightmapUploadBuffer);
         }

         GL11.glPixelStorei(3314, previousUnpackRowLength);
         GL11.glPixelStorei(3316, previousUnpackSkipPixels);
         GL11.glPixelStorei(3315, previousUnpackSkipRows);
         GL11.glPixelStorei(3317, previousUnpackAlignment);
         GL15.glBindBuffer(35052, previousUnpackBufferBinding);
         GlStateManager._bindTexture(previousTextureBinding);
         heightmapTextureDirty = false;
         return heightmapTextureId;
      }
   }

   public static void sky(
      int styleIndex, int instanceCount, float horizontalScale, float verticalScale, float particleSpeed, float particleSize, float[] primaryColor, float[] secondaryColor, boolean naturalColor, float opacity, boolean useHeightmap, float animationTimeSeconds
   ) {
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      float horizontalBoxSize = Math.max(4.0F, Math.min(horizontalScale, 46.0F) * 2.0F);
      float verticalBoxSize = Math.max(6.0F, verticalScale * 2.5F);
      float cameraModuloX = (float)mod(cameraPosition.x, horizontalBoxSize);
      float cameraModuloY = (float)mod(cameraPosition.y, verticalBoxSize);
      float cameraModuloZ = (float)mod(cameraPosition.z, horizontalBoxSize);
      int heightmapTexture = useHeightmap ? heightTexture() : 0;
      boolean hasHeightmapTexture = heightmapTexture != 0;
      float cameraHeightmapX = (float)(cameraPosition.x - heightmapOriginBlockX);
      float cameraHeightmapZ = (float)(cameraPosition.z - heightmapOriginBlockZ);
      float cameraHeightmapY = (float)(cameraPosition.y - heightmapBaseY);
      WorldFx.drawInstanced("weather", instanceCount, false, heightmapTexture, shaderProgram -> {
         shaderProgram.setUniform1f("uTime", animationTimeSeconds);
         shaderProgram.setUniform2f("uBox", horizontalBoxSize, verticalBoxSize);
         shaderProgram.setUniform3f("uCamMod", cameraModuloX, cameraModuloY, cameraModuloZ);
         shaderProgram.setUniform1i("uStyle", styleIndex);
         shaderProgram.setUniform1f("uSize", particleSize);
         shaderProgram.setUniform1f("uSpeed", particleSpeed);
         shaderProgram.setUniform1i("uHeight", 0);
         shaderProgram.setUniform2f("uHmOff", cameraHeightmapX, cameraHeightmapZ);
         shaderProgram.setUniform1f("uHmCamY", cameraHeightmapY);
         shaderProgram.setUniform1i("uUseHeight", hasHeightmapTexture ? 1 : 0);
         shaderProgram.setUniform1i("uHmSize", HEIGHTMAP_SIZE);
         shaderProgram.setUniform3f("uColor1", primaryColor[0], primaryColor[1], primaryColor[2]);
         shaderProgram.setUniform3f("uColor2", secondaryColor[0], secondaryColor[1], secondaryColor[2]);
         shaderProgram.setUniform1i("uNatural", naturalColor ? 1 : 0);
         shaderProgram.setUniform1f("uOpacity", opacity);
      });
   }

   public static void addBurst(int styleIndex, double worldX, double worldY, double worldZ, float particleScale) {
      float lifetimeSeconds = HIT_LIFE[Math.max(0, Math.min(HIT_LIFE.length - 1, styleIndex))];
      float seed = burstCounter++ * 0.6180339F % 1.0F;
      bursts.add(new GpuFx.Burst(worldX, worldY, worldZ, System.nanoTime(), seed, particleScale, lifetimeSeconds));

      while (bursts.size() > 32) {
         bursts.remove(0);
      }
   }

   public static boolean hasBursts() {
      return !bursts.isEmpty();
   }

   public static void renderBursts(int styleIndex, int requestedParticlesPerBurst, float particleSize, float[] primaryColor, float[] secondaryColor, boolean naturalColor, boolean renderThroughWalls) {
      long renderTimeNanos = System.nanoTime();
      bursts.removeIf(burstToExpire -> (renderTimeNanos - burstToExpire.createdAtNanos) / 1.0E9 > burstToExpire.life);
      if (!bursts.isEmpty()) {
         Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
         int burstCount = bursts.size();
         Arrays.fill(burstUniformData, 0.0F);
         Arrays.fill(burstInfoUniformData, 0.0F);

         for (int burstIndex = 0; burstIndex < burstCount; burstIndex++) {
            GpuFx.Burst burst = bursts.get(burstIndex);
            burstUniformData[burstIndex * 4] = (float)(burst.x - cameraPosition.x);
            burstUniformData[burstIndex * 4 + 1] = (float)(burst.y - cameraPosition.y);
            burstUniformData[burstIndex * 4 + 2] = (float)(burst.z - cameraPosition.z);
            burstUniformData[burstIndex * 4 + 3] = (float)((renderTimeNanos - burst.createdAtNanos) / 1.0E9);
            burstInfoUniformData[burstIndex * 4] = burst.seed;
            burstInfoUniformData[burstIndex * 4 + 1] = burst.scale;
            burstInfoUniformData[burstIndex * 4 + 2] = burst.life;
         }

         int particlesPerBurst = Math.max(4, Math.min(64, requestedParticlesPerBurst));
         WorldFx.drawInstanced("burst", burstCount * particlesPerBurst, renderThroughWalls, 0, shaderProgram -> {
            shaderProgram.setUniform4fv("uBurst", burstUniformData);
            shaderProgram.setUniform4fv("uInfo", burstInfoUniformData);
            shaderProgram.setUniform1i("uPer", particlesPerBurst);
            shaderProgram.setUniform1i("uStyle", styleIndex);
            shaderProgram.setUniform1f("uSize", particleSize);
            shaderProgram.setUniform3f("uColor1", primaryColor[0], primaryColor[1], primaryColor[2]);
            shaderProgram.setUniform3f("uColor2", secondaryColor[0], secondaryColor[1], secondaryColor[2]);
            shaderProgram.setUniform1i("uNatural", naturalColor ? 1 : 0);
         });
      }
   }

   public static void auraParticles(
      int particleMode,
      double centerX,
      double centerY,
      double centerZ,
      float particleHeight,
      float particleRadius,
      int requestedParticleCount,
      float particleSize,
      float[] primaryColor,
      float[] secondaryColor,
      float opacity,
      float animationTimeSeconds,
      boolean renderThroughWalls
   ) {
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      float relativeCenterX = (float)(centerX - cameraPosition.x);
      float relativeCenterY = (float)(centerY - cameraPosition.y);
      float relativeCenterZ = (float)(centerZ - cameraPosition.z);
      int particleInstanceCount = particleMode == 0 ? requestedParticleCount * 14 : requestedParticleCount;
      WorldFx.drawInstanced("aurap", particleInstanceCount, renderThroughWalls, 0, shaderProgram -> {
         shaderProgram.setUniform3f("uCenter", relativeCenterX, relativeCenterY, relativeCenterZ);
         shaderProgram.setUniform1f("uHeight", particleHeight);
         shaderProgram.setUniform1f("uRadius", particleRadius);
         shaderProgram.setUniform1f("uTime", animationTimeSeconds);
         shaderProgram.setUniform1f("uSize", particleSize);
         shaderProgram.setUniform1i("uMode", particleMode);
         shaderProgram.setUniform1i("uTail", 14);
         shaderProgram.setUniform3f("uColor1", primaryColor[0], primaryColor[1], primaryColor[2]);
         shaderProgram.setUniform3f("uColor2", secondaryColor[0], secondaryColor[1], secondaryColor[2]);
         shaderProgram.setUniform1f("uOpacity", opacity);
      });
   }

   private static double mod(double value, double divisor) {
      double remainder = value % divisor;
      return remainder < 0.0 ? remainder + divisor : remainder;
   }

   private static int indexOf(String[] styleNames, String styleName) {
      if (styleName != null) {
         for (int styleIndex = 0; styleIndex < styleNames.length; styleIndex++) {
            if (styleNames[styleIndex].equalsIgnoreCase(styleName)) {
               return styleIndex;
            }
         }
      }

      return -1;
   }

   static final class Burst {
      final double x;
      final double y;
      final double z;
      final long createdAtNanos;
      final float seed;
      final float scale;
      final float life;

      Burst(double x, double y, double z, long createdAtNanos, float seed, float scale, float lifetime) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.createdAtNanos = createdAtNanos;
         this.seed = seed;
         this.scale = scale;
         this.life = lifetime;
      }
   }
}
