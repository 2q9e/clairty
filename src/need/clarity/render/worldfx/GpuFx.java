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
   private static final int HM = 96;
   private static final float[] heights = new float[9216];
   private static int hmOriginX;
   private static int hmOriginZ;
   private static int hmBaseY;
   private static boolean hmValid = false;
   private static boolean hmDirty = false;
   private static long hmBuiltAt = 0L;
   private static int hmTex = 0;
   private static FloatBuffer hmBuf;
   private static final List<GpuFx$Burst> bursts = new ArrayList<>();
   private static final float[] uBurst = new float[128];
   private static final float[] uInfo = new float[128];
   private static int burstCounter = 0;

   private GpuFx() {
   }

   public static int skyStyle(String var0) {
      return indexOf(SKY, var0);
   }

   public static int hitStyle(String var0) {
      return indexOf(HIT, var0);
   }

   public static void tickHeightmap() {
      Minecraft var0 = Minecraft.getInstance();
      if (var0 != null && var0.level != null) {
         Vec3 var1 = ClarityRenderUtils.getCameraPos();
         int var2 = (int)Math.floor(var1.x);
         int var3 = (int)Math.floor(var1.z);
         long var4 = System.nanoTime();
         boolean var6 = Math.abs(var2 - (hmOriginX + 48)) > 10 || Math.abs(var3 - (hmOriginZ + 48)) > 10;
         if (!hmValid || var6 || var4 - hmBuiltAt >= 2000000000L) {
            hmOriginX = var2 - 48;
            hmOriginZ = var3 - 48;
            hmBaseY = (int)Math.floor(var1.y);

            for (int var7 = 0; var7 < 96; var7++) {
               for (int var8 = 0; var8 < 96; var8++) {
                  int var9 = var0.level.getHeight(Types.MOTION_BLOCKING, hmOriginX + var8, hmOriginZ + var7);
                  heights[var7 * 96 + var8] = var9 - hmBaseY;
               }
            }

            hmValid = true;
            hmDirty = true;
            hmBuiltAt = var4;
         }
      }
   }

   private static int heightTexture() {
      if (!hmValid) {
         return 0;
      } else if (hmTex != 0 && !hmDirty) {
         return hmTex;
      } else {
         if (hmBuf == null) {
            hmBuf = MemoryUtil.memAllocFloat(9216);
         }

         hmBuf.clear();
         hmBuf.put(heights).flip();
         GlStateManager._activeTexture(33984);
         int var0 = GL11.glGetInteger(32873);
         int var1 = GL11.glGetInteger(35055);
         int var2 = GL11.glGetInteger(3314);
         int var3 = GL11.glGetInteger(3316);
         int var4 = GL11.glGetInteger(3315);
         int var5 = GL11.glGetInteger(3317);
         GL15.glBindBuffer(35052, 0);
         GL11.glPixelStorei(3314, 0);
         GL11.glPixelStorei(3316, 0);
         GL11.glPixelStorei(3315, 0);
         GL11.glPixelStorei(3317, 4);
         boolean var6 = hmTex == 0;
         if (var6) {
            hmTex = GL11.glGenTextures();
         }

         GlStateManager._bindTexture(hmTex);
         if (var6) {
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            GL11.glTexParameteri(3553, 33085, 0);
            GL11.glTexImage2D(3553, 0, 33326, 96, 96, 0, 6403, 5126, hmBuf);
         } else {
            GL11.glTexSubImage2D(3553, 0, 0, 0, 96, 96, 6403, 5126, hmBuf);
         }

         GL11.glPixelStorei(3314, var2);
         GL11.glPixelStorei(3316, var3);
         GL11.glPixelStorei(3315, var4);
         GL11.glPixelStorei(3317, var5);
         GL15.glBindBuffer(35052, var1);
         GlStateManager._bindTexture(var0);
         hmDirty = false;
         return hmTex;
      }
   }

   public static void sky(
      int var0, int var1, float var2, float var3, float var4, float var5, float[] var6, float[] var7, boolean var8, float var9, boolean var10, float var11
   ) {
      Vec3 var12 = ClarityRenderUtils.getCameraPos();
      float var13 = Math.max(4.0F, Math.min(var2, 46.0F) * 2.0F);
      float var14 = Math.max(6.0F, var3 * 2.5F);
      float var15 = (float)mod(var12.x, var13);
      float var16 = (float)mod(var12.y, var14);
      float var17 = (float)mod(var12.z, var13);
      int var18 = var10 ? heightTexture() : 0;
      boolean var19 = var18 != 0;
      float var20 = (float)(var12.x - hmOriginX);
      float var21 = (float)(var12.z - hmOriginZ);
      float var22 = (float)(var12.y - hmBaseY);
      WorldFx.drawInstanced("weather", var1, false, var18, var17x -> {
         var17x.setUniform1f("uTime", var11);
         var17x.setUniform2f("uBox", var13, var14);
         var17x.setUniform3f("uCamMod", var15, var16, var17);
         var17x.setUniform1i("uStyle", var0);
         var17x.setUniform1f("uSize", var5);
         var17x.setUniform1f("uSpeed", var4);
         var17x.setUniform1i("uHeight", 0);
         var17x.setUniform2f("uHmOff", var20, var21);
         var17x.setUniform1f("uHmCamY", var22);
         var17x.setUniform1i("uUseHeight", var19 ? 1 : 0);
         var17x.setUniform1i("uHmSize", 96);
         var17x.setUniform3f("uColor1", var6[0], var6[1], var6[2]);
         var17x.setUniform3f("uColor2", var7[0], var7[1], var7[2]);
         var17x.setUniform1i("uNatural", var8 ? 1 : 0);
         var17x.setUniform1f("uOpacity", var9);
      });
   }

   public static void addBurst(int var0, double var1, double var3, double var5, float var7) {
      float var8 = HIT_LIFE[Math.max(0, Math.min(HIT_LIFE.length - 1, var0))];
      float var9 = burstCounter++ * 0.6180339F % 1.0F;
      bursts.add(new GpuFx$Burst(var1, var3, var5, System.nanoTime(), var9, var7, var8));

      while (bursts.size() > 32) {
         bursts.remove(0);
      }
   }

   public static boolean hasBursts() {
      return !bursts.isEmpty();
   }

   public static void renderBursts(int var0, int var1, float var2, float[] var3, float[] var4, boolean var5, boolean var6) {
      long var7 = System.nanoTime();
      bursts.removeIf(var2x -> (var7 - var2x.t) / 1.0E9 > var2x.life);
      if (!bursts.isEmpty()) {
         Vec3 var9 = ClarityRenderUtils.getCameraPos();
         int var10 = bursts.size();
         Arrays.fill(uBurst, 0.0F);
         Arrays.fill(uInfo, 0.0F);

         for (int var11 = 0; var11 < var10; var11++) {
            GpuFx$Burst var12 = bursts.get(var11);
            uBurst[var11 * 4] = (float)(var12.x - var9.x);
            uBurst[var11 * 4 + 1] = (float)(var12.y - var9.y);
            uBurst[var11 * 4 + 2] = (float)(var12.z - var9.z);
            uBurst[var11 * 4 + 3] = (float)((var7 - var12.t) / 1.0E9);
            uInfo[var11 * 4] = var12.seed;
            uInfo[var11 * 4 + 1] = var12.scale;
            uInfo[var11 * 4 + 2] = var12.life;
         }

         int var13 = Math.max(4, Math.min(64, var1));
         WorldFx.drawInstanced("burst", var10 * var13, var6, 0, var6x -> {
            var6x.setUniform4fv("uBurst", uBurst);
            var6x.setUniform4fv("uInfo", uInfo);
            var6x.setUniform1i("uPer", var13);
            var6x.setUniform1i("uStyle", var0);
            var6x.setUniform1f("uSize", var2);
            var6x.setUniform3f("uColor1", var3[0], var3[1], var3[2]);
            var6x.setUniform3f("uColor2", var4[0], var4[1], var4[2]);
            var6x.setUniform1i("uNatural", var5 ? 1 : 0);
         });
      }
   }

   public static void auraParticles(
      int var0,
      double var1,
      double var3,
      double var5,
      float var7,
      float var8,
      int var9,
      float var10,
      float[] var11,
      float[] var12,
      float var13,
      float var14,
      boolean var15
   ) {
      Vec3 var16 = ClarityRenderUtils.getCameraPos();
      float var18 = (float)(var1 - var16.x);
      float var19 = (float)(var3 - var16.y);
      float var20 = (float)(var5 - var16.z);
      int var21 = var0 == 0 ? var9 * 14 : var9;
      WorldFx.drawInstanced("aurap", var21, var15, 0, var11x -> {
         var11x.setUniform3f("uCenter", var18, var19, var20);
         var11x.setUniform1f("uHeight", var7);
         var11x.setUniform1f("uRadius", var8);
         var11x.setUniform1f("uTime", var14);
         var11x.setUniform1f("uSize", var10);
         var11x.setUniform1i("uMode", var0);
         var11x.setUniform1i("uTail", 14);
         var11x.setUniform3f("uColor1", var11[0], var11[1], var11[2]);
         var11x.setUniform3f("uColor2", var12[0], var12[1], var12[2]);
         var11x.setUniform1f("uOpacity", var13);
      });
   }

   private static double mod(double var0, double var2) {
      double var4 = var0 % var2;
      return var4 < 0.0 ? var4 + var2 : var4;
   }

   private static int indexOf(String[] var0, String var1) {
      if (var1 != null) {
         for (int var2 = 0; var2 < var0.length; var2++) {
            if (var0[var2].equalsIgnoreCase(var1)) {
               return var2;
            }
         }
      }

      return -1;
   }
}
