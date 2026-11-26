package need.clarity.render.handshader;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelPart.Visitor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.joml.Vector3fc;

public class HandShaderRenderer {
   public static boolean itemGlowContext = false;
   private static Identifier whiteTextureId = null;
   private static DynamicTexture whiteTexture = null;
   private static Identifier glowRampTextureId = null;
   private static DynamicTexture glowRampTexture = null;

   public static Identifier getWhiteTexture() {
      if (whiteTextureId == null) {
         whiteTextureId = Identifier.fromNamespaceAndPath("clarity", "textures/misc/white.png");

         try {
            NativeImage image = new NativeImage(1, 1, false);
            image.setPixel(0, 0, -1);
            Supplier<String> textureName = () -> "hand_shader_white";
            DynamicTexture texture = new DynamicTexture(textureName, image);
            whiteTexture = texture;
            Minecraft.getInstance().getTextureManager().register(whiteTextureId, whiteTexture);
         } catch (Throwable ignoredFailure) {
         }
      }

      return whiteTextureId;
   }

   public static Identifier getGlowRampTexture() {
      if (glowRampTextureId == null) {
         glowRampTextureId = Identifier.fromNamespaceAndPath("clarity", "textures/misc/glow_ramp.png");

         try {
            NativeImage image = new NativeImage(64, 4, false);

            for (int row = 0; row < 4; row++) {
               for (int column = 0; column < 64; column++) {
                  float rampPosition = (float)column / 63;
                  int intensity = Math.round((float)(Math.exp(rampPosition * rampPosition * 3.5) * (1.0 - rampPosition * rampPosition)) * 255.0F);
                  int clampedIntensity = Math.min(255, intensity);
                  int pixel = Math.max(0, clampedIntensity) << 24 | 16777215;
                  image.setPixel(column, row, pixel);
               }
            }

            Supplier<String> textureName = () -> "hand_shader_glow_ramp";
            DynamicTexture texture = new DynamicTexture(textureName, image);
            glowRampTexture = texture;
            Minecraft.getInstance().getTextureManager().register(glowRampTextureId, glowRampTexture);
         } catch (Throwable ignoredFailure) {
         }
      }

      return glowRampTextureId;
   }

   public static void renderCustomArm(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, Identifier textureId, ModelPart modelPart) {
      int effectiveLight = HandShaderConfig.getEffectiveLight(packedLight);
      Identifier resolvedTexture;
      if (HandShaderConfig.textured) {
         resolvedTexture = textureId;
      } else {
         resolvedTexture = getWhiteTexture();
      }

      RenderType renderType;
      if (HandShaderConfig.fullbright) {
         renderType = RenderTypes.entityTranslucentEmissive(resolvedTexture);
      } else {
         renderType = RenderTypes.entityTranslucent(resolvedTexture);
      }

      int armColor = HandShaderConfig.getArmColor();
      int noOverlay = OverlayTexture.NO_OVERLAY;
      TextureAtlasSprite sprite = null;
      CrumblingOverlay crumblingOverlay = null;
      collector.submitModelPart(modelPart, poseStack, renderType, effectiveLight, noOverlay, sprite, false, false, armColor, crumblingOverlay, 0);
      if (HandShaderConfig.outline) {
         int outlineColor = HandShaderConfig.getEffectiveOutlineColor();
         float outlineWidth = (float)HandShaderConfig.outlineWidth;
         Visitor visitor = (visitedPart, parentPart, cubes, partPose) -> {
            float minX = partPose.minX / 16.0F;
            float maxX = partPose.maxX / 16.0F;
            float minY = partPose.minY / 16.0F;
            float maxY = partPose.maxY / 16.0F;
            float minZ = partPose.minZ / 16.0F;
            float maxZ = partPose.maxZ / 16.0F;
            if (HandShaderConfig.outlineGlow) {
               float glowSpread = (float)HandShaderConfig.glowSpread;
               int red = outlineColor >> 16 & 0xFF;
               int green = outlineColor >> 8 & 0xFF;
               int blue = outlineColor & 0xFF;
               int dimmedAlpha = Math.round((outlineColor >> 24 & 0xFF) * 0.55F);
               int clampedAlpha = Math.min(255, dimmedAlpha);
               int glowColor = Math.max(1, clampedAlpha) << 24 | red << 16 | green << 8 | blue;
               float glowWidth = 0.04F + 0.035F * glowSpread;
               renderSilhouetteGlow(collector, poseStack, minX, minY, minZ, maxX, maxY, maxZ, glowColor, glowWidth);
            }

            collector.submitCustomGeometry(
               poseStack,
               RenderTypes.linesTranslucent(),
               (pose, vertexConsumer) -> drawBoxEdges(vertexConsumer, pose, minX, minY, minZ, maxX, maxY, maxZ, outlineColor, outlineWidth, 7.0E-4F)
            );
            if (HandShaderConfig.antialiasing) {
               int aaRed = outlineColor >> 16 & 0xFF;
               int aaGreen = outlineColor >> 8 & 0xFF;
               int aaBlue = outlineColor & 0xFF;
               int aaAlpha = Math.round((outlineColor >> 24 & 0xFF) * 0.22F);
               int aaColor = Math.max(1, aaAlpha) << 24 | aaRed << 16 | aaGreen << 8 | aaBlue;
               float aaLineWidth = outlineWidth + 0.6F;
               float aaOffset = 7.0E-4F * (aaLineWidth / outlineWidth);
               collector.submitCustomGeometry(
                  poseStack,
                  RenderTypes.linesTranslucent(),
                  (pose, vertexConsumer) -> drawBoxEdges(vertexConsumer, pose, minX, minY, minZ, maxX, maxY, maxZ, aaColor, aaLineWidth, aaOffset)
               );
            }
         };
         modelPart.visit(poseStack, visitor);
      }
   }

   private static void drawBoxEdges(
      VertexConsumer vertexConsumer, Pose pose, float minX, float minY, float minZ, float maxX, float maxY, float maxZ, int color, float lineWidth, float padding
   ) {
      float expandedMinX = minX - padding;
      float expandedMaxX = maxX + padding;
      float expandedMinY = minY - padding;
      float expandedMaxY = maxY + padding;
      float expandedMinZ = minZ - padding;
      float expandedMaxZ = maxZ + padding;
      drawEdge(vertexConsumer, pose, expandedMinX, minY, minZ, expandedMaxX, minY, minZ, color, lineWidth);
      drawEdge(vertexConsumer, pose, maxX, minY, expandedMinZ, maxX, minY, expandedMaxZ, color, lineWidth);
      drawEdge(vertexConsumer, pose, expandedMaxX, minY, maxZ, expandedMinX, minY, maxZ, color, lineWidth);
      drawEdge(vertexConsumer, pose, minX, minY, expandedMaxZ, minX, minY, expandedMinZ, color, lineWidth);
      drawEdge(vertexConsumer, pose, expandedMinX, maxY, minZ, expandedMaxX, maxY, minZ, color, lineWidth);
      drawEdge(vertexConsumer, pose, maxX, maxY, expandedMinZ, maxX, maxY, expandedMaxZ, color, lineWidth);
      drawEdge(vertexConsumer, pose, expandedMaxX, maxY, maxZ, expandedMinX, maxY, maxZ, color, lineWidth);
      drawEdge(vertexConsumer, pose, minX, maxY, expandedMaxZ, minX, maxY, expandedMinZ, color, lineWidth);
      drawEdge(vertexConsumer, pose, minX, expandedMinY, minZ, minX, expandedMaxY, minZ, color, lineWidth);
      drawEdge(vertexConsumer, pose, maxX, expandedMinY, minZ, maxX, expandedMaxY, minZ, color, lineWidth);
      drawEdge(vertexConsumer, pose, maxX, expandedMinY, maxZ, maxX, expandedMaxY, maxZ, color, lineWidth);
      drawEdge(vertexConsumer, pose, minX, expandedMinY, maxZ, minX, expandedMaxY, maxZ, color, lineWidth);
   }

   private static void drawEdge(VertexConsumer vertexConsumer, Pose pose, float startX, float startY, float startZ, float endX, float endY, float endZ, int color, float lineWidth) {
      float normalX = endX - startX;
      float normalY = endY - startY;
      float normalZ = endZ - startZ;
      float edgeLength = (float)Math.sqrt(normalX * normalX + normalY * normalY + normalZ * normalZ);
      if (edgeLength > 1.0E-5F) {
         normalX /= edgeLength;
         normalY /= edgeLength;
         normalZ /= edgeLength;
      }

      vertexConsumer.addVertex(pose, startX, startY, startZ).setColor(color).setNormal(pose, normalX, normalY, normalZ).setLineWidth(lineWidth);
      vertexConsumer.addVertex(pose, endX, endY, endZ).setColor(color).setNormal(pose, normalX, normalY, normalZ).setLineWidth(lineWidth);
   }

   private static void renderSilhouetteGlow(
      SubmitNodeCollector collector,
      PoseStack poseStack,
      float minX,
      float minY,
      float minZ,
      float maxX,
      float maxY,
      float maxZ,
      int color,
      float glowWidth
   ) {
      collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucentEmissive(getWhiteTexture()), (pose, vertexConsumer) -> {
         float[][] corners = {
            {minX, minY, minZ},
            {maxX, minY, minZ},
            {maxX, maxY, minZ},
            {minX, maxY, minZ},
            {minX, minY, maxZ},
            {maxX, minY, maxZ},
            {maxX, maxY, maxZ},
            {minX, maxY, maxZ}
         };
         float diagonal = 0.70710677F;
         // Each edge stores its start and end corner indices, followed by its outward normal.
         float[][] edgeDefinitions = {
            {7.0F, 6.0F, 0.0F, diagonal, diagonal},
            {6.0F, 2.0F, diagonal, diagonal, 0.0F},
            {2.0F, 3.0F, 0.0F, diagonal, diagonal},
            {3.0F, 7.0F, diagonal, diagonal, 0.0F},
            {4.0F, 5.0F, 0.0F, diagonal, diagonal},
            {5.0F, 1.0F, diagonal, diagonal, 0.0F},
            {1.0F, 0.0F, 0.0F, diagonal, diagonal},
            {0.0F, 4.0F, diagonal, diagonal, 0.0F},
            {4.0F, 7.0F, diagonal, 0.0F, diagonal},
            {5.0F, 6.0F, diagonal, 0.0F, diagonal},
            {1.0F, 2.0F, diagonal, 0.0F, diagonal},
            {0.0F, 3.0F, diagonal, 0.0F, diagonal}
         };
         float tangentPadding = glowWidth * diagonal;

         for (float[] edge : edgeDefinitions) {
            int startCornerIndex = (int)edge[0];
            int endCornerIndex = (int)edge[1];
            float outwardNormalX = edge[2];
            float outwardNormalY = edge[3];
            float outwardNormalZ = edge[4];
            float normalOffsetX = outwardNormalX * glowWidth;
            float normalOffsetY = outwardNormalY * glowWidth;
            float normalOffsetZ = outwardNormalZ * glowWidth;
            float[] start = corners[startCornerIndex];
            float[] end = corners[endCornerIndex];
            float edgeX = end[0] - start[0];
            float edgeY = end[1] - start[1];
            float edgeZ = end[2] - start[2];
            float edgeLength = (float)Math.sqrt(edgeX * edgeX + edgeY * edgeY + edgeZ * edgeZ);
            float tangentX = edgeLength > 1.0E-4F ? edgeX / edgeLength : 0.0F;
            float tangentY = edgeLength > 1.0E-4F ? edgeY / edgeLength : 0.0F;
            float tangentZ = edgeLength > 1.0E-4F ? edgeZ / edgeLength : 0.0F;
            float outerStartX = start[0] + normalOffsetX - tangentX * tangentPadding;
            float outerStartY = start[1] + normalOffsetY - tangentY * tangentPadding;
            float outerStartZ = start[2] + normalOffsetZ - tangentZ * tangentPadding;
            float outerEndX = end[0] + normalOffsetX + tangentX * tangentPadding;
            float outerEndY = end[1] + normalOffsetY + tangentY * tangentPadding;
            float outerEndZ = end[2] + normalOffsetZ + tangentZ * tangentPadding;
            emitGlowQuad(
               vertexConsumer,
               pose,
               start[0],
               start[1],
               start[2],
               end[0],
               end[1],
               end[2],
               outerEndX,
               outerEndY,
               outerEndZ,
               outerStartX,
               outerStartY,
               outerStartZ,
               outwardNormalX,
               outwardNormalY,
               outwardNormalZ,
               color
            );
         }
      });
   }

   private static void emitGlowQuad(
      VertexConsumer vertexConsumer,
      Pose pose,
      float innerStartX,
      float innerStartY,
      float innerStartZ,
      float innerEndX,
      float innerEndY,
      float innerEndZ,
      float outerEndX,
      float outerEndY,
      float outerEndZ,
      float outerStartX,
      float outerStartY,
      float outerStartZ,
      float normalX,
      float normalY,
      float normalZ,
      int color
   ) {
      int transparentColor = color & 16777215;
      vertexConsumer.addVertex(pose, innerStartX, innerStartY, innerStartZ)
         .setColor(color)
         .setUv(0.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(pose, normalX, normalY, normalZ);
      vertexConsumer.addVertex(pose, innerEndX, innerEndY, innerEndZ)
         .setColor(color)
         .setUv(0.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(pose, normalX, normalY, normalZ);
      vertexConsumer.addVertex(pose, outerEndX, outerEndY, outerEndZ)
         .setColor(transparentColor)
         .setUv(1.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(pose, normalX, normalY, normalZ);
      vertexConsumer.addVertex(pose, outerStartX, outerStartY, outerStartZ)
         .setColor(transparentColor)
         .setUv(1.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(pose, normalX, normalY, normalZ);
      vertexConsumer.addVertex(pose, outerStartX, outerStartY, outerStartZ)
         .setColor(transparentColor)
         .setUv(1.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(pose, normalX, normalY, normalZ);
      vertexConsumer.addVertex(pose, outerEndX, outerEndY, outerEndZ)
         .setColor(transparentColor)
         .setUv(1.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(pose, normalX, normalY, normalZ);
      vertexConsumer.addVertex(pose, innerEndX, innerEndY, innerEndZ)
         .setColor(color)
         .setUv(0.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(pose, normalX, normalY, normalZ);
      vertexConsumer.addVertex(pose, innerStartX, innerStartY, innerStartZ)
         .setColor(color)
         .setUv(0.0F, 0.5F)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(15728880)
         .setNormal(pose, normalX, normalY, normalZ);
   }

   public static void renderItemGlowBox(
      PoseStack poseStack, SubmitNodeCollector collector, double minX, double minY, double minZ, double maxX, double maxY, double maxZ
   ) {
      if (HandShaderConfig.outline) {
         int outlineColor = HandShaderConfig.getEffectiveOutlineColor();
         float outlineWidth = (float)HandShaderConfig.outlineWidth;
         float minXFloat = (float)minX;
         float minYFloat = (float)minY;
         float minZFloat = (float)minZ;
         float maxXFloat = (float)maxX;
         float maxYFloat = (float)maxY;
         float maxZFloat = (float)maxZ;
         if (HandShaderConfig.outlineGlow) {
            float glowSpread = (float)HandShaderConfig.glowSpread;
            int red = outlineColor >> 16 & 0xFF;
            int green = outlineColor >> 8 & 0xFF;
            int blue = outlineColor & 0xFF;
            int dimmedAlpha = Math.round((outlineColor >> 24 & 0xFF) * 0.55F);
            int clampedAlpha = Math.min(255, dimmedAlpha);
            int glowColor = Math.max(1, clampedAlpha) << 24 | red << 16 | green << 8 | blue;
            float glowWidth = 0.04F + 0.035F * glowSpread;
            renderSilhouetteGlow(collector, poseStack, minXFloat, minYFloat, minZFloat, maxXFloat, maxYFloat, maxZFloat, glowColor, glowWidth);
         }

         collector.submitCustomGeometry(
            poseStack, RenderTypes.linesTranslucent(), (pose, vertexConsumer) -> drawBoxEdges(vertexConsumer, pose, minXFloat, minYFloat, minZFloat, maxXFloat, maxYFloat, maxZFloat, outlineColor, outlineWidth, 7.0E-4F)
         );
      }
   }

   public static void renderItemGlowQuads(PoseStack poseStack, SubmitNodeCollector collector, List<BakedQuad> quads) {
      if (HandShaderConfig.outline && quads != null && !quads.isEmpty()) {
         int outlineColor = HandShaderConfig.getEffectiveOutlineColor();
         float outlineWidth = (float)HandShaderConfig.outlineWidth;
         double minX = Double.MAX_VALUE;
         double minY = Double.MAX_VALUE;
         double minZ = Double.MAX_VALUE;
         double maxX = -Double.MAX_VALUE;
         double maxY = -Double.MAX_VALUE;
         double maxZ = -Double.MAX_VALUE;

         for (BakedQuad quad : quads) {
            for (byte vertexIndex = 0; vertexIndex < 4; vertexIndex += 1) {
               Vector3fc position = quad.position(vertexIndex);
               if (position != null) {
                  if (position.x() < minX) {
                     minX = position.x();
                  }

                  if (position.y() < minY) {
                     minY = position.y();
                  }

                  if (position.z() < minZ) {
                     minZ = position.z();
                  }

                  if (position.x() > maxX) {
                     maxX = position.x();
                  }

                  if (position.y() > maxY) {
                     maxY = position.y();
                  }

                  if (position.z() > maxZ) {
                     maxZ = position.z();
                  }
               }
            }
         }

         float boundsSize = (float)Math.max(maxX - minX, Math.max(maxY - minY, maxZ - minZ));
         if (!(boundsSize > 0.0F)) {
            boundsSize = 1.0F;
         }

         collector.submitCustomGeometry(poseStack, RenderTypes.linesTranslucent(), (pose, vertexConsumer) -> {
            for (BakedQuad quad : quads) {
               Vector3fc position0 = quad.position0();
               Vector3fc position1 = quad.position1();
               Vector3fc position2 = quad.position2();
               Vector3fc position3 = quad.position3();
               drawEdge(vertexConsumer, pose, position0.x(), position0.y(), position0.z(), position1.x(), position1.y(), position1.z(), outlineColor, outlineWidth);
               drawEdge(vertexConsumer, pose, position1.x(), position1.y(), position1.z(), position2.x(), position2.y(), position2.z(), outlineColor, outlineWidth);
               drawEdge(vertexConsumer, pose, position2.x(), position2.y(), position2.z(), position3.x(), position3.y(), position3.z(), outlineColor, outlineWidth);
               drawEdge(vertexConsumer, pose, position3.x(), position3.y(), position3.z(), position0.x(), position0.y(), position0.z(), outlineColor, outlineWidth);
            }
         });
         if (HandShaderConfig.outlineGlow) {
            float glowSpread = (float)HandShaderConfig.glowSpread;
            int red = outlineColor >> 16 & 0xFF;
            int green = outlineColor >> 8 & 0xFF;
            int blue = outlineColor & 0xFF;
            int dimmedAlpha = Math.round((outlineColor >> 24 & 0xFF) * 0.55F);
            int clampedAlpha = Math.min(255, dimmedAlpha);
            int alphaBits = Math.max(1, clampedAlpha) << 24;
            int redBits = red << 16;
            int glowColor = alphaBits | redBits | green << 8 | blue;
            float baseGlowWidth = 0.045F;
            float spreadScale = 0.04F;
            float glowWidthIncrease = spreadScale * glowSpread;
            float glowWidthFactor = baseGlowWidth + glowWidthIncrease;
            float glowWidth = boundsSize * glowWidthFactor;
            RenderType glowRenderType = RenderTypes.entityTranslucentEmissive(getWhiteTexture());
            CustomGeometryRenderer glowRenderer = (pose, vertexConsumer) -> {
               for (BakedQuad quad : quads) {
                  Direction direction = quad.direction();
                  float normalX = direction.getStepX();
                  float normalY = direction.getStepY();
                  float normalZ = direction.getStepZ();
                  Vector3fc position0 = quad.position0();
                  Vector3fc position1 = quad.position1();
                  Vector3fc position2 = quad.position2();
                  Vector3fc position3 = quad.position3();
                  drawEdgeGlow(vertexConsumer, pose, position0.x(), position0.y(), position0.z(), position1.x(), position1.y(), position1.z(), normalX, normalY, normalZ, glowColor, glowWidth);
                  drawEdgeGlow(vertexConsumer, pose, position1.x(), position1.y(), position1.z(), position2.x(), position2.y(), position2.z(), normalX, normalY, normalZ, glowColor, glowWidth);
                  drawEdgeGlow(vertexConsumer, pose, position2.x(), position2.y(), position2.z(), position3.x(), position3.y(), position3.z(), normalX, normalY, normalZ, glowColor, glowWidth);
                  drawEdgeGlow(vertexConsumer, pose, position3.x(), position3.y(), position3.z(), position0.x(), position0.y(), position0.z(), normalX, normalY, normalZ, glowColor, glowWidth);
               }
            };
            collector.submitCustomGeometry(poseStack, glowRenderType, glowRenderer);
         }
      }
   }

   private static void drawEdgeGlow(
      VertexConsumer vertexConsumer,
      Pose pose,
      float startX,
      float startY,
      float startZ,
      float endX,
      float endY,
      float endZ,
      float outwardX,
      float outwardY,
      float outwardZ,
      int color,
      float glowWidth
   ) {
      float edgeX = endX - startX;
      float edgeY = endY - startY;
      float edgeZ = endZ - startZ;
      float edgeLength = (float)Math.sqrt(edgeX * edgeX + edgeY * edgeY + edgeZ * edgeZ);
      float tangentX = 0.0F;
      float tangentY = 0.0F;
      float tangentZ = 0.0F;
      if (edgeLength > 1.0E-5F) {
         tangentX = edgeX / edgeLength;
         tangentY = edgeY / edgeLength;
         tangentZ = edgeZ / edgeLength;
      }

      float outerOffset = glowWidth * 0.70710677F;
      float normalOffsetX = outwardX * glowWidth;
      float normalOffsetY = outwardY * glowWidth;
      float normalOffsetZ = outwardZ * glowWidth;
      float tangentOffsetX = tangentX * outerOffset;
      float tangentOffsetY = tangentY * outerOffset;
      float tangentOffsetZ = tangentZ * outerOffset;
      emitGlowQuad(
         vertexConsumer,
         pose,
         startX,
         startY,
         startZ,
         endX,
         endY,
         endZ,
         endX + normalOffsetX + tangentOffsetX,
         endY + normalOffsetY + tangentOffsetY,
         endZ + normalOffsetZ + tangentOffsetZ,
         startX + normalOffsetX - tangentOffsetX,
         startY + normalOffsetY - tangentOffsetY,
         startZ + normalOffsetZ - tangentOffsetZ,
         outwardX,
         outwardY,
         outwardZ,
         color
      );
   }
}
