package need.clarity.modules.utility.crystaloptimizer;

import org.jetbrains.annotations.Nullable;

/** Tracks Crystal Optimizer opt-out state and notices per server. */
public final class CrystalOptimizerState {
   private static final int CACHE_LIMIT = 10;
   private final BoundedList<String> optedOutServers = new BoundedList<>(CACHE_LIMIT);
   private final BoundedList<String> notifiedServers = new BoundedList<>(CACHE_LIMIT);
   private volatile boolean currentServerOptedOut;

   public boolean isCurrentServerOptedOut() {
      return this.currentServerOptedOut;
   }

   public void setCurrentServerOptedOut(boolean optedOut) {
      this.currentServerOptedOut = optedOut;
   }

   public void recordOptedOutServer(@Nullable String serverAddress) {
      if (serverAddress != null) {
         synchronized (this.optedOutServers) {
            if (!this.optedOutServers.contains(serverAddress)) {
               this.optedOutServers.addBounded(serverAddress);
            }
         }
         this.currentServerOptedOut = true;
      }
   }

   public boolean wasServerOptedOut(@Nullable String serverAddress) {
      if (serverAddress == null) {
         return false;
      }
      synchronized (this.optedOutServers) {
         return this.optedOutServers.contains(serverAddress);
      }
   }

   public boolean wasNoticeShown(@Nullable String serverAddress) {
      if (serverAddress == null) {
         return false;
      }
      synchronized (this.notifiedServers) {
         return this.notifiedServers.contains(serverAddress);
      }
   }

   public void markNoticeShown(@Nullable String serverAddress) {
      if (serverAddress != null) {
         synchronized (this.notifiedServers) {
            if (!this.notifiedServers.contains(serverAddress)) {
               this.notifiedServers.addBounded(serverAddress);
            }
         }
      }
   }

   public void clearCurrentServerOptOut() {
      this.currentServerOptedOut = false;
   }
}
