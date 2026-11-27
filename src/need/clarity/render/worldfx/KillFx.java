package need.clarity.render.worldfx;

import java.util.ArrayList;
import java.util.List;

import need.clarity.util.ClarityRenderUtils;

import net.minecraft.world.phys.Vec3;

public final class KillFx {
   public static final String[] STYLES = new String[]{"Supernova", "Thunderbolt", "Soul Ascend", "Event Horizon", "Light Pillar", "Crystal Burst"};
   private static final float[] LIFE = new float[]{1.3F, 1.0F, 2.2F, 1.7F, 2.2F, 1.2F};
   private static final int[][] NATURAL = new int[][]{
      {16765562, 16738877}, {10475775, 5930239}, {6087167, 2780159}, {11820287, 3807884}, {16770442, 16777215}, {8382719, 13169919}
   };
   private static final List<KillFx.Kill> kills = new ArrayList<>();
   private static int counter = 0;
   private static final float[] RIGHT_AXIS = new float[3];
   private static final float[] UP_AXIS = new float[3];
   private static final float[] FORWARD_AXIS = new float[3];
   private static final float[] burstUniformData = new float[128];
   private static final float[] burstInfoUniformData = new float[128];

   private KillFx() {
   }

   public static int style(String requestedStyle) {
      if (requestedStyle != null) {
         for (int styleIndex = 0; styleIndex < STYLES.length; styleIndex++) {
            if (STYLES[styleIndex].equalsIgnoreCase(requestedStyle)) {
               return styleIndex;
            }
         }
      }

      return -1;
   }

   public static void spawn(int style, double x, double y, double z, float width, float height) {
      kills.add(new KillFx.Kill(style, x, y, z, width, height, System.nanoTime(), counter++ * 0.6180339F % 1.0F));

      while (kills.size() > 24) {
         kills.remove(0);
      }
   }

   public static void clear() {
      kills.clear();
   }

   public static void render(float scale, float opacity, boolean throughWalls, boolean naturalColors, float[] primaryColor, float[] secondaryColor) {
      long currentTimeNanos = System.nanoTime();
      kills.removeIf(killEffect -> (currentTimeNanos - killEffect.createdAtNanos) / 1.0E9 > LIFE[killEffect.style]);
      if (!kills.isEmpty()) {
         Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
         WorldFx.axes(RIGHT_AXIS, UP_AXIS, FORWARD_AXIS);
         float rightX = RIGHT_AXIS[0];
         float rightZ = RIGHT_AXIS[2];
         float horizontalLength = (float)Math.sqrt(rightX * rightX + rightZ * rightZ);
         if (horizontalLength < 1.0E-4F) {
            rightX = 1.0F;
            rightZ = 0.0F;
         } else {
            rightX /= horizontalLength;
            rightZ /= horizontalLength;
         }

         float timeSeconds = (float)(currentTimeNanos / 1.0E9 % 3600.0);

         for (int styleIndex = 0; styleIndex < STYLES.length; styleIndex++) {
            float[] stylePrimaryColor = naturalColors ? rgb(NATURAL[styleIndex][0]) : primaryColor;
            float[] styleSecondaryColor = naturalColors ? rgb(NATURAL[styleIndex][1]) : secondaryColor;
            WorldFx.begin();
            int instanceCount = 0;

            for (KillFx.Kill kill : kills) {
               if (kill.style == styleIndex) {
                  float progress = (float)Math.min(1.0, (currentTimeNanos - kill.createdAtNanos) / 1.0E9 / LIFE[styleIndex]);
                  float relativeX = (float)(kill.x - cameraPosition.x);
                  float relativeY = (float)(kill.y - cameraPosition.y);
                  float relativeZ = (float)(kill.z - cameraPosition.z);
                  float centerY = relativeY + kill.height * 0.5F;
                  switch (styleIndex) {
                     case 0:
                        billboard(relativeX, centerY, relativeZ, 2.2F * scale, 1.3F, stylePrimaryColor, opacity, progress, 0, kill.seed);
                        ground(relativeX, relativeY, relativeZ, 4.0F * scale, 1.25F, stylePrimaryColor, opacity, progress, 1, kill.seed);
                        break;
                     case 1:
                        upright(relativeX, relativeY, relativeZ, rightX, rightZ, 1.6F * scale, 30.0F, stylePrimaryColor, opacity, progress, 0, kill.seed);
                        ground(relativeX, relativeY, relativeZ, 2.0F * scale, 1.25F, stylePrimaryColor, opacity, progress, 1, kill.seed);
                        break;
                     case 2:
                        upright(relativeX, relativeY, relativeZ, rightX, rightZ, 0.9F * scale, kill.height * 2.6F * scale, stylePrimaryColor, opacity, progress, 0, kill.seed);
                        break;
                     case 3:
                        billboard(relativeX, centerY, relativeZ, 1.8F * scale, 1.2F, stylePrimaryColor, opacity, progress, 0, kill.seed);
                        break;
                     case 4:
                        upright(relativeX, relativeY, relativeZ, rightX, rightZ, 0.9F * scale, 24.0F, stylePrimaryColor, opacity, progress, 0, kill.seed);
                        ground(relativeX, relativeY, relativeZ, 1.3F * scale, 1.25F, stylePrimaryColor, opacity, progress, 1, kill.seed);
                        break;
                     default:
                        billboard(relativeX, centerY, relativeZ, 1.4F * scale, 1.0F, stylePrimaryColor, opacity, progress, 0, kill.seed);
                        if (instanceCount < 32) {
                           int burstIndex = instanceCount++;
                           burstUniformData[burstIndex * 4] = relativeX;
                           burstUniformData[burstIndex * 4 + 1] = centerY;
                           burstUniformData[burstIndex * 4 + 2] = relativeZ;
                           burstUniformData[burstIndex * 4 + 3] = (float)((currentTimeNanos - kill.createdAtNanos) / 1.0E9);
                           burstInfoUniformData[burstIndex * 4] = kill.seed;
                           burstInfoUniformData[burstIndex * 4 + 1] = (0.8F + kill.width) * scale;
                           burstInfoUniformData[burstIndex * 4 + 2] = LIFE[styleIndex];
                        }
                  }
               }
            }

            if (!WorldFx.isEmpty()) {
               int activeStyle = styleIndex;
               WorldFx.flush("killfx", throughWalls, program -> {
                  program.setUniform1f("uTime", timeSeconds);
                  program.setUniform1i("uStyle", activeStyle);
                  program.setUniform3f("uColor2", styleSecondaryColor[0], styleSecondaryColor[1], styleSecondaryColor[2]);
               });
               if (instanceCount > 0) {
                  for (int paddingIndex = instanceCount; paddingIndex < 32; paddingIndex++) {
                     burstUniformData[paddingIndex * 4 + 3] = 99.0F;
                  }

                  WorldFx.drawInstanced("burst", instanceCount * 48, throughWalls, 0, program -> {
                     program.setUniform4fv("uBurst", burstUniformData);
                     program.setUniform4fv("uInfo", burstInfoUniformData);
                     program.setUniform1i("uPer", 48);
                     program.setUniform1i("uStyle", 3);
                     program.setUniform1f("uSize", 1.5F * scale);
                     program.setUniform3f("uColor1", stylePrimaryColor[0], stylePrimaryColor[1], stylePrimaryColor[2]);
                     program.setUniform3f("uColor2", styleSecondaryColor[0], styleSecondaryColor[1], styleSecondaryColor[2]);
                     program.setUniform1i("uNatural", 0);
                  });
               }
            }
         }
      }
   }

   private static void billboard(float centerX, float centerY, float centerZ, float size, float aspect, float[] color, float opacity, float progress, int effectPhase, float seed) {
      quad(centerX, centerY, centerZ, RIGHT_AXIS[0], RIGHT_AXIS[1], RIGHT_AXIS[2], UP_AXIS[0], UP_AXIS[1], UP_AXIS[2], size * aspect, size * aspect, -aspect, -aspect, aspect, aspect, color, opacity, progress, effectPhase + seed * 0.99F);
   }

   private static void ground(float centerX, float centerY, float centerZ, float size, float aspect, float[] color, float opacity, float progress, int effectPhase, float seed) {
      quad(
         centerX,
         centerY + 0.02F,
         centerZ,
         1.0F,
         0.0F,
         0.0F,
         0.0F,
         0.0F,
         1.0F,
         size * aspect,
         size * aspect,
         -aspect,
         -aspect,
         aspect,
         aspect,
         color,
         opacity,
         progress,
         effectPhase + seed * 0.99F
      );
   }

   private static void upright(
      float centerX, float centerY, float centerZ, float horizontalX, float horizontalZ, float width, float height, float[] color, float opacity, float progress, int effectPhase, float seed
   ) {
      quad(
         centerX,
         centerY + height * 0.5F,
         centerZ,
         horizontalX,
         0.0F,
         horizontalZ,
         0.0F,
         1.0F,
         0.0F,
         width,
         height * 0.5F,
         -1.0F,
         0.0F,
         1.0F,
         1.0F,
         color,
         opacity,
         progress,
         effectPhase + seed * 0.99F
      );
   }

   private static void quad(
      float centerX,
      float centerY,
      float centerZ,
      float axisX,
      float axisY,
      float axisZ,
      float upX,
      float upY,
      float upZ,
      float horizontalScale,
      float verticalScale,
      float leftU,
      float bottomV,
      float rightU,
      float topV,
      float[] color,
      float opacity,
      float progress,
      float effectPhase
   ) {
      float[][] uvCorners = new float[][]{{leftU, bottomV}, {rightU, bottomV}, {rightU, topV}, {leftU, topV}};
      float[][] vertexPositions = new float[4][];
      float centerU = (leftU + rightU) * 0.5F;
      float centerV = (bottomV + topV) * 0.5F;
      float halfWidth = (rightU - leftU) * 0.5F;
      float halfHeight = (topV - bottomV) * 0.5F;

      for (int vertexIndex = 0; vertexIndex < 4; vertexIndex++) {
         float normalizedU = (uvCorners[vertexIndex][0] - centerU) / halfWidth;
         float normalizedV = (uvCorners[vertexIndex][1] - centerV) / halfHeight;
         vertexPositions[vertexIndex] = new float[]{
            centerX + axisX * horizontalScale * normalizedU + upX * verticalScale * normalizedV,
            centerY + axisY * horizontalScale * normalizedU + upY * verticalScale * normalizedV,
            centerZ + axisZ * horizontalScale * normalizedU + upZ * verticalScale * normalizedV
         };
      }

      int[] triangleIndices = new int[]{0, 1, 2, 0, 2, 3};

      for (int vertexIndex : triangleIndices) {
         WorldFx.vertex(vertexPositions[vertexIndex][0], vertexPositions[vertexIndex][1], vertexPositions[vertexIndex][2], uvCorners[vertexIndex][0], uvCorners[vertexIndex][1], color[0], color[1], color[2], opacity, progress, effectPhase);
      }
   }

   private static float[] rgb(int packedColor) {
      return new float[]{(packedColor >> 16 & 0xFF) / 255.0F, (packedColor >> 8 & 0xFF) / 255.0F, (packedColor & 0xFF) / 255.0F};
   }

   static final class Kill {
      final int style;
      final double x;
      final double y;
      final double z;
      final float width;
      final float height;
      final long createdAtNanos;
      final float seed;

      Kill(
         int style,
         double x,
         double y,
         double z,
         float width,
         float height,
         long createdAtNanos,
         float seed
      ) {
         this.style = style;
         this.x = x;
         this.y = y;
         this.z = z;
         this.width = width;
         this.height = height;
         this.createdAtNanos = createdAtNanos;
         this.seed = seed;
      }
   }
}
