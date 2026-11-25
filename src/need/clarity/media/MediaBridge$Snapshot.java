package need.clarity.media;

public final class MediaBridge$Snapshot {
   public final boolean active;
   public final boolean playing;
   public final String title;
   public final String artist;
   public final String album;
   public final String app;
   public final double posSec;
   public final double durSec;
   public final long stampNanos;
   public final byte[] art;
   public final int artVersion;
   public final String error;

   MediaBridge$Snapshot(
      boolean var1,
      boolean var2,
      String var3,
      String var4,
      String var5,
      String var6,
      double var7,
      double var9,
      long var11,
      byte[] var13,
      int var14,
      String var15
   ) {
      this.active = var1;
      this.playing = var2;
      this.title = var3;
      this.artist = var4;
      this.album = var5;
      this.app = var6;
      this.posSec = var7;
      this.durSec = var9;
      this.stampNanos = var11;
      this.art = var13;
      this.artVersion = var14;
      this.error = var15;
   }

   public double position() {
      double var5 = this.posSec;
      if (this.playing) {
         var5 += (System.nanoTime() - this.stampNanos) / 1.0E9;
      }

      if (this.durSec > 0.0) {
         var5 = Math.min(var5, this.durSec);
      }

      return Math.max(0.0, var5);
   }

   public double remaining() {
      double var10;
      if (this.durSec > 0.0) {
         var10 = Math.max(0.0, this.durSec - this.position());
      } else {
         var10 = -1.0;
      }

      return var10;
   }
}
