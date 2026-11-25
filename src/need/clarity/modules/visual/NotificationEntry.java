package need.clarity.modules.visual;

public final class NotificationEntry {
   public final String a;
   public final String b;
   public final boolean c;
   public final long d;
   public final long e;

   NotificationEntry(String var1, String var2, boolean var3, long var4) {
      this(var1, var2, var3, System.currentTimeMillis(), var4);
   }

   NotificationEntry(String var1, String var2, boolean var3, long var4, long var6) {
      this.a = var1;
      this.b = var2;
      this.c = var3;
      this.d = var4;
      this.e = var6;
   }
}
