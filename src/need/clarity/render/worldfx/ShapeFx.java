package need.clarity.render.worldfx;

import need.clarity.util.ClarityRenderUtils;
import net.minecraft.world.phys.Vec3;

public final class ShapeFx {
   public static final String[] TARGET = new String[]{
      "Plasma Ring", "Reticle", "Vortex", "Energy Shield", "Marker", "Triangle Slice", "Reaper", "Shatter Lock"
   };
   public static final String[] AURA = new String[]{"Plasma Shield", "Flame Aura", "Galaxy Ring", "Spirit Orbs", "Rising Sparks"};
   private static final float[] RIGHT_AXIS = new float[3];
   private static final float[] UP_AXIS = new float[3];
   private static final float[] FORWARD_AXIS = new float[3];
   private static float alpha = 1.0F;

   private ShapeFx() {
   }

   public static int comboStyle(String styleName) {
      int targetStyleIndex = targetStyle(styleName);
      return targetStyleIndex >= 5 ? targetStyleIndex - 5 : -1;
   }

   public static int targetStyle(String styleName) {
      return indexOf(TARGET, styleName);
   }

   public static int auraStyle(String styleName) {
      return indexOf(AURA, styleName);
   }

   public static void target(
      int style,
      double worldX,
      double worldY,
      double worldZ,
      float targetWidth,
      float targetHeight,
      float[] primaryColor,
      float[] secondaryColor,
      float time,
      float flash,
      float introProgress,
      boolean throughWalls
   ) {
      Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
      WorldFx.axes(RIGHT_AXIS, UP_AXIS, FORWARD_AXIS);
      float relativeX = (float)(worldX - cameraPosition.x);
      float relativeY = (float)(worldY - cameraPosition.y);
      float relativeZ = (float)(worldZ - cameraPosition.z);
      float shapeSize = Math.max(targetHeight, targetWidth);
      WorldFx.begin();
      switch (style) {
         case 0:
            float squareScale = (targetWidth * 0.7F + 0.35F) * 1.25F;
            quad(relativeX, relativeY + 0.02F, relativeZ, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, squareScale, squareScale, -1.25F, -1.25F, 1.25F, 1.25F, primaryColor);
            break;
         case 1:
            float reticleScale = shapeSize * 0.62F * 1.3F * (1.0F + (1.0F - introProgress) * 0.8F);
            quad(relativeX, relativeY + targetHeight * 0.5F, relativeZ, RIGHT_AXIS[0], RIGHT_AXIS[1], RIGHT_AXIS[2], UP_AXIS[0], UP_AXIS[1], UP_AXIS[2], reticleScale, reticleScale, -1.3F, -1.3F, 1.3F, 1.3F, primaryColor);
            break;
         case 2:
            float ringRadius = targetWidth * 0.85F + 0.1F;
            float ringHeight = targetHeight * 1.2F;
            byte segmentCount = 24;

            for (int segmentIndex = 0; segmentIndex < 24; segmentIndex++) {
               double startAngle = (Math.PI * 2) * segmentIndex / 24;
               double endAngle = (Math.PI * 2) * (segmentIndex + 1) / 24;
               float startX = relativeX + (float)Math.cos(startAngle) * ringRadius;
               float startZ = relativeZ + (float)Math.sin(startAngle) * ringRadius;
               float endX = relativeX + (float)Math.cos(endAngle) * ringRadius;
               float endZ = relativeZ + (float)Math.sin(endAngle) * ringRadius;
               float startU = (float)segmentIndex / 24;
               float endU = (float)(segmentIndex + 1) / 24;
               emitVertex(startX, relativeY, startZ, startU, 0.0F, primaryColor);
               emitVertex(endX, relativeY, endZ, endU, 0.0F, primaryColor);
               emitVertex(endX, relativeY + ringHeight, endZ, endU, 1.0F, primaryColor);
               emitVertex(startX, relativeY, startZ, startU, 0.0F, primaryColor);
               emitVertex(endX, relativeY + ringHeight, endZ, endU, 1.0F, primaryColor);
               emitVertex(startX, relativeY + ringHeight, startZ, startU, 1.0F, primaryColor);
            }
            break;
         case 3:
            float shieldScale = shapeSize * 0.62F;
            quad(relativeX, relativeY + targetHeight * 0.5F, relativeZ, RIGHT_AXIS[0], RIGHT_AXIS[1], RIGHT_AXIS[2], UP_AXIS[0], UP_AXIS[1], UP_AXIS[2], shieldScale, shieldScale, -1.0F, -1.0F, 1.0F, 1.0F, primaryColor);
            break;
         case 4:
            float markerScale = 0.364F;
            quad(relativeX, relativeY + targetHeight + 0.55F, relativeZ, RIGHT_AXIS[0], RIGHT_AXIS[1], RIGHT_AXIS[2], UP_AXIS[0], UP_AXIS[1], UP_AXIS[2], markerScale, markerScale, -1.3F, -1.3F, 1.3F, 1.3F, primaryColor);
            break;
         case 5:
         case 6:
            float rightAxisX = RIGHT_AXIS[0];
            float rightAxisZ = RIGHT_AXIS[2];
            float rightAxisLength = (float)Math.sqrt(rightAxisX * rightAxisX + rightAxisZ * rightAxisZ);
            if (rightAxisLength < 1.0E-4F) {
               rightAxisX = 1.0F;
               rightAxisZ = 0.0F;
            } else {
               rightAxisX /= rightAxisLength;
               rightAxisZ /= rightAxisLength;
            }

            float forwardAxisX = FORWARD_AXIS[0];
            float forwardAxisZ = FORWARD_AXIS[2];
            float forwardAxisLength = (float)Math.sqrt(forwardAxisX * forwardAxisX + forwardAxisZ * forwardAxisZ);
            if (forwardAxisLength < 1.0E-4F) {
               forwardAxisX = 0.0F;
               forwardAxisZ = 1.0F;
            } else {
               forwardAxisX /= forwardAxisLength;
               forwardAxisZ /= forwardAxisLength;
            }

            float sliceAngle = 0.6F;
            float sliceCosine = (float)Math.cos(sliceAngle);
            float sliceSine = (float)Math.sin(sliceAngle);
            float sliceScale = (targetWidth * 0.9F + 0.5F) * 1.3F;
            quad(relativeX, relativeY + targetHeight * 0.55F, relativeZ, rightAxisX, 0.0F, rightAxisZ, forwardAxisX * sliceCosine, sliceSine, forwardAxisZ * sliceCosine, sliceScale, sliceScale, -1.3F, -1.3F, 1.3F, 1.3F, primaryColor);
            break;
         case 7:
            float reaperScale = shapeSize * 0.62F * 1.3F;
            quad(relativeX, relativeY + targetHeight * 0.5F, relativeZ, RIGHT_AXIS[0], RIGHT_AXIS[1], RIGHT_AXIS[2], UP_AXIS[0], UP_AXIS[1], UP_AXIS[2], reaperScale, reaperScale, -1.3F, -1.3F, 1.3F, 1.3F, primaryColor);
      }

      WorldFx.flush("target", throughWalls, shader -> {
         shader.setUniform1f("uTime", time);
         shader.setUniform1i("uStyle", style);
         shader.setUniform3f("uColor2", secondaryColor[0], secondaryColor[1], secondaryColor[2]);
         shader.setUniform1f("uFlash", flash);
         shader.setUniform1f("uIn", introProgress);
      });
   }

   public static void aura(
      int style,
      double worldX,
      double worldY,
      double worldZ,
      float entityHeight,
      float scale,
      float particleScale,
      int particleCount,
      float[] primaryColor,
      float[] secondaryColor,
      float opacity,
      float time,
      boolean throughWalls
   ) {
      if (style != 3 && style != 4) {
         Vec3 cameraPosition = ClarityRenderUtils.getCameraPos();
         WorldFx.axes(RIGHT_AXIS, UP_AXIS, FORWARD_AXIS);
         float relativeX = (float)(worldX - cameraPosition.x);
         float relativeY = (float)(worldY - cameraPosition.y);
         float relativeZ = (float)(worldZ - cameraPosition.z);
         float[] shapeColor = new float[]{primaryColor[0], primaryColor[1], primaryColor[2]};
         alpha = opacity;
         WorldFx.begin();
         switch (style) {
            case 0:
               float shieldScale = 1.05F * scale;
               quad(relativeX, relativeY + entityHeight * 0.5F, relativeZ, RIGHT_AXIS[0], RIGHT_AXIS[1], RIGHT_AXIS[2], UP_AXIS[0], UP_AXIS[1], UP_AXIS[2], shieldScale, shieldScale, -1.0F, -1.0F, 1.0F, 1.0F, shapeColor);
               break;
            case 1:
               float flameAxisX = RIGHT_AXIS[0];
               float flameAxisZ = RIGHT_AXIS[2];
               float flameAxisLength = (float)Math.sqrt(flameAxisX * flameAxisX + flameAxisZ * flameAxisZ);
               if (flameAxisLength < 1.0E-4F) {
                  flameAxisX = 1.0F;
                  flameAxisZ = 0.0F;
                  flameAxisLength = 1.0F;
               }

               flameAxisX /= flameAxisLength;
               flameAxisZ /= flameAxisLength;
               float flameWidth = 1.0F * scale;
               float flameHeight = 1.4F * scale;
               quad(relativeX, relativeY + flameHeight - 0.05F, relativeZ, flameAxisX, 0.0F, flameAxisZ, 0.0F, 1.0F, 0.0F, flameWidth, flameHeight, -1.0F, 0.0F, 1.0F, 1.0F, shapeColor);
               break;
            case 2:
               float galaxyScale = 1.5F * scale * 1.2F;
               quad(relativeX, relativeY + entityHeight * 0.5F, relativeZ, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, galaxyScale, galaxyScale, -1.2F, -1.2F, 1.2F, 1.2F, shapeColor);
         }

         alpha = 1.0F;
         WorldFx.flush("aura", throughWalls, shader -> {
            shader.setUniform1f("uTime", time);
            shader.setUniform1i("uStyle", style);
            shader.setUniform3f("uColor2", secondaryColor[0], secondaryColor[1], secondaryColor[2]);
         });
      } else {
         GpuFx.auraParticles(
            style == 3 ? 0 : 1,
            worldX,
            worldY,
            worldZ,
            entityHeight,
            particleScale * scale,
            style == 3 ? Math.max(1, particleCount) : Math.round(140.0F * scale),
            scale,
            primaryColor,
            secondaryColor,
            opacity,
            time,
            throughWalls
         );
      }
   }

   private static void quad(
      float centerX,
      float centerY,
      float centerZ,
      float axisOneX,
      float axisOneY,
      float axisOneZ,
      float axisTwoX,
      float axisTwoY,
      float axisTwoZ,
      float halfWidth,
      float halfHeight,
      float minU,
      float minV,
      float maxU,
      float maxV,
      float[] color
   ) {
      float centerU = (minU + maxU) * 0.5F;
      float centerV = (minV + maxV) * 0.5F;
      float vertexCenterX = centerX;
      float vertexCenterY = centerY;
      float vertexCenterZ = centerZ;
      float[][] vertices = new float[4][];
      float[][] uvCorners = new float[][]{{minU, minV}, {maxU, minV}, {maxU, maxV}, {minU, maxV}};

      for (int cornerIndex = 0; cornerIndex < 4; cornerIndex++) {
         float normalizedU = (uvCorners[cornerIndex][0] - centerU) / ((maxU - minU) * 0.5F);
         float normalizedV = (uvCorners[cornerIndex][1] - centerV) / ((maxV - minV) * 0.5F);
         vertices[cornerIndex] = new float[]{
            vertexCenterX + axisOneX * halfWidth * normalizedU + axisTwoX * halfHeight * normalizedV,
            vertexCenterY + axisOneY * halfWidth * normalizedU + axisTwoY * halfHeight * normalizedV,
            vertexCenterZ + axisOneZ * halfWidth * normalizedU + axisTwoZ * halfHeight * normalizedV
         };
      }

      emitVertex(vertices[0][0], vertices[0][1], vertices[0][2], minU, minV, color);
      emitVertex(vertices[1][0], vertices[1][1], vertices[1][2], maxU, minV, color);
      emitVertex(vertices[2][0], vertices[2][1], vertices[2][2], maxU, maxV, color);
      emitVertex(vertices[0][0], vertices[0][1], vertices[0][2], minU, minV, color);
      emitVertex(vertices[2][0], vertices[2][1], vertices[2][2], maxU, maxV, color);
      emitVertex(vertices[3][0], vertices[3][1], vertices[3][2], minU, maxV, color);
   }

   private static void emitVertex(float positionX, float positionY, float positionZ, float textureU, float textureV, float[] color) {
      WorldFx.vertex(positionX, positionY, positionZ, textureU, textureV, color[0], color[1], color[2], alpha, 0.0F, 0.0F);
   }

   private static int indexOf(String[] options, String selectedName) {
      if (selectedName != null) {
         for (int optionIndex = 0; optionIndex < options.length; optionIndex++) {
            if (options[optionIndex].equalsIgnoreCase(selectedName)) {
               return optionIndex;
            }
         }
      }

      return -1;
   }

   public static float[] rgb(int rgbColor) {
      return new float[]{(rgbColor >> 16 & 0xFF) / 255.0F, (rgbColor >> 8 & 0xFF) / 255.0F, (rgbColor & 0xFF) / 255.0F};
   }
}
