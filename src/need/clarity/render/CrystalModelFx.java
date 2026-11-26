package need.clarity.render;

import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import need.clarity.render.worldfx.WorldFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.client.model.object.crystal.EndCrystalModel;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class CrystalModelFx {
   public static final String SHADER = "crystalskin";
   private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/end_crystal/end_crystal.png");
   private static EndCrystalModel model;
   private static final EndCrystalRenderState STATE = new EndCrystalRenderState();
   private static final Vector3f transformedVertex = new Vector3f();
   private static final float[][] LOCAL_UV = new float[][]{{0.0F, 0.0F}, {1.0F, 0.0F}, {1.0F, 1.0F}, {0.0F, 1.0F}};

   private CrystalModelFx() {
   }

   private static EndCrystalModel model() {
      if (model == null) {
         model = new EndCrystalModel(EndCrystalModel.createBodyLayer().bakeRoot());
      }

      return model;
   }

   public static int textureId() {
      try {
         AbstractTexture crystalTexture = Minecraft.getInstance().getTextureManager().getTexture(TEXTURE);
         GpuTexture gpuTexture = crystalTexture.getTexture();
         return gpuTexture instanceof GlTexture ? ((GlTexture)gpuTexture).glId() : 0;
      } catch (Throwable textureLookupFailure) {
         return 0;
      }
   }

   public static void emit(float positionX, float positionY, float positionZ, float ageInTicks, float opacity, float modelScale, float hueOffset) {
      EndCrystalModel crystalModel = model();
      STATE.ageInTicks = ageInTicks;
      STATE.showsBottom = false;
      crystalModel.setupAnim(STATE);
      PoseStack poseStack = new PoseStack();
      poseStack.translate(positionX, positionY, positionZ);
      poseStack.scale(2.0F, 2.0F, 2.0F);
      poseStack.translate(0.0F, -0.5F, 0.0F);
      crystalModel.root()
         .visit(
            poseStack,
            (pose, partPath, modelPart, cube) -> {
               if (!partPath.contains("base")) {
                  float partLayer = partPath.contains("cube") ? 2.0F : (partPath.contains("inner") ? 1.0F : 0.0F);
                  float cubeCenterX = (cube.minX + cube.maxX) * 0.5F;
                  float cubeCenterY = (cube.minY + cube.maxY) * 0.5F;
                  float cubeCenterZ = (cube.minZ + cube.maxZ) * 0.5F;
                  Matrix4f poseMatrix = pose.pose();
                  Polygon[] polygons = cube.polygons;
                  int polygonCount = polygons.length;

                  for (int polygonIndex = 0; polygonIndex < polygonCount; polygonIndex++) {
                     Vertex[] vertices = polygons[polygonIndex].vertices();
                     if (vertices.length == 4) {
                        for (int vertexIndex : new int[]{0, 1, 2, 0, 2, 3}) {
                           Vertex vertex = vertices[vertexIndex];
                           transformedVertex.set(
                              (cubeCenterX + (vertex.x() - cubeCenterX) * modelScale) / 16.0F,
                              (cubeCenterY + (vertex.y() - cubeCenterY) * modelScale) / 16.0F,
                              (cubeCenterZ + (vertex.z() - cubeCenterZ) * modelScale) / 16.0F
                           );
                           poseMatrix.transformPosition(transformedVertex);
                           WorldFx.vertex(transformedVertex.x, transformedVertex.y, transformedVertex.z, LOCAL_UV[vertexIndex][0], LOCAL_UV[vertexIndex][1], vertex.u(), vertex.v(), partLayer, opacity, 0.0F, hueOffset);
                        }
                     }
                  }
               }
            }
         );
   }
}
