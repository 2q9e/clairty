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
import java.util.Iterator;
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

   private static RenderType makeWingType(String var0, RenderPipeline var1) {
      return RenderType.create(
         "clarity:" + var0,
         RenderSetup.builder(var1)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .sortOnUpload()
            .createRenderSetup()
      );
   }

   static RenderPipeline wingChamsPipe() {
      if (wingsChamsPipe == null) {
         DepthTestFunction depthTest = RenderApi.chamsThroughWallsDepthFunction();
         Snippet[] var7 = new Snippet[1];
         Snippet var2 = RenderPipelines.DEBUG_FILLED_SNIPPET;
         var7[0] = var2;
         Builder var4 = RenderPipeline.builder(var7)
            .withLocation(Identifier.parse("clarity:pipeline/wings_chams"))
            .withDepthTestFunction(depthTest)
            .withDepthWrite(false)
            .withCull(false);

         wingsChamsPipe = RenderPipelines.register(var4.build());
      }

      return wingsChamsPipe;
   }

   static RenderType wingChamsType() {
      if (wingsChams == null) {
         wingsChams = makeWingType("wings_chams", wingChamsPipe());
      }

      return wingsChams;
   }

   private static RenderType makeOrderedType(String var0, RenderPipeline var1) {
      return RenderType.create(
         "clarity:" + var0,
         RenderSetup.builder(var1)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .createRenderSetup()
      );
   }

   static RenderType orderedType(int var0) {
      if (var0 == 1) {
         return ORDERED_WALLS;
      } else if (var0 == 2) {
         if (orderedChams == null) {
            orderedChams = makeOrderedType("ordered_chams", wingChamsPipe());
         }

         return orderedChams;
      } else {
         return ORDERED_OCCLUDED;
      }
   }

   public static void drawWingQuad(PoseStack var0, Vec3 var1, Vec3 var2, Vec3 var3, Vec3 var4, int var5, int var6) {
      Vec3 var14 = getCameraPos().reverse();
      BufferSource var15 = getVCP();
      RenderType var26;
      if (var6 == 2) {
         var26 = wingChamsType();
      } else if (var6 == 1) {
         var26 = WINGS_WALLS;
      } else {
         var26 = WINGS_OCCLUDED;
      }

      VertexConsumer var29 = var15.getBuffer(var26);
      Vec3 var31 = var1.add(var14);
      Vec3 var33 = var2.add(var14);
      Vec3 var35 = var3.add(var14);
      Vec3 var37 = var4.add(var14);
      int var39 = anim(var5);
      drawQuad(var0, var29, var31, var33, var35, var37, var39);
      var15.endBatch(var26);
   }

   public static ClarityRenderUtils$OrderedBatch beginOrdered(PoseStack var0, int var1) {
      return new ClarityRenderUtils$OrderedBatch(var0, var1);
   }

   public static ClarityRenderUtils$CosmeticBatch beginCosmetics(PoseStack var0, int var1) {
      return new ClarityRenderUtils$CosmeticBatch(var0, var1);
   }

   public static ClarityRenderUtils$CosmeticBatch beginWings(PoseStack var0, int var1) {
      return beginCosmetics(var0, var1);
   }

   public static void drawEspMaskUV(PoseStack var0, List<ClarityRenderUtils$ESPEntry> var1) {
      if (!var1.isEmpty()) {
         Vec3 var8 = getCameraPos().reverse();
         BufferSource var9 = getVCP();
         VertexConsumer var10 = var9.getBuffer(CHAMS_UV);
         Iterator var11 = var1.iterator();

         while (var11.hasNext()) {
            AABB var31 = ((ClarityRenderUtils$ESPEntry)var11.next()).box().move(var8.x, var8.y, var8.z);
            drawUVBox(var0, var10, var31);
         }

         var9.endBatch(CHAMS_UV);
      }
   }

   private static void drawUVBox(PoseStack var0, VertexConsumer var1, AABB var2) {
      Pose var17 = var0.last();
      float var18 = (float)var2.minX;
      float var19 = (float)var2.minY;
      float var20 = (float)var2.minZ;
      float var21 = (float)var2.maxX;
      float var22 = (float)var2.maxY;
      float var23 = (float)var2.maxZ;
      uvQuad(var1, var17, var18, var19, var20, var21, var19, var20, var21, var19, var23, var18, var19, var23);
      uvQuad(var1, var17, var18, var22, var20, var18, var22, var23, var21, var22, var23, var21, var22, var20);
      uvQuad(var1, var17, var18, var19, var20, var18, var22, var20, var21, var22, var20, var21, var19, var20);
      uvQuad(var1, var17, var18, var19, var23, var21, var19, var23, var21, var22, var23, var18, var22, var23);
      uvQuad(var1, var17, var18, var19, var20, var18, var19, var23, var18, var22, var23, var18, var22, var20);
      uvQuad(var1, var17, var21, var19, var20, var21, var22, var20, var21, var22, var23, var21, var19, var23);
   }

   private static void uvQuad(
      VertexConsumer var0,
      Pose var1,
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
      float var13
   ) {
      var0.addVertex(var1, var2, var3, var4).setColor(uv(0, 0));
      var0.addVertex(var1, var5, var6, var7).setColor(uv(1, 0));
      var0.addVertex(var1, var8, var9, var10).setColor(uv(1, 1));
      var0.addVertex(var1, var11, var12, var13).setColor(uv(0, 1));
   }

   private static int uv(int var0, int var1) {
      int var8 = (var0 & 0xFF) << 16;
      return 0xFF000000 | var8 | (var1 & 0xFF) << 8;
   }

   public static ClarityRenderUtils$TexBatch beginTextured(PoseStack var0, Identifier var1) {
      return beginTextured(var0, var1, false);
   }

   public static ClarityRenderUtils$TexBatch beginTextured(PoseStack var0, Identifier var1, boolean var2) {
      RenderType var8 = RenderTypes.itemEntityTranslucentCull(var1);
      if (var2) {
         var8 = RenderApi.throughWallsConvert(var8);
      }

      BufferSource var4 = getVCP();
      Vec3 var7 = getCameraPos();
      return new ClarityRenderUtils$TexBatch(var4, var8, var0, var7);
   }

   private ClarityRenderUtils() {
   }

   static int anim(int var0) {
      float var4 = Modules.renderAnimationsFactor();
      if (var4 >= 0.999F) {
         return var0;
      } else {
         int var5 = Math.round((var0 >>> 24 & 0xFF) * var4);
         if (var5 < 0) {
            var5 = 0;
         } else if (var5 > 255) {
            var5 = 255;
         }

         return var5 << 24 | var0 & 16777215;
      }
   }

   public static Vec3 getCameraPos() {
      Camera var1 = Minecraft.getInstance().gameRenderer.getMainCamera();
      Vec3 var6;
      if (var1 == null) {
         var6 = Vec3.ZERO;
      } else {
         var6 = var1.position();
      }

      return var6;
   }

   static BufferSource getVCP() {
      return Minecraft.getInstance().renderBuffers().bufferSource();
   }

   public static void drawBoxes(PoseStack var0, List<AABB> var1, int var2, int var3, boolean var4, boolean var5) {
      if (!var1.isEmpty()) {
         Vec3 var12 = getCameraPos().reverse();
         BufferSource var13 = getVCP();
         if (var4) {
            VertexConsumer var14 = var13.getBuffer(ESP_QUADS);

            for (AABB var72 : var1) {
               drawFilledBox(var0, var14, var72.move(var12.x, var12.y, var12.z), var2);
            }

            var13.endBatch(ESP_QUADS);
         }

         if (var5) {
            VertexConsumer var70 = var13.getBuffer(ESP_OUTLINE);
            Iterator var71 = var1.iterator();

            while (var71.hasNext()) {
               AABB var50 = ((AABB)var71.next()).move(var12.x, var12.y, var12.z);
               drawOutlineBox(var0, var70, var50, var3);
            }

            var13.endBatch(ESP_OUTLINE);
         }
      }
   }

   public static void drawBoxes(PoseStack var0, List<AABB> var1, int var2, int var3) {
      drawBoxes(var0, var1, var2, var3, true, true);
   }

   public static void drawEspMask(PoseStack var0, List<ClarityRenderUtils$ESPEntry> var1, boolean var2) {
      if (!var1.isEmpty()) {
         Vec3 var8 = getCameraPos().reverse();
         BufferSource var9 = getVCP();
         RenderType var34;
         if (var2) {
            var34 = ESP_QUADS;
         } else {
            var34 = ESP_QUADS_OCCLUDED;
         }

         VertexConsumer var11 = var9.getBuffer(var34);

         for (ClarityRenderUtils$ESPEntry var13 : var1) {
            AABB var5 = var13.box().move(var8.x, var8.y, var8.z);
            int var43 = var13.argb();
            drawFilledBox(var0, var11, var5, var43);
         }

         var9.endBatch(var34);
      }
   }

   public static void drawEspBoxes(
      PoseStack var0, List<ClarityRenderUtils$ESPEntry> var1, boolean var2, int var3, boolean var4, boolean var5, boolean var6, float var7
   ) {
      if (!var1.isEmpty()) {
         Vec3 var14 = getCameraPos().reverse();
         BufferSource var15 = getVCP();
         if (var2) {
            RenderType var66;
            if (var5) {
               var66 = ESP_QUADS;
            } else {
               var66 = ESP_QUADS_OCCLUDED;
            }

            VertexConsumer var17 = var15.getBuffer(var66);
            int var18 = anim(var3);
            Iterator var19 = var1.iterator();

            while (var19.hasNext()) {
               AABB var10 = ((ClarityRenderUtils$ESPEntry)var19.next()).box().move(var14.x, var14.y, var14.z);
               drawFilledBox(var0, var17, var10, var18);
            }

            var15.endBatch(var66);
         }

         if (var4) {
            RenderType var65;
            if (var5) {
               var65 = ESP_OUTLINE;
            } else {
               var65 = ESP_OUTLINE_OCCLUDED;
            }

            VertexConsumer var96 = var15.getBuffer(var65);

            for (ClarityRenderUtils$ESPEntry var98 : var1) {
               AABB var99 = var98.box().move(var14.x, var14.y, var14.z);
               int var100 = anim(var98.argb());
               if (var6) {
                  drawCornerBox(var0, var96, var99, var100, var7);
               } else {
                  drawOutlineBox(var0, var96, var99, var100, var7);
               }
            }

            var15.endBatch(var65);
         }
      }
   }

   public static void drawFilledQuad(PoseStack var0, Vec3 var1, Vec3 var2, Vec3 var3, Vec3 var4, int var5, boolean var6) {
      Vec3 var14 = getCameraPos().reverse();
      BufferSource var15 = getVCP();
      RenderType var25;
      if (var6) {
         var25 = ESP_QUADS;
      } else {
         var25 = ESP_QUADS_OCCLUDED;
      }

      VertexConsumer var26 = var15.getBuffer(var25);
      Vec3 var28 = var1.add(var14);
      Vec3 var30 = var2.add(var14);
      Vec3 var32 = var3.add(var14);
      Vec3 var34 = var4.add(var14);
      int var36 = anim(var5);
      drawQuad(var0, var26, var28, var30, var32, var34, var36);
      var15.endBatch(var25);
   }

   private static void drawQuad(PoseStack var0, VertexConsumer var1, Vec3 var2, Vec3 var3, Vec3 var4, Vec3 var5, int var6) {
      Pose var12 = var0.last();
      var1.addVertex(var12, (float)var2.x, (float)var2.y, (float)var2.z).setColor(var6);
      var1.addVertex(var12, (float)var3.x, (float)var3.y, (float)var3.z).setColor(var6);
      var1.addVertex(var12, (float)var4.x, (float)var4.y, (float)var4.z).setColor(var6);
      var1.addVertex(var12, (float)var5.x, (float)var5.y, (float)var5.z).setColor(var6);
   }

   public static void drawGroundRing(PoseStack var0, Vec3 var1, double var2, int var4, boolean var5, int var6) {
      Minecraft var22 = Minecraft.getInstance();
      if (var22 != null && var22.level != null) {
         double var23 = 0.6;

         for (int var25 = 0; var25 < var6; var25++) {
            double var26 = (Math.PI * 2) / var6 * var25;
            double var10000 = var1.x + Math.cos(var26) * var2;
            double var30 = var1.z + Math.sin(var26) * var2;
            int var32 = (int)Math.floor(var10000);
            int var33 = (int)Math.floor(var30);
            var10000 = var22.level.getHeight(Types.MOTION_BLOCKING, var32, var33) + 0.02;
            double var107 = var32 + 0.5;
            double var123 = var10000;
            double var138 = var33 + 0.5;
            Vec3 var79 = new Vec3(var107, var123, var138);
            drawFilledQuad(
               var0, var79.add(-var23, 0.0, -var23), var79.add(var23, 0.0, -var23), var79.add(var23, 0.0, var23), var79.add(-var23, 0.0, var23), var4, var5
            );
         }
      }
   }

   public static void drawFlatRing(PoseStack var0, Vec3 var1, double var2, int var4, double var5, int var7) {
      for (int var31 = 0; var31 < var7; var31++) {
         double var32 = (Math.PI * 2) / var7 * var31;
         double var34 = var1.x + Math.cos(var32) * var2;
         double var36 = var1.z + Math.sin(var32) * var2;
         double var75 = var34 - var5;
         double var86 = var1.y;
         double var101 = var36 - var5;
         Vec3 var56 = new Vec3(var75, var86, var101);
         double var82 = var34 + var5;
         double var94 = var1.y;
         double var108 = var36 - var5;
         Vec3 var74 = new Vec3(var82, var94, var108);
         double var90 = var34 + var5;
         double var106 = var1.y;
         double var117 = var36 + var5;
         Vec3 var77 = new Vec3(var90, var106, var117);
         double var98 = var34 - var5;
         double var113 = var1.y;
         double var121 = var36 + var5;
         Vec3 var84 = new Vec3(var98, var113, var121);
         drawFilledQuad(var0, var56, var74, var77, var84, var4, false);
      }
   }

   private static Vec3 clampTracerEnd(Vec3 var0) {
      double var10 = var0.length();
      if (var10 < 2.0) {
         if (var10 < 1.0E-6) {
            double var30 = 0.0;
            double var6 = 0.0;
            double var8 = -2.0;
            return new Vec3(var30, var6, var8);
         } else {
            return var0.scale(2.0 / var10);
         }
      } else {
         return var0;
      }
   }

   public static void drawTracer(PoseStack var0, float var1, Vec3 var2, int var3) {
      drawTracer(var0, var1, var2, var3, 2.0F);
   }

   public static void drawTracer(PoseStack var0, float var1, Vec3 var2, int var3, float var4) {
      Camera var13 = Minecraft.getInstance().gameRenderer.getMainCamera();
      if (var13 != null) {
         Vec3 var6 = getCameraPos().reverse();
         Vec3 var10000 = clampTracerEnd(var2.add(var6));
         double var48 = Math.sin(-Math.toRadians(var13.yRot())) * Math.cos(Math.toRadians(var13.xRot()));
         double var66 = -Math.sin(Math.toRadians(var13.xRot()));
         double var78 = Math.cos(-Math.toRadians(var13.yRot())) * Math.cos(Math.toRadians(var13.xRot()));
         Vec3 var27 = new Vec3(var48, var66, var78);
         double var34 = 10.0;
         Vec3 var10001 = var27.scale(var34);
         BufferSource var17 = getVCP();
         VertexConsumer var37 = var17.getBuffer(ESP_OUTLINE);
         Vec3 var50 = var10001;
         Vec3 var8 = var10000;
         drawLine(var0, var37, var50, var8, var3, var4);
         var17.endBatch(ESP_OUTLINE);
      }
   }

   public static void drawWorldLine(PoseStack var0, Vec3 var1, Vec3 var2, int var3, float var4) {
      drawWorldLine(var0, var1, var2, var3, var4, true);
   }

   public static void drawWorldLine(PoseStack var0, Vec3 var1, Vec3 var2, int var3, float var4, boolean var5) {
      Vec3 var12 = getCameraPos().reverse();
      BufferSource var13 = getVCP();
      RenderType var19;
      if (var5) {
         var19 = ESP_OUTLINE;
      } else {
         var19 = ESP_OUTLINE_OCCLUDED;
      }

      VertexConsumer var24 = var13.getBuffer(var19);
      Vec3 var26 = var1.add(var12);
      Vec3 var28 = var2.add(var12);
      int var30 = anim(var3);
      drawLine(var0, var24, var26, var28, var30, var4);
      var13.endBatch(var19);
   }

   public static void drawTracers(PoseStack var0, float var1, List<Vec3> var2, int var3) {
      drawTracers(var0, var1, var2, var3, 2.0F);
   }

   public static void drawTracers(PoseStack var0, float var1, List<Vec3> var2, int var3, float var4) {
      if (!var2.isEmpty()) {
         Camera var12 = Minecraft.getInstance().gameRenderer.getMainCamera();
         if (var12 != null) {
            Vec3 var13 = getCameraPos().reverse();
            double var59 = Math.sin(-Math.toRadians(var12.yRot())) * Math.cos(Math.toRadians(var12.xRot()));
            double var77 = -Math.sin(Math.toRadians(var12.xRot()));
            double var90 = Math.cos(-Math.toRadians(var12.yRot())) * Math.cos(Math.toRadians(var12.xRot()));
            Vec3 var27 = new Vec3(var59, var77, var90);
            double var44 = 10.0;
            Vec3 var14 = var27.scale(var44);
            BufferSource var15 = getVCP();
            VertexConsumer var16 = var15.getBuffer(ESP_OUTLINE);
            Iterator var17 = var2.iterator();

            while (var17.hasNext()) {
               Vec3 var7 = clampTracerEnd(((Vec3)var17.next()).add(var13));
               int var80 = anim(var3);
               drawLine(var0, var16, var14, var7, var80, var4);
            }

            var15.endBatch(ESP_OUTLINE);
         }
      }
   }

   private static void drawFilledBox(PoseStack var0, VertexConsumer var1, AABB var2, int var3) {
      Pose var9 = var0.last();
      float var10 = (float)var2.minX;
      float var11 = (float)var2.minY;
      float var12 = (float)var2.minZ;
      float var13 = (float)var2.maxX;
      float var14 = (float)var2.maxY;
      float var15 = (float)var2.maxZ;
      var1.addVertex(var9, var10, var11, var12).setColor(var3);
      var1.addVertex(var9, var13, var11, var12).setColor(var3);
      var1.addVertex(var9, var13, var11, var15).setColor(var3);
      var1.addVertex(var9, var10, var11, var15).setColor(var3);
      var1.addVertex(var9, var10, var14, var12).setColor(var3);
      var1.addVertex(var9, var10, var14, var15).setColor(var3);
      var1.addVertex(var9, var13, var14, var15).setColor(var3);
      var1.addVertex(var9, var13, var14, var12).setColor(var3);
      var1.addVertex(var9, var10, var11, var12).setColor(var3);
      var1.addVertex(var9, var10, var14, var12).setColor(var3);
      var1.addVertex(var9, var13, var14, var12).setColor(var3);
      var1.addVertex(var9, var13, var11, var12).setColor(var3);
      var1.addVertex(var9, var10, var11, var15).setColor(var3);
      var1.addVertex(var9, var13, var11, var15).setColor(var3);
      var1.addVertex(var9, var13, var14, var15).setColor(var3);
      var1.addVertex(var9, var10, var14, var15).setColor(var3);
      var1.addVertex(var9, var10, var11, var12).setColor(var3);
      var1.addVertex(var9, var10, var11, var15).setColor(var3);
      var1.addVertex(var9, var10, var14, var15).setColor(var3);
      var1.addVertex(var9, var10, var14, var12).setColor(var3);
      var1.addVertex(var9, var13, var11, var12).setColor(var3);
      var1.addVertex(var9, var13, var14, var12).setColor(var3);
      var1.addVertex(var9, var13, var14, var15).setColor(var3);
      var1.addVertex(var9, var13, var11, var15).setColor(var3);
   }

   private static void drawOutlineBox(PoseStack var0, VertexConsumer var1, AABB var2, int var3) {
      drawOutlineBox(var0, var1, var2, var3, 2.0F);
   }

   private static void drawOutlineBox(PoseStack var0, VertexConsumer var1, AABB var2, int var3, float var4) {
      Pose var18 = var0.last();
      float var19 = (float)var2.minX;
      float var20 = (float)var2.minY;
      float var21 = (float)var2.minZ;
      float var22 = (float)var2.maxX;
      float var23 = (float)var2.maxY;
      float var24 = (float)var2.maxZ;
      line(var1, var18, var19, var20, var21, var22, var20, var21, 1.0F, 0.0F, 0.0F, var3, var4);
      line(var1, var18, var22, var20, var21, var22, var20, var24, 0.0F, 0.0F, 1.0F, var3, var4);
      line(var1, var18, var22, var20, var24, var19, var20, var24, -1.0F, 0.0F, 0.0F, var3, var4);
      line(var1, var18, var19, var20, var24, var19, var20, var21, 0.0F, 0.0F, -1.0F, var3, var4);
      line(var1, var18, var19, var23, var21, var22, var23, var21, 1.0F, 0.0F, 0.0F, var3, var4);
      line(var1, var18, var22, var23, var21, var22, var23, var24, 0.0F, 0.0F, 1.0F, var3, var4);
      line(var1, var18, var22, var23, var24, var19, var23, var24, -1.0F, 0.0F, 0.0F, var3, var4);
      line(var1, var18, var19, var23, var24, var19, var23, var21, 0.0F, 0.0F, -1.0F, var3, var4);
      line(var1, var18, var19, var20, var21, var19, var23, var21, 0.0F, 1.0F, 0.0F, var3, var4);
      line(var1, var18, var22, var20, var21, var22, var23, var21, 0.0F, 1.0F, 0.0F, var3, var4);
      line(var1, var18, var22, var20, var24, var22, var23, var24, 0.0F, 1.0F, 0.0F, var3, var4);
      line(var1, var18, var19, var20, var24, var19, var23, var24, 0.0F, 1.0F, 0.0F, var3, var4);
   }

   private static void drawCornerBox(PoseStack var0, VertexConsumer var1, AABB var2, int var3, float var4) {
      Pose var18 = var0.last();
      float var19 = (float)var2.minX;
      float var20 = (float)var2.minY;
      float var21 = (float)var2.minZ;
      float var22 = (float)var2.maxX;
      float var23 = (float)var2.maxY;
      float var24 = (float)var2.maxZ;
      float var10000 = var22 - var19;
      float var10001 = var23 - var20;
      float var27 = var24 - var21;
      float var69 = 0.1F;
      float var97 = Math.min(Math.min(var10000, var10001), var27) * 0.25F;
      float var28 = Math.max(var69, var97);

      for (int var29 = 0; var29 < 2; var29++) {
         for (int var30 = 0; var30 < 2; var30++) {
            for (int var31 = 0; var31 < 2; var31++) {
               float var78;
               if (var29 == 0) {
                  var78 = var19;
               } else {
                  var78 = var22;
               }

               float var90;
               if (var30 == 0) {
                  var90 = var20;
               } else {
                  var90 = var23;
               }

               float var89;
               if (var31 == 0) {
                  var89 = var21;
               } else {
                  var89 = var24;
               }

               float var91;
               if (var29 == 0) {
                  var91 = var28;
               } else {
                  var91 = var28;
               }

               float var83;
               if (var30 == 0) {
                  var83 = var28;
               } else {
                  var83 = var28;
               }

               float var85;
               if (var31 == 0) {
                  var85 = var28;
               } else {
                  var85 = var28;
               }

               line(var1, var18, var78, var90, var89, var78 + var91, var90, var89, var91, 0.0F, 0.0F, var3, var4);
               line(var1, var18, var78, var90, var89, var78, var90 + var83, var89, 0.0F, var83, 0.0F, var3, var4);
               line(var1, var18, var78, var90, var89, var78, var90, var89 + var85, 0.0F, 0.0F, var85, var3, var4);
            }
         }
      }
   }

   private static void drawLine(PoseStack var0, VertexConsumer var1, Vec3 var2, Vec3 var3, int var4) {
      drawLine(var0, var1, var2, var3, var4, 2.0F);
   }

   private static void drawLine(PoseStack var0, VertexConsumer var1, Vec3 var2, Vec3 var3, int var4, float var5) {
      Pose var11 = var0.last();
      float var12 = (float)var2.x;
      float var13 = (float)var2.y;
      float var14 = (float)var2.z;
      float var15 = (float)var3.x;
      float var16 = (float)var3.y;
      float var17 = (float)var3.z;
      float var64 = var15 - var12;
      float var72 = var16 - var13;
      float var80 = var17 - var14;
      Vector3f var44 = new Vector3f(var64, var72, var80);
      Vector3f var18 = var44.normalize();
      var1.addVertex(var11, var12, var13, var14).setColor(var4).setNormal(var11, var18.x, var18.y, var18.z).setLineWidth(var5);
      var1.addVertex(var11, var15, var16, var17).setColor(var4).setNormal(var11, var18.x, var18.y, var18.z).setLineWidth(var5);
   }

   private static void line(
      VertexConsumer var0, Pose var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10, int var11
   ) {
      line(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, 2.0F);
   }

   private static void line(
      VertexConsumer var0,
      Pose var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      int var11,
      float var12
   ) {
      var0.addVertex(var1, var2, var3, var4).setColor(var11).setNormal(var1, var8, var9, var10).setLineWidth(var12);
      var0.addVertex(var1, var5, var6, var7).setColor(var11).setNormal(var1, var8, var9, var10).setLineWidth(var12);
   }

   static {
      Snippet[] var4 = new Snippet[2];
      Snippet var2 = RenderPipelines.MATRICES_FOG_SNIPPET;
      var4[0] = var2;
      Snippet var190 = RenderPipelines.GLOBALS_SNIPPET;
      var4[1] = var190;
      Builder var10000 = RenderPipeline.builder(var4)
         .withVertexShader(Identifier.parse("clarity:core/fogless_lines"))
         .withFragmentShader(Identifier.parse("clarity:core/fogless_lines"));
      BlendFunction var191 = BlendFunction.TRANSLUCENT;
      FOGLESS_LINES_SNIPPET = var10000.withBlend(var191)
         .withCull(false)
         .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH, Mode.LINES)
         .buildSnippet();
      Snippet[] var13 = new Snippet[1];
      Snippet var192 = RenderPipelines.DEBUG_FILLED_SNIPPET;
      var13[0] = var192;
      ESP_FILLED_PIPE = RenderPipelines.register(
         RenderPipeline.builder(var13)
            .withLocation(Identifier.parse("clarity:pipeline/esp_filled"))
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(true)
            .build()
      );
      Snippet[] var21 = new Snippet[1];
      Snippet var193 = FOGLESS_LINES_SNIPPET;
      var21[0] = var193;
      ESP_LINES_PIPE = RenderPipelines.register(RenderPipeline.builder(var21).withLocation(Identifier.parse("clarity:pipeline/esp_lines")).build());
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
      Snippet[] var32 = new Snippet[1];
      Snippet var195 = RenderPipelines.DEBUG_FILLED_SNIPPET;
      var32[0] = var195;
      ESP_FILLED_OCCLUDED_PIPE = RenderPipelines.register(
         RenderPipeline.builder(var32)
            .withLocation(Identifier.parse("clarity:pipeline/esp_filled_occluded"))
            .withDepthTestFunction(ESP_OCCLUDED_DEPTH)
            .withDepthWrite(false)
            .withCull(true)
            .build()
      );
      Snippet[] var40 = new Snippet[1];
      Snippet var196 = FOGLESS_LINES_SNIPPET;
      var40[0] = var196;
      ESP_LINES_OCCLUDED_PIPE = RenderPipelines.register(
         RenderPipeline.builder(var40)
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
      Snippet[] var51 = new Snippet[1];
      Snippet var197 = RenderPipelines.DEBUG_FILLED_SNIPPET;
      var51[0] = var197;
      WINGS_OCCLUDED_PIPE = RenderPipelines.register(
         RenderPipeline.builder(var51)
            .withLocation(Identifier.parse("clarity:pipeline/wings_occluded"))
            .withDepthTestFunction(ESP_OCCLUDED_DEPTH)
            .withDepthWrite(false)
            .withCull(false)
            .build()
      );
      Snippet[] var59 = new Snippet[1];
      Snippet var198 = RenderPipelines.DEBUG_FILLED_SNIPPET;
      var59[0] = var198;
      WINGS_WALLS_PIPE = RenderPipelines.register(
         RenderPipeline.builder(var59)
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
      Snippet[] var75 = new Snippet[1];
      Snippet var199 = RenderPipelines.DEBUG_FILLED_SNIPPET;
      var75[0] = var199;
      var10000 = RenderPipeline.builder(var75).withLocation(Identifier.parse("clarity:pipeline/chams_uv"));
      CHAMS_UV_PIPE = RenderPipelines.register(
         var10000.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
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
      Snippet[] var86 = new Snippet[1];
      Snippet var202 = FOGLESS_LINES_SNIPPET;
      var86[0] = var202;
      TRACER_LINES_PIPE = RenderPipelines.register(
         RenderPipeline.builder(var86)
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
