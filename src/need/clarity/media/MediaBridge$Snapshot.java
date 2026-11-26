package need.clarity.media;

public final class MediaBridge$Snapshot {
   public final boolean active;
   public final boolean playing;
   public final String title;
   public final String artist;
   public final String album;
   public final String applicationName;
   public final double positionSeconds;
   public final double durationSeconds;
   public final long positionUpdatedAtNanos;
   public final byte[] artworkBytes;
   public final int artworkVersion;
   public final String error;

   MediaBridge$Snapshot(
      boolean active,
      boolean playing,
      String title,
      String artist,
      String album,
      String applicationName,
      double positionSeconds,
      double durationSeconds,
      long positionUpdatedAtNanos,
      byte[] artworkBytes,
      int artworkVersion,
      String error
   ) {
      this.active = active;
      this.playing = playing;
      this.title = title;
      this.artist = artist;
      this.album = album;
      this.applicationName = applicationName;
      this.positionSeconds = positionSeconds;
      this.durationSeconds = durationSeconds;
      this.positionUpdatedAtNanos = positionUpdatedAtNanos;
      this.artworkBytes = artworkBytes;
      this.artworkVersion = artworkVersion;
      this.error = error;
   }

   public double position() {
      double currentPositionSeconds = this.positionSeconds;
      if (this.playing) {
         currentPositionSeconds += (System.nanoTime() - this.positionUpdatedAtNanos) / 1.0E9;
      }

      if (this.durationSeconds > 0.0) {
         currentPositionSeconds = Math.min(currentPositionSeconds, this.durationSeconds);
      }

      return Math.max(0.0, currentPositionSeconds);
   }

   public double remaining() {
      double remainingSeconds;
      if (this.durationSeconds > 0.0) {
         remainingSeconds = Math.max(0.0, this.durationSeconds - this.position());
      } else {
         remainingSeconds = -1.0;
      }

      return remainingSeconds;
   }
}
