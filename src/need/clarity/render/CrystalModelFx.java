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
   private static final Vector3f V = new Vector3f();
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
         AbstractTexture var0 = Minecraft.getInstance().getTextureManager().getTexture(TEXTURE);
         GpuTexture var2 = var0.getTexture();
         return var2 instanceof GlTexture ? ((GlTexture)var2).glId() : 0;
      } catch (Throwable var3) {
         return 0;
      }
   }

   public static void emit(float var0, float var1, float var2, float var3, float var4, float var5, float var6) {
      EndCrystalModel var7 = model();
      STATE.ageInTicks = var3;
      STATE.showsBottom = false;
      var7.setupAnim(STATE);
      PoseStack var8 = new PoseStack();
      var8.translate(var0, var1, var2);
      var8.scale(2.0F, 2.0F, 2.0F);
      var8.translate(0.0F, -0.5F, 0.0F);
      var7.root()
         .visit(
            var8,
            (var3x, var4x, var5x, var6x) -> {
               if (!var4x.contains("base")) {
                  float var7x = var4x.contains("cube") ? 2.0F : (var4x.contains("inner") ? 1.0F : 0.0F);
                  float var8x = (var6x.minX + var6x.maxX) * 0.5F;
                  float var9 = (var6x.minY + var6x.maxY) * 0.5F;
                  float var10 = (var6x.minZ + var6x.maxZ) * 0.5F;
                  Matrix4f var11 = var3x.pose();
                  Polygon[] var12 = var6x.polygons;
                  int var13 = var12.length;

                  for (int var14 = 0; var14 < var13; var14++) {
                     Vertex[] var16 = var12[var14].vertices();
                     if (var16.length == 4) {
                        for (int var20 : new int[]{0, 1, 2, 0, 2, 3}) {
                           Vertex var21 = var16[var20];
                           V.set(
                              (var8x + (var21.x() - var8x) * var5) / 16.0F,
                              (var9 + (var21.y() - var9) * var5) / 16.0F,
                              (var10 + (var21.z() - var10) * var5) / 16.0F
                           );
                           var11.transformPosition(V);
                           WorldFx.vertex(V.x, V.y, V.z, LOCAL_UV[var20][0], LOCAL_UV[var20][1], var21.u(), var21.v(), var7x, var4, 0.0F, var6);
                        }
                     }
                  }
               }
            }
         );
   }
}
