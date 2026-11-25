package need.clarity.modules.visual.cosmetics;

import java.util.function.BiConsumer;

public final class CosmeticMeshState {
   public int a = 1;
   public int b = 3;
   public int c = 6;
   public int d = 4;
   public int e = 5;
   public int f = 1;
   public double g = 0.3;
   public double h = 0.85;
   public double i = 0.9;
   public double j = 0.55;
   public double k = 0.72;
   public double l = 0.3;
   public double m = 0.0;
   public double n = 0.5;
   public double o = 0.0;
   public double[] p;
   public double[] q;
   public double[] r;
   public boolean s;
   public BiConsumer<double[], Integer> t;

   public CosmeticMeshState() {
      this.p = new double[]{0.0, 0.0, 0.0};
      this.q = new double[]{0.0, 0.0, 1.0};
      this.r = new double[]{0.0};
      this.s = false;
      this.t = null;
   }
}
