package need.clarity.modules.visual;

import java.util.List;
import net.minecraft.world.phys.Vec3;

record TracerSnapshot(
      List<Vec3> players,
      List<Vec3> mobs,
      List<Vec3> entities,
      int playerArgb,
      int mobArgb,
      int entityArgb
) {
}
