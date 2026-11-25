package need.clarity.sec;

public record PayloadClient$Challenge() {
   private final String nonce;
   private final int[] ops;
   private final String[] probe;
   private final long ttl;

   public PayloadClient$Challenge(String var1, int[] var2, String[] var3, long var4) {
      this.nonce = var1;
      this.ops = var2;
      this.probe = var3;
      this.ttl = var4;
   }
}
