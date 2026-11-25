package need.clarity.modules.utility.crystaloptimizer;

import java.util.LinkedList;

/** FIFO list that evicts its oldest item when its configured limit is reached. */
final class BoundedList<T> extends LinkedList<T> {
   private final int maxSize;

   BoundedList(int maxSize) {
      this.maxSize = maxSize;
   }

   public boolean addBounded(T value) {
      if (this.size() >= this.maxSize && this.maxSize > 0) {
         this.removeFirst();
      }
      return super.add(value);
   }
}
