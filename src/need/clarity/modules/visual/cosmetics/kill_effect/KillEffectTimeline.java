package need.clarity.modules.visual.cosmetics.kill_effect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class KillEffectTimeline {
   public static final int DEFAULT_CAPACITY = 8;
   private final ArrayList<KillEffectInstance> effects;
   private final int capacity;

   public KillEffectTimeline() {
      this(DEFAULT_CAPACITY);
   }

   public KillEffectTimeline(int capacity) {
      this.effects = new ArrayList<>();
      this.capacity = Math.max(1, capacity);
   }

   public void add(KillEffectInstance instance) {
      this.effects.add(instance);

      while (this.effects.size() > this.capacity) {
         this.effects.remove(0);
      }
   }

   public void removeExpired(double currentTimeSeconds) {
      this.effects.removeIf(instance -> instance.isExpiredAt(currentTimeSeconds));
   }

   public void clear() {
      this.effects.clear();
   }

   public boolean isEmpty() {
      return this.effects.isEmpty();
   }

   public int size() {
      return this.effects.size();
   }

   public List<KillEffectInstance> effects() {
      return Collections.unmodifiableList(this.effects);
   }

   public static int mixSeed(int value, long salt) {
      long mixedValue = value * -7046029254386353131L + salt * -4658895280553007687L;
      long scrambledValue = (mixedValue ^ mixedValue >>> 31) * -7723592293110705685L;
      return (int)(scrambledValue ^ scrambledValue >>> 29);
   }
}
