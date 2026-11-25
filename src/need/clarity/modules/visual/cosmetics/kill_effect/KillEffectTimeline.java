package need.clarity.modules.visual.cosmetics.kill_effect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class KillEffectTimeline {
   public static final int a = 8;
   private final ArrayList<KillEffectInstance> b;
   private final int c;

   public KillEffectTimeline() {
      this(8);
   }

   public KillEffectTimeline(int var1) {
      ArrayList var3 = new ArrayList();
      this.b = var3;
      this.c = Math.max(1, var1);
   }

   public void a(KillEffectInstance var1) {
      this.b.add(var1);

      while (this.b.size() > this.c) {
         this.b.remove(0);
      }
   }

   public void a(double var1) {
      this.b.removeIf(var2 -> var2.b(var1));
   }

   public void a() {
      this.b.clear();
   }

   public boolean b() {
      return this.b.isEmpty();
   }

   public int c() {
      return this.b.size();
   }

   public List<KillEffectInstance> d() {
      return Collections.unmodifiableList(this.b);
   }

   public static int a(int var0, long var1) {
      long var8 = var0 * -7046029254386353131L + var1 * -4658895280553007687L;
      long var49 = (var8 ^ var8 >>> 31) * -7723592293110705685L;
      return (int)(var49 ^ var49 >>> 29);
   }
}
