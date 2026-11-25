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
   // Preserve the accessors used by the decompiled Tracers source.
   public List<Vec3> c() {
      return this.players;
   }

   public List<Vec3> d() {
      return this.mobs;
   }

   public List<Vec3> e() {
      return this.entities;
   }

   public int f() {
      return this.playerArgb;
   }

   public int g() {
      return this.mobArgb;
   }

   public int h() {
      return this.entityArgb;
   }
}
