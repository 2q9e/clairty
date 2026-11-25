package need.clarity.sec;

public record PayloadClient$Challenge() {
   private final String nonce;
   private final int[] ops;
   private final String[] probe;
   private final long ttl;

   public PayloadClient$Challenge(String nonce, int[] operations, String[] probe, long timeToLive) {
      this.nonce = nonce;
      this.ops = operations;
      this.probe = probe;
      this.ttl = timeToLive;
   }
}
