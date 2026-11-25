package need.clarity.modules.visual;

public final class NotificationEntry {
   public final String title;
   public final String status;
   public final boolean enabled;
   public final long createdAtMillis;
   public final long durationMillis;

   NotificationEntry(String title, String status, boolean enabled, long durationMillis) {
      this(title, status, enabled, System.currentTimeMillis(), durationMillis);
   }

   NotificationEntry(String title, String status, boolean enabled, long createdAtMillis, long durationMillis) {
      this.title = title;
      this.status = status;
      this.enabled = enabled;
      this.createdAtMillis = createdAtMillis;
      this.durationMillis = durationMillis;
   }
}
