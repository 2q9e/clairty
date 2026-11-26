package need.clarity.render;

import java.awt.Color;
import need.clarity.modules.visual.CrystalView;
import need.clarity.modules.visual.CrystalPositionSample;
import need.clarity.modules.visual.CrystalRenderState;
import need.clarity.render.worldfx.WorldFx;
import need.clarity.util.ClarityRenderUtils;
import need.clarity.util.ThemeColors;
import net.minecraft.world.phys.Vec3;

public final class CrystalRenderer {
   public static final String CRYSTAL = "crystal";
   public static final String POP = "crystalpop";
   private static final float[] RIGHT_AXIS = new float[3];
   private static final float[] UP_AXIS = new float[3];
   private static final float[] FORWARD_AXIS = new float[3];
   private static final long START = System.nanoTime();

   private CrystalRenderer() {
   }

   public static void draw(CrystalView crystalView, long currentTimeNanos) {
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      WorldFx.axes(RIGHT_AXIS, UP_AXIS, FORWARD_AXIS);
      float elapsedTimeSeconds = (float)((currentTimeNanos - START) / 1.0E9 % 3600.0);
      float[] primaryColor = new float[3];
      float[] secondaryColor = new float[3];
      colours(crystalView, elapsedTimeSeconds, primaryColor, secondaryColor);
      String styleName = crystalView.style();

      byte styleIndex = switch (styleName) {
         case "Plasma Orb" -> 1;
         case "Neon Cage" -> 2;
         case "Void Core" -> 3;
         default -> 0;
      };
      float crystalSize = crystalView.size();
      float popDuration = Math.max(0.1F, crystalView.popDuration());
      if (crystalView.isOverlayStyle()) {
         drawOverlay(crystalView, currentTimeNanos, cameraPosition, elapsedTimeSeconds, primaryColor, secondaryColor, popDuration);
      } else {
         drawShapes(crystalView, currentTimeNanos, cameraPosition, elapsedTimeSeconds, primaryColor, secondaryColor, crystalSize, popDuration, styleIndex);
      }

      drawPops(crystalView, currentTimeNanos, cameraPosition, primaryColor, secondaryColor, crystalSize, popDuration);
   }

   private static void drawOverlay(CrystalView crystalView, long currentTimeNanos, Vec3 cameraPosition, float elapsedTimeSeconds, float[] primaryColor, float[] secondaryColor, float popDuration) {
      int textureId = CrystalModelFx.textureId();
      if (textureId != 0) {
         String styleName = crystalView.style();

         byte styleIndex = switch (styleName) {
            case "Hologram" -> 1;
            case "Galaxy" -> 2;
            case "Glint" -> 3;
            default -> 0;
         };
         float glow = Math.max(0.2F, crystalView.glow());
         WorldFx.begin();

         for (CrystalRenderState renderState : crystalView.crystalsById.values()) {
            if (!renderState.popped) {
               float effectAgeSeconds = (float)(currentTimeNanos - renderState.effectStartNanos) / 1.0E9F;
               float opacity = clamp01(effectAgeSeconds / 0.25F) * glow;
               CrystalModelFx.emit(
                  (float)(renderState.entityX - cameraPosition.x),
                  (float)(renderState.entityY - cameraPosition.y),
                  (float)(renderState.entityZ - cameraPosition.z),
                  renderState.entityAgeTicks,
                  opacity,
                  1.012F,
                  renderState.hueOffset
               );
            }
         }

         for (CrystalPositionSample popSample : crystalView.popSamples) {
            float sampleProgress = clamp01((float)(currentTimeNanos - popSample.capturedAtNanos) / 1.0E9F / popDuration / 0.45F);
            if (!(sampleProgress >= 1.0F)) {
               float pulseExpansion = 1.0F - (1.0F - sampleProgress) * (1.0F - sampleProgress);
               CrystalModelFx.emit(
                  (float)(popSample.entityX - cameraPosition.x),
                  (float)(popSample.entityY - cameraPosition.y),
                  (float)(popSample.entityZ - cameraPosition.z),
                  popSample.entityAgeTicks,
                  (1.0F - sampleProgress) * (1.0F - sampleProgress) * glow,
                  1.012F + 0.45F * pulseExpansion,
                  popSample.hueOffset
               );
            }
         }

         WorldFx.flushTextured("crystalskin", crystalView.throughWalls(), textureId, shader -> {
            shader.setUniform1f("uTime", elapsedTimeSeconds);
            shader.setUniform1i("uStyle", styleIndex);
            shader.setUniform3f("uA", primaryColor[0], primaryColor[1], primaryColor[2]);
            shader.setUniform3f("uB", secondaryColor[0], secondaryColor[1], secondaryColor[2]);
            shader.setUniform3f("uCam", (float)cameraPosition.x, (float)cameraPosition.y, (float)cameraPosition.z);
            shader.setUniform1i("uTex", 0);
         });
      }
   }

   private static void drawShapes(CrystalView crystalView, long currentTimeNanos, Vec3 cameraPosition, float elapsedTimeSeconds, float[] primaryColor, float[] secondaryColor, float crystalSize, float popDuration, int styleIndex) {
      WorldFx.begin();

      for (CrystalRenderState renderState : crystalView.crystalsById.values()) {
         if (!renderState.popped) {
            float effectAgeSeconds = (float)(currentTimeNanos - renderState.effectStartNanos) / 1.0E9F;
            float entranceScale = outBack(effectAgeSeconds / 0.35F);
            float opacity = clamp01(effectAgeSeconds / 0.18F);
            billboard(
               (float)(renderState.visualX - cameraPosition.x),
               (float)(renderState.visualY - cameraPosition.y),
               (float)(renderState.visualZ - cameraPosition.z),
               0.95F * crystalSize * Math.max(entranceScale, 1.0F),
               renderState.rotationRadians,
               0.0F,
               crystalSize * entranceScale,
               opacity,
               renderState.hueOffset
            );
         }
      }

      for (CrystalPositionSample popSample : crystalView.popSamples) {
         float popProgress = clamp01((float)(currentTimeNanos - popSample.capturedAtNanos) / 1.0E9F / popDuration / 0.4F);
         if (!(popProgress >= 1.0F)) {
            float expansionScale = crystalSize * (1.0F + 0.22F * popProgress);
            billboard(
               (float)(popSample.visualX - cameraPosition.x),
               (float)(popSample.visualY - cameraPosition.y),
               (float)(popSample.visualZ - cameraPosition.z),
               0.95F * expansionScale,
               popSample.rotationRadians + popProgress * 2.0F,
               popProgress,
               expansionScale,
               1.0F - popProgress * popProgress,
               popSample.hueOffset
            );
         }
      }

      float glow = crystalView.glow();
      WorldFx.flush("crystal", crystalView.throughWalls(), shader -> {
         shader.setUniform1f("uTime", elapsedTimeSeconds);
         shader.setUniform1i("uStyle", styleIndex);
         shader.setUniform3f("uA", primaryColor[0], primaryColor[1], primaryColor[2]);
         shader.setUniform3f("uB", secondaryColor[0], secondaryColor[1], secondaryColor[2]);
         shader.setUniform1f("uGlow", glow);
      });
   }

   private static void drawPops(CrystalView crystalView, long currentTimeNanos, Vec3 cameraPosition, float[] primaryColor, float[] secondaryColor, float crystalSize, float popDuration) {
      if (!crystalView.popSamples.isEmpty()) {
         WorldFx.begin();
         float popSize = crystalView.popSize();
         boolean drawGroundRing = crystalView.groundRing();

         for (CrystalPositionSample popSample : crystalView.popSamples) {
            float popProgress = clamp01((float)(currentTimeNanos - popSample.capturedAtNanos) / 1.0E9F / popDuration);
            quad(
               (float)(popSample.visualX - cameraPosition.x),
               (float)(popSample.visualY - cameraPosition.y),
               (float)(popSample.visualZ - cameraPosition.z),
               RIGHT_AXIS,
               UP_AXIS,
               3.2F * popSize * crystalSize,
               popProgress,
               popSample.hueOffset
            );
            if (drawGroundRing) {
               float groundHeight = (float)(popSample.entityY - cameraPosition.y) + 0.03F;
               quad(
                  (float)(popSample.entityX - cameraPosition.x),
                  groundHeight,
                  (float)(popSample.entityZ - cameraPosition.z),
                  new float[]{1.0F, 0.0F, 0.0F},
                  new float[]{0.0F, 0.0F, 1.0F},
                  3.5F * popSize * crystalSize,
                  popProgress,
                  1.0F + popSample.hueOffset
               );
            }
         }

         WorldFx.flush("crystalpop", crystalView.throughWalls(), shader -> {
            shader.setUniform3f("uA", primaryColor[0], primaryColor[1], primaryColor[2]);
            shader.setUniform3f("uB", secondaryColor[0], secondaryColor[1], secondaryColor[2]);
            shader.setUniform1f("uIntensity", 1.0F);
         });
      }
   }

   private static void billboard(float x, float y, float z, float billboardRadius, float rotationRadians, float dissolveProgress, float crystalScale, float opacity, float hueSeed) {
      quadRaw(x, y, z, RIGHT_AXIS, UP_AXIS, billboardRadius, rotationRadians, dissolveProgress, crystalScale, opacity, billboardRadius, hueSeed);
   }

   private static void quad(float x, float y, float z, float[] rightAxis, float[] upAxis, float quadSize, float shaderAuxiliaryX, float shaderAuxiliaryY) {
      quadRaw(x, y, z, rightAxis, upAxis, quadSize, 1.0F, 1.0F, 1.0F, 1.0F, shaderAuxiliaryX, shaderAuxiliaryY);
   }

   private static void quadRaw(
      float x, float y, float z, float[] rightAxis, float[] upAxis, float quadSize, float spin, float dissolveProgress, float crystalScale, float opacity, float shaderAuxiliaryX, float shaderAuxiliaryY
   ) {
      corner(x, y, z, rightAxis, upAxis, quadSize, -1.0F, -1.0F, spin, dissolveProgress, crystalScale, opacity, shaderAuxiliaryX, shaderAuxiliaryY);
      corner(x, y, z, rightAxis, upAxis, quadSize, 1.0F, -1.0F, spin, dissolveProgress, crystalScale, opacity, shaderAuxiliaryX, shaderAuxiliaryY);
      corner(x, y, z, rightAxis, upAxis, quadSize, 1.0F, 1.0F, spin, dissolveProgress, crystalScale, opacity, shaderAuxiliaryX, shaderAuxiliaryY);
      corner(x, y, z, rightAxis, upAxis, quadSize, -1.0F, -1.0F, spin, dissolveProgress, crystalScale, opacity, shaderAuxiliaryX, shaderAuxiliaryY);
      corner(x, y, z, rightAxis, upAxis, quadSize, 1.0F, 1.0F, spin, dissolveProgress, crystalScale, opacity, shaderAuxiliaryX, shaderAuxiliaryY);
      corner(x, y, z, rightAxis, upAxis, quadSize, -1.0F, 1.0F, spin, dissolveProgress, crystalScale, opacity, shaderAuxiliaryX, shaderAuxiliaryY);
   }

   private static void corner(
      float x,
      float y,
      float z,
      float[] rightAxis,
      float[] upAxis,
      float quadSize,
      float localX,
      float localY,
      float spin,
      float dissolveProgress,
      float crystalScale,
      float opacity,
      float shaderAuxiliaryX,
      float shaderAuxiliaryY
   ) {
      WorldFx.vertex(
         x + (rightAxis[0] * localX + upAxis[0] * localY) * quadSize,
         y + (rightAxis[1] * localX + upAxis[1] * localY) * quadSize,
         z + (rightAxis[2] * localX + upAxis[2] * localY) * quadSize,
         localX,
         localY,
         spin,
         dissolveProgress,
         crystalScale,
         opacity,
         shaderAuxiliaryX,
         shaderAuxiliaryY
      );
   }

   private static void colours(CrystalView crystalView, float elapsedTimeSeconds, float[] primaryColor, float[] secondaryColor) {
      String colorMode = crystalView.colorMode();
      int primaryRgb;
      int secondaryRgb;
      switch (colorMode) {
         case "Custom":
            primaryRgb = ThemeColors.parseHexRgb(crystalView.primaryColor(), 8037111);
            secondaryRgb = ThemeColors.parseHexRgb(crystalView.secondaryColor(), 4020641);
            break;
         case "Chroma":
            primaryRgb = Color.HSBtoRGB(elapsedTimeSeconds * 0.08F % 1.0F, 0.6F, 1.0F);
            secondaryRgb = Color.HSBtoRGB((elapsedTimeSeconds * 0.08F + 0.33F) % 1.0F, 0.7F, 0.75F);
            break;
         default:
            primaryRgb = ThemeColors.getAccentRgb();
            secondaryRgb = ThemeColors.getAccent2Rgb();
      }

      primaryColor[0] = (primaryRgb >> 16 & 0xFF) / 255.0F;
      primaryColor[1] = (primaryRgb >> 8 & 0xFF) / 255.0F;
      primaryColor[2] = (primaryRgb & 0xFF) / 255.0F;
      secondaryColor[0] = (secondaryRgb >> 16 & 0xFF) / 255.0F;
      secondaryColor[1] = (secondaryRgb >> 8 & 0xFF) / 255.0F;
      secondaryColor[2] = (secondaryRgb & 0xFF) / 255.0F;
   }

   private static float clamp01(float value) {
      return value < 0.0F ? 0.0F : (value > 1.0F ? 1.0F : value);
   }

   private static float outBack(float progress) {
      progress = clamp01(progress) - 1.0F;
      float overshootAmount = 1.7F;
      return 1.0F + (overshootAmount + 1.0F) * progress * progress * progress + overshootAmount * progress * progress;
   }
}
