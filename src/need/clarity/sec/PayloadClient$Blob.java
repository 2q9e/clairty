package need.clarity.sec;

public record PayloadClient$Blob() {
   private final byte[] key;
   private final byte[] wrapped;
   private final byte[] data;

   public PayloadClient$Blob(byte[] key, byte[] wrapped, byte[] data) {
      this.key = key;
      this.wrapped = wrapped;
      this.data = data;
   }
}
