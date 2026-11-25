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

   public KillEffectTimeline(int capacity) {
      this.b = new ArrayList<>();
      this.c = Math.max(1, capacity);
   }

   public void a(KillEffectInstance instance) {
      this.b.add(instance);

      while (this.b.size() > this.c) {
         this.b.remove(0);
      }
   }

   public void a(double currentTime) {
      this.b.removeIf(instance -> instance.b(currentTime));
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

   public static int a(int value, long salt) {
      long mixedValue = value * -7046029254386353131L + salt * -4658895280553007687L;
      long scrambledValue = (mixedValue ^ mixedValue >>> 31) * -7723592293110705685L;
      return (int)(scrambledValue ^ scrambledValue >>> 29);
   }
}
