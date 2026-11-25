package need.clarity.modules.visual;

import net.minecraft.world.entity.boss.enderdragon.EndCrystal;

public final class CrystalRenderState {
   public EndCrystal a;
   public long b;
   public double c;
   public double d;
   public double e;
   public double f;
   public double g;
   public double h;
   public float i;
   public float j;
   public boolean k;
   public boolean l;
   public final float m;

   CrystalRenderState(EndCrystal var1, long var2, boolean var4) {
      this.a = var1;
      long var24;
      if (var4) {
         var24 = var2;
      } else {
         var24 = var2 - 10000000000L;
      }

      this.b = var24;
      this.m = (float)(var1.getId() * 0.618034 % 1.0);
   }
}
