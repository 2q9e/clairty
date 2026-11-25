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
      boolean active,
      boolean playing,
      String title,
      String artist,
      String album,
      String app,
      double positionSeconds,
      double durationSeconds,
      long updatedAtNanos,
      byte[] artwork,
      int artworkVersion,
      String error
   ) {
      this.active = active;
      this.playing = playing;
      this.title = title;
      this.artist = artist;
      this.album = album;
      this.app = app;
      this.posSec = positionSeconds;
      this.durSec = durationSeconds;
      this.stampNanos = updatedAtNanos;
      this.art = artwork;
      this.artVersion = artworkVersion;
      this.error = error;
   }

   public double position() {
      double positionSeconds = this.posSec;
      if (this.playing) {
         positionSeconds += (System.nanoTime() - this.stampNanos) / 1.0E9;
      }

      if (this.durSec > 0.0) {
         positionSeconds = Math.min(positionSeconds, this.durSec);
      }

      return Math.max(0.0, positionSeconds);
   }

   public double remaining() {
      double remainingSeconds;
      if (this.durSec > 0.0) {
         remainingSeconds = Math.max(0.0, this.durSec - this.position());
      } else {
         remainingSeconds = -1.0;
      }

      return remainingSeconds;
   }
}
