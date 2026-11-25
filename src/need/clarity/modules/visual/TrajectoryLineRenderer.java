package need.clarity.modules.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import need.clarity.util.ClarityRenderUtils;
import net.minecraft.world.phys.Vec3;

final class TrajectoryLineRenderer {
   private TrajectoryLineRenderer() {
   }

   static void a(PoseStack var0, List<Vec3> var1, int var2, float var3) {
      for (int var10 = 0; var10 < var1.size() - 1; var10++) {
         ClarityRenderUtils.drawWorldLine(var0, (Vec3)var1.get(var10), (Vec3)var1.get(var10 + 1), var2, var3, true);
      }
   }
}
