package need.clarity.render.worldfx;

import com.mojang.blaze3d.opengl.GlStateManager;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import need.clarity.render.sky.SkyShaderRenderer;
import need.clarity.util.ClarityRenderUtils;

import net.minecraft.world.phys.Vec3;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;

public final class CorpseFx {
   private static final float LIFE = 2.1F;
   private static final float CUT_DELAY_SECONDS = 0.32F;
   private static final CorpseFx.Slot[] SLOTS = new CorpseFx.Slot[]{new CorpseFx.Slot(), new CorpseFx.Slot(), new CorpseFx.Slot(), new CorpseFx.Slot()};
   private static final List<CorpseFx.Corpse> corpses = new ArrayList<>();
   private static int counter = 0;

   private CorpseFx() {
   }

   public static CorpseFx.Slot acquire(int width, int height) {
      CorpseFx.Slot availableSlot = null;
      for (CorpseFx.Slot slot : SLOTS) {
         boolean slotInUse = false;
         for (CorpseFx.Corpse corpse : corpses) {
            if (corpse.slot == slot) {
               slotInUse = true;
               break;
            }
         }

         if (!slotInUse) {
            availableSlot = slot;
            break;
         }
      }

      if (availableSlot == null) {
         availableSlot = corpses.get(0).slot;
         corpses.remove(0);
      }

      if (availableSlot.fbo == 0 || availableSlot.width != width || availableSlot.height != height) {
         if (availableSlot.tex == 0) {
            availableSlot.tex = GL11.glGenTextures();
         }

         GlStateManager._activeTexture(33984);
         int previousTextureBinding = GL11.glGetInteger(32873);
         GlStateManager._bindTexture(availableSlot.tex);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glTexParameteri(3553, 33085, 0);
         int previousPixelUnpackBuffer = GL11.glGetInteger(35055);
         GL15.glBindBuffer(35052, 0);
         GL11.glTexImage2D(3553, 0, 32856, width, height, 0, 6408, 5121, (ByteBuffer)null);
         GL15.glBindBuffer(35052, previousPixelUnpackBuffer);
         GlStateManager._bindTexture(previousTextureBinding);
         if (availableSlot.fbo == 0) {
            availableSlot.fbo = GL30.glGenFramebuffers();
         }

         int previousFramebuffer = GL11.glGetInteger(36006);
         GL30.glBindFramebuffer(36160, availableSlot.fbo);
         GL30.glFramebufferTexture2D(36160, 36064, 3553, availableSlot.tex, 0);
         GL30.glBindFramebuffer(36160, previousFramebuffer);
         availableSlot.width = width;
         availableSlot.height = height;
      }

      return availableSlot;
   }

   public static int fbo(CorpseFx.Slot slot) {
      return slot.fbo;
   }

   public static void add(
      CorpseFx.Slot slot, double[] origin, double[] horizontalAxis, double[] verticalAxis, double groundHeight, int style
   ) {
      corpses.add(
         new CorpseFx.Corpse(
            slot,
            origin,
            horizontalAxis,
            verticalAxis,
            groundHeight,
            System.nanoTime(),
            style,
            counter++ * 0.6180339F % 1.0F,
            null,
            null
         )
      );
   }

   public static void addAnchored(
      CorpseFx.Slot slot,
      double[] anchor,
      double centerX,
      double centerY,
      double width,
      double height,
      double groundHeight,
      int style
   ) {
      corpses.add(
         new CorpseFx.Corpse(
            slot,
            new double[3],
            new double[3],
            new double[3],
            groundHeight,
            System.nanoTime(),
            style,
            counter++ * 0.6180339F % 1.0F,
            anchor,
            new double[]{centerX, centerY, width, height}
         )
      );
   }

   private static void place(CorpseFx.Corpse corpse) {
      if (corpse.anchor != null) {
         float[] cameraRight = new float[3];
         float[] cameraUp = new float[3];
         float[] cameraForward = new float[3];
         SkyShaderRenderer.cameraAxes(cameraRight, cameraUp, cameraForward);
         double centerX = corpse.anchorRectangle[0];
         double centerY = corpse.anchorRectangle[1];
         double width = corpse.anchorRectangle[2];
         double height = corpse.anchorRectangle[3];

         for (int axis = 0; axis < 3; axis++) {
            corpse.origin[axis] = corpse.anchor[axis] + cameraRight[axis] * (centerX - width / 2.0) + cameraUp[axis] * (centerY - height / 2.0);
            corpse.horizontalAxis[axis] = cameraRight[axis] * width;
            corpse.verticalAxis[axis] = cameraUp[axis] * height;
         }
      }
   }

   public static boolean isEmpty() {
      return corpses.isEmpty();
   }

   public static void render(float[] color1, float[] color2, boolean renderDepth) {
      long currentTimeNanos = System.nanoTime();
      corpses.removeIf(corpse -> (currentTimeNanos - corpse.createdAtNanos) / 1.0E9 > LIFE);
      if (!corpses.isEmpty()) {
         Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
         float shaderTime = (float)(currentTimeNanos / 1.0E9 % 3600.0);

         for (CorpseFx.Corpse corpse : corpses) {
            float ageSeconds = (float)((currentTimeNanos - corpse.createdAtNanos) / 1.0E9);
            place(corpse);
            WorldFx.begin();
            emit(corpse, ageSeconds, cameraPosition);
            if (!WorldFx.isEmpty()) {
               WorldFx.flushTextured("corpse", renderDepth, corpse.slot.tex, shader -> {
                  shader.setUniform1i("uTex", 0);
                  shader.setUniform3f("uColor1", color1[0], color1[1], color1[2]);
                  shader.setUniform3f("uColor2", color2[0], color2[1], color2[2]);
                  shader.setUniform1f("uTime", shaderTime);
               });
            }
         }
      }
   }

   private static void emit(CorpseFx.Corpse corpse, float ageSeconds, Vec3 cameraPosition) {
      double[] horizontalAxis = corpse.horizontalAxis;
      double[] verticalAxis = corpse.verticalAxis;
      double[] surfaceNormal = norm(cross(horizontalAxis, verticalAxis));
      double cutElapsed = Math.max(0.0F, ageSeconds - CUT_DELAY_SECONDS);
      float fadeAlpha = (float)(1.0 - smooth(1.75, LIFE, ageSeconds));
      float styleAlpha = corpse.style == 2 ? (float)smooth(0.75, 1.6, ageSeconds) : (float)smooth(1.0, 1.95, ageSeconds);
      if (corpse.style == 2) {
         int triangleIndex = 0;
         for (int row = 0; row < 5; row++) {
            for (int column = 0; column < 3; column++) {
               for (int triangleHalf = 0; triangleHalf < 2; triangleHalf++, triangleIndex++) {
                  double uStart = (double)column / 3;
                  double uEnd = (double)(column + 1) / 3;
                  double vStart = (double)row / 5;
                  double vEnd = (double)(row + 1) / 5;
                  double[][] triangleCoordinates;
                  if (((column + row + triangleHalf) & 1) == 0) {
                     triangleCoordinates = triangleHalf == 0
                        ? new double[][]{{uStart, vStart}, {uEnd, vStart}, {uEnd, vEnd}}
                        : new double[][]{{uStart, vStart}, {uEnd, vEnd}, {uStart, vEnd}};
                  } else {
                     triangleCoordinates = triangleHalf == 0
                        ? new double[][]{{uStart, vStart}, {uEnd, vStart}, {uStart, vEnd}}
                        : new double[][]{{uEnd, vStart}, {uEnd, vEnd}, {uStart, vEnd}};
                  }

                  double centerU = (triangleCoordinates[0][0] + triangleCoordinates[1][0] + triangleCoordinates[2][0]) / 3.0;
                  double centerV = (triangleCoordinates[0][1] + triangleCoordinates[1][1] + triangleCoordinates[2][1]) / 3.0;
                  double outwardSeed = hash(triangleIndex * 1.7 + corpse.seed * 13.0F);
                  double normalSeed = hash(triangleIndex * 3.1 + corpse.seed * 7.0F);
                  double rotationSeed = hash(triangleIndex * 5.3 + 2.0);
                  double fragmentAge = Math.max(0.0, ageSeconds - 0.25);
                  double[] radialDirection = norm(
                     add(mul(horizontalAxis, centerU - 0.5), mul(verticalAxis, centerV - 0.5))
                  );
                  double outwardSpeed = 1.3 + 1.6 * outwardSeed;
                  double displacement = (1.0 - Math.exp(-2.2 * fragmentAge)) / 2.2;
                  double[] translation = add(
                     add(
                        mul(radialDirection, outwardSpeed * displacement),
                        mul(surfaceNormal, (normalSeed - 0.5) * 1.6 * displacement)
                     ),
                     new double[]{0.0, -3.5 * fragmentAge * fragmentAge, 0.0}
                  );
                  double rotationAngle = (rotationSeed - 0.5) * 9.0 * fragmentAge;
                  double fragmentScale = 1.0 - 0.35 * smooth(0.6, 1.6, ageSeconds);
                  emitPolygon(
                     corpse,
                     triangleCoordinates,
                     translation,
                     rotationAngle,
                     fragmentScale,
                     surfaceNormal,
                     cameraPosition,
                     fadeAlpha,
                     styleAlpha,
                     null,
                     0.0,
                     true
                  );
               }
            }
         }

         if (ageSeconds > 0.15 && ageSeconds < 0.6) {
            float crossFade = (float)(1.0 - smooth(0.25, 0.6, ageSeconds)) * (float)smooth(0.15, 0.25, ageSeconds);
            emitStreak(corpse, new double[]{0.15, 0.2}, new double[]{0.85, 0.8}, 0.05, crossFade, cameraPosition);
            emitStreak(corpse, new double[]{0.85, 0.2}, new double[]{0.15, 0.8}, 0.05, crossFade, cameraPosition);
         }
      } else {
         double orientationAngle = corpse.style == 0 ? 0.55 + (corpse.seed - 0.5) * 0.4 : 0.0;
         double[] orientation = new double[]{Math.cos(orientationAngle), Math.sin(orientationAngle)};
         double[] perpendicular = new double[]{-orientation[1], orientation[0]};
         double[] cutCenter = new double[]{0.5, corpse.style == 0 ? 0.5 : 0.52};
         double[][] unitSquare = new double[][]{{0.0, 0.0}, {1.0, 0.0}, {1.0, 1.0}, {0.0, 1.0}};
         double cutProgress = smooth(0.0, 0.55, cutElapsed);
         boolean cutIsActive = ageSeconds >= 0.32F;

         for (byte side = -1; side <= 1; side += 2) {
            double[][] clippedPolygon = clip(unitSquare, perpendicular, cutCenter, side);
            if (clippedPolygon.length >= 3) {
               double[] translation;
               double rotationAngle;
               if (corpse.style == 0) {
                  translation = add(
                     mul(horizontalAxis, perpendicular[0] * side * 0.16 * cutProgress + orientation[0] * side * 0.1 * cutProgress),
                     mul(verticalAxis, perpendicular[1] * side * 0.16 * cutProgress + orientation[1] * side * 0.1 * cutProgress)
                  );
                  rotationAngle = side * 0.55 * cutProgress;
               } else {
                  double liftedPosition = side > 0 ? 0.45 * cutProgress : 0.0;
                  translation = add(
                     mul(horizontalAxis, liftedPosition),
                     mul(verticalAxis, side > 0 ? 0.02 * cutProgress : -0.03 * cutProgress)
                  );
                  rotationAngle = side > 0 ? -0.9 * cutProgress : 0.0;
               }

               double fallingDistance = side <= 0 && corpse.style != 0
                  ? 1.0 * cutElapsed * cutElapsed
                  : 3.25 * cutElapsed * cutElapsed;
               double[] fallTranslation = add(translation, new double[]{0.0, -fallingDistance, 0.0});
               double lowestVertexY = Double.MAX_VALUE;
               for (double[] uv : clippedPolygon) {
                  double[] worldPosition = toWorld(corpse, uv);
                  lowestVertexY = Math.min(lowestVertexY, worldPosition[1]);
               }

               if (lowestVertexY + fallTranslation[1] < corpse.groundHeight) {
                  fallTranslation[1] = corpse.groundHeight - lowestVertexY;
               }

               emitPolygon(
                  corpse,
                  clippedPolygon,
                  fallTranslation,
                  rotationAngle,
                  1.0,
                  surfaceNormal,
                  cameraPosition,
                  fadeAlpha,
                  styleAlpha,
                  cutIsActive ? perpendicular : null,
                  dot2(perpendicular, cutCenter),
                  false
               );
            }
         }

         if (cutIsActive && cutElapsed < 0.7) {
            for (int particleIndex = 0; particleIndex < 22; particleIndex++) {
               double lateralSeed = hash(particleIndex * 2.3 + corpse.seed * 17.0F);
               double velocitySeed = hash(particleIndex * 4.7 + corpse.seed * 5.0F);
               double delaySeed = hash(particleIndex * 7.9 + 1.0);
               double particleAge = cutElapsed - delaySeed * 0.08;
               if (!(particleAge <= 0.0)) {
                  double lateralOffset = (lateralSeed - 0.5) * 1.1;
                  double directionSign = velocitySeed < 0.5 ? -1.0 : 1.0;
                  double velocityScale = 0.6 + 0.9 * velocitySeed;
                  double velocityU = perpendicular[0] * directionSign * velocityScale + orientation[0] * (delaySeed - 0.5) * 0.8;
                  double velocityV = perpendicular[1] * directionSign * velocityScale + orientation[1] * (delaySeed - 0.5) * 0.8;
                  double particleU = cutCenter[0] + orientation[0] * lateralOffset + velocityU * particleAge;
                  double particleV = cutCenter[1] + orientation[1] * lateralOffset + velocityV * particleAge - 1.6 * particleAge * particleAge;
                  double streakStartU = particleU - velocityU * 0.045;
                  double streakStartV = particleV - (velocityV - 3.2 * particleAge) * 0.045;
                  float emberAlpha = (float)(1.0 - smooth(0.15, 0.7, cutElapsed)) * fadeAlpha;
                  emitStreak(
                     corpse,
                     new double[]{streakStartU, streakStartV},
                     new double[]{particleU, particleV},
                     0.012,
                     emberAlpha,
                     cameraPosition
                  );
               }
            }
         }

         if (ageSeconds > 0.19999999284744263 && ageSeconds < 0.6199999928474427) {
            float cutStreakAlpha = (float)(
               smooth(0.19999999284744263, 0.32F, ageSeconds) * (1.0 - smooth(0.3699999928474426, 0.6199999928474427, ageSeconds))
            );
            double[] streakStart = new double[]{cutCenter[0] - orientation[0] * 0.85, cutCenter[1] - orientation[1] * 0.85};
            double[] streakEnd = new double[]{cutCenter[0] + orientation[0] * 0.85, cutCenter[1] + orientation[1] * 0.85};
            emitStreak(corpse, streakStart, streakEnd, 0.045, cutStreakAlpha, cameraPosition);
         }
      }
   }

   private static void emitPolygon(
      CorpseFx.Corpse corpse,
      double[][] polygonCoordinates,
      double[] translation,
      double rotationAngle,
      double scale,
      double[] surfaceNormal,
      Vec3 cameraPosition,
      float fadeAlpha,
      float styleAlpha,
      double[] cutNormal,
      double cutOffset,
      boolean bypassCut
   ) {
      int vertexCount = polygonCoordinates.length;
      double[][] worldVertices = new double[vertexCount][];
      double[] polygonCenter = new double[]{0.0, 0.0, 0.0};

      for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
         worldVertices[vertexIndex] = toWorld(corpse, polygonCoordinates[vertexIndex]);
         polygonCenter = add(polygonCenter, worldVertices[vertexIndex]);
      }

      polygonCenter = mul(polygonCenter, 1.0 / vertexCount);

      for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
         double[] offsetFromCenter = mul(sub(worldVertices[vertexIndex], polygonCenter), scale);
         worldVertices[vertexIndex] = add(add(polygonCenter, rotateAroundAxis(offsetFromCenter, surfaceNormal, rotationAngle)), translation);
      }

      for (int triangleIndex = 1; triangleIndex < vertexCount - 1; triangleIndex++) {
         emitVertex(
            worldVertices[0], polygonCoordinates[0], cameraPosition, fadeAlpha, styleAlpha, cutNormal, cutOffset, bypassCut
         );
         emitVertex(
            worldVertices[triangleIndex],
            polygonCoordinates[triangleIndex],
            cameraPosition,
            fadeAlpha,
            styleAlpha,
            cutNormal,
            cutOffset,
            bypassCut
         );
         emitVertex(
            worldVertices[triangleIndex + 1],
            polygonCoordinates[triangleIndex + 1],
            cameraPosition,
            fadeAlpha,
            styleAlpha,
            cutNormal,
            cutOffset,
            bypassCut
         );
      }
   }

   private static void emitVertex(
      double[] worldPosition,
      double[] textureCoordinates,
      Vec3 cameraPosition,
      float fadeAlpha,
      float styleAlpha,
      double[] cutNormal,
      double cutOffset,
      boolean bypassCut
   ) {
      float cutDistance = !bypassCut && cutNormal != null ? (float)(dot2(cutNormal, textureCoordinates) - cutOffset) : 99.0F;
      WorldFx.vertex(
         (float)(worldPosition[0] - cameraPosition.x),
         (float)(worldPosition[1] - cameraPosition.y),
         (float)(worldPosition[2] - cameraPosition.z),
         (float)textureCoordinates[0],
         (float)textureCoordinates[1],
         1.0F,
         1.0F,
         1.0F,
         fadeAlpha,
         styleAlpha,
         cutDistance
      );
   }

   private static void emitStreak(
      CorpseFx.Corpse corpse, double[] startCoordinates, double[] endCoordinates, double width, float alpha, Vec3 cameraPosition
   ) {
      double[] worldStart = toWorld(corpse, startCoordinates);
      double[] worldEnd = toWorld(corpse, endCoordinates);
      double[] streakDirection = sub(worldEnd, worldStart);
      double[] surfaceNormal = norm(cross(corpse.horizontalAxis, corpse.verticalAxis));
      double[] widthOffset = mul(norm(cross(streakDirection, surfaceNormal)), width * Math.sqrt(dot(corpse.horizontalAxis, corpse.horizontalAxis)));
      double[] normalOffset = mul(surfaceNormal, -0.03);
      double[][] quadVertices = new double[][]{
         add(sub(worldStart, widthOffset), normalOffset),
         add(sub(worldEnd, widthOffset), normalOffset),
         add(add(worldEnd, widthOffset), normalOffset),
         add(add(worldStart, widthOffset), normalOffset)
      };
      double[][] textureCoordinates = new double[][]{{-1.0, -1.0}, {1.0, -1.0}, {1.0, 1.0}, {-1.0, 1.0}};

      for (int vertexIndex : new int[]{0, 1, 2, 0, 2, 3}) {
         WorldFx.vertex(
            (float)(quadVertices[vertexIndex][0] - cameraPosition.x),
            (float)(quadVertices[vertexIndex][1] - cameraPosition.y),
            (float)(quadVertices[vertexIndex][2] - cameraPosition.z),
            (float)textureCoordinates[vertexIndex][0],
            (float)textureCoordinates[vertexIndex][1],
            1.0F,
            1.0F,
            1.0F,
            alpha,
            0.0F,
            -100.0F
         );
      }
   }

   private static double[] toWorld(CorpseFx.Corpse corpse, double[] textureCoordinates) {
      return add(add(corpse.origin, mul(corpse.horizontalAxis, textureCoordinates[0])), mul(corpse.verticalAxis, textureCoordinates[1]));
   }

   private static double[][] clip(double[][] polygon, double[] normal, double[] center, int side) {
      ArrayList<double[]> clippedVertices = new ArrayList<>();
      double planeOffset = dot2(normal, center);

      for (int vertexIndex = 0; vertexIndex < polygon.length; vertexIndex++) {
         double[] start = polygon[vertexIndex];
         double[] end = polygon[(vertexIndex + 1) % polygon.length];
         double startDistance = side * (dot2(normal, start) - planeOffset);
         double endDistance = side * (dot2(normal, end) - planeOffset);
         if (startDistance >= 0.0) {
            clippedVertices.add(start);
         }

         if (startDistance >= 0.0 != endDistance >= 0.0) {
            double intersectionProgress = startDistance / (startDistance - endDistance);
            clippedVertices.add(
               new double[]{
                  start[0] + (end[0] - start[0]) * intersectionProgress,
                  start[1] + (end[1] - start[1]) * intersectionProgress
               }
            );
         }
      }

      return clippedVertices.toArray(new double[0][]);
   }

   private static double[] rotateAroundAxis(double[] vector, double[] axis, double angle) {
      double cosine = Math.cos(angle);
      double sine = Math.sin(angle);
      double[] axisCrossVector = cross(axis, vector);
      double axisDotVector = dot(axis, vector);
      return new double[]{
         vector[0] * cosine + axisCrossVector[0] * sine + axis[0] * axisDotVector * (1.0 - cosine),
         vector[1] * cosine + axisCrossVector[1] * sine + axis[1] * axisDotVector * (1.0 - cosine),
         vector[2] * cosine + axisCrossVector[2] * sine + axis[2] * axisDotVector * (1.0 - cosine)
      };
   }

   private static double smooth(double start, double end, double value) {
      double progress = Math.max(0.0, Math.min(1.0, (value - start) / (end - start)));
      return progress * progress * (3.0 - 2.0 * progress);
   }

   private static double hash(double value) {
      double sineValue = Math.sin(value * 127.1) * 43758.5453;
      return sineValue - Math.floor(sineValue);
   }

   private static double dot2(double[] first, double[] second) {
      return first[0] * second[0] + first[1] * second[1];
   }

   private static double dot(double[] first, double[] second) {
      return first[0] * second[0] + first[1] * second[1] + first[2] * second[2];
   }

   private static double[] add(double[] first, double[] second) {
      return new double[]{first[0] + second[0], first[1] + second[1], first[2] + second[2]};
   }

   private static double[] sub(double[] first, double[] second) {
      return new double[]{first[0] - second[0], first[1] - second[1], first[2] - second[2]};
   }

   private static double[] mul(double[] vector, double scalar) {
      return new double[]{vector[0] * scalar, vector[1] * scalar, vector[2] * scalar};
   }

   private static double[] cross(double[] first, double[] second) {
      return new double[]{
         first[1] * second[2] - first[2] * second[1],
         first[2] * second[0] - first[0] * second[2],
         first[0] * second[1] - first[1] * second[0]
      };
   }

   private static double[] norm(double[] vector) {
      double length = Math.sqrt(dot(vector, vector));
      return length < 1.0E-9 ? new double[]{0.0, 0.0, 1.0} : mul(vector, 1.0 / length);
   }

   static final class Corpse {
      final CorpseFx.Slot slot;
      final double[] origin;
      final double[] horizontalAxis;
      final double[] verticalAxis;
      final double groundHeight;
      final long createdAtNanos;
      final int style;
      final float seed;
      final double[] anchor;
      final double[] anchorRectangle;

      Corpse(
         CorpseFx.Slot slot,
         double[] origin,
         double[] horizontalAxis,
         double[] verticalAxis,
         double groundHeight,
         long createdAtNanos,
         int style,
         float randomSeed,
         double[] anchor,
         double[] anchorRectangle
      ) {
         this.slot = slot;
         this.origin = origin;
         this.horizontalAxis = horizontalAxis;
         this.verticalAxis = verticalAxis;
         this.groundHeight = groundHeight;
         this.createdAtNanos = createdAtNanos;
         this.style = style;
         this.seed = randomSeed;
         this.anchor = anchor;
         this.anchorRectangle = anchorRectangle;
      }
   }

   public static final class Slot {
      int tex;
      int fbo;
      int width;
      int height;
   }
}
