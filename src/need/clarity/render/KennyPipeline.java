package need.clarity.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public final class KennyPipeline {
   private static RenderType occluded;
   private static RenderType walls;

   private KennyPipeline() {
   }

   private static RenderType make(String pipelineName, DepthTestFunction depthTest, boolean writeDepth) {
      RenderPipeline pipeline = RenderPipelines.register(
         RenderPipeline.builder(new Snippet[]{RenderPipelines.DEBUG_FILLED_SNIPPET})
            .withLocation(Identifier.parse("clarity:pipeline/" + pipelineName))
            .withDepthTestFunction(depthTest)
            .withDepthWrite(writeDepth)
            .withCull(true)
            .build()
      );
      return RenderType.create(
         "clarity:" + pipelineName,
         RenderSetup.builder(pipeline)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .setOutputTarget(OutputTarget.ITEM_ENTITY_TARGET)
            .createRenderSetup()
      );
   }

   public static RenderType occluded() {
      if (occluded == null) {
         occluded = make("kenny", DepthTestFunction.LEQUAL_DEPTH_TEST, false);
      }

      return occluded;
   }

   public static RenderType throughWalls() {
      if (walls == null) {
         walls = make("kenny_walls", DepthTestFunction.NO_DEPTH_TEST, false);
      }

      return walls;
   }
}
