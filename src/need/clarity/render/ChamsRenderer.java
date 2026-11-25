package need.clarity.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import need.clarity.api.Hooks;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class ChamsRenderer {
   private static final RenderType CHAMS_WALLS = RenderType.create(
      "clarity:chams_walls", RenderSetup.builder(buildFlat("clarity/chams_walls", true)).sortOnUpload().createRenderSetup()
   );
   private static final RenderType CHAMS_DEPTH = RenderType.create(
      "clarity:chams_depth", RenderSetup.builder(buildFlat("clarity/chams_depth", false)).sortOnUpload().createRenderSetup()
   );

   public static DepthTestFunction throughWallsDepthFunction() {
      return DepthTestFunction.NO_DEPTH_TEST;
   }

   private static RenderPipeline buildFlat(String pipelineLocation, boolean throughWalls) {
      Builder pipelineBuilder = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
         .withLocation(pipelineLocation)
         .withBlend(BlendFunction.TRANSLUCENT)
         .withCull(false)
         .withDepthTestFunction(throughWalls ? DepthTestFunction.NO_DEPTH_TEST : DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(!throughWalls);
      if (throughWalls) {
         pipelineBuilder.withDepthBias(0.0F, -1100000.0F);
      }

      return pipelineBuilder.build();
   }

   private ChamsRenderer() {
   }

   public static RenderType modelRenderType(boolean throughWalls) {
      return throughWalls ? CHAMS_WALLS : CHAMS_DEPTH;
   }

   public static boolean isOwnType(RenderType renderType) {
      return renderType == CHAMS_WALLS || renderType == CHAMS_DEPTH;
   }

   public static void dispose() {
   }

   static {
      Hooks.obj1("ChamsRenderer.modelRenderType", throughWalls -> modelRenderType((Boolean)throughWalls));
      Hooks.obj0("ChamsRenderer.throughWallsDepthFunction", ChamsRenderer::throughWallsDepthFunction);
   }
}
