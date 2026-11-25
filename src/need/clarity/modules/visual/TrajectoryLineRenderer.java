package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import need.clarity.util.ClarityRenderUtils;
import net.minecraft.world.phys.Vec3;

final class TrajectoryLineRenderer {
   private TrajectoryLineRenderer() {
   }

   static void render(PoseStack poseStack, List<Vec3> points, int argb, float lineWidth) {
      for (int index = 0; index < points.size() - 1; index++) {
         ClarityRenderUtils.drawWorldLine(poseStack, points.get(index), points.get(index + 1), argb, lineWidth, true);
      }
   }
}
