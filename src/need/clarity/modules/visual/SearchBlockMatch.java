package need.clarity.modules.visual;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

record SearchBlockMatch(AABB box, Block block) {
   public final String a() {
      return this.toString();
   }

   public final int b() {
      return this.hashCode();
   }

   public final boolean a(Object var1) {
      return this.equals(var1);
   }

   public AABB c() {
      return this.box;
   }

   public Block d() {
      return this.block;
   }
}
