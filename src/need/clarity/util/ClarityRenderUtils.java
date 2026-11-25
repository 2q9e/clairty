package need.clarity.util;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.List;
import need.clarity.api.Modules;
import need.clarity.api.RenderApi;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class ClarityRenderUtils {
   private static final Snippet FOGLESS_LINES_SNIPPET;
   public static final RenderPipeline ESP_FILLED_PIPE;
   public static final RenderPipeline ESP_LINES_PIPE;
   public static final RenderType ESP_QUADS;
   public static final RenderType ESP_OUTLINE;
   private static final DepthTestFunction ESP_OCCLUDED_DEPTH;
   public static final RenderPipeline ESP_FILLED_OCCLUDED_PIPE;
   public static final RenderPipeline ESP_LINES_OCCLUDED_PIPE;
   public static final RenderType ESP_QUADS_OCCLUDED;
   public static final RenderType ESP_OUTLINE_OCCLUDED;
   public static final int WING_OCCLUDED = 0;
   public static final int WING_THROUGH_WALLS = 1;
   public static final int WING_CHAMS_LAYERED = 2;
   public static final int COSMETIC_OCCLUDED = 0;
   public static final int COSMETIC_THROUGH_WALLS = 1;
   public static final int COSMETIC_CHAMS_LAYERED = 2;
   private static final RenderPipeline WINGS_OCCLUDED_PIPE;
   private static final RenderPipeline WINGS_WALLS_PIPE;
   static final RenderType WINGS_OCCLUDED;
   static final RenderType WINGS_WALLS;
   private static RenderPipeline wingsChamsPipe;
   private static RenderType wingsChams;
   private static final RenderType ORDERED_OCCLUDED;
   private static final RenderType ORDERED_WALLS;
   private static RenderType orderedChams;
   public static final RenderPipeline CHAMS_UV_PIPE;
   public static final RenderType CHAMS_UV;
   public static final RenderPipeline TRACER_LINES_PIPE;
   public static final RenderType TRACER_LINES;
   private static final double TRACER_MIN_DIST = 2.0;

   private static RenderType makeWingType(String name, RenderPipeline pipeline) {
      return RenderType.create(
         "clarity:" + name,
         RenderSetup.builder(pipeline)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .sortOnUpload()
            .createRenderSetup()
      );
   }

   static RenderPipeline wingChamsPipe() {
      if (wingsChamsPipe == null) {
         DepthTestFunction depthTest = RenderApi.chamsThroughWallsDepthFunction();
         Snippet[] snippets = {RenderPipelines.DEBUG_FILLED_SNIPPET};
         Builder pipelineBuilder = RenderPipeline.builder(snippets)
            .withLocation(Identifier.parse("clarity:pipeline/wings_chams"))
            .withDepthTestFunction(depthTest)
            .withDepthWrite(false)
            .withCull(false);
         wingsChamsPipe = RenderPipelines.register(pipelineBuilder.build());
      }

      return wingsChamsPipe;
   }

   static RenderType wingChamsType() {
      if (wingsChams == null) {
         wingsChams = makeWingType("wings_chams", wingChamsPipe());
      }

      return wingsChams;
   }

   private static RenderType makeOrderedType(String name, RenderPipeline pipeline) {
      return RenderType.create(
         "clarity:" + name,
         RenderSetup.builder(pipeline)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .createRenderSetup()
      );
   }

   static RenderType orderedType(int visibilityMode) {
      if (visibilityMode == WING_THROUGH_WALLS) {
         return ORDERED_WALLS;
      }

      if (visibilityMode == WING_CHAMS_LAYERED) {
         if (orderedChams == null) {
            orderedChams = makeOrderedType("ordered_chams", wingChamsPipe());
         }

         return orderedChams;
      }

      return ORDERED_OCCLUDED;
   }

   public static void drawWingQuad(PoseStack poseStack, Vec3 first, Vec3 second, Vec3 third, Vec3 fourth, int argb, int renderMode) {
      Vec3 cameraOffset = getCameraPos().reverse();
      BufferSource buffers = getVCP();
      RenderType renderType;
      if (renderMode == WING_CHAMS_LAYERED) {
         renderType = wingChamsType();
      } else if (renderMode == WING_THROUGH_WALLS) {
         renderType = WINGS_WALLS;
      } else {
         renderType = WINGS_OCCLUDED;
      }

      VertexConsumer vertices = buffers.getBuffer(renderType);
      Vec3 offsetFirst = first.add(cameraOffset);
      Vec3 offsetSecond = second.add(cameraOffset);
      Vec3 offsetThird = third.add(cameraOffset);
      Vec3 offsetFourth = fourth.add(cameraOffset);
      int animatedArgb = anim(argb);
      drawQuad(poseStack, vertices, offsetFirst, offsetSecond, offsetThird, offsetFourth, animatedArgb);
      buffers.endBatch(renderType);
   }

   public static ClarityRenderUtils$OrderedBatch beginOrdered(PoseStack poseStack, int renderMode) {
      return new ClarityRenderUtils$OrderedBatch(poseStack, renderMode);
   }

   public static ClarityRenderUtils$CosmeticBatch beginCosmetics(PoseStack poseStack, int renderMode) {
      return new ClarityRenderUtils$CosmeticBatch(poseStack, renderMode);
   }

   public static ClarityRenderUtils$CosmeticBatch beginWings(PoseStack poseStack, int renderMode) {
      return beginCosmetics(poseStack, renderMode);
   }

   public static void drawEspMaskUV(PoseStack poseStack, List<ClarityRenderUtils$ESPEntry> entries) {
      if (!entries.isEmpty()) {
         Vec3 cameraOffset = getCameraPos().reverse();
         BufferSource buffers = getVCP();
         VertexConsumer vertices = buffers.getBuffer(CHAMS_UV);
         for (ClarityRenderUtils$ESPEntry entry : entries) {
            AABB cameraRelativeBox = entry.box().move(cameraOffset.x, cameraOffset.y, cameraOffset.z);
            drawUVBox(poseStack, vertices, cameraRelativeBox);
         }

         buffers.endBatch(CHAMS_UV);
      }
   }

   private static void drawUVBox(PoseStack poseStack, VertexConsumer vertices, AABB box) {
      Pose pose = poseStack.last();
      float minX = (float)box.minX;
      float minY = (float)box.minY;
      float minZ = (float)box.minZ;
      float maxX = (float)box.maxX;
      float maxY = (float)box.maxY;
      float maxZ = (float)box.maxZ;
      uvQuad(vertices, pose, minX, minY, minZ, maxX, minY, minZ, maxX, minY, maxZ, minX, minY, maxZ);
      uvQuad(vertices, pose, minX, maxY, minZ, minX, maxY, maxZ, maxX, maxY, maxZ, maxX, maxY, minZ);
      uvQuad(vertices, pose, minX, minY, minZ, minX, maxY, minZ, maxX, maxY, minZ, maxX, minY, minZ);
      uvQuad(vertices, pose, minX, minY, maxZ, maxX, minY, maxZ, maxX, maxY, maxZ, minX, maxY, maxZ);
      uvQuad(vertices, pose, minX, minY, minZ, minX, minY, maxZ, minX, maxY, maxZ, minX, maxY, minZ);
      uvQuad(vertices, pose, maxX, minY, minZ, maxX, maxY, minZ, maxX, maxY, maxZ, maxX, minY, maxZ);
   }

   private static void uvQuad(
      VertexConsumer vertices,
      Pose pose,
      float firstX,
      float firstY,
      float firstZ,
      float secondX,
      float secondY,
      float secondZ,
      float thirdX,
      float thirdY,
      float thirdZ,
      float fourthX,
      float fourthY,
      float fourthZ
   ) {
      vertices.addVertex(pose, firstX, firstY, firstZ).setColor(uv(0, 0));
      vertices.addVertex(pose, secondX, secondY, secondZ).setColor(uv(1, 0));
      vertices.addVertex(pose, thirdX, thirdY, thirdZ).setColor(uv(1, 1));
      vertices.addVertex(pose, fourthX, fourthY, fourthZ).setColor(uv(0, 1));
   }

   private static int uv(int u, int v) {
      int red = (u & 0xFF) << 16;
      return 0xFF000000 | red | (v & 0xFF) << 8;
   }

   public static ClarityRenderUtils$TexBatch beginTextured(PoseStack poseStack, Identifier texture) {
      return beginTextured(poseStack, texture, false);
   }

   public static ClarityRenderUtils$TexBatch beginTextured(PoseStack poseStack, Identifier texture, boolean throughWalls) {
      RenderType renderType = RenderTypes.itemEntityTranslucentCull(texture);
      if (throughWalls) {
         renderType = RenderApi.throughWallsConvert(renderType);
      }

      BufferSource buffers = getVCP();
      Vec3 cameraPosition = getCameraPos();
      return new ClarityRenderUtils$TexBatch(buffers, renderType, poseStack, cameraPosition);
   }

   private ClarityRenderUtils() {
   }

   static int anim(int argb) {
      float animationFactor = Modules.renderAnimationsFactor();
      if (animationFactor >= 0.999F) {
         return argb;
      }

      int alpha = Math.round((argb >>> 24 & 0xFF) * animationFactor);
      if (alpha < 0) {
         alpha = 0;
      } else if (alpha > 255) {
         alpha = 255;
      }

      return alpha << 24 | argb & 16777215;
   }

   public static Vec3 getCameraPos() {
      Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
      return camera == null ? Vec3.ZERO : camera.position();
   }

   static BufferSource getVCP() {
      return Minecraft.getInstance().renderBuffers().bufferSource();
   }

   public static void drawBoxes(PoseStack poseStack, List<AABB> boxes, int fillArgb, int outlineArgb, boolean drawFill, boolean drawOutline) {
      if (!boxes.isEmpty()) {
         Vec3 cameraOffset = getCameraPos().reverse();
         BufferSource buffers = getVCP();
         if (drawFill) {
            VertexConsumer fillVertices = buffers.getBuffer(ESP_QUADS);
            for (AABB box : boxes) {
               drawFilledBox(poseStack, fillVertices, box.move(cameraOffset.x, cameraOffset.y, cameraOffset.z), fillArgb);
            }

            buffers.endBatch(ESP_QUADS);
         }

         if (drawOutline) {
            VertexConsumer outlineVertices = buffers.getBuffer(ESP_OUTLINE);
            for (AABB box : boxes) {
               AABB cameraRelativeBox = box.move(cameraOffset.x, cameraOffset.y, cameraOffset.z);
               drawOutlineBox(poseStack, outlineVertices, cameraRelativeBox, outlineArgb);
            }

            buffers.endBatch(ESP_OUTLINE);
         }
      }
   }

   public static void drawBoxes(PoseStack poseStack, List<AABB> boxes, int fillArgb, int outlineArgb) {
      drawBoxes(poseStack, boxes, fillArgb, outlineArgb, true, true);
   }

   public static void drawEspMask(PoseStack poseStack, List<ClarityRenderUtils$ESPEntry> entries, boolean throughWalls) {
      if (!entries.isEmpty()) {
         Vec3 cameraOffset = getCameraPos().reverse();
         BufferSource buffers = getVCP();
         RenderType renderType = throughWalls ? ESP_QUADS : ESP_QUADS_OCCLUDED;
         VertexConsumer vertices = buffers.getBuffer(renderType);
         for (ClarityRenderUtils$ESPEntry entry : entries) {
            AABB cameraRelativeBox = entry.box().move(cameraOffset.x, cameraOffset.y, cameraOffset.z);
            drawFilledBox(poseStack, vertices, cameraRelativeBox, entry.argb());
         }

         buffers.endBatch(renderType);
      }
   }

   public static void drawEspBoxes(
      PoseStack poseStack,
      List<ClarityRenderUtils$ESPEntry> entries,
      boolean drawFill,
      int fillArgb,
      boolean drawOutline,
      boolean throughWalls,
      boolean cornerStyle,
      float lineWidth
   ) {
      if (!entries.isEmpty()) {
         Vec3 cameraOffset = getCameraPos().reverse();
         BufferSource buffers = getVCP();
         if (drawFill) {
            RenderType fillType = throughWalls ? ESP_QUADS : ESP_QUADS_OCCLUDED;
            VertexConsumer fillVertices = buffers.getBuffer(fillType);
            int animatedFillArgb = anim(fillArgb);
            for (ClarityRenderUtils$ESPEntry entry : entries) {
               AABB cameraRelativeBox = entry.box().move(cameraOffset.x, cameraOffset.y, cameraOffset.z);
               drawFilledBox(poseStack, fillVertices, cameraRelativeBox, animatedFillArgb);
            }

            buffers.endBatch(fillType);
         }

         if (drawOutline) {
            RenderType outlineType = throughWalls ? ESP_OUTLINE : ESP_OUTLINE_OCCLUDED;
            VertexConsumer outlineVertices = buffers.getBuffer(outlineType);
            for (ClarityRenderUtils$ESPEntry entry : entries) {
               AABB cameraRelativeBox = entry.box().move(cameraOffset.x, cameraOffset.y, cameraOffset.z);
               int animatedArgb = anim(entry.argb());
               if (cornerStyle) {
                  drawCornerBox(poseStack, outlineVertices, cameraRelativeBox, animatedArgb, lineWidth);
               } else {
                  drawOutlineBox(poseStack, outlineVertices, cameraRelativeBox, animatedArgb, lineWidth);
               }
            }

            buffers.endBatch(outlineType);
         }
      }
   }

   public static void drawFilledQuad(PoseStack poseStack, Vec3 first, Vec3 second, Vec3 third, Vec3 fourth, int argb, boolean throughWalls) {
      Vec3 cameraOffset = getCameraPos().reverse();
      BufferSource buffers = getVCP();
      RenderType renderType = throughWalls ? ESP_QUADS : ESP_QUADS_OCCLUDED;
      VertexConsumer vertices = buffers.getBuffer(renderType);
      Vec3 offsetFirst = first.add(cameraOffset);
      Vec3 offsetSecond = second.add(cameraOffset);
      Vec3 offsetThird = third.add(cameraOffset);
      Vec3 offsetFourth = fourth.add(cameraOffset);
      int animatedArgb = anim(argb);
      drawQuad(poseStack, vertices, offsetFirst, offsetSecond, offsetThird, offsetFourth, animatedArgb);
      buffers.endBatch(renderType);
   }

   private static void drawQuad(PoseStack poseStack, VertexConsumer vertices, Vec3 first, Vec3 second, Vec3 third, Vec3 fourth, int argb) {
      Pose pose = poseStack.last();
      vertices.addVertex(pose, (float)first.x, (float)first.y, (float)first.z).setColor(argb);
      vertices.addVertex(pose, (float)second.x, (float)second.y, (float)second.z).setColor(argb);
      vertices.addVertex(pose, (float)third.x, (float)third.y, (float)third.z).setColor(argb);
      vertices.addVertex(pose, (float)fourth.x, (float)fourth.y, (float)fourth.z).setColor(argb);
   }

   public static void drawGroundRing(PoseStack poseStack, Vec3 center, double radius, int argb, boolean throughWalls, int segmentCount) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft != null && minecraft.level != null) {
         double tileHalfSize = 0.6;
         for (int segment = 0; segment < segmentCount; segment++) {
            double angle = Math.PI * 2.0 / segmentCount * segment;
            double worldX = center.x + Math.cos(angle) * radius;
            double worldZ = center.z + Math.sin(angle) * radius;
            int blockX = (int)Math.floor(worldX);
            int blockZ = (int)Math.floor(worldZ);
            double surfaceY = minecraft.level.getHeight(Types.MOTION_BLOCKING, blockX, blockZ) + 0.02;
            Vec3 tileCenter = new Vec3(blockX + 0.5, surfaceY, blockZ + 0.5);
            drawFilledQuad(
               poseStack,
               tileCenter.add(-tileHalfSize, 0.0, -tileHalfSize),
               tileCenter.add(tileHalfSize, 0.0, -tileHalfSize),
               tileCenter.add(tileHalfSize, 0.0, tileHalfSize),
               tileCenter.add(-tileHalfSize, 0.0, tileHalfSize),
               argb,
               throughWalls
            );
         }
      }
   }

   public static void drawFlatRing(PoseStack poseStack, Vec3 center, double radius, int argb, double tileHalfSize, int segmentCount) {
      for (int segment = 0; segment < segmentCount; segment++) {
         double angle = Math.PI * 2.0 / segmentCount * segment;
         double centerX = center.x + Math.cos(angle) * radius;
         double centerZ = center.z + Math.sin(angle) * radius;
         Vec3 first = new Vec3(centerX - tileHalfSize, center.y, centerZ - tileHalfSize);
         Vec3 second = new Vec3(centerX + tileHalfSize, center.y, centerZ - tileHalfSize);
         Vec3 third = new Vec3(centerX + tileHalfSize, center.y, centerZ + tileHalfSize);
         Vec3 fourth = new Vec3(centerX - tileHalfSize, center.y, centerZ + tileHalfSize);
         drawFilledQuad(poseStack, first, second, third, fourth, argb, false);
      }
   }

   private static Vec3 clampTracerEnd(Vec3 endpoint) {
      double distance = endpoint.length();
      if (distance < TRACER_MIN_DIST) {
         if (distance < 1.0E-6) {
            return new Vec3(0.0, 0.0, -TRACER_MIN_DIST);
         }

         return endpoint.scale(TRACER_MIN_DIST / distance);
      }

      return endpoint;
   }

   public static void drawTracer(PoseStack poseStack, float partialTick, Vec3 targetPosition, int argb) {
      drawTracer(poseStack, partialTick, targetPosition, argb, 2.0F);
   }

   public static void drawTracer(PoseStack poseStack, float partialTick, Vec3 targetPosition, int argb, float lineWidth) {
      Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
      if (camera != null) {
         Vec3 cameraOffset = getCameraPos().reverse();
         Vec3 cameraRelativeTarget = clampTracerEnd(targetPosition.add(cameraOffset));
         double yawRadians = Math.toRadians(camera.yRot());
         double pitchRadians = Math.toRadians(camera.xRot());
         Vec3 cameraForward = new Vec3(
            Math.sin(-yawRadians) * Math.cos(pitchRadians),
            -Math.sin(pitchRadians),
            Math.cos(-yawRadians) * Math.cos(pitchRadians)
         );
         Vec3 lineStart = cameraForward.scale(10.0);
         BufferSource buffers = getVCP();
         VertexConsumer vertices = buffers.getBuffer(ESP_OUTLINE);
         drawLine(poseStack, vertices, lineStart, cameraRelativeTarget, argb, lineWidth);
         buffers.endBatch(ESP_OUTLINE);
      }
   }

   public static void drawWorldLine(PoseStack poseStack, Vec3 start, Vec3 end, int argb, float lineWidth) {
      drawWorldLine(poseStack, start, end, argb, lineWidth, true);
   }

   public static void drawWorldLine(PoseStack poseStack, Vec3 start, Vec3 end, int argb, float lineWidth, boolean throughWalls) {
      Vec3 cameraOffset = getCameraPos().reverse();
      BufferSource buffers = getVCP();
      RenderType renderType = throughWalls ? ESP_OUTLINE : ESP_OUTLINE_OCCLUDED;
      VertexConsumer vertices = buffers.getBuffer(renderType);
      Vec3 cameraRelativeStart = start.add(cameraOffset);
      Vec3 cameraRelativeEnd = end.add(cameraOffset);
      int animatedArgb = anim(argb);
      drawLine(poseStack, vertices, cameraRelativeStart, cameraRelativeEnd, animatedArgb, lineWidth);
      buffers.endBatch(renderType);
   }

   public static void drawTracers(PoseStack poseStack, float partialTick, List<Vec3> positions, int argb) {
      drawTracers(poseStack, partialTick, positions, argb, 2.0F);
   }

   public static void drawTracers(PoseStack poseStack, float partialTick, List<Vec3> positions, int argb, float lineWidth) {
      if (!positions.isEmpty()) {
         Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
         if (camera != null) {
            Vec3 cameraOffset = getCameraPos().reverse();
            double yawRadians = Math.toRadians(camera.yRot());
            double pitchRadians = Math.toRadians(camera.xRot());
            Vec3 cameraForward = new Vec3(
               Math.sin(-yawRadians) * Math.cos(pitchRadians),
               -Math.sin(pitchRadians),
               Math.cos(-yawRadians) * Math.cos(pitchRadians)
            );
            Vec3 lineStart = cameraForward.scale(10.0);
            BufferSource buffers = getVCP();
            VertexConsumer vertices = buffers.getBuffer(ESP_OUTLINE);
            for (Vec3 position : positions) {
               Vec3 cameraRelativePosition = clampTracerEnd(position.add(cameraOffset));
               int animatedArgb = anim(argb);
               drawLine(poseStack, vertices, lineStart, cameraRelativePosition, animatedArgb, lineWidth);
            }

            buffers.endBatch(ESP_OUTLINE);
         }
      }
   }

   private static void drawFilledBox(PoseStack poseStack, VertexConsumer vertices, AABB box, int argb) {
      Pose pose = poseStack.last();
      float minX = (float)box.minX;
      float minY = (float)box.minY;
      float minZ = (float)box.minZ;
      float maxX = (float)box.maxX;
      float maxY = (float)box.maxY;
      float maxZ = (float)box.maxZ;
      vertices.addVertex(pose, minX, minY, minZ).setColor(argb);
      vertices.addVertex(pose, maxX, minY, minZ).setColor(argb);
      vertices.addVertex(pose, maxX, minY, maxZ).setColor(argb);
      vertices.addVertex(pose, minX, minY, maxZ).setColor(argb);
      vertices.addVertex(pose, minX, maxY, minZ).setColor(argb);
      vertices.addVertex(pose, minX, maxY, maxZ).setColor(argb);
      vertices.addVertex(pose, maxX, maxY, maxZ).setColor(argb);
      vertices.addVertex(pose, maxX, maxY, minZ).setColor(argb);
      vertices.addVertex(pose, minX, minY, minZ).setColor(argb);
      vertices.addVertex(pose, minX, maxY, minZ).setColor(argb);
      vertices.addVertex(pose, maxX, maxY, minZ).setColor(argb);
      vertices.addVertex(pose, maxX, minY, minZ).setColor(argb);
      vertices.addVertex(pose, minX, minY, maxZ).setColor(argb);
      vertices.addVertex(pose, maxX, minY, maxZ).setColor(argb);
      vertices.addVertex(pose, maxX, maxY, maxZ).setColor(argb);
      vertices.addVertex(pose, minX, maxY, maxZ).setColor(argb);
      vertices.addVertex(pose, minX, minY, minZ).setColor(argb);
      vertices.addVertex(pose, minX, minY, maxZ).setColor(argb);
      vertices.addVertex(pose, minX, maxY, maxZ).setColor(argb);
      vertices.addVertex(pose, minX, maxY, minZ).setColor(argb);
      vertices.addVertex(pose, maxX, minY, minZ).setColor(argb);
      vertices.addVertex(pose, maxX, maxY, minZ).setColor(argb);
      vertices.addVertex(pose, maxX, maxY, maxZ).setColor(argb);
      vertices.addVertex(pose, maxX, minY, maxZ).setColor(argb);
   }

   private static void drawOutlineBox(PoseStack poseStack, VertexConsumer vertices, AABB box, int argb) {
      drawOutlineBox(poseStack, vertices, box, argb, 2.0F);
   }

   private static void drawOutlineBox(PoseStack poseStack, VertexConsumer vertices, AABB box, int argb, float lineWidth) {
      Pose pose = poseStack.last();
      float minX = (float)box.minX;
      float minY = (float)box.minY;
      float minZ = (float)box.minZ;
      float maxX = (float)box.maxX;
      float maxY = (float)box.maxY;
      float maxZ = (float)box.maxZ;
      line(vertices, pose, minX, minY, minZ, maxX, minY, minZ, 1.0F, 0.0F, 0.0F, argb, lineWidth);
      line(vertices, pose, maxX, minY, minZ, maxX, minY, maxZ, 0.0F, 0.0F, 1.0F, argb, lineWidth);
      line(vertices, pose, maxX, minY, maxZ, minX, minY, maxZ, -1.0F, 0.0F, 0.0F, argb, lineWidth);
      line(vertices, pose, minX, minY, maxZ, minX, minY, minZ, 0.0F, 0.0F, -1.0F, argb, lineWidth);
      line(vertices, pose, minX, maxY, minZ, maxX, maxY, minZ, 1.0F, 0.0F, 0.0F, argb, lineWidth);
      line(vertices, pose, maxX, maxY, minZ, maxX, maxY, maxZ, 0.0F, 0.0F, 1.0F, argb, lineWidth);
      line(vertices, pose, maxX, maxY, maxZ, minX, maxY, maxZ, -1.0F, 0.0F, 0.0F, argb, lineWidth);
      line(vertices, pose, minX, maxY, maxZ, minX, maxY, minZ, 0.0F, 0.0F, -1.0F, argb, lineWidth);
      line(vertices, pose, minX, minY, minZ, minX, maxY, minZ, 0.0F, 1.0F, 0.0F, argb, lineWidth);
      line(vertices, pose, maxX, minY, minZ, maxX, maxY, minZ, 0.0F, 1.0F, 0.0F, argb, lineWidth);
      line(vertices, pose, maxX, minY, maxZ, maxX, maxY, maxZ, 0.0F, 1.0F, 0.0F, argb, lineWidth);
      line(vertices, pose, minX, minY, maxZ, minX, maxY, maxZ, 0.0F, 1.0F, 0.0F, argb, lineWidth);
   }

   private static void drawCornerBox(PoseStack poseStack, VertexConsumer vertices, AABB box, int argb, float lineWidth) {
      Pose pose = poseStack.last();
      float minX = (float)box.minX;
      float minY = (float)box.minY;
      float minZ = (float)box.minZ;
      float maxX = (float)box.maxX;
      float maxY = (float)box.maxY;
      float maxZ = (float)box.maxZ;
      float xSize = maxX - minX;
      float ySize = maxY - minY;
      float zSize = maxZ - minZ;
      float cornerLength = Math.max(0.1F, Math.min(Math.min(xSize, ySize), zSize) * 0.25F);

      for (int xSide = 0; xSide < 2; xSide++) {
         for (int ySide = 0; ySide < 2; ySide++) {
            for (int zSide = 0; zSide < 2; zSide++) {
               float x = xSide == 0 ? minX : maxX;
               float y = ySide == 0 ? minY : maxY;
               float z = zSide == 0 ? minZ : maxZ;
               line(vertices, pose, x, y, z, x + cornerLength, y, z, cornerLength, 0.0F, 0.0F, argb, lineWidth);
               line(vertices, pose, x, y, z, x, y + cornerLength, z, 0.0F, cornerLength, 0.0F, argb, lineWidth);
               line(vertices, pose, x, y, z, x, y, z + cornerLength, 0.0F, 0.0F, cornerLength, argb, lineWidth);
            }
         }
      }
   }

   private static void drawLine(PoseStack poseStack, VertexConsumer vertices, Vec3 start, Vec3 end, int argb) {
      drawLine(poseStack, vertices, start, end, argb, 2.0F);
   }

   private static void drawLine(PoseStack poseStack, VertexConsumer vertices, Vec3 start, Vec3 end, int argb, float lineWidth) {
      Pose pose = poseStack.last();
      float startX = (float)start.x;
      float startY = (float)start.y;
      float startZ = (float)start.z;
      float endX = (float)end.x;
      float endY = (float)end.y;
      float endZ = (float)end.z;
      float deltaX = endX - startX;
      float deltaY = endY - startY;
      float deltaZ = endZ - startZ;
      Vector3f normal = new Vector3f(deltaX, deltaY, deltaZ).normalize();
      vertices.addVertex(pose, startX, startY, startZ).setColor(argb).setNormal(pose, normal.x, normal.y, normal.z).setLineWidth(lineWidth);
      vertices.addVertex(pose, endX, endY, endZ).setColor(argb).setNormal(pose, normal.x, normal.y, normal.z).setLineWidth(lineWidth);
   }

   private static void line(
      VertexConsumer vertices,
      Pose pose,
      float startX,
      float startY,
      float startZ,
      float endX,
      float endY,
      float endZ,
      float normalX,
      float normalY,
      float normalZ,
      int argb
   ) {
      line(vertices, pose, startX, startY, startZ, endX, endY, endZ, normalX, normalY, normalZ, argb, 2.0F);
   }

   private static void line(
      VertexConsumer vertices,
      Pose pose,
      float startX,
      float startY,
      float startZ,
      float endX,
      float endY,
      float endZ,
      float normalX,
      float normalY,
      float normalZ,
      int argb,
      float lineWidth
   ) {
      vertices.addVertex(pose, startX, startY, startZ).setColor(argb).setNormal(pose, normalX, normalY, normalZ).setLineWidth(lineWidth);
      vertices.addVertex(pose, endX, endY, endZ).setColor(argb).setNormal(pose, normalX, normalY, normalZ).setLineWidth(lineWidth);
   }

   static {
      Snippet[] foglessLineSnippets = {RenderPipelines.MATRICES_FOG_SNIPPET, RenderPipelines.GLOBALS_SNIPPET};
      FOGLESS_LINES_SNIPPET = RenderPipeline.builder(foglessLineSnippets)
         .withVertexShader(Identifier.parse("clarity:core/fogless_lines"))
         .withFragmentShader(Identifier.parse("clarity:core/fogless_lines"))
         .withBlend(BlendFunction.TRANSLUCENT)
         .withCull(false)
         .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH, Mode.LINES)
         .buildSnippet();

      Snippet[] filledEspSnippets = {RenderPipelines.DEBUG_FILLED_SNIPPET};
      ESP_FILLED_PIPE = RenderPipelines.register(
         RenderPipeline.builder(filledEspSnippets)
            .withLocation(Identifier.parse("clarity:pipeline/esp_filled"))
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(true)
            .build()
      );

      Snippet[] espLineSnippets = {FOGLESS_LINES_SNIPPET};
      ESP_LINES_PIPE = RenderPipelines.register(
         RenderPipeline.builder(espLineSnippets).withLocation(Identifier.parse("clarity:pipeline/esp_lines")).build()
      );
      ESP_QUADS = RenderType.create(
         "clarity:esp_quads",
         RenderSetup.builder(ESP_FILLED_PIPE)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .sortOnUpload()
            .createRenderSetup()
      );
      ESP_OUTLINE = RenderType.create(
         "clarity:esp_outline",
         RenderSetup.builder(ESP_LINES_PIPE)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .createRenderSetup()
      );

      ESP_OCCLUDED_DEPTH = DepthTestFunction.LEQUAL_DEPTH_TEST;
      Snippet[] filledEspOccludedSnippets = {RenderPipelines.DEBUG_FILLED_SNIPPET};
      ESP_FILLED_OCCLUDED_PIPE = RenderPipelines.register(
         RenderPipeline.builder(filledEspOccludedSnippets)
            .withLocation(Identifier.parse("clarity:pipeline/esp_filled_occluded"))
            .withDepthTestFunction(ESP_OCCLUDED_DEPTH)
            .withDepthWrite(false)
            .withCull(true)
            .build()
      );

      Snippet[] espOccludedLineSnippets = {FOGLESS_LINES_SNIPPET};
      ESP_LINES_OCCLUDED_PIPE = RenderPipelines.register(
         RenderPipeline.builder(espOccludedLineSnippets)
            .withLocation(Identifier.parse("clarity:pipeline/esp_lines_occluded"))
            .withDepthTestFunction(ESP_OCCLUDED_DEPTH)
            .withDepthWrite(false)
            .build()
      );
      ESP_QUADS_OCCLUDED = RenderType.create(
         "clarity:esp_quads_occluded",
         RenderSetup.builder(ESP_FILLED_OCCLUDED_PIPE)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .sortOnUpload()
            .createRenderSetup()
      );
      ESP_OUTLINE_OCCLUDED = RenderType.create(
         "clarity:esp_outline_occluded",
         RenderSetup.builder(ESP_LINES_OCCLUDED_PIPE)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .createRenderSetup()
      );

      Snippet[] occludedWingSnippets = {RenderPipelines.DEBUG_FILLED_SNIPPET};
      WINGS_OCCLUDED_PIPE = RenderPipelines.register(
         RenderPipeline.builder(occludedWingSnippets)
            .withLocation(Identifier.parse("clarity:pipeline/wings_occluded"))
            .withDepthTestFunction(ESP_OCCLUDED_DEPTH)
            .withDepthWrite(false)
            .withCull(false)
            .build()
      );
      Snippet[] throughWallWingSnippets = {RenderPipelines.DEBUG_FILLED_SNIPPET};
      WINGS_WALLS_PIPE = RenderPipelines.register(
         RenderPipeline.builder(throughWallWingSnippets)
            .withLocation(Identifier.parse("clarity:pipeline/wings_walls"))
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
      );
      WINGS_OCCLUDED = makeWingType("wings_occluded", WINGS_OCCLUDED_PIPE);
      WINGS_WALLS = makeWingType("wings_walls", WINGS_WALLS_PIPE);
      ORDERED_OCCLUDED = makeOrderedType("ordered_occluded", WINGS_OCCLUDED_PIPE);
      ORDERED_WALLS = makeOrderedType("ordered_walls", WINGS_WALLS_PIPE);

      Snippet[] chamsUvSnippets = {RenderPipelines.DEBUG_FILLED_SNIPPET};
      CHAMS_UV_PIPE = RenderPipelines.register(
         RenderPipeline.builder(chamsUvSnippets)
            .withLocation(Identifier.parse("clarity:pipeline/chams_uv"))
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .build()
      );
      CHAMS_UV = RenderType.create(
         "clarity:chams_uv",
         RenderSetup.builder(CHAMS_UV_PIPE)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .sortOnUpload()
            .createRenderSetup()
      );

      Snippet[] tracerLineSnippets = {FOGLESS_LINES_SNIPPET};
      TRACER_LINES_PIPE = RenderPipelines.register(
         RenderPipeline.builder(tracerLineSnippets)
            .withLocation(Identifier.parse("clarity:pipeline/tracer_lines"))
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .build()
      );
      TRACER_LINES = RenderType.create(
         "clarity:tracer_lines",
         RenderSetup.builder(TRACER_LINES_PIPE)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .createRenderSetup()
      );
   }
}
